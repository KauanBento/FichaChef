import { Component, inject } from '@angular/core';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-toast-container',
  template: `
    @if (toastService.toasts().length > 0) {
      <section class="toast-stack" aria-live="polite" aria-label="Notificações">
        @for (toast of toastService.toasts(); track toast.id) {
          <article
            class="toast-item"
            [class.toast-sucesso]="toast.tipo === 'sucesso'"
            [class.toast-erro]="toast.tipo === 'erro'"
            [class.toast-aviso]="toast.tipo === 'aviso'"
            role="status"
          >
            <span class="toast-icon" aria-hidden="true">
              @if (toast.tipo === 'sucesso') {
                <svg viewBox="0 0 24 24">
                  <circle cx="12" cy="12" r="10" />
                  <path d="m9 12 2 2 4-4" />
                </svg>
              } @else if (toast.tipo === 'aviso') {
                <svg viewBox="0 0 24 24">
                  <path d="m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3Z" />
                  <path d="M12 9v4M12 17h.01" />
                </svg>
              } @else {
                <svg viewBox="0 0 24 24">
                  <circle cx="12" cy="12" r="10" />
                  <path d="M12 8v4M12 16h.01" />
                </svg>
              }
            </span>

            <span class="toast-text">{{ toast.texto }}</span>

            <button
              type="button"
              class="toast-close"
              aria-label="Fechar notificação"
              (click)="toastService.remover(toast.id)"
            >
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <path d="m18 6-12 12M6 6l12 12" />
              </svg>
            </button>
          </article>
        }
      </section>
    }
  `,
  styles: `
    .toast-stack {
      position: fixed;
      right: var(--space-5);
      bottom: var(--space-5);
      z-index: var(--z-toast);
      display: flex;
      flex-direction: column;
      gap: var(--space-2);
      width: min(380px, calc(100vw - var(--space-8)));
    }

    .toast-item {
      display: flex;
      align-items: flex-start;
      gap: var(--space-3);
      padding: var(--space-3) var(--space-4);
      border: 1px solid var(--color-border-card);
      border-radius: var(--radius-lg);
      background: var(--color-bg-surface);
      box-shadow: var(--shadow-md);
      font-size: var(--text-sm);
    }

    .toast-sucesso {
      border-color: var(--color-success-border);
      background: var(--color-success-bg);
      color: var(--color-success);
    }

    .toast-erro {
      border-color: var(--color-danger-border);
      background: var(--color-danger-bg);
      color: var(--color-danger);
    }

    .toast-aviso {
      border-color: var(--color-warning-border);
      background: var(--color-warning-bg);
      color: var(--color-warning);
    }

    .toast-icon svg,
    .toast-close svg {
      width: 18px;
      height: 18px;
      fill: none;
      stroke: currentColor;
      stroke-width: 2;
      stroke-linecap: round;
      stroke-linejoin: round;
    }

    .toast-text {
      flex: 1;
      font-weight: var(--font-weight-medium);
      line-height: var(--leading-snug);
    }

    .toast-close {
      display: inline-flex;
      padding: 2px;
      border: 0;
      border-radius: var(--radius-sm);
      background: transparent;
      color: inherit;
      opacity: 0.75;
    }

    .toast-close:hover {
      opacity: 1;
    }
  `,
})
export class ToastContainer {
  protected readonly toastService = inject(ToastService);
}
