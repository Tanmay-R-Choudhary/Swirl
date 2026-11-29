package com.example.swirl;

import com.example.swirl.message.SwirlMessageHandler;

public class App {
    public static void main(String[] args) {
        System.out.println("Waiting for input");
        SwirlMessageHandler.getInstance().run();
    }
}
