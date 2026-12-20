import { Routes } from '@angular/router';
import { CaseloadComponent } from './caseload.component';
import { ClaimDetailComponent } from './claim-detail.component';

export const routes: Routes = [
  { path: '', component: CaseloadComponent },
  { path: 'claims/:claimId', component: ClaimDetailComponent },
  { path: '**', redirectTo: '' },
];
