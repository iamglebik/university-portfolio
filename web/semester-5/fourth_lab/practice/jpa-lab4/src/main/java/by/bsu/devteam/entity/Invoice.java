package by.bsu.devteam.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "invoice")
/*
@NamedQueries({
    @NamedQuery(name = "Invoice.findUnpaid", query = "SELECT i FROM Invoice i WHERE i.paid = false")
})
*/
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "paid", nullable = false)
    private boolean paid;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    public Invoice() {}

    public Invoice(BigDecimal amount, boolean paid, Project project) {
        this.amount = amount;
        this.paid = paid;
        this.project = project;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
}