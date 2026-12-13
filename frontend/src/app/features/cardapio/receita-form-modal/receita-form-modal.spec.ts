import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ReceitaDetalhe } from '../../../core/models/receita.model';
import { ReceitaFormModal } from './receita-form-modal';

describe('ReceitaFormModal', () => {
  let fixture: ComponentFixture<ReceitaFormModal>;
  let component: ReceitaFormModal;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReceitaFormModal],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ReceitaFormModal);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('pré-seleciona o ingrediente salvo no modo de edição após carregar o catálogo', async () => {
    const receitaExistente: ReceitaDetalhe = {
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
          saldoEstoqueAtual: 5,
          disponivel: true,
        },
      ],
    };

    fixture.componentRef.setInput('receitaEditando', receitaExistente);
    fixture.detectChanges();

    const req = httpMock.expectOne('http://localhost:8080/api/ingredientes');
    req.flush([
      {
        id: 1,
        nome: 'Pão de Brioche',
        unidadeMedida: 'UN',
        saldoEstoque: 10,
        estoqueMinimo: 2,
        estoqueBaixo: false,
      },
      {
        id: 2,
        nome: 'Carne Bovina',
        unidadeMedida: 'KG',
        saldoEstoque: 5,
        estoqueMinimo: 1,
        estoqueBaixo: false,
      },
    ]);
    fixture.detectChanges();
    await fixture.whenStable();

    const select = (fixture.nativeElement as HTMLElement).querySelector('select') as HTMLSelectElement;
    expect(select.value).toBe('2');
  });

  it('impede salvar receita com o mesmo ingrediente duplicado', async () => {
    fixture.detectChanges();
    const req = httpMock.expectOne('http://localhost:8080/api/ingredientes');
    req.flush([
      {
        id: 1,
        nome: 'Pão de Brioche',
        unidadeMedida: 'UN',
        saldoEstoque: 10,
        estoqueMinimo: 2,
        estoqueBaixo: false,
      },
    ]);
    await fixture.whenStable();

    component.nome.set('Burger Duplo');
    component.precoVenda.set('30');
    component.modoPreparo.set('Montar tudo.');
    component.itens.set([
      { chave: 1, ingredienteId: 1, quantidade: '1' },
      { chave: 2, ingredienteId: 1, quantidade: '2' },
    ]);

    component.salvar(new Event('submit'));

    expect(component.erro()).toContain('mesmo ingrediente duas vezes');
    httpMock.expectNone('http://localhost:8080/api/receitas');
  });
});
