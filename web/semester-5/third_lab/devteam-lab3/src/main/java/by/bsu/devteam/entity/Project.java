package by.bsu.devteam.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Project {
    private int id;
    private int techTaskId;
    private BigDecimal cost;
    private LocalDate createdAt;

    public Project() {}

    public Project(int id, int techTaskId, BigDecimal cost, LocalDate createdAt) {
        this.id = id;
        this.techTaskId = techTaskId;
        this.cost = cost;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTechTaskId() { return techTaskId; }
    public void setTechTaskId(int techTaskId) { this.techTaskId = techTaskId; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Project{id=" + id + ", techTaskId=" + techTaskId +
                ", cost=" + cost + ", created=" + createdAt + "}";
    }
}