package by.bsu.devteam.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "project")
@NamedQueries({
    @NamedQuery(name = "Project.findAll", query = "SELECT p FROM Project p"),
    @NamedQuery(name = "Project.findByCustomer", query = "SELECT p FROM Project p WHERE p.customer.id = :customerId")
})
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "cost", nullable = false)
    private BigDecimal cost;

    @Column(name = "created_at", nullable = false)
    private LocalDate createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Assignment> assignments;

    public Project() {}

    public Project(BigDecimal cost, LocalDate createdAt, Customer customer) {
        this.cost = cost;
        this.createdAt = createdAt;
        this.customer = customer;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    @Override
    public String toString() {
        return "Project{id=" + id + ", cost=" + cost + ", customer='" + (customer != null ? customer.getName() : "null") + "'}";
    }
}