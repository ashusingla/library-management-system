import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { MemberFormComponent } from './components/member-form/member-form.component';
import { MemberListComponent } from './components/member-list/member-list.component';

const routes: Routes = [
  { path: '', component: MemberListComponent },
  { path: 'new', component: MemberFormComponent },
  { path: ':id/edit', component: MemberFormComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class MembersRoutingModule {}
