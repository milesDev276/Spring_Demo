package com.firstapp.demo.producer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.firstapp.demo.event.RegisterEvent;

import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import tools.jackson.databind.ObjectMapper;

@Service
public class UserEventPublisher {

    @Autowired
    private SnsClient snsClient;

    @Value("${aws.sns.topic.arn}")
    private String topicArn;

    private ObjectMapper objectMapper = new ObjectMapper();

    public void publish(RegisterEvent event) {

        try {

            String message = objectMapper.writeValueAsString(event);

            PublishRequest request = PublishRequest.builder()
                    .topicArn(topicArn)
                    .message(message)
                    .build();

            snsClient.publish(request);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}