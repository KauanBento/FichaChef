import { Injectable, signal } from '@angular/core';

export type ToastTipo = 'sucesso' | 'erro' | 'aviso';

export interface ToastMensagem {
  id: number;
  tipo: ToastTipo;
  texto: string;
}

@Injectable({
  providedIn: 'root',
})
export class ToastService {
  private proximoId = 1;
  readonly toasts = signal<ToastMensagem[]>([]);

  sucesso(texto: string): void {
    this.exibir('sucesso', texto);
  }

  erro(texto: string): void {
    this.exibir('erro', texto, 6000);
  }

  aviso(texto: string): void {
    this.exibir('aviso', texto, 5000);
  }

  remover(id: number): void {
    this.toasts.update((lista) => lista.filter((item) => item.id !== id));
  }

  private exibir(tipo: ToastTipo, texto: string, duracaoMs = 4000): void {
    const id = this.proximoId++;
    this.toasts.update((lista) => [...lista, { id, tipo, texto }]);

    setTimeout(() => {
      this.remover(id);
    }, duracaoMs);
  }
}
