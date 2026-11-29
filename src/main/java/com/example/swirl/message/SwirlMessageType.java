package com.example.swirl.message;

import com.fasterxml.jackson.annotation.JsonValue;

public enum SwirlMessageType {
	ECHO("echo"), ECHO_OK("echo_ok");

	private String type;

	private SwirlMessageType(String type) {
		this.type = type;
	}

	@JsonValue
	public String value() {
		return type;
	}
}
