import { Component, input, output } from '@angular/core';
import { ModalDialog } from '../modal-dialog/modal-dialog';

@Component({
  selector: 'app-confirm-dialog',
  imports: [ModalDialog],
  template: `
    <app-modal-dialog
      eyebrow="Confirmação"
      [titulo]="titulo()"
      tamanho="sm"
      [bloqueado]="carregando()"
      (fechar)="cancelar.emit()"
    >
      <p class="confirm-message">{{ mensagem() }}</p>

      <footer class="fc-dialog-actions">
        <button
          type="button"
          class="fc-btn fc-btn-secondary"
          [disabled]="carregando()"
          (click)="cancelar.emit()"
        >
          Cancelar
        </button>
        <button
          type="button"
          class="fc-btn"
          [class.fc-btn-danger]="variante() === 'danger'"
          [class.fc-btn-primary]="variante() === 'primary'"
          [disabled]="carregando()"
          (click)="confirmar.emit()"
        >
          {{ carregando() ? 'Processando...' : labelConfirmar() }}
        </button>
      </footer>
    </app-modal-dialog>
  `,
  styles: `
    .confirm-message {
      color: var(--color-text-secondary);
      font-size: var(--text-sm);
      line-height: var(--leading-normal);
    }
  `,
})
export class ConfirmDialog {
  readonly titulo = input.required<string>();
  readonly mensagem = input.required<string>();
  readonly labelConfirmar = input('Confirmar');
  readonly variante = input<'danger' | 'primary'>('danger');
  readonly carregando = input(false);
  readonly confirmar = output<void>();
  readonly cancelar = output<void>();
}
