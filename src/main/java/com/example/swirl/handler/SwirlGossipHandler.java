package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.SwirlStore;

public class SwirlGossipHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage resp = req.clone();
		resp.presetResponse(SwirlMessageType.GOSSIP_OK);

		List<String> msgs = req.getBody().getMessages();

		for (String msg : msgs) {
			SwirlStore.getInstance().addIncomingMsg(msg);
		}

		return List.of(resp);
	}
}
