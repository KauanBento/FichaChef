import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import {
  PrepararPratoRequest,
  ReceitaDetalhe,
  ReceitaRequest,
  ReceitaResumo,
} from '../models/receita.model';

@Injectable({
  providedIn: 'root',
})
export class ReceitaService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${API_BASE_URL}/receitas`;

  listar(nome?: string): Observable<ReceitaResumo[]> {
    const params = nome?.trim() ? new HttpParams().set('nome', nome.trim()) : undefined;
    return this.http.get<ReceitaResumo[]>(this.apiUrl, { params });
  }

  buscarPorId(id: number): Observable<ReceitaDetalhe> {
    return this.http.get<ReceitaDetalhe>(`${this.apiUrl}/${id}`);
  }

  cadastrar(dados: ReceitaRequest): Observable<ReceitaDetalhe> {
    return this.http.post<ReceitaDetalhe>(this.apiUrl, dados);
  }

  atualizar(id: number, dados: ReceitaRequest): Observable<ReceitaDetalhe> {
    return this.http.put<ReceitaDetalhe>(`${this.apiUrl}/${id}`, dados);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  preparar(id: number, dados: PrepararPratoRequest): Observable<ReceitaDetalhe> {
    return this.http.post<ReceitaDetalhe>(`${this.apiUrl}/${id}/preparar`, dados);
  }
}
