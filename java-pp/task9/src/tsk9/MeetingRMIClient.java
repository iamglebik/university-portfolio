package tsk9;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MeetingRMIClient {
    
    private MeetingService meetingService;
    private String clientName;
    private Scanner scanner;
    
    public MeetingRMIClient(String serverHost, String clientName) {
        this.clientName = clientName;
        this.scanner = new Scanner(System.in);
    }
    
    public boolean connectToServer(String serverHost) {
        try {
            System.out.println("Connecting to RMI server at " + serverHost + "...");
            Registry registry = LocateRegistry.getRegistry(serverHost, 1099);
            meetingService = (MeetingService) registry.lookup("MeetingService");
            
            Response response = meetingService.registerClient(clientName);
            System.out.println("Server: " + response.getMessage());
            return response.getStatus() == Response.Status.SUCCESS;
            
        } catch (RemoteException | NotBoundException e) {
            System.err.println("Connection error: " + e.getMessage());
            return false;
        }
    }
    
    public void start() {
        String serverHost = "localhost";
        
        if (!connectToServer(serverHost)) {
            System.out.println("Failed to connect to server");
            return;
        }
        
        System.out.println("Connected to meeting RMI server as: " + clientName);
        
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
                    System.out.println("Goodbye!");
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
            System.out.println("\n--- Add New Time Slots ---");
            System.out.println("Format: DAY START_TIME END_TIME (e.g., MONDAY 09:00 11:00)");
            System.out.println("Enter 'done' when finished");
            
            List<TimeSlot> newSlots = new ArrayList<>();
            
            while (true) {
                System.out.print("\nEnter slot (or 'done'): ");
                String inputStr = scanner.nextLine().trim();
                
                if (inputStr.equalsIgnoreCase("done")) {
                    break;
                }
                
                try {
                    String[] parts = inputStr.split(" ");
                    if (parts.length != 3) {
                        System.out.println("Invalid format. Use: DAY START END");
                        continue;
                    }
                    
                    DayOfWeek day = DayOfWeek.valueOf(parts[0].toUpperCase());
                    LocalTime start = LocalTime.parse(parts[1]);
                    LocalTime end = LocalTime.parse(parts[2]);
                    
                    if (start.isAfter(end) || start.equals(end)) {
                        System.out.println("Start time must be before end time");
                        continue;
                    }
                    
                    TimeSlot slot = new TimeSlot(day, start, end);
                    newSlots.add(slot);
                    System.out.println("Time slot added: " + slot);
                    
                } catch (Exception e) {
                    System.out.println("Error: Invalid format. Use: MONDAY 09:00 11:00");
                }
            }

            if (!newSlots.isEmpty()) {
                Response response = meetingService.updateSchedule(clientName, newSlots);
                System.out.println("\nServer: " + response.getMessage());
            } else {
                System.out.println("No time slots added.");
            }
            
        } catch (RemoteException e) {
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
            
            System.out.print("Start time (HH:MM, e.g., 09:00): ");
            LocalTime start = LocalTime.parse(scanner.nextLine());
            
            System.out.print("End time (HH:MM, e.g., 10:00): ");
            LocalTime end = LocalTime.parse(scanner.nextLine());
            
            if (start.isAfter(end) || start.equals(end)) {
                System.out.println("Error: Start time must be before end time");
                return;
            }
            
            Response response = meetingService.requestMeeting(clientName, targetClient, day, start, end);
            
            System.out.println("\nServer: " + response.getMessage());
            if (response.getMeeting() != null) {
                System.out.println("Meeting ID: " + response.getMeeting().getId());
            }
            
        } catch (Exception e) {
            System.err.println("Error requesting meeting: " + e.getMessage());
        }
    }
    
    private void confirmMeeting() {
        try {
            System.out.println("\n--- Pending Meetings to Confirm ---");
            
            Response meetingsResponse = meetingService.getMeetings(clientName);
            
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
            
            System.out.print("\nEnter meeting number: ");
            int choice = getIntInput("");
            
            if (choice <= 0 || choice > pendingMeetings.size()) {
                System.out.println("Cancelled.");
                return;
            }
            
            Meeting selectedMeeting = pendingMeetings.get(choice - 1);
            String meetingId = selectedMeeting.getId();
            
            System.out.println("Confirming meeting: " + selectedMeeting);
            
            Response response = meetingService.confirmMeeting(clientName, meetingId);
            
            System.out.println("\nServer: " + response.getMessage());
            
        } catch (RemoteException e) {
            System.err.println("Error confirming meeting: " + e.getMessage());
        }
    }
    
    private void viewMyMeetings() {
        try {
            Response response = meetingService.getMeetings(clientName);
            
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
            
        } catch (RemoteException e) {
            System.err.println("Error retrieving meetings: " + e.getMessage());
        }
    }
    
    private void viewAllClients() {
        try {
            Response response = meetingService.getClients(clientName);
            
            if (response.getStatus() == Response.Status.SUCCESS && response.getClients() != null) {
                System.out.println("\n=== Available Clients ===");
                
                if (response.getClients().isEmpty()) {
                    System.out.println("No other clients available.");
                } else {
                    for (String client : response.getClients()) {
                        System.out.println("- " + client);
                    }
                }
            }
            
        } catch (RemoteException e) {
            System.err.println("Error retrieving clients: " + e.getMessage());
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
    
    public static void main(String[] args) {
        String clientName;
        
        if (args.length == 1) {
            clientName = args[0];
        } else {
            System.out.println("Usage: java MeetingRMIClient <clientName>");
            System.out.println("Example: java MeetingRMIClient Alice");
            return;
        }
        
        MeetingRMIClient client = new MeetingRMIClient("localhost", clientName);
        client.start();
    }
}