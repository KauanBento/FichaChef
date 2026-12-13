import { HttpErrorResponse } from '@angular/common/http';

interface ApiErrorPayload {
  mensagem?: unknown;
  campos?: Record<string, unknown>;
}

/**
 * Extrai a mensagem amigável padronizada pelo GlobalExceptionHandler do backend
 * (incluindo detalhes de validação por campo quando presentes).
 */
export function extrairMensagemErro(erro: unknown, alternativa: string): string {
  if (!(erro instanceof HttpErrorResponse)) {
    return alternativa;
  }

  const corpo = erro.error as ApiErrorPayload | null | undefined;
  if (typeof corpo === 'object' && corpo !== null) {
    if (corpo.campos && typeof corpo.campos === 'object') {
      const errosCampos = Object.values(corpo.campos).filter(
        (valor): valor is string => typeof valor === 'string' && valor.trim().length > 0,
      );
      if (errosCampos.length > 0) {
        return errosCampos.join(' ');
      }
    }

    if (typeof corpo.mensagem === 'string' && corpo.mensagem.trim()) {
      return corpo.mensagem;
    }
  }

  return alternativa;
}
