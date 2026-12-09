import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  template: '<div class="page-heading"><h1>Seite nicht gefunden</h1></div><a routerLink="/">Zur Übersicht</a>',
})
export class NotFoundPage {}
