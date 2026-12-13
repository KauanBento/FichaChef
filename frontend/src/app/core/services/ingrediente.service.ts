import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import {
  Ingrediente,
  IngredienteDetalhe,
  IngredienteRequest,
} from '../models/ingrediente.model';

@Injectable({
  providedIn: 'root',
})
export class IngredienteService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${API_BASE_URL}/ingredientes`;

  listar(nome?: string): Observable<Ingrediente[]> {
    const params = nome?.trim() ? new HttpParams().set('nome', nome.trim()) : undefined;
    return this.http.get<Ingrediente[]>(this.apiUrl, { params });
  }

  buscarPorId(id: number): Observable<IngredienteDetalhe> {
    return this.http.get<IngredienteDetalhe>(`${this.apiUrl}/${id}`);
  }

  cadastrar(dados: IngredienteRequest): Observable<Ingrediente> {
    return this.http.post<Ingrediente>(this.apiUrl, dados);
  }

  atualizar(id: number, dados: IngredienteRequest): Observable<Ingrediente> {
    return this.http.put<Ingrediente>(`${this.apiUrl}/${id}`, dados);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
