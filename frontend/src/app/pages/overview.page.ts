import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { forkJoin, startWith, Subject, switchMap } from 'rxjs';
import { LoanApiService } from '../loan-api.service';
import { loadPage, loadingPage } from '../page-request';

@Component({ imports: [DatePipe, RouterLink], templateUrl: './overview.page.html' })
export class OverviewPage {
  private readonly api = inject(LoanApiService);
  protected readonly refresh = new Subject<void>();
  protected readonly page = toSignal(this.refresh.pipe(
    startWith(undefined),
    switchMap(() => loadPage(forkJoin({ devices: this.api.listDevices(), loans: this.api.listLoans() }),
      'Die Übersicht konnte nicht geladen werden.')),
  ), { initialValue: loadingPage });

  protected readonly overview = computed(() => {
    const page = this.page();
    if (page.kind !== 'ready') {
      return null;
    }
    const { devices, loans } = page.value;
    return {
      deviceCount: devices.length,
      availableCount: devices.filter(device => device.available).length,
      overdueCount: loans.filter(loan => loan.status === 'OVERDUE').length,
      nextReturns: loans.filter(loan => loan.status !== 'RETURNED')
        .sort((left, right) => left.dueOn.localeCompare(right.dueOn) || left.id - right.id)
        .slice(0, 5),
    };
  });
}
