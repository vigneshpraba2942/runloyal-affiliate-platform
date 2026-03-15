package com.runloyal.platform.campaign;

import com.runloyal.platform.campaign.dto.CampaignCreateRequest;
import com.runloyal.platform.campaign.dto.CampaignResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tenants/{tenantId}/campaigns")
public class CampaignController {
	private final CampaignService campaignService;

	public CampaignController(CampaignService campaignService) {
		this.campaignService = campaignService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CampaignResponse create(@PathVariable Long tenantId, @Valid @RequestBody CampaignCreateRequest request) {
		return campaignService.create(tenantId, request);
	}

	@GetMapping
	public List<CampaignResponse> list(@PathVariable Long tenantId) {
		return campaignService.list(tenantId);
	}

	@GetMapping("/{id}")
	public CampaignResponse get(@PathVariable Long tenantId, @PathVariable Long id) {
		return campaignService.get(tenantId, id);
	}
}

