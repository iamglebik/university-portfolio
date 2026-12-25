package tsk8;
import java.io.Serializable;
import java.util.List;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum RequestType {
        REGISTER, UPDATE_SCHEDULE, REQUEST_MEETING, CONFIRM_MEETING, REJECT_MEETING,
        GET_MEETINGS, GET_CLIENTS, DISCONNECT
    }
    
    private RequestType type;
    private String clientName;
    private List<TimeSlot> freeTimeSlots;
    private String targetClient;
    private TimeSlot proposedTime;
    private String meetingId;
    private Meeting meeting;
    
    public Request(RequestType type, String clientName) {
        this.type = type;
        this.clientName = clientName;
    }
    
    public RequestType getType() { return type; }
    public String getClientName() { return clientName; }
    public List<TimeSlot> getFreeTimeSlots() { return freeTimeSlots; }
    public String getTargetClient() { return targetClient; }
    public TimeSlot getProposedTime() { return proposedTime; }
    public String getMeetingId() { return meetingId; }
    public Meeting getMeeting() { return meeting; }
    
    public void setFreeTimeSlots(List<TimeSlot> freeTimeSlots) { this.freeTimeSlots = freeTimeSlots; }
    public void setTargetClient(String targetClient) { this.targetClient = targetClient; }
    public void setProposedTime(TimeSlot proposedTime) { this.proposedTime = proposedTime; }
    public void setMeetingId(String meetingId) { this.meetingId = meetingId; }
    public void setMeeting(Meeting meeting) { this.meeting = meeting; }
}
