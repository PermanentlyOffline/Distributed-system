package finki.distributed;

import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Channel;

public class RabbitMQConfig {
    public static final String TASK_QUEUE = "tasks_queue";
    public static final String RESULTS_QUEUE = "results_queue";

    public static Connection getConnection() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();

        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("guest");
        factory.setPassword("guest");

        System.out.println("Connecting to RabbitMQ on localhost:5672...");
        return factory.newConnection();
    }

    public static Channel getChannel(Connection connection) throws Exception {
        Channel channel = connection.createChannel();

        // IMPORTANT: Use the SAME parameters as before!
        // durable=true, exclusive=false, autoDelete=false
        channel.queueDeclare(TASK_QUEUE, true, false, false, null);
        channel.queueDeclare(RESULTS_QUEUE, true, false, false, null);

        return channel;
    }

    public static void closeResources(Channel channel, Connection connection) {
        try { if (channel != null && channel.isOpen()) channel.close(); } catch (Exception e) {}
        try { if (connection != null && connection.isOpen()) connection.close(); } catch (Exception e) {}
    }
}