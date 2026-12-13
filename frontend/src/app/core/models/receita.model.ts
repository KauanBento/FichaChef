import { UnidadeMedida } from './ingrediente.model';

export interface ReceitaResumo {
  id: number;
  nome: string;
  precoVenda: number;
  quantidadeIngredientes: number;
  disponivelParaPreparo: boolean;
}

export interface ItemReceitaDetalhe {
  itemId: number;
  ingredienteId: number;
  nomeIngrediente: string;
  unidadeMedida: UnidadeMedida;
  quantidadeNecessaria: number;
  saldoEstoqueAtual: number;
  disponivel: boolean;
}

export interface ReceitaDetalhe {
  id: number;
  nome: string;
  modoPreparo: string;
  precoVenda: number;
  disponivelParaPreparo: boolean;
  criadoEm?: string;
  atualizadoEm?: string;
  itens: ItemReceitaDetalhe[];
}

export interface ItemReceitaRequest {
  ingredienteId: number;
  quantidade: number;
}

export interface ReceitaRequest {
  nome: string;
  modoPreparo: string;
  precoVenda: number;
  itens: ItemReceitaRequest[];
}

export interface PrepararPratoRequest {
  quantidadePorcoes: number;
}
