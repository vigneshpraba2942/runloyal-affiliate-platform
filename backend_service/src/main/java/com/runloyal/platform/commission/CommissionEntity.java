package com.runloyal.platform.commission;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "commissions")
public class CommissionEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "tenant_id", nullable = false)
	private Long tenantId;

	@Column(name = "order_id", nullable = false)
	private Long orderId;

	@Column(name = "affiliate_id")
	private Long affiliateId;

	@Column(name = "item_id", nullable = false)
	private Long itemId;

	@Column(name = "commission", nullable = false, precision = 12, scale = 2)
	private BigDecimal commission;

	@Column(name = "occurred_at", nullable = false)
	private Instant occurredAt;

	@PrePersist
	void prePersist() {
		if (occurredAt == null) occurredAt = Instant.now();
	}

	public Long getId() { return id; }
	public Long getTenantId() { return tenantId; }
	public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
	public Long getOrderId() { return orderId; }
	public void setOrderId(Long orderId) { this.orderId = orderId; }
	public Long getAffiliateId() { return affiliateId; }
	public void setAffiliateId(Long affiliateId) { this.affiliateId = affiliateId; }
	public Long getItemId() { return itemId; }
	public void setItemId(Long itemId) { this.itemId = itemId; }
	public BigDecimal getCommission() { return commission; }
	public void setCommission(BigDecimal commission) { this.commission = commission; }
	public Instant getOccurredAt() { return occurredAt; }
	public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
}

