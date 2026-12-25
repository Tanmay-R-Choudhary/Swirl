package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.gossip.SwirlGossipMechanism;
import com.example.swirl.message.SwirlMessage;

public class SwirlGossipOKHandler implements SwirlHandler {
	public List<SwirlMessage> handle(SwirlMessage req) {
		SwirlGossipMechanism.getInstance().gotResponseFrom(req.getSrc());
		return List.of();
	}
}
