package control;

import adt.ArrayList;
import adt.DoublyLinkedList;
import boundary.EventMaintenanceUI;
import dao.Dao;
import entity.Event;
import entity.Volunteer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.InputMismatchException;
import utility.Command;
import utility.MessageUI;

public class EventMaintenance {

    private static final String FILE_NAME = "src\\dao\\event.txt";
    private static final String EVENT_REGISTER_FILE_NAME = "src\\dao\\eventRegister.txt";
    private static final String VOLUNTEER_FILE_NAME = "src\\dao\\volunteer.txt";
    private Dao dao = new Dao();
    private MessageUI messageUI = new MessageUI();
    private EventMaintenanceUI eventMaintenanceUI = new EventMaintenanceUI();
    private Command command = new Command();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");

    public void runEventMaintenance() {
        int choice = 0;

        while (true) {
            try {
                messageUI.clearScreen();
                eventMaintenanceUI.displayEventMenu();
                choice = eventMaintenanceUI.getMenuChoice();
                switch (choice) {
                    case 1:
                        addEvent();
                        break;
                    case 2:
                        removeEvent();
                        break;
                    case 3:
                        amendEventDetails();
                        break;
                    case 4:
                        searchEvent();
                        break;
                    case 5:
                        listAllEvent();
                        break;
                    case 6:
                        removeEventFromVolunteer();
                        break;
                    case 7:
                        listAllEventsForVolunteer();
                        break;
                    case 8:
                        generateSummaryReports();
                        break;
                    case 9:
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
                eventMaintenanceUI.getScanner().nextLine();
            }
        }
    }

    public void addEvent() {
        try {
            boolean continueAdding = true;
            while (continueAdding) {
                String id = generateEventId();
                System.out.println("Current Event ID : " + id);

                Event event = eventMaintenanceUI.gatherEventDetails();
                if (event != null) {
                    event.setEventId(id);

                    DoublyLinkedList<Event> events = readEventsFromFile();
                    events.add(event);
                    dao.saveToFile(events, FILE_NAME);
                    messageUI.displayValidMessage("Event added successfully with ID: " + id);
                }
                continueAdding = eventMaintenanceUI.getConfirmation("Do you want to add another event? (Y/N): ");
            }
            messageUI.displayValidMessage("Event adding process completed.");
            command.pressEnterToContinue();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error adding event: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public String generateEventId() {
        String lastId = getLastEventId();
        if (lastId == null) {
            return "1";
        } else {
            int newId = Integer.parseInt(lastId) + 1;
            return String.valueOf(newId);
        }
    }

    public String getLastEventId() {
        DoublyLinkedList<Event> events = dao.readTextFile(FILE_NAME, 1, parts -> {
            String eventId = parts[0];
            Event event = new Event();
            event.setEventId(eventId);
            return event;
        });

        if (events.sizeOf() == 0) {
            return null;
        }

        int maxId = 0;

        for (int i = 0; i < events.sizeOf(); i++) {
            Event event = events.get(i);
            try {
                int currentId = Integer.parseInt(event.getEventId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                System.out.println("Error parsing Event ID: " + event.getEventId());
            }
        }

        return String.valueOf(maxId);
    }

    public void removeEvent() {
        try {
            boolean continueRemoving = true;
            while (continueRemoving) {
                displayEvents();
                String eventId = eventMaintenanceUI.getEventId();
                if (eventId == null || eventId.trim().isEmpty()) {
                    messageUI.displayInvalidMessage("Event ID cannot be blank.");
                    return;
                }

                Event userInputEvent = new Event(eventId);
                DoublyLinkedList<Event> events = readEventsFromFile();
                Event eventToRemove = null;

                for (int i = 0; i < events.sizeOf(); i++) {
                    Event event = events.get(i);
                    if (event.equals(userInputEvent)) {
                        eventToRemove = event;
                        events.remove(i);
                        break;
                    }
                }

                if (eventToRemove != null) {
                    eventMaintenanceUI.displayEventDetails(eventToRemove);
                    boolean confirmed = eventMaintenanceUI.getConfirmation("Are you sure you want to delete this event? (Y/N): ");

                    if (confirmed) {
                        dao.saveToFile(events, FILE_NAME);
                        messageUI.displayValidMessage("Event removed successfully.");
                    } else {
                        events.add(eventToRemove);
                        messageUI.displayInvalidMessage("Event removal canceled.");
                    }
                } else {
                    messageUI.displayInvalidMessage("Event ID not found.");
                }
                continueRemoving = eventMaintenanceUI.getConfirmation("Do you want to remove another event? (Y/N): ");
            }
            messageUI.displayValidMessage("Event removal process completed.");
            command.pressEnterToContinue();

        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error removing event: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void amendEventDetails() {

        displayEvents();

        String eventId = eventMaintenanceUI.getEventId();
        if (eventId == null) {
            messageUI.displayInvalidMessage("Event ID cannot be blank.");
            return;
        }

        Event userInputEvent = new Event(eventId);

        try {
            DoublyLinkedList<Event> events = readEventsFromFile();

            Event eventToUpdate = null;
            for (int i = 0; i < events.sizeOf(); i++) {
                Event event = events.get(i);
                if (event.equals(userInputEvent)) {
                    eventToUpdate = event;
                    break;
                }
            }

            if (eventToUpdate != null) {
                boolean continueAmending = true;
                while (continueAmending) {

                    String choice = eventMaintenanceUI.getUpdateChoice();
                    switch (choice) {
                        case "1":
                            String currentName = eventToUpdate.getEventName();
                            messageUI.displayValidMessage("Current Event Name: " + currentName);

                            String newName = eventMaintenanceUI.getUpdatedValue("Name");
                            eventToUpdate.setEventName(newName);
                            break;
                        case "2":
                            String newDate;
                            String currentDate = eventToUpdate.getEventDate();
                            messageUI.displayValidMessage("Current Event Date: " + currentDate);

                            do {
                                newDate = eventMaintenanceUI.getUpdatedValue("Date");
                                if (!validateDate(newDate)) {
                                    messageUI.displayInvalidMessage("Error: Invalid date format. Please enter a date in YYYY-MM-DD format.");
                                }
                            } while (!validateDate(newDate));
                            eventToUpdate.setEventDate(newDate);
                            break;
                        case "3":
                            String newTime;
                            String currentTime = eventToUpdate.getEventTime();
                            messageUI.displayValidMessage("Current Event Time: " + currentTime);

                            do {
                                newTime = eventMaintenanceUI.getUpdatedValue("Time");
                                if (!validateTime(newTime)) {
                                    messageUI.displayInvalidMessage("Error: Invalid time format. Please enter a time in HH:MM format.");
                                }
                            } while (!validateTime(newTime));
                            eventToUpdate.setEventTime(newTime);
                            break;
                        case "4":
                            String currentLocation = eventToUpdate.getLocation();
                            messageUI.displayValidMessage("Current Location: " + currentLocation);

                            String newLocation = eventMaintenanceUI.getUpdatedValue("Location");
                            eventToUpdate.setLocation(newLocation);
                            break;
                        case "5":
                            String currentDescription = eventToUpdate.getDescription();
                            messageUI.displayValidMessage("Current Event Description: " + currentDescription);

                            String newDescription = eventMaintenanceUI.getUpdatedValue("Description");
                            eventToUpdate.setDescription(newDescription);
                            break;
                        case "6":
                            continueAmending = false;
                            break;
                        default:
                            messageUI.displayInvalidMessage("Invalid choice.");
                            command.pressEnterToContinue();
                            continue;
                    }

                    if (continueAmending) {
                        continueAmending = eventMaintenanceUI.getConfirmation("Do you want to continue amending? (Y/N): ");
                    }
                }

                dao.saveToFile(events, FILE_NAME);
                messageUI.displayValidMessage("Event details updated successfully.");
                eventMaintenanceUI.displayEventDetails(eventToUpdate);
                command.pressEnterToContinue();
            } else {
                messageUI.displayInvalidMessage("Event ID not found.");
                command.pressEnterToContinue();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error updating event details: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void searchEvent() {

        displayEvents();
        String eventId = eventMaintenanceUI.getEventId();
        if (eventId == null) {
            messageUI.displayInvalidMessage("Event ID cannot be blank.");
            return;
        }

        Event userInputEvent = new Event(eventId);

        try {
            ArrayList<Event> events = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseEventFromParts);

            Event foundEvent = null;
            for (Event event : events) {
                if (event.equals(userInputEvent)) {
                    foundEvent = event;
                    break;
                }
            }

            if (foundEvent != null) {
                System.out.println("\n\nEvent Found: ");
                eventMaintenanceUI.displayEventDetails(foundEvent);
            } else {
                messageUI.displayInvalidMessage("Event ID not found.");
            }

            command.pressEnterToContinue();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error searching event: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void listAllEvent() {
        try {
            DoublyLinkedList<Event> events = readEventsFromFile();

            if (events.sizeOf() == 0) {
                messageUI.displayInvalidMessage("No events found.");
            } else {
                displayAllEvents();
            }

            command.pressEnterToContinue();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error listing events: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void removeEventFromVolunteer() {

        displayEvents();

        String eventId = eventMaintenanceUI.getEventId();
        if (eventId == null || eventId.isEmpty()) {
            messageUI.displayInvalidMessage("Event ID cannot be blank.");
            return;
        }

        try {

            boolean eventExists = checkEventExists(eventId);
            if (!eventExists) {
                messageUI.displayInvalidMessage("Event ID does not exist.");
                command.pressEnterToContinue();
                return;
            }

            boolean continueRemoving = true;
            String volunteerIdToRemove = null;

            while (continueRemoving) {

                DoublyLinkedList<String> eventRegistrations = dao.readTextFile(EVENT_REGISTER_FILE_NAME, 5, parts -> String.join("#", parts));

                DoublyLinkedList<String> volunteersForEvent = new DoublyLinkedList<>();
                boolean hasVolunteers = false;

                for (int i = 0; i < eventRegistrations.sizeOf(); i++) {
                    String registration = eventRegistrations.get(i);
                    String[] regDetails = registration.split("#");
                    String registeredEventId = regDetails[2];

                    if (registeredEventId.equals(eventId)) {
                        volunteersForEvent.add(registration);
                        hasVolunteers = true;
                    }
                }

                if (!hasVolunteers) {
                    messageUI.displayInvalidMessage("No volunteers found for the given event ID.");
                    command.pressEnterToContinue();
                    return;
                }

                eventMaintenanceUI.displayVolunteersForEvent(volunteersForEvent);

                volunteerIdToRemove = eventMaintenanceUI.getVolunteerId();
                if (volunteerIdToRemove == null || volunteerIdToRemove.isEmpty()) {
                    messageUI.displayInvalidMessage("Volunteer ID cannot be blank.");
                    return;
                }

                boolean confirmRemoval = eventMaintenanceUI.getConfirmation(
                        "Are you sure you want to remove volunteer with ID " + volunteerIdToRemove + " from event ID " + eventId + "? (Y/N): "
                );

                if (confirmRemoval) {
                    boolean volunteerRemoved = false;
                    for (int i = 0; i < eventRegistrations.sizeOf(); i++) {
                        String registration = eventRegistrations.get(i);
                        String[] regDetails = registration.split("#");
                        String regVolunteerId = regDetails[0];

                        if (regVolunteerId.equals(volunteerIdToRemove) && regDetails[2].equals(eventId)) {
                            eventRegistrations.remove(i);
                            dao.saveToFile(eventRegistrations, EVENT_REGISTER_FILE_NAME);
                            messageUI.displayValidMessage("Volunteer with ID " + volunteerIdToRemove + " removed from event ID " + eventId + ".");
                            volunteerRemoved = true;
                            break;
                        }
                    }

                    if (!volunteerRemoved) {
                        messageUI.displayInvalidMessage("Volunteer ID not found in the event.");
                    }

                    boolean hasRemainingVolunteers = false;
                    for (int i = 0; i < eventRegistrations.sizeOf(); i++) {
                        String[] regDetails = eventRegistrations.get(i).split("#");
                        if (regDetails[2].equals(eventId)) {
                            hasRemainingVolunteers = true;
                            break;
                        }
                    }

                    if (!hasRemainingVolunteers) {
                        boolean confirmEventRemoval = eventMaintenanceUI.getConfirmation(
                                "No volunteers remain for the event. Do you want to remove the event with ID " + eventId + "? (Y/N): "
                        );

                        if (confirmEventRemoval) {
                            DoublyLinkedList<String> events = dao.readTextFile(FILE_NAME, 6, parts -> String.join("#", parts));

                            boolean eventRemoved = false;
                            for (int i = 0; i < events.sizeOf(); i++) {
                                String[] eventDetails = events.get(i).split("#");
                                if (eventDetails[0].equals(eventId)) {
                                    events.remove(i);
                                    dao.saveToFile(events, FILE_NAME);
                                    messageUI.displayValidMessage("Event with ID " + eventId + " removed.");
                                    eventRemoved = true;
                                    break;
                                }
                            }

                            if (!eventRemoved) {
                                messageUI.displayInvalidMessage("Event ID " + eventId + " not found in the event list.");
                            }
                        } else {
                            messageUI.displayValidMessage("Event removal canceled.");
                        }
                    }
                } else {
                    messageUI.displayValidMessage("Volunteer removal canceled.");
                }

                continueRemoving = eventMaintenanceUI.getConfirmation("Do you want to remove another volunteer from the event? (Y/N): ");
            }

            messageUI.displayValidMessage("Volunteer removal process completed.");
            command.pressEnterToContinue();

        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error removing volunteer from event: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void listAllEventsForVolunteer() {
        try {

            ArrayList<Volunteer> volunteers = dao.readTextFileAsArrayList(VOLUNTEER_FILE_NAME, 5, this::parseVolunteerFromParts);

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

            DoublyLinkedList<String> eventRegistrations = dao.readTextFile(EVENT_REGISTER_FILE_NAME, 5, parts -> String.join("#", parts));
            DoublyLinkedList<Event> eventsForVolunteer = new DoublyLinkedList<>();
            boolean hasEvents = false;

            for (int i = 0; i < eventRegistrations.sizeOf(); i++) {
                String[] regDetails = eventRegistrations.get(i).split("#");
                if (regDetails[0].equals(volunteerId)) { // Match volunteer ID
                    String eventId = regDetails[2];

                    DoublyLinkedList<String> allEvents = dao.readTextFile(FILE_NAME, 6, parts -> String.join("#", parts));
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

    public void generateSummaryReports() {
        while (true) {
            String choice = eventMaintenanceUI.getReportChoice();

            switch (choice) {
                case "1":
                    generateEventSummaryReport();
                    break;
                case "2":
                    generateVolunteerJoinedEventReport();
                    break;
                case "3":
                    System.out.println("Exiting report generation...");
                    return;
                default:
                    messageUI.displayInvalidMessage("Invalid choice. Please select a valid option.");
                    command.pressEnterToContinue();
            }
        }
    }

    public void generateEventSummaryReport() {
        ArrayList<Event> currentEventList = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseEventFromParts);

        if (currentEventList.isEmpty()) {
            messageUI.displayInvalidMessage("No events found in the current file.");
            command.pressEnterToContinue();
            return;
        }

        String currentDate = getCurrentDate();

        int upcomingCount = 0;
        int currentCount = 0;

        for (Event event : currentEventList) {
            String eventDate = event.getEventDate();
            if (eventDate.compareTo(currentDate) <= 0) {
                currentCount++;
            } else if (eventDate.compareTo(currentDate) > 0) {
                upcomingCount++;
            }
        }

        eventMaintenanceUI.displayEventReport(currentEventList, "Event Summary Report");

        System.out.println("Total Upcoming Events: " + upcomingCount);
        System.out.println("Total Current Events: " + currentCount);

        command.pressEnterToContinue();
    }

    public void generateVolunteerJoinedEventReport() {

        ArrayList<String> volunteerEvents = dao.readTextFileAsArrayList(EVENT_REGISTER_FILE_NAME, 5, parts -> String.join("#", parts));

        if (volunteerEvents.isEmpty()) {
            messageUI.displayInvalidMessage("No volunteer-event data found in the current file.");
            command.pressEnterToContinue();
            return;
        }

        String currentDate = getCurrentDate();

        int currentEventCount = 0;
        int upcomingEventCount = 0;

        for (String volunteerEvent : volunteerEvents) {
            String[] parts = volunteerEvent.split("#");
            if (parts.length == 5) {
                String eventDate = parts[3];

                if (eventDate.compareTo(currentDate) <= 0) {
                    currentEventCount++;
                } else {
                    upcomingEventCount++;
                }
            }
        }

        eventMaintenanceUI.displayVolunteerJoinedEventReport(volunteerEvents, "Volunteer Joined Event Summary Report");
        
        System.out.println("Total Volunteer Registrations for Current Events: " + currentEventCount);
        System.out.println("Total Volunteer Registrations for Upcoming Events: " + upcomingEventCount);

        command.pressEnterToContinue();
    }

    private String getCurrentDate() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(new java.util.Date());
    }

    private boolean validateDate(String date) {
        try {
            dateFormat.setLenient(false);
            dateFormat.parse(date);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    private boolean validateTime(String time) {
        try {
            timeFormat.setLenient(false);
            timeFormat.parse(time);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    private void displayAllEvents() {
        ArrayList<Event> events = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseEventFromParts);
        eventMaintenanceUI.displayEventReport(events, "Available Events:");
    }

    private void displayEvents() {
        ArrayList<Event> events = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseEventFromParts);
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

    private Event findEventById(String eventId) {
        try {

            ArrayList<Event> allEvents = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseEventFromParts);
            Event userInputEvent = new Event(eventId);

            for (Event event : allEvents) {
                if (event.equals(userInputEvent)) {
                    return event;
                }
            }

            return null;

        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error finding event by ID: " + e.getMessage());
            return null;
        }
    }

    private DoublyLinkedList<Event> readEventsFromFile() {
        DoublyLinkedList<Event> events = dao.readTextFile(FILE_NAME, 6, this::parseEventFromParts);
        return events;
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

    private Volunteer parseVolunteerFromParts(String[] parts) {

        String volunteerID = parts[0];
        String volunteerName = parts[1];
        String volunteerAge = parts[2];
        String volunteerType = parts[3];
        String volunteerContact = parts[4];

        Volunteer volunteer = new Volunteer(volunteerID, volunteerName, volunteerAge, volunteerType, volunteerContact);

        return volunteer;
    }

    public static void eventApplictionRun() {
        EventMaintenance eventMaintenance = new EventMaintenance();
        eventMaintenance.runEventMaintenance();
    }
}
