export type UnidadeMedida = 'KG' | 'G' | 'L' | 'ML' | 'UN';

export interface Ingrediente {
  id: number;
  nome: string;
  unidadeMedida: UnidadeMedida;
  saldoEstoque: number;
  estoqueMinimo: number;
  estoqueBaixo: boolean;
}

export interface IngredienteRequest {
  nome: string;
  unidadeMedida: UnidadeMedida;
  saldoInicial: number | null;
  estoqueMinimo: number;
}
