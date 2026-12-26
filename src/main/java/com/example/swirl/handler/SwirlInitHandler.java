package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

public class SwirlInitHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();

		String nodeId = req.getBody().getNodeId();
		List<String> nodeIds = req.getBody().getNodeIds();
		nodeIds.remove(nodeId);

		SwirlStore.getInstance().set(Swirl.NODE_ID, nodeId);
		SwirlStore.getInstance().set(Swirl.NODE_IDS, nodeIds);

		msg.presetResponse(SwirlMessageType.INIT_OK);

		return List.of(msg);
	}
}
