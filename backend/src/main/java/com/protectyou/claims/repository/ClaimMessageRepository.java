package com.protectyou.claims.repository;

import com.protectyou.claims.domain.ClaimMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimMessageRepository extends JpaRepository<ClaimMessage, String> {
    List<ClaimMessage> findByClaimIdOrderByCreatedAtAsc(String claimId);
}
