package com.example.swirl.executor;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.example.swirl.message.SwirlMessage;

public class SwirlExecutor {

	private static final SwirlExecutor instance = new SwirlExecutor();
	private static final int MIN_NUM_THREADS = 5;
	private static final int MAX_NUM_THREADS = 10;
	private static ExecutorService executorService = new ThreadPoolExecutor(
			MIN_NUM_THREADS,
			MAX_NUM_THREADS,
			30, TimeUnit.SECONDS,
			new ArrayBlockingQueue<Runnable>(100));;

	public static SwirlExecutor getInstance() {
		return instance;
	}

	public void process(SwirlMessage msg) {
		executorService.submit(() -> handle(msg));
	}

	private void handle(SwirlMessage msg) {
		System.out.println(msg);
	}
}
