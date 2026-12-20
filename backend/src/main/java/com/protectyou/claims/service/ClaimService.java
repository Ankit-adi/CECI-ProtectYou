package com.protectyou.claims.service;

import com.protectyou.claims.api.AddNoteRequest;
import com.protectyou.claims.api.ClaimDetailDto;
import com.protectyou.claims.api.ClaimDocumentDto;
import com.protectyou.claims.api.ClaimEventDto;
import com.protectyou.claims.api.ClaimListDto;
import com.protectyou.claims.api.ClaimMessageDto;
import com.protectyou.claims.api.ClaimNoteDto;
import com.protectyou.claims.api.ClaimSummaryDto;
import com.protectyou.claims.api.ExposureBucketDto;
import com.protectyou.claims.api.ExposureSummaryDto;
import com.protectyou.claims.api.FieldErrorDto;
import com.protectyou.claims.api.ReserveUpdateRequest;
import com.protectyou.claims.api.SendMessageRequest;
import com.protectyou.claims.api.TransitionRequest;
import com.protectyou.claims.domain.Claim;
import com.protectyou.claims.domain.ClaimDocument;
import com.protectyou.claims.domain.ClaimEvent;
import com.protectyou.claims.domain.ClaimMessage;
import com.protectyou.claims.domain.ClaimNote;
import com.protectyou.claims.domain.ClaimStatus;
import com.protectyou.claims.domain.DocumentCategory;
import com.protectyou.claims.domain.EventType;
import com.protectyou.claims.domain.LineOfBusiness;
import com.protectyou.claims.domain.MarketCode;
import com.protectyou.claims.domain.MessageAuthorRole;
import com.protectyou.claims.domain.Priority;
import com.protectyou.claims.error.ApiException;
import com.protectyou.claims.error.ErrorCode;
import com.protectyou.claims.repository.ClaimDocumentRepository;
import com.protectyou.claims.repository.ClaimEventRepository;
import com.protectyou.claims.repository.ClaimMessageRepository;
import com.protectyou.claims.repository.ClaimNoteRepository;
import com.protectyou.claims.repository.ClaimRepository;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ClaimService {

    private static final long MAX_FILE_BYTES = 10L * 1024 * 1024;

    private final ClaimRepository claimRepository;
    private final ClaimNoteRepository noteRepository;
    private final ClaimEventRepository eventRepository;
    private final ClaimDocumentRepository documentRepository;
    private final ClaimMessageRepository messageRepository;
    private final ClaimMapper mapper;
    private final SlaCalculator slaCalculator;
    private final Clock clock;
    private final Path uploadDir;

    public ClaimService(
            ClaimRepository claimRepository,
            ClaimNoteRepository noteRepository,
            ClaimEventRepository eventRepository,
            ClaimDocumentRepository documentRepository,
            ClaimMessageRepository messageRepository,
            ClaimMapper mapper,
            SlaCalculator slaCalculator,
            Clock clock,
            @Value("${protectyou.upload-dir}") String uploadDir
    ) {
        this.claimRepository = claimRepository;
        this.noteRepository = noteRepository;
        this.eventRepository = eventRepository;
        this.documentRepository = documentRepository;
        this.messageRepository = messageRepository;
        this.mapper = mapper;
        this.slaCalculator = slaCalculator;
        this.clock = clock;
        this.uploadDir = Path.of(uploadDir);
    }

    @Transactional(readOnly = true)
    public ClaimListDto list(String adjusterId, ClaimQuery query) {
        Instant now = clock.instant();
        String assigneeId = query.assigneeId() == null || query.assigneeId().isBlank()
                ? adjusterId
                : query.assigneeId();
        requireOwnAssignee(adjusterId, assigneeId);
        List<Claim> claims = claimRepository.findAll(specification(query, assigneeId));
        List<ClaimSummaryDto> items = claims.stream()
                .map(claim -> mapper.toSummary(claim, now))
                .filter(item -> query.slaBreached() == null || item.sla().breached() == query.slaBreached())
                .sorted(sort(query.sort()))
                .toList();
        return new ClaimListDto(items, items.size());
    }

    @Transactional(readOnly = true)
    public ClaimDetailDto get(String claimId, String adjusterId) {
        return mapper.toDetail(requireAccessibleClaim(claimId, adjusterId), clock.instant());
    }

    @Transactional
    public ClaimDetailDto transition(String claimId, String adjusterId, String ifMatch, TransitionRequest request) {
        Claim claim = requireWritableClaim(claimId, adjusterId, ifMatch);
        ClaimStatus from = claim.getStatus();
        ClaimStatus to = request.toStatus();
        if (!StatusTransitionRules.isAllowed(from, to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.ILLEGAL_TRANSITION,
                    "Cannot move claim from " + from + " to " + to);
        }
        if (to == ClaimStatus.REJECTED && (request.reason() == null || request.reason().isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.REASON_REQUIRED,
                    "A reason is required to reject a claim");
        }
        if (StatusTransitionRules.requiresAssigneeDecision(to)
                && (claim.getAssigneeId() == null || !claim.getAssigneeId().equals(adjusterId))) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN,
                    "Only the assigned adjuster can approve or reject this claim");
        }
        Instant now = clock.instant();
        applySlaPause(claim, from, to, now);
        if (to == ClaimStatus.ASSIGNED && (claim.getAssigneeId() == null || claim.getAssigneeId().isBlank())) {
            claim.setAssigneeId(adjusterId);
        }
        claim.setStatus(to);
        claim.setUpdatedAt(now);
        saveClaim(claim);
        String summary = "Status changed from " + from + " to " + to;
        if (request.reason() != null && !request.reason().isBlank()) {
            summary += ": " + request.reason();
        }
        recordEvent(claim.getId(), EventType.STATUS_CHANGED, adjusterId, summary, now);
        return mapper.toDetail(requireClaim(claimId), now);
    }

    @Transactional
    public ClaimDetailDto updateReserve(String claimId, String adjusterId, String ifMatch, ReserveUpdateRequest request) {
        Claim claim = requireWritableClaim(claimId, adjusterId, ifMatch);
        rejectIfClosed(claim);
        BigDecimal amount = parseAmount(request.amount());
        Instant now = clock.instant();
        claim.setReserveAmount(amount);
        claim.setUpdatedAt(now);
        saveClaim(claim);
        recordEvent(claim.getId(), EventType.RESERVE_UPDATED, adjusterId,
                "Reserve updated to " + amount.toPlainString() + " " + claim.getCurrency() + ": " + request.reason(),
                now);
        return mapper.toDetail(requireClaim(claimId), now);
    }

    @Transactional(readOnly = true)
    public List<ClaimNoteDto> listNotes(String claimId, String adjusterId) {
        requireAccessibleClaim(claimId, adjusterId);
        return noteRepository.findByClaimIdOrderByCreatedAtAsc(claimId).stream().map(mapper::toNote).toList();
    }

    @Transactional
    public ClaimNoteDto addNote(String claimId, String adjusterId, String ifMatch, AddNoteRequest request) {
        Claim claim = requireWritableClaim(claimId, adjusterId, ifMatch);
        rejectIfClosed(claim);
        Instant now = clock.instant();
        ClaimNote note = new ClaimNote(UUID.randomUUID().toString(), claimId, adjusterId, request.body().trim(), now);
        noteRepository.save(note);
        touch(claim, now);
        recordEvent(claimId, EventType.NOTE_ADDED, adjusterId, "Note added", now);
        return mapper.toNote(note);
    }

    @Transactional(readOnly = true)
    public List<ClaimEventDto> listEvents(String claimId, String adjusterId) {
        requireAccessibleClaim(claimId, adjusterId);
        return eventRepository.findByClaimIdOrderByCreatedAtAsc(claimId).stream().map(mapper::toEvent).toList();
    }

    @Transactional(readOnly = true)
    public List<ClaimDocumentDto> listDocuments(String claimId, String adjusterId) {
        requireAccessibleClaim(claimId, adjusterId);
        return documentRepository.findByClaimIdOrderByUploadedAtAsc(claimId).stream().map(mapper::toDocument).toList();
    }

    @Transactional(readOnly = true)
    public StoredDocument downloadDocument(String claimId, String documentId, String adjusterId) {
        requireAccessibleClaim(claimId, adjusterId);
        ClaimDocument document = documentRepository.findById(documentId)
                .filter(item -> claimId.equals(item.getClaimId()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.DOCUMENT_NOT_FOUND,
                        "Document not found: " + documentId));
        Path path = Path.of(document.getStoragePath());
        if (!Files.isRegularFile(path)) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.DOCUMENT_NOT_FOUND,
                    "Document file is missing: " + documentId);
        }
        try {
            return new StoredDocument(document.getFileName(), document.getContentType(), Files.readAllBytes(path));
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR,
                    "Could not read uploaded file");
        }
    }

    @Transactional
    public ClaimDocumentDto uploadDocument(String claimId, String adjusterId, String ifMatch, MultipartFile file,
                                           DocumentCategory category) {
        Claim claim = requireWritableClaim(claimId, adjusterId, ifMatch);
        rejectIfClosed(claim);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "A file is required",
                    List.of(new FieldErrorDto("file", "must not be empty")), null);
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, ErrorCode.FILE_TOO_LARGE,
                    "File exceeds 10 MB");
        }
        if (category == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "category is required",
                    List.of(new FieldErrorDto("category", "must not be null")), null);
        }
        Instant now = clock.instant();
        String documentId = UUID.randomUUID().toString();
        String originalName = file.getOriginalFilename() == null ? "upload.bin" : Path.of(file.getOriginalFilename())
                .getFileName().toString();
        Path destination = uploadDir.resolve(claimId).resolve(documentId + "-" + originalName);
        try {
            Files.createDirectories(destination.getParent());
            file.transferTo(destination);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR,
                    "Could not store uploaded file");
        }
        try {
            ClaimDocument document = new ClaimDocument(
                    documentId,
                    claimId,
                    originalName,
                    file.getContentType() == null ? "application/octet-stream" : file.getContentType(),
                    file.getSize(),
                    category,
                    adjusterId,
                    now,
                    destination.toString()
            );
            documentRepository.save(document);
            touch(claim, now);
            recordEvent(claimId, EventType.DOCUMENT_UPLOADED, adjusterId, "Document uploaded: " + originalName, now);
            return mapper.toDocument(document);
        } catch (RuntimeException ex) {
            try {
                Files.deleteIfExists(destination);
            } catch (IOException ignored) {
                // Best-effort cleanup after a failed metadata write.
            }
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<ClaimMessageDto> listMessages(String claimId, String adjusterId) {
        requireAccessibleClaim(claimId, adjusterId);
        return messageRepository.findByClaimIdOrderByCreatedAtAsc(claimId).stream().map(mapper::toMessage).toList();
    }

    @Transactional
    public ClaimMessageDto sendMessage(String claimId, String adjusterId, String ifMatch, SendMessageRequest request) {
        Claim claim = requireWritableClaim(claimId, adjusterId, ifMatch);
        if (claim.getStatus() == ClaimStatus.CLOSED) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CLAIM_CLOSED, "Cannot message on a closed claim");
        }
        if (claim.getRepairer() == null) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.REPAIRER_REQUIRED,
                    "Claim has no assigned repairer");
        }
        Instant now = clock.instant();
        ClaimMessage message = new ClaimMessage(UUID.randomUUID().toString(), claimId, adjusterId,
                MessageAuthorRole.ADJUSTER, request.body().trim(), now);
        messageRepository.save(message);
        touch(claim, now);
        recordEvent(claimId, EventType.MESSAGE_SENT, adjusterId, "Message sent to repairer", now);
        return mapper.toMessage(message);
    }

    @Transactional(readOnly = true)
    public ExposureSummaryDto exposure(String adjusterId, MarketCode market, LineOfBusiness lineOfBusiness, String assigneeId) {
        String scopedAssignee = assigneeId == null || assigneeId.isBlank() ? adjusterId : assigneeId;
        requireOwnAssignee(adjusterId, scopedAssignee);
        Instant now = clock.instant();
        List<Claim> claims = claimRepository.findAll(specification(
                new ClaimQuery(market, lineOfBusiness, null, null, null, scopedAssignee, null, "updatedAt"),
                scopedAssignee
        ));
        Map<MarketCode, BigDecimal> totals = new EnumMap<>(MarketCode.class);
        Map<MarketCode, Integer> counts = new EnumMap<>(MarketCode.class);
        Map<MarketCode, String> currencies = new EnumMap<>(MarketCode.class);
        int openCount = 0;
        for (Claim claim : claims) {
            if (claim.getStatus() == ClaimStatus.SETTLED || claim.getStatus() == ClaimStatus.CLOSED) {
                continue;
            }
            openCount++;
            totals.merge(claim.getMarket(), claim.getReserveAmount(), BigDecimal::add);
            counts.merge(claim.getMarket(), 1, Integer::sum);
            currencies.put(claim.getMarket(), claim.getCurrency());
        }
        List<ExposureBucketDto> buckets = totals.keySet().stream()
                .sorted()
                .map(code -> new ExposureBucketDto(
                        code,
                        currencies.get(code),
                        totals.get(code).setScale(2, RoundingMode.HALF_UP).toPlainString(),
                        counts.get(code)
                ))
                .toList();
        return new ExposureSummaryDto(now, buckets, openCount);
    }

    public String etag(ClaimDetailDto detail) {
        return "\"" + detail.version() + "\"";
    }

    public String etag(int version) {
        return "\"" + version + "\"";
    }

    private Specification<Claim> specification(ClaimQuery query, String assigneeId) {
        return (root, criteriaQuery, cb) -> {
            if (criteriaQuery != null && criteriaQuery.getResultType() != Long.class) {
                root.fetch("claimant", JoinType.INNER);
                root.fetch("policy", JoinType.INNER);
                root.fetch("repairer", JoinType.LEFT);
                criteriaQuery.distinct(true);
            }
            List<Predicate> predicates = new ArrayList<>();
            if (query.market() != null) {
                predicates.add(cb.equal(root.get("market"), query.market()));
            }
            if (query.lineOfBusiness() != null) {
                predicates.add(cb.equal(root.get("lineOfBusiness"), query.lineOfBusiness()));
            }
            if (query.status() != null) {
                predicates.add(cb.equal(root.get("status"), query.status()));
            }
            if (query.priority() != null) {
                predicates.add(cb.equal(root.get("priority"), query.priority()));
            }
            if (assigneeId != null && !assigneeId.isBlank()) {
                predicates.add(cb.equal(root.get("assigneeId"), assigneeId));
            }
            if (query.q() != null && !query.q().isBlank()) {
                String like = "%" + query.q().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("claimNumber")), like),
                        cb.like(cb.lower(root.get("claimant").get("name")), like),
                        cb.like(cb.lower(root.get("policy").get("policyNumber")), like),
                        cb.like(cb.lower(root.get("vehicleRegistration")), like),
                        cb.like(cb.lower(root.get("propertyReference")), like)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private Comparator<ClaimSummaryDto> sort(String sort) {
        String key = sort == null || sort.isBlank() ? "sla" : sort;
        return switch (key) {
            case "priority" -> Comparator.comparing((ClaimSummaryDto item) -> priorityRank(item.priority())).reversed()
                    .thenComparing(ClaimSummaryDto::claimNumber);
            case "age" -> Comparator.comparing((ClaimSummaryDto item) -> item.sla().ageHours()).reversed();
            case "updatedAt" -> Comparator.comparing(ClaimSummaryDto::updatedAt).reversed();
            default -> Comparator.comparing((ClaimSummaryDto item) -> item.sla().breached()).reversed()
                    .thenComparing(item -> item.sla().dueAt())
                    .thenComparing(item -> priorityRank(item.priority()), Comparator.reverseOrder());
        };
    }

    private int priorityRank(Priority priority) {
        return switch (priority) {
            case CRITICAL -> 4;
            case HIGH -> 3;
            case MEDIUM -> 2;
            case LOW -> 1;
        };
    }

    private Claim requireClaim(String claimId) {
        return claimRepository.findDetailedById(claimId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.CLAIM_NOT_FOUND,
                        "Claim not found: " + claimId));
    }

    private Claim requireAccessibleClaim(String claimId, String adjusterId) {
        Claim claim = requireClaim(claimId);
        if (claim.getAssigneeId() != null && !claim.getAssigneeId().isBlank()
                && !claim.getAssigneeId().equals(adjusterId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN,
                    "Only the assigned adjuster can access this claim");
        }
        return claim;
    }

    private void requireOwnAssignee(String adjusterId, String assigneeId) {
        if (!adjusterId.equals(assigneeId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN,
                    "Adjusters can list only their own caseload");
        }
    }

    private Claim requireWritableClaim(String claimId, String adjusterId, String ifMatch) {
        Claim claim = requireAccessibleClaim(claimId, adjusterId);
        int current = mapper.apiVersion(claim);
        if (ifMatch == null || ifMatch.isBlank()) {
            throw new ApiException(HttpStatus.PRECONDITION_FAILED, ErrorCode.PRECONDITION_REQUIRED,
                    "If-Match header is required", List.of(), current);
        }
        int expected = parseVersion(ifMatch);
        if (expected != current) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.VERSION_CONFLICT,
                    "Claim version does not match If-Match", List.of(), current);
        }
        return claim;
    }

    private void saveClaim(Claim claim) {
        try {
            claimRepository.saveAndFlush(claim);
        } catch (OptimisticLockingFailureException ex) {
            Claim latest = requireClaim(claim.getId());
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.VERSION_CONFLICT,
                    "Claim was updated by another request", List.of(), mapper.apiVersion(latest));
        }
    }

    private void touch(Claim claim, Instant now) {
        claim.setUpdatedAt(now);
        saveClaim(claim);
    }

    private void recordEvent(String claimId, EventType type, String actorId, String summary, Instant now) {
        eventRepository.save(new ClaimEvent(UUID.randomUUID().toString(), claimId, type, actorId, summary, now));
    }

    private void applySlaPause(Claim claim, ClaimStatus from, ClaimStatus to, Instant now) {
        if (to == ClaimStatus.ADDITIONAL_INFO_REQUIRED) {
            claim.setSlaPausedAt(now);
        } else if (from == ClaimStatus.ADDITIONAL_INFO_REQUIRED && claim.getSlaPausedAt() != null) {
            claim.addSlaPausedSeconds(Math.max(0, Duration.between(claim.getSlaPausedAt(), now).getSeconds()));
            claim.setSlaPausedAt(null);
        }
    }

    private void rejectIfClosed(Claim claim) {
        if (claim.getStatus() == ClaimStatus.CLOSED) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CLAIM_CLOSED, "Claim is closed");
        }
    }

    private BigDecimal parseAmount(String amount) {
        try {
            BigDecimal value = new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP);
            if (value.signum() < 0) {
                throw new NumberFormatException("negative");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "amount must be a decimal",
                    List.of(new FieldErrorDto("amount", "must be a non-negative decimal")), null);
        }
    }

    private int parseVersion(String ifMatch) {
        String raw = ifMatch.trim();
        if (raw.startsWith("\"") && raw.endsWith("\"") && raw.length() >= 2) {
            raw = raw.substring(1, raw.length() - 1);
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR,
                    "If-Match must be a claim version",
                    List.of(new FieldErrorDto("If-Match", "must be an integer version")), null);
        }
    }
}
