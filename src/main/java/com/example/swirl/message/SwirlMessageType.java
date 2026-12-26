package com.example.swirl.message;

import com.example.swirl.handler.SwirlAddHandler;
import com.example.swirl.handler.SwirlBroadcastHandler;
import com.example.swirl.handler.SwirlCommitOffsetsHandler;
import com.example.swirl.handler.SwirlEchoHandler;
import com.example.swirl.handler.SwirlGenerateHandler;
import com.example.swirl.handler.SwirlGossipHandler;
import com.example.swirl.handler.SwirlGossipOKHandler;
import com.example.swirl.handler.SwirlHandler;
import com.example.swirl.handler.SwirlInitHandler;
import com.example.swirl.handler.SwirlListCommittedOffsetsHandler;
import com.example.swirl.handler.SwirlPollHandler;
import com.example.swirl.handler.SwirlReadHandler;
import com.example.swirl.handler.SwirlSendHandler;
import com.example.swirl.handler.SwirlTopologyHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;

public enum SwirlMessageType {
	INIT("init", new SwirlInitHandler()),
	INIT_OK("init_ok", null),

	ECHO("echo", new SwirlEchoHandler()),
	ECHO_OK("echo_ok", null),

	GENERATE("generate", new SwirlGenerateHandler()),
	GENERATE_OK("generate_ok", null),

	TOPOLOGY("topology", new SwirlTopologyHandler()),
	TOPOLOGY_OK("topology_ok", null),

	READ("read", new SwirlReadHandler()),
	READ_OK("read_ok", null),

	BROADCAST("broadcast", new SwirlBroadcastHandler()),
	BROADCAST_OK("broadcast_ok", null),

	ADD("add", new SwirlAddHandler()),
	ADD_OK("add_ok", null),

	GOSSIP("gossip", new SwirlGossipHandler()),
	GOSSIP_OK("gossip_ok", new SwirlGossipOKHandler()),

	SEND("send", new SwirlSendHandler()),
	SEND_OK("send_ok", null),

	POLL("poll", new SwirlPollHandler()),
	POLL_OK("poll_ok", null),

	COMMIT_OFFSETS("commit_offsets", new SwirlCommitOffsetsHandler()),
	COMMIT_OFFSETS_OK("commit_offsets_ok", null),

	LIST_COMMIT_OFFSETS("list_committed_offsets", new SwirlListCommittedOffsetsHandler()),
	LIST_COMMIT_OFFSETS_OK("list_committed_offsets_ok", null)

	; // Keeping this on separate line for cleaner addition of types

	private String type;
	private SwirlHandler handler;

	private SwirlMessageType(String type, SwirlHandler handler) {
		this.type = type;
		this.handler = handler;
	}

	@JsonValue
	public String value() {
		return type;
	}

	@JsonIgnore
	public SwirlHandler getHandler() {
		return handler;
	}
}
