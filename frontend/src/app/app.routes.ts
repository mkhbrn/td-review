import { Routes } from '@angular/router';
import { OverviewPage } from './pages/overview.page';
import { DeviceListPage } from './pages/device-list.page';
import { DeviceDetailsPage } from './pages/device-details.page';
import { DeviceFormPage } from './pages/device-form.page';
import { LoanListPage } from './pages/loan-list.page';
import { LoanFormPage } from './pages/loan-form.page';
import { LoanDetailsPage } from './pages/loan-details.page';
import { StatisticsPage } from './pages/statistics.page';
import { NotFoundPage } from './pages/not-found.page';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: OverviewPage, title: 'Ausleihübersicht' },
  { path: 'geraete', component: DeviceListPage, title: 'Gerätebestand' },
  { path: 'geraete/neu', component: DeviceFormPage, title: 'Gerät erfassen' },
  { path: 'geraete/:id', component: DeviceDetailsPage, title: 'Gerätedetails' },
  { path: 'ausleihen', component: LoanListPage, title: 'Ausleihen' },
  { path: 'ausleihen/neu', component: LoanFormPage, title: 'Gerät ausleihen' },
  { path: 'ausleihen/:id', component: LoanDetailsPage, title: 'Ausleihdetails' },
  { path: 'statistik', component: StatisticsPage, title: 'Monatsstatistik' },
  { path: '**', component: NotFoundPage, title: 'Seite nicht gefunden' },
];
