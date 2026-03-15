package com.runloyal.platform.affiliate;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AffiliateRepository extends JpaRepository<AffiliateEntity, Long> {
	List<AffiliateEntity> findByTenantId(Long tenantId);
	Optional<AffiliateEntity> findByTenantIdAndId(Long tenantId, Long id);
}

