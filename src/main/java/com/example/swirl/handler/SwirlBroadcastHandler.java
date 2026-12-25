package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;

public class SwirlBroadcastHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.BROADCAST_OK);

		String m = (String) req.getBody().getExtra().get(Swirl.MESSAGE);
		if (m != null) {
			SwirlStore.getInstance().addIncomingMsg(m);
		}

		return List.of(msg);
	}
}
