package com.runloyal.platform.campaign;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CampaignRepository extends JpaRepository<CampaignEntity, Long> {
	List<CampaignEntity> findByTenantId(Long tenantId);
	Optional<CampaignEntity> findByTenantIdAndId(Long tenantId, Long id);
}

