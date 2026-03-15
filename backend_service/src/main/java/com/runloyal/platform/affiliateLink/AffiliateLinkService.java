package com.runloyal.platform.affiliateLink;

import com.runloyal.platform.affiliate.AffiliateService;
import com.runloyal.platform.affiliateLink.dto.AffiliateLinkCreateRequest;
import com.runloyal.platform.affiliateLink.dto.AffiliateLinkResponse;
import com.runloyal.platform.campaign.CampaignService;
import com.runloyal.platform.item.ItemService;
import com.runloyal.platform.tenant.TenantEntity;
import com.runloyal.platform.tenant.TenantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
public class AffiliateLinkService {
	private final AffiliateLinkRepository affiliateLinkRepository;
	private final TenantService tenantService;
	private final AffiliateService affiliateService;
	private final ItemService itemService;
	private final CampaignService campaignService;

	private final SecureRandom random = new SecureRandom();

	public AffiliateLinkService(
			AffiliateLinkRepository affiliateLinkRepository,
			TenantService tenantService,
			AffiliateService affiliateService,
			ItemService itemService,
			CampaignService campaignService
	) {
		this.affiliateLinkRepository = affiliateLinkRepository;
		this.tenantService = tenantService;
		this.affiliateService = affiliateService;
		this.itemService = itemService;
		this.campaignService = campaignService;
	}

	@Transactional
	public AffiliateLinkResponse create(AffiliateLinkCreateRequest request) {
		Long tenantId = request.tenantId();

		TenantEntity tenant = tenantService.requireTenant(tenantId);
		affiliateService.requireAffiliate(tenantId, request.affiliateId());
		itemService.requireItem(tenantId, request.itemId());
		if (request.campaignId() != null) {
			campaignService.requireCampaign(tenantId, request.campaignId());
		}

		String utmSource = "affiliate_" + request.affiliateId();
		String utmCampaign = request.campaignId() != null ? "campaign_" + request.campaignId() : "direct";

		String tenantSegment = tenant.getDomain();
		String targetPath = "/item/" + request.itemId();
		String fullUrl = "https://runloyal.com/" + tenantSegment + targetPath +
			"?utm_source=" + utmSource +
			"&utm_campaign=" + utmCampaign;

		AffiliateLinkEntity entity = new AffiliateLinkEntity();
		entity.setTenantId(tenantId);
		entity.setAffiliateId(request.affiliateId());
		entity.setItemId(request.itemId());
		entity.setCampaignId(request.campaignId());
		entity.setUtmSource(utmSource);
		entity.setUtmCampaign(utmCampaign);
		entity.setTargetPath(targetPath);
		entity.setFullUrl(fullUrl);
		entity.setShortCode(generateShortCode());

		AffiliateLinkEntity saved = affiliateLinkRepository.save(entity);
		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	public AffiliateLinkEntity getByShortCode(String shortCode) {
		return affiliateLinkRepository.findByShortCode(shortCode)
				.orElseThrow(() -> new IllegalArgumentException("Short link not found"));
	}

	private AffiliateLinkResponse toResponse(AffiliateLinkEntity e) {
		return new AffiliateLinkResponse(
				e.getId(),
				e.getTenantId(),
				e.getAffiliateId(),
				e.getItemId(),
				e.getCampaignId(),
				e.getUtmSource(),
				e.getUtmCampaign(),
				e.getTargetPath(),
				e.getFullUrl(),
				e.getShortCode(),
				e.getCreatedAt()
		);
	}

	private String generateShortCode() {
		// 8 char URL-safe base62-ish code
		String alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
		StringBuilder sb = new StringBuilder(8);
		for (int i = 0; i < 8; i++) {
			sb.append(alphabet.charAt(random.nextInt(alphabet.length())));
		}
		return sb.toString();
	}
}

