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
import { Ingrediente } from '../../../core/models/ingrediente.model';
import {
  Movimentacao,
  MovimentacaoRequest,
  TipoMovimentacaoManual,
} from '../../../core/models/movimentacao.model';
import { MovimentacaoService } from '../../../core/services/movimentacao.service';
import { ToastService } from '../../../core/services/toast.service';
import { formatarQuantidade } from '../../../core/utils/formatters';
import { extrairMensagemErro } from '../../../core/utils/http-error.util';
import { ModalDialog } from '../modal-dialog/modal-dialog';

@Component({
  selector: 'app-movimentacao-modal',
  imports: [ModalDialog],
  templateUrl: './movimentacao-modal.html',
  styleUrl: './movimentacao-modal.css',
})
export class MovimentacaoModal implements OnInit {
  private readonly movimentacaoService = inject(MovimentacaoService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly ingredientes = input.required<Ingrediente[]>();
  readonly ingredientePreSelecionadoId = input<number | null>(null);
  readonly fechar = output<void>();
  readonly registrada = output<Movimentacao>();

  readonly ingredienteId = signal<number | null>(null);
  readonly tipo = signal<TipoMovimentacaoManual>('ENTRADA');
  readonly quantidadeTexto = signal('');
  readonly observacao = signal('');
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly ingredienteSelecionado = computed(() => {
    const id = this.ingredienteId();
    return this.ingredientes().find((item) => item.id === id) ?? null;
  });

  readonly saldoPrevisto = computed(() => {
    const ingrediente = this.ingredienteSelecionado();
    const valor = Number(this.quantidadeTexto().replace(',', '.'));
    if (!ingrediente || !Number.isFinite(valor) || this.quantidadeTexto().trim() === '') {
      return null;
    }

    switch (this.tipo()) {
      case 'ENTRADA':
        return Number((ingrediente.saldoEstoque + valor).toFixed(3));
      case 'SAIDA':
        return Number((ingrediente.saldoEstoque - valor).toFixed(3));
      case 'AJUSTE':
        return Number((ingrediente.saldoEstoque + valor).toFixed(3));
    }
  });

  readonly formatarQuantidade = formatarQuantidade;

  ngOnInit(): void {
    const preSelecionado = this.ingredientePreSelecionadoId();
    if (preSelecionado !== null) {
      this.ingredienteId.set(preSelecionado);
    } else if (this.ingredientes().length > 0) {
      this.ingredienteId.set(this.ingredientes()[0].id);
    }
  }

  onSelecionarIngrediente(evento: Event): void {
    const valor = Number((evento.target as HTMLSelectElement).value);
    this.ingredienteId.set(Number.isFinite(valor) && valor > 0 ? valor : null);
    this.erro.set(null);
  }

  onSelecionarTipo(tipo: TipoMovimentacaoManual): void {
    this.tipo.set(tipo);
    this.erro.set(null);
  }

  onQuantidadeChange(evento: Event): void {
    this.quantidadeTexto.set((evento.target as HTMLInputElement).value);
    this.erro.set(null);
  }

  onObservacaoChange(evento: Event): void {
    this.observacao.set((evento.target as HTMLInputElement).value);
  }

  salvar(evento: Event): void {
    evento.preventDefault();

    const id = this.ingredienteId();
    const tipoAtual = this.tipo();
    const quantidade = Number(this.quantidadeTexto().replace(',', '.'));

    if (id === null) {
      this.erro.set('Selecione um ingrediente para movimentar.');
      return;
    }

    if (!Number.isFinite(quantidade) || this.quantidadeTexto().trim() === '') {
      this.erro.set('Informe uma quantidade numérica válida.');
      return;
    }

    if ((tipoAtual === 'ENTRADA' || tipoAtual === 'SAIDA') && quantidade <= 0) {
      this.erro.set('Para entradas e saídas, a quantidade deve ser maior que zero.');
      return;
    }

    if (tipoAtual === 'AJUSTE' && quantidade === 0) {
      this.erro.set('Para ajustes, informe um valor positivo ou negativo diferente de zero.');
      return;
    }

    const previsto = this.saldoPrevisto();
    if (previsto !== null && previsto < 0) {
      this.erro.set('A movimentação não pode deixar o saldo em estoque negativo.');
      return;
    }

    const payload: MovimentacaoRequest = {
      ingredienteId: id,
      tipo: tipoAtual,
      quantidade,
      observacao: this.observacao().trim() || null,
    };

    this.salvando.set(true);
    this.erro.set(null);

    this.movimentacaoService
      .registrar(payload)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (movimentacao) => {
          this.salvando.set(false);
          this.toastService.sucesso(
            `Movimentação registrada para "${movimentacao.nomeIngrediente}".`,
          );
          this.registrada.emit(movimentacao);
        },
        error: (err: HttpErrorResponse) => {
          this.erro.set(extrairMensagemErro(err, 'Não foi possível registrar a movimentação.'));
          this.salvando.set(false);
        },
      });
  }
}
