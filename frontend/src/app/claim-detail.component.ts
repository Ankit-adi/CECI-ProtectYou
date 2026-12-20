import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { injectMutation, injectQuery, QueryClient } from '@tanstack/angular-query-experimental';
import { map } from 'rxjs';
import { ClaimsApiError, ClaimsApiService } from './claims-api.service';
import { ClaimStatus, DocumentCategory } from './models';
import { SessionService } from './session.service';

@Component({
  selector: 'app-claim-detail',
  imports: [RouterLink],
  templateUrl: './claim-detail.component.html',
  styleUrl: './claim-detail.component.css',
})
export class ClaimDetailComponent {
  private readonly api = inject(ClaimsApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly queryClient = inject(QueryClient);
  readonly session = inject(SessionService);

  readonly claimId = toSignal(this.route.paramMap.pipe(map((params) => params.get('claimId') || '')), {
    initialValue: this.route.snapshot.paramMap.get('claimId') || '',
  });
  readonly conflictMessage = signal('');
  readonly actionError = signal('');
  readonly noteBody = signal('');
  readonly rejectReason = signal('');
  readonly reserveAmount = signal('');
  readonly reserveReason = signal('');
  readonly messageBody = signal('');
  readonly selectedFile = signal<File | null>(null);
  readonly category = signal<DocumentCategory>('PHOTO');

  readonly claimQuery = injectQuery(() => ({
    queryKey: ['claim', this.claimId(), this.session.adjusterId()],
    queryFn: () => this.api.getClaim(this.claimId()),
    enabled: !!this.claimId(),
  }));

  readonly notesQuery = injectQuery(() => ({
    queryKey: ['notes', this.claimId(), this.session.adjusterId()],
    queryFn: () => this.api.listNotes(this.claimId()),
    enabled: !!this.claimId(),
  }));

  readonly eventsQuery = injectQuery(() => ({
    queryKey: ['events', this.claimId(), this.session.adjusterId()],
    queryFn: () => this.api.listEvents(this.claimId()),
    enabled: !!this.claimId(),
  }));

  readonly documentsQuery = injectQuery(() => ({
    queryKey: ['documents', this.claimId(), this.session.adjusterId()],
    queryFn: () => this.api.listDocuments(this.claimId()),
    enabled: !!this.claimId(),
  }));

  readonly messagesQuery = injectQuery(() => ({
    queryKey: ['messages', this.claimId(), this.session.adjusterId()],
    queryFn: () => this.api.listMessages(this.claimId()),
    enabled: !!this.claimId(),
  }));

  readonly claim = computed(() => this.claimQuery.data());

  readonly transitionMutation = injectMutation(() => ({
    mutationFn: (payload: { toStatus: ClaimStatus; reason?: string }) =>
      this.api.transition(this.claimId(), this.claim()!.version, payload.toStatus, payload.reason),
    onSuccess: () => this.refreshClaim(),
    onError: (error: unknown) => this.handleWriteError(error),
  }));

  readonly noteMutation = injectMutation(() => ({
    mutationFn: () => this.api.addNote(this.claimId(), this.claim()!.version, this.noteBody()),
    onSuccess: () => {
      this.noteBody.set('');
      this.refreshClaim();
    },
    onError: (error: unknown) => this.handleWriteError(error),
  }));

  readonly uploadMutation = injectMutation(() => ({
    mutationFn: () =>
      this.api.uploadDocument(this.claimId(), this.claim()!.version, this.selectedFile()!, this.category()),
    onSuccess: () => {
      this.selectedFile.set(null);
      this.refreshClaim();
    },
    onError: (error: unknown) => this.handleWriteError(error),
  }));

  readonly reserveMutation = injectMutation(() => ({
    mutationFn: () =>
      this.api.updateReserve(this.claimId(), this.claim()!.version, this.reserveAmount().trim(), this.reserveReason().trim()),
    onSuccess: () => {
      this.reserveAmount.set('');
      this.reserveReason.set('');
      this.refreshClaim();
    },
    onError: (error: unknown) => this.handleWriteError(error),
  }));

  readonly messageMutation = injectMutation(() => ({
    mutationFn: () => this.api.sendMessage(this.claimId(), this.claim()!.version, this.messageBody().trim()),
    onSuccess: () => {
      this.messageBody.set('');
      this.refreshClaim();
    },
    onError: (error: unknown) => this.handleWriteError(error),
  }));

  changeStatus(status: ClaimStatus): void {
    this.clearMessages();
    const reason = status === 'REJECTED' ? this.rejectReason().trim() : undefined;
    if (status === 'REJECTED' && !reason) {
      this.actionError.set('A reason is required to reject a claim.');
      return;
    }
    this.transitionMutation.mutate({ toStatus: status, reason });
  }

  submitNote(): void {
    this.clearMessages();
    if (!this.noteBody().trim()) {
      this.actionError.set('Note text is required.');
      return;
    }
    this.noteMutation.mutate();
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile.set(input.files?.[0] ?? null);
  }

  upload(): void {
    this.clearMessages();
    if (!this.selectedFile()) {
      this.actionError.set('Choose a file to upload.');
      return;
    }
    this.uploadMutation.mutate();
  }

  async download(documentId: string, fileName: string): Promise<void> {
    this.clearMessages();
    try {
      await this.api.downloadDocument(this.claimId(), documentId, fileName);
    } catch (error) {
      this.actionError.set(error instanceof Error ? error.message : 'The document could not be opened.');
    }
  }

  claimError(): string {
    const error = this.claimQuery.error();
    if (error instanceof ClaimsApiError && error.body?.message) {
      return error.body.message;
    }
    return 'Could not load this claim.';
  }

  submitReserve(): void {
    this.clearMessages();
    if (!this.reserveAmount().trim() || !this.reserveReason().trim()) {
      this.actionError.set('Reserve amount and reason are required.');
      return;
    }
    this.reserveMutation.mutate();
  }

  submitMessage(): void {
    this.clearMessages();
    if (!this.messageBody().trim()) {
      this.actionError.set('Message text is required.');
      return;
    }
    this.messageMutation.mutate();
  }

  retry(): void {
    void this.claimQuery.refetch();
    void this.notesQuery.refetch();
    void this.eventsQuery.refetch();
    void this.documentsQuery.refetch();
    void this.messagesQuery.refetch();
  }

  private clearMessages(): void {
    this.actionError.set('');
    this.conflictMessage.set('');
  }

  private refreshClaim(): void {
    const claimId = this.claimId();
    void this.queryClient.invalidateQueries({ queryKey: ['claim', claimId] });
    void this.queryClient.invalidateQueries({ queryKey: ['claims'] });
    void this.queryClient.invalidateQueries({ queryKey: ['notes', claimId] });
    void this.queryClient.invalidateQueries({ queryKey: ['events', claimId] });
    void this.queryClient.invalidateQueries({ queryKey: ['documents', claimId] });
    void this.queryClient.invalidateQueries({ queryKey: ['messages', claimId] });
    void this.queryClient.invalidateQueries({ queryKey: ['exposure'] });
  }

  private handleWriteError(error: unknown): void {
    if (error instanceof ClaimsApiError && error.body?.code === 'VERSION_CONFLICT') {
      this.conflictMessage.set('This claim changed since you opened it. The latest version has been reloaded. Review it and try again.');
      this.refreshClaim();
      return;
    }
    this.actionError.set(error instanceof Error ? error.message : 'The update failed.');
  }
}
