import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LoanApiService } from '../loan-api.service';
import { LoanTableComponent } from '../loan-table.component';
import { LoanStatus } from '../loan.models';
import { loadPage, loadingPage } from '../page-request';

@Component({ imports: [RouterLink, ReactiveFormsModule, LoanTableComponent], templateUrl: './loan-list.page.html' })
export class LoanListPage {
  private readonly api = inject(LoanApiService);
  protected readonly page = toSignal(loadPage(this.api.listLoans(), 'Die Ausleihen konnten nicht geladen werden.'),
    { initialValue: loadingPage });
  protected readonly search = signal('');
  protected readonly status = new FormControl<LoanStatus | 'ALL'>('ALL', { nonNullable: true });
  private readonly selectedStatus = toSignal(this.status.valueChanges, { initialValue: this.status.value });

  protected readonly visibleLoans = computed(() => {
    const result = this.page();
    if (result.kind !== 'ready') {
      return [];
    }
    const status = this.selectedStatus();
    const query = this.search().trim().toLocaleLowerCase('de');
    return result.value.filter(loan => (status === 'ALL' || loan.status === status) &&
      [loan.deviceName, loan.inventoryCode, loan.borrowerName].some(value => value.toLocaleLowerCase('de').includes(query)));
  });
}
