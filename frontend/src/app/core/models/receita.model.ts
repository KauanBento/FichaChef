/**
 * Espelha exatamente o ReceitaResumoResponseDTO retornado pelo backend Spring Boot.
 */
export interface ReceitaResumo {
  id: number;
  nome: string;
  precoVenda: number;
  quantidadeIngredientes: number;
  disponivelParaPreparo: boolean;
}
