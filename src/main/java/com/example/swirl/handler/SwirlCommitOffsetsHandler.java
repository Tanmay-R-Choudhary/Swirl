package com.example.swirl.handler;

import java.util.List;
import java.util.Map;

import com.example.swirl.log.LogStoreHandler;
import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;

public class SwirlCommitOffsetsHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.COMMIT_OFFSETS_OK);

		Map<String, Integer> offsets = req.getBody().getOffsets();

		for (Map.Entry<String, Integer> entry : offsets.entrySet()) {
			LogStoreHandler.getInstance().setCommitedOffset(entry.getKey(), entry.getValue());
		}

		return List.of(msg);
	}
}
