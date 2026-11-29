package com.example.swirl.executor;

import java.util.concurrent.ThreadFactory;

public class SwirlExecutorThreadFactory implements ThreadFactory {

	private static final SwirlExecutorThreadFactory instance = new SwirlExecutorThreadFactory();
	private int threadCount = 0;

	public static SwirlExecutorThreadFactory getInstance() {
		return instance;
	}

	@Override
	public Thread newThread(Runnable r) {
		return new Thread(r, "SwirlExecutorThread-" + threadCount++);
	}

}
