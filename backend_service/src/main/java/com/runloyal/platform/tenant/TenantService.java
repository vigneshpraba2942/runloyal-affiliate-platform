package com.runloyal.platform.tenant;

import com.runloyal.platform.common.NotFoundException;
import com.runloyal.platform.tenant.dto.TenantCreateRequest;
import com.runloyal.platform.tenant.dto.TenantResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TenantService {
	private final TenantRepository tenantRepository;

	public TenantService(TenantRepository tenantRepository) {
		this.tenantRepository = tenantRepository;
	}

	@Transactional
	public TenantResponse create(TenantCreateRequest request) {
		TenantEntity entity = new TenantEntity();
		entity.setName(request.name());
		entity.setDomain(normalizeDomain(request.domain()));
		entity.setStatus(request.status());
		TenantEntity saved = tenantRepository.save(entity);
		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	public List<TenantResponse> list() {
		return tenantRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public TenantResponse get(Long id) {
		return toResponse(requireTenant(id));
	}

	@Transactional(readOnly = true)
	public TenantEntity requireTenant(Long id) {
		return tenantRepository.findById(id).orElseThrow(() -> new NotFoundException("Tenant not found: " + id));
	}

	@Transactional(readOnly = true)
	public TenantEntity requireTenantByDomain(String domain) {
		return tenantRepository.findByDomain(normalizeDomain(domain))
				.orElseThrow(() -> new NotFoundException("Tenant not found for domain: " + domain));
	}

	private TenantResponse toResponse(TenantEntity e) {
		return new TenantResponse(e.getId(), e.getName(), e.getDomain(), e.getStatus(), e.getCreatedAt());
	}

	private String normalizeDomain(String domain) {
		return domain == null ? null : domain.trim().toLowerCase();
	}
}

