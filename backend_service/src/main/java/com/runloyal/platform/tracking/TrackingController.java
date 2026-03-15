package com.runloyal.platform.tracking;

import com.runloyal.platform.tenant.TenantEntity;
import com.runloyal.platform.tenant.TenantService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TrackingController {

	private final ClickTrackingService clickTrackingService;
	private final TenantService tenantService;

	public TrackingController(ClickTrackingService clickTrackingService, TenantService tenantService) {
		this.clickTrackingService = clickTrackingService;
		this.tenantService = tenantService;
	}

	@GetMapping("/track")
	public void track(
			@RequestParam("tenant") String tenantDomain,
			@RequestParam("utm_source") String utmSource,
			@RequestParam(name = "utm_campaign", required = false) String utmCampaign,
			@RequestParam(name = "utm_item", required = false) Long utmItem,
			HttpServletRequest request
	) {
		TenantEntity tenant = tenantService.requireTenantByDomain(tenantDomain);

		Long affiliateId = parseAffiliateId(utmSource);
		Long campaignId = parseCampaignId(utmCampaign);

		String ip = request.getRemoteAddr();
		String userAgent = request.getHeader("User-Agent");

		String finalCampaign = utmCampaign != null ? utmCampaign : "";

		clickTrackingService.trackClick(
				tenant.getId(),
				affiliateId,
				utmItem,
				campaignId,
				ip,
				userAgent,
				utmSource,
				finalCampaign
		);
	}

	private Long parseAffiliateId(String utmSource) {
		if (utmSource == null) return null;
		String[] parts = utmSource.split("_");
		try {
			return Long.parseLong(parts[parts.length - 1]);
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	private Long parseCampaignId(String utmCampaign) {
		if (utmCampaign == null) return null;
		String[] parts = utmCampaign.split("_");
		try {
			return Long.parseLong(parts[parts.length - 1]);
		} catch (NumberFormatException ex) {
			return null;
		}
	}
}

