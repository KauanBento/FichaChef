import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CardapioList } from './cardapio-list';

describe('CardapioList', () => {
  let component: CardapioList;
  let fixture: ComponentFixture<CardapioList>;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CardapioList],
      providers: [provideHttpClient(), provideHttpClientTesting()],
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

  it('deve calcular KPIs e filtrar receitas por nome e ID', () => {
    expect(component.totalPratos()).toBe(2);
    expect(component.totalDisponiveis()).toBe(1);
    expect(component.totalIndisponiveis()).toBe(1);

    component.termoBusca.set('#102');
    expect(component.receitasFiltradas().length).toBe(1);
    expect(component.receitasFiltradas()[0].nome).toBe('Filé à Parmegiana');

    component.termoBusca.set('burger');
    expect(component.receitasFiltradas().length).toBe(1);
    expect(component.receitasFiltradas()[0].id).toBe(101);
  });
});
