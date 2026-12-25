package tsk8;
import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;

public class Meeting implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String client1;
    private String client2;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private MeetingStatus status;
    
    public enum MeetingStatus {
        PENDING, CONFIRMED, REJECTED, CANCELLED
    }
    
    public Meeting(String client1, String client2, DayOfWeek dayOfWeek, 
                   LocalTime startTime, LocalTime endTime) {
        this.id = generateId();
        this.client1 = client1;
        this.client2 = client2;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = MeetingStatus.PENDING;
    }
    
    private String generateId() {
        return "M" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
    
    public String getId() { return id; }
    public String getClient1() { return client1; }
    public String getClient2() { return client2; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public MeetingStatus getStatus() { return status; }
    public void setStatus(MeetingStatus status) { this.status = status; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Meeting meeting = (Meeting) o;
        return Objects.equals(id, meeting.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("Meeting[%s] %s & %s: %s %s - %s [%s]", 
            id, client1, client2, dayOfWeek, startTime, endTime, status);
    }
}