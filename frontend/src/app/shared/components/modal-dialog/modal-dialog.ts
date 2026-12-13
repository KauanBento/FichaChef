import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-modal-dialog',
  templateUrl: './modal-dialog.html',
  styleUrl: './modal-dialog.css',
  host: {
    '(document:keydown.escape)': 'onEscape()',
  },
})
export class ModalDialog {
  readonly eyebrow = input<string | null>(null);
  readonly titulo = input.required<string>();
  readonly subtitulo = input<string | null>(null);
  readonly tamanho = input<'sm' | 'md' | 'lg'>('md');
  readonly bloqueado = input(false);
  readonly fechar = output<void>();

  onEscape(): void {
    this.tentarFechar();
  }

  tentarFechar(): void {
    if (!this.bloqueado()) {
      this.fechar.emit();
    }
  }
}
