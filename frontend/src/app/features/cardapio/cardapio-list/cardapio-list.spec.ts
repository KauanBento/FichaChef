import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { CardapioList } from './cardapio-list';

describe('CardapioList', () => {
  let component: CardapioList;
  let fixture: ComponentFixture<CardapioList>;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CardapioList],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(CardapioList);
    component = fixture.componentInstance;
    fixture.detectChanges();

    const req = httpMock.expectOne('http://localhost:8080/api/receitas');
    req.flush([
      {
        id: 101,
        nome: 'X-Burger FichaChef',
        precoVenda: 28,
        quantidadeIngredientes: 3,
        disponivelParaPreparo: true,
      },
      {
        id: 102,
        nome: 'Filé à Parmegiana',
        precoVenda: 62.5,
        quantidadeIngredientes: 1,
        disponivelParaPreparo: false,
      },
    ]);

    await fixture.whenStable();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('calcula KPIs e filtra receitas por nome, ID e disponibilidade', () => {
    expect(component.totalPratos()).toBe(2);
    expect(component.totalDisponiveis()).toBe(1);
    expect(component.totalIndisponiveis()).toBe(1);

    component.termoBusca.set('#102');
    expect(component.receitasFiltradas().map((r) => r.id)).toEqual([102]);

    component.termoBusca.set('file');
    expect(component.receitasFiltradas().map((r) => r.id)).toEqual([102]);

    component.termoBusca.set('');
    component.filtroStatus.set('disponiveis');
    expect(component.receitasFiltradas().map((r) => r.id)).toEqual([101]);
  });

  it('carrega a ficha técnica completa ao abrir detalhes da receita', () => {
    component.onVerFicha(component.receitas()[0]);

    const req = httpMock.expectOne('http://localhost:8080/api/receitas/101');
    expect(req.request.method).toBe('GET');
    req.flush({
      id: 101,
      nome: 'X-Burger FichaChef',
      modoPreparo: 'Grelhar carne e montar no pão.',
      precoVenda: 28,
      disponivelParaPreparo: true,
      itens: [],
    });

    expect(component.receitaVisualizando()?.id).toBe(101);
  });
});
