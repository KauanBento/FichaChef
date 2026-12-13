import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Historico } from './historico';

describe('Historico', () => {
  let component: Historico;
  let fixture: ComponentFixture<Historico>;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Historico],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Historico);
    component = fixture.componentInstance;
    fixture.detectChanges();

    const request = httpMock.expectOne('http://localhost:8080/api/movimentacoes');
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
      {
        id: 7,
        ingredienteId: 1,
        nomeIngrediente: 'Pão de Brioche',
        unidadeMedida: 'UN',
        receitaId: null,
        nomeReceita: null,
        tipo: 'ENTRADA',
        quantidade: 20,
        saldoAnterior: 4,
        saldoPosterior: 24,
        observacao: 'Compra padaria',
        dataMovimentacao: '2026-12-10T09:30:00',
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

  it('exibe KPIs, movimentações e filtra por tipo e termo', () => {
    const html = fixture.nativeElement as HTMLElement;

    expect(html.textContent).toContain('Movimentações recentes');
    expect(html.textContent).toContain('X-Burger');
    expect(html.textContent).toContain('Carne Bovina');
    expect(html.textContent).toContain('−0,15 KG');
    expect(component.totalRegistros()).toBe(2);
    expect(component.totalPreparos()).toBe(1);
    expect(component.totalEntradas()).toBe(1);

    component.filtroTipo.set('ENTRADA');
    expect(component.movimentacoesFiltradas().map((item) => item.id)).toEqual([7]);

    component.filtroTipo.set('todos');
    component.termoBusca.set('padaria');
    expect(component.movimentacoesFiltradas().map((item) => item.id)).toEqual([7]);
  });

  it('mostra um estado vazio quando não há movimentações', () => {
    component.movimentacoes.set([]);
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('Nenhum prato preparado ainda.');
  });
});
