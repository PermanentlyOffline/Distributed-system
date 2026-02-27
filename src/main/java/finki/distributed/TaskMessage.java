package finki.distributed;

import java.util.List;

public class TaskMessage {
    private String taskId;
    private String clientId;
    private String operation;
    private List<List<Double>> matrix;
    private List<Double> vector;
    private String timestamp;

    // Getters
    public String getTaskId() { return taskId; }
    public String getClientId() { return clientId; }
    public String getOperation() { return operation; }
    public List<List<Double>> getMatrix() { return matrix; }
    public List<Double> getVector() { return vector; }
    public String getTimestamp() { return timestamp; }

    // Setters
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public void setOperation(String operation) { this.operation = operation; }
    public void setMatrix(List<List<Double>> matrix) { this.matrix = matrix; }
    public void setVector(List<Double> vector) { this.vector = vector; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "TaskMessage{taskId='" + taskId + "', clientId='" + clientId +
                "', matrixSize=" + (matrix != null ? matrix.size() : 0) + "}";
    }
}