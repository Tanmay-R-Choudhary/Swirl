package com.example.swirl.message;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(Include.NON_NULL)
public class SwirlMessageBody {
	private SwirlMessageType type;

	@JsonProperty("msg_id")
	private Integer msgId;

	@JsonProperty("in_reply_to")
	private Integer inReplyTo;

	@JsonAnyGetter
	private Map<String, Object> extra = new HashMap<>();

	@JsonAnySetter
	public void set(String key, Object value) {
		extra.put(key, value);
	}

	@JsonIgnore
	public SwirlMessageBody copyOf() {
		SwirlMessageBody clone = new SwirlMessageBody();
		clone.setType(type);
		clone.setMsgId(msgId);
		clone.setInReplyTo(inReplyTo);
		clone.setExtra(new HashMap<String, Object>(extra));
		return clone;
	}
}
