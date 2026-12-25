package tsk9;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public interface MeetingService extends Remote {
    Response registerClient(String clientName) throws RemoteException;
    Response updateSchedule(String clientName, List<TimeSlot> freeTimeSlots) throws RemoteException;
    Response requestMeeting(String client1, String client2, DayOfWeek day, LocalTime start, LocalTime end) throws RemoteException;
    Response confirmMeeting(String clientName, String meetingId) throws RemoteException;
    Response rejectMeeting(String clientName, String meetingId) throws RemoteException;
    Response getMeetings(String clientName) throws RemoteException;
    Response getClients(String clientName) throws RemoteException;
}