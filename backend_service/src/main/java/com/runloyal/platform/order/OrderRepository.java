package com.runloyal.platform.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

	@Query("""
		select count(o) from OrderEntity o
		where o.tenantId = :tenantId
		  and o.occurredAt between :from and :to
		  and (:affiliateId is null or o.affiliateId = :affiliateId)
		  and (:campaignId is null or o.campaignId = :campaignId)
		  and (:itemId is null or o.itemId = :itemId)
		""")
	long countForAnalytics(
			@Param("tenantId") Long tenantId,
			@Param("from") Instant from,
			@Param("to") Instant to,
			@Param("affiliateId") Long affiliateId,
			@Param("campaignId") Long campaignId,
			@Param("itemId") Long itemId
	);

	@Query("""
		select coalesce(sum(o.orderValue), 0) from OrderEntity o
		where o.tenantId = :tenantId
		  and o.occurredAt between :from and :to
		  and (:affiliateId is null or o.affiliateId = :affiliateId)
		  and (:campaignId is null or o.campaignId = :campaignId)
		  and (:itemId is null or o.itemId = :itemId)
		""")
	BigDecimal revenueForAnalytics(
			@Param("tenantId") Long tenantId,
			@Param("from") Instant from,
			@Param("to") Instant to,
			@Param("affiliateId") Long affiliateId,
			@Param("campaignId") Long campaignId,
			@Param("itemId") Long itemId
	);
}

