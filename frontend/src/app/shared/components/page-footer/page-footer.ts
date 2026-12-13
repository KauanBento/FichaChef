import { Component } from '@angular/core';

@Component({
  selector: 'app-page-footer',
  template: `
    <footer class="page-footer">
      <span>
        FichaChef <span class="footer-divider">/</span> Feito para quem transforma ingredientes em
        experiências.
      </span>
      <span>Seu próximo grande prato começa aqui.</span>
    </footer>
  `,
  styles: `
    .page-footer {
      display: flex;
      justify-content: space-between;
      gap: var(--space-3);
      max-width: var(--content-max-width);
      width: 100%;
      margin: var(--space-8) auto 0;
      padding-top: var(--space-5);
      border-top: 1px solid var(--color-border-card);
      color: var(--color-text-muted);
      font-size: var(--text-xs);
    }

    .footer-divider {
      margin: 0 var(--space-2);
      color: var(--color-border);
    }

    @media (max-width: 700px) {
      .page-footer {
        flex-direction: column;
      }
    }
  `,
})
export class PageFooter {}
