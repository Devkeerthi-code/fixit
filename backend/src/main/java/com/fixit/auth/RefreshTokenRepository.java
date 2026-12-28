package com.fixit.auth;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /** Also expires every token in the family, so the short reuse grace for rotated tokens can't revive an ended session. */
    @Modifying
    @Query("update RefreshToken r set r.revokedAt = coalesce(r.revokedAt, :now), r.expiresAt = :now where r.familyId = :familyId")
    int revokeFamily(UUID familyId, Instant now);
}
