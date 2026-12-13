import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { MovimentacaoService } from './movimentacao.service';

describe('MovimentacaoService', () => {
  let service: MovimentacaoService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(MovimentacaoService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('lista as movimentações de estoque pela API', () => {
    service.listar().subscribe((movimentacoes) => {
      expect(movimentacoes).toHaveLength(1);
      expect(movimentacoes[0].tipo).toBe('PREPARO');
    });

    const request = httpMock.expectOne('http://localhost:8080/api/movimentacoes');
    expect(request.request.method).toBe('GET');
    request.flush([
      {
        id: 8,
        ingredienteId: 2,
        nomeIngrediente: 'Carne Bovina',
        unidadeMedida: 'KG',
        receitaId: 101,
        nomeReceita: 'X-Burger',
        tipo: 'PREPARO',
        quantidade: 0.15,
        saldoAnterior: 5.5,
        saldoPosterior: 5.35,
        observacao: 'Preparo de 1x X-Burger',
        dataMovimentacao: '2026-12-11T13:00:00',
      },
    ]);
  });

  it('registra movimentação manual via POST /api/movimentacoes', () => {
    const payload = {
      ingredienteId: 2,
      tipo: 'ENTRADA' as const,
      quantidade: 5,
      observacao: 'Compra semanal',
    };

    service.registrar(payload).subscribe((mov) => {
      expect(mov.saldoPosterior).toBe(10);
    });

    const request = httpMock.expectOne('http://localhost:8080/api/movimentacoes');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(payload);
    request.flush({
      id: 9,
      ingredienteId: 2,
      nomeIngrediente: 'Carne Bovina',
      unidadeMedida: 'KG',
      receitaId: null,
      nomeReceita: null,
      tipo: 'ENTRADA',
      quantidade: 5,
      saldoAnterior: 5,
      saldoPosterior: 10,
      observacao: 'Compra semanal',
      dataMovimentacao: '2026-12-13T10:00:00',
    });
  });
});
