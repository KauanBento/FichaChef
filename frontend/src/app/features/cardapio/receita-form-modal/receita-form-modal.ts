import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  DestroyRef,
  OnInit,
  computed,
  inject,
  input,
  output,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Ingrediente } from '../../../core/models/ingrediente.model';
import {
  ItemReceitaRequest,
  ReceitaDetalhe,
  ReceitaRequest,
} from '../../../core/models/receita.model';
import { IngredienteService } from '../../../core/services/ingrediente.service';
import { ReceitaService } from '../../../core/services/receita.service';
import { ToastService } from '../../../core/services/toast.service';
import { formatarQuantidade } from '../../../core/utils/formatters';
import { extrairMensagemErro } from '../../../core/utils/http-error.util';
import { ModalDialog } from '../../../shared/components/modal-dialog/modal-dialog';

interface LinhaItemForm {
  chave: number;
  ingredienteId: number | null;
  quantidade: string;
}

@Component({
  selector: 'app-receita-form-modal',
  imports: [ModalDialog, RouterLink],
  templateUrl: './receita-form-modal.html',
  styleUrl: './receita-form-modal.css',
})
export class ReceitaFormModal implements OnInit {
  private readonly receitaService = inject(ReceitaService);
  private readonly ingredienteService = inject(IngredienteService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly receitaEditando = input<ReceitaDetalhe | null>(null);
  readonly fechar = output<void>();
  readonly salva = output<ReceitaDetalhe>();

  private proximaChave = 1;

  readonly ingredientesCatalogo = signal<Ingrediente[]>([]);
  readonly carregandoIngredientes = signal(true);
  readonly nome = signal('');
  readonly precoVenda = signal('');
  readonly modoPreparo = signal('');
  readonly itens = signal<LinhaItemForm[]>([]);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly modoEdicao = computed(() => this.receitaEditando() !== null);
  readonly formatarQuantidade = formatarQuantidade;

  ngOnInit(): void {
    const editando = this.receitaEditando();
    if (editando) {
      this.nome.set(editando.nome);
      this.precoVenda.set(String(editando.precoVenda));
      this.modoPreparo.set(editando.modoPreparo);
      this.itens.set(
        editando.itens.map((item) => ({
          chave: this.proximaChave++,
          ingredienteId: item.ingredienteId,
          quantidade: String(item.quantidadeNecessaria),
        })),
      );
    } else {
      this.adicionarLinha();
    }

    this.ingredienteService
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (dados) => {
          this.ingredientesCatalogo.set(dados);
          this.carregandoIngredientes.set(false);
        },
        error: () => {
          this.erro.set('Não foi possível carregar o catálogo de ingredientes.');
          this.carregandoIngredientes.set(false);
        },
      });
  }

  adicionarLinha(): void {
    this.itens.update((lista) => [
      ...lista,
      { chave: this.proximaChave++, ingredienteId: null, quantidade: '' },
    ]);
  }

  removerLinha(chave: number): void {
    if (this.itens().length <= 1) {
      return;
    }
    this.itens.update((lista) => lista.filter((linha) => linha.chave !== chave));
    this.erro.set(null);
  }

  atualizarIngrediente(chave: number, evento: Event): void {
    const valor = Number((evento.target as HTMLSelectElement).value);
    const id = Number.isFinite(valor) && valor > 0 ? valor : null;
    this.itens.update((lista) =>
      lista.map((linha) => (linha.chave === chave ? { ...linha, ingredienteId: id } : linha)),
    );
    this.erro.set(null);
  }

  atualizarQuantidade(chave: number, evento: Event): void {
    const valor = (evento.target as HTMLInputElement).value;
    this.itens.update((lista) =>
      lista.map((linha) => (linha.chave === chave ? { ...linha, quantidade: valor } : linha)),
    );
    this.erro.set(null);
  }

  ingredienteJaUsadoEmOutraLinha(chaveAtual: number, ingredienteId: number): boolean {
    return this.itens().some(
      (linha) => linha.chave !== chaveAtual && linha.ingredienteId === ingredienteId,
    );
  }

  unidadeDaLinha(ingredienteId: number | null): string {
    if (ingredienteId === null) {
      return '';
    }
    return this.ingredientesCatalogo().find((item) => item.id === ingredienteId)?.unidadeMedida ?? '';
  }

  salvar(evento: Event): void {
    evento.preventDefault();

    const nomeLimpo = this.nome().trim();
    const preparoLimpo = this.modoPreparo().trim();
    const preco = Number(this.precoVenda().replace(',', '.'));

    if (!nomeLimpo || !preparoLimpo || !Number.isFinite(preco) || preco <= 0) {
      this.erro.set('Preencha nome, modo de preparo e um preço de venda maior que zero.');
      return;
    }

    const itensConvertidos: ItemReceitaRequest[] = [];
    const idsUsados = new Set<number>();

    for (const linha of this.itens()) {
      const qtd = Number(linha.quantidade.replace(',', '.'));
      if (linha.ingredienteId === null || !Number.isFinite(qtd) || qtd <= 0) {
        this.erro.set(
          'Selecione um ingrediente e informe uma quantidade maior que zero em todas as linhas.',
        );
        return;
      }

      if (idsUsados.has(linha.ingredienteId)) {
        this.erro.set(
          'Não é permitido adicionar o mesmo ingrediente duas vezes na mesma receita.',
        );
        return;
      }

      idsUsados.add(linha.ingredienteId);
      itensConvertidos.push({ ingredienteId: linha.ingredienteId, quantidade: qtd });
    }

    if (itensConvertidos.length === 0) {
      this.erro.set('Adicione pelo menos um ingrediente na ficha técnica.');
      return;
    }

    const payload: ReceitaRequest = {
      nome: nomeLimpo,
      modoPreparo: preparoLimpo,
      precoVenda: preco,
      itens: itensConvertidos,
    };

    this.salvando.set(true);
    this.erro.set(null);

    const editando = this.receitaEditando();
    const requisicao = editando
      ? this.receitaService.atualizar(editando.id, payload)
      : this.receitaService.cadastrar(payload);

    requisicao.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (resposta) => {
        this.salvando.set(false);
        this.toastService.sucesso(
          editando
            ? `Receita "${resposta.nome}" atualizada com sucesso.`
            : `Receita "${resposta.nome}" cadastrada no cardápio.`,
        );
        this.salva.emit(resposta);
      },
      error: (err: HttpErrorResponse) => {
        this.erro.set(extrairMensagemErro(err, 'Não foi possível salvar a receita.'));
        this.salvando.set(false);
      },
    });
  }
}
