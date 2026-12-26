package com.example.swirl.handler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.swirl.log.LogStoreHandler;
import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;

public class SwirlListCommittedOffsetsHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.LIST_COMMIT_OFFSETS_OK);

		List<String> keys = req.getBody().getKeys();
		Map<String, Integer> offsets = new HashMap<String, Integer>();

		for (String key : keys) {
			offsets.put(key, LogStoreHandler.getInstance().getCommitedOffset(key));
		}

		msg.getBody().setOffsets(offsets);

		return List.of(msg);
	}
}
