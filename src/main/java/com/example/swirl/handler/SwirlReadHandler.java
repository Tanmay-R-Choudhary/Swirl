package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

public class SwirlReadHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.READ_OK);
		msg.getBody().set(Swirl.MESSAGES.value(), SwirlStore.getInstance().get(Swirl.MESSAGES.value()));

		return List.of(msg);
	}
}
