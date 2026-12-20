import { provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { provideTanStackQuery, QueryClient } from '@tanstack/angular-query-experimental';
import { CaseloadComponent } from './caseload.component';
import { ClaimsApiService } from './claims-api.service';
import { ClaimList, ExposureSummary } from './models';

const sampleList: ClaimList = {
  total: 1,
  items: [
    {
      id: 'clm-1020',
      claimNumber: 'PY-UK-1020',
      market: 'UK',
      lineOfBusiness: 'PROPERTY',
      status: 'UNDER_REVIEW',
      priority: 'CRITICAL',
      claimantName: 'Grace Ellis',
      assigneeId: 'adj-uk-1',
      reserve: { amount: '12100.00', currency: 'GBP' },
      sla: { dueAt: '2026-12-14T03:00:00Z', breached: true, paused: false, pausedAt: null, ageHours: 216 },
      version: 1,
      updatedAt: '2026-12-11T03:00:00Z',
    },
  ],
};

const sampleExposure: ExposureSummary = {
  generatedAt: '2026-12-20T03:48:47Z',
  openClaimCount: 1,
  buckets: [{ market: 'UK', currency: 'GBP', outstandingReserve: '12100.00', openClaimCount: 1 }],
};

async function waitForText(fixture: { detectChanges: () => void; whenStable: () => Promise<unknown>; nativeElement: HTMLElement }, text: string): Promise<void> {
  for (let attempt = 0; attempt < 25; attempt++) {
    fixture.detectChanges();
    if (fixture.nativeElement.textContent?.includes(text)) {
      return;
    }
    await fixture.whenStable();
    await new Promise((resolve) => setTimeout(resolve, 20));
  }
  fixture.detectChanges();
}

describe('CaseloadComponent', () => {
  let api: jasmine.SpyObj<ClaimsApiService>;

  beforeEach(async () => {
    localStorage.setItem('protectyou.adjusterId', 'adj-uk-1');
    api = jasmine.createSpyObj<ClaimsApiService>('ClaimsApiService', ['listClaims', 'getExposure']);
    await TestBed.configureTestingModule({
      imports: [CaseloadComponent],
      providers: [
        provideRouter([]),
        provideTanStackQuery(new QueryClient({ defaultOptions: { queries: { retry: false } } })),
        { provide: ClaimsApiService, useValue: api },
      ],
    }).compileComponents();
  });

  it('shows the loading state before the caseload arrives', () => {
    api.listClaims.and.returnValue(new Promise(() => undefined));
    api.getExposure.and.returnValue(new Promise(() => undefined));
    const fixture = TestBed.createComponent(CaseloadComponent);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Loading caseload');
    expect(fixture.nativeElement.textContent).toContain('Loading exposure');
  });

  it('renders claims and outstanding exposure', async () => {
    api.listClaims.and.resolveTo(sampleList);
    api.getExposure.and.resolveTo(sampleExposure);
    const fixture = TestBed.createComponent(CaseloadComponent);
    await waitForText(fixture, 'PY-UK-1020');
    const text = fixture.nativeElement.textContent as string;
    expect(text).toContain('Grace Ellis');
    expect(text).toContain('12100.00 GBP');
    expect(text).toContain('1 claims');
    expect(text).toContain('Outstanding exposure');
    expect(text).toContain('Amira Shah');
    expect(api.listClaims).toHaveBeenCalledWith(jasmine.objectContaining({ assigneeId: 'adj-uk-1' }));
  });

  it('requests another adjuster’s caseload when the assignee filter changes', async () => {
    api.listClaims.and.resolveTo(sampleList);
    api.getExposure.and.resolveTo(sampleExposure);
    const fixture = TestBed.createComponent(CaseloadComponent);
    await waitForText(fixture, 'PY-UK-1020');
    const select = fixture.nativeElement.querySelector('select[aria-label="Assignee"]') as HTMLSelectElement;
    expect(select).toBeTruthy();
    select.value = 'adj-ie-1';
    select.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    for (let attempt = 0; attempt < 25; attempt++) {
      if (api.listClaims.calls.allArgs().some((args) => args[0]?.assigneeId === 'adj-ie-1')) {
        break;
      }
      await new Promise((resolve) => setTimeout(resolve, 20));
      fixture.detectChanges();
    }
    expect(api.listClaims).toHaveBeenCalledWith(jasmine.objectContaining({ assigneeId: 'adj-ie-1' }));
  });

  it('shows the empty state when no claims match', async () => {
    api.listClaims.and.resolveTo({ items: [], total: 0 });
    api.getExposure.and.resolveTo({ generatedAt: '2026-12-20T03:48:47Z', openClaimCount: 0, buckets: [] });
    const fixture = TestBed.createComponent(CaseloadComponent);
    await waitForText(fixture, 'No claims match these filters.');
    expect(fixture.nativeElement.textContent).toContain('No outstanding reserve on open claims.');
  });

  it('shows an error state when the caseload request fails', async () => {
    api.listClaims.and.rejectWith(new Error('network'));
    api.getExposure.and.resolveTo(sampleExposure);
    const fixture = TestBed.createComponent(CaseloadComponent);
    await waitForText(fixture, 'Could not load the caseload');
    expect(fixture.nativeElement.textContent).toContain('Retry');
  });
});
