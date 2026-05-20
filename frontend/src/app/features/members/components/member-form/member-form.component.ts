import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { NotificationService } from '../../../../core/services/notification.service';
import { MemberRequest } from '../../models/member.model';
import { MemberService } from '../../services/member.service';

@Component({
  selector: 'app-member-form',
  templateUrl: './member-form.component.html',
})
export class MemberFormComponent implements OnInit {
  form!: FormGroup;
  memberId: number | null = null;
  loading = false;
  submitting = false;

  constructor(
    private readonly fb: FormBuilder,
    private readonly memberService: MemberService,
    private readonly notifications: NotificationService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
  ) {}

  get isEdit(): boolean {
    return this.memberId !== null;
  }

  ngOnInit(): void {
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(128)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.memberId = Number(idParam);
      this.loading = true;
      this.memberService.get(this.memberId).subscribe({
        next: (m) => {
          this.form.patchValue({ name: m.name, email: m.email });
          this.loading = false;
        },
        error: () => {
          this.loading = false;
          this.router.navigate(['/members']);
        },
      });
    }
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const payload: MemberRequest = this.form.value;
    this.submitting = true;
    const obs$ = this.isEdit
      ? this.memberService.update(this.memberId!, payload)
      : this.memberService.create(payload);
    obs$.subscribe({
      next: () => {
        this.notifications.success(this.isEdit ? 'Member updated.' : 'Member created.');
        this.router.navigate(['/members']);
      },
      error: () => (this.submitting = false),
    });
  }

  cancel(): void {
    this.router.navigate(['/members']);
  }
}
