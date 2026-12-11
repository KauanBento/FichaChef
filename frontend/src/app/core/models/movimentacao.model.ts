import { UnidadeMedida } from './ingrediente.model';

export type TipoMovimentacao = 'ENTRADA' | 'SAIDA' | 'PREPARO' | 'AJUSTE';

export interface Movimentacao {
  id: number;
  ingredienteId: number;
  nomeIngrediente: string;
  unidadeMedida: UnidadeMedida;
  receitaId: number | null;
  nomeReceita: string | null;
  tipo: TipoMovimentacao;
  quantidade: number;
  saldoAnterior: number;
  saldoPosterior: number;
  observacao: string | null;
  dataMovimentacao: string;
}
