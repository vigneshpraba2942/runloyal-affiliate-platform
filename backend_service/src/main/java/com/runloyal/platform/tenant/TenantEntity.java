package com.runloyal.platform.tenant;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "tenants")
public class TenantEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 200)
	private String name;

	@Column(nullable = false, length = 100, unique = true)
	private String domain;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private TenantStatus status;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@PrePersist
	void prePersist() {
		if (createdAt == null) createdAt = Instant.now();
	}

	public Long getId() { return id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getDomain() { return domain; }
	public void setDomain(String domain) { this.domain = domain; }
	public TenantStatus getStatus() { return status; }
	public void setStatus(TenantStatus status) { this.status = status; }
	public Instant getCreatedAt() { return createdAt; }
}

