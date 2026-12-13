import { Component, input, output } from '@angular/core';
import { ReceitaDetalhe } from '../../../core/models/receita.model';
import { formatarId, formatarMoeda, formatarQuantidade } from '../../../core/utils/formatters';
import { ModalDialog } from '../../../shared/components/modal-dialog/modal-dialog';

@Component({
  selector: 'app-receita-detalhe-modal',
  imports: [ModalDialog],
  templateUrl: './receita-detalhe-modal.html',
  styleUrl: './receita-detalhe-modal.css',
})
export class ReceitaDetalheModal {
  readonly receita = input.required<ReceitaDetalhe>();
  readonly fechar = output<void>();
  readonly editar = output<ReceitaDetalhe>();
  readonly preparar = output<ReceitaDetalhe>();

  readonly formatarId = formatarId;
  readonly formatarMoeda = formatarMoeda;
  readonly formatarQuantidade = formatarQuantidade;
}
