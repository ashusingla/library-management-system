import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormControl } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';

import { NotificationService } from '../../../../core/services/notification.service';
import { Member } from '../../models/member.model';
import { MemberService } from '../../services/member.service';

@Component({
  selector: 'app-member-list',
  templateUrl: './member-list.component.html',
})
export class MemberListComponent implements OnInit, OnDestroy {
  readonly search = new FormControl<string>('', { nonNullable: true });

  members: Member[] = [];
  loading = false;

  page = 0;
  size = 10;
  totalElements = 0;
  totalPages = 0;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly memberService: MemberService,
    private readonly notifications: NotificationService,
  ) {}

  ngOnInit(): void {
    this.search.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntil(this.destroy$))
      .subscribe(() => {
        this.page = 0;
        this.load();
      });
    this.load();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  load(): void {
    this.loading = true;
    this.memberService.list(this.search.value, this.page, this.size).subscribe({
      next: (resp) => {
        this.members = resp.content;
        this.totalElements = resp.totalElements;
        this.totalPages = resp.totalPages;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  changePage(p: number): void {
    if (p < 0 || p >= this.totalPages) return;
    this.page = p;
    this.load();
  }

  toggleStatus(member: Member): void {
    const obs$ = member.status === 'ACTIVE'
      ? this.memberService.deactivate(member.id)
      : this.memberService.activate(member.id);
    obs$.subscribe({
      next: (updated) => {
        Object.assign(member, updated);
        this.notifications.success(`Member ${updated.status === 'ACTIVE' ? 'activated' : 'deactivated'}.`);
      },
    });
  }
}
