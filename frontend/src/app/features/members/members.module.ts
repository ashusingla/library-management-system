import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

import { SharedModule } from '../../shared/shared.module';
import { MemberFormComponent } from './components/member-form/member-form.component';
import { MemberListComponent } from './components/member-list/member-list.component';
import { MembersRoutingModule } from './members-routing.module';

@NgModule({
  declarations: [MemberListComponent, MemberFormComponent],
  imports: [SharedModule, RouterModule, MembersRoutingModule],
})
export class MembersModule {}
