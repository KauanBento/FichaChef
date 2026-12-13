import { Component, input } from '@angular/core';

@Component({
  selector: 'app-page-header',
  templateUrl: './page-header.html',
  styleUrl: './page-header.css',
})
export class PageHeader {
  readonly secao = input.required<string>();
  readonly titulo = input.required<string>();
  readonly subtitulo = input.required<string>();
  readonly badge = input<string | null>(null);
}
