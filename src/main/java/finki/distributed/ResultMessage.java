package finki.distributed;

import java.util.List;

public class ResultMessage {
    private String taskId;
    private String clientId;
    private String status;
    private List<Double> solution;
    private Long processingTimeMs;
    private String processedAt;
    private String workerId;
    private String errorMessage;

    // Getters
    public String getTaskId() { return taskId; }
    public String getClientId() { return clientId; }
    public String getStatus() { return status; }
    public List<Double> getSolution() { return solution; }
    public Long getProcessingTimeMs() { return processingTimeMs; }
    public String getProcessedAt() { return processedAt; }
    public String getWorkerId() { return workerId; }
    public String getErrorMessage() { return errorMessage; }

    // Setters
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public void setStatus(String status) { this.status = status; }
    public void setSolution(List<Double> solution) { this.solution = solution; }
    public void setProcessingTimeMs(Long processingTimeMs) { this.processingTimeMs = processingTimeMs; }
    public void setProcessedAt(String processedAt) { this.processedAt = processedAt; }
    public void setWorkerId(String workerId) { this.workerId = workerId; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    @Override
    public String toString() {
        return "ResultMessage{taskId='" + taskId + "', status='" + status +
                "', time=" + processingTimeMs + "ms}";
    }
}