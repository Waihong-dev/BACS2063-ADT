package control;

import adt.ArrayList;
import adt.ArrayStack;
import adt.DoublyLinkedList;
import boundary.DonationMaintenanceUI;
import dao.Dao;
import entity.CashDonation;
import entity.Donation;
import entity.Donee;
import entity.Donor;
import entity.KindDonation;
import utility.Command;
import utility.MessageUI;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.InputMismatchException;

public class DonationMaintenance {

    private static final String FILE_NAME = "src\\dao\\donation.txt";
    private Dao dao = new Dao();
    private MessageUI messageUI = new MessageUI(); // Display UI messages
    private DonationMaintenanceUI donationMaintenanceUI = new DonationMaintenanceUI();
    private Command command = new Command();

    public void runDonationMaintenance() {
        int choice = 0;

        while (true) {
            try {
                messageUI.clearScreen(); // Clear screen
                donationMaintenanceUI.displayDonationMenu();
                choice = donationMaintenanceUI.getMenuChoice();
                switch (choice) {
                    case 1:
                        addDonation();
                        break;
                    case 2:
                        removeDonation();
                        break;
                    case 3:
                        updateDonationDetails();
                        break;
                    case 4:
                        searchDonation();
                        break;
                    case 5:
                         listDonations();
                        break;
                    case 6:
                        filterDonations();
                        break;
                    case 7:
                        generateSummaryReports();
                        break;
                    case 8:
                        listDonationsByDonor();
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
                donationMaintenanceUI.getScanner().nextLine(); // Clear the invalid input
            }
        }
    }

    public void addDonation() {
        try {
            DoneeMaintenance doneeMaintenance = new DoneeMaintenance();
            DonorMaintenance donorMaintenance = new DonorMaintenance();
            ArrayList<Donee> donees = doneeMaintenance.readDoneesFromFileAsArrayList();
            ArrayList<Donor> donors = donorMaintenance.readDonorsFromFileAsArrayList();

            String id = generateDonationId();
            System.out.println("Donation ID: " + id);
            Donation donation = donationMaintenanceUI.gatherDonationDetails();
            if (donation != null) {
                
                String doneeId = donation.getDoneeId();
                String donorId = donation.getDonorId();
                // Check if the doneeId exists in the list of donees
                boolean doneeExists = false;
                boolean donorExists = false;
                for (Donee donee : donees) {
                    if (donee.getDoneeId().equals(doneeId)) {
                        doneeExists = true;
                        break;
                    }
                }
                
                for (Donor donor : donors) {
                    if (donor.getDonorId().equals(donorId)) {
                        donorExists = true;
                        break;
                    }
                }

                // If the doneeId does not exist, show an error message and return
                if (!doneeExists || !donorExists) {
                    messageUI.displayInvalidMessage("Error: Donee or Donor ID does not exist. Please provide a valid Donee or Donor ID.");
                    command.pressEnterToContinue();
                    return;
                }
                
                 

                // If the doneeId does not exist, show an error message and return
               

                donation.setDonationId(id);

                // Read existing donations from the file
                DoublyLinkedList<Donation> donations = readDonationsFromFileAsDLL();
                // Add the new donation to the list
                donations.add(donation);

                // Save the updated list back to the file
                dao.saveToFile(donations, FILE_NAME);

                messageUI.displayValidMessage("Donation added successfully with ID: " + id);
                command.pressEnterToContinue();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error adding donation: " + e.getMessage());
        }
    }


    public String generateDonationId() {
        String lastId = getLastDonationId(); // Fetch the last ID from the file
        if (lastId == null) {
            return "1"; // Start from 1 if no ID exists
        } else {
            int newId = Integer.parseInt(lastId) + 1; // Increment the last ID by 1
            return String.valueOf(newId);
        }
    }

    public String getLastDonationId() {

        DoublyLinkedList<Donation> donations = dao.readTextFile(FILE_NAME, 1, parts -> {
            String donationId = parts[0];

            Donation donation = new Donation();
            donation.setDonationId(donationId); // Only need the ID
            return donation;
        });

        if (donations.sizeOf() == 0) {
            return null;
        }

        int maxId = 0;

        for (int i = 0; i < donations.sizeOf(); i++) {
            Donation donation = donations.get(i);
            try {

                int currentId = Integer.parseInt(donation.getDonationId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                System.out.println("Error parsing Donation ID: " + donation.getDonationId());
            }
        }

        // Return the highest ID as a string
        return String.valueOf(maxId);
    }

    public void removeDonation() {
        String donationId = donationMaintenanceUI.getDonationId();
        if (donationId == null) {
            messageUI.displayInvalidMessage("Donation ID cannot be blank.");
            return; // User chose to exit
        }
        Donation userInputDonation = new Donation(donationId);
        try {
            DoublyLinkedList<Donation> donations = readDonationsFromFileAsDLL();

            Donation donationToRemove = null;
            for (int i = 0; i < donations.sizeOf(); i++) {
                Donation donation = donations.get(i);
                System.out.println("Comparing: " + donation.getDonationId() + " with " + userInputDonation.getDonationId());
                if (donation.equals(userInputDonation)) {
                    
                    donationToRemove = donation;
                    donations.remove(i);
                    break;
                }
            }

            if (donationToRemove != null) {

                donationMaintenanceUI.displayDonationDetails(donationToRemove);

                boolean confirmed = donationMaintenanceUI.getConfirmation("Are you sure you want to delete this donation? (Y/N): ");

                if (confirmed) {
                    dao.saveToFile(donations, FILE_NAME);
                    messageUI.displayValidMessage("Donation removed successfully.");
                    command.pressEnterToContinue();

                } else {
                    donations.add(donationToRemove);
                    messageUI.displayInvalidMessage("Donation removal cancelled.");
                    command.pressEnterToContinue();

                }
            } else {
                messageUI.displayInvalidMessage("Donation ID not found.");
                command.pressEnterToContinue();

            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error removing donation: " + e.getMessage());
            command.pressEnterToContinue();

        }
    }

    public void updateDonationDetails() {
        String donationId = donationMaintenanceUI.getDonationId();
        if (donationId == null) {
            messageUI.displayInvalidMessage("Donation ID cannot be blank.");
            return; // User chose to exit
        }
        Donation userInputDonation = new Donation(donationId);
        try {
            // Read the existing donations from the file
            DoublyLinkedList<Donation> donations = readDonationsFromFileAsDLL();

            // Find the donation with the specified ID
            Donation donationToUpdate = null;

            for (int i = 0; i < donations.sizeOf(); i++) {
                Donation donation = donations.get(i);
                if (donation.equals(userInputDonation)) {
                    donationToUpdate = donation;
                    break;
                }
            }

            if (donationToUpdate != null) {
                donationMaintenanceUI.displayDonationDetails(donationToUpdate);

                String choice = donationMaintenanceUI.getUpdateChoice();
                switch (choice) {
                    case "1":
                        String newDonorId = donationMaintenanceUI.getUpdatedValue("Donor ID");
                        donationToUpdate.setDonorId(newDonorId);
                        break;
                    case "2":
                        String newDoneeId = donationMaintenanceUI.getUpdatedValue("Donee ID");
                        donationToUpdate.setDoneeId(newDoneeId);
                        break;
                   
                    case "3":
                        if (donationToUpdate instanceof CashDonation) {
                            double newAmount = donationMaintenanceUI.getDoubleInput("Enter new Cash Donation Amount: ");
                            ((CashDonation) donationToUpdate).setAmount(newAmount);
                        } else if (donationToUpdate instanceof KindDonation) {
                            
                            double newQuantity = donationMaintenanceUI.getDoubleInput("Enter new Quantity: ");
                            
                            ((KindDonation) donationToUpdate).setQuantity(newQuantity);
                        }
                        break;
                    case "4":
                        messageUI.displayValidMessage("Return back to Donation menu page...");
                        command.pressEnterToContinue();
                        return;
                    default:
                        messageUI.displayInvalidMessage("Invalid choice.");
                        command.pressEnterToContinue();
                        return;
                }

                // Save the updated list back to the file
                dao.saveToFile(donations, FILE_NAME);
                messageUI.displayValidMessage("Donation details updated successfully.");
                System.out.println("\n\nUpdate Version");
                donationMaintenanceUI.displayDonationDetails(donationToUpdate);

                command.pressEnterToContinue();
            } else {
                messageUI.displayInvalidMessage("Donation ID not found.");
                command.pressEnterToContinue();
            }
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error updating donation details: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void searchDonation() {
        String donationId = donationMaintenanceUI.getDonationId();
        if (donationId == null || donationId.trim().isEmpty()) {
            messageUI.displayInvalidMessage("Donation ID cannot be blank.");
            command.pressEnterToContinue();
            return;
        }

        try {
            Donation userInputDonation = new Donation(donationId);
            ArrayList<Donation> donations = dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseDonationFromParts);

         
            Donation foundDonation = null;
            for (Donation donation : donations) {
                if (donation.equals(userInputDonation)) {
                    foundDonation = donation;
                    break;
                }
            }

            if (foundDonation != null) {
                System.out.println("\n\nDonation Found: ");
                donationMaintenanceUI.displayDonationDetails(foundDonation);
                
            } else {
                messageUI.displayInvalidMessage("Donation ID not found.");
            }

            command.pressEnterToContinue();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error searching donation: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void filterDonations() {

        String choice = donationMaintenanceUI.getFilterDonationChoice();

        switch (choice) {
            case "1":
                filterDonationByType();
                break;
            case "2":
                filterLast10Donations();
                break;
            case "3":
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
                filterDonations();  // Recursive call to prompt the user again
        }
    }
     public void listDonations() {

        String choice = donationMaintenanceUI.getListDonationChoice();

        switch (choice) {
            case "1":
                ListDonationByAscending();
                break;
            case "2":
                ListDonationByDescending();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
                listDonations();  // Recursive call to prompt the user again
        }
    }
    
//
    private void filterDonationByType() {
        String type = donationMaintenanceUI.getUserInputWithRegex(
                "Enter Donation Type (Cash = C | Kind = K, or 'X' to exit): ",
                "Error: Invalid Donation Type. Please enter 'C' or 'K'.",
                "[CK]"
        );

        DoublyLinkedList<Donation> donationList = readDonationsFromFileAsDLL();

        // Use where method to filter donations by type
        DoublyLinkedList<Donation> filteredList = (DoublyLinkedList<Donation>) donationList.where(donation -> {
            if (type.equals("C") && donation instanceof CashDonation) {
                return true;
            } else if (type.equals("K") && donation instanceof KindDonation) {
                return true;
            }
            return false;
        });

        if (filteredList.sizeOf() > 0) {
            donationMaintenanceUI.displayDonationReport(filteredList, "Filter Donation Result");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donations found with the specified type.");
            command.pressEnterToContinue();
        }
    }

    

    public void generateSummaryReports() {
        ArrayList<Donation> donationList = readDonationsFromFileAsArrayList();

        if (!donationList.isEmpty()) {
            // Initialize counters for each type of donation
            int cashCount = 0;
            int kindCount = 0;

            // Iterate through the donation list and count each type
            for (Donation donation : donationList) {
                if (donation instanceof CashDonation) {
                    cashCount++;
                } else if (donation instanceof KindDonation) {
                    kindCount++;
                }
            }

            // Display the summary report
            donationMaintenanceUI.displayDonationReport(donationList, "Summary Report");

            // Print the counts for each donation type
            System.out.println("Total Cash Donations: " + cashCount);
            System.out.println("Total Kind Donations: " + kindCount);

            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donations found.");
            command.pressEnterToContinue();
        }
    }

    public DoublyLinkedList<Donation> readDonationsFromFileAsDLL() {
        return dao.readTextFile(FILE_NAME, 6, this::parseDonationFromParts);
    }

    public ArrayStack<Donation> readDonationsFromFileAsArrayStack() {
        return dao.readTextFileAsArrayStack(FILE_NAME, 6, this::parseDonationFromParts);
    }

    public ArrayList<Donation> readDonationsFromFileAsArrayList() {
        return dao.readTextFileAsArrayList(FILE_NAME, 6, this::parseDonationFromParts);
    }

    private Donation parseDonationFromParts(String[] parts) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
        String donationId = parts[0];
        String donorId = parts[1];
        String doneeId = parts[2];
        String dateString = parts[3];
        String type = parts[4];
        String details = parts[5];
        Date date = null;
        try {
            date = sdf.parse(dateString);
        } catch (ParseException e) {
            System.err.println("Error parsing date: " + dateString);
        }

        if (type.equals("Cash")) {  // CashDonation type
            double amount = 0.0;
            amount = Double.parseDouble(details);
            CashDonation cashDonation = new CashDonation(donationId, donorId, doneeId, type, amount);
            cashDonation.setDonationDate(date);
            return cashDonation;
        } else {  // KindDonation type
            double amount = 0.0;
            amount = Double.parseDouble(details);
            KindDonation kindDonation = new KindDonation(donationId, donorId, doneeId, type, amount);
            kindDonation.setDonationDate(date);
            return kindDonation;
        }
    }
    
   
    
    
    private void filterLast10Donations() {
        // Create an ArrayStack to store donations read from the file
        ArrayStack<Donation> donationStack = readDonationsFromFileAsArrayStack();

        // Create an ArrayList to hold the last 10 donations
        ArrayList<Donation> last10Donations = new ArrayList<>();

        // Iterate over the stack to retrieve the last 10 donations
        while (!donationStack.isEmpty() && last10Donations.getNumberOfEntries() < 10) {
            last10Donations.add(donationStack.pop());
        }

        // Display the last 10 donations
        if (!last10Donations.isEmpty()) {
            donationMaintenanceUI.displayDonationReport(last10Donations, "Last 10 Donation Records");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donations found.");
            command.pressEnterToContinue();
        }

    }
    
    public void ListDonationByDescending(){
        ArrayStack<Donation> donations = readDonationsFromFileAsArrayStack();
        ArrayList<Donation> newDonations = new ArrayList<>();
        while (!donations.isEmpty()) {
            newDonations.add(donations.pop());
        }
         if (!newDonations.isEmpty()) {
            donationMaintenanceUI.displayDonationReport(newDonations, "All Donation List by Descending Order");
            command.pressEnterToContinue();
        } else {
            messageUI.displayInvalidMessage("No donations available to display.");
            command.pressEnterToContinue();
        }
        
    }
    
    public void ListDonationByAscending() {
        try {
            // Read the donations from the file as a DoublyLinkedList
            DoublyLinkedList<Donation> donations = readDonationsFromFileAsDLL();

            if (donations.sizeOf() > 0) {
                // Display all the donations using the UI method
                donationMaintenanceUI.displayDonationReport(donations, "All Donations List by Ascending Order");
            } else {
                messageUI.displayInvalidMessage("No donations available to display.");
            }

            command.pressEnterToContinue();
        } catch (Exception e) {
            messageUI.displayInvalidMessage("Error listing donations: " + e.getMessage());
            command.pressEnterToContinue();
        }
    }

    public void listDonationsByDonor() {
        DonorMaintenance donorMaintenance = new DonorMaintenance();
            
            
        String donorId = donationMaintenanceUI.getUserInput("Enter Donor ID to list donations: ", "Error: Donor ID cannot be blank.");
        if (donorId == null) {
            return; // User chose to exit
        }
        DoublyLinkedList<Donation> donations = readDonationsFromFileAsDLL();
        DoublyLinkedList<Donation> filteredDonations = new DoublyLinkedList<>();

        for (int i = 0; i < donations.sizeOf(); i++) {
            Donation donation = donations.get(i);
            if (donation.getDonorId().equalsIgnoreCase(donorId)) {
                filteredDonations.add(donation);
            }
        }

        if (filteredDonations.sizeOf() > 0) {
            ArrayList<Donor> donors = donorMaintenance.readDonorsFromFileAsArrayList();
            String donorName = null;
            for (Donor donor : donors) {
                if (donor.getDonorId().equalsIgnoreCase(donorId)) {
                    donorName = donor.getDonorName();
                    break;
                }
            }
            if (donorName != null) {
                donationMaintenanceUI.displayDonationReport(filteredDonations, 
                    "Donations by Donor ID: " + donorId + "\nName of the Donor: " + donorName);
            } else {
                messageUI.displayInvalidMessage("Donor name not found for Donor ID: " + donorId);
            }
        } else {
            messageUI.displayInvalidMessage("No donations found for Donor ID: " + donorId);
        }
        command.pressEnterToContinue();
    }



    public static void doonationApplicationRun() {
        DonationMaintenance donationMaintenance = new DonationMaintenance();
        donationMaintenance.runDonationMaintenance();
    }
}
