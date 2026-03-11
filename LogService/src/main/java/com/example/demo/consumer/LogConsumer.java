package com.example.demo.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;

import com.example.demo.event.RegisterEvent;


public class LogConsumer {
    @RabbitListener(queues = "log_queue")
    public void receive(RegisterEvent event) {

        System.out.println("Create log for: " + event.getName());

        // lưu log DB
    }
}
