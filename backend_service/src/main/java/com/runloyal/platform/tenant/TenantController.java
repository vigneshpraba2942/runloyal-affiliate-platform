package com.runloyal.platform.tenant;

import com.runloyal.platform.tenant.dto.TenantCreateRequest;
import com.runloyal.platform.tenant.dto.TenantResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tenants")
public class TenantController {
	private final TenantService tenantService;

	public TenantController(TenantService tenantService) {
		this.tenantService = tenantService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TenantResponse create(@Valid @RequestBody TenantCreateRequest request) {
		return tenantService.create(request);
	}

	@GetMapping
	public List<TenantResponse> list() {
		return tenantService.list();
	}

	@GetMapping("/{id}")
	public TenantResponse get(@PathVariable Long id) {
		return tenantService.get(id);
	}
}

