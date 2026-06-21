package boundary;

import adt.ArrayList;
import adt.DoublyLinkedList;
import entity.Event;
import entity.Volunteer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import utility.MessageUI;

public class EventMaintenanceUI {

    private Scanner scanner = new Scanner(System.in);
    private MessageUI messageUI = new MessageUI(); // display UI message
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // Date format
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm"); // Time format

    public Scanner getScanner() {
        return scanner;
    }

    public void displayEventMenu() {
        System.out.println("=======================");
        System.out.println("Event Management System");
        System.out.println("=======================");
        System.out.println("1. Add Event");
        System.out.println("2. Remove Event");
        System.out.println("3. Amend Event Details");
        System.out.println("4. Search Event");
        System.out.println("5. List All Events");
        System.out.println("6. Remove an Event from a Volunteer");
        System.out.println("7. List All Events for a Volunteer");
        System.out.println("8. Generate Summary Reports");
        System.out.println("9. Exit");
    }

    public int getMenuChoice() {
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        return choice;
    }

    public String getEventId() {
        return getUserInput("Enter Event ID (or 'X' to exit): ", "Error: Event ID cannot be blank.");
    }

    public Event gatherEventDetails() {
        String id = getUserInput("Enter Event ID (or 'X' to exit): ", "Error: Event ID cannot be blank.");
        if (id == null) {
            return null;
        }

        String name = getUserInput("Enter Event Name (or 'X' to exit): ", "Error: Event Name cannot be blank.");
        if (name == null) {
            return null;
        }

        Date dateObj = getDateInput("Enter Event Date (YYYY-MM-DD, or 'X' to exit): ");
        if (dateObj == null) {
            return null;
        }

        String date = dateFormat.format(dateObj);

        String time = getTimeInput("Enter Event Time (HH:MM, or 'X' to exit): ");
        if (time == null) {
            return null;
        }

        String location = getUserInput("Enter Location (or 'X' to exit): ", "Error: Location cannot be blank.");
        if (location == null) {
            return null;
        }

        String description = getUserInput("Enter Event Description (or 'X' to exit): ", "Error: Description cannot be blank.");
        if (description == null) {
            return null;
        }

        return new Event(id, name, date, time, location, description);
    }

