package tsk9;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ClientData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String clientName;
    private List<TimeSlot> freeTimeSlots;
    private List<Meeting> meetings;
    
    public ClientData(String clientName) {
        this.clientName = clientName;
        this.freeTimeSlots = new ArrayList<>();
        this.meetings = new ArrayList<>();
    }
    
    public String getClientName() { return clientName; }
    public List<TimeSlot> getFreeTimeSlots() { return freeTimeSlots; }
    public List<Meeting> getMeetings() { return meetings; }
    
    public boolean addFreeTimeSlot(TimeSlot slot) {
        for (TimeSlot existingSlot : freeTimeSlots) {
            if (existingSlot.getDayOfWeek() == slot.getDayOfWeek() && 
                existingSlot.overlapsWith(slot)) {
                return false;
            }
        }
        freeTimeSlots.add(slot);
        return true;
    }
    
    public boolean isAvailableForMeeting(TimeSlot timeSlot, String excludeMeetingId) {
        boolean hasFreeSlot = false;
        for (TimeSlot freeSlot : freeTimeSlots) {
            if (freeSlot.getDayOfWeek() == timeSlot.getDayOfWeek() && 
                freeSlot.overlapsWith(timeSlot)) {
                hasFreeSlot = true;
                break;
            }
        }
        
        if (!hasFreeSlot) {
            return false;
        }

        for (Meeting meeting : meetings) {
            if (excludeMeetingId != null && meeting.getId().equals(excludeMeetingId)) {
                continue;
            }
            
            if (meeting.getStatus() == Meeting.MeetingStatus.CONFIRMED &&
                meeting.getDayOfWeek() == timeSlot.getDayOfWeek()) {
                TimeSlot meetingSlot = new TimeSlot(
                    meeting.getDayOfWeek(),
                    meeting.getStartTime(),
                    meeting.getEndTime()
                );
                
                if (meetingSlot.overlapsWith(timeSlot)) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    public void clearFreeTimeSlots() {
        freeTimeSlots.clear();
    }
    
    public void addMeeting(Meeting meeting) {
        meetings.add(meeting);
    }
    
    public Meeting findMeetingById(String meetingId) {
        return meetings.stream()
                .filter(m -> m.getId().equals(meetingId))
                .findFirst()
                .orElse(null);
    }
}