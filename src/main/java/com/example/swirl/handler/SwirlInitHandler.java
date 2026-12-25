package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

public class SwirlInitHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();

		String nodeId = req.getBody().getExtra().get(Swirl.NODE_ID).toString();
		List<String> nodeIds = (List<String>) req.getBody().getExtra().get(Swirl.NODE_IDS);
		nodeIds.remove(nodeId);

		SwirlStore.getInstance().set(Swirl.NODE_ID, nodeId);
		SwirlStore.getInstance().set(Swirl.NODE_IDS, nodeIds);

		msg.getBody().getExtra().remove(Swirl.NODE_ID);
		msg.getBody().getExtra().remove(Swirl.NODE_IDS);

		msg.presetResponse(SwirlMessageType.INIT_OK);

		return List.of(msg);
	}
}
