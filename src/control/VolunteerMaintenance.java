/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package control;

import adt.ArrayList;
import adt.ArrayStack;
import adt.DoublyLinkedList;
import boundary.EventMaintenanceUI;
import boundary.VolunteerMaintenanceUI;
import dao.Dao;
import entity.Event;
import entity.Volunteer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.InputMismatchException;
import utility.Command;
import utility.MessageUI;

/**
 *
 * @author howen
 */
public class VolunteerMaintenance {

    private static final String FILE_NAME = "src\\dao\\volunteer.txt";
    private Dao dao = new Dao();
    private MessageUI messageUI = new MessageUI();//display UI message
    private VolunteerMaintenanceUI volunteerUI = new VolunteerMaintenanceUI();
    private Command command = new Command();
    private EventMaintenance eventMaintenance = new EventMaintenance();
    private static final String EVENT_FILE_NAME = "src\\dao\\event.txt";
    private static final String EVENT_REGISTER_FILE_NAME = "src\\dao\\eventRegister.txt";
    private EventMaintenanceUI eventMaintenanceUI = new EventMaintenanceUI();

    public void runVolunteerMaintainence() {

        int choice = 0;

        while (true) {
            try {
                messageUI.clearScreen();
                volunteerUI.displayVolunteerMenu();
                choice = volunteerUI.getMenuChoice();
                switch (choice) {
                    case 1:
                        addVolunteer();
                        break;
                    case 2:
                        removeVolunteer();
                        break;
                    case 3:
                        updateVolunteerDetails();
                        break;
                    case 4:
                        searchVolunteer();
                        break;
                    case 5:
                        assignVolunteerToEvent();
                        break;
                    case 6:
                        searhEventUnderVolunteer();
                        break;
                    case 7:
                        listAllVolunteers();
                        break;
                    case 8:
                        filterVolunteers();
                        break;
                    case 9:
                        generateSummaryReports();
                        break;
                    case 10:
                        messageUI.displayExitMessage();
                        command.pressEnterToContinue();
                        return;
                    default:
                        messageUI.displayInvalidChoiceMessage();
                        command.pressEnterToContinue();
                }
            } catch (InputMismatchException e) {
                messageUI.displayInvalidChoiceIntegerMessage();
                command.pressEnterToContinue();
                volunteerUI.getScanner().nextLine();
            }
        }
    }

