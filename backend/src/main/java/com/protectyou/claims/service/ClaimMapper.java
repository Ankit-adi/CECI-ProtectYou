package com.protectyou.claims.service;

import com.protectyou.claims.api.ClaimDetailDto;
import com.protectyou.claims.api.ClaimDocumentDto;
import com.protectyou.claims.api.ClaimEventDto;
import com.protectyou.claims.api.ClaimMessageDto;
import com.protectyou.claims.api.ClaimNoteDto;
import com.protectyou.claims.api.ClaimSummaryDto;
import com.protectyou.claims.api.ClaimantDto;
import com.protectyou.claims.api.MoneyDto;
import com.protectyou.claims.api.PolicyDto;
import com.protectyou.claims.api.RepairerDto;
import com.protectyou.claims.domain.Claim;
import com.protectyou.claims.domain.ClaimDocument;
import com.protectyou.claims.domain.ClaimEvent;
import com.protectyou.claims.domain.ClaimMessage;
import com.protectyou.claims.domain.ClaimNote;
import com.protectyou.claims.domain.Claimant;
import com.protectyou.claims.domain.Policy;
import com.protectyou.claims.domain.Repairer;
import java.math.RoundingMode;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class ClaimMapper {

    private final SlaCalculator slaCalculator;

    public ClaimMapper(SlaCalculator slaCalculator) {
        this.slaCalculator = slaCalculator;
    }

    public int apiVersion(Claim claim) {
        long stored = claim.getVersion() == null ? 0L : claim.getVersion();
        return (int) stored + 1;
    }

    public ClaimSummaryDto toSummary(Claim claim, Instant now) {
        return new ClaimSummaryDto(
                claim.getId(),
                claim.getClaimNumber(),
                claim.getMarket(),
                claim.getLineOfBusiness(),
                claim.getStatus(),
                claim.getPriority(),
                claim.getClaimant().getName(),
                claim.getAssigneeId(),
                money(claim),
                slaCalculator.calculate(claim, now),
                apiVersion(claim),
                claim.getUpdatedAt()
        );
    }

    public ClaimDetailDto toDetail(Claim claim, Instant now) {
        Claimant claimant = claim.getClaimant();
        Policy policy = claim.getPolicy();
        Repairer repairer = claim.getRepairer();
        return new ClaimDetailDto(
                claim.getId(),
                claim.getClaimNumber(),
                claim.getMarket(),
                claim.getLineOfBusiness(),
                claim.getStatus(),
                claim.getPriority(),
                claimant.getName(),
                claim.getAssigneeId(),
                money(claim),
                slaCalculator.calculate(claim, now),
                apiVersion(claim),
                claim.getUpdatedAt(),
                new ClaimantDto(claimant.getId(), claimant.getName(), claimant.getEmail(), claimant.getPhone(),
                        claimant.getAddress()),
                new PolicyDto(policy.getId(), policy.getPolicyNumber(), policy.getMarket(), policy.getLineOfBusiness(),
                        claimant.getId(), policy.getCurrency()),
                claim.getIncidentDate(),
                claim.getDescription(),
                claim.getLocation(),
                claim.getVehicleRegistration(),
                claim.getPropertyReference(),
                repairer == null ? null : new RepairerDto(repairer.getId(), repairer.getName(), repairer.getMarket()),
                StatusTransitionRules.allowedFrom(claim.getStatus()),
                claim.getCreatedAt()
        );
    }

    public ClaimNoteDto toNote(ClaimNote note) {
        return new ClaimNoteDto(note.getId(), note.getClaimId(), note.getAuthorId(), note.getBody(), note.getCreatedAt());
    }

    public ClaimEventDto toEvent(ClaimEvent event) {
        return new ClaimEventDto(event.getId(), event.getClaimId(), event.getType(), event.getActorId(),
                event.getSummary(), event.getCreatedAt());
    }

    public ClaimDocumentDto toDocument(ClaimDocument document) {
        return new ClaimDocumentDto(document.getId(), document.getClaimId(), document.getFileName(),
                document.getContentType(), document.getSizeBytes(), document.getCategory(), document.getUploadedBy(),
                document.getUploadedAt());
    }

    public ClaimMessageDto toMessage(ClaimMessage message) {
        return new ClaimMessageDto(message.getId(), message.getClaimId(), message.getAuthorId(), message.getAuthorRole(),
                message.getBody(), message.getCreatedAt());
    }

    private MoneyDto money(Claim claim) {
        return new MoneyDto(claim.getReserveAmount().setScale(2, RoundingMode.HALF_UP).toPlainString(),
                claim.getCurrency());
    }
}
