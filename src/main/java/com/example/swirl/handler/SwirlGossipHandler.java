package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

public class SwirlGossipHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		List<Integer> msgs = (List<Integer>) req.getBody().getExtra()
				.getOrDefault(Swirl.MESSAGES, List.of());

		SwirlStore.getInstance().addMsgs(msgs);

		return List.of();
	}
}
