package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;
import com.example.swirl.store.SwirlStoreMsg;

public class SwirlReadHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.READ_OK);

		List<SwirlStoreMsg> storedMsgs = SwirlStore.getInstance().getMsgs();
		int total = storedMsgs.stream().mapToInt(storedMsg -> storedMsg.getData()).sum();
		msg.getBody().set(Swirl.VALUE, total);

		return List.of(msg);
	}
}
