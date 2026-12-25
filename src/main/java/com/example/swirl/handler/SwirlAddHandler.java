package com.example.swirl.handler;

import java.util.List;
import java.util.UUID;

import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;
import com.example.swirl.store.Swirl;
import com.example.swirl.store.SwirlStore;
import com.example.swirl.store.SwirlStoreMsg;

public class SwirlAddHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlMessage msg = req.clone();
		msg.presetResponse(SwirlMessageType.ADD_OK);

		Integer m = (Integer) req.getBody().getExtra().get(Swirl.DELTA);
		if (m != null) {
			SwirlStoreMsg storedMsg = new SwirlStoreMsg();
			storedMsg.setUid(UUID.randomUUID().toString());
			storedMsg.setData(m);

			SwirlStore.getInstance().addIncomingMsg(storedMsg);
		}

		return List.of(msg);
	}
}
