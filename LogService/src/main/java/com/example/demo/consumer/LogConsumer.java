package main.java.com.example.demo.consumer;

public class LogConsumer {
    @RabbitListener(queues = "log_queue")
    public void receive(UserRegisteredEvent event) {

        System.out.println("Create log for: " + event.getUserId());

        // lưu log DB
    }
}
