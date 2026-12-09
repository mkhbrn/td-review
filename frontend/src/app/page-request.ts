import { HttpErrorResponse } from '@angular/common/http';
import { catchError, map, Observable, of, startWith } from 'rxjs';

export const loadingPage = { kind: 'loading' } as const;

export type PageState<T> = typeof loadingPage | { kind: 'ready'; value: T } | { kind: 'error'; message: string };

export function loadPage<T>(request: Observable<T>, fallback: string): Observable<PageState<T>> {
  return request.pipe(
    map((value): PageState<T> => ({ kind: 'ready', value })),
    startWith(loadingPage),
    catchError((error: unknown) => of({ kind: 'error' as const, message: problemMessage(error, fallback) })),
  );
}

export function problemMessage(error: unknown, fallback: string): string {
  const detail: unknown = error instanceof HttpErrorResponse ? error.error?.detail : null;
  return typeof detail === 'string' ? detail : fallback;
}
