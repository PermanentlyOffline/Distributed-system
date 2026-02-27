package finki.distributed;

import com.rabbitmq.client.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;

public class ResultCollector {

    public static void main(String[] args) throws Exception {
        Connection connection = RabbitMQConfig.getConnection();
        Channel channel = RabbitMQConfig.getChannel(connection);

        System.out.println("ResultCollector listens for results...");

        ObjectMapper mapper = new ObjectMapper();

        DeliverCallback callback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
            System.out.println("Result: " + message);

            // Ack
            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        };

        channel.basicConsume(RabbitMQConfig.RESULTS_QUEUE, false, callback, consumerTag -> {});
    }
}