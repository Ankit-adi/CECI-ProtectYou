import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { TestBed } from '@angular/core/testing';
import { provideTanStackQuery, QueryClient } from '@tanstack/angular-query-experimental';
import { ClaimDetailComponent } from './claim-detail.component';
import { ClaimsApiError, ClaimsApiService } from './claims-api.service';
import { ClaimDetail } from './models';

const claim: ClaimDetail = {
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
  claimant: {
    id: 'clt-20',
    name: 'Grace Ellis',
    email: 'grace.ellis@example.com',
    phone: '+44 7700 900120',
    address: '10 Castle Street, Edinburgh',
  },
  policy: {
    id: 'pol-20',
    policyNumber: 'POL-UK-1020',
    market: 'UK',
    lineOfBusiness: 'PROPERTY',
    claimantId: 'clt-20',
    currency: 'GBP',
  },
  incidentDate: '2026-12-01',
  description: 'Roof leak affecting electrics after storm',
  location: 'Edinburgh',
  vehicleRegistration: null,
  propertyReference: 'EDI-PROP-77',
  repairer: { id: 'rep-uk-2', name: 'Northern Restore', market: 'UK' },
  allowedTransitions: ['ADDITIONAL_INFO_REQUIRED', 'APPROVED', 'REJECTED'],
  createdAt: '2026-12-11T03:00:00Z',
};

async function waitForText(root: HTMLElement, detect: () => void, text: string): Promise<void> {
  for (let attempt = 0; attempt < 25; attempt++) {
    detect();
    if (root.textContent?.includes(text)) {
      return;
    }
    await new Promise((resolve) => setTimeout(resolve, 20));
  }
  detect();
}

describe('ClaimDetailComponent', () => {
  let api: jasmine.SpyObj<ClaimsApiService>;

  beforeEach(async () => {
    localStorage.setItem('protectyou.adjusterId', 'adj-uk-1');
    api = jasmine.createSpyObj<ClaimsApiService>('ClaimsApiService', [
      'getClaim',
      'listNotes',
      'listEvents',
      'listDocuments',
      'downloadDocument',
      'listMessages',
      'transition',
      'addNote',
      'uploadDocument',
      'updateReserve',
      'sendMessage',
    ]);
    api.getClaim.and.resolveTo(claim);
    api.listNotes.and.resolveTo([]);
    api.listEvents.and.resolveTo([
      {
        id: 'evt-1',
        claimId: 'clm-1020',
        type: 'CLAIM_SUBMITTED',
        actorId: 'system',
        summary: 'Claim submitted for Grace Ellis',
        createdAt: '2026-12-11T03:00:00Z',
      },
    ]);
    api.listDocuments.and.resolveTo([]);
    api.downloadDocument.and.resolveTo();
    api.listMessages.and.resolveTo([]);

    await TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'claims/:claimId', component: ClaimDetailComponent }]),
        provideTanStackQuery(new QueryClient({ defaultOptions: { queries: { retry: false } } })),
        { provide: ClaimsApiService, useValue: api },
      ],
    }).compileComponents();
  });

  async function openClaim(path = '/claims/clm-1020') {
    const harness = await RouterTestingHarness.create();
    const component = await harness.navigateByUrl(path, ClaimDetailComponent);
    const root = harness.routeNativeElement as HTMLElement;
    await waitForText(root, () => harness.detectChanges(), 'Claim');
    return { harness, component, root };
  }

  it('renders claimant, timeline, and empty related lists', async () => {
    const { root, harness } = await openClaim();
    await waitForText(root, () => harness.detectChanges(), 'PY-UK-1020');
    const text = root.textContent as string;
    expect(text).toContain('Grace Ellis');
    expect(text).toContain('POL-UK-1020');
    expect(text).toContain('No notes yet.');
    expect(text).toContain('No documents uploaded.');
    expect(text).toContain('Claim submitted for Grace Ellis');
  });

  it('requires a rejection reason before calling the API', async () => {
    const { component, harness, root } = await openClaim();
    await waitForText(root, () => harness.detectChanges(), 'PY-UK-1020');
    component.changeStatus('REJECTED');
    harness.detectChanges();
    expect(root.textContent).toContain('A reason is required to reject a claim.');
    expect(api.transition).not.toHaveBeenCalled();
  });

  it('reloads the claim and shows a conflict banner after a stale write', async () => {
    api.transition.and.rejectWith(
      new ClaimsApiError(409, { code: 'VERSION_CONFLICT', message: 'Claim version does not match', currentVersion: 2 }),
    );
    const { component, harness, root } = await openClaim();
    await waitForText(root, () => harness.detectChanges(), 'PY-UK-1020');
    const callsBefore = api.getClaim.calls.count();
    component.changeStatus('APPROVED');
    await waitForText(root, () => harness.detectChanges(), 'This claim changed since you opened it');
    expect(api.getClaim.calls.count()).toBeGreaterThan(callsBefore);
  });

  it('opens an uploaded document from the claim', async () => {
    api.listDocuments.and.resolveTo([
      {
        id: 'doc-1',
        claimId: 'clm-1020',
        fileName: 'roof.jpg',
        contentType: 'image/jpeg',
        sizeBytes: 12,
        category: 'PHOTO',
        uploadedBy: 'adj-uk-1',
        uploadedAt: '2026-12-11T03:00:00Z',
      },
    ]);
    const { root, harness, component } = await openClaim();
    await waitForText(root, () => harness.detectChanges(), 'roof.jpg');
    await component.download('doc-1', 'roof.jpg');
    expect(api.downloadDocument).toHaveBeenCalledWith('clm-1020', 'doc-1', 'roof.jpg');
    expect(root.textContent).toContain('Open');
  });

  it('shows an error state when the claim cannot be loaded', async () => {
    api.getClaim.and.rejectWith(new Error('missing'));
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/claims/missing', ClaimDetailComponent);
    const root = harness.routeNativeElement as HTMLElement;
    await waitForText(root, () => harness.detectChanges(), 'Could not load this claim.');
    expect(root.textContent).toContain('Retry');
  });
});
