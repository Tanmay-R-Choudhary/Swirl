package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

public class SwirlTopologyHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.TOPOLOGY_OK);

		List<String> nodeNeighbors = msg
				.getBody()
				.getTopology()
				.getOrDefault(SwirlStore.getInstance().get(Swirl.NODE_ID), List.of());

		SwirlStore.getInstance().set(Swirl.NEIGHBORS, nodeNeighbors);
		return List.of(msg);
	}
}
