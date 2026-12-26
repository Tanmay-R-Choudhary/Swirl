package com.example.swirl.gossip;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageBody;
import com.example.swirl.message.SwirlMessageHandler;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

/*
 * The current implementation of the gossip protocol works like this:
 * Every 100ms a node will send all the unknown message it recieved
 * after its last gossip transmission to two random neighbors. The node
 * will continue to send the gossip untill all the nodes have ack'ed.
 * After that is done, the transmitting set will be merged to the final set
 * and the incoming set will begin transmission.
 *
 */
public class SwirlGossipMechanism {
	private static final SwirlGossipMechanism instance = new SwirlGossipMechanism();
	private final long DELAY = 100;
	private final ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(1);
	private final Map<String, Boolean> hasResponded = new ConcurrentHashMap<String, Boolean>();
	private List<SwirlMessage> lastGossip;

	private SwirlGossipMechanism() {
	}

	public void start() {
		executor.scheduleWithFixedDelay(() -> {
			try {
				gossip();
			} catch (Exception e) {
				e.printStackTrace(System.err);
			}
		}, DELAY, DELAY, TimeUnit.MILLISECONDS);
	}

	public static SwirlGossipMechanism getInstance() {
		return instance;
	}

	private void gossip() {
		// Re-send gossip if any node has not replied
		if (hasNotResponded() && lastGossip != null) {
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
			return;
		}

		List<SwirlMessage> msgs = randomNeighbors
				.stream()
				.map(n -> {
					SwirlMessageBody body = new SwirlMessageBody();
					body.setType(SwirlMessageType.GOSSIP);
					body.setMessages(gossipingMessages);

					SwirlMessage msg = new SwirlMessage();
					msg.setSrc(SwirlStore.getInstance().get(Swirl.NODE_ID).toString());
					msg.setDest(n);
					msg.setBody(body);
					return msg;
				})
				.toList();

		lastGossip = msgs;
		for (String node : randomNeighbors) {
			hasResponded.put(node, false);
		}
		SwirlMessageHandler.getInstance().request(msgs);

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
