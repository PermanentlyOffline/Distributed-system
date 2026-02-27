import com.rabbitmq.client.ConnectionFactory;

public class SimpleTest {
    public static void main(String[] args) {
        System.out.println("=== RabbitMQ Connection Test ===");

        try {
            ConnectionFactory factory = new ConnectionFactory();
            factory.setHost("localhost");
            factory.setPort(5672);
            factory.setUsername("guest");
            factory.setPassword("guest");
            factory.setConnectionTimeout(5000);

            System.out.println("Trying to connect to RabbitMQ...");
            var connection = factory.newConnection();

            System.out.println("SUCCESS! Connected to RabbitMQ.");
            System.out.println("Server: " + connection.getServerProperties());

            connection.close();
            System.out.println("Test passed.");

        } catch (Exception e) {
            System.out.println("FAILED to connect!");
            System.out.println("Error: " + e.getMessage());
        }
    }
}