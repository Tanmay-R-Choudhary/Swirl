package com.example.swirl.message;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.example.swirl.executor.SwirlExecutor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class SwirlMessageHandler {
	private static final SwirlMessageHandler instance = new SwirlMessageHandler();

	private static final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
	private static final ObjectMapper mapper = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	// Swirl id: timestamp of when msg was sent
	private static final Map<String, Long> outgoingRequests = new ConcurrentHashMap<String, Long>();

	public static SwirlMessageHandler getInstance() {
		return instance;
	}

	public void run() {
		String line;
		try {
			while ((line = reader.readLine()) != null) {
				SwirlMessage msg = mapper.readValue(line, SwirlMessage.class);
				SwirlExecutor.getInstance().process(msg);
			}

			reader.close();
			System.exit(0);
		} catch (IOException e) {
			System.err.println("Error occured while reading line/closing from STDIN err=" + e);
			System.exit(1);
		}
	}

	public void request(List<SwirlMessage> msgs) {
		msgs.stream().forEach(msg -> {
			outgoingRequests.putIfAbsent(msg.getSwirlId(), System.currentTimeMillis());
		});

		respond(msgs);
	}

	public void respond(List<SwirlMessage> msgs) {
		msgs.stream().forEach(msg -> {
			try {
				System.out.println(mapper.writeValueAsString(msg));
			} catch (IOException e) {
				System.err.println("Error occured while writing line to STDOUT err=" + e);
			}
		});
		System.out.flush();
	}
}
