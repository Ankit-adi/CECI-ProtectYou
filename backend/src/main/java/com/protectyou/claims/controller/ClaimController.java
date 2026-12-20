package com.protectyou.claims.controller;

import com.protectyou.claims.api.AddNoteRequest;
import com.protectyou.claims.api.ClaimDetailDto;
import com.protectyou.claims.api.ClaimDocumentDto;
import com.protectyou.claims.api.ClaimEventDto;
import com.protectyou.claims.api.ClaimListDto;
import com.protectyou.claims.api.ClaimMessageDto;
import com.protectyou.claims.api.ClaimNoteDto;
import com.protectyou.claims.api.ReserveUpdateRequest;
import com.protectyou.claims.api.SendMessageRequest;
import com.protectyou.claims.api.TransitionRequest;
import com.protectyou.claims.domain.ClaimStatus;
import com.protectyou.claims.domain.DocumentCategory;
import com.protectyou.claims.domain.LineOfBusiness;
import com.protectyou.claims.domain.MarketCode;
import com.protectyou.claims.domain.Priority;
import com.protectyou.claims.service.AdjusterService;
import com.protectyou.claims.service.ClaimQuery;
import com.protectyou.claims.service.ClaimService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
public class ClaimController {

    private final ClaimService claimService;
    private final AdjusterService adjusterService;

    public ClaimController(ClaimService claimService, AdjusterService adjusterService) {
        this.claimService = claimService;
        this.adjusterService = adjusterService;
    }

    @GetMapping("/claims")
    public ClaimListDto listClaims(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @RequestParam(required = false) MarketCode market,
            @RequestParam(required = false) LineOfBusiness lineOfBusiness,
            @RequestParam(required = false) ClaimStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Boolean slaBreached,
            @RequestParam(required = false) String assigneeId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "sla") String sort
    ) {
        adjusterService.requireAdjuster(adjusterId);
        return claimService.list(adjusterId, new ClaimQuery(
                market, lineOfBusiness, status, priority, slaBreached, assigneeId, q, sort));
    }

    @GetMapping("/claims/{claimId}")
    public ResponseEntity<ClaimDetailDto> getClaim(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @PathVariable String claimId
    ) {
        adjusterService.requireAdjuster(adjusterId);
        ClaimDetailDto detail = claimService.get(claimId);
        return ResponseEntity.ok().eTag(claimService.etag(detail)).body(detail);
    }

    @PostMapping("/claims/{claimId}/transitions")
    public ResponseEntity<ClaimDetailDto> transition(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @PathVariable String claimId,
            @Valid @RequestBody TransitionRequest request
    ) {
        adjusterService.requireAdjuster(adjusterId);
        ClaimDetailDto detail = claimService.transition(claimId, adjusterId, ifMatch, request);
        return ResponseEntity.ok().eTag(claimService.etag(detail)).body(detail);
    }

    @PutMapping("/claims/{claimId}/reserve")
    public ResponseEntity<ClaimDetailDto> updateReserve(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @PathVariable String claimId,
            @Valid @RequestBody ReserveUpdateRequest request
    ) {
        adjusterService.requireAdjuster(adjusterId);
        ClaimDetailDto detail = claimService.updateReserve(claimId, adjusterId, ifMatch, request);
        return ResponseEntity.ok().eTag(claimService.etag(detail)).body(detail);
    }

    @GetMapping("/claims/{claimId}/notes")
    public List<ClaimNoteDto> listNotes(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @PathVariable String claimId
    ) {
        adjusterService.requireAdjuster(adjusterId);
        return claimService.listNotes(claimId);
    }

    @PostMapping("/claims/{claimId}/notes")
    public ResponseEntity<ClaimNoteDto> addNote(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @PathVariable String claimId,
            @Valid @RequestBody AddNoteRequest request
    ) {
        adjusterService.requireAdjuster(adjusterId);
        ClaimNoteDto note = claimService.addNote(claimId, adjusterId, ifMatch, request);
        ClaimDetailDto detail = claimService.get(claimId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .eTag(claimService.etag(detail))
                .body(note);
    }

    @GetMapping("/claims/{claimId}/events")
    public List<ClaimEventDto> listEvents(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @PathVariable String claimId
    ) {
        adjusterService.requireAdjuster(adjusterId);
        return claimService.listEvents(claimId);
    }

    @GetMapping("/claims/{claimId}/documents")
    public List<ClaimDocumentDto> listDocuments(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @PathVariable String claimId
    ) {
        adjusterService.requireAdjuster(adjusterId);
        return claimService.listDocuments(claimId);
    }

    @PostMapping("/claims/{claimId}/documents")
    public ResponseEntity<ClaimDocumentDto> uploadDocument(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @PathVariable String claimId,
            @RequestPart("file") MultipartFile file,
            @RequestParam("category") DocumentCategory category
    ) {
        adjusterService.requireAdjuster(adjusterId);
        ClaimDocumentDto document = claimService.uploadDocument(claimId, adjusterId, ifMatch, file, category);
        ClaimDetailDto detail = claimService.get(claimId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.ETAG, claimService.etag(detail))
                .body(document);
    }

    @GetMapping("/claims/{claimId}/messages")
    public List<ClaimMessageDto> listMessages(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @PathVariable String claimId
    ) {
        adjusterService.requireAdjuster(adjusterId);
        return claimService.listMessages(claimId);
    }

    @PostMapping("/claims/{claimId}/messages")
    public ResponseEntity<ClaimMessageDto> sendMessage(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @PathVariable String claimId,
            @Valid @RequestBody SendMessageRequest request
    ) {
        adjusterService.requireAdjuster(adjusterId);
        ClaimMessageDto message = claimService.sendMessage(claimId, adjusterId, ifMatch, request);
        ClaimDetailDto detail = claimService.get(claimId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .eTag(claimService.etag(detail))
                .body(message);
    }
}
