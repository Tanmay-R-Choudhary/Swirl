package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.github.f4b6a3.ulid.UlidCreator;

public class SwirlGenerateHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.getBody().set("id", UlidCreator.getUlid().toString());
		msg.presetResponse(SwirlMessageType.GENERATE_OK);
		return List.of(msg);
	}
}
