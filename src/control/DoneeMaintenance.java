package control;

import adt.ArrayList;
import adt.ArrayStack;
import adt.DoublyLinkedList;
import boundary.DoneeMaintenanceUI;
import dao.Dao;
import entity.Donation;
import entity.Donee;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.InputMismatchException;
import java.util.Stack;
import utility.Command;
import utility.MessageUI;

public class DoneeMaintenance {

    private static final String FILE_NAME = "src\\dao\\donee.txt";
    private Dao dao = new Dao();
    private MessageUI messageUI = new MessageUI();
    private DoneeMaintenanceUI doneeMaintenanceUI = new DoneeMaintenanceUI();
    private DonationMaintenance donationMaintenance = new DonationMaintenance();

    private Command command = new Command();

    public void runDoneeMaintenance() {

        int choice = 0;

        while (true) {
            try {
                messageUI.clearScreen();
                doneeMaintenanceUI.displayDoneeMenu();
                choice = doneeMaintenanceUI.getMenuChoice();
                switch (choice) {
                    case 1:
                        addDonee();
                        break;
                    case 2:
                        removeDonee();
                        break;
                    case 3:
                        updateDoneeDetails();
                        break;
                    case 4:
                        searchDonee();
                        break;
                    case 5:
                        listAllDonees();
                        break;
                    case 6:
                        filterDonees();
                        break;
                    case 7:
                        generateSummaryReports();
                        break;
                    case 8:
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
                doneeMaintenanceUI.getScanner().nextLine();
            }
        }
    }

    public void addDonee() {
        try {
            String id = generateDoneeId();
            System.out.println("Donee ID : " + id);
            Donee donee = doneeMaintenanceUI.gatherDoneeDetails();

            if (donee == null) {
                messageUI.displayInvalidMessage("Operation canceled by user.");
                command.pressEnterToContinue();
                return;
            }

            if (donee != null) {

                donee.setDoneeId(id);

                DoublyLinkedList<Donee> donees = readDoneesFromFileAsDLL();

                donees.add(donee);

                dao.saveToFile(donees, FILE_NAME);

                messageUI.displayValidMessage("Donee added successfully with ID: " + id);
                command.pressEnterToContinue();
                donees.clear();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error adding donee: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public String generateDoneeId() {
        String lastId = getLastDoneeId();
        if (lastId == null) {
            return "1";
        } else {
            int newId = Integer.parseInt(lastId) + 1;
            return String.valueOf(newId);
        }
    }

    public String getLastDoneeId() {

        DoublyLinkedList<Donee> donees = dao.readTextFile(FILE_NAME, 1, parts -> {
            String doneeId = parts[0];

            Donee donee = new Donee();
            donee.setDoneeId(doneeId);
            return donee;
        });

        if (donees.sizeOf() == 0) {
            donees.clear();
            return null;
        }

        int maxId = 0;

        for (int i = 0; i < donees.sizeOf(); i++) {
            Donee donee = donees.get(i);
            try {

                int currentId = Integer.parseInt(donee.getDoneeId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                donees.clear();
                System.out.println("Error parsing Donee ID: " + donee.getDoneeId());
            }
        }
        donees.clear();
        return String.valueOf(maxId);
    }

    public void removeDonee() {
        String doneeId = doneeMaintenanceUI.getDoneeId();

        if (doneeId == null) {
            messageUI.displayInvalidMessage("Operation canceled by user.");
            command.pressEnterToContinue();
            return;
        }

        Donee userInputDonee = new Donee(doneeId);

        try {
            DoublyLinkedList<Donee> donees = readDoneesFromFileAsDLL();

            Donee doneeToRemove = null;
            int removeIndex = -1;

            for (int i = 0; i < donees.sizeOf(); i++) {
                Donee donee = donees.get(i);
                if (donee.equals(userInputDonee)) {
                    doneeToRemove = donee;
                    removeIndex = i;
                    donees.remove(i);
                    break;
                }
            }

            if (doneeToRemove != null) {
                doneeMaintenanceUI.displayDoneeDetails(doneeToRemove);

                boolean confirmed = doneeMaintenanceUI.getConfirmation("Are you sure you want to delete this donee? (Y/N): ");

                if (confirmed) {
                    dao.saveToFile(donees, FILE_NAME);
                    messageUI.displayValidMessage("Donee removed successfully.");
                    command.pressEnterToContinue();
                } else {
                    donees.add(removeIndex, doneeToRemove);
                    messageUI.displayInvalidMessage("Donee removal cancelled.");
                    command.pressEnterToContinue();
                }
            } else {

                messageUI.displayInvalidMessage("Donee ID not found.");
                command.pressEnterToContinue();
            }
            donees.clear();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error removing donee: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void updateDoneeDetails() {
        String doneeId = doneeMaintenanceUI.getDoneeId();
        if (doneeId == null) {
            messageUI.displayInvalidMessage("Operation canceled by user.");
            command.pressEnterToContinue();
            return;
        }

        Donee userInputDonee = new Donee(doneeId);

        try {

            DoublyLinkedList<Donee> donees = readDoneesFromFileAsDLL();

            Donee doneeToUpdate = null;

            for (int i = 0; i < donees.sizeOf(); i++) {
                Donee donee = donees.get(i);
                if (donee.equals(userInputDonee)) {
                    doneeToUpdate = donee;
                    break;
                }
            }

            if (doneeToUpdate != null) {
                doneeMaintenanceUI.displayDoneeDetails(doneeToUpdate);

                String choice = doneeMaintenanceUI.getUpdateChoice();
                switch (choice) {
                    case "1":
                        String newName = doneeMaintenanceUI.getUserInput("Enter Donee Name (or 'X' to exit): ", "Error: Donee Name cannot be blank.");
                        doneeToUpdate.setDoneeName(newName);
                        break;
                    case "2":
                        String newType = doneeMaintenanceUI.getUserInputWithRegex("Enter Donee Type (Individual = I | Organization = O | Family = F, or 'X' to exit): ",
                                "Error: Invalid Donee Type. Please enter 'I', 'O', or 'F'.", "[IOF]");
                        doneeToUpdate.setDoneeType(newType);
                        break;
                    case "3":
                        String newPhoneNum = doneeMaintenanceUI.getUserInputWithRegex("Enter Phone Number (or 'X' to exit): ",
                                "Error: Invalid Phone Number. Please enter a 10-digit number.", "\\d{10}");
                        doneeToUpdate.setPhoneNum(newPhoneNum);
                        break;
                    case "4":
                        String newAddress = doneeMaintenanceUI.getUserInput("Enter Address (or 'X' to exit): ", "Error: Address cannot be blank.");
                        doneeToUpdate.setAddress(newAddress);
                        break;
                    case "5":
                        messageUI.displayValidMessage("Return back to Donee menu page...");
                        command.pressEnterToContinue();
                        return;
                    default:
                        messageUI.displayInvalidMessage("Invalid choice.");
                        command.pressEnterToContinue();
                        return;
                }

                dao.saveToFile(donees, FILE_NAME);

                donees.clear();
                messageUI.displayValidMessage("Donee details updated successfully.");
                System.out.println("\n\nUpdate Version");
                doneeMaintenanceUI.displayDoneeDetails(doneeToUpdate);

                command.pressEnterToContinue();
            } else {
                messageUI.displayInvalidMessage("Donee ID not found.");
                command.pressEnterToContinue();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error updating donee details: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void searchDonee() {

        String doneeId = doneeMaintenanceUI.getDoneeId();

        if (doneeId == null || doneeId.trim().isEmpty()) {
            messageUI.displayInvalidMessage("Operation canceled by user.");
            command.pressEnterToContinue();
            return;
        }

        try {
            Donee userInputDonee = new Donee(doneeId);

            ArrayList<Donee> donees = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseDoneeFromParts);

            Donee foundDonee = null;
            for (Donee donee : donees) {
                if (donee.equals(userInputDonee)) {
                    foundDonee = donee;
                    break;
                }
            }

            if (foundDonee != null) {
                System.out.println("\n\nDonee Found: ");
                doneeMaintenanceUI.displayDoneeDetails(foundDonee);
            } else {
                messageUI.displayInvalidMessage("Donee ID not found.");
            }

            command.pressEnterToContinue();
            donees.clear();

        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error searching donee: " + e.getMessage());
            command.pressEnterToContinue();
        }

    }

    public void filterDonees() {

        String choice = doneeMaintenanceUI.getFilterDoneeChoice();

        switch (choice) {
            case "1":
                filterDoneeByType();
                break;
            case "2":
                filterLastest10Donees();
                break;
            case "3":
                filterDoneesByAsc();
                break;
            case "4":
                filterDoneesByDesc();
                break;
            case "5":
                messageUI.displayValidMessage("Exit...");
                command.pressEnterToContinue();
                return;
            default:
                messageUI.displayInvalidMessage("Invalid choice. Please try again.");
                filterDonees();
        }
    }

    private void filterDoneeByType() {
        String type = doneeMaintenanceUI.getUserInputWithRegex(
                "Enter Donee Type (Individual = I | Organization = O | Family = F, or 'X' to exit): ",
                "Error: Invalid Donee Type. Please enter 'I', 'O', or 'F'.",
                "[IOF]"
        );

        DoublyLinkedList<Donee> doneeList = readDoneesFromFileAsDLL();

        DoublyLinkedList<Donee> filteredList = (DoublyLinkedList<Donee>) doneeList.where(donee -> donee.getDoneeType().equalsIgnoreCase(type));

        if (filteredList.sizeOf() > 0) {
            doneeMaintenanceUI.displayDoneeReport(filteredList, "Filter Donee Result");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donees found with the specified type.");
            command.pressEnterToContinue();
        }

        doneeList.clear();
        filteredList.clear();

    }

    private void filterLastest10Donees() {

        ArrayStack<Donee> doneeStack = readDoneesFromFileAsArrayStack();

        ArrayList<Donee> lastest10Donees = new ArrayList<>();

        while (!doneeStack.isEmpty() && lastest10Donees.getNumberOfEntries() < 10) {
            lastest10Donees.add(doneeStack.pop());
        }

        if (!lastest10Donees.isEmpty()) {
            doneeMaintenanceUI.displayDoneeReport(lastest10Donees, "Last 10 Donee Registration Records");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donees found.");
            command.pressEnterToContinue();
        }
        lastest10Donees.clear();
        doneeStack.clear();
    }

    private void filterDoneesByAsc() {

        ArrayList<Donee> lastest10Donees = readDoneesFromFileAsArrayList();

        if (!lastest10Donees.isEmpty()) {
            doneeMaintenanceUI.displayDoneeReport(lastest10Donees, "Filter Donee with Ascending");
        } else {
            messageUI.displayInvalidMessage("No donees found.");
        }
        command.pressEnterToContinue();
        lastest10Donees.clear();
        return;

    }

    private void filterDoneesByDesc() {
        ArrayStack<Donee> doneeStack = readDoneesFromFileAsArrayStack();

        ArrayList<Donee> lastest10Donees = new ArrayList<>();

        while (!doneeStack.isEmpty()) {
            lastest10Donees.add(doneeStack.pop());
        }

        if (!lastest10Donees.isEmpty()) {
            doneeMaintenanceUI.displayDoneeReport(lastest10Donees, "Last 10 Donee Registration Records");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donees found.");
            command.pressEnterToContinue();
        }

        lastest10Donees.clear();
        doneeStack.clear();
        return;
    }

    public void generateSummaryReports() {
        ArrayList<Donee> doneeList = readDoneesFromFileAsArrayList();

        if (!doneeList.isEmpty()) {

            int individualCount = 0;
            int organizationCount = 0;
            int familyCount = 0;

            for (Donee donee : doneeList) {
                switch (donee.getDoneeType().toUpperCase()) {
                    case "I":
                        individualCount++;
                        break;
                    case "O":
                        organizationCount++;
                        break;
                    case "F":
                        familyCount++;
                        break;
                    default:
                        messageUI.displayInvalidMessage("Unknown donee type: " + donee.getDoneeType());
                }
            }

            doneeMaintenanceUI.displayDoneeReport(doneeList, "Summary Report");

            System.out.println("Total Individuals: " + individualCount);
            System.out.println("Total Organizations: " + organizationCount);
            System.out.println("Total Families: " + familyCount);

            command.pressEnterToContinue();
            doneeList.clear();
        } else {
            messageUI.displayInvalidMessage("No donees found.");
            command.pressEnterToContinue();
        }
    }

    public void listAllDonees() {

        String orderChoice = doneeMaintenanceUI.getUserSortingPreference();

        if (orderChoice.equals("3")) {
            messageUI.displayValidMessage("Exiting to the main menu.");
            return;
        }

        ArrayList<Donee> doneeList = readDoneesFromFileAsArrayList();
        ArrayList<Donation> donationList = donationMaintenance.readDonationsFromFileAsArrayList();

        if (!doneeList.isEmpty()) {
            for (Donee donee : doneeList) {
                for (Donation donation : donationList) {
                    if (donation.getDoneeId().equals(donee.getDoneeId())) {
                        if (donee.getDonations() == null) {
                            donee.setDonations(new ArrayList<>());
                        }
                        donee.addDonation(donation);
                    }
                }
            }

            switch (orderChoice) {
                case "1":
                    doneeMaintenanceUI.displayDoneeWithDonationMadeByAsc(doneeList, "Donee with Donation Made (Ascending Order)");
                    break;
                case "2":
                    ArrayStack<Donee> doneeStack = new ArrayStack<>();
                    for (Donee donee : doneeList) {
                        doneeStack.push(donee);
                    }
                    doneeMaintenanceUI.displayDoneeWithDonationMadeByDesc(doneeStack, "Donee with Donation Made (Descending Order)");
                    doneeStack.clear();
                    break;
                default:
                    messageUI.displayInvalidMessage("Invalid choice. Please select 1, 2, or 3.");
                    break;
            }

            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donees found.");
            command.pressEnterToContinue();
        }

        doneeList.clear();
        donationList.clear();
    }

    private DoublyLinkedList<Donee> readDoneesFromFileAsDLL() {
        return dao.readTextFile(FILE_NAME, 6, this::parseDoneeFromParts);
    }

    private ArrayStack<Donee> readDoneesFromFileAsArrayStack() {
        return dao.readTextFileAsArrayStack(FILE_NAME, 6, this::parseDoneeFromParts);
    }

    ArrayList<Donee> readDoneesFromFileAsArrayList() {
        return dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseDoneeFromParts);
    }

    private Donee parseDoneeFromParts(String[] parts) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
        String doneeId = parts[0];
        String doneeName = parts[1];
        String doneeType = parts[2];
        String phoneNum = parts[3];
        String address = parts[4];
        String dateString = parts[5];
        Date date = null;
        try {
            date = sdf.parse(dateString);
        } catch (ParseException e) {
            System.err.println("Error parsing date: " + dateString);
        }
        Donee donee = new Donee(doneeId, doneeName, doneeType, phoneNum, address);
        donee.setDate(date);
        return donee;
    }

    public static void doneeApplictionRun() {
        DoneeMaintenance doneeMaintenance = new DoneeMaintenance();
        doneeMaintenance.runDoneeMaintenance();
    }
}
