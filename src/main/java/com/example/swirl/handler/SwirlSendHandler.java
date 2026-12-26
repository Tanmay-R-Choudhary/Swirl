package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.log.LogStoreHandler;
import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;

public class SwirlSendHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.SEND_OK);

		String key = req.getBody().getKey();
		Integer logMsg = req.getBody().getMsg();

		int offset = LogStoreHandler.getInstance().send(key, logMsg);
		msg.getBody().setOffset(offset);

		return List.of(msg);
	}
}
