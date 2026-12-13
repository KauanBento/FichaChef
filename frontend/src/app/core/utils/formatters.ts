const formatadorMoeda = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
});

const formatadorQuantidade = new Intl.NumberFormat('pt-BR', {
  maximumFractionDigits: 3,
});

const formatadorDataHora = new Intl.DateTimeFormat('pt-BR', {
  dateStyle: 'short',
  timeStyle: 'short',
});

export function formatarMoeda(valor: number): string {
  return formatadorMoeda.format(valor);
}

export function formatarNumero(valor: number): string {
  return formatadorQuantidade.format(valor);
}

export function formatarQuantidade(quantidade: number, unidade: string): string {
  return `${formatadorQuantidade.format(quantidade)} ${unidade}`;
}

export function formatarDataHora(dataIso: string): string {
  return formatadorDataHora.format(new Date(dataIso));
}

export function formatarId(id: number): string {
  return String(id).padStart(2, '0');
}

export function normalizarTexto(texto: string): string {
  return texto
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase();
}

export function correspondeBuscaPorNomeOuId(
  termoBruto: string,
  nome: string,
  id: number,
): boolean {
  const limpo = termoBruto.trim();
  if (!limpo) {
    return true;
  }

  const termoNormalizado = normalizarTexto(limpo);
  const termoId = limpo.replace(/^#/, '');

  const correspondeNome = normalizarTexto(nome).includes(termoNormalizado);
  const correspondeId =
    termoId.length > 0 &&
    (String(id).includes(termoId) || formatarId(id).includes(termoId));

  return correspondeNome || correspondeId;
}
