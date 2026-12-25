package by.bsu.devteam.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "assignment")
/*
@NamedQueries({
    @NamedQuery(name = "Assignment.findByDeveloper", query = "SELECT a FROM Assignment a WHERE a.developer.id = :developerId")
})
*/
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "hours", nullable = false)
    private int hours;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "developer_id")
    private Developer developer;

    public Assignment() {}

    public Assignment(int hours, Project project, Developer developer) {
        this.hours = hours;
        this.project = project;
        this.developer = developer;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getHours() { return hours; }
    public void setHours(int hours) { this.hours = hours; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    public Developer getDeveloper() { return developer; }
    public void setDeveloper(Developer developer) { this.developer = developer; }
}