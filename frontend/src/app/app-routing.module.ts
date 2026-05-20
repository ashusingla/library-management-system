import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

/**
 * Top-level routes — each feature module is lazy-loaded so the initial
 * bundle stays small. This pattern scales well: adding "reservations" or
 * "fines" tomorrow is just another lazy entry here.
 */
const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  {
    path: 'dashboard',
    loadChildren: () =>
      import('./features/dashboard/dashboard.module').then((m) => m.DashboardModule),
  },
  {
    path: 'books',
    loadChildren: () => import('./features/books/books.module').then((m) => m.BooksModule),
  },
  {
    path: 'members',
    loadChildren: () => import('./features/members/members.module').then((m) => m.MembersModule),
  },
  {
    path: 'transactions',
    loadChildren: () =>
      import('./features/transactions/transactions.module').then((m) => m.TransactionsModule),
  },
  { path: '**', redirectTo: 'dashboard' },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
