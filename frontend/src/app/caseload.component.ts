import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { injectQuery } from '@tanstack/angular-query-experimental';
import { ClaimsApiService } from './claims-api.service';
import { ClaimFilters } from './models';
import { SessionService } from './session.service';

@Component({
  selector: 'app-caseload',
  imports: [RouterLink],
  templateUrl: './caseload.component.html',
  styleUrl: './caseload.component.css',
})
export class CaseloadComponent {
  private readonly api = inject(ClaimsApiService);
  readonly session = inject(SessionService);

  readonly filters = signal<ClaimFilters>({
    market: '',
    lineOfBusiness: '',
    status: '',
    priority: '',
    slaBreached: '',
    q: '',
    sort: 'sla',
  });

  readonly claimsQuery = injectQuery(() => ({
    queryKey: ['claims', this.session.adjusterId(), this.filters()],
    queryFn: () => this.api.listClaims(this.filters()),
  }));

  readonly exposureQuery = injectQuery(() => ({
    queryKey: ['exposure', this.session.adjusterId()],
    queryFn: () => this.api.getExposure(),
  }));

  readonly claims = computed(() => this.claimsQuery.data()?.items ?? []);
  readonly total = computed(() => this.claimsQuery.data()?.total ?? 0);

  updateFilter(key: keyof ClaimFilters, event: Event): void {
    const value = (event.target as HTMLInputElement | HTMLSelectElement).value;
    this.filters.update((current) => ({ ...current, [key]: value }));
  }

  retry(): void {
    void this.claimsQuery.refetch();
    void this.exposureQuery.refetch();
  }
}
