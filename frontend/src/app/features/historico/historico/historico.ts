import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Ingrediente } from '../../../core/models/ingrediente.model';
import { Movimentacao, TipoMovimentacao } from '../../../core/models/movimentacao.model';
import { IngredienteService } from '../../../core/services/ingrediente.service';
import { MovimentacaoService } from '../../../core/services/movimentacao.service';
import { ToastService } from '../../../core/services/toast.service';
import {
  formatarDataHora,
  formatarQuantidade,
  normalizarTexto,
} from '../../../core/utils/formatters';
import { extrairMensagemErro } from '../../../core/utils/http-error.util';
import { MovimentacaoModal } from '../../../shared/components/movimentacao-modal/movimentacao-modal';
import { PageHeader } from '../../../shared/components/page-header/page-header';

type FiltroTipo = 'todos' | TipoMovimentacao;

@Component({
  selector: 'app-historico',
  imports: [PageHeader, MovimentacaoModal],
  templateUrl: './historico.html',
  styleUrl: './historico.css',
})
export class Historico implements OnInit {
  private readonly movimentacaoService = inject(MovimentacaoService);
  private readonly ingredienteService = inject(IngredienteService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly skeletonLinhas = [1, 2, 3, 4];

  readonly movimentacoes = signal<Movimentacao[]>([]);
  readonly ingredientes = signal<Ingrediente[]>([]);
  readonly termoBusca = signal('');
  readonly filtroTipo = signal<FiltroTipo>('todos');
  readonly carregando = signal(true);
  readonly carregandoIngredientes = signal(false);
  readonly erro = signal<string | null>(null);
  readonly modalMovimentacaoAberto = signal(false);

  // KPIs derivados
  readonly totalRegistros = computed(() => this.movimentacoes().length);
  readonly totalPreparos = computed(
    () => this.movimentacoes().filter((item) => item.tipo === 'PREPARO').length,
  );
  readonly totalEntradas = computed(
    () => this.movimentacoes().filter((item) => item.tipo === 'ENTRADA').length,
  );
  readonly badgeTotal = computed(() => {
    const total = this.totalRegistros();
    return total === 1 ? '1 registro' : `${total} registros`;
  });

  readonly movimentacoesFiltradas = computed(() => {
    const termo = normalizarTexto(this.termoBusca().trim());
    const tipo = this.filtroTipo();

    return this.movimentacoes().filter((item) => {
      const combinaTipo = tipo === 'todos' || item.tipo === tipo;
      if (!combinaTipo) {
        return false;
      }

      if (!termo) {
        return true;
      }

      const textos = [
        item.nomeIngrediente,
        item.nomeReceita ?? '',
        item.observacao ?? '',
        this.nomeTipo(item.tipo),
      ];
      return textos.some((valor) => normalizarTexto(valor).includes(termo));
    });
  });

  readonly formatarQuantidade = formatarQuantidade;
  readonly formatarData = formatarDataHora;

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

  onBuscar(evento: Event): void {
    this.termoBusca.set((evento.target as HTMLInputElement).value);
  }

  onFiltrarTipo(evento: Event): void {
    this.filtroTipo.set((evento.target as HTMLSelectElement).value as FiltroTipo);
  }

  limparFiltros(): void {
    this.termoBusca.set('');
    this.filtroTipo.set('todos');
  }

  abrirNovaMovimentacao(): void {
    this.carregandoIngredientes.set(true);
    this.ingredienteService
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (dados) => {
          this.carregandoIngredientes.set(false);
          if (dados.length === 0) {
            this.toastService.aviso(
              'Cadastre pelo menos um ingrediente antes de registrar uma movimentação.',
            );
            return;
          }
          this.ingredientes.set(dados);
          this.modalMovimentacaoAberto.set(true);
        },
        error: (err: HttpErrorResponse) => {
          this.carregandoIngredientes.set(false);
          this.toastService.erro(
            extrairMensagemErro(err, 'Não foi possível carregar os ingredientes para lançamento.'),
          );
        },
      });
  }

  onMovimentacaoRegistrada(nova: Movimentacao): void {
    this.modalMovimentacaoAberto.set(false);
    this.movimentacoes.update((lista) => [nova, ...lista]);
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

  isPositiva(item: Movimentacao): boolean {
    return item.tipo === 'ENTRADA' || (item.tipo === 'AJUSTE' && item.quantidade > 0);
  }

  formatarVariacao(item: Movimentacao): string {
    const sinal = this.isPositiva(item) ? '+' : '−';
    return `${sinal}${formatarQuantidade(Math.abs(item.quantidade), item.unidadeMedida)}`;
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

  classeTomTipo(tipo: TipoMovimentacao): string {
    switch (tipo) {
      case 'ENTRADA':
        return 'fc-tone-success';
      case 'PREPARO':
        return 'fc-tone-primary';
      case 'SAIDA':
        return 'fc-tone-danger';
      case 'AJUSTE':
        return 'fc-tone-warning';
    }
  }
}
