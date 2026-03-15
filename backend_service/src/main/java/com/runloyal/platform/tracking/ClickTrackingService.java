package com.runloyal.platform.tracking;

import com.runloyal.platform.tenant.TenantService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

@Service
public class ClickTrackingService {
	private static final Logger log = LoggerFactory.getLogger(ClickTrackingService.class);

	private final ClickEventRepository clickEventRepository;
	private final TenantService tenantService;
	private final TrackingProperties properties;

	private BlockingQueue<ClickEventEntity> queue;

	// Simple in-memory fraud suppression: drop ultra-rapid duplicate clicks
	private final Map<String, Instant> lastClickByKey = new ConcurrentHashMap<>();

	public ClickTrackingService(
			ClickEventRepository clickEventRepository,
			TenantService tenantService,
			TrackingProperties properties
	) {
		this.clickEventRepository = clickEventRepository;
		this.tenantService = tenantService;
		this.properties = properties;
	}

	@PostConstruct
	void init() {
		this.queue = new LinkedBlockingQueue<>(properties.getQueueCapacity());
		Thread worker = new Thread(this::runWorker, "click-tracking-worker");
		worker.setDaemon(true);
		worker.start();
	}

	public void trackClick(Long tenantId,
	                       Long affiliateId,
	                       Long itemId,
	                       Long campaignId,
	                       String ip,
	                       String userAgent,
	                       String utmSource,
	                       String utmCampaign) {
		tenantService.requireTenant(tenantId);

		if (isSuspiciousRapidRepeat(tenantId, affiliateId, itemId, ip)) {
			log.debug("Dropping suspected duplicate click for tenant {} affiliate {} item {}", tenantId, affiliateId, itemId);
			return;
		}

		ClickEventEntity e = new ClickEventEntity();
		e.setTenantId(tenantId);
		e.setAffiliateId(affiliateId);
		e.setItemId(itemId);
		e.setCampaignId(campaignId);
		e.setOccurredAt(Instant.now());
		e.setIpAddress(ip);
		e.setUserAgent(userAgent != null ? userAgent : "");
		e.setUtmSource(utmSource);
		e.setUtmCampaign(utmCampaign);

		if (!queue.offer(e)) {
			log.warn("Click queue full, dropping event for tenant {}", tenantId);
		}
	}

	private boolean isSuspiciousRapidRepeat(Long tenantId, Long affiliateId, Long itemId, String ip) {
		// Very simple heuristic: same tenant+affiliate+item+IP within 1 second
		String key = tenantId + ":" + (affiliateId != null ? affiliateId : "na") + ":" + (itemId != null ? itemId : "na") + ":" + ip;
		Instant now = Instant.now();
		Instant previous = lastClickByKey.put(key, now);
		return previous != null && Duration.between(previous, now).toMillis() < 1_000;
	}

	private void runWorker() {
		while (true) {
			try {
				flushBatch();
				Thread.sleep(properties.getFlushIntervalMs());
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			} catch (Exception e) {
				log.error("Error flushing click events", e);
			}
		}
	}

	@Transactional
	protected void flushBatch() {
		List<ClickEventEntity> drained = new ArrayList<>(properties.getBatchSize());
		queue.drainTo(drained, properties.getBatchSize());
		if (drained.isEmpty()) {
			return;
		}
		clickEventRepository.saveAll(drained);
	}
}

