package com.runloyal.platform.affiliate;

import com.runloyal.platform.common.NotFoundException;
import com.runloyal.platform.tenant.TenantService;
import com.runloyal.platform.affiliate.dto.AffiliateCreateRequest;
import com.runloyal.platform.affiliate.dto.AffiliateResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AffiliateService {
	private final AffiliateRepository affiliateRepository;
	private final TenantService tenantService;

	public AffiliateService(AffiliateRepository affiliateRepository, TenantService tenantService) {
		this.affiliateRepository = affiliateRepository;
		this.tenantService = tenantService;
	}

	@Transactional
	public AffiliateResponse create(Long tenantId, AffiliateCreateRequest request) {
		tenantService.requireTenant(tenantId);
		AffiliateEntity entity = new AffiliateEntity();
		entity.setTenantId(tenantId);
		entity.setName(request.name());
		entity.setEmail(request.email());
		entity.setStatus(request.status());
		AffiliateEntity saved = affiliateRepository.save(entity);
		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	public List<AffiliateResponse> list(Long tenantId) {
		tenantService.requireTenant(tenantId);
		return affiliateRepository.findByTenantId(tenantId).stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public AffiliateResponse get(Long tenantId, Long id) {
		return toResponse(requireAffiliate(tenantId, id));
	}

	@Transactional(readOnly = true)
	public AffiliateEntity requireAffiliate(Long tenantId, Long id) {
		tenantService.requireTenant(tenantId);
		return affiliateRepository.findByTenantIdAndId(tenantId, id)
				.orElseThrow(() -> new NotFoundException("Affiliate not found: " + id));
	}

	private AffiliateResponse toResponse(AffiliateEntity e) {
		return new AffiliateResponse(e.getId(), e.getTenantId(), e.getName(), e.getEmail(), e.getStatus(), e.getCreatedAt());
	}
}

