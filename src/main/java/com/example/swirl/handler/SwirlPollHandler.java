package com.example.swirl.handler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.swirl.log.LogStoreHandler;
import com.example.swirl.log.PolledLogMessage;
import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;

public class SwirlPollHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.POLL_OK);

		Map<String, Integer> offsets = req.getBody().getOffsets();
		Map<String, List<PolledLogMessage>> offsetsResp = new HashMap<String, List<PolledLogMessage>>();

		for (Map.Entry<String, Integer> entry : offsets.entrySet()) {
			offsetsResp.put(entry.getKey(),
					LogStoreHandler.getInstance().poll(entry.getKey(), entry.getValue()));
		}

		msg.getBody().setMsgs(offsetsResp);

		return List.of(msg);
	}
}
