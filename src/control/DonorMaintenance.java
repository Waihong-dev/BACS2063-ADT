package control;

import adt.ArrayList;
import adt.ArrayStack;
import adt.DoublyLinkedList;
import boundary.DonorMaintenanceUI;
import dao.Dao;
import entity.Donation;
import entity.Donation;
import entity.Donor;
import entity.Donor;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.InputMismatchException;
import utility.Command;
import utility.MessageUI;

public class DonorMaintenance {

    private static final String FILE_NAME = "src\\dao\\donor.txt";
    private Dao dao = new Dao();
    private MessageUI messageUI = new MessageUI();
    private DonorMaintenanceUI donorMaintenanceUI = new DonorMaintenanceUI();
    private DonationMaintenance donationMaintenance = new DonationMaintenance();
    private Command command = new Command();

    public void runDonorMaintenance() {

        int choice = 0;

        while (true) {
            try {
                messageUI.clearScreen();
                donorMaintenanceUI.displayDonorMenu();
                choice = donorMaintenanceUI.getMenuChoice();
                switch (choice) {
                    case 1:
                        addDonor();
                        break;
                    case 2:
                        removeDonor();
                        break;
                    case 3:
                        updateDonorDetails();
                        break;
                    case 4:
                        searchDonor();
                        break;
                    case 5:
                        listAllDonorsWithDonations();
                        break;
                    case 6:
                        filterDonors();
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
                donorMaintenanceUI.getScanner().nextLine();
            }
        }
    }

    public void addDonor() {
        try {
            String id = generateDonorId();
            System.out.println("Donor ID : " + id);
            Donor donor = donorMaintenanceUI.gatherDonorDetails();
            if (donor != null) {

                donor.setDonorId(id);

                if (donor == null) {
                    throw new IllegalArgumentException("Donor cannot be null");
                }

                DoublyLinkedList<Donor> donors = readDonorsFromFileAsDLL();

                donors.add(donor);

                dao.saveToFile(donors, FILE_NAME);

                messageUI.displayValidMessage("Donor added successfully with ID: " + id);
                command.pressEnterToContinue();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error adding donor: " + e.getMessage());
        }
    }

    public String generateDonorId() {
        String lastId = getLastDonorId();
        if (lastId == null) {
            return "1";
        } else {
            int newId = Integer.parseInt(lastId) + 1;
            return String.valueOf(newId);
        }
    }

    public String getLastDonorId() {

        DoublyLinkedList<Donor> donors = dao.readTextFile(FILE_NAME, 1, parts -> {
            String donorId = parts[0];
            Donor donor = new Donor();
            donor.setDonorId(donorId);
            return donor;
        });

        if (donors.sizeOf() == 0) {
            return null;
        }

        int maxId = 0;

        for (int i = 0; i < donors.sizeOf(); i++) {
            Donor donor = donors.get(i);
            try {
                int currentId = Integer.parseInt(donor.getDonorId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                System.out.println("Error parsing Donor ID: " + donor.getDonorId());
            }
        }

        return String.valueOf(maxId);
    }

    public void removeDonor() {
        String donorId = donorMaintenanceUI.getDonorId();
        if (donorId == null) {
            messageUI.displayInvalidMessage("Donor ID cannot be blank.");
            command.pressEnterToContinue();
            return;
        }

        Donor userInputDonor = new Donor(donorId);

        try {
            DoublyLinkedList<Donor> donors = readDonorsFromFileAsDLL();

            Donor donorToRemove = null;
            for (int i = 0; i < donors.sizeOf(); i++) {
                Donor donor = donors.get(i);
                if (donor.equals(userInputDonor)) {
                    donorToRemove = donor;
                    donors.remove(i);
                    break;
                }
            }

            if (donorToRemove != null) {

                donorMaintenanceUI.displayDonorDetails(donorToRemove);

                boolean confirmed = donorMaintenanceUI.getConfirmation("Are you sure you want to delete this donor? (Y/N): ");

                if (confirmed) {
                    dao.saveToFile(donors, FILE_NAME);
                    messageUI.displayValidMessage("Donor removed successfully.");
                    command.pressEnterToContinue();
                } else {
                    donors.add(donorToRemove);
                    messageUI.displayInvalidMessage("Donor removal cancelled.");
                    command.pressEnterToContinue();
                }
            } else {
                messageUI.displayInvalidMessage("Donor ID not found.");
                command.pressEnterToContinue();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error removing donor: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void updateDonorDetails() {
        String donorId = donorMaintenanceUI.getDonorId();
        if (donorId == null) {
            messageUI.displayInvalidMessage("Donor ID cannot be blank.");
            command.pressEnterToContinue();
            return;
        }

        Donor userInputDonor = new Donor(donorId);

        try {
            DoublyLinkedList<Donor> donors = readDonorsFromFileAsDLL();

            Donor donorToUpdate = null;

            for (int i = 0; i < donors.sizeOf(); i++) {
                Donor donor = donors.get(i);
                if (donor.equals(userInputDonor)) {
                    donorToUpdate = donor;
                    break;
                }
            }

            if (donorToUpdate != null) {
                donorMaintenanceUI.displayDonorDetails(donorToUpdate);

                String choice = donorMaintenanceUI.getUpdateChoice();
                switch (choice) {
                    case "1":
                        String newName = donorMaintenanceUI.getUserInput("Enter Donor Name (or 'X' to exit): ", "Error: Donor Name cannot be blank.");
                        donorToUpdate.setDonorName(newName);
                        break;
                    case "2":
                        String newType = donorMaintenanceUI.getUserInputWithRegex("Enter Donor Type (Government - Organization = GO | Government - Individual = GI | Private - Organization = PO | Private - Individual = PI | Public - Organization = BO | Public - Individual = BI or 'X' to exit): ",
                                "Error: Invalid Donor Type. Please enter [GO],[GI],[PO],[PI],[BO] OR [BI].",
                                "^(GO|GI|PO|PI|BO|BI|X)$");
                        donorToUpdate.setDonorType(newType);
                        break;
                    case "3":
                        String newPhoneNum = donorMaintenanceUI.getUserInputWithRegex("Enter Phone Number (or 'X' to exit): ",
                                "Error: Invalid Phone Number. Please enter a 10-digit number.", "\\d{10}");
                        donorToUpdate.setPhoneNum(newPhoneNum);
                        break;
                    case "4":
                        String newAddress = donorMaintenanceUI.getUserInput("Enter Address (or 'X' to exit): ", "Error: Address cannot be blank.");
                        donorToUpdate.setAddress(newAddress);
                        break;
                    case "5":
                        messageUI.displayValidMessage("Return back to Donor menu page...");
                        command.pressEnterToContinue();
                        return;
                    default:
                        messageUI.displayInvalidMessage("Invalid choice.");
                        command.pressEnterToContinue();
                        return;
                }

                dao.saveToFile(donors, FILE_NAME);
                messageUI.displayValidMessage("Donor details updated successfully.");
                System.out.println("\n\nUpdate Version");
                donorMaintenanceUI.displayDonorDetails(donorToUpdate);

                command.pressEnterToContinue();
            } else {
                messageUI.displayInvalidMessage("Donor ID not found.");
                command.pressEnterToContinue();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error updating donor details: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void searchDonor() {
        String donorId = donorMaintenanceUI.getDonorId();

        if (donorId == null || donorId.trim().isEmpty()) {
            messageUI.displayInvalidMessage("Donor ID cannot be blank.");
            command.pressEnterToContinue();
            return;
        }

        try {
            Donor userInputDonor = new Donor(donorId);

            ArrayList<Donor> donors = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseDonorFromParts);

            Donor foundDonor = null;
            for (Donor donor : donors) {
                if (donor.equals(userInputDonor)) {
                    foundDonor = donor;
                    break;
                }
            }

            if (foundDonor != null) {
                System.out.println("\n\nDonor Found: ");
                donorMaintenanceUI.displayDonorDetails(foundDonor);
            } else {
                messageUI.displayInvalidMessage("Donor ID not found.");
            }

            command.pressEnterToContinue();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error searching donor: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void listAllDonorsWithDonations() {
        ArrayList<Donor> donors = readDonorsFromFileAsArrayList();
        ArrayList<Donation> donations = donationMaintenance.readDonationsFromFileAsArrayList();

        if (donors == null) {
            System.out.println("Error: Donors list is null.");
            return;
        }

        if (donations == null) {
            System.out.println("Error: Donations list is null.");
            return;
        }

        for (Donation donation : donations) {
            for (Donor donor : donors) {
                if (donor.getDonorId().equals(donation.getDonorId())) {
                    donor.addDonation(donation);
                }
            }
        }

        donorMaintenanceUI.displayDonorDonationTable(donors, "List All Donors With Donations");
        command.pressEnterToContinue();
    }

    public void filterDonors() {

        String choice = donorMaintenanceUI.getFilterDonorChoice();

        switch (choice) {
            case "1":
                filterDonorByType();
                break;
            case "2":
                filterLast10Donors();
                break;
            case "3":
                filterDonorByFirstAlphabet();
                break;
            case "4":
                filterDonorByAscending();
                break;
            case "5":
                filterDonorByDescending();
                break;
            case "6":
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
                filterDonors();
        }
    }

    private void filterDonorByType() {
        String type = donorMaintenanceUI.getUserInputWithRegex(
                "Enter Donor Type (Government - Organization = GO | Government - Individual = GI | Private - Organization = PO | Private - Individual = PI | Public - Organization = BO | Public - Individual = BI or 'X' to exit): ",
                "Error: Invalid Donor Type. Please enter [GO],[GI],[PO],[PI],[BO] OR [BI].",
                "^(GO|GI|PO|PI|BO|BI|X)$"
        );

        DoublyLinkedList<Donor> donorList = readDonorsFromFileAsDLL();

        DoublyLinkedList<Donor> filteredList = (DoublyLinkedList<Donor>) donorList.where(donor -> donor.getDonorType().equalsIgnoreCase(type));

        if (filteredList.sizeOf() > 0) {
            donorMaintenanceUI.displayDonorReport(filteredList, "Filter Donor Result");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donors found with the specified type.");
            command.pressEnterToContinue();
        }
    }

    private void filterLast10Donors() {
        ArrayStack<Donor> donorStack = readDonorsFromFileAsArrayStack();

        ArrayList<Donor> last10Donors = new ArrayList<>();

        while (!donorStack.isEmpty() && last10Donors.getNumberOfEntries() < 10) {
            last10Donors.add(donorStack.pop());
        }

        if (!last10Donors.isEmpty()) {
            donorMaintenanceUI.displayDonorReport(last10Donors, "Last 10 Donor Registration Records");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donors found.");
            command.pressEnterToContinue();
        }

    }

    private void filterDonorByFirstAlphabet() {
        ArrayList<Donor> donorList = readDonorsFromFileAsArrayList();
        String type = donorMaintenanceUI.getUserInputWithOneCharacter(
                "Enter First Alphabet of Donor Name or 'X' to exit: ",
                "Error: Invalid Donor name. Please enter a valid alphabet.",
                "^[A-Z]$"
        );

        if (type == null) {
            return;
        }

        ArrayList<Donor> filteredDonors = new ArrayList<>();

        for (Donor donor : donorList) {
            if (donor.getDonorName().startsWith(type)) {
                filteredDonors.add(donor);
            }
        }

        if (!filteredDonors.isEmpty()) {
            donorMaintenanceUI.displayDonorReport(filteredDonors, "Donor By First Alphabet");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donors found.");
            command.pressEnterToContinue();
        }
    }

    private void filterDonorByAscending() {
        try {
            DoublyLinkedList<Donor> donors = readDonorsFromFileAsDLL();
            if (donors.sizeOf() > 0) {
                donorMaintenanceUI.displayDonorReport(donors, "All Donors List by Ascending Order");
            } else {
                messageUI.displayInvalidMessage("No Donors available to display.");
            }
            command.pressEnterToContinue();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error listing donors: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    private void filterDonorByDescending() {
        ArrayStack<Donor> donors = readDonorsFromFileAsArrayStack();
        ArrayList<Donor> donorLists = new ArrayList<>();
        while (!donors.isEmpty()) {
            donorLists.add(donors.pop());
        }
        if (!donorLists.isEmpty()) {
            donorMaintenanceUI.displayDonorReport(donorLists, "All Donors List by Descending Order");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No Donors available to display.");
            command.pressEnterToContinue();
        }
    }

    public void generateSummaryReports() {
        ArrayList<Donor> donorList = readDonorsFromFileAsArrayList();

        if (!donorList.isEmpty()) {
            int govOrgNum = 0;
            int govIndNum = 0;
            int priOrgNum = 0;
            int priIndNum = 0;
            int pubOrgNum = 0;
            int pubIndNum = 0;

            for (Donor donor : donorList) {
                switch (donor.getDonorType().toUpperCase()) {
                    case "GO":
                        govOrgNum++;
                        break;
                    case "GI":
                        govIndNum++;
                        break;
                    case "PO":
                        priOrgNum++;
                        break;
                    case "PI":
                        priIndNum++;
                        break;
                    case "BO":
                        pubOrgNum++;
                        break;
                    case "BI":
                        pubIndNum++;
                        break;
                    default:
                        System.out.println("Unknown donor type: " + donor.getDonorType());
                }
            }

            donorMaintenanceUI.displayDonorReport(donorList, "Summary Report");

            System.out.println("Total Government by Organization (GO): " + govOrgNum);
            System.out.println("Total Government by Individual (GI)  : " + govIndNum);
            System.out.println("Total Private by Organization (PO)   : " + priOrgNum);
            System.out.println("Total Private by Individual (PI)     : " + priIndNum);
            System.out.println("Total Public by Organization (BO)    : " + pubOrgNum);
            System.out.println("Total Public by Individual (BI)      : " + pubIndNum);

            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donors found.");
            command.pressEnterToContinue();
        }
    }

    public DoublyLinkedList<Donor> readDonorsFromFileAsDLL() {
        return dao.readTextFile(FILE_NAME, 6, this::parseDonorFromParts);
    }

    public ArrayStack<Donor> readDonorsFromFileAsArrayStack() {
        return dao.readTextFileAsArrayStack(FILE_NAME, 6, this::parseDonorFromParts);
    }

    public ArrayList<Donor> readDonorsFromFileAsArrayList() {
        return dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseDonorFromParts);
    }

    private Donor parseDonorFromParts(String[] parts) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
        String donorId = parts[0];
        String donorName = parts[1];
        String donorType = parts[2];
        String phoneNum = parts[3];
        String address = parts[4];
        String dateString = parts[5];
        Date date = null;
        try {
            date = sdf.parse(dateString);
        } catch (ParseException e) {
            System.err.println("Error parsing date: " + dateString);
        }
        Donor donor = new Donor(donorId, donorName, donorType, phoneNum, address);
        donor.setDate(date);
        return donor;
    }

    public static void donorApplictionRun() {
        DonorMaintenance donorMaintenance = new DonorMaintenance();
        donorMaintenance.runDonorMaintenance();
    }

}
