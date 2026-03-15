package com.runloyal.platform.commission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;

public interface CommissionRepository extends JpaRepository<CommissionEntity, Long> {

	@Query("""
		select coalesce(sum(c.commission), 0) from CommissionEntity c
		where c.tenantId = :tenantId
		  and c.occurredAt between :from and :to
		  and (:affiliateId is null or c.affiliateId = :affiliateId)
		  and (:campaignId is null or c.orderId in (
		      select o.id from OrderEntity o
		      where o.campaignId = :campaignId
		  ))
		  and (:itemId is null or c.itemId = :itemId)
		""")
	BigDecimal commissionForAnalytics(
			@Param("tenantId") Long tenantId,
			@Param("from") Instant from,
			@Param("to") Instant to,
			@Param("affiliateId") Long affiliateId,
			@Param("campaignId") Long campaignId,
			@Param("itemId") Long itemId
	);
}

