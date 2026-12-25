package by.bsu.devteam.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "developer")
@NamedQueries({
    @NamedQuery(name = "Developer.findAll", query = "SELECT d FROM Developer d ORDER BY d.id"),
    @NamedQuery(name = "Developer.findByProject", query = "SELECT d FROM Developer d JOIN d.assignments a WHERE a.project.id = :projectId")
})
public class Developer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "qualification", nullable = false)
    private String qualification;

    @Column(name = "busy", nullable = false)
    private boolean busy;

    @OneToMany(mappedBy = "developer", fetch = FetchType.LAZY)
    private List<Assignment> assignments;

    public Developer() {}

    public Developer(String fullName, String qualification, boolean busy) {
        this.fullName = fullName;
        this.qualification = qualification;
        this.busy = busy;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public boolean isBusy() { return busy; }
    public void setBusy(boolean busy) { this.busy = busy; }
    public List<Assignment> getAssignments() { return assignments; }
    public void setAssignments(List<Assignment> assignments) { this.assignments = assignments; }

    @Override
    public String toString() {
        return "Developer{id=" + id + ", name='" + fullName + "', qualification='" + qualification + "', busy=" + busy + "}";
    }
}