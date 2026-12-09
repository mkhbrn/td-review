import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { combineLatest, finalize, map } from 'rxjs';
import { LoanApiService } from '../loan-api.service';
import { loadPage, loadingPage, problemMessage } from '../page-request';

@Component({ imports: [ReactiveFormsModule, RouterLink], templateUrl: './loan-form.page.html' })
export class LoanFormPage {
  private readonly api = inject(LoanApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly error = signal('');
  protected readonly saving = signal(false);

  protected readonly form = this.formBuilder.group({
    deviceId: this.formBuilder.control<number | null>(null, Validators.required),
    borrowerName: this.formBuilder.nonNullable.control('', [Validators.required, Validators.maxLength(80), Validators.pattern(/\S/)]),
    days: this.formBuilder.control<number | null>(7, [
      Validators.required, Validators.min(1), Validators.max(14), Validators.pattern(/^\d+$/),
    ]),
  });

  protected readonly page = toSignal(loadPage(combineLatest([this.api.listDevices(), this.route.queryParamMap]).pipe(
    map(([devices, params]) => {
      const available = devices.filter(device => device.available);
      const requested = params.get('geraeteId');
      const selected = available.find(device => String(device.id) === requested);
      this.form.controls.deviceId.setValue(selected?.id ?? null);
      return { devices: available, requestedUnavailable: requested !== null && selected === undefined };
    }),
  ), 'Die verfügbaren Geräte konnten nicht geladen werden.'), { initialValue: loadingPage });

  protected save(): void {
    const { deviceId, borrowerName, days } = this.form.getRawValue();
    if (this.form.invalid || this.saving() || deviceId === null || days === null) {
      return;
    }
    this.error.set('');
    this.saving.set(true);
    this.api.borrow({ deviceId, borrowerName: borrowerName.trim(), days }).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.saving.set(false)),
    ).subscribe({
      next: loan => void this.router.navigate(['/ausleihen', loan.id]),
      error: (error: unknown) => this.error.set(problemMessage(error, 'Die Ausleihe konnte nicht gespeichert werden.')),
    });
  }
}
