package com.runloyal.platform.order;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "orders")
public class OrderEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "tenant_id", nullable = false)
	private Long tenantId;

	@Column(name = "affiliate_id")
	private Long affiliateId;

	@Column(name = "item_id", nullable = false)
	private Long itemId;

	@Column(name = "campaign_id")
	private Long campaignId;

	@Column(name = "order_value", nullable = false, precision = 12, scale = 2)
	private BigDecimal orderValue;

	@Column(name = "utm_source", nullable = false, length = 120)
	private String utmSource;

	@Column(name = "utm_campaign", nullable = false, length = 120)
	private String utmCampaign;

	@Column(name = "occurred_at", nullable = false)
	private Instant occurredAt;

	@PrePersist
	void prePersist() {
		if (occurredAt == null) occurredAt = Instant.now();
	}

	public Long getId() { return id; }
	public Long getTenantId() { return tenantId; }
	public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
	public Long getAffiliateId() { return affiliateId; }
	public void setAffiliateId(Long affiliateId) { this.affiliateId = affiliateId; }
	public Long getItemId() { return itemId; }
	public void setItemId(Long itemId) { this.itemId = itemId; }
	public Long getCampaignId() { return campaignId; }
	public void setCampaignId(Long campaignId) { this.campaignId = campaignId; }
	public BigDecimal getOrderValue() { return orderValue; }
	public void setOrderValue(BigDecimal orderValue) { this.orderValue = orderValue; }
	public String getUtmSource() { return utmSource; }
	public void setUtmSource(String utmSource) { this.utmSource = utmSource; }
	public String getUtmCampaign() { return utmCampaign; }
	public void setUtmCampaign(String utmCampaign) { this.utmCampaign = utmCampaign; }
	public Instant getOccurredAt() { return occurredAt; }
	public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
}

