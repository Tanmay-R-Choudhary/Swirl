package com.example.swirl.utils;

import java.util.Optional;

import com.example.swirl.handler.SwirlHandler;
import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageType;

public final class SwirlMessageUtils {
	public static Optional<SwirlHandler> getHandler(SwirlMessage msg) {
		SwirlMessageType type = msg.getBody().getType();
		if (type == null) {
			return Optional.empty();
		}

		SwirlHandler typeHandler = type.getHandler();
		if (typeHandler == null) {
			return Optional.empty();
		}

		return Optional.of(msg.getBody().getType().getHandler());
	}
}
