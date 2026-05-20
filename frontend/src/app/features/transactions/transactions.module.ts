import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

import { SharedModule } from '../../shared/shared.module';
import { IssueFormComponent } from './components/issue-form/issue-form.component';
import { TransactionListComponent } from './components/transaction-list/transaction-list.component';
import { TransactionsRoutingModule } from './transactions-routing.module';

@NgModule({
  declarations: [TransactionListComponent, IssueFormComponent],
  imports: [SharedModule, RouterModule, TransactionsRoutingModule],
})
export class TransactionsModule {}
