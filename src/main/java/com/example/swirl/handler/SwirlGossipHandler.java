package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

public class SwirlGossipHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage resp = req.clone();
		resp.presetResponse(SwirlMessageType.GOSSIP_OK);

		@SuppressWarnings("unchecked")
		List<String> msgs = (List<String>) req.getBody().getExtra()
				.getOrDefault(Swirl.MESSAGES, List.of());

		for (String msg : msgs) {
			SwirlStore.getInstance().addIncomingMsg(msg);
		}

		return List.of(resp);
	}
}
