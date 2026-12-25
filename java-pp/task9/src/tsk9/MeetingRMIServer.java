package tsk9;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MeetingRMIServer implements MeetingService {
    
    private Map<String, ClientData> clients;
    private Map<String, Meeting> allMeetings;
    
    public MeetingRMIServer() {
        this.clients = new ConcurrentHashMap<>();
        this.allMeetings = new ConcurrentHashMap<>();
        System.out.println("Meeting RMI Server initialized");
    }
    
    @Override
    public Response registerClient(String clientName) throws RemoteException {
        if (!clients.containsKey(clientName)) {
            clients.put(clientName, new ClientData(clientName));
            System.out.println("New client registered via RMI: " + clientName);
        }
        return new Response(Response.Status.SUCCESS, "Client registered successfully");
    }
    
    @Override
    public Response updateSchedule(String clientName, List<TimeSlot> freeTimeSlots) throws RemoteException {
        ClientData clientData = clients.get(clientName);
        
        if (clientData != null) {
            if (freeTimeSlots != null && !freeTimeSlots.isEmpty()) {
                clientData.clearFreeTimeSlots();
                List<String> errors = new ArrayList<>();
                for (TimeSlot slot : freeTimeSlots) {
                    if (!clientData.addFreeTimeSlot(slot)) {
                        errors.add(slot.toString() + " overlaps with existing slot");
                    }
                }
                if (!errors.isEmpty()) {
                    return new Response(Response.Status.ERROR, 
                        "Some time slots overlap: " + String.join(", ", errors));
                }
            }
            return new Response(Response.Status.SUCCESS, "Schedule updated successfully");
        }
        return new Response(Response.Status.ERROR, "Client not found");
    }
    
    @Override
    public Response confirmMeeting(String clientName, String meetingId) throws RemoteException {
        Meeting meeting = allMeetings.get(meetingId);
        
        if (meeting != null) {
            if (!meeting.getClient2().equals(clientName)) {
                return new Response(Response.Status.ERROR, 
                    "Only " + meeting.getClient2() + " can confirm this meeting");
            }

            if (meeting.getStatus() != Meeting.MeetingStatus.PENDING) {
                return new Response(Response.Status.ERROR, 
                    "Meeting is already " + meeting.getStatus());
            }

            TimeSlot meetingTimeSlot = new TimeSlot(
                meeting.getDayOfWeek(),
                meeting.getStartTime(),
                meeting.getEndTime()
            );

            ClientData client2Data = clients.get(clientName);
            if (client2Data == null) {
                return new Response(Response.Status.ERROR, "Client not found");
            }
            
            boolean isAvailable = false;
            for (TimeSlot freeSlot : client2Data.getFreeTimeSlots()) {
                if (freeSlot.getDayOfWeek() == meeting.getDayOfWeek() && 
                    freeSlot.overlapsWith(meetingTimeSlot)) {
                    isAvailable = true;
                    break;
                }
            }
            
            if (!isAvailable) {
                meeting.setStatus(Meeting.MeetingStatus.REJECTED);
                return new Response(Response.Status.ERROR, 
                    "Cannot confirm meeting - you are not available at this time");
            }

            for (Meeting otherMeeting : client2Data.getMeetings()) {
                if (otherMeeting.getId().equals(meetingId)) {
                    continue;
                }
                
                if (otherMeeting.getStatus() == Meeting.MeetingStatus.CONFIRMED &&
                    otherMeeting.getDayOfWeek() == meeting.getDayOfWeek()) {

                    TimeSlot otherSlot = new TimeSlot(
                        otherMeeting.getDayOfWeek(),
                        otherMeeting.getStartTime(),
                        otherMeeting.getEndTime()
                    );
                    
                    if (meetingTimeSlot.overlapsWith(otherSlot)) {
                        meeting.setStatus(Meeting.MeetingStatus.REJECTED);
                        return new Response(Response.Status.ERROR, 
                            "Cannot confirm meeting - time conflict with another confirmed meeting");
                    }
                }
            }

            ClientData client1Data = clients.get(meeting.getClient1());
            if (client1Data != null) {
                boolean client1Available = false;
                for (TimeSlot freeSlot : client1Data.getFreeTimeSlots()) {
                    if (freeSlot.getDayOfWeek() == meeting.getDayOfWeek() && 
                        freeSlot.overlapsWith(meetingTimeSlot)) {
                        client1Available = true;
                        break;
                    }
                }
                
                if (!client1Available) {
                    meeting.setStatus(Meeting.MeetingStatus.REJECTED);
                    return new Response(Response.Status.ERROR, 
                        meeting.getClient1() + " is no longer available at this time");
                }

                for (Meeting otherMeeting : client1Data.getMeetings()) {
                    if (otherMeeting.getId().equals(meetingId)) {
                        continue;
                    }
                    
                    if (otherMeeting.getStatus() == Meeting.MeetingStatus.CONFIRMED &&
                        otherMeeting.getDayOfWeek() == meeting.getDayOfWeek()) {

                        TimeSlot otherSlot = new TimeSlot(
                            otherMeeting.getDayOfWeek(),
                            otherMeeting.getStartTime(),
                            otherMeeting.getEndTime()
                        );
                        
                        if (meetingTimeSlot.overlapsWith(otherSlot)) {
                            meeting.setStatus(Meeting.MeetingStatus.REJECTED);
                            return new Response(Response.Status.ERROR, 
                                "Cannot confirm meeting - " + meeting.getClient1() + 
                                " has time conflict with another confirmed meeting");
                        }
                    }
                }
            }

            meeting.setStatus(Meeting.MeetingStatus.CONFIRMED);
            allMeetings.put(meeting.getId(), meeting);

            ClientData c1 = clients.get(meeting.getClient1());
            ClientData c2 = clients.get(meeting.getClient2());
            if (c1 != null && !c1.getMeetings().contains(meeting)) c1.getMeetings().add(meeting);
            if (c2 != null && !c2.getMeetings().contains(meeting)) c2.getMeetings().add(meeting);

            Response resp = new Response(Response.Status.SUCCESS, "Meeting confirmed successfully");
            resp.setMeeting(meeting);
            return resp;
        }
        
        return new Response(Response.Status.ERROR, "Meeting not found");
    }
    
    @Override
    public Response rejectMeeting(String clientName, String meetingId) throws RemoteException {
        Meeting meeting = allMeetings.get(meetingId);

        if (meeting == null) {
            return new Response(Response.Status.ERROR, "Meeting not found");
        }

        if (!meeting.getClient2().equals(clientName)) {
            return new Response(Response.Status.ERROR,
                "Only " + meeting.getClient2() + " can reject this meeting");
        }

        if (meeting.getStatus() != Meeting.MeetingStatus.PENDING) {
            return new Response(Response.Status.ERROR,
                "Meeting is already " + meeting.getStatus());
        }

        meeting.setStatus(Meeting.MeetingStatus.REJECTED);

        return new Response(Response.Status.SUCCESS, "Meeting rejected successfully");
    }
    
    @Override
    public Response getMeetings(String clientName) throws RemoteException {
        ClientData clientData = clients.get(clientName);
        
        if (clientData != null) {
            Response response = new Response(Response.Status.SUCCESS, "Meetings retrieved");

            List<Meeting> clientMeetings = new ArrayList<>();
            
            for (Meeting meeting : allMeetings.values()) {
                if (meeting.getClient1().equals(clientName) || meeting.getClient2().equals(clientName)) {
                    clientMeetings.add(meeting);
                }
            }
            
            response.setMeetings(clientMeetings);
            return response;
        }
        return new Response(Response.Status.ERROR, "Client not found");
    }
    
    @Override
    public Response requestMeeting(String client1, String client2, DayOfWeek day, LocalTime start, LocalTime end) throws RemoteException {
        if (client1.equals(client2)) {
            return new Response(Response.Status.ERROR, "Cannot request meeting with yourself");
        }
        
        if (!clients.containsKey(client2)) {
            return new Response(Response.Status.ERROR, "Target client not found");
        }
        
        TimeSlot proposedTime = new TimeSlot(day, start, end);
        ClientData client1Data = clients.get(client1);
        ClientData client2Data = clients.get(client2);

        boolean client1Free = isTimeSlotFreeForMeeting(client1Data, proposedTime, null);
        boolean client2Free = isTimeSlotFreeForMeeting(client2Data, proposedTime, null);
        
        if (!client1Free || !client2Free) {
            return new Response(Response.Status.ERROR, "One or both clients are not available at proposed time");
        }
        
        Meeting meeting = new Meeting(client1, client2, day, start, end);

        allMeetings.put(meeting.getId(), meeting);
        
        if (client1Data != null) client1Data.getMeetings().add(meeting);
        if (client2Data != null) client2Data.getMeetings().add(meeting);
        
        Response response = new Response(Response.Status.PENDING_CONFIRMATION, 
            "Meeting created, waiting for confirmation from " + client2);
        response.setMeeting(meeting);
        return response;
    }
    
    private boolean isTimeSlotFreeForMeeting(ClientData clientData, TimeSlot timeSlot, String excludeMeetingId) {
        if (clientData == null) return false;
        
        boolean hasFreeSlot = false;
        for (TimeSlot freeSlot : clientData.getFreeTimeSlots()) {
            if (freeSlot.getDayOfWeek() == timeSlot.getDayOfWeek() && 
                freeSlot.overlapsWith(timeSlot)) {
                hasFreeSlot = true;
                break;
            }
        }
        
        if (!hasFreeSlot) {
            return false;
        }

        String clientName = clientData.getClientName();
        for (Meeting meeting : allMeetings.values()) {
            if (excludeMeetingId != null && meeting.getId().equals(excludeMeetingId)) {
                continue;
            }
            
            if ((meeting.getClient1().equals(clientName) || meeting.getClient2().equals(clientName)) &&
                meeting.getDayOfWeek() == timeSlot.getDayOfWeek() && 
                meeting.getStatus() != Meeting.MeetingStatus.CANCELLED &&
                meeting.getStatus() != Meeting.MeetingStatus.REJECTED &&
                isOverlapping(meeting, timeSlot)) {
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    public Response getClients(String clientName) throws RemoteException {
        List<String> clientNames = new ArrayList<>();
        
        for (String client : clients.keySet()) {
            if (!client.equals(clientName)) {
                clientNames.add(client);
            }
        }
        
        Response response = new Response(Response.Status.SUCCESS, "Clients list retrieved");
        response.setClients(clientNames);
        return response;
    }
    
    private boolean isOverlapping(Meeting meeting, TimeSlot timeSlot) {
        return !(meeting.getEndTime().isBefore(timeSlot.getStartTime()) || 
                 meeting.getStartTime().isAfter(timeSlot.getEndTime()));
    }
    
    public static void main(String[] args) {
        try {
            
            System.out.println("Starting Meeting RMI Server...");
            
            MeetingRMIServer server = new MeetingRMIServer();
            MeetingService stub = (MeetingService) UnicastRemoteObject.exportObject(server, 0);
            
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("MeetingService", stub);
            
            System.out.println("Meeting RMI Server is running on port 1099");
            System.out.println("Service registered as 'MeetingService'");
            
        } catch (Exception e) {
            System.err.println("Server exception: " + e.toString());
            e.printStackTrace();
        }
    }
}