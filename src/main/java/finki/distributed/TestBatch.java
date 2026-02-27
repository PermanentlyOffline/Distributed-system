package finki.distributed;

import com.rabbitmq.client.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

public class TestBatch {
    public static void main(String[] args) throws Exception {
        // ПАРАМЕТРИ - МЕНУВАЈ ГИ ТУКА
        int BROJ_ZADACI = 5;     // Колку задачи
        int GOLEMINA = 3;        // Големина на матрица

        System.out.println("📨 ИСПРАЌАМ " + BROJ_ZADACI + " ЗАДАЧИ...");

        Connection conn = RabbitMQConfig.getConnection();
        Channel ch = RabbitMQConfig.getChannel(conn);

        for (int i = 1; i <= BROJ_ZADACI; i++) {
            // Креирај задача
            Map<String, Object> task = new HashMap<>();
            task.put("taskId", "test-" + i + "-" + System.currentTimeMillis());
            task.put("clientId", "test-client");
            task.put("operation", "gaussian_elimination");
            task.put("matrix", generateMatrix(GOLEMINA));
            task.put("vector", generateVector(GOLEMINA));

            // Испрати
            String json = new ObjectMapper().writeValueAsString(task);
            ch.basicPublish("", "tasks_queue", null, json.getBytes());

            System.out.println("  ✅ Задача " + i + " испратена");
            Thread.sleep(500);
        }

        ch.close();
        conn.close();
        System.out.println(" ГОТОВО!");
    }

    static List<List<Double>> generateMatrix(int n) {
        List<List<Double>> m = new ArrayList<>();
        Random r = new Random();
        for (int i = 0; i < n; i++) {
            List<Double> row = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                row.add(i == j ? 5 + r.nextDouble() * 10 : r.nextDouble() * 2 - 1);
            }
            m.add(row);
        }
        return m;
    }

    static List<Double> generateVector(int n) {
        List<Double> v = new ArrayList<>();
        Random r = new Random();
        for (int i = 0; i < n; i++) v.add(r.nextDouble() * 20 - 10);
        return v;
    }
}