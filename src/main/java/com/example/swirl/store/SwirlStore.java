package com.example.swirl.store;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SwirlStore {
	private static final SwirlStore instance = new SwirlStore();

	private final Map<String, Object> store = new ConcurrentHashMap<String, Object>();
	private final Set<Integer> messages = ConcurrentHashMap.newKeySet();

	public static SwirlStore getInstance() {
		return instance;
	}

	public Object get(String key) {
		return store.get(key);
	}

	public Object getOrDefault(String key, Object def) {
		return store.getOrDefault(key, def);
	}

	public List<Integer> getMsgs() {
		return List.copyOf(messages);
	}

	public void set(String key, Object value) {
		store.put(key, value);
	}

	public void addMsg(int msg) {
		messages.add(msg);
	}

	public void addMsgs(List<Integer> msgs) {
		messages.addAll(msgs);
	}
}
