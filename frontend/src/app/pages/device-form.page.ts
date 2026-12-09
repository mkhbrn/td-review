import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { LoanApiService } from '../loan-api.service';
import { problemMessage } from '../page-request';

@Component({ imports: [ReactiveFormsModule, RouterLink], templateUrl: './device-form.page.html' })
export class DeviceFormPage {
  private readonly api = inject(LoanApiService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly error = signal('');
  protected readonly saving = signal(false);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    inventoryCode: ['', [Validators.required, Validators.pattern(/^[A-Za-z0-9][A-Za-z0-9-]{0,23}$/)]],
    name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    category: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(80)]],
  });

  protected save(): void {
    if (this.form.invalid || this.saving()) {
      return;
    }
    this.error.set('');
    this.saving.set(true);
    const { inventoryCode, name, category } = this.form.getRawValue();
    this.api.registerDevice({ inventoryCode, name: name.trim(), category: category.trim() }).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.saving.set(false)),
    ).subscribe({
      next: device => void this.router.navigate(['/geraete', device.id]),
      error: (error: unknown) => this.error.set(problemMessage(error, 'Das Gerät konnte nicht gespeichert werden.')),
    });
  }
}
