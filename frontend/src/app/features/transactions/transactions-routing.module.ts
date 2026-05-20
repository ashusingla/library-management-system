import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { IssueFormComponent } from './components/issue-form/issue-form.component';
import { TransactionListComponent } from './components/transaction-list/transaction-list.component';

const routes: Routes = [
  { path: '', component: TransactionListComponent },
  { path: 'issue', component: IssueFormComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class TransactionsRoutingModule {}
