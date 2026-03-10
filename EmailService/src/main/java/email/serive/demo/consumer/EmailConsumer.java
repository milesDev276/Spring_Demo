package email.serive.demo.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import email.serive.demo.event.RegisterEvent;

@Service
public class EmailConsumer {

    @RabbitListener(queues = "email_queue")
    public void receive(RegisterEvent event) {

        System.out.println("Send email to: " + event.getEmail());

        // gửi email
    }

}
