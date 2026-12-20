package com.protectyou.claims.repository;

import com.protectyou.claims.domain.Claim;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaimRepository extends JpaRepository<Claim, String>, JpaSpecificationExecutor<Claim> {

    @Query("""
            select c from Claim c
            join fetch c.policy
            join fetch c.claimant
            left join fetch c.repairer
            where c.id = :id
            """)
    Optional<Claim> findDetailedById(@Param("id") String id);
}
