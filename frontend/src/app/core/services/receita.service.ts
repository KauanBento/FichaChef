import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, of } from 'rxjs';
import { ReceitaResumo } from '../models/receita.model';

/**
 * Dados mockados para facilitar testes visuais no navegador caso a API local
 * ainda esteja offline. Para ativar, altere `USAR_MOCK` para `true`.
 */
const USAR_MOCK = false;

const RECEITAS_MOCK: ReceitaResumo[] = [
  {
    id: 101,
    nome: 'X-Burger FichaChef',
    precoVenda: 28.0,
    quantidadeIngredientes: 3,
    disponivelParaPreparo: true,
  },
  {
    id: 102,
    nome: 'Risoto de Cogumelos Frescos',
    precoVenda: 54.9,
    quantidadeIngredientes: 6,
    disponivelParaPreparo: true,
  },
  {
    id: 103,
    nome: 'Filé à Parmegiana da Casa',
    precoVenda: 62.5,
    quantidadeIngredientes: 5,
    disponivelParaPreparo: false,
  },
  {
    id: 104,
    nome: 'Suco Natural de Laranja',
    precoVenda: 12.0,
    quantidadeIngredientes: 1,
    disponivelParaPreparo: true,
  },
  {
    id: 105,
    nome: 'Brownie com Sorvete Artesanal',
    precoVenda: 24.5,
    quantidadeIngredientes: 4,
    disponivelParaPreparo: false,
  },
];

@Injectable({
  providedIn: 'root',
})
export class ReceitaService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/receitas';

  // Cópia local usada apenas quando USAR_MOCK === true
  private mockStore: ReceitaResumo[] = [...RECEITAS_MOCK];

  listar(): Observable<ReceitaResumo[]> {
    if (USAR_MOCK) {
      return of([...this.mockStore]);
    }

    return this.http.get<ReceitaResumo[]>(this.apiUrl);
  }

  excluir(id: number): Observable<void> {
    if (USAR_MOCK) {
      this.mockStore = this.mockStore.filter((receita) => receita.id !== id);
      return of(void 0);
    }

    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
