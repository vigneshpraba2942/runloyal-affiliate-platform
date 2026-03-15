package com.runloyal.platform.affiliate;

import com.runloyal.platform.affiliate.dto.AffiliateCreateRequest;
import com.runloyal.platform.affiliate.dto.AffiliateResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tenants/{tenantId}/affiliates")
public class AffiliateController {
	private final AffiliateService affiliateService;

	public AffiliateController(AffiliateService affiliateService) {
		this.affiliateService = affiliateService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AffiliateResponse create(@PathVariable Long tenantId, @Valid @RequestBody AffiliateCreateRequest request) {
		return affiliateService.create(tenantId, request);
	}

	@GetMapping
	public List<AffiliateResponse> list(@PathVariable Long tenantId) {
		return affiliateService.list(tenantId);
	}

	@GetMapping("/{id}")
	public AffiliateResponse get(@PathVariable Long tenantId, @PathVariable Long id) {
		return affiliateService.get(tenantId, id);
	}
}

