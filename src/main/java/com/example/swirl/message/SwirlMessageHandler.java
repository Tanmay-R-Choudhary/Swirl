package com.example.swirl.message;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import com.example.swirl.executor.SwirlExecutor;
import com.fasterxml.jackson.databind.ObjectMapper;

public class SwirlMessageHandler {
	private static final SwirlMessageHandler instance = new SwirlMessageHandler();

	public static SwirlMessageHandler getInstance() {
		return instance;
	}

	public void run() {
		ObjectMapper mapper = new ObjectMapper();
		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

		String line;
		try {
			while ((line = reader.readLine()) != null) {
				SwirlMessage msg = mapper.readValue(line, SwirlMessage.class);
				SwirlExecutor.getInstance().process(msg);
			}
		} catch (IOException e) {
			System.err.println("Error occured while reading line from STDIN: " + e);
		}
	}
}
