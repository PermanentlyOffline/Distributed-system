package finki.distributed;

import com.rabbitmq.client.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class MatrixWorker {

    public static void main(String[] args) throws Exception {
        System.out.println("Starting Matrix Worker...");

        // Connect to RabbitMQ
        Connection connection = RabbitMQConfig.getConnection();
        Channel channel = RabbitMQConfig.getChannel(connection);

        // Fair dispatch
        channel.basicQos(1);

        System.out.println("Connected to RabbitMQ");
        System.out.println("Listening for tasks...");

        ObjectMapper mapper = new ObjectMapper();
        String workerId = "worker-" + System.currentTimeMillis() % 10000;
        final AtomicInteger processedTasks = new AtomicInteger(0);

        DeliverCallback callback = new DeliverCallback() {
            @Override
            public void handle(String consumerTag, Delivery delivery) {
                long startTime = System.currentTimeMillis();
                String replyTo = delivery.getProperties().getReplyTo();
                String correlationId = delivery.getProperties().getCorrelationId();

                try {
                    // Get task
                    String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
                    Map<String, Object> task = mapper.readValue(message,
                            new TypeReference<Map<String, Object>>() {});

                    String taskId = (String) task.get("taskId");
                    String clientId = (String) task.get("clientId");

                    System.out.println("Received task: " + taskId.substring(0, 8) +
                            " from " + clientId);

                    // Convert data
                    @SuppressWarnings("unchecked")
                    List<List<Double>> matrixList = (List<List<Double>>) task.get("matrix");
                    @SuppressWarnings("unchecked")
                    List<Double> vectorList = (List<Double>) task.get("vector");

                    int n = matrixList.size();
                    System.out.println("Size: " + n + "x" + n);

                    double[][] matrix = new double[n][n];
                    double[] vector = new double[n];

                    for (int i = 0; i < n; i++) {
                        List<Double> row = matrixList.get(i);
                        for (int j = 0; j < n; j++) {
                            matrix[i][j] = row.get(j);
                        }
                        vector[i] = vectorList.get(i);
                    }

                    // Solve task
                    System.out.print("Solving... ");
                    double[] solution = GaussianElimination.solve(matrix, vector);

                    long processingTime = System.currentTimeMillis() - startTime;
                    int currentCount = processedTasks.incrementAndGet();

                    System.out.println("Done in " + processingTime + "ms");

                    // Convert result
                    List<Double> solutionList = new ArrayList<Double>();
                    for (double value : solution) {
                        solutionList.add(value);
                    }

                    // Create response
                    Map<String, Object> result = new HashMap<String, Object>();
                    result.put("taskId", taskId);
                    result.put("clientId", clientId);
                    result.put("status", "done");
                    result.put("solution", solutionList);
                    result.put("processingTimeMs", processingTime);
                    result.put("processedAt", new Date().toString());
                    result.put("workerId", workerId);

                    // Return result
                    if (replyTo != null) {
                        String resultJson = mapper.writeValueAsString(result);
                        AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
                                .correlationId(correlationId)
                                .build();

                        channel.basicPublish("", replyTo, props,
                                resultJson.getBytes(StandardCharsets.UTF_8));

                        System.out.println("Response sent");
                    }

                    // Acknowledge
                    channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);

                    System.out.println("Total processed tasks: " + currentCount);
                    System.out.println("---");

                } catch (Exception e) {
                    System.err.println("Error: " + e.getMessage());

                    // Return error
                    if (replyTo != null && correlationId != null) {
                        try {
                            Map<String, Object> errorResult = new HashMap<String, Object>();
                            errorResult.put("taskId", correlationId);
                            errorResult.put("status", "error");
                            errorResult.put("errorMessage", e.getMessage());
                            errorResult.put("processedAt", new Date().toString());
                            errorResult.put("workerId", workerId);

                            String errorJson = mapper.writeValueAsString(errorResult);
                            AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
                                    .correlationId(correlationId)
                                    .build();

                            channel.basicPublish("", replyTo, props,
                                    errorJson.getBytes(StandardCharsets.UTF_8));

                            System.out.println("Error response sent");
                        } catch (Exception ex) {
                            System.err.println("Cannot send error: " + ex.getMessage());
                        }
                    }

                    // Try again
                    try {
                        channel.basicNack(delivery.getEnvelope().getDeliveryTag(), false, true);
                    } catch (Exception ex) {
                        System.err.println("Error in Nack: " + ex.getMessage());
                    }
                }
            }
        };

        // Listen for tasks
        channel.basicConsume(RabbitMQConfig.TASK_QUEUE, false, callback, new CancelCallback() {
            @Override
            public void handle(String consumerTag) {
                // Nothing
            }
        });

        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                System.out.println("\nClosing worker...");
                System.out.println("Total processed tasks: " + processedTasks.get());
                try {
                    if (channel != null && channel.isOpen()) channel.close();
                    if (connection != null && connection.isOpen()) connection.close();
                } catch (Exception e) {
                    // Ignore
                }
            }
        }));

        System.out.println("Worker is running. Press Ctrl+C to exit.");
    }
}