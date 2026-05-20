import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

import { SharedModule } from '../../shared/shared.module';
import { BookDetailComponent } from './components/book-detail/book-detail.component';
import { BookFormComponent } from './components/book-form/book-form.component';
import { BookListComponent } from './components/book-list/book-list.component';
import { BooksRoutingModule } from './books-routing.module';

@NgModule({
  declarations: [BookListComponent, BookFormComponent, BookDetailComponent],
  imports: [SharedModule, RouterModule, BooksRoutingModule],
})
export class BooksModule {}
