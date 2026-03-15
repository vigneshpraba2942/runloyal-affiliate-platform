package com.runloyal.platform.tracking;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "click_events")
public class ClickEventEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "tenant_id", nullable = false)
	private Long tenantId;

	@Column(name = "affiliate_id")
	private Long affiliateId;

	@Column(name = "item_id")
	private Long itemId;

	@Column(name = "campaign_id")
	private Long campaignId;

	@Column(name = "occurred_at", nullable = false)
	private Instant occurredAt;

	@Column(name = "ip_address", nullable = false, length = 64)
	private String ipAddress;

	@Column(name = "user_agent", nullable = false, length = 512)
	private String userAgent;

	@Column(name = "utm_source", nullable = false, length = 120)
	private String utmSource;

	@Column(name = "utm_campaign", nullable = false, length = 120)
	private String utmCampaign;

	public Long getId() { return id; }
	public Long getTenantId() { return tenantId; }
	public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
	public Long getAffiliateId() { return affiliateId; }
	public void setAffiliateId(Long affiliateId) { this.affiliateId = affiliateId; }
	public Long getItemId() { return itemId; }
	public void setItemId(Long itemId) { this.itemId = itemId; }
	public Long getCampaignId() { return campaignId; }
	public void setCampaignId(Long campaignId) { this.campaignId = campaignId; }
	public Instant getOccurredAt() { return occurredAt; }
	public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
	public String getIpAddress() { return ipAddress; }
	public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
	public String getUserAgent() { return userAgent; }
	public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
	public String getUtmSource() { return utmSource; }
	public void setUtmSource(String utmSource) { this.utmSource = utmSource; }
	public String getUtmCampaign() { return utmCampaign; }
	public void setUtmCampaign(String utmCampaign) { this.utmCampaign = utmCampaign; }
}

