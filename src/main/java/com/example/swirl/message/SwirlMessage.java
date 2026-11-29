package com.example.swirl.message;

import lombok.Data;

@Data
public class SwirlMessage {
	private String src;
	private String dest;
	private SwirlMessageBody body;
}
