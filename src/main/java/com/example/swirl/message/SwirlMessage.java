package com.example.swirl.message;

import java.util.Optional;

import com.example.swirl.handler.SwirlHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Data
public class SwirlMessage {
	private String src;
	private String dest;
	private SwirlMessageBody body;

	@JsonIgnore
	public Optional<SwirlHandler> getHandler() {
		SwirlMessageType type = body.getType();
		if (type == null) {
			return Optional.empty();
		}

		SwirlHandler typeHandler = type.getHandler();
		if (typeHandler == null) {
			return Optional.empty();
		}

		return Optional.of(body.getType().getHandler());
	}

	@JsonIgnore
	public void presetResponse(SwirlMessageType respMsgType) {
		String source = this.src;
		String destination = this.dest;

		this.setSrc(destination);
		this.setDest(source);

		this.getBody().setType(respMsgType);
		this.getBody().setInReplyTo(this.getBody().getMsgId());

		this.getBody().setMsgId(null);
	}
}
