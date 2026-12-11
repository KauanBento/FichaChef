import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { IngredientesList } from './ingredientes-list';

describe('IngredientesList', () => {
  let component: IngredientesList;
  let fixture: ComponentFixture<IngredientesList>;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IngredientesList],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(IngredientesList);
    component = fixture.componentInstance;
    fixture.detectChanges();

    const request = httpMock.expectOne('http://localhost:8080/api/ingredientes');
    request.flush([
      {
        id: 1,
        nome: 'Pão de Brioche',
        unidadeMedida: 'UN',
        saldoEstoque: 24,
        estoqueMinimo: 5,
        estoqueBaixo: false,
      },
      {
        id: 2,
        nome: 'Queijo Cheddar',
        unidadeMedida: 'KG',
        saldoEstoque: 0.12,
        estoqueMinimo: 0.5,
        estoqueBaixo: true,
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

  it('calcula o resumo e filtra ingredientes por nome, ID e estoque', () => {
    expect(component.totalIngredientes()).toBe(2);
    expect(component.totalEstoqueEmDia()).toBe(1);
    expect(component.totalEstoqueBaixo()).toBe(1);

    component.termoBusca.set('pao');
    expect(component.ingredientesFiltrados().map((ingrediente) => ingrediente.id)).toEqual([1]);

    component.termoBusca.set('#02');
    expect(component.ingredientesFiltrados().map((ingrediente) => ingrediente.id)).toEqual([2]);

    component.termoBusca.set('');
    component.filtroEstoque.set('baixo');
    expect(component.ingredientesFiltrados().map((ingrediente) => ingrediente.id)).toEqual([2]);
  });
});