    public void addVolunteer() {
        try {
            String id = generateVolunteerId();
            System.out.println("Volunteer ID : " + id);
            Volunteer volunteer = volunteerUI.getVolunteerDetails();
            if (volunteer != null) {

                volunteer.setVolunteerID(id);

                if (volunteer == null) {
                    throw new IllegalArgumentException("Volunteer cannot be null");
                }

                DoublyLinkedList<Volunteer> volunteers = readVolunteersFromFileAsDLL();

                volunteers.add(volunteer);

                dao.saveToFile(volunteers, FILE_NAME);

                messageUI.displayValidMessage("Volunteer added successfully with ID: " + id);
                command.pressEnterToContinue();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error adding Volunteer: " + e.getMessage());
        }
    }

    public String generateVolunteerId() {
        String lastId = getLastVolunteerId();
        if (lastId == null) {
            return "1";
        } else {
            int newId = Integer.parseInt(lastId) + 1;
            return String.valueOf(newId);
        }
    }

    public String getLastVolunteerId() {

        DoublyLinkedList<Volunteer> volunteers = dao.readTextFile(FILE_NAME, 1, parts -> {
            String volunteerId = parts[0];

            Volunteer volunteer = new Volunteer();
            volunteer.setVolunteerID(volunteerId);
            return volunteer;
        });

        if (volunteers.sizeOf() == 0) {
            return null;
        }

        int maxId = 0;

        for (int i = 0; i < volunteers.sizeOf(); i++) {
            Volunteer volunteer = volunteers.get(i);
            try {

                int currentId = Integer.parseInt(volunteer.getVolunteerID());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                System.out.println("Error parsing Volunteer ID: " + volunteer.getVolunteerID());
            }
        }

        return String.valueOf(maxId);
    }

    public void removeVolunteer() {
        String volunteerID = volunteerUI.getVolunteerID();
        if (volunteerID == null) {
            messageUI.displayInvalidMessage("Volunteer ID cannot be blank.");
            return;
        }

        try {
            DoublyLinkedList<Volunteer> volunteers = readVolunteersFromFileAsDLL();

            Volunteer volunteerToRemove = null;
            for (int i = 0; i < volunteers.sizeOf(); i++) {
                Volunteer volunteer = volunteers.get(i);
                if (volunteer.getVolunteerID().equals(volunteerID)) {
                    volunteerToRemove = volunteer;
                    volunteers.remove(i);
                    break;
                }
            }

            if (volunteerToRemove != null) {

                volunteerUI.displayVolunteerDetails(volunteerToRemove);

                boolean confirmed = volunteerUI.getConfirmation("Are you sure you want to delete this volunteer? (Y/N): ");

                if (confirmed) {
                    dao.saveToFile(volunteers, FILE_NAME);
                    messageUI.displayValidMessage("Volunteer removed successfully.");
                    command.pressEnterToContinue();

                } else {
                    volunteers.add(volunteerToRemove);
                    messageUI.displayInvalidMessage("Volunteer removal cancelled.");
                    command.pressEnterToContinue();

                }
            } else {
                messageUI.displayInvalidMessage("Volunteer ID not found.");
                command.pressEnterToContinue();

            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error removing volunteer: " + e.getMessage());
            command.pressEnterToContinue();

        }
    }

    public void updateVolunteerDetails() {
        String volunteerID = volunteerUI.getVolunteerID();
        if (volunteerID == null) {
            messageUI.displayInvalidMessage("Volunteer ID cannot be blank.");
            return;
        }

        try {

            DoublyLinkedList<Volunteer> volunteers = readVolunteersFromFileAsDLL();

            Volunteer volunteerToUpdate = null;

            for (int i = 0; i < volunteers.sizeOf(); i++) {
                Volunteer volunteer = volunteers.get(i);
                if (volunteer.getVolunteerID().equals(volunteerID)) {
                    volunteerToUpdate = volunteer;
                    break;
                }
            }

            if (volunteerToUpdate != null) {
                volunteerUI.displayVolunteerDetails(volunteerToUpdate);

                String choice = volunteerUI.getUpdateChoice();
                switch (choice) {
                    case "1":
                        String newName = volunteerUI.getUpdatedValue("Name");
                        volunteerToUpdate.setVolunteerName(newName);
                        break;
                    case "2":
                        String newType = volunteerUI.getUpdatedValue("Type");
                        volunteerToUpdate.setVolunteerType(newType);
                        break;
                    case "3":
                        String newContact = volunteerUI.getUpdatedValue("Phone Number");
                        volunteerToUpdate.setVolunteerContact(newContact);
                        break;
                    case "4":
                        messageUI.displayValidMessage("Return back to Volunteer menu page...");
                        command.pressEnterToContinue();
                        return;
                    default:
                        messageUI.displayInvalidMessage("Invalid choice.");
                        command.pressEnterToContinue();
                        return;
                }

                dao.saveToFile(volunteers, FILE_NAME);
                messageUI.displayValidMessage("Volunteer details updated successfully.");
                System.out.println("\n\nUpdate Version");
                volunteerUI.displayVolunteerDetails(volunteerToUpdate);

                command.pressEnterToContinue();
            } else {
                messageUI.displayInvalidMessage("Volunteer ID not found.");
                command.pressEnterToContinue();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error updating Volunteer details: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void assignVolunteerToEvent() {
        try {
            // Load and display volunteers
            ArrayList<Volunteer> volunteers = dao.readTextFileAsArrayList(FILE_NAME, 5, this::parseVolunteerFromParts);
            if (volunteers.isEmpty()) {
                messageUI.displayInvalidMessage("No volunteers found in the system.");
                command.pressEnterToContinue();
                return;
            }
            volunteerUI.displayVolunteerReport(volunteers, "All Volunteers");

            // Capture and validate volunteer ID
            String volunteerId = eventMaintenanceUI.getVolunteerId().trim();
            if (volunteerId.isEmpty()) {
                messageUI.displayInvalidMessage("Volunteer ID cannot be blank.");
                return;
            }
            if (!volunteerExists(volunteers, volunteerId)) {
                messageUI.displayInvalidMessage("Volunteer ID does not exist.");
                command.pressEnterToContinue();
                return;
            }

            // Get volunteer name
            String volunteerName = getVolunteerName(volunteers, volunteerId);
            if (volunteerName == null) {
                messageUI.displayInvalidMessage("Volunteer name could not be retrieved.");
                command.pressEnterToContinue();
                return;
            }

            // Load and display events
            DoublyLinkedList<Event> events = readEventsFromFile();
            if (events.sizeOf() == 0) {
                messageUI.displayInvalidMessage("No events found.");
                return;
            }
            displayEvents();

            // Capture and validate event ID
            String eventID = eventMaintenanceUI.getEventId().trim();
            if (eventID.isEmpty()) {
                messageUI.displayInvalidMessage("Event ID cannot be blank.");
                return;
            }

            Event selectedEvent = getEventById(events, eventID);
            if (selectedEvent == null) {
                messageUI.displayInvalidMessage("Event ID does not exist.");
                command.pressEnterToContinue();
                return;
            }

            // Load existing registrations
            DoublyLinkedList<String> eventRegistrations = dao.readTextFile(EVENT_REGISTER_FILE_NAME, 5, parts -> String.join("#", parts));

            // Check if volunteer is already registered for this event
            boolean isAlreadyRegistered = isVolunteerAlreadyRegisteredForSameEvent(eventRegistrations, volunteerId, eventID);
            if (isAlreadyRegistered) {
                messageUI.displayInvalidMessage("Volunteer can only join the same event once.");
                return;
            }

            // Register volunteer to the event, including event date and time
            String registrationDetails = String.join("#",
                    volunteerId,
                    volunteerName,
                    eventID,
                    selectedEvent.getEventDate(), // Event Date in "yyyy-MM-dd" format
                    selectedEvent.getEventTime());  // Event Time

            // Add registration details to the list and save to file
            eventRegistrations.add(registrationDetails);
            dao.saveToFile(eventRegistrations, EVENT_REGISTER_FILE_NAME);

            // Confirm success to the user
            messageUI.displayValidMessage("Volunteer successfully assigned to the event.");
            command.pressEnterToContinue();

        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error assigning volunteer to event: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void searhEventUnderVolunteer() {
        try {

            ArrayList<Volunteer> volunteers = dao.readTextFileAsArrayList(FILE_NAME, 5, this::parseVolunteerFromParts);

            if (volunteers.isEmpty()) {
                messageUI.displayInvalidMessage("No volunteers found in the system.");
                command.pressEnterToContinue();
                return;
            }

            eventMaintenanceUI.displayAllVolunteers(volunteers);
            String volunteerId = eventMaintenanceUI.getVolunteerId();
            if (volunteerId == null || volunteerId.trim().isEmpty()) {
                messageUI.displayInvalidMessage("Volunteer ID cannot be blank.");
                return;
            }

            DoublyLinkedList<String> eventRegistrations = dao.readTextFile(EVENT_REGISTER_FILE_NAME, 3, parts -> String.join("#", parts));
            DoublyLinkedList<Event> eventsForVolunteer = new DoublyLinkedList<>();
            boolean hasEvents = false;

            for (int i = 0; i < eventRegistrations.sizeOf(); i++) {
                String[] regDetails = eventRegistrations.get(i).split("#");
                if (regDetails[0].equals(volunteerId)) { // Match volunteer ID
                    String eventId = regDetails[2];

                    DoublyLinkedList<String> allEvents = dao.readTextFile(EVENT_FILE_NAME, 6, parts -> String.join("#", parts));
                    for (int j = 0; j < allEvents.sizeOf(); j++) {
                        String[] eventParts = allEvents.get(j).split("#");
                        if (eventParts[0].equals(eventId)) {
                            eventsForVolunteer.add(parseEventFromParts(eventParts));
                            hasEvents = true;
                        }
                    }
                }
            }

            if (!hasEvents) {
                messageUI.displayInvalidMessage("No events found for the given volunteer ID.");
            } else {

                ArrayList<Event> eventsForVolunteerList = new ArrayList<>();

                for (int i = 0; i < eventsForVolunteer.sizeOf(); i++) {
                    eventsForVolunteerList.add(eventsForVolunteer.get(i));
                }
                eventMaintenanceUI.displayEventsForVolunteer(eventsForVolunteerList);
            }

            command.pressEnterToContinue();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error listing events for volunteer: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void searchVolunteer() {
        String volunteerId = volunteerUI.getVolunteerID();
        if (volunteerId == null || volunteerId.trim().isEmpty()) {
            messageUI.displayInvalidMessage("Volunteer ID cannot be blank.");
            command.pressEnterToContinue();
            return;
        }

        try {
            ArrayList<Volunteer> volunteers = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseVolunteerFromParts);

            Volunteer foundVolunteer = null;
            for (Volunteer volunteer : volunteers) {
                if (volunteer.getVolunteerID().equals(volunteerId)) {
                    foundVolunteer = volunteer;
                    break;
                }
            }

            if (foundVolunteer != null) {
                System.out.println("\n\nVolunteer Found: ");
                volunteerUI.displayVolunteerDetails(foundVolunteer);
            } else {
                messageUI.displayInvalidMessage("Volunteer ID not found.");
            }

            command.pressEnterToContinue();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error searching volunteer: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void listAllVolunteers() {
        ArrayList<Volunteer> volunteerList = readVolunteersFromFileAsArrayList();

        if (!volunteerList.isEmpty()) {
            // Initialize counters for each type of Volunteer
            int eventCount = 0;
            int virtualCount = 0;
            int microCount = 0;

            // Iterate through the Volunteer list and count each type
            for (Volunteer volunteer : volunteerList) {
                switch (volunteer.getVolunteerType().toUpperCase()) {
                    case "E":
                        eventCount++;
                        break;
                    case "V":
                        virtualCount++;
                        break;
                    case "M":
                        microCount++;
                        break;
                    default:
                        // Handle unknown volunteer types if necessary
                        System.out.println("Unknown volunteer type: " + volunteer.getVolunteerType());
                }
            }

            volunteerUI.displayVolunteerReport(volunteerList, "All Volunteers");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No volunteer found.");
            command.pressEnterToContinue();
        }
    }

    public void filterVolunteers() {

        String choice = volunteerUI.getFilterVolunteerChoice();

        switch (choice) {
            case "1":
                filterVolunteerByType();
                break;
            case "2":
                filterLast10Volunteers();
                break;
            case "3":
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
                filterVolunteers();  // Recursive call to prompt the user again
        }
    }

    private void filterVolunteerByType() {
        String type = volunteerUI.getUserInputWithRegex(
                "Enter volunteer Type (Event = E | Virtul = V | Micro = M, or 'X' to exit): ",
                "Error: Invalid Volunteer Type. Please enter 'E', 'V', or 'M'.",
                "[EVM]"
        );

        DoublyLinkedList<Volunteer> volunteerList = readVolunteersFromFileAsDLL();

        // Use where method to filter Volunteers by type
        DoublyLinkedList<Volunteer> filteredList = (DoublyLinkedList<Volunteer>) volunteerList.where(volunteer -> volunteer.getVolunteerType().equalsIgnoreCase(type));

        if (filteredList.sizeOf() > 0) {
            volunteerUI.displayVolunteerReport(filteredList, "Filter Volunteer Result");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No volunteers found with the specified type.");
            command.pressEnterToContinue();
        }
    }

    private void filterLast10Volunteers() {

        ArrayStack<Volunteer> volunteerStack = readVolunteersFromFileAsArrayStack();

        ArrayList<Volunteer> last10Volunteers = new ArrayList<>();

        while (!volunteerStack.isEmpty() && last10Volunteers.getNumberOfEntries() < 10) {
            last10Volunteers.add(volunteerStack.pop());
        }

        if (!last10Volunteers.isEmpty()) {
            volunteerUI.displayVolunteerReport(last10Volunteers, "Last 10 Volunteer Registration Records");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No Volunteers found.");
            command.pressEnterToContinue();
        }

    }

    private boolean eventExists(String eventId) {
        try {
            Event userInputEvent = new Event(eventId);
            ArrayList<Event> events = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseEventFromParts);
            for (Event event : events) {
                if (event.equals(userInputEvent)) {
                    return true;
                }
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error checking event existence: " + e.getMessage());
        }
        return false;
    }

    public void generateSummaryReports() {
        ArrayList<Volunteer> volunteerList = readVolunteersFromFileAsArrayList();

        if (!volunteerList.isEmpty()) {
            int eventCount = 0;
            int virtualCount = 0;
            int microCount = 0;

            for (Volunteer volunteer : volunteerList) {
                switch (volunteer.getVolunteerType().toUpperCase()) {
                    case "E":
                        eventCount++;
                        break;
                    case "V":
                        virtualCount++;
                        break;
                    case "M":
                        microCount++;
                        break;
                    default:
                        System.out.println("Unknown volunteer type: " + volunteer.getVolunteerType());
                }
            }

            volunteerUI.displayVolunteerReport(volunteerList, "Summary Report");

            System.out.println("Total Event: " + eventCount);
            System.out.println("Total Virtual: " + virtualCount);
            System.out.println("Total Micro: " + microCount);

            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No volunteer found.");
            command.pressEnterToContinue();
        }

    }

    private boolean volunteerExists(ArrayList<Volunteer> volunteers, String volunteerId) {
        for (Volunteer volunteer : volunteers) {
            if (volunteer.getVolunteerID().equals(volunteerId)) {
                return true;
            }
        }
        return false;
    }

    private void displayEvents() {
        ArrayList<Event> events = dao.readTextFileAsArrayList(EVENT_FILE_NAME, 6, this::parseEventFromParts);
        eventMaintenanceUI.displayEventDetails(events, "Available Events:");
    }

    private boolean checkEventExists(String eventId) {
        try {
            Event userInputEvent = new Event(eventId);
            ArrayList<Event> events = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseEventFromParts);
            for (Event event : events) {
                if (event.equals(userInputEvent)) {
                    return true;
                }
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error checking event existence: " + e.getMessage());
        }
        return false;
    }

    private boolean isVolunteerAlreadyRegisteredForSameEvent(DoublyLinkedList<String> eventRegistrations, String volunteerId, String eventID) {
        for (int i = 0; i < eventRegistrations.sizeOf(); i++) {
            String registration = eventRegistrations.get(i);
            String[] regDetails = registration.split("#");
            if (regDetails.length < 3) {
                System.out.println("Skipping invalid line: " + registration);
                continue;
            }
            if (regDetails[0].equals(volunteerId) && regDetails[2].equals(eventID)) {
                return true;
            }
        }
        return false;
    }

    private String getVolunteerName(ArrayList<Volunteer> volunteers, String volunteerId) {
        for (Volunteer volunteer : volunteers) {
            if (volunteer.getVolunteerID().equals(volunteerId)) {
                return volunteer.getVolunteerName();
            }
        }
        return null;
    }

    private DoublyLinkedList<Volunteer> readVolunteersFromFileAsDLL() {
        return dao.readTextFile(FILE_NAME, 6, this::parseVolunteerFromParts);
    }

    private ArrayStack<Volunteer> readVolunteersFromFileAsArrayStack() {
        return dao.readTextFileAsArrayStack(FILE_NAME, 6, this::parseVolunteerFromParts);
    }

    private ArrayList<Volunteer> readVolunteersFromFileAsArrayList() {
        return dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseVolunteerFromParts);
    }

    private void displayAllEvents() {
        ArrayList<Event> events = dao.readTextFileAsArrayList(EVENT_FILE_NAME, 6, this::parseEventFromParts);
        eventMaintenanceUI.displayEventReport(events, "Available Events:");
    }

    private DoublyLinkedList<Event> readEventsFromFile() {
        DoublyLinkedList<Event> events = dao.readTextFile(EVENT_FILE_NAME, 6, this::parseEventFromParts);
        return events;
    }

    private Volunteer parseVolunteerFromParts(String[] parts) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
        String volunteerId = parts[0];
        String volunteerName = parts[1];
        String volunteerAge = parts[2];
        String volunteerType = parts[3];
        String volunteerContact = parts[4];
        String dateString = parts[5];
        Date date = null;
        try {
            date = sdf.parse(dateString);
        } catch (ParseException e) {
            System.err.println("Error parsing date: " + dateString);
        }
        Volunteer volunteer = new Volunteer(volunteerId, volunteerName, volunteerAge, volunteerType, volunteerContact);
        volunteer.setDate(date);
        return volunteer;
    }

    public static void volunteerApplictionRun() {
        VolunteerMaintenance volunteerMaintainence = new VolunteerMaintenance();
        volunteerMaintainence.runVolunteerMaintainence();
    }

    private Event parseEventFromParts(String[] parts) {

        String eventId = parts[0];
        String eventName = parts[1];
        String eventDateStr = parts[2];
        String eventTime = parts[3];
        String location = parts[4];
        String description = parts[5];

        Event event = new Event(eventId, eventName, eventDateStr, eventTime, location, description);

        return event;
    }

    private Event getEventById(DoublyLinkedList<Event> events, String eventID) {
        for (int i = 0; i < events.sizeOf(); i++) {
            Event event = events.get(i);
            if (event.getEventId().equals(eventID)) {
                return event;
            }
        }
        return null;
    }

}
