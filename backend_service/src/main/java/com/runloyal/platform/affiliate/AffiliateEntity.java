package com.runloyal.platform.affiliate;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "affiliates", uniqueConstraints = {
		@UniqueConstraint(name = "uq_affiliates_tenant_email", columnNames = {"tenant_id", "email"})
})
public class AffiliateEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "tenant_id", nullable = false)
	private Long tenantId;

	@Column(nullable = false, length = 200)
	private String name;

	@Column(nullable = false, length = 320)
	private String email;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private AffiliateStatus status;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@PrePersist
	void prePersist() {
		if (createdAt == null) createdAt = Instant.now();
		if (email != null) email = email.trim().toLowerCase();
	}

	public Long getId() { return id; }
	public Long getTenantId() { return tenantId; }
	public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public AffiliateStatus getStatus() { return status; }
	public void setStatus(AffiliateStatus status) { this.status = status; }
	public Instant getCreatedAt() { return createdAt; }
}

