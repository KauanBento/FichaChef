import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  DestroyRef,
  computed,
  inject,
  input,
  output,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReceitaDetalhe } from '../../../core/models/receita.model';
import { ReceitaService } from '../../../core/services/receita.service';
import { ToastService } from '../../../core/services/toast.service';
import { formatarQuantidade } from '../../../core/utils/formatters';
import { extrairMensagemErro } from '../../../core/utils/http-error.util';
import { ModalDialog } from '../../../shared/components/modal-dialog/modal-dialog';

@Component({
  selector: 'app-preparar-prato-modal',
  imports: [ModalDialog],
  templateUrl: './preparar-prato-modal.html',
  styleUrl: './preparar-prato-modal.css',
})
export class PrepararPratoModal {
  private readonly receitaService = inject(ReceitaService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly receita = input.required<ReceitaDetalhe>();
  readonly fechar = output<void>();
  readonly preparado = output<ReceitaDetalhe>();

  readonly porcoes = signal(1);
  readonly preparando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly consumoPrevisto = computed(() => {
    const qtdPorcoes = Math.max(1, this.porcoes());
    return this.receita().itens.map((item) => {
      const consumo = Number((item.quantidadeNecessaria * qtdPorcoes).toFixed(3));
      const restante = Number((item.saldoEstoqueAtual - consumo).toFixed(3));
      return {
        ...item,
        consumo,
        restante,
        suficiente: restante >= 0,
      };
    });
  });

  readonly podePreparar = computed(
    () => this.porcoes() >= 1 && this.consumoPrevisto().every((item) => item.suficiente),
  );

  readonly formatarQuantidade = formatarQuantidade;

  ajustarPorcoes(delta: number): void {
    this.porcoes.update((atual) => Math.max(1, atual + delta));
    this.erro.set(null);
  }

  onPorcoesInput(evento: Event): void {
    const valor = Math.floor(Number((evento.target as HTMLInputElement).value));
    this.porcoes.set(Number.isFinite(valor) && valor >= 1 ? valor : 1);
    this.erro.set(null);
  }

  confirmarPreparo(evento: Event): void {
    evento.preventDefault();

    if (!this.podePreparar()) {
      this.erro.set('Estoque insuficiente para preparar essa quantidade de porções.');
      return;
    }

    const quantidadePorcoes = this.porcoes();
    this.preparando.set(true);
    this.erro.set(null);

    this.receitaService
      .preparar(this.receita().id, { quantidadePorcoes })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (atualizada) => {
          this.preparando.set(false);
          this.toastService.sucesso(
            `Preparo de ${quantidadePorcoes}x "${atualizada.nome}" concluído e estoque atualizado.`,
          );
          this.preparado.emit(atualizada);
        },
        error: (err: HttpErrorResponse) => {
          this.erro.set(extrairMensagemErro(err, 'Não foi possível concluir o preparo do prato.'));
          this.preparando.set(false);
        },
      });
  }
}
