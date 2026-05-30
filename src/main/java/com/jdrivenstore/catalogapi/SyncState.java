package com.jdrivenstore.catalogapi;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sync_state")
public class SyncState {

	@Id
	@Column(length = 100)
	private String name;

	private Instant lastUpdated;

	protected SyncState() {
	}

	public SyncState(String name, Instant lastUpdated) {
		this.name = name;
		this.lastUpdated = lastUpdated;
	}

	public String getName() {
		return name;
	}

	public Instant getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(Instant lastUpdated) {
		this.lastUpdated = lastUpdated;
	}
}
