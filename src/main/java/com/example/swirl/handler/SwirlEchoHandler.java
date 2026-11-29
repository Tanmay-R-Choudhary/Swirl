package com.example.swirl.handler;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;

public class SwirlEchoHandler implements SwirlHandler {
	public SwirlMessage handle(SwirlMessage msg) {
		msg.presetResponse(SwirlMessageType.ECHO_OK);

		return msg;
	}
}
