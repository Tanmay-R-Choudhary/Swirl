package com.example.swirl;

import com.example.swirl.executor.SwirlExecutor;
import com.example.swirl.message.SwirlMessageHandler;

public class App {
    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread() {
            public void run() {
                SwirlExecutor.getInstance().shutdown();
            }
        });

        System.err.println("Waiting for input");
        SwirlMessageHandler.getInstance().run();
    }
}
