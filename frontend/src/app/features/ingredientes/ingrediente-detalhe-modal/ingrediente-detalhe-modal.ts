import { Component, input, output } from '@angular/core';
import { IngredienteDetalhe } from '../../../core/models/ingrediente.model';
import { formatarId, formatarQuantidade } from '../../../core/utils/formatters';
import { ModalDialog } from '../../../shared/components/modal-dialog/modal-dialog';

@Component({
  selector: 'app-ingrediente-detalhe-modal',
  imports: [ModalDialog],
  template: `
    <app-modal-dialog
      [eyebrow]="'INSUMO #' + formatarId(ingrediente().id)"
      [titulo]="ingrediente().nome"
      subtitulo="Saldo atual, limite mínimo e fichas técnicas que utilizam este ingrediente."
      (fechar)="fechar.emit()"
    >
      <div class="meta-grid">
        <div class="meta-box">
          <span>Saldo em estoque</span>
          <strong class="fc-tabular" [class.low-value]="ingrediente().estoqueBaixo">
            {{ formatarQuantidade(ingrediente().saldoEstoque, ingrediente().unidadeMedida) }}
          </strong>
        </div>
        <div class="meta-box">
          <span>Estoque mínimo</span>
          <strong class="fc-tabular">
            {{ formatarQuantidade(ingrediente().estoqueMinimo, ingrediente().unidadeMedida) }}
          </strong>
        </div>
        <div class="meta-box">
          <span>Situação</span>
          <div>
            @if (ingrediente().estoqueBaixo) {
              <span class="fc-badge fc-tone-warning">
                <span class="fc-badge-dot" aria-hidden="true"></span>
                Estoque baixo
              </span>
            } @else {
              <span class="fc-badge fc-tone-success">
                <span class="fc-badge-dot" aria-hidden="true"></span>
                Em dia
              </span>
            }
          </div>
        </div>
      </div>

      <section class="linked-section">
        <h3>Receitas que utilizam este insumo ({{ ingrediente().receitasQueUtilizam.length }})</h3>

        @if (ingrediente().receitasQueUtilizam.length === 0) {
          <p class="linked-empty">
            Nenhuma receita utiliza este ingrediente no momento. Ele pode ser excluído caso não
            possua histórico de movimentações.
          </p>
        } @else {
          <ul class="linked-list">
            @for (rec of ingrediente().receitasQueUtilizam; track rec.receitaId) {
              <li>
                <span class="linked-name">
                  <small>#{{ formatarId(rec.receitaId) }}</small>
                  <strong>{{ rec.nomeReceita }}</strong>
                </span>
                <span class="fc-badge fc-badge-outline fc-tabular">
                  {{ formatarQuantidade(rec.quantidadeUtilizada, ingrediente().unidadeMedida) }} /
                  porção
                </span>
              </li>
            }
          </ul>
        }
      </section>

      <footer class="fc-dialog-actions">
        <button type="button" class="fc-btn fc-btn-secondary" (click)="fechar.emit()">
          Fechar
        </button>
        <button
          type="button"
          class="fc-btn fc-btn-primary"
          (click)="movimentar.emit(ingrediente().id)"
        >
          Movimentar estoque
        </button>
      </footer>
    </app-modal-dialog>
  `,
  styles: `
    .meta-grid {
      display: grid;
      grid-template-columns: repeat(3, minmax(0, 1fr));
      gap: var(--space-3);
      margin-bottom: var(--space-5);
    }

    .meta-box {
      display: flex;
      flex-direction: column;
      gap: var(--space-1);
      padding: var(--space-3) var(--space-4);
      border: 1px solid var(--color-border-subtle);
      border-radius: var(--radius-md);
      background: var(--color-bg-subtle);
    }

    .meta-box > span {
      color: var(--color-text-secondary);
      font-size: var(--text-xs);
    }

    .meta-box > strong {
      font-size: var(--text-md);
      color: var(--color-text-primary);
    }

    .low-value {
      color: var(--color-warning);
    }

    .linked-section {
      display: flex;
      flex-direction: column;
      gap: var(--space-3);
    }

    .linked-section h3 {
      font-size: var(--text-sm);
      font-weight: var(--font-weight-semibold);
    }

    .linked-empty {
      padding: var(--space-4);
      border: 1px dashed var(--color-border);
      border-radius: var(--radius-md);
      background: var(--color-bg-page);
      color: var(--color-text-secondary);
      font-size: var(--text-sm);
    }

    .linked-list {
      list-style: none;
      margin: 0;
      padding: 0;
      display: flex;
      flex-direction: column;
      gap: var(--space-2);
    }

    .linked-list li {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: var(--space-3);
      padding: var(--space-3) var(--space-4);
      border: 1px solid var(--color-border-card);
      border-radius: var(--radius-md);
      background: var(--color-bg-surface);
    }

    .linked-name {
      display: flex;
      align-items: center;
      gap: var(--space-2);
    }

    .linked-name small {
      color: var(--color-text-muted);
    }

    @media (max-width: 600px) {
      .meta-grid {
        grid-template-columns: 1fr;
      }
    }
  `,
})
export class IngredienteDetalheModal {
  readonly ingrediente = input.required<IngredienteDetalhe>();
  readonly fechar = output<void>();
  readonly movimentar = output<number>();

  readonly formatarId = formatarId;
  readonly formatarQuantidade = formatarQuantidade;
}
