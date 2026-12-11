import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Historico } from './historico';

describe('Historico', () => {
  let component: Historico;
  let fixture: ComponentFixture<Historico>;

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
    ]);
    await fixture.whenStable();
  });

  let httpMock: HttpTestingController;

  afterEach(() => {
    httpMock.verify();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('mostra o preparo e os detalhes da movimentação retornada pela API', () => {
    const html = fixture.nativeElement as HTMLElement;

    expect(html.textContent).toContain('Movimentações recentes');
    expect(html.textContent).toContain('X-Burger');
    expect(html.textContent).toContain('Carne Bovina');
    expect(html.textContent).toContain('−0,15 KG');
    expect(html.textContent).toContain('Preparo');
  });

  it('mostra um estado vazio quando não há movimentações', () => {
    component.movimentacoes.set([]);
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('Nenhum prato preparado ainda.');
  });
});