    private String getUserInput(String prompt, String errorMessage) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("X")) {
                return null;
            }
            if (!input.isBlank()) {
                return input;
            }
            messageUI.displayInvalidMessage(errorMessage);
        }
    }

    private Date getDateInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("X")) {
                return null;
            }
            try {
                return dateFormat.parse(input);
            } catch (ParseException e) {
                messageUI.displayInvalidMessage("Error: Invalid Date Format. Use YYYY-MM-DD.");
            }
        }
    }

    private String getTimeInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("X")) {
                return null;
            }
            try {
                timeFormat.parse(input);
                return input;
            } catch (ParseException e) {
                messageUI.displayInvalidMessage("Error: Invalid Time Format. Use HH:MM.");
            }
        }
    }

    public String getVolunteerId() {
        return getUserInput("Enter Volunteer ID(or 'X' to exit): ", "Error: Volunteer ID cannot be blank.");
    }

    public boolean getConfirmation(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("Y")) {
                return true;
            } else if (input.equals("N")) {
                return false;
            } else {
                messageUI.displayInvalidMessage("Error: Please enter 'Y' for Yes or 'N' for No.");
            }
        }
    }

    public void displayEventDetails(ArrayList<Event> events, String title) {
        if (events.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("=========================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Events: " + events.sizeOf());
            System.out.println("=========================================================================================================================================");

            System.out.printf("%-15s %-15s%n",
                    "Event ID", "Name");

            System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");

            for (int i = 1; i <= events.sizeOf(); i++) {
                Event event = events.getEntry(i);

                System.out.printf("%-15s %-15s%n",
                        event.getEventId(),
                        event.getEventName());
            }

            System.out.println("=========================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No events available to display.");
        }
    }

    public void displayEventDetails(Event event) {
        if (event != null) {
            System.out.println("==================================");
            System.out.println("Event Details:");
            System.out.println("ID: " + event.getEventId());
            System.out.println("Name: " + event.getEventName());
            System.out.println("Date: " + event.getEventDate());
            System.out.println("Time: " + event.getEventTime());
            System.out.println("Location: " + event.getLocation());
            System.out.println("Description: " + event.getDescription());
            System.out.println("==================================");
        } else {
            messageUI.displayInvalidMessage("Event not found.");
        }
    }

    private Event findEventById(List<Event> events, String eventId) {
        for (Event event : events) {
            if (event.getEventId().equals(eventId)) {
                return event;
            }
        }
        return null;
    }

    public String getUpdateChoice() {
        System.out.println("Which detail would you like to amend?");
        System.out.println("1. Name");
        System.out.println("2. Date");
        System.out.println("3. Time");
        System.out.println("4. Location");
        System.out.println("5. Description");
        System.out.println("6. Exit");
        System.out.print("Enter your choice (1-6): ");
        return scanner.nextLine().trim();
    }

    public String getUpdatedValue(String field) {
        System.out.print("Enter new " + field + ": ");
        return scanner.nextLine().trim();
    }

    public void displayVolunteersForEvent(DoublyLinkedList<String> volunteersForEvent) {
        if (volunteersForEvent.sizeOf() > 0) {
            System.out.println("==================================");
            System.out.println("Volunteers for Event:");
            System.out.println("==================================");
            System.out.printf("%-15s %-15s %-20s %-10s%n",
                    "Volunteer ID", "Name", "Date", "Time");

            System.out.println("------------------------------------------------------------");

            for (int i = 0; i < volunteersForEvent.sizeOf(); i++) {
                String registration = volunteersForEvent.get(i);
                String[] details = registration.split("#");
                String volunteerId = details[0];
                String volunteerName = details[1];
                String eventId = details[2];
                String eventDate = details[3];
                String eventTime = details[4];

                System.out.printf("%-15s %-15s %-10s %-20s%n",
                        volunteerId,
                        volunteerName,
                        eventDate,
                        eventTime);
            }

            System.out.println("==================================");
        } else {
            messageUI.displayInvalidMessage("No volunteers found for the specified event.");
        }
    }

    public void displayEventsForVolunteer(ArrayList<Event> events) {
        if (events != null && !events.isEmpty()) {
            System.out.println("==================================");
            System.out.println("Events for Volunteer:");
            for (Event event : events) {
                System.out.println("ID: " + event.getEventId());
                System.out.println("Name: " + event.getEventName());
                System.out.println("Date: " + event.getEventDate());
                System.out.println("Time: " + event.getEventTime());
                System.out.println("Location: " + event.getLocation());
                System.out.println("Description: " + event.getDescription());
                System.out.println("----------------------------------");
            }
            System.out.println("==================================");
        } else {
            messageUI.displayInvalidMessage("No events found for the volunteer.");
        }
    }

    public void displayAllVolunteers(ArrayList<Volunteer> volunteers) {

        if (volunteers != null && !volunteers.isEmpty()) {
            System.out.printf("%-15s %-20s %-10s %-15s %-20s%n", "Volunteer ID", "Name", "Age", "Type", "Contact");
            System.out.println("---------------------------------------------------------------------------------------");

            for (Volunteer volunteer : volunteers) {
                System.out.printf("%-15s %-20s %-10s %-15s %-20s%n",
                        volunteer.getVolunteerID(),
                        volunteer.getVolunteerName(),
                        volunteer.getVolunteerAge(),
                        volunteer.getVolunteerType(),
                        volunteer.getVolunteerContact());
            }
        } else {
            System.out.println("No volunteers available.");
        }
    }

    public void displayEventReport(ArrayList<Event> events, String title) {
        if (events.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("=========================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Events: " + events.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("=========================================================================================================================================");

            System.out.printf("%-15s %-15s %-12s %-20s %-30s %-20s%n",
                    "Event ID", "Name", "Date", "Time", "Location", "Description");

            System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");

            for (int i = 1; i <= events.sizeOf(); i++) {
                Event event = events.getEntry(i);

                System.out.printf("%-15s %-15s %-12s %-20s %-30s %-20s%n",
                        event.getEventId(),
                        event.getEventName(),
                        event.getEventDate(),
                        event.getEventTime(),
                        event.getLocation(),
                        event.getDescription());
            }

            System.out.println("=========================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No events available to display.");
        }
    }

    public void displayVolunteerJoinedEventReport(ArrayList<String> volunteerEvents, String title) {
        if (!volunteerEvents.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("=========================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Volunteers: " + volunteerEvents.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("=========================================================================================================================================");

            System.out.printf("%-15s %-20s %-15s %-12s %-10s%n",
                    "Volunteer ID", "Volunteer Name", "Event ID", "Event Date", "Event Time");

            System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");

            for (String eventEntry : volunteerEvents) {
                String[] parts = eventEntry.split("#");

                if (parts.length == 5) {
                    System.out.printf("%-15s %-20s %-15s %-12s %-10s%n",
                            parts[0], // Volunteer ID
                            parts[1], // Volunteer Name
                            parts[2], // Event ID
                            parts[3], // Event Date
                            parts[4]); // Event Time
                }
            }

            System.out.println("=========================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No volunteer-event data available to display.");
        }
    }

    public String getReportChoice() {
        System.out.println("Which report would you like to generate?");
        System.out.println("1. Total Event");
        System.out.println("2. Total Volunteer Joined Event");
        System.out.println("3. Exit");
        System.out.print("Enter your choice (1-3): ");
        return scanner.nextLine().trim();
    }
}
