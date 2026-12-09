export interface Device {
  id: number;
  inventoryCode: string;
  name: string;
  category: string;
  available: boolean;
}

export interface RegisterDeviceRequest {
  inventoryCode: string;
  name: string;
  category: string;
}

export interface DeviceDetails {
  device: Device;
  loans: Loan[];
  lastReturnedOn: string | null;
}

export interface DeviceInspection {
  completedLoans: number;
  threshold: number;
  remainingLoans: number;
  inspectionDue: boolean;
}

export type LoanStatus = 'OPEN' | 'OVERDUE' | 'RETURNED';

export const loanStatusLabels: Record<LoanStatus, string> = {
  OPEN: 'Offen',
  OVERDUE: 'Überfällig',
  RETURNED: 'Zurückgegeben',
};

export interface Loan {
  id: number;
  deviceId: number;
  inventoryCode: string;
  deviceName: string;
  borrowerName: string;
  borrowedOn: string;
  dueOn: string;
  returnedOn: string | null;
  status: LoanStatus;
  returnedLate: boolean;
  extensionDaysAvailable: number;
}

export interface MonthlySummary {
  monthStart: string;
  loanCount: number;
  returnedCount: number;
  lateReturnCount: number;
}

export interface PlannedLoanDuration {
  averageDays: number | null;
}

export interface BorrowRequest {
  deviceId: number;
  borrowerName: string;
  days: number;
}

