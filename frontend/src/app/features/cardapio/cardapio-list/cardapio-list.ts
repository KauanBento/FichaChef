import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReceitaDetalhe, ReceitaResumo } from '../../../core/models/receita.model';
import { ReceitaService } from '../../../core/services/receita.service';
import { ToastService } from '../../../core/services/toast.service';
import {
  correspondeBuscaPorNomeOuId,
  formatarId,
  formatarMoeda,
} from '../../../core/utils/formatters';
import { extrairMensagemErro } from '../../../core/utils/http-error.util';
import { ConfirmDialog } from '../../../shared/components/confirm-dialog/confirm-dialog';
import { PageHeader } from '../../../shared/components/page-header/page-header';
import { PrepararPratoModal } from '../preparar-prato-modal/preparar-prato-modal';
import { ReceitaDetalheModal } from '../receita-detalhe-modal/receita-detalhe-modal';
import { ReceitaFormModal } from '../receita-form-modal/receita-form-modal';

type FiltroDisponibilidade = 'todos' | 'disponiveis' | 'insuficientes';

@Component({
  selector: 'app-cardapio-list',
  imports: [
    PageHeader,
    ConfirmDialog,
    ReceitaFormModal,
    ReceitaDetalheModal,
    PrepararPratoModal,
  ],
  templateUrl: './cardapio-list.html',
  styleUrl: './cardapio-list.css',
})
export class CardapioList implements OnInit {
  private readonly receitaService = inject(ReceitaService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly skeletonLinhas = [1, 2, 3, 4, 5];

  readonly receitas = signal<ReceitaResumo[]>([]);
  readonly termoBusca = signal('');
  readonly filtroStatus = signal<FiltroDisponibilidade>('todos');
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly carregandoAcaoId = signal<number | null>(null);

  // Controle dos modais
  readonly modalFormAberto = signal(false);
  readonly receitaEditando = signal<ReceitaDetalhe | null>(null);
  readonly receitaVisualizando = signal<ReceitaDetalhe | null>(null);
  readonly receitaPreparando = signal<ReceitaDetalhe | null>(null);
  readonly receitaExcluindo = signal<ReceitaResumo | null>(null);
  readonly excluindo = signal(false);

  // KPIs derivados
  readonly totalPratos = computed(() => this.receitas().length);
  readonly totalDisponiveis = computed(
    () => this.receitas().filter((receita) => receita.disponivelParaPreparo).length,
  );
  readonly totalIndisponiveis = computed(
    () => this.receitas().filter((receita) => !receita.disponivelParaPreparo).length,
  );
  readonly badgeTotal = computed(() => {
    const total = this.totalPratos();
    return total === 1 ? '1 prato' : `${total} pratos`;
  });

  readonly receitasFiltradas = computed(() => {
    const termo = this.termoBusca();
    const status = this.filtroStatus();

    return this.receitas().filter((receita) => {
      const combinaBusca = correspondeBuscaPorNomeOuId(termo, receita.nome, receita.id);
      const combinaStatus =
        status === 'todos' ||
        (status === 'disponiveis' && receita.disponivelParaPreparo) ||
        (status === 'insuficientes' && !receita.disponivelParaPreparo);

      return combinaBusca && combinaStatus;
    });
  });

  readonly formatarId = formatarId;
  readonly formatarPreco = formatarMoeda;

  ngOnInit(): void {
    this.carregarReceitas();
  }

  carregarReceitas(exibirSkeleton = true): void {
    if (exibirSkeleton) {
      this.carregando.set(true);
    }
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
    this.termoBusca.set((evento.target as HTMLInputElement).value);
  }

  onFiltrarStatus(evento: Event): void {
    this.filtroStatus.set((evento.target as HTMLSelectElement).value as FiltroDisponibilidade);
  }

  limparFiltros(): void {
    this.termoBusca.set('');
    this.filtroStatus.set('todos');
  }

  formatarIngredientes(quantidade: number): string {
    return quantidade === 1 ? '1 item' : `${quantidade} itens`;
  }

  onCadastrar(): void {
    this.receitaEditando.set(null);
    this.modalFormAberto.set(true);
  }

  onVerFicha(receita: ReceitaResumo): void {
    this.buscarDetalhesParaAcao(receita.id, (detalhe) => {
      this.receitaVisualizando.set(detalhe);
    });
  }

  onEditar(receita: ReceitaResumo): void {
    this.buscarDetalhesParaAcao(receita.id, (detalhe) => {
      this.receitaEditando.set(detalhe);
      this.modalFormAberto.set(true);
    });
  }

  onPreparar(receita: ReceitaResumo): void {
    if (!receita.disponivelParaPreparo) {
      return;
    }

    this.buscarDetalhesParaAcao(receita.id, (detalhe) => {
      this.receitaPreparando.set(detalhe);
    });
  }

  abrirEdicaoPeloDetalhe(detalhe: ReceitaDetalhe): void {
    this.receitaVisualizando.set(null);
    this.receitaEditando.set(detalhe);
    this.modalFormAberto.set(true);
  }

  abrirPreparoPeloDetalhe(detalhe: ReceitaDetalhe): void {
    this.receitaVisualizando.set(null);
    this.receitaPreparando.set(detalhe);
  }

  onReceitaSalva(): void {
    this.modalFormAberto.set(false);
    this.receitaEditando.set(null);
    this.carregarReceitas(false);
  }

  onPratoPreparado(): void {
    this.receitaPreparando.set(null);
    this.carregarReceitas(false);
  }

  solicitarExclusao(receita: ReceitaResumo): void {
    this.receitaExcluindo.set(receita);
  }

  mensagemExclusao(receita: ReceitaResumo): string {
    return `Deseja excluir a receita "${receita.nome}" (#${formatarId(receita.id)})? Os ingredientes permanecerão intactos no catálogo.`;
  }

  confirmarExclusao(): void {
    const alvo = this.receitaExcluindo();
    if (!alvo) {
      return;
    }

    this.excluindo.set(true);
    this.erro.set(null);

    this.receitaService
      .excluir(alvo.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.receitas.update((lista) => lista.filter((item) => item.id !== alvo.id));
          this.excluindo.set(false);
          this.receitaExcluindo.set(null);
          this.toastService.sucesso(`Receita "${alvo.nome}" excluída do cardápio.`);
        },
        error: (err: HttpErrorResponse) => {
          this.excluindo.set(false);
          this.receitaExcluindo.set(null);
          const mensagem = extrairMensagemErro(
            err,
            `Não foi possível excluir "${alvo.nome}". Tente novamente em instantes.`,
          );
          this.erro.set(mensagem);
          this.toastService.erro(mensagem);
        },
      });
  }

  private buscarDetalhesParaAcao(id: number, aoCarregar: (detalhe: ReceitaDetalhe) => void): void {
    this.carregandoAcaoId.set(id);
    this.erro.set(null);

    this.receitaService
      .buscarPorId(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (detalhe) => {
          this.carregandoAcaoId.set(null);
          aoCarregar(detalhe);
        },
        error: (err: HttpErrorResponse) => {
          this.carregandoAcaoId.set(null);
          const mensagem = extrairMensagemErro(
            err,
            'Não foi possível carregar os detalhes da receita.',
          );
          this.erro.set(mensagem);
          this.toastService.erro(mensagem);
        },
      });
  }
}
