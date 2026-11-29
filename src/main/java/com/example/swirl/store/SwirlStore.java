package com.example.swirl.store;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SwirlStore {
	private static final SwirlStore instance = new SwirlStore();

	private final Map<String, Object> store = new ConcurrentHashMap<String, Object>();

	public static SwirlStore getInstance() {
		return instance;
	}

	public Object get(String key) {
		return store.get(key);
	}

	public void set(String key, Object value) {
		store.put(key, value);
	}
}
