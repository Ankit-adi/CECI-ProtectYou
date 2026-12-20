import { HttpClient, HttpErrorResponse, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import {
  ApiError,
  ClaimDetail,
  ClaimDocument,
  ClaimEvent,
  ClaimFilters,
  ClaimList,
  ClaimMessage,
  ClaimNote,
  DocumentCategory,
  ExposureSummary,
} from './models';
import { SessionService } from './session.service';

export class ClaimsApiError extends Error {
  constructor(
    readonly status: number,
    readonly body: ApiError | null,
  ) {
    super(body?.message || `Request failed with status ${status}`);
  }
}

@Injectable({ providedIn: 'root' })
export class ClaimsApiService {
  private readonly http = inject(HttpClient);
  private readonly session = inject(SessionService);

  listClaims(filters: ClaimFilters): Promise<ClaimList> {
    let params = new HttpParams().set('sort', filters.sort || 'sla');
    if (filters.market) params = params.set('market', filters.market);
    if (filters.lineOfBusiness) params = params.set('lineOfBusiness', filters.lineOfBusiness);
    if (filters.status) params = params.set('status', filters.status);
    if (filters.priority) params = params.set('priority', filters.priority);
    if (filters.slaBreached) params = params.set('slaBreached', filters.slaBreached);
    if (filters.assigneeId) params = params.set('assigneeId', filters.assigneeId);
    if (filters.q) params = params.set('q', filters.q);
    return this.request(() => this.http.get<ClaimList>('/api/v1/claims', { headers: this.headers(), params }));
  }

  getClaim(claimId: string): Promise<ClaimDetail> {
    return this.request(() => this.http.get<ClaimDetail>(`/api/v1/claims/${claimId}`, { headers: this.headers() }));
  }

  getExposure(): Promise<ExposureSummary> {
    const params = new HttpParams().set('assigneeId', this.session.adjusterId());
    return this.request(() =>
      this.http.get<ExposureSummary>('/api/v1/exposure/summary', { headers: this.headers(), params }),
    );
  }

  listNotes(claimId: string): Promise<ClaimNote[]> {
    return this.request(() => this.http.get<ClaimNote[]>(`/api/v1/claims/${claimId}/notes`, { headers: this.headers() }));
  }

  listEvents(claimId: string): Promise<ClaimEvent[]> {
    return this.request(() => this.http.get<ClaimEvent[]>(`/api/v1/claims/${claimId}/events`, { headers: this.headers() }));
  }

  listDocuments(claimId: string): Promise<ClaimDocument[]> {
    return this.request(() =>
      this.http.get<ClaimDocument[]>(`/api/v1/claims/${claimId}/documents`, { headers: this.headers() }),
    );
  }

  transition(claimId: string, version: number, toStatus: string, reason?: string): Promise<ClaimDetail> {
    return this.request(() =>
      this.http.post<ClaimDetail>(
        `/api/v1/claims/${claimId}/transitions`,
        { toStatus, reason },
        { headers: this.headers(version) },
      ),
    );
  }

  addNote(claimId: string, version: number, body: string): Promise<ClaimNote> {
    return this.request(() =>
      this.http.post<ClaimNote>(`/api/v1/claims/${claimId}/notes`, { body }, { headers: this.headers(version) }),
    );
  }

  async downloadDocument(claimId: string, documentId: string, fileName: string): Promise<void> {
    try {
      const blob = await firstValueFrom(
        this.http.get(`/api/v1/claims/${claimId}/documents/${documentId}`, {
          headers: this.headers(),
          responseType: 'blob',
        }),
      );
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = fileName;
      link.click();
      URL.revokeObjectURL(url);
    } catch (error) {
      if (error instanceof HttpErrorResponse) {
        throw new ClaimsApiError(error.status, await this.readBlobError(error.error));
      }
      throw error;
    }
  }

  uploadDocument(claimId: string, version: number, file: File, category: DocumentCategory): Promise<ClaimDocument> {
    const form = new FormData();
    form.append('file', file);
    form.append('category', category);
    return this.request(() =>
      this.http.post<ClaimDocument>(`/api/v1/claims/${claimId}/documents`, form, {
        headers: this.headers(version),
        params: new HttpParams().set('category', category),
      }),
    );
  }

  updateReserve(claimId: string, version: number, amount: string, reason: string): Promise<ClaimDetail> {
    return this.request(() =>
      this.http.put<ClaimDetail>(
        `/api/v1/claims/${claimId}/reserve`,
        { amount, reason },
        { headers: this.headers(version) },
      ),
    );
  }

  listMessages(claimId: string): Promise<ClaimMessage[]> {
    return this.request(() =>
      this.http.get<ClaimMessage[]>(`/api/v1/claims/${claimId}/messages`, { headers: this.headers() }),
    );
  }

  sendMessage(claimId: string, version: number, body: string): Promise<ClaimMessage> {
    return this.request(() =>
      this.http.post<ClaimMessage>(`/api/v1/claims/${claimId}/messages`, { body }, { headers: this.headers(version) }),
    );
  }

  private headers(version?: number): HttpHeaders {
    let headers = new HttpHeaders({ 'X-Adjuster-Id': this.session.adjusterId() });
    if (version !== undefined) {
      headers = headers.set('If-Match', `"${version}"`);
    }
    return headers;
  }

  private async request<T>(call: () => ReturnType<HttpClient['get']>): Promise<T> {
    try {
      return (await firstValueFrom(call())) as T;
    } catch (error) {
      if (error instanceof HttpErrorResponse) {
        throw new ClaimsApiError(error.status, (error.error as ApiError) || null);
      }
      throw error;
    }
  }

  private async readBlobError(error: unknown): Promise<ApiError | null> {
    if (error instanceof Blob) {
      try {
        return JSON.parse(await error.text()) as ApiError;
      } catch {
        return null;
      }
    }
    return (error as ApiError) || null;
  }
}
