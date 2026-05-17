package com.planetapp.model;

import java.util.List;

/**
 * Kết quả định tuyến từ trạm A đến trạm B qua vệ tinh
 */
public class RoutingResult {
    private int id;
    private int sourceStationId;
    private int destStationId;
    private String sourceName;
    private String destName;
    private int satelliteCount;
    private List<String> pathNodes;     // Tên các node trên đường đi
    private String pathJson;            // JSON string
    private int totalHops;
    private double totalDistanceKm;
    private double estimatedLatencyMs;
    private boolean success;
    private String timestamp;

    public RoutingResult() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSourceStationId() { return sourceStationId; }
    public void setSourceStationId(int sourceStationId) { this.sourceStationId = sourceStationId; }

    public int getDestStationId() { return destStationId; }
    public void setDestStationId(int destStationId) { this.destStationId = destStationId; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public String getDestName() { return destName; }
    public void setDestName(String destName) { this.destName = destName; }

    public int getSatelliteCount() { return satelliteCount; }
    public void setSatelliteCount(int satelliteCount) { this.satelliteCount = satelliteCount; }

    public List<String> getPathNodes() { return pathNodes; }
    public void setPathNodes(List<String> pathNodes) { this.pathNodes = pathNodes; }

    public String getPathJson() { return pathJson; }
    public void setPathJson(String pathJson) { this.pathJson = pathJson; }

    public int getTotalHops() { return totalHops; }
    public void setTotalHops(int totalHops) { this.totalHops = totalHops; }

    public double getTotalDistanceKm() { return totalDistanceKm; }
    public void setTotalDistanceKm(double totalDistanceKm) { this.totalDistanceKm = totalDistanceKm; }

    public double getEstimatedLatencyMs() { return estimatedLatencyMs; }
    public void setEstimatedLatencyMs(double estimatedLatencyMs) {
        this.estimatedLatencyMs = estimatedLatencyMs;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
