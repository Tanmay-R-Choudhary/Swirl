package com.example.swirl.store;

public enum Swirl {
	NODE_ID("node_id"),
	NODE_IDS("node_ids"),
	NEIGHBORS("neighbors"),
	MESSAGES("messages"),
	;

	private String k;

	private Swirl(String k) {
		this.k = k;
	}

	public String value() {
		return k;
	}
}
