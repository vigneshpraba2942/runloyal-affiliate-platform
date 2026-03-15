package com.runloyal.platform.item;

import com.runloyal.platform.common.NotFoundException;
import com.runloyal.platform.item.dto.ItemCreateRequest;
import com.runloyal.platform.item.dto.ItemResponse;
import com.runloyal.platform.tenant.TenantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {
	private final ItemRepository itemRepository;
	private final TenantService tenantService;

	public ItemService(ItemRepository itemRepository, TenantService tenantService) {
		this.itemRepository = itemRepository;
		this.tenantService = tenantService;
	}

	@Transactional
	public ItemResponse create(Long tenantId, ItemCreateRequest request) {
		tenantService.requireTenant(tenantId);
		ItemEntity e = new ItemEntity();
		e.setTenantId(tenantId);
		e.setName(request.name());
		e.setType(request.type());
		e.setCategory(request.category());
		e.setPrice(request.price());
		return toResponse(itemRepository.save(e));
	}

	@Transactional(readOnly = true)
	public List<ItemResponse> list(Long tenantId) {
		tenantService.requireTenant(tenantId);
		return itemRepository.findByTenantId(tenantId).stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public ItemResponse get(Long tenantId, Long id) {
		return toResponse(requireItem(tenantId, id));
	}

	@Transactional(readOnly = true)
	public ItemEntity requireItem(Long tenantId, Long id) {
		tenantService.requireTenant(tenantId);
		return itemRepository.findByTenantIdAndId(tenantId, id)
				.orElseThrow(() -> new NotFoundException("Item not found: " + id));
	}

	private ItemResponse toResponse(ItemEntity e) {
		return new ItemResponse(e.getId(), e.getTenantId(), e.getName(), e.getType(), e.getCategory(), e.getPrice(), e.getCreatedAt());
	}
}

