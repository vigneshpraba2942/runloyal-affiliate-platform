package com.runloyal.platform.item;

import com.runloyal.platform.item.dto.ItemCreateRequest;
import com.runloyal.platform.item.dto.ItemResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tenants/{tenantId}/items")
public class ItemController {
	private final ItemService itemService;

	public ItemController(ItemService itemService) {
		this.itemService = itemService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ItemResponse create(@PathVariable Long tenantId, @Valid @RequestBody ItemCreateRequest request) {
		return itemService.create(tenantId, request);
	}

	@GetMapping
	public List<ItemResponse> list(@PathVariable Long tenantId) {
		return itemService.list(tenantId);
	}

	@GetMapping("/{id}")
	public ItemResponse get(@PathVariable Long tenantId, @PathVariable Long id) {
		return itemService.get(tenantId, id);
	}
}

