package com.example.swirl.handler;

import com.example.swirl.message.SwirlMessage;

public interface SwirlHandler {
	SwirlMessage handle(SwirlMessage msg);
}
