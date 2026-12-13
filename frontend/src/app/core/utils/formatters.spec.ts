import { HttpErrorResponse } from '@angular/common/http';
import {
  correspondeBuscaPorNomeOuId,
  formatarId,
  formatarMoeda,
  formatarQuantidade,
  normalizarTexto,
} from './formatters';
import { extrairMensagemErro } from './http-error.util';

describe('Utilitários do core', () => {
  it('formata IDs, quantidades e valores monetários em pt-BR', () => {
    expect(formatarId(3)).toBe('03');
    expect(formatarId(101)).toBe('101');
    expect(formatarQuantidade(0.15, 'KG')).toBe('0,15 KG');
    expect(formatarMoeda(28)).toContain('28,00');
  });

  it('normaliza acentos e faz busca por nome ou ID (com ou sem #)', () => {
    expect(normalizarTexto('Pão de Brioche')).toBe('pao de brioche');
    expect(correspondeBuscaPorNomeOuId('pao', 'Pão de Brioche', 1)).toBe(true);
    expect(correspondeBuscaPorNomeOuId('#01', 'Pão de Brioche', 1)).toBe(true);
    expect(correspondeBuscaPorNomeOuId('102', 'X-Burger', 102)).toBe(true);
    expect(correspondeBuscaPorNomeOuId('salada', 'X-Burger', 102)).toBe(false);
  });

  it('extrai mensagens de erro de campo e mensagem geral do backend', () => {
    const erroCampo = new HttpErrorResponse({
      status: 400,
      error: {
        mensagem: 'Erro de validação',
        campos: { precoVenda: 'O preço de venda deve ser maior que zero.' },
      },
    });
    expect(extrairMensagemErro(erroCampo, 'Fallback')).toBe(
      'O preço de venda deve ser maior que zero.',
    );

    const erroConflito = new HttpErrorResponse({
      status: 409,
      error: { mensagem: 'Ingrediente em uso na receita X-Burger.' },
    });
    expect(extrairMensagemErro(erroConflito, 'Fallback')).toBe(
      'Ingrediente em uso na receita X-Burger.',
    );
  });
});
