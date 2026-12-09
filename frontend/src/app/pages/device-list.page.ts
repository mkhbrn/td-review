import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { LoanApiService } from '../loan-api.service';
import { loadPage, loadingPage } from '../page-request';

@Component({ imports: [RouterLink], templateUrl: './device-list.page.html' })
export class DeviceListPage {
  private readonly api = inject(LoanApiService);
  protected readonly page = toSignal(loadPage(this.api.listDevices(), 'Der Gerätebestand konnte nicht geladen werden.'),
    { initialValue: loadingPage });
  protected readonly search = signal('');
  protected readonly availableOnly = signal(false);

  protected readonly visibleDevices = computed(() => {
    const page = this.page();
    if (page.kind !== 'ready') {
      return [];
    }
    const query = this.search().trim().toLocaleLowerCase('de');
    const availableOnly = this.availableOnly();
    return page.value.filter(device => (!availableOnly || !device.available) &&
      [device.name, device.inventoryCode, device.category].some(value => value.toLocaleLowerCase('de').includes(query)));
  });
}
