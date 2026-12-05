package com.example.swirl.handler;

import java.util.Collections;
import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

public class SwirlTopologyHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.TOPOLOGY_OK);

		List<String> nodeNeighbors = (List<String>) msg
				.getBody()
				.getExtra()
				.getOrDefault(Swirl.NODE_ID, Collections.emptyList());

		SwirlStore.getInstance().set(Swirl.NEIGHBORS.value(), nodeNeighbors);
		return List.of(msg);
	}
}
