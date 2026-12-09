import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Loan, loanStatusLabels } from './loan.models';

@Component({
  selector: 'app-loan-table',
  imports: [DatePipe, RouterLink],
  templateUrl: './loan-table.component.html',
})
export class LoanTableComponent {
  readonly loans = input.required<readonly Loan[]>();
  readonly emptyText = input('Keine Ausleihen gefunden.');
  protected readonly statusLabels = loanStatusLabels;
}
