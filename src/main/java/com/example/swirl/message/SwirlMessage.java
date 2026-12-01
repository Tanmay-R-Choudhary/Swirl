package com.example.swirl.message;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Data
public class SwirlMessage {
	private String src;
	private String dest;
	private SwirlMessageBody body;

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

	@JsonIgnore
	public SwirlMessage clone() {
		SwirlMessage clone = new SwirlMessage();
		clone.setSrc(src);
		clone.setDest(dest);
		clone.setBody(body.copyOf());
		return clone;
	}
}
