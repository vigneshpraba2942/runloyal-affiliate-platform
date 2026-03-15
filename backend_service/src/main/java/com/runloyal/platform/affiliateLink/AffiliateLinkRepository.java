package com.runloyal.platform.affiliateLink;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AffiliateLinkRepository extends JpaRepository<AffiliateLinkEntity, Long> {
	Optional<AffiliateLinkEntity> findByShortCode(String shortCode);
}

