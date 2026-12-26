package com.example.swirl.message;

import java.util.List;
import java.util.Map;

import com.example.swirl.log.PolledLogMessage;
import com.example.swirl.store.Swirl;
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

	@JsonProperty(Swirl.DELTA)
	private Integer delta;

	@JsonProperty(Swirl.MESSAGE)
	private String message;

	@JsonProperty(Swirl.MESSAGES)
	private List<String> messages;

	@JsonProperty(Swirl.ECHO)
	private String echo;

	@JsonProperty(Swirl.ID)
	private String id;

	@JsonProperty(Swirl.NODE_ID)
	private String nodeId;

	@JsonProperty(Swirl.NODE_IDS)
	private List<String> nodeIds;

	@JsonProperty(Swirl.VALUE)
	private Integer value;

	@JsonProperty(Swirl.TOPOLOGY)
	private Map<String, List<String>> topology;

	@JsonProperty(Swirl.KEY)
	private String key;

	@JsonProperty(Swirl.MSG)
	private Integer msg;

	@JsonProperty(Swirl.OFFSET)
	private Integer offset;

	@JsonProperty(Swirl.OFFSETS)
	private Map<String, Integer> offsets;

	@JsonProperty(Swirl.MSGS)
	private Map<String, List<PolledLogMessage>> msgs;

	@JsonProperty(Swirl.KEYS)
	private List<String> keys;

	@JsonIgnore
	public SwirlMessageBody clone() {
		SwirlMessageBody clone = new SwirlMessageBody();
		clone.setType(type);
		clone.setMsgId(msgId);
		clone.setInReplyTo(inReplyTo);
		return clone;
	}
}
