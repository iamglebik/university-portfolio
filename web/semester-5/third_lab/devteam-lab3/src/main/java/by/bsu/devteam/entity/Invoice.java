package by.bsu.devteam.entity;

import java.math.BigDecimal;

public class Invoice {
    private int id;
    private int projectId;
    private BigDecimal amount;
    private boolean paid;

    public Invoice() {}

    public Invoice(int id, int projectId, BigDecimal amount, boolean paid) {
        this.id = id;
        this.projectId = projectId;
        this.amount = amount;
        this.paid = paid;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    @Override
    public String toString() {
        return "Invoice{id=" + id + ", projectId=" + projectId +
                ", amount=" + amount + ", paid=" + paid + "}";
    }
}
