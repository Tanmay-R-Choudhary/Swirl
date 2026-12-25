package com.example.swirl.store;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class SwirlStore {
	private static final SwirlStore instance = new SwirlStore();

	private final Map<String, Object> store = new ConcurrentHashMap<String, Object>();

	private final Set<String> incoming = ConcurrentHashMap.newKeySet();
	private final Set<String> gossiping = ConcurrentHashMap.newKeySet();
	private final Set<String> messages = ConcurrentHashMap.newKeySet();

	private final ReentrantReadWriteLock incomingToGossipingLock = new ReentrantReadWriteLock();

	private static final ObjectMapper mapper = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	public static SwirlStore getInstance() {
		return instance;
	}

	public Object get(String key) {
		return store.get(key);
	}

	public Object getOrDefault(String key, Object def) {
		return store.getOrDefault(key, def);
	}

	public List<SwirlStoreMsg> getMsgs() {
		return getMsgsString()
				.stream()
				.map(msg -> {
					try {
						return mapper.readValue(msg, SwirlStoreMsg.class);
					} catch (IOException e) {
						System.err.println(
								"Error occured while converting store msgs to class msg="
										+ msg + " ex=" + e);
						e.printStackTrace(System.err);
						return null;
					}
				})
				.filter(storeMsg -> storeMsg != null)
				.toList();
	}

	private List<String> getMsgsString() {
		Set<String> mergedMsgs = new HashSet<String>();
		mergedMsgs.addAll(incoming);
		mergedMsgs.addAll(gossiping);
		mergedMsgs.addAll(messages);

		return List.copyOf(mergedMsgs);
	}

	public void set(String key, Object value) {
		store.put(key, value);
	}

	public void addIncomingMsg(SwirlStoreMsg msg) {
		try {
			String storedMsgString;
			synchronized (mapper) {
				storedMsgString = mapper.writeValueAsString(msg);
			}
			incomingToGossipingLock.readLock().lock();
			if (!messages.contains(storedMsgString)) {
				incoming.add(storedMsgString);
			}
			incomingToGossipingLock.readLock().unlock();
		} catch (IOException e) {
			System.err.println("Error occured while adding msg to SwirlStore msg=" + msg + " ex=" + e);
			e.printStackTrace(System.err);
		}
	}

	public void addIncomingMsg(String msg) {
		incomingToGossipingLock.readLock().lock();
		if (!messages.contains(msg)) {
			incoming.add(msg);
		}
		incomingToGossipingLock.readLock().unlock();
	}

	public List<String> setGossiping() {
		messages.addAll(gossiping);
		gossiping.clear();
		incomingToGossipingLock.writeLock().lock();
		gossiping.addAll(incoming);
		incoming.clear();
		incomingToGossipingLock.writeLock().unlock();

		return List.copyOf(gossiping);
	}
}
