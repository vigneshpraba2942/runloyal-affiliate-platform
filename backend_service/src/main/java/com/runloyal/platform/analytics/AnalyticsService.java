package com.runloyal.platform.analytics;

import com.runloyal.platform.analytics.dto.AnalyticsSummaryResponse;
import com.runloyal.platform.commission.CommissionRepository;
import com.runloyal.platform.order.OrderRepository;
import com.runloyal.platform.tracking.ClickEventRepository;
import com.runloyal.platform.tenant.TenantService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class AnalyticsService {

	private final ClickEventRepository clickEventRepository;
	private final OrderRepository orderRepository;
	private final CommissionRepository commissionRepository;
	private final TenantService tenantService;

	public AnalyticsService(
			ClickEventRepository clickEventRepository,
			OrderRepository orderRepository,
			CommissionRepository commissionRepository,
			TenantService tenantService
	) {
		this.clickEventRepository = clickEventRepository;
		this.orderRepository = orderRepository;
		this.commissionRepository = commissionRepository;
		this.tenantService = tenantService;
	}

	public AnalyticsSummaryResponse summary(
			Long tenantId,
			Long affiliateId,
			Long campaignId,
			Long itemId,
			Instant from,
			Instant to
	) {
		tenantService.requireTenant(tenantId);

		long clicks = clickEventRepository.countForAnalytics(tenantId, from, to, affiliateId, campaignId, itemId);
		long orders = orderRepository.countForAnalytics(tenantId, from, to, affiliateId, campaignId, itemId);
		BigDecimal revenue = orderRepository.revenueForAnalytics(tenantId, from, to, affiliateId, campaignId, itemId);
		BigDecimal commission = commissionRepository.commissionForAnalytics(tenantId, from, to, affiliateId, campaignId, itemId);

		return new AnalyticsSummaryResponse(clicks, orders, revenue, commission);
	}
}

