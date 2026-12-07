import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReceitaResumo } from '../../../core/models/receita.model';
import { ReceitaService } from '../../../core/services/receita.service';

@Component({
  selector: 'app-cardapio-list',
  imports: [],
  templateUrl: './cardapio-list.html',
  styleUrl: './cardapio-list.css',
})
export class CardapioList implements OnInit {
  private readonly receitaService = inject(ReceitaService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly formatadorMoeda = new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  });

  // Estado reativo da tela via Signals
  readonly receitas = signal<ReceitaResumo[]>([]);
  readonly termoBusca = signal('');
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly excluindoId = signal<number | null>(null);

  // Linhas de apoio para o skeleton durante o carregamento
  readonly skeletonLinhas = [1, 2, 3, 4, 5];

  // KPIs derivados automaticamente da lista carregada
  readonly totalPratos = computed(() => this.receitas().length);
  readonly totalDisponiveis = computed(
    () => this.receitas().filter((receita) => receita.disponivelParaPreparo).length,
  );
  readonly totalIndisponiveis = computed(
    () => this.receitas().filter((receita) => !receita.disponivelParaPreparo).length,
  );

  // Filtro instantâneo por nome (sem acento/maiúsculas) ou ID (com ou sem '#')
  readonly receitasFiltradas = computed(() => {
    const termoBruto = this.termoBusca().trim();
    if (!termoBruto) {
      return this.receitas();
    }

    const termoNormalizado = this.normalizarTexto(termoBruto);
    const termoId = termoBruto.replace(/^#/, '');

    return this.receitas().filter((receita) => {
      const correspondeNome = this.normalizarTexto(receita.nome).includes(termoNormalizado);
      const correspondeId = termoId.length > 0 && String(receita.id).includes(termoId);
      return correspondeNome || correspondeId;
    });
  });

  ngOnInit(): void {
    this.carregarReceitas();
  }

  carregarReceitas(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.receitaService
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (dados) => {
          this.receitas.set(dados);
          this.carregando.set(false);
        },
        error: () => {
          this.erro.set(
            'Não foi possível conectar ao servidor do FichaChef. Verifique se a API está em execução e tente novamente.',
          );
          this.carregando.set(false);
        },
      });
  }

  onBuscar(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    this.termoBusca.set(input.value);
  }

  limparBusca(): void {
    this.termoBusca.set('');
  }

  formatarPreco(valor: number): string {
    return this.formatadorMoeda.format(valor);
  }

  formatarIngredientes(quantidade: number): string {
    return quantidade === 1 ? '1 item' : `${quantidade} itens`;
  }

  // Ganchos limpos para os modais/telas das próximas etapas
  onCadastrar(): void {
    // TODO: abrir modal ou navegar para o formulário de cadastro de receita
    console.info('Ação: cadastrar nova receita');
  }

  onPreparar(receita: ReceitaResumo): void {
    if (!receita.disponivelParaPreparo) {
      return;
    }

    // TODO: abrir modal de preparo de porções com baixa automática de estoque
    console.info('Ação: preparar receita', receita);
  }

  onVerFicha(receita: ReceitaResumo): void {
    // TODO: abrir visualização da ficha técnica completa da receita
    console.info('Ação: ver ficha técnica', receita);
  }

  onEditar(receita: ReceitaResumo): void {
    // TODO: abrir formulário de edição da receita
    console.info('Ação: editar receita', receita);
  }

  onExcluir(receita: ReceitaResumo): void {
    const confirmado = window.confirm(
      `Deseja realmente excluir a receita "${receita.nome}" (#${receita.id})? Os ingredientes permanecerão intactos no catálogo.`,
    );

    if (!confirmado) {
      return;
    }

    this.excluindoId.set(receita.id);
    this.erro.set(null);

    this.receitaService
      .excluir(receita.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.receitas.update((lista) => lista.filter((item) => item.id !== receita.id));
          this.excluindoId.set(null);
        },
        error: () => {
          this.erro.set(
            `Não foi possível excluir "${receita.nome}". Tente novamente em instantes.`,
          );
          this.excluindoId.set(null);
        },
      });
  }

  private normalizarTexto(texto: string): string {
    return texto
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase();
  }
}
