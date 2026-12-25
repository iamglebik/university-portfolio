package tsk8;
import java.io.Serializable;
import java.util.List;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum Status {
        SUCCESS, ERROR, PENDING_CONFIRMATION
    }
    
    private Status status;
    private String message;
    private List<String> clients;
    private List<Meeting> meetings;
    private Meeting meeting;
    
    public Response(Status status, String message) {
        this.status = status;
        this.message = message;
    }
    
    public Status getStatus() { return status; }
    public String getMessage() { return message; }
    public List<String> getClients() { return clients; }
    public List<Meeting> getMeetings() { return meetings; }
    public Meeting getMeeting() { return meeting; }
    
    public void setClients(List<String> clients) { this.clients = clients; }
    public void setMeetings(List<Meeting> meetings) { this.meetings = meetings; }
    public void setMeeting(Meeting meeting) { this.meeting = meeting; }
}
