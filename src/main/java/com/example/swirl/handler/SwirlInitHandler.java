package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

public class SwirlInitHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();

		String nodeId = msg.getBody().getExtra().get(Swirl.NODE_ID.value()).toString();
		List<String> nodeIds = (List<String>) msg.getBody().getExtra().get(Swirl.NODE_IDS.value());

		SwirlStore.getInstance().set(Swirl.NODE_ID.value(), nodeId);
		SwirlStore.getInstance().set(Swirl.NODE_IDS.value(), nodeIds);

		msg.getBody().getExtra().remove(Swirl.NODE_ID.value());
		msg.getBody().getExtra().remove(Swirl.NODE_IDS.value());

		msg.presetResponse(SwirlMessageType.INIT_OK);

		return List.of(msg);
	}
}
