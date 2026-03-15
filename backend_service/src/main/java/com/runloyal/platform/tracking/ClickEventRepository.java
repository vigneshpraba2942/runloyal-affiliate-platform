package com.runloyal.platform.tracking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface ClickEventRepository extends JpaRepository<ClickEventEntity, Long> {

	@Query("""
		select count(c) from ClickEventEntity c
		where c.tenantId = :tenantId
		  and c.occurredAt between :from and :to
		  and (:affiliateId is null or c.affiliateId = :affiliateId)
		  and (:campaignId is null or c.campaignId = :campaignId)
		  and (:itemId is null or c.itemId = :itemId)
		""")
	long countForAnalytics(
			@Param("tenantId") Long tenantId,
			@Param("from") Instant from,
			@Param("to") Instant to,
			@Param("affiliateId") Long affiliateId,
			@Param("campaignId") Long campaignId,
			@Param("itemId") Long itemId
	);
}

