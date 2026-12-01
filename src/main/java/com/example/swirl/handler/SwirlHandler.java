package com.example.swirl.handler;

import java.util.List;

import com.example.swirl.message.SwirlMessage;

public interface SwirlHandler {
	List<SwirlMessage> handle(SwirlMessage msg);
}
