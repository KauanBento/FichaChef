import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { IngredienteRequest } from '../models/ingrediente.model';
import { IngredienteService } from './ingrediente.service';

describe('IngredienteService', () => {
  let service: IngredienteService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(IngredienteService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('lista ingredientes pela API', () => {
    service.listar().subscribe((ingredientes) => {
      expect(ingredientes).toHaveLength(1);
      expect(ingredientes[0].nome).toBe('Pão de Brioche');
    });

    const request = httpMock.expectOne('http://localhost:8080/api/ingredientes');
    expect(request.request.method).toBe('GET');
    request.flush([
      {
        id: 1,
        nome: 'Pão de Brioche',
        unidadeMedida: 'UN',
        saldoEstoque: 24,
        estoqueMinimo: 5,
        estoqueBaixo: false,
      },
    ]);
  });

  it('cadastra ingredientes com os dados do formulário', () => {
    const dados: IngredienteRequest = {
      nome: 'Tomate',
      unidadeMedida: 'KG',
      saldoInicial: 2,
      estoqueMinimo: 1,
    };

    service.cadastrar(dados).subscribe();

    const request = httpMock.expectOne('http://localhost:8080/api/ingredientes');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(dados);
    request.flush({
      id: 2,
      ...dados,
      saldoEstoque: 2,
      estoqueBaixo: false,
    });
  });
});
