import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Movimentacao, TipoMovimentacao } from '../../../core/models/movimentacao.model';
import { MovimentacaoService } from '../../../core/services/movimentacao.service';

@Component({
  selector: 'app-historico',
  imports: [],
  templateUrl: './historico.html',
  styleUrl: './historico.css',
})
export class Historico implements OnInit {
  private readonly movimentacaoService = inject(MovimentacaoService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formatadorQuantidade = new Intl.NumberFormat('pt-BR', {
    maximumFractionDigits: 3,
  });
  private readonly formatadorData = new Intl.DateTimeFormat('pt-BR', {
    dateStyle: 'short',
    timeStyle: 'short',
  });

  readonly movimentacoes = signal<Movimentacao[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    this.carregarHistorico();
  }

  carregarHistorico(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.movimentacaoService
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (dados) => {
          this.movimentacoes.set(dados);
          this.carregando.set(false);
        },
        error: () => {
          this.erro.set(
            'Não foi possível carregar o histórico. Verifique se a API está em execução e tente novamente.',
          );
          this.carregando.set(false);
        },
      });
  }

  nomeTipo(tipo: TipoMovimentacao): string {
    switch (tipo) {
      case 'ENTRADA':
        return 'Entrada';
      case 'SAIDA':
        return 'Saída';
      case 'PREPARO':
        return 'Preparo';
      case 'AJUSTE':
        return 'Ajuste';
    }
  }

  formatarQuantidade(quantidade: number, unidade: string): string {
    return `${this.formatadorQuantidade.format(quantidade)} ${unidade}`;
  }

  formatarVariacao(item: Movimentacao): string {
    const sinal =
      item.tipo === 'ENTRADA' || (item.tipo === 'AJUSTE' && item.quantidade > 0) ? '+' : '−';
    return `${sinal}${this.formatarQuantidade(Math.abs(item.quantidade), item.unidadeMedida)}`;
  }

  formatarData(data: string): string {
    return this.formatadorData.format(new Date(data));
  }

  identificacao(item: Movimentacao): string {
    return item.tipo === 'PREPARO' ? (item.nomeReceita ?? 'Preparo de receita') : item.nomeIngrediente;
  }

  detalhe(item: Movimentacao): string {
    if (item.tipo === 'PREPARO') {
      return `${item.nomeIngrediente} utilizado`;
    }

    return item.observacao || this.nomeTipo(item.tipo);
  }
}
