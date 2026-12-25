package by.bsu.devteam.entity;

public class Assignment {
    private int id;
    private int projectId;
    private int developerId;
    private int hours;

    public Assignment() {}

    public Assignment(int id, int projectId, int developerId, int hours) {
        this.id = id;
        this.projectId = projectId;
        this.developerId = developerId;
        this.hours = hours;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public int getDeveloperId() { return developerId; }
    public void setDeveloperId(int developerId) { this.developerId = developerId; }

    public int getHours() { return hours; }
    public void setHours(int hours) { this.hours = hours; }

    @Override
    public String toString() {
        return "Assignment{id=" + id + ", projectId=" + projectId +
                ", developerId=" + developerId + ", hours=" + hours + "}";
    }
}
