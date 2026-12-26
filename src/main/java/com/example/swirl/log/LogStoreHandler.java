package com.example.swirl.log;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LogStoreHandler {
	private final static LogStoreHandler instance = new LogStoreHandler();
	private final Map<String, LogStore> store = new ConcurrentHashMap<String, LogStore>();

	public static LogStoreHandler getInstance() {
		return instance;
	}

	private LogStore getLogStore(String key) {
		return store.computeIfAbsent(key, k -> new LogStore(key));
	}

	public int send(String key, int msg) {
		return getLogStore(key).add(msg);
	}

	public List<PolledLogMessage> poll(String key, int offset) {
		return getLogStore(key).getMessages(offset);
	}

	public void setCommitedOffset(String key, int offset) {
		getLogStore(key).setCommitedOffset(offset);
	}

	public int getCommitedOffset(String key) {
		return getLogStore(key).getCommitedOffset();
	}
}
