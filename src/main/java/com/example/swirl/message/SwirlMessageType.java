package com.example.swirl.message;

import com.example.swirl.handler.SwirlEchoHandler;
import com.example.swirl.handler.SwirlGenerateHandler;
import com.example.swirl.handler.SwirlHandler;
import com.example.swirl.handler.SwirlInitHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;

public enum SwirlMessageType {
	INIT("init", new SwirlInitHandler()),
	INIT_OK("init_ok", null),

	ECHO("echo", new SwirlEchoHandler()),
	ECHO_OK("echo_ok", null),

	GENERATE("generate", new SwirlGenerateHandler()),
	GENERATE_OK("generate_ok", null),
	;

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
