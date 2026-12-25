package tsk8;
import java.io.*;
import java.net.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

public class MeetingClient {
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private String clientName;
    private String serverHost;
    private Scanner scanner;
    private List<TimeSlot> currentFreeSlots;
    
    public MeetingClient(String serverHost, String clientName) {
        this.serverHost = serverHost;
        this.clientName = clientName;
        this.scanner = new Scanner(System.in);
        this.currentFreeSlots = new ArrayList<>();
    }
    
    public boolean connectToServer(int port) {
        try {
            System.out.println("Connecting to " + serverHost + ":" + port + "...");
            socket = new Socket(serverHost, port);
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());
            
            Request registerRequest = new Request(Request.RequestType.REGISTER, clientName);
            output.writeObject(registerRequest);
            Response response = (Response) input.readObject();
            
            return response.getStatus() == Response.Status.SUCCESS;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Connection error: " + e.getMessage());
            return false;
        }
    }
    
    public void start() {
        if (!connectToServer(12345)) {
            System.out.println("Failed to connect to server");
            return;
        }
        
        System.out.println("Connected to meeting server at " + serverHost + " as: " + clientName);
        
        while (true) {
            showMenu();
            int choice = getIntInput("Choose option: ");
            
            switch (choice) {
                case 1:
                    updateSchedule();
                    break;
                case 2:
                    requestMeeting();
                    break;
                case 3:
                    confirmMeeting();
                    break;
                case 4:
                    viewMyMeetings();
                    break;
                case 5:
                    viewAllClients();
                    break;
                case 6:
                    disconnect();
                    return;
                default:
                    System.out.println("Invalid option");
            }
        }
    }
    
    private void showMenu() {
        System.out.println("\n--- Meeting Scheduler ---");
        System.out.println("1. Update my schedule");
        System.out.println("2. Request meeting");
        System.out.println("3. Confirm meeting");
        System.out.println("4. View my meetings");
        System.out.println("5. View all clients");
        System.out.println("6. Exit");
    }
    
    private void updateSchedule() {
        try {
            System.out.println("\n--- Current Free Time Slots ---");
            if (currentFreeSlots.isEmpty()) {
                System.out.println("No free time slots set yet.");
            } else {
                Map<DayOfWeek, List<TimeSlot>> slotsByDay = new TreeMap<>();
                for (TimeSlot slot : currentFreeSlots) {
                    slotsByDay.computeIfAbsent(slot.getDayOfWeek(), k -> new ArrayList<>()).add(slot);
                }
                
                for (Map.Entry<DayOfWeek, List<TimeSlot>> entry : slotsByDay.entrySet()) {
                    System.out.println(entry.getKey() + ":");
                    for (TimeSlot slot : entry.getValue()) {
                        System.out.println("  " + slot.getStartTime() + " - " + slot.getEndTime());
                    }
                }
            }
            
            System.out.println("\n--- Add New Time Slots ---");
            System.out.println("Format: DAY START_TIME END_TIME (e.g., MONDAY 09:00 11:00)");
            System.out.println("Available days: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY");
            System.out.println("IMPORTANT: Use 24-hour format (06:00, 09:30, 14:00)");
            System.out.println("Enter 'clear' to remove all slots");
            System.out.println("Enter 'done' when finished");
            
            List<TimeSlot> newSlots = new ArrayList<>(currentFreeSlots);
            boolean cleared = false;
            
            while (true) {
                System.out.print("\nEnter slot (or 'done'): ");
                String inputStr = scanner.nextLine().trim();
                
                if (inputStr.equalsIgnoreCase("done")) {
                    break;
                }
                
                if (inputStr.equalsIgnoreCase("clear")) {
                    newSlots.clear();
                    cleared = true;
                    System.out.println("All time slots cleared.");
                    continue;
                }
                
                try {
                    String[] parts = inputStr.split(" ");
                    if (parts.length != 3) {
                        System.out.println("Invalid format. Use: DAY START END");
                        continue;
                    }
                    
                    DayOfWeek day = DayOfWeek.valueOf(parts[0].toUpperCase());

                    String startTimeStr = formatTimeString(parts[1]);
                    String endTimeStr = formatTimeString(parts[2]);
                    
                    LocalTime start = LocalTime.parse(startTimeStr);
                    LocalTime end = LocalTime.parse(endTimeStr);
                    
                    if (start.isAfter(end) || start.equals(end)) {
                        System.out.println("Start time must be before end time");
                        continue;
                    }
                    
                    TimeSlot slot = new TimeSlot(day, start, end);

                    boolean overlaps = false;
                    for (TimeSlot existingSlot : newSlots) {
                        if (existingSlot.getDayOfWeek() == day && existingSlot.overlapsWith(slot)) {
                            System.out.println("Error: This slot overlaps with existing slot: " + existingSlot);
                            overlaps = true;
                            break;
                        }
                    }
                    
                    if (!overlaps) {
                        newSlots.add(slot);
                        System.out.println("Time slot added: " + slot);
                    }
                    
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                    System.out.println("Valid format: MONDAY 09:00 11:00 or MONDAY 09:30 17:45");
                }
            }

            if (!newSlots.equals(currentFreeSlots) || cleared) {
                Request request = new Request(Request.RequestType.UPDATE_SCHEDULE, clientName);
                request.setFreeTimeSlots(newSlots);
                
                output.writeObject(request);
                Response response = (Response) input.readObject();
                System.out.println("\nServer: " + response.getMessage());
                
                if (response.getStatus() == Response.Status.SUCCESS) {
                    currentFreeSlots = newSlots;
                }
            } else {
                System.out.println("No changes made to schedule.");
            }
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error updating schedule: " + e.getMessage());
        }
    }
    
    private void requestMeeting() {
        try {
            viewAllClients();
            
            System.out.print("\nEnter client name to meet with: ");
            String targetClient = scanner.nextLine();
            
            if (targetClient.equalsIgnoreCase(clientName)) {
                System.out.println("Error: Cannot request meeting with yourself");
                return;
            }
            
            System.out.println("\nEnter meeting details:");
            System.out.print("Day of week (e.g., MONDAY): ");
            DayOfWeek day = DayOfWeek.valueOf(scanner.nextLine().toUpperCase());
            
            System.out.print("Start time (HH:MM, e.g., 09:00 or 14:30): ");
            String startStr = scanner.nextLine();
            startStr = formatTimeString(startStr);
            LocalTime start = LocalTime.parse(startStr);
            
            System.out.print("End time (HH:MM, e.g., 10:00 or 15:30): ");
            String endStr = scanner.nextLine();
            endStr = formatTimeString(endStr);
            LocalTime end = LocalTime.parse(endStr);
            
            if (start.isAfter(end) || start.equals(end)) {
                System.out.println("Error: Start time must be before end time");
                return;
            }
            
            TimeSlot proposedTime = new TimeSlot(day, start, end);
            
            Request request = new Request(Request.RequestType.REQUEST_MEETING, clientName);
            request.setTargetClient(targetClient);
            request.setProposedTime(proposedTime);
            
            output.writeObject(request);
            Response response = (Response) input.readObject();
            
            System.out.println("\nServer: " + response.getMessage());
            if (response.getMeeting() != null) {
                System.out.println("Meeting ID: " + response.getMeeting().getId());
            }
            
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid input: " + e.getMessage());
            System.err.println("Use format like: MONDAY 09:00 10:00");
        } catch (Exception e) {
            System.err.println("Error requesting meeting: " + e.getMessage());
        }
    }
    
    private void confirmMeeting() {
        try {
            System.out.println("\n--- Pending Meetings to Confirm ---");
            
            Request getMeetingsRequest = new Request(Request.RequestType.GET_MEETINGS, clientName);
            output.writeObject(getMeetingsRequest);
            Response meetingsResponse = (Response) input.readObject();
            
            List<Meeting> pendingMeetings = new ArrayList<>();
            if (meetingsResponse.getMeetings() != null) {
                for (Meeting meeting : meetingsResponse.getMeetings()) {
                    if (meeting.getStatus() == Meeting.MeetingStatus.PENDING && 
                        meeting.getClient2().equals(clientName)) {
                        pendingMeetings.add(meeting);
                    }
                }
            }
            
            if (pendingMeetings.isEmpty()) {
                System.out.println("No pending meetings to confirm.");
                return;
            }

            System.out.println("Select meeting to confirm:");
            for (int i = 0; i < pendingMeetings.size(); i++) {
                Meeting meeting = pendingMeetings.get(i);
                System.out.println((i + 1) + ". " + meeting);
            }
            
            System.out.print("\nEnter meeting number (or 0 to cancel): ");
            int choice = getIntInput("");
            
            if (choice == 0) {
                System.out.print("Enter meeting number to reject: ");
                int rejectChoice = getIntInput("");

                if (rejectChoice <= 0 || rejectChoice > pendingMeetings.size()) {
                    System.out.println("Cancelled.");
                    return;
                }

                Meeting rejected = pendingMeetings.get(rejectChoice - 1);

                Request rejectReq = new Request(Request.RequestType.REJECT_MEETING, clientName);
                rejectReq.setMeetingId(rejected.getId());

                output.writeObject(rejectReq);
                Response rejectResp = (Response) input.readObject();

                System.out.println("\nServer: " + rejectResp.getMessage());
                return;
            }
            
            Meeting selectedMeeting = pendingMeetings.get(choice - 1);
            String meetingId = selectedMeeting.getId();
            
            System.out.println("Attempting to confirm meeting: " + selectedMeeting);
            
            Request request = new Request(Request.RequestType.CONFIRM_MEETING, clientName);
            request.setMeetingId(meetingId);
            
            output.writeObject(request);
            Response response = (Response) input.readObject();
            
            System.out.println("\nServer: " + response.getMessage());
            
            if (response.getStatus() == Response.Status.SUCCESS) {
                System.out.println("Meeting confirmed! Refreshing meetings list...");

                output.writeObject(getMeetingsRequest);
                Response updatedResponse = (Response) input.readObject();
                
                if (updatedResponse.getMeetings() != null) {
                    System.out.println("\nUpdated meetings list:");
                    for (Meeting meeting : updatedResponse.getMeetings()) {
                        System.out.println("  " + meeting);
                    }
                }
            } else {
                System.out.println("Failed to confirm meeting: " + response.getMessage());
            }
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error confirming meeting: " + e.getMessage());
        }
    }
    
    private void viewMyMeetings() {
        try {
            Request request = new Request(Request.RequestType.GET_MEETINGS, clientName);
            output.writeObject(request);
            Response response = (Response) input.readObject();
            
            if (response.getStatus() == Response.Status.SUCCESS && response.getMeetings() != null) {
                System.out.println("\n=== My Meetings ===");
                
                Map<Meeting.MeetingStatus, List<Meeting>> meetingsByStatus = new HashMap<>();
                
                for (Meeting meeting : response.getMeetings()) {
                    meetingsByStatus.computeIfAbsent(meeting.getStatus(), k -> new ArrayList<>()).add(meeting);
                }

                for (Meeting.MeetingStatus status : Meeting.MeetingStatus.values()) {
                    if (meetingsByStatus.containsKey(status)) {
                        System.out.println("\n" + status + " meetings:");
                        for (Meeting meeting : meetingsByStatus.get(status)) {
                            System.out.println("  " + meeting);
                        }
                    }
                }
            } else {
                System.out.println("Server: " + response.getMessage());
            }
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error retrieving meetings: " + e.getMessage());
        }
    }
    
    private void viewAllClients() {
        try {
            Request request = new Request(Request.RequestType.GET_CLIENTS, clientName);
            output.writeObject(request);
            Response response = (Response) input.readObject();
            
            if (response.getStatus() == Response.Status.SUCCESS && response.getClients() != null) {
                System.out.println("\n=== Available Clients ===");
                System.out.println("(Your name: " + clientName + " is not shown)");
                
                if (response.getClients().isEmpty()) {
                    System.out.println("No other clients available.");
                } else {
                    for (String client : response.getClients()) {
                        System.out.println("- " + client);
                    }
                }
            }
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error retrieving clients: " + e.getMessage());
        }
    }
    
    private void disconnect() {
        try {
            Request request = new Request(Request.RequestType.DISCONNECT, clientName);
            output.writeObject(request);
            socket.close();
            System.out.println("Disconnected from server");
        } catch (IOException e) {
            System.err.println("Error disconnecting: " + e.getMessage());
        }
    }
    
    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number");
            }
        }
    }
    
    private String formatTimeString(String timeStr) {
        timeStr = timeStr.trim();

        if (timeStr.length() == 4 && timeStr.charAt(1) == ':') {
            return "0" + timeStr;
        }
        
        return timeStr;
    }
    
    public static void main(String[] args) {
        String serverHost = "localhost";
        String clientName;
        
        if (args.length == 1) {
            clientName = args[0];
        } else if (args.length == 2) {
            serverHost = args[0];
            clientName = args[1];
        } else {
            System.out.println("Usage: java MeetingClient [serverHost] <clientName>");
            System.out.println("Examples:");
            System.out.println("  java MeetingClient Alice                    (connects to localhost)");
            System.out.println("  java MeetingClient 192.168.1.100 Alice      (connects to specific IP)");
            System.out.println("  java MeetingClient server-hostname Alice    (connects to hostname)");
            return;
        }
        
        MeetingClient client = new MeetingClient(serverHost, clientName);
        client.start();
    }
}
