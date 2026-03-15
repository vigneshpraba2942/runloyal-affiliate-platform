package com.runloyal.platform.affiliateLink;

import com.runloyal.platform.affiliateLink.dto.AffiliateLinkCreateRequest;
import com.runloyal.platform.affiliateLink.dto.AffiliateLinkResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/affiliate-links")
public class AffiliateLinkController {

	private final AffiliateLinkService affiliateLinkService;

	public AffiliateLinkController(AffiliateLinkService affiliateLinkService) {
		this.affiliateLinkService = affiliateLinkService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AffiliateLinkResponse create(@Valid @RequestBody AffiliateLinkCreateRequest request) {
		return affiliateLinkService.create(request);
	}
}

