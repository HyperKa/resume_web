package com.example.demo.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class CommentConsumer {
    @KafkaListener(topics="tron-comments", groupId="tron-group")
    public void listen(String message) {
        System.out.println(">>> KAFKA RECEIVED MESSAGE: >>> " + message);
    }
}
