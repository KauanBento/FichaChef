import { Routes } from '@angular/router';
import { MainLayout } from './shared/components/main-layout/main-layout';
import { CardapioList } from './features/cardapio/cardapio-list/cardapio-list';
import { IngredientesList } from './features/ingredientes/ingredientes-list/ingredientes-list';
import { Historico } from './features/historico/historico/historico';

export const routes: Routes = [
  {
    path: '',
    component: MainLayout,
    children: [
        {
            path: '',
            redirectTo: 'cardapio',
            pathMatch: 'full'
        },
        {
            path: 'ingredientes',
            component: IngredientesList
        },
        {
            path: 'historico',
            component: Historico
        },
        {
            path: 'cardapio',
            component: CardapioList
        }
    ],
  },
  { path: '**', redirectTo: 'cardapio' }
];
