import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Ingrediente, IngredienteRequest, UnidadeMedida } from '../../../core/models/ingrediente.model';
import { IngredienteService } from '../../../core/services/ingrediente.service';

type FiltroEstoque = 'todos' | 'em-dia' | 'baixo';

@Component({
  selector: 'app-ingredientes-list',
  imports: [],
  templateUrl: './ingredientes-list.html',
  styleUrl: './ingredientes-list.css',
})
export class IngredientesList implements OnInit {
  private readonly ingredienteService = inject(IngredienteService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formatadorQuantidade = new Intl.NumberFormat('pt-BR', {
    maximumFractionDigits: 3,
  });

  readonly unidadesMedida: UnidadeMedida[] = ['UN', 'KG', 'G', 'L', 'ML'];
  readonly skeletonLinhas = [1, 2, 3, 4, 5];
  readonly ingredientes = signal<Ingrediente[]>([]);
  readonly termoBusca = signal('');
  readonly filtroEstoque = signal<FiltroEstoque>('todos');
  readonly carregando = signal(true);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly erroFormulario = signal<string | null>(null);
  readonly modalAberto = signal(false);
  readonly ingredienteEditando = signal<Ingrediente | null>(null);
  readonly excluindoId = signal<number | null>(null);
  readonly totalIngredientes = computed(() => this.ingredientes().length);
  readonly totalEstoqueEmDia = computed(
    () => this.ingredientes().filter((ingrediente) => !ingrediente.estoqueBaixo).length,
  );
  readonly totalEstoqueBaixo = computed(
    () => this.ingredientes().filter((ingrediente) => ingrediente.estoqueBaixo).length,
  );
  readonly ingredientesFiltrados = computed(() => {
    const termo = this.normalizarTexto(this.termoBusca().trim());
    const filtro = this.filtroEstoque();

    return this.ingredientes().filter((ingrediente) => {
      const combinaBusca =
        !termo ||
        this.normalizarTexto(ingrediente.nome).includes(termo) ||
        this.formatarId(ingrediente.id).includes(termo.replace(/^#/, ''));
      const combinaEstoque =
        filtro === 'todos' ||
        (filtro === 'baixo' && ingrediente.estoqueBaixo) ||
        (filtro === 'em-dia' && !ingrediente.estoqueBaixo);

      return combinaBusca && combinaEstoque;
    });
  });

  ngOnInit(): void {
    this.carregarIngredientes();
  }

  carregarIngredientes(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.ingredienteService
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (dados) => {
          this.ingredientes.set(dados);
          this.carregando.set(false);
        },
        error: () => {
          this.erro.set(
            'Não foi possível carregar os ingredientes. Verifique se a API está em execução e tente novamente.',
          );
          this.carregando.set(false);
        },
      });
  }

  onBuscar(evento: Event): void {
    this.termoBusca.set((evento.target as HTMLInputElement).value);
  }

  onFiltrar(evento: Event): void {
    this.filtroEstoque.set((evento.target as HTMLSelectElement).value as FiltroEstoque);
  }

  abrirCadastro(): void {
    this.ingredienteEditando.set(null);
    this.erroFormulario.set(null);
    this.modalAberto.set(true);
  }

  abrirEdicao(ingrediente: Ingrediente): void {
    this.ingredienteEditando.set(ingrediente);
    this.erroFormulario.set(null);
    this.modalAberto.set(true);
  }

  fecharModal(): void {
    if (!this.salvando()) {
      this.modalAberto.set(false);
      this.erroFormulario.set(null);
    }
  }

  salvar(evento: Event): void {
    evento.preventDefault();
    const form = evento.target as HTMLFormElement;

    if (!form.reportValidity()) {
      return;
    }

    const campos = new FormData(form);
    const nome = String(campos.get('nome') ?? '').trim();
    const unidade = campos.get('unidadeMedida');
    const saldo = Number(campos.get('saldoInicial'));
    const estoqueMinimo = Number(campos.get('estoqueMinimo'));

    if (
      !nome ||
      typeof unidade !== 'string' ||
      !this.unidadesMedida.includes(unidade as UnidadeMedida) ||
      !Number.isFinite(saldo) ||
      !Number.isFinite(estoqueMinimo) ||
      saldo < 0 ||
      estoqueMinimo < 0
    ) {
      this.erroFormulario.set('Confira os campos e informe valores iguais ou maiores que zero.');
      return;
    }

    const ingredienteAtual = this.ingredienteEditando();
    const dados: IngredienteRequest = {
      nome,
      unidadeMedida: unidade as UnidadeMedida,
      saldoInicial: ingredienteAtual ? null : saldo,
      estoqueMinimo,
    };

    this.salvando.set(true);
    this.erroFormulario.set(null);
    this.erro.set(null);

    const requisicao = ingredienteAtual
      ? this.ingredienteService.atualizar(ingredienteAtual.id, dados)
      : this.ingredienteService.cadastrar(dados);

    requisicao.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (salvo) => {
        this.ingredientes.update((lista) =>
          [...lista.filter((item) => item.id !== salvo.id), salvo].sort((a, b) =>
            a.nome.localeCompare(b.nome, 'pt-BR'),
          ),
        );
        this.salvando.set(false);
        this.modalAberto.set(false);
      },
      error: (erro: HttpErrorResponse) => {
        this.erroFormulario.set(this.mensagemErro(erro, 'Não foi possível salvar o ingrediente.'));
        this.salvando.set(false);
      },
    });
  }

  onExcluir(ingrediente: Ingrediente): void {
    if (!window.confirm(`Deseja excluir o ingrediente "${ingrediente.nome}"?`)) {
      return;
    }

    this.excluindoId.set(ingrediente.id);
    this.erro.set(null);
    this.ingredienteService
      .excluir(ingrediente.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.ingredientes.update((lista) => lista.filter((item) => item.id !== ingrediente.id));
          this.excluindoId.set(null);
        },
        error: (erro: HttpErrorResponse) => {
          this.erro.set(
            this.mensagemErro(
              erro,
              `Não foi possível excluir "${ingrediente.nome}". Ele pode estar vinculado a receitas ou movimentações de estoque.`,
            ),
          );
          this.excluindoId.set(null);
        },
      });
  }

  limparBusca(): void {
    this.termoBusca.set('');
  }

  formatarId(id: number): string {
    return String(id).padStart(2, '0');
  }

  formatarQuantidade(quantidade: number, unidade: UnidadeMedida): string {
    return `${this.formatadorQuantidade.format(quantidade)} ${unidade}`;
  }

  private normalizarTexto(texto: string): string {
    return texto
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase();
  }

  private mensagemErro(erro: HttpErrorResponse, alternativa: string): string {
    const corpo: unknown = erro.error;
    if (typeof corpo === 'object' && corpo !== null && 'mensagem' in corpo) {
      const mensagem = corpo.mensagem;
      if (typeof mensagem === 'string' && mensagem.trim()) {
        return mensagem;
      }
    }

    return alternativa;
  }
}
