import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { combineLatest, distinctUntilChanged, map, of, switchMap } from 'rxjs';
import { LoanApiService } from '../loan-api.service';
import { LoanTableComponent } from '../loan-table.component';
import { loadPage, loadingPage } from '../page-request';

@Component({ imports: [DatePipe, RouterLink, LoanTableComponent], templateUrl: './device-details.page.html' })
export class DeviceDetailsPage {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(LoanApiService);
  protected readonly page = toSignal(this.route.paramMap.pipe(
    map(params => params.get('id') ?? ''),
    distinctUntilChanged(),
    switchMap(id => /^[1-9]\d{0,18}$/.test(id)
      ? combineLatest({
          details: loadPage(this.api.getDevice(id), 'Das Gerät konnte nicht geladen werden.'),
          inspection: loadPage(this.api.getInspection(id), 'Die Prüfempfehlung konnte nicht geladen werden.'),
        })
      : of({ details: { kind: 'error' as const, message: 'Das Gerät wurde nicht gefunden.' }, inspection: loadingPage })),
  ), { initialValue: { details: loadingPage, inspection: loadingPage } });
}
