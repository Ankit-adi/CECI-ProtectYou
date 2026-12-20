package com.protectyou.claims.service;

import com.protectyou.claims.domain.ClaimStatus;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class StatusTransitionRules {

    private static final Map<ClaimStatus, Set<ClaimStatus>> ALLOWED = new EnumMap<>(ClaimStatus.class);

    static {
        ALLOWED.put(ClaimStatus.SUBMITTED, EnumSet.of(ClaimStatus.ASSIGNED));
        ALLOWED.put(ClaimStatus.ASSIGNED, EnumSet.of(ClaimStatus.UNDER_REVIEW));
        ALLOWED.put(ClaimStatus.UNDER_REVIEW, EnumSet.of(
                ClaimStatus.ADDITIONAL_INFO_REQUIRED,
                ClaimStatus.APPROVED,
                ClaimStatus.REJECTED
        ));
        ALLOWED.put(ClaimStatus.ADDITIONAL_INFO_REQUIRED, EnumSet.of(ClaimStatus.UNDER_REVIEW));
        ALLOWED.put(ClaimStatus.APPROVED, EnumSet.of(ClaimStatus.SETTLED));
        ALLOWED.put(ClaimStatus.REJECTED, EnumSet.of(ClaimStatus.CLOSED));
        ALLOWED.put(ClaimStatus.SETTLED, EnumSet.of(ClaimStatus.CLOSED));
        ALLOWED.put(ClaimStatus.CLOSED, EnumSet.noneOf(ClaimStatus.class));
    }

    private StatusTransitionRules() {
    }

    public static boolean isAllowed(ClaimStatus from, ClaimStatus to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    public static List<ClaimStatus> allowedFrom(ClaimStatus from) {
        return ALLOWED.getOrDefault(from, Set.of()).stream().sorted().toList();
    }

    public static boolean requiresAssigneeDecision(ClaimStatus to) {
        return to == ClaimStatus.APPROVED || to == ClaimStatus.REJECTED;
    }
}
