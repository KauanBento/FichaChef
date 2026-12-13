export type UnidadeMedida = 'KG' | 'G' | 'L' | 'ML' | 'UN';

export const UNIDADES_MEDIDA: readonly UnidadeMedida[] = ['UN', 'KG', 'G', 'L', 'ML'];

export interface Ingrediente {
  id: number;
  nome: string;
  unidadeMedida: UnidadeMedida;
  saldoEstoque: number;
  estoqueMinimo: number;
  estoqueBaixo: boolean;
  criadoEm?: string;
  atualizadoEm?: string;
}

export interface ReceitaVinculada {
  receitaId: number;
  nomeReceita: string;
  quantidadeUtilizada: number;
}

export interface IngredienteDetalhe extends Ingrediente {
  receitasQueUtilizam: ReceitaVinculada[];
}

export interface IngredienteRequest {
  nome: string;
  unidadeMedida: UnidadeMedida;
  saldoInicial: number | null;
  estoqueMinimo: number;
}
