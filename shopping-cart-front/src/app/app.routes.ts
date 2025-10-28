import { Routes } from '@angular/router';

/**
 * Application routes using Angular 17 standalone routing
 * Simple single-page application structure
 */
export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./components/shopping-cart/shopping-cart.component')
      .then(c => c.ShoppingCartComponent),
    title: 'Shopping Cart'
  },
  {
    path: '**',
    redirectTo: ''
  }
];