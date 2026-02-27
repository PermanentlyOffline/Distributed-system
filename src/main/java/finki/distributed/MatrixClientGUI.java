package finki.distributed;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;
import java.util.UUID;
import java.util.Date;

public class MatrixClientGUI extends JFrame {

    private JSpinner sizeSpinner;
    private JTextArea matrixArea, vectorArea, resultArea;
    private JButton generateBtn, sendBtn, clearBtn;
    private JLabel statusLabel;
    private final ObjectMapper mapper = new ObjectMapper();
    private final ResultLogger logger = new ResultLogger();

    public MatrixClientGUI() {
        setTitle("Distributed Matrix Solver - Gaussian Elimination");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        initUI();
        setVisible(true);
    }

    private void initUI() {
        // Top panel - controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        topPanel.add(new JLabel("Size (N):"));
        sizeSpinner = new JSpinner(new SpinnerNumberModel(3, 2, 100, 1));
        sizeSpinner.setPreferredSize(new Dimension(60, 25));
        topPanel.add(sizeSpinner);

        generateBtn = new JButton("Generate matrix");
        generateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateMatrix();
            }
        });
        topPanel.add(generateBtn);

        sendBtn = new JButton("Send task");
        sendBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendTask();
            }
        });
        topPanel.add(sendBtn);

        clearBtn = new JButton("Clean");
        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAll();
            }
        });
        topPanel.add(clearBtn);

        add(topPanel, BorderLayout.NORTH);

        // Center panel - matrix, vector, result
        JPanel centerPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        matrixArea = createTextArea("Matrix A (N x N)", 20, 35);
        vectorArea = createTextArea("Vector b (N x 1)", 20, 12);
        resultArea = createTextArea("Result x (N x 1)", 20, 18);
        resultArea.setEditable(false);
        resultArea.setBackground(new Color(245, 245, 245));

        centerPanel.add(new JScrollPane(matrixArea));
        centerPanel.add(new JScrollPane(vectorArea));
        centerPanel.add(new JScrollPane(resultArea));

        add(centerPanel, BorderLayout.CENTER);

        // Bottom panel - status
        statusLabel = new JLabel(" Ready to work");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, BorderLayout.SOUTH);

        // Generate first matrix
        generateMatrix();
    }

    private JTextArea createTextArea(String title, int rows, int cols) {
        JTextArea area = new JTextArea(rows, cols);
        area.setBorder(BorderFactory.createTitledBorder(title));
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        return area;
    }

    private void generateMatrix() {
        int n = (Integer) sizeSpinner.getValue();
        Random rand = new Random();

        StringBuilder matrix = new StringBuilder();
        StringBuilder vector = new StringBuilder();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    matrix.append(String.format("%8.2f", 5.0 + rand.nextDouble() * 10));
                } else {
                    matrix.append(String.format("%8.2f", rand.nextDouble() * 2 - 1));
                }
                if (j < n - 1) matrix.append(" ");
            }
            matrix.append("\n");
            vector.append(String.format("%8.2f\n", rand.nextDouble() * 20 - 10));
        }

        matrixArea.setText(matrix.toString());
        vectorArea.setText(vector.toString());
        statusLabel.setText(" Generated matrix " + n + "x" + n);
    }

    private void sendTask() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                try {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            sendBtn.setEnabled(false);
                            statusLabel.setText(" Loading...");
                            resultArea.setText("Processing in progress...");
                        }
                    });

                    // Parse data
                    String[] matrixLines = matrixArea.getText().trim().split("\n");
                    int n = matrixLines.length;

                    if (n < 2 || n > 100) {
                        throw new Exception("Size must be between 2 and 100");
                    }

                    String[] vectorLines = vectorArea.getText().trim().split("\n");

                    if (vectorLines.length != n) {
                        throw new Exception("Error: Matrix is " + n + "x" + n +
                                " but vector has " + vectorLines.length + " elements");
                    }

                    // Convert to lists
                    List<List<Double>> matrixList = new ArrayList<List<Double>>();
                    List<Double> vectorList = new ArrayList<Double>();

                    for (int i = 0; i < n; i++) {
                        String[] rowValues = matrixLines[i].trim().split("\\s+");
                        if (rowValues.length != n) {
                            throw new Exception("Row " + (i+1) + " has " + rowValues.length +
                                    " columns instead of " + n);
                        }

                        List<Double> row = new ArrayList<Double>();
                        for (String val : rowValues) {
                            row.add(Double.parseDouble(val));
                        }
                        matrixList.add(row);
                        vectorList.add(Double.parseDouble(vectorLines[i]));
                    }

                    // Create task
                    TaskMessage task = new TaskMessage();
                    task.setTaskId(UUID.randomUUID().toString());
                    task.setClientId("client-" + UUID.randomUUID().toString().substring(0, 8));
                    task.setOperation("gaussian_elimination");
                    task.setMatrix(matrixList);
                    task.setVector(vectorList);
                    task.setTimestamp(new Date().toString());

                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            statusLabel.setText(" Sending task...");
                        }
                    });

                    // RabbitMQ connection
                    Connection connection = RabbitMQConfig.getConnection();
                    Channel channel = RabbitMQConfig.getChannel(connection);

                    String replyQueue = channel.queueDeclare().getQueue();
                    AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
                            .correlationId(task.getTaskId())
                            .replyTo(replyQueue)
                            .build();

                    // Send task
                    String message = mapper.writeValueAsString(task);
                    channel.basicPublish("", RabbitMQConfig.TASK_QUEUE, props,
                            message.getBytes(StandardCharsets.UTF_8));

                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            statusLabel.setText(" Waiting for response...");
                        }
                    });

                    // Wait for response
                    final boolean[] responseReceived = {false};
                    final String[] response = new String[1];

                    DeliverCallback callback = new DeliverCallback() {
                        @Override
                        public void handle(String consumerTag, Delivery delivery) {
                            if (delivery.getProperties().getCorrelationId().equals(task.getTaskId())) {
                                response[0] = new String(delivery.getBody(), StandardCharsets.UTF_8);
                                responseReceived[0] = true;
                            }
                        }
                    };

                    channel.basicConsume(replyQueue, true, callback, new CancelCallback() {
                        @Override
                        public void handle(String consumerTag) {
                            // Nothing
                        }
                    });

                    // Wait maximum 30 seconds
                    for (int i = 0; i < 30; i++) {
                        if (responseReceived[0]) break;
                        Thread.sleep(1000);
                    }

                    if (!responseReceived[0]) {
                        throw new Exception("No response from worker for 30 seconds");
                    }

                    // Process response
                    ResultMessage result = mapper.readValue(response[0], ResultMessage.class);
                    logger.logResult(result);

                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            if ("done".equals(result.getStatus())) {
                                displaySuccess(result);
                                statusLabel.setText(" Task solved!");
                            } else {
                                displayError(result.getErrorMessage());
                                statusLabel.setText(" Error during processing");
                            }
                            sendBtn.setEnabled(true);
                        }
                    });

                    channel.close();
                    connection.close();

                } catch (Exception e) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            displayError(e.getMessage());
                            statusLabel.setText(" Error: " + e.getMessage());
                            sendBtn.setEnabled(true);
                        }
                    });
                }
                return null;
            }
        };

        worker.execute();
    }

    private void displaySuccess(ResultMessage result) {
        StringBuilder sb = new StringBuilder();
        sb.append("TASK SOLVED\n\n");
        sb.append("Information:\n");
        sb.append("• Task ID: ").append(result.getTaskId()).append("\n");
        sb.append("• Client ID: ").append(result.getClientId()).append("\n");
        sb.append("• Worker ID: ").append(result.getWorkerId()).append("\n");
        sb.append("• Time: ").append(result.getProcessingTimeMs()).append(" ms\n\n");
        sb.append("SOLUTION:\n");

        List<Double> solution = result.getSolution();
        for (int i = 0; i < solution.size(); i++) {
            sb.append(String.format("x[%d] = %12.6f\n", i, solution.get(i)));
        }

        resultArea.setText(sb.toString());
    }

    private void displayError(String error) {
        resultArea.setText("ERROR:\n\n" + error);
    }

    private void clearAll() {
        matrixArea.setText("");
        vectorArea.setText("");
        resultArea.setText("");
        sizeSpinner.setValue(3);
        statusLabel.setText(" Ready");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                new MatrixClientGUI();
            }
        });
    }
}