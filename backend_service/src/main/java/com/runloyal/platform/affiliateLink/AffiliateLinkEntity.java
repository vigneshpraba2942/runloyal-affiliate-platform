package com.runloyal.platform.affiliateLink;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "affiliate_links")
public class AffiliateLinkEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "tenant_id", nullable = false)
	private Long tenantId;

	@Column(name = "affiliate_id", nullable = false)
	private Long affiliateId;

	@Column(name = "item_id", nullable = false)
	private Long itemId;

	@Column(name = "campaign_id")
	private Long campaignId;

	@Column(name = "utm_source", nullable = false, length = 120)
	private String utmSource;

	@Column(name = "utm_campaign", nullable = false, length = 120)
	private String utmCampaign;

	@Column(name = "target_path", nullable = false, length = 500)
	private String targetPath;

	@Column(name = "full_url", nullable = false, length = 1200)
	private String fullUrl;

	@Column(name = "short_code", length = 40)
	private String shortCode;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@PrePersist
	void prePersist() {
		if (createdAt == null) createdAt = Instant.now();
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
	public String getUtmSource() { return utmSource; }
	public void setUtmSource(String utmSource) { this.utmSource = utmSource; }
	public String getUtmCampaign() { return utmCampaign; }
	public void setUtmCampaign(String utmCampaign) { this.utmCampaign = utmCampaign; }
	public String getTargetPath() { return targetPath; }
	public void setTargetPath(String targetPath) { this.targetPath = targetPath; }
	public String getFullUrl() { return fullUrl; }
	public void setFullUrl(String fullUrl) { this.fullUrl = fullUrl; }
	public String getShortCode() { return shortCode; }
	public void setShortCode(String shortCode) { this.shortCode = shortCode; }
	public Instant getCreatedAt() { return createdAt; }
}

