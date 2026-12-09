import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { distinctUntilChanged, finalize, map, Observable, of, startWith, Subject, switchMap, tap } from 'rxjs';
import { LoanApiService } from '../loan-api.service';
import { Loan, loanStatusLabels } from '../loan.models';
import { loadPage, loadingPage, problemMessage } from '../page-request';

@Component({ imports: [DatePipe, ReactiveFormsModule, RouterLink], templateUrl: './loan-details.page.html' })
export class LoanDetailsPage {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(LoanApiService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly refresh = new Subject<void>();
  protected readonly error = signal('');
  protected readonly success = signal('');
  protected readonly saving = signal(false);
  protected readonly statusLabels = loanStatusLabels;
  protected readonly extensionForm = new FormGroup({
    days: new FormControl(3, [Validators.required, Validators.min(1), Validators.pattern(/^\d+$/)]),
  });

  protected readonly page = toSignal(this.route.paramMap.pipe(
    map(params => params.get('id') ?? ''),
    distinctUntilChanged(),
    tap(() => { this.error.set(''); this.success.set(''); }),
    switchMap(id => /^[1-9]\d{0,18}$/.test(id)
      ? this.refresh.pipe(
          startWith(undefined),
          switchMap(() => loadPage(this.api.getLoan(id), 'Die Ausleihe konnte nicht geladen werden.')),
        )
      : of({ kind: 'error' as const, message: 'Die Ausleihe wurde nicht gefunden.' })),
    tap(result => {
      const maxDays = result.kind === 'ready' ? this.maxExtensionDays(result.value) : 0;
      if (maxDays > 0) {
        this.extensionForm.controls.days.setValue(Math.min(3, maxDays));
      }
    }),
  ), { initialValue: loadingPage });

  protected maxExtensionDays(loan: Loan): number {
    return loan.status === 'OPEN' ? (loan.extensionDaysAvailable || 7) : 0;
  }

  protected extend(loan: Loan): void {
    const days = this.extensionForm.controls.days.value;
    if (days === null || this.extensionForm.invalid || days > this.maxExtensionDays(loan)) {
      return;
    }
    this.submit(loan.id, this.api.extend(loan.id, days), 'Die Ausleihe wurde verlängert.');
  }

  protected returnLoan(loan: Loan): void {
    this.submit(loan.id, this.api.returnLoan(loan.id), 'Die Rückgabe wurde erfasst.');
  }

  private submit(id: number, request: Observable<Loan>, message: string): void {
    if (this.saving()) {
      return;
    }
    this.error.set('');
    this.success.set('');
    this.saving.set(true);
    request.pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.saving.set(false)),
    ).subscribe({
      next: () => {
        if (this.route.snapshot.paramMap.get('id') === String(id)) {
          this.success.set(message);
          this.refresh.next();
        }
      },
      error: (error: unknown) => {
        if (this.route.snapshot.paramMap.get('id') === String(id)) {
          this.error.set(problemMessage(error, 'Die Änderung konnte nicht gespeichert werden.'));
        }
      },
    });
  }
}
