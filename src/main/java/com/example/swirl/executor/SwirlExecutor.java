package com.example.swirl.executor;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.example.swirl.handler.SwirlHandler;
import com.example.swirl.message.SwirlMessage;
import com.example.swirl.message.SwirlMessageHandler;
import com.example.swirl.utils.SwirlMessageUtils;

public class SwirlExecutor {

	private static final SwirlExecutor instance = new SwirlExecutor();
	private static final int MIN_NUM_THREADS = 5;
	private static final int MAX_NUM_THREADS = 10;
	private static ExecutorService executorService = new ThreadPoolExecutor(
			MIN_NUM_THREADS,
			MAX_NUM_THREADS,
			30, TimeUnit.SECONDS,
			new ArrayBlockingQueue<Runnable>(100),
			new SwirlExecutorThreadFactory());;

	public static SwirlExecutor getInstance() {
		return instance;
	}

	public void process(SwirlMessage msg) {
		executorService.submit(() -> handle(msg));
	}

	private void handle(SwirlMessage msg) {
		Optional<SwirlHandler> msgHandler = SwirlMessageUtils.getHandler(msg);
		if (msgHandler.isEmpty()) {
			return;
		}

		try {
			List<SwirlMessage> resp = msgHandler.get().handle(msg);
			if (resp != null) {
				SwirlMessageHandler.getInstance().respond(resp);
			}
		} catch (RuntimeException e) {
			System.err.println("Error occured while processing msg=" + msg + " ex=" + e);
			e.printStackTrace(System.err);
		}
	}

	public void shutdown() {
		executorService.shutdown();
		try {
			boolean result = executorService.awaitTermination(5, TimeUnit.SECONDS);
			if (!result) {
				executorService.shutdownNow();
			}
		} catch (InterruptedException e) {
			System.err.println("Error occured while closing processing threads ex=" + e);
			e.printStackTrace(System.err);
		}
	}
}
