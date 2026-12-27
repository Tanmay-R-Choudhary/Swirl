package com.example.swirl.log;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

public class LogStore {
	@Getter
	private final String name;
	private final List<Integer> messages = new ArrayList<Integer>();
	@Getter
	@Setter
	private volatile int commitedOffset = -1;

	public LogStore(String name) {
		this.name = name;
	}

	public int getOffset() {
		return messages.size() - 1;
	}

	public int add(int msg) {
		synchronized (messages) {
			messages.add(msg);
			return getOffset();
		}
	}

	public List<PolledLogMessage> getMessages(int startOffset) {
		List<PolledLogMessage> msgs = new ArrayList<PolledLogMessage>();

		synchronized (messages) {
			for (int i = startOffset; i < messages.size(); i++) {
				msgs.add(new PolledLogMessage(i, messages.get(i)));
			}
		}

		return List.copyOf(msgs);
	}
}
