package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;

public class SwirlEchoHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.ECHO_OK);
		msg.getBody().set("echo", req.getBody().getExtra().getOrDefault("echo", ""));

		return List.of(msg);
	}
}
