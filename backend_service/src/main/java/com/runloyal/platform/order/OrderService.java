package com.runloyal.platform.order;

import com.runloyal.platform.commission.CommissionEntity;
import com.runloyal.platform.commission.CommissionRepository;
import com.runloyal.platform.item.ItemService;
import com.runloyal.platform.order.dto.OrderCreateRequest;
import com.runloyal.platform.order.dto.OrderResponse;
import com.runloyal.platform.tenant.TenantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class OrderService {
	private static final BigDecimal COMMISSION_RATE = new BigDecimal("0.10");

	private final OrderRepository orderRepository;
	private final CommissionRepository commissionRepository;
	private final TenantService tenantService;
	private final ItemService itemService;

	public OrderService(
			OrderRepository orderRepository,
			CommissionRepository commissionRepository,
			TenantService tenantService,
			ItemService itemService
	) {
		this.orderRepository = orderRepository;
		this.commissionRepository = commissionRepository;
		this.tenantService = tenantService;
		this.itemService = itemService;
	}

	@Transactional
	public OrderResponse create(OrderCreateRequest request) {
		Long tenantId = request.tenantId();
		tenantService.requireTenant(tenantId);
		itemService.requireItem(tenantId, request.itemId());

		Long affiliateId = parseAffiliateId(request.utmSource());
		Long campaignId = parseCampaignId(request.utmCampaign());

		OrderEntity order = new OrderEntity();
		order.setTenantId(tenantId);
		order.setItemId(request.itemId());
		order.setAffiliateId(affiliateId);
		order.setCampaignId(campaignId);
		order.setOrderValue(request.orderValue());
		order.setUtmSource(request.utmSource());
		order.setUtmCampaign(request.utmCampaign());

		OrderEntity savedOrder = orderRepository.save(order);

		BigDecimal commissionAmount = savedOrder.getOrderValue().multiply(COMMISSION_RATE);

		CommissionEntity commission = new CommissionEntity();
		commission.setTenantId(tenantId);
		commission.setOrderId(savedOrder.getId());
		commission.setAffiliateId(affiliateId);
		commission.setItemId(savedOrder.getItemId());
		commission.setCommission(commissionAmount);
		commissionRepository.save(commission);

		return new OrderResponse(
				savedOrder.getId(),
				savedOrder.getTenantId(),
				savedOrder.getAffiliateId(),
				savedOrder.getItemId(),
				savedOrder.getCampaignId(),
				savedOrder.getOrderValue(),
				commissionAmount,
				savedOrder.getOccurredAt()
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

