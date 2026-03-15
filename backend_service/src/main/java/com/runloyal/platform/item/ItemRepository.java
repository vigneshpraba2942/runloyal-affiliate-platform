package com.runloyal.platform.item;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<ItemEntity, Long> {
	List<ItemEntity> findByTenantId(Long tenantId);
	Optional<ItemEntity> findByTenantIdAndId(Long tenantId, Long id);
}

