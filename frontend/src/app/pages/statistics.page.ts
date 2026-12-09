import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { combineLatest, startWith, switchMap } from 'rxjs';
import { LoanApiService } from '../loan-api.service';
import { loadPage, loadingPage } from '../page-request';

@Component({ imports: [DatePipe, DecimalPipe, ReactiveFormsModule], templateUrl: './statistics.page.html' })
export class StatisticsPage {
  private readonly api = inject(LoanApiService);
  protected readonly period = new FormControl(6, { nonNullable: true });
  protected readonly page = toSignal(this.period.valueChanges.pipe(
    startWith(this.period.value),
    switchMap(months => combineLatest({
      summary: loadPage(this.api.monthlySummary(months), 'Die Monatsstatistik konnte nicht geladen werden.'),
      duration: loadPage(this.api.plannedDuration(months), 'Die durchschnittliche Ausleihdauer konnte nicht geladen werden.'),
    })),
  ), { initialValue: { summary: loadingPage, duration: loadingPage } });
}
