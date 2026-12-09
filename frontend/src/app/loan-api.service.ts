import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BorrowRequest, Device, DeviceDetails, DeviceInspection, Loan, MonthlySummary, PlannedLoanDuration, RegisterDeviceRequest } from './loan.models';

@Injectable({ providedIn: 'root' })
export class LoanApiService {
  private readonly http = inject(HttpClient);

  listDevices(): Observable<Device[]> {
    return this.http.get<Device[]>('/api/devices');
  }

  getDevice(id: string): Observable<DeviceDetails> {
    return this.http.get<DeviceDetails>(`/api/devices/${encodeURIComponent(id)}`);
  }

  getInspection(id: string): Observable<DeviceInspection> {
    return this.http.get<DeviceInspection>(`/api/devices/${encodeURIComponent(id)}/inspection`);
  }

  registerDevice(request: RegisterDeviceRequest): Observable<Device> {
    return this.http.post<Device>('/api/devices', request);
  }

  listLoans(): Observable<Loan[]> {
    return this.http.get<Loan[]>('/api/loans');
  }

  getLoan(id: string): Observable<Loan> {
    return this.http.get<Loan>(`/api/loans/${encodeURIComponent(id)}`);
  }

  monthlySummary(months: number): Observable<MonthlySummary[]> {
    return this.http.get<MonthlySummary[]>('/api/reports/monthly', { params: { months } });
  }

  plannedDuration(months: number): Observable<PlannedLoanDuration> {
    return this.http.get<PlannedLoanDuration>('/api/reports/planned-duration', { params: { months } });
  }

  borrow(request: BorrowRequest): Observable<Loan> {
    return this.http.post<Loan>('/api/loans', request);
  }

  extend(loanId: number, days: number): Observable<Loan> {
    return this.http.post<Loan>(`/api/loans/${loanId}/extend`, { days });
  }

  returnLoan(loanId: number): Observable<Loan> {
    return this.http.post<Loan>(`/api/loans/${loanId}/return`, null);
  }
}
