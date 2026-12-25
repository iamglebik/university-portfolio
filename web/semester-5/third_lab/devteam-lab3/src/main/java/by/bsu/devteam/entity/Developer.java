package by.bsu.devteam.entity;

public class Developer {
    private int id;
    private String fullName;
    private String qualification;
    private boolean busy;

    public Developer() {}

    public Developer(int id, String fullName, String qualification, boolean busy) {
        this.id = id;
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

    @Override
    public String toString() {
        return "Developer{id=" + id + ", name='" + fullName +
                "', qual='" + qualification + "', busy=" + busy + "}";
    }
}
