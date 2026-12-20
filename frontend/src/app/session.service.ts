import { Injectable, signal } from '@angular/core';

export const ADJUSTERS = [
  { id: 'adj-uk-1', name: 'Amira Shah', market: 'UK' },
  { id: 'adj-ie-1', name: 'Siobhan Kelly', market: 'IE' },
  { id: 'adj-de-1', name: 'Lukas Weber', market: 'DE' },
  { id: 'adj-fr-1', name: 'Camille Dubois', market: 'FR' },
  { id: 'adj-nl-1', name: 'Daan Visser', market: 'NL' },
  { id: 'adj-es-1', name: 'Lucia Navarro', market: 'ES' },
];

@Injectable({ providedIn: 'root' })
export class SessionService {
  readonly adjusterId = signal(localStorage.getItem('protectyou.adjusterId') || 'adj-uk-1');

  setAdjuster(id: string): void {
    this.adjusterId.set(id);
    localStorage.setItem('protectyou.adjusterId', id);
  }
}
