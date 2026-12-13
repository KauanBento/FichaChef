import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Ingrediente } from '../../../core/models/ingrediente.model';
import { MovimentacaoModal } from './movimentacao-modal';

describe('MovimentacaoModal', () => {
  let fixture: ComponentFixture<MovimentacaoModal>;
  let component: MovimentacaoModal;
  let httpMock: HttpTestingController;

  const ingredientesMock: Ingrediente[] = [
    {
      id: 2,
      nome: 'Carne Bovina',
      unidadeMedida: 'KG',
      saldoEstoque: 5,
      estoqueMinimo: 1,
      estoqueBaixo: false,
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MovimentacaoModal],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(MovimentacaoModal);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('ingredientes', ingredientesMock);
    fixture.componentRef.setInput('ingredientePreSelecionadoId', 2);
    fixture.detectChanges();
    await fixture.whenStable();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('exibe saldo previsto igual a 0 quando a saída zera o estoque', () => {
    component.onSelecionarTipo('SAIDA');
    component.quantidadeTexto.set('5');
    fixture.detectChanges();

    expect(component.saldoPrevisto()).toBe(0);
    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('0 KG');
  });

  it('bloqueia envio quando a saída deixaria o estoque negativo', () => {
    component.onSelecionarTipo('SAIDA');
    component.quantidadeTexto.set('6');
    component.salvar(new Event('submit'));

    expect(component.erro()).toContain('negativo');
    httpMock.expectNone('http://localhost:8080/api/movimentacoes');
  });

  it('envia movimentação válida para a API e emite evento registrada', () => {
    let emitidaId: number | null = null;
    component.registrada.subscribe((mov) => (emitidaId = mov.id));

    component.onSelecionarTipo('ENTRADA');
    component.quantidadeTexto.set('2.5');
    component.observacao.set('Compra semanal');
    component.salvar(new Event('submit'));

    const req = httpMock.expectOne('http://localhost:8080/api/movimentacoes');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({
      ingredienteId: 2,
      tipo: 'ENTRADA',
      quantidade: 2.5,
      observacao: 'Compra semanal',
    });
    req.flush({
      id: 15,
      ingredienteId: 2,
      nomeIngrediente: 'Carne Bovina',
      unidadeMedida: 'KG',
      receitaId: null,
      nomeReceita: null,
      tipo: 'ENTRADA',
      quantidade: 2.5,
      saldoAnterior: 5,
      saldoPosterior: 7.5,
      observacao: 'Compra semanal',
      dataMovimentacao: '2026-12-13T15:00:00',
    });

    expect(emitidaId).toBe(15);
  });
});
