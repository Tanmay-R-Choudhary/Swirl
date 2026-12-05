package com.example.swirl.gossip;

import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
	private static final long DELAY = 100;
	private final ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(1);

	private SwirlGossipMechanism() {
		executor.scheduleWithFixedDelay(() -> gossip(), DELAY, DELAY, TimeUnit.MILLISECONDS);
	}

	public static SwirlGossipMechanism getInstance() {
		return instance;
	}

	void gossip() {
		List<Integer> randomMessages = nextRandomN(SwirlStore.getInstance().getMsgs(), 10);
		if (randomMessages.size() == 0) {
			// Don't do anything if havent gotten any messages
			return;
		}

		List<String> randomNeighbors = nextRandomN(
				(List<String>) SwirlStore
						.getInstance()
						.getOrDefault(Swirl.NEIGHBORS, List.of()),
				2);

		List<SwirlMessage> msgs = randomNeighbors
				.stream()
				.map(n -> {
					SwirlMessage msg = new SwirlMessage();
					msg.setSrc(SwirlStore.getInstance().get(Swirl.NODE_ID).toString());
					msg.setDest(n);
					msg.getBody().set(Swirl.MESSAGES, randomMessages);
					msg.getBody().setType(SwirlMessageType.GOSSIP);

					return msg;
				})
				.toList();

		SwirlMessageHandler.getInstance().request(msgs);

	}

	// Source - https://stackoverflow.com/a/64041624
	// Posted by Aldo Canepa, modified by community. See post 'Timeline' for change
	// history
	// Retrieved 2026-12-05, License - CC BY-SA 4.0

	public static <T> List<T> nextRandomN(List<T> list, int n) {
		return Stream
				.generate(() -> list.remove((int) (list.size() * Math.random())))
				.limit(Math.min(list.size(), n))
				.collect(Collectors.toList());
	}
}
