import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import { Movimentacao, MovimentacaoRequest } from '../models/movimentacao.model';

@Injectable({
  providedIn: 'root',
})
export class MovimentacaoService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${API_BASE_URL}/movimentacoes`;

  listar(ingredienteId?: number): Observable<Movimentacao[]> {
    const params =
      ingredienteId !== undefined
        ? new HttpParams().set('ingredienteId', String(ingredienteId))
        : undefined;
    return this.http.get<Movimentacao[]>(this.apiUrl, { params });
  }

  registrar(dados: MovimentacaoRequest): Observable<Movimentacao> {
    return this.http.post<Movimentacao>(this.apiUrl, dados);
  }
}
