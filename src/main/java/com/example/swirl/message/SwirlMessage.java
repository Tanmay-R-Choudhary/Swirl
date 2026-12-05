package com.example.swirl.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(Include.NON_NULL)
public class SwirlMessage {
	@JsonProperty("swirl_id")
	private String swirlId;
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
		if (swirlId != null) {
			clone.setSwirlId(swirlId);
		}
		clone.setSrc(src);
		clone.setDest(dest);
		clone.setBody(body.copyOf());
		return clone;
	}
}
