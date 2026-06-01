package com.jdrivenstore.catalogapi;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ProductSyncService {

	private static final String SYNC_STATE_NAME = "peer-products";
	private static final int PAGE_SIZE = 10;

	private final JdbcTemplate jdbcTemplate;
	private final JsonMapper jsonMapper;
	private final RestClient restClient;
	private final SyncStateRepository syncStateRepository;
	private final String peerBaseUrl;

	public ProductSyncService(
			JdbcTemplate jdbcTemplate,
			JsonMapper jsonMapper,
			SyncStateRepository syncStateRepository,
			@Value("${peer.base-url:${PEER_BASE_URL:}}") String peerBaseUrl) {
		this.jdbcTemplate = jdbcTemplate;
		this.jsonMapper = jsonMapper;
		this.restClient = RestClient.create();
		this.syncStateRepository = syncStateRepository;
		this.peerBaseUrl = peerBaseUrl;
	}

	@Transactional
	public SyncResult syncProducts() {
		if (peerBaseUrl == null || peerBaseUrl.isBlank()) {
			throw new IllegalStateException("No peer base URL configured. Set PEER_BASE_URL or peer.base-url.");
		}

		var syncState = syncStateRepository.findById(SYNC_STATE_NAME)
				.orElseGet(() -> new SyncState(SYNC_STATE_NAME, null));
		var updatedAfter = syncState.getLastUpdated();
		var totalSynced = 0;
		Instant lastSyncedUpdated = null;

		for (var pageNumber = 0; ; pageNumber++) {
			var page = fetchPage(updatedAfter, pageNumber);
			var products = page.content();

			if (products.isEmpty()) {
				break;
			}

			for (var remoteProduct : products) {
				upsertProduct(remoteProduct);
				totalSynced++;
				lastSyncedUpdated = remoteProduct.updated();
			}

			if (pageNumber + 1 >= page.totalPages()) {
				break;
			}
		}

		if (lastSyncedUpdated != null) {
			syncState.setLastUpdated(lastSyncedUpdated);
			syncStateRepository.save(syncState);
			resetProductIdSequence();
		}

		return new SyncResult(peerBaseUrl, updatedAfter, lastSyncedUpdated, totalSynced);
	}

	private SyncProductsPage fetchPage(Instant updatedAfter, int pageNumber) {
		var uriBuilder = UriComponentsBuilder.fromUriString(peerBaseUrl)
				.path("/syncproducts")
				.queryParam("page", pageNumber)
				.queryParam("size", PAGE_SIZE);

		if (updatedAfter != null) {
			uriBuilder.queryParam("updated_after", updatedAfter);
		}

		@SuppressWarnings("unchecked")
		var response = restClient.get()
				.uri(uriBuilder.toUriString())
				.retrieve()
				.body(Map.class);

		if (response == null) {
			throw new IllegalStateException("Peer returned an empty response");
		}

		@SuppressWarnings("unchecked")
		var content = (List<Map<String, Object>>) response.getOrDefault("content", List.of());
		var totalPages = numberValue(response.getOrDefault("totalPages", 0)).intValue();

		return new SyncProductsPage(content.stream().map(this::toRemoteProduct).toList(), totalPages);
	}

	private RemoteProduct toRemoteProduct(Map<String, Object> source) {
		@SuppressWarnings("unchecked")
		var body = new LinkedHashMap<>((Map<String, Object>) source.get("body"));

		return new RemoteProduct(
				numberValue(source.get("id")).longValue(),
				Instant.parse((String) source.get("created")),
				Instant.parse((String) source.get("updated")),
				Boolean.TRUE.equals(source.get("deleted")),
				body
		);
	}

	private Number numberValue(Object value) {
		if (value instanceof Number number) {
			return number;
		}
		throw new IllegalArgumentException("Expected a number but got: " + value);
	}

	private void upsertProduct(RemoteProduct product) {
		try {
			jdbcTemplate.update("""
					insert into products (id, created, updated, deleted, body)
					values (?, ?, ?, ?, ?::jsonb)
					on conflict (id) do update set
					    created = excluded.created,
					    updated = excluded.updated,
					    deleted = excluded.deleted,
					    body = excluded.body
					""",
					product.id(),
					Timestamp.from(product.created()),
					Timestamp.from(product.updated()),
					product.deleted(),
					jsonMapper.writeValueAsString(product.body()));
		}
		catch (JacksonException exception) {
			throw new IllegalArgumentException("Could not serialize synced product body", exception);
		}
	}

	private void resetProductIdSequence() {
		jdbcTemplate.execute("""
				select setval(
				    pg_get_serial_sequence('products', 'id'),
				    greatest((select coalesce(max(id), 1) from products), 1),
				    true
				)
				""");
	}

	private record SyncProductsPage(List<RemoteProduct> content, int totalPages) {
	}

	private record RemoteProduct(Long id, Instant created, Instant updated, boolean deleted, Map<String, Object> body) {
	}

	public record SyncResult(String peerBaseUrl, Instant previousLastUpdated, Instant newLastUpdated, int productsSynced) {
	}
}
