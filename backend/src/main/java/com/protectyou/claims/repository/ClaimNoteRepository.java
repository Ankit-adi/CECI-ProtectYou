package com.protectyou.claims.repository;

import com.protectyou.claims.domain.ClaimNote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimNoteRepository extends JpaRepository<ClaimNote, String> {
    List<ClaimNote> findByClaimIdOrderByCreatedAtAsc(String claimId);
}
