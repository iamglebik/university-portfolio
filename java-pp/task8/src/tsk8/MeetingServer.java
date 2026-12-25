package tsk8;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class MeetingServer {
    private static final int PORT = 12345;
    private ServerSocket serverSocket;
    private Map<String, ClientData> clients;
    private Map<String, Meeting> allMeetings;
    private ExecutorService threadPool;
    private boolean isRunning;
    
    public MeetingServer() {
        this.clients = new ConcurrentHashMap<>();
        this.allMeetings = new ConcurrentHashMap<>();
        this.threadPool = Executors.newCachedThreadPool();
    }
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            isRunning = true;
            System.out.println("Meeting Server started on port " + PORT);
            
            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                threadPool.execute(new ClientHandler(clientSocket));
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
    
    public void stop() {
        isRunning = false;
        threadPool.shutdown();
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }
    
    private class ClientHandler implements Runnable {
        private Socket socket;
        private ObjectInputStream input;
        private ObjectOutputStream output;
        private String currentClient;
        
        public ClientHandler(Socket socket) {
            this.socket = socket;
        }
        
        @Override
        public void run() {
            try {
                output = new ObjectOutputStream(socket.getOutputStream());
                input = new ObjectInputStream(socket.getInputStream());
                
                while (true) {
                    Request request = (Request) input.readObject();
                    currentClient = request.getClientName();
                    
                    Response response = processRequest(request);
                    try {
                        output.reset();
                    } catch (IOException e) {
                        System.err.println("Failed to reset output stream cache: " + e.getMessage());
                    }
                    
                    output.writeObject(response);
                    output.flush();
                    
                    if (request.getType() == Request.RequestType.DISCONNECT) {
                        break;
                    }
                }
            } catch (EOFException e) {
                System.out.println("Client disconnected: " + currentClient);
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Client handler error: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    System.err.println("Error closing socket: " + e.getMessage());
                }
            }
        }
        
        private Response processRequest(Request request) {
            switch (request.getType()) {
                case REGISTER:
                    return registerClient(request);
                case UPDATE_SCHEDULE:
                    return updateSchedule(request);
                case REQUEST_MEETING:
                    return requestMeeting(request);
                case CONFIRM_MEETING:
                    return confirmMeeting(request);
                case REJECT_MEETING:
                    return rejectMeeting(request);
                case GET_MEETINGS:
                    return getMeetings(request);
                case GET_CLIENTS:
                    return getClients(request);
                default:
                    return new Response(Response.Status.ERROR, "Unknown request type");
            }
        }
        
        private Response registerClient(Request request) {
            String clientName = request.getClientName();
            if (!clients.containsKey(clientName)) {
                clients.put(clientName, new ClientData(clientName));
                System.out.println("New client registered: " + clientName);
            }
            return new Response(Response.Status.SUCCESS, "Client registered successfully");
        }
        
        private Response updateSchedule(Request request) {
            String clientName = request.getClientName();
            ClientData clientData = clients.get(clientName);
            
            if (clientData != null) {
                if (request.getFreeTimeSlots() != null && !request.getFreeTimeSlots().isEmpty()) {
                    clientData.clearFreeTimeSlots();
                    List<String> errors = new ArrayList<>();
                    for (TimeSlot slot : request.getFreeTimeSlots()) {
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
        
        private Response confirmMeeting(Request request) {
            String meetingId = request.getMeetingId();
            String clientName = request.getClientName();
            
            System.out.println("DEBUG: Client " + clientName + " confirming meeting " + meetingId);
 
            Meeting meeting = allMeetings.get(meetingId);
            
            if (meeting != null) {
                System.out.println("DEBUG: Found meeting, current status: " + meeting.getStatus());
                System.out.println("DEBUG: Meeting client1: " + meeting.getClient1() + ", client2: " + meeting.getClient2());

                if (!meeting.getClient2().equals(clientName)) {
                    System.out.println("DEBUG: Client " + clientName + " is not client2 (" + meeting.getClient2() + ")");
                    return new Response(Response.Status.ERROR, 
                        "Only " + meeting.getClient2() + " can confirm this meeting");
                }

                if (meeting.getStatus() != Meeting.MeetingStatus.PENDING) {
                    System.out.println("DEBUG: Meeting already has status: " + meeting.getStatus());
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
                    System.out.println("DEBUG: Client2 data not found");
                    return new Response(Response.Status.ERROR, "Client not found");
                }
                
                boolean isAvailable = false;
                for (TimeSlot freeSlot : client2Data.getFreeTimeSlots()) {
                    if (freeSlot.getDayOfWeek() == meeting.getDayOfWeek() && 
                        freeSlot.overlapsWith(meetingTimeSlot)) {
                        isAvailable = true;
                        System.out.println("DEBUG: Client2 has free slot: " + freeSlot);
                        break;
                    }
                }
                
                if (!isAvailable) {
                    System.out.println("DEBUG: Client2 is not available at meeting time");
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
                            System.out.println("DEBUG: Conflict with meeting: " + otherMeeting);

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
                        System.out.println("DEBUG: Client1 is no longer available");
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
                                System.out.println("DEBUG: Client1 has conflict with meeting: " + otherMeeting);
                                meeting.setStatus(Meeting.MeetingStatus.REJECTED);
                                return new Response(Response.Status.ERROR, 
                                    "Cannot confirm meeting - " + meeting.getClient1() + 
                                    " has time conflict with another confirmed meeting");
                            }
                        }
                    }
                }

                System.out.println("DEBUG: All checks passed, confirming meeting");

                meeting.setStatus(Meeting.MeetingStatus.CONFIRMED);
                System.out.println("DEBUG: Meeting status changed to: " + meeting.getStatus());
                allMeetings.put(meeting.getId(), meeting);

             
                ClientData c1 = clients.get(meeting.getClient1());
                ClientData c2 = clients.get(meeting.getClient2());
                if (c1 != null && !c1.getMeetings().contains(meeting)) c1.getMeetings().add(meeting);
                if (c2 != null && !c2.getMeetings().contains(meeting)) c2.getMeetings().add(meeting);

                Response resp = new Response(Response.Status.SUCCESS, "Meeting confirmed successfully");
                resp.setMeeting(meeting);
                return resp;
            }
            
            System.out.println("DEBUG: Meeting not found: " + meetingId);
            return new Response(Response.Status.ERROR, "Meeting not found");
        }
        
        private Response rejectMeeting(Request request) {
            String meetingId = request.getMeetingId();
            String client = request.getClientName();

            Meeting meeting = allMeetings.get(meetingId);

            if (meeting == null) {
                return new Response(Response.Status.ERROR, "Meeting not found");
            }

            if (!meeting.getClient2().equals(client)) {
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
        
        private Response getMeetings(Request request) {
            String clientName = request.getClientName();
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
        
        private Response requestMeeting(Request request) {
            String client1 = request.getClientName();
            String client2 = request.getTargetClient();
            TimeSlot proposedTime = request.getProposedTime();
            
            if (client1.equals(client2)) {
                return new Response(Response.Status.ERROR, "Cannot request meeting with yourself");
            }
            
            if (!clients.containsKey(client2)) {
                return new Response(Response.Status.ERROR, "Target client not found");
            }
            
            ClientData client1Data = clients.get(client1);
            ClientData client2Data = clients.get(client2);

            boolean client1Free = isTimeSlotFreeForMeeting(client1Data, proposedTime, null);
            boolean client2Free = isTimeSlotFreeForMeeting(client2Data, proposedTime, null);
            
            if (!client1Free || !client2Free) {
                return new Response(Response.Status.ERROR, "One or both clients are not available at proposed time");
            }
            
            Meeting meeting = new Meeting(client1, client2, 
                proposedTime.getDayOfWeek(), 
                proposedTime.getStartTime(), 
                proposedTime.getEndTime());

            allMeetings.put(meeting.getId(), meeting);
            
            if (client1Data != null) client1Data.getMeetings().add(meeting);
            if (client2Data != null) client2Data.getMeetings().add(meeting);
            
            Response response = new Response(Response.Status.PENDING_CONFIRMATION, 
                "Meeting created, waiting for confirmation from " + client2);
            response.setMeeting(meeting);
            return response;
        }
        
        private boolean isTimeSlotFreeForMeeting(ClientData clientData, TimeSlot timeSlot, String excludeMeetingId) {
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
        
        private Response getClients(Request request) {
            String currentClient = request.getClientName();
            List<String> clientNames = new ArrayList<>();
            
            for (String client : clients.keySet()) {
                if (!client.equals(currentClient)) {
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
    }
    
    public static void main(String[] args) {
        MeetingServer server = new MeetingServer();
        server.start();
    }
}