import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Ingrediente, IngredienteRequest } from '../models/ingrediente.model';

@Injectable({
  providedIn: 'root',
})
export class IngredienteService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/ingredientes';

  listar(): Observable<Ingrediente[]> {
    return this.http.get<Ingrediente[]>(this.apiUrl);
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
