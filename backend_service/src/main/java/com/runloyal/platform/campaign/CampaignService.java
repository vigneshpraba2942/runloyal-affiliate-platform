package com.runloyal.platform.campaign;

import com.runloyal.platform.campaign.dto.CampaignCreateRequest;
import com.runloyal.platform.campaign.dto.CampaignResponse;
import com.runloyal.platform.common.NotFoundException;
import com.runloyal.platform.tenant.TenantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CampaignService {
	private final CampaignRepository campaignRepository;
	private final TenantService tenantService;

	public CampaignService(CampaignRepository campaignRepository, TenantService tenantService) {
		this.campaignRepository = campaignRepository;
		this.tenantService = tenantService;
	}

	@Transactional
	public CampaignResponse create(Long tenantId, CampaignCreateRequest request) {
		tenantService.requireTenant(tenantId);
		CampaignEntity e = new CampaignEntity();
		e.setTenantId(tenantId);
		e.setName(request.name());
		e.setDescription(request.description());
		return toResponse(campaignRepository.save(e));
	}

	@Transactional(readOnly = true)
	public List<CampaignResponse> list(Long tenantId) {
		tenantService.requireTenant(tenantId);
		return campaignRepository.findByTenantId(tenantId).stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public CampaignResponse get(Long tenantId, Long id) {
		return toResponse(requireCampaign(tenantId, id));
	}

	@Transactional(readOnly = true)
	public CampaignEntity requireCampaign(Long tenantId, Long id) {
		tenantService.requireTenant(tenantId);
		return campaignRepository.findByTenantIdAndId(tenantId, id)
				.orElseThrow(() -> new NotFoundException("Campaign not found: " + id));
	}

	private CampaignResponse toResponse(CampaignEntity e) {
		return new CampaignResponse(e.getId(), e.getTenantId(), e.getName(), e.getDescription(), e.getCreatedAt());
	}
}

