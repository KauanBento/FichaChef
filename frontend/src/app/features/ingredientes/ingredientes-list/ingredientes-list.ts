import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  Ingrediente,
  IngredienteDetalhe,
  IngredienteRequest,
  UNIDADES_MEDIDA,
  UnidadeMedida,
} from '../../../core/models/ingrediente.model';
import { Movimentacao } from '../../../core/models/movimentacao.model';
import { IngredienteService } from '../../../core/services/ingrediente.service';
import { ToastService } from '../../../core/services/toast.service';
import {
  correspondeBuscaPorNomeOuId,
  formatarId,
  formatarQuantidade,
} from '../../../core/utils/formatters';
import { extrairMensagemErro } from '../../../core/utils/http-error.util';
import { ConfirmDialog } from '../../../shared/components/confirm-dialog/confirm-dialog';
import { ModalDialog } from '../../../shared/components/modal-dialog/modal-dialog';
import { MovimentacaoModal } from '../../../shared/components/movimentacao-modal/movimentacao-modal';
import { PageHeader } from '../../../shared/components/page-header/page-header';
import { IngredienteDetalheModal } from '../ingrediente-detalhe-modal/ingrediente-detalhe-modal';

type FiltroEstoque = 'todos' | 'em-dia' | 'baixo';

@Component({
  selector: 'app-ingredientes-list',
  imports: [
    PageHeader,
    ModalDialog,
    ConfirmDialog,
    MovimentacaoModal,
    IngredienteDetalheModal,
  ],
  templateUrl: './ingredientes-list.html',
  styleUrl: './ingredientes-list.css',
})
export class IngredientesList implements OnInit {
  private readonly ingredienteService = inject(IngredienteService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly unidadesMedida = UNIDADES_MEDIDA;
  readonly skeletonLinhas = [1, 2, 3, 4, 5];

  readonly ingredientes = signal<Ingrediente[]>([]);
  readonly termoBusca = signal('');
  readonly filtroEstoque = signal<FiltroEstoque>('todos');
  readonly carregando = signal(true);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly erroFormulario = signal<string | null>(null);

  // Modais
  readonly modalFormAberto = signal(false);
  readonly ingredienteEditando = signal<Ingrediente | null>(null);
  readonly ingredienteVisualizando = signal<IngredienteDetalhe | null>(null);
  readonly movimentandoIngredienteId = signal<number | null>(null);
  readonly ingredienteExcluindo = signal<Ingrediente | null>(null);
  readonly excluindo = signal(false);
  readonly carregandoDetalheId = signal<number | null>(null);

  // KPIs derivados
  readonly totalIngredientes = computed(() => this.ingredientes().length);
  readonly totalEstoqueEmDia = computed(
    () => this.ingredientes().filter((ingrediente) => !ingrediente.estoqueBaixo).length,
  );
  readonly totalEstoqueBaixo = computed(
    () => this.ingredientes().filter((ingrediente) => ingrediente.estoqueBaixo).length,
  );
  readonly badgeTotal = computed(() => {
    const total = this.totalIngredientes();
    return total === 1 ? '1 ingrediente' : `${total} ingredientes`;
  });

  readonly ingredientesFiltrados = computed(() => {
    const termo = this.termoBusca();
    const filtro = this.filtroEstoque();

    return this.ingredientes().filter((ingrediente) => {
      const combinaBusca = correspondeBuscaPorNomeOuId(termo, ingrediente.nome, ingrediente.id);
      const combinaEstoque =
        filtro === 'todos' ||
        (filtro === 'baixo' && ingrediente.estoqueBaixo) ||
        (filtro === 'em-dia' && !ingrediente.estoqueBaixo);

      return combinaBusca && combinaEstoque;
    });
  });

  readonly formatarId = formatarId;
  readonly formatarQuantidade = formatarQuantidade;

  ngOnInit(): void {
    this.carregarIngredientes();
  }

  carregarIngredientes(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.ingredienteService
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (dados) => {
          this.ingredientes.set(dados);
          this.carregando.set(false);
        },
        error: () => {
          this.erro.set(
            'Não foi possível carregar os ingredientes. Verifique se a API está em execução e tente novamente.',
          );
          this.carregando.set(false);
        },
      });
  }

  onBuscar(evento: Event): void {
    this.termoBusca.set((evento.target as HTMLInputElement).value);
  }

  onFiltrar(evento: Event): void {
    this.filtroEstoque.set((evento.target as HTMLSelectElement).value as FiltroEstoque);
  }

  limparFiltros(): void {
    this.termoBusca.set('');
    this.filtroEstoque.set('todos');
  }

  abrirCadastro(): void {
    this.ingredienteEditando.set(null);
    this.erroFormulario.set(null);
    this.modalFormAberto.set(true);
  }

  abrirEdicao(ingrediente: Ingrediente): void {
    this.ingredienteEditando.set(ingrediente);
    this.erroFormulario.set(null);
    this.modalFormAberto.set(true);
  }

  fecharModalForm(): void {
    if (!this.salvando()) {
      this.modalFormAberto.set(false);
      this.erroFormulario.set(null);
    }
  }

  abrirDetalhes(ingrediente: Ingrediente): void {
    this.carregandoDetalheId.set(ingrediente.id);
    this.erro.set(null);

    this.ingredienteService
      .buscarPorId(ingrediente.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (detalhe) => {
          this.carregandoDetalheId.set(null);
          this.ingredienteVisualizando.set(detalhe);
        },
        error: (err: HttpErrorResponse) => {
          this.carregandoDetalheId.set(null);
          const mensagem = extrairMensagemErro(
            err,
            'Não foi possível carregar os detalhes do ingrediente.',
          );
          this.erro.set(mensagem);
          this.toastService.erro(mensagem);
        },
      });
  }

  abrirMovimentacao(ingredienteId: number): void {
    this.ingredienteVisualizando.set(null);
    this.movimentandoIngredienteId.set(ingredienteId);
  }

  onMovimentacaoRegistrada(movimentacao: Movimentacao): void {
    this.movimentandoIngredienteId.set(null);
    this.ingredientes.update((lista) =>
      lista.map((item) =>
        item.id === movimentacao.ingredienteId
          ? {
              ...item,
              saldoEstoque: movimentacao.saldoPosterior,
              estoqueBaixo: movimentacao.saldoPosterior <= item.estoqueMinimo,
            }
          : item,
      ),
    );
  }

  salvar(evento: Event): void {
    evento.preventDefault();
    const form = evento.target as HTMLFormElement;

    if (!form.reportValidity()) {
      return;
    }

    const ingredienteAtual = this.ingredienteEditando();
    const campos = new FormData(form);
    const nome = String(campos.get('nome') ?? '').trim();
    const unidade = campos.get('unidadeMedida');
    const saldoBruto = String(campos.get('saldoInicial') ?? '').trim();
    const saldo = ingredienteAtual ? 0 : saldoBruto === '' ? 0 : Number(saldoBruto);
    const estoqueMinimo = Number(campos.get('estoqueMinimo'));

    if (
      !nome ||
      typeof unidade !== 'string' ||
      !this.unidadesMedida.includes(unidade as UnidadeMedida) ||
      !Number.isFinite(saldo) ||
      !Number.isFinite(estoqueMinimo) ||
      saldo < 0 ||
      estoqueMinimo < 0
    ) {
      this.erroFormulario.set('Confira os campos e informe valores iguais ou maiores que zero.');
      return;
    }

    const dados: IngredienteRequest = {
      nome,
      unidadeMedida: unidade as UnidadeMedida,
      saldoInicial: ingredienteAtual ? null : saldo,
      estoqueMinimo,
    };

    this.salvando.set(true);
    this.erroFormulario.set(null);
    this.erro.set(null);

    const requisicao = ingredienteAtual
      ? this.ingredienteService.atualizar(ingredienteAtual.id, dados)
      : this.ingredienteService.cadastrar(dados);

    requisicao.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (salvo) => {
        this.ingredientes.update((lista) =>
          [...lista.filter((item) => item.id !== salvo.id), salvo].sort((a, b) =>
            a.nome.localeCompare(b.nome, 'pt-BR'),
          ),
        );
        this.salvando.set(false);
        this.modalFormAberto.set(false);
        this.toastService.sucesso(
          ingredienteAtual
            ? `Ingrediente "${salvo.nome}" atualizado com sucesso.`
            : `Ingrediente "${salvo.nome}" cadastrado no catálogo.`,
        );
      },
      error: (err: HttpErrorResponse) => {
        this.erroFormulario.set(extrairMensagemErro(err, 'Não foi possível salvar o ingrediente.'));
        this.salvando.set(false);
      },
    });
  }

  solicitarExclusao(ingrediente: Ingrediente): void {
    this.ingredienteExcluindo.set(ingrediente);
  }

  mensagemExclusao(ingrediente: Ingrediente): string {
    return `Deseja excluir o ingrediente "${ingrediente.nome}" (#${formatarId(ingrediente.id)})? Se ele estiver em uso por receitas ou histórico, a exclusão será bloqueada.`;
  }

  confirmarExclusao(): void {
    const alvo = this.ingredienteExcluindo();
    if (!alvo) {
      return;
    }

    this.excluindo.set(true);
    this.erro.set(null);

    this.ingredienteService
      .excluir(alvo.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.ingredientes.update((lista) => lista.filter((item) => item.id !== alvo.id));
          this.excluindo.set(false);
          this.ingredienteExcluindo.set(null);
          this.toastService.sucesso(`Ingrediente "${alvo.nome}" excluído do catálogo.`);
        },
        error: (err: HttpErrorResponse) => {
          this.excluindo.set(false);
          this.ingredienteExcluindo.set(null);
          const mensagem = extrairMensagemErro(
            err,
            `Não foi possível excluir "${alvo.nome}". Ele pode estar vinculado a receitas ou movimentações de estoque.`,
          );
          this.erro.set(mensagem);
          this.toastService.erro(mensagem);
        },
      });
  }
}
