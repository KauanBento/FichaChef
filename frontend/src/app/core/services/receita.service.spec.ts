import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ReceitaService } from './receita.service';

describe('ReceitaService', () => {
  let service: ReceitaService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ReceitaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deve listar receitas via GET /api/receitas', () => {
    service.listar().subscribe((receitas) => {
      expect(receitas.length).toBe(1);
      expect(receitas[0].nome).toBe('X-Burger FichaChef');
    });

    const req = httpMock.expectOne('http://localhost:8080/api/receitas');
    expect(req.request.method).toBe('GET');
    req.flush([
      {
        id: 101,
        nome: 'X-Burger FichaChef',
        precoVenda: 28,
        quantidadeIngredientes: 3,
        disponivelParaPreparo: true,
      },
    ]);
  });

  it('deve preparar prato via POST /api/receitas/{id}/preparar', () => {
    service.preparar(101, { quantidadePorcoes: 2 }).subscribe((detalhe) => {
      expect(detalhe.id).toBe(101);
    });

    const req = httpMock.expectOne('http://localhost:8080/api/receitas/101/preparar');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ quantidadePorcoes: 2 });
    req.flush({
      id: 101,
      nome: 'X-Burger FichaChef',
      modoPreparo: 'Grelhe a carne e monte o sanduíche.',
      precoVenda: 28,
      disponivelParaPreparo: true,
      itens: [],
    });
  });

  it('deve excluir receita via DELETE /api/receitas/{id}', () => {
    service.excluir(101).subscribe((res) => {
      expect(res).toBeNull();
    });

    const req = httpMock.expectOne('http://localhost:8080/api/receitas/101');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
