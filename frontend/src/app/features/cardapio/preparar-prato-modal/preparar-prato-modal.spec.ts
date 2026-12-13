import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReceitaDetalhe } from '../../../core/models/receita.model';
import { PrepararPratoModal } from './preparar-prato-modal';

describe('PrepararPratoModal', () => {
  let fixture: ComponentFixture<PrepararPratoModal>;
  let component: PrepararPratoModal;
  let httpMock: HttpTestingController;

  const receitaMock: ReceitaDetalhe = {
    id: 10,
    nome: 'X-Burger FichaChef',
    modoPreparo: 'Grelhar e montar.',
    precoVenda: 28,
    disponivelParaPreparo: true,
    itens: [
      {
        itemId: 1,
        ingredienteId: 2,
        nomeIngrediente: 'Carne Bovina',
        unidadeMedida: 'KG',
        quantidadeNecessaria: 0.15,
        saldoEstoqueAtual: 0.35,
        disponivel: true,
      },
    ],
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PrepararPratoModal],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(PrepararPratoModal);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('receita', receitaMock);
    fixture.detectChanges();
    await fixture.whenStable();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('recalcula consumo por porção e desabilita preparo quando o saldo não é suficiente', () => {
    expect(component.podePreparar()).toBe(true);

    component.ajustarPorcoes(1); // 2 porções -> 0.30 KG <= 0.35 KG
    expect(component.podePreparar()).toBe(true);
    expect(component.consumoPrevisto()[0].restante).toBe(0.05);

    component.ajustarPorcoes(1); // 3 porções -> 0.45 KG > 0.35 KG
    expect(component.podePreparar()).toBe(false);
  });

  it('envia POST /api/receitas/{id}/preparar e emite evento preparado', () => {
    let preparadoEmitido = false;
    component.preparado.subscribe(() => (preparadoEmitido = true));

    component.ajustarPorcoes(1); // 2 porções
    component.confirmarPreparo(new Event('submit'));

    const req = httpMock.expectOne('http://localhost:8080/api/receitas/10/preparar');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ quantidadePorcoes: 2 });
    req.flush({ ...receitaMock, disponivelParaPreparo: false });

    expect(preparadoEmitido).toBe(true);
  });
});
