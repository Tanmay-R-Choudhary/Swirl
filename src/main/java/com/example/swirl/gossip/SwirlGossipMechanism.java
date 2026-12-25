package com.example.swirl.gossip;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageHandler;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

/*
 * The current implementation of the gossip protocol works like this:
 * Every 100ms a node will send at most 10 messages randomly to 2 random
 * neighbors without waiting for a response.
 *
 */
public class SwirlGossipMechanism {
	private static final SwirlGossipMechanism instance = new SwirlGossipMechanism();
	private final long DELAY = 100;
	private final ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(1);
	private final Map<String, Boolean> hasResponded = new HashMap<String, Boolean>();
	private List<SwirlMessage> lastGossip;

	private SwirlGossipMechanism() {
	}

	public void start() {
		executor.scheduleWithFixedDelay(() -> gossip(), DELAY, DELAY, TimeUnit.MILLISECONDS);
	}

	public static SwirlGossipMechanism getInstance() {
		return instance;
	}

	private void gossip() {
		System.err.println("gossip start");

		// Re-send gossip if any node has not replied
		if (hasNotResponded() && lastGossip != null) {
			System.err.println("hasResponded=" + hasResponded + " lastGossip=" + lastGossip);
			SwirlMessageHandler.getInstance().request(lastGossip);
			return;
		}

		// If nodes have replied, then add gossiping to final messages and clear
		// hasResponded and gossiping
		hasResponded.clear();
		List<String> gossipingMessages = SwirlStore.getInstance().setGossiping();
		@SuppressWarnings("unchecked")
		List<String> otherNodes = (List<String>) SwirlStore.getInstance().getOrDefault(Swirl.NODE_IDS,
				List.of());
		@SuppressWarnings("unchecked")
		List<String> topologicalNeighbors = (List<String>) SwirlStore.getInstance()
				.getOrDefault(Swirl.NEIGHBORS, otherNodes);
		List<String> randomNeighbors = nextRandomN(topologicalNeighbors, 2);

		if (gossipingMessages.isEmpty() || randomNeighbors.isEmpty()) {
			// Don't do anything if havent gotten any messages or neighbors
			System.err.println("Gossiping messages=" + gossipingMessages + " Random neighbors="
					+ randomNeighbors);
			return;
		}

		List<SwirlMessage> msgs = randomNeighbors
				.stream()
				.map(n -> {
					SwirlMessage msg = new SwirlMessage();
					msg.setSrc(SwirlStore.getInstance().get(Swirl.NODE_ID).toString());
					msg.setDest(n);
					msg.getBody().set(Swirl.MESSAGES, gossipingMessages);
					msg.getBody().setType(SwirlMessageType.GOSSIP);

					return msg;
				})
				.toList();

		lastGossip = msgs;
		SwirlMessageHandler.getInstance().request(msgs);
		System.err.println("hasResponded=" + hasResponded + " lastGossip=" + lastGossip);

	}

	public void gotResponseFrom(String node) {
		hasResponded.put(node, true);
	}

	private boolean hasNotResponded() {
		return hasResponded.isEmpty() || hasResponded.values().contains(false);
	}

	public static <T> List<T> nextRandomN(List<T> list, int n) {
		List<T> copy = new ArrayList<>(list);
		Collections.shuffle(copy);

		return copy.stream()
				.limit(Math.min(copy.size(), n))
				.toList();
	}
}
