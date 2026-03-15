package com.runloyal.platform.affiliateLink;

import com.runloyal.platform.tracking.ClickTrackingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShortLinkController {

	private final AffiliateLinkService affiliateLinkService;
	private final ClickTrackingService clickTrackingService;

	public ShortLinkController(AffiliateLinkService affiliateLinkService, ClickTrackingService clickTrackingService) {
		this.affiliateLinkService = affiliateLinkService;
		this.clickTrackingService = clickTrackingService;
	}

	@GetMapping("/r/{code}")
	public ResponseEntity<Void> redirect(@PathVariable("code") String code, HttpServletRequest request) {
		AffiliateLinkEntity link = affiliateLinkService.getByShortCode(code);

		String ip = request.getRemoteAddr();
		String userAgent = request.getHeader("User-Agent");

		clickTrackingService.trackClick(
				link.getTenantId(),
				link.getAffiliateId(),
				link.getItemId(),
				link.getCampaignId(),
				ip,
				userAgent,
				link.getUtmSource(),
				link.getUtmCampaign()
		);

		return ResponseEntity.status(302)
				.header(HttpHeaders.LOCATION, link.getFullUrl())
				.build();
	}
}

