/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package boundary;

import adt.ArrayList;
import adt.DoublyLinkedList;
import entity.Volunteer;
import entity.Event;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import utility.MessageUI;

/**
 *
 * @author howen
 */
public class VolunteerMaintenanceUI {
    
    private MessageUI messageUI = new MessageUI();
    private Scanner scanner = new Scanner(System.in);




    public Scanner getScanner() {
        return scanner;
    }

    public void displayVolunteerMenu() {
        System.out.println("===========================");
        System.out.println("Volunteer Management System");
        System.out.println("===========================");
        System.out.println("1. Add Volunteer");
        System.out.println("2. Remove Volunteer");
        System.out.println("3. Update Volunteer Details");
        System.out.println("4. Search Volunteer");
        System.out.println("5. Assign Volunteer To Events");
        System.out.println("6. Search Event Under Volunteer");
        System.out.println("7. List All Volunteers");
        System.out.println("8. Filter Volunteers");
        System.out.println("9. Generate Summary Reports");
        System.out.println("10. Exit");
    }
    
    public int getMenuChoice() {
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); 
        return choice;

    }

    public Volunteer getVolunteerDetails() {
        String name = getUserInput("Enter Volunteer Name (or 'X' to exit): ", "Error: Volunteer Name cannot be blank.");
        if (name == null) {
            return null;
        }

        String age = getUserInput("Enter Age (or 'X' to exit): ", "Error: Age cannot be blank.");
        if (age == null) {
            return null;
        }

        String type = getUserInputWithRegex("Enter Volunteer Type (Event = E | Virtul = V | Micro = M, or 'X' to exit): ", "Error: Invalid Volunteer Type. Please enter 'E', 'V', or 'M'.", "[EVM]");
        if (type == null) {
            return null;
        }

        String contact = getUserInputWithRegex("Enter Phone Number (or 'X' to exit): ", "Error: Invalid Phone Number. Please enter a 10-digit number.", "\\d{10}");
        if (contact == null) {
            return null;
        }

        return new Volunteer(name, age, type, contact);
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

    public String getUserInputWithRegex(String prompt, String errorMessage, String regex) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equalsIgnoreCase("X")) {
                return null;
            }
            if (input.matches(regex)) {
                return input;
            }
            messageUI.displayInvalidMessage(errorMessage);
        }
    }

    public String getVolunteerID() {
        return getUserInput("Enter Volunteer ID (or 'X' to exit): ", "Error: Volunteer ID cannot be blank.");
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
    
    public void displayVolunteerDetails(Volunteer volunteer) {
        if (volunteer != null) {
            System.out.println("\n\n==================================");
            System.out.println("Volunteer Details:");
            System.out.println("ID: " + volunteer.getVolunteerID());
            System.out.println("Name: " + volunteer.getVolunteerName());
            System.out.println("Type: " + volunteer.getVolunteerType());
            System.out.println("Phone Number: " + volunteer.getVolunteerContact());
            System.out.println("Date Register: " + volunteer.getDate());
            System.out.println("==================================");
        } else {
            messageUI.displayInvalidMessage("Volunteer not found.");
        }
    }
    
    public String getEventChoice() {
        System.out.print("\nEnter the number of the event you want to join: ");
            String eventChoice = scanner.nextLine();
            scanner.nextLine();
            return eventChoice;
    }
    
    public String getVolunteerForEvent() {
        System.out.print("\nEnter the volunteerID that you want to assign: ");
        String volunteerChoice = scanner.nextLine();
        scanner.nextLine();
        return volunteerChoice;
    }
    
    public void displayVolunteerEvents(Volunteer volunteer) {
        if (volunteer != null) {
            System.out.println("\n\n==================================");
            System.out.println("Events under Volunteer:");
            System.out.println("ID: " + volunteer.getVolunteerID());
            System.out.println("Name: " + volunteer.getVolunteerName());
            System.out.println("Type: " + volunteer.getVolunteerType());
//            for (Event event : events) {
//                System.out.println("Event: " + event.getEventName());
//            }
            System.out.println("Date Register: " + volunteer.getDate());
            System.out.println("==================================");
        } else {
            messageUI.displayInvalidMessage("Volunteer not found.");
        }
    }
    

        public boolean joinEvent(int eventChoice) {
        return joinEvent(eventChoice);
    }

    public void displayVolunteerReport(DoublyLinkedList<Volunteer> volunteers, String title) {
        if (volunteers.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();
            
            System.out.println("=========================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Volunteers: " + volunteers.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("=========================================================================================================================================");

            System.out.printf("%-15s %-15s %-12s %-20s %-20s%n",
                    "Volunteer ID", "Name", "Type", "Phone Number", "Register Date");

            System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");

            for (int i = 0; i < volunteers.sizeOf(); i++) {
                Volunteer volunteer = volunteers.get(i);

                System.out.printf("%-15s %-15s %-12s %-20s %-20s%n",
                        volunteer.getVolunteerID(),
                        volunteer.getVolunteerName(),
                        volunteer.getVolunteerType(),
                        volunteer.getVolunteerContact(),
                        volunteer.getDate() != null ? sdf.format(volunteer.getDate()) : "N/A");
            }

            System.out.println("=========================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No Volunteers available to display.");
        }
    }

    public void displayVolunteerReport(ArrayList<Volunteer> volunteers, String title) {
        if (volunteers.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();


            System.out.println("=========================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Volunteers: " + volunteers.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("=========================================================================================================================================");


            System.out.printf("%-15s %-15s %-12s %-20s %-20s%n",
                    "Volunteer ID", "Name", "Type", "Contact", "Date");

            System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");


            for (int i = 1; i <= volunteers.sizeOf(); i++) {
                Volunteer volunteer = volunteers.getEntry(i);

                System.out.printf("%-15s %-15s %-12s %-20s %-20s%n",
                        volunteer.getVolunteerID(),
                        volunteer.getVolunteerName(),
                        volunteer.getVolunteerType(),
                        volunteer.getVolunteerContact(),
                        volunteer.getDate() != null ? sdf.format(volunteer.getDate()) : "N/A");
            }

            System.out.println("=========================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No volunteers available to display.");
        }
    }
    
      public String getUpdateChoice() {
        System.out.println("Which detail would you like to update?");
        System.out.println("1. Name");
        System.out.println("2. Type");
        System.out.println("3. Phone Number");
        System.out.println("4. Exit");
        System.out.print("Enter your choice (1-4): ");
        return scanner.nextLine().trim();
    }

    public String getUpdatedValue(String field) {
        System.out.print("Enter new " + field + ": ");
        return scanner.nextLine().trim();
    }

    public String getFilterVolunteerChoice() {
        System.out.println("Select filter option:");
        System.out.println("1. Filter by Volunteer Type");
        System.out.println("2. Filter by Last 10 Volunteers Registered");
        System.out.println("3. Exit");
        System.out.print("Enter your choice (1-3): ");
        return scanner.nextLine().trim();
    }

}

