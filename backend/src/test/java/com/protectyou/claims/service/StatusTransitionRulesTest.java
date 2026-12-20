package com.protectyou.claims.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.protectyou.claims.domain.ClaimStatus;
import java.util.List;
import org.junit.jupiter.api.Test;

class StatusTransitionRulesTest {

    @Test
    void allowsTheDocumentedLifecycle() {
        assertTrue(StatusTransitionRules.isAllowed(ClaimStatus.SUBMITTED, ClaimStatus.ASSIGNED));
        assertTrue(StatusTransitionRules.isAllowed(ClaimStatus.ASSIGNED, ClaimStatus.UNDER_REVIEW));
        assertTrue(StatusTransitionRules.isAllowed(ClaimStatus.UNDER_REVIEW, ClaimStatus.ADDITIONAL_INFO_REQUIRED));
        assertTrue(StatusTransitionRules.isAllowed(ClaimStatus.UNDER_REVIEW, ClaimStatus.APPROVED));
        assertTrue(StatusTransitionRules.isAllowed(ClaimStatus.UNDER_REVIEW, ClaimStatus.REJECTED));
        assertTrue(StatusTransitionRules.isAllowed(ClaimStatus.ADDITIONAL_INFO_REQUIRED, ClaimStatus.UNDER_REVIEW));
        assertTrue(StatusTransitionRules.isAllowed(ClaimStatus.APPROVED, ClaimStatus.SETTLED));
        assertTrue(StatusTransitionRules.isAllowed(ClaimStatus.REJECTED, ClaimStatus.CLOSED));
        assertTrue(StatusTransitionRules.isAllowed(ClaimStatus.SETTLED, ClaimStatus.CLOSED));
    }

    @Test
    void rejectsIllegalJumpsAndTerminalMoves() {
        assertFalse(StatusTransitionRules.isAllowed(ClaimStatus.SUBMITTED, ClaimStatus.SETTLED));
        assertFalse(StatusTransitionRules.isAllowed(ClaimStatus.ASSIGNED, ClaimStatus.APPROVED));
        assertFalse(StatusTransitionRules.isAllowed(ClaimStatus.CLOSED, ClaimStatus.UNDER_REVIEW));
        assertFalse(StatusTransitionRules.isAllowed(ClaimStatus.APPROVED, ClaimStatus.REJECTED));
        assertEquals(List.of(), StatusTransitionRules.allowedFrom(ClaimStatus.CLOSED));
    }

    @Test
    void approveAndRejectRequireTheAssignee() {
        assertTrue(StatusTransitionRules.requiresAssigneeDecision(ClaimStatus.APPROVED));
        assertTrue(StatusTransitionRules.requiresAssigneeDecision(ClaimStatus.REJECTED));
        assertFalse(StatusTransitionRules.requiresAssigneeDecision(ClaimStatus.SETTLED));
    }
}
