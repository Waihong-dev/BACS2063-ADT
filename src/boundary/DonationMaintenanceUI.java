package boundary;

import adt.ArrayList;
import adt.DoublyLinkedList;
import entity.CashDonation;
import entity.Donation;
import entity.KindDonation;
import utility.MessageUI;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class DonationMaintenanceUI {

    private Scanner scanner = new Scanner(System.in);
    private MessageUI messageUI = new MessageUI(); // Display UI messages

    public Scanner getScanner() {
        return scanner;
    }

    public void displayDonationMenu() {
        System.out.println("===========================");
        System.out.println("Donation Management System");
        System.out.println("===========================");
        System.out.println("1. Add Donation");
        System.out.println("2. Remove Donation");
        System.out.println("3. Update Donation Details");
        System.out.println("4. Search Donation");
        System.out.println("5. List All Donations");
        System.out.println("6. Filter Donations");
        System.out.println("7. Generate Summary Reports");
        System.out.println("8. List Donations by Donor"); 
        System.out.println("9. Exit");
    }

    public int getMenuChoice() {
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume newline
        return choice;
    }

    public Donation gatherDonationDetails() {
        String donorId = getUserInput("Enter Donor ID (or 'X' to exit): ", "Error: Donor ID cannot be blank.");
        if (donorId == null) {
            return null;
        }

        String doneeId = getUserInput("Enter Donee ID (or 'X' to exit): ", "Error: Donee ID cannot be blank.");
        if (doneeId == null) {
            return null;
        }

        String donationType = getUserInputWithRegex("Enter Donation Type (Cash = C | Kind = K, or 'X' to exit): ", "Error: Invalid Donation Type. Please enter 'C' or 'K'.", "[CK]");
        if (donationType == null) {
            return null;
        }

        if (donationType.equals("C")) {
            double amount = getDoubleInput("Enter Cash Donation Amount: ");
            return new CashDonation(null, donorId, doneeId, "Cash", amount);
        } else {
            
            int quantity = getIntInput("Enter Item Quantity: ");
            return new KindDonation(null, donorId, doneeId, "Kind", quantity);
        }
    }
    
    

    public String getUserInput(String prompt, String errorMessage) {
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

    public double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                messageUI.displayInvalidMessage("Error: Please enter a valid number.");
            }
        }
    }

    public int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                messageUI.displayInvalidMessage("Error: Please enter a valid integer.");
            }
        }
    }

    public String getDonationId() {
        return getUserInput("Enter Donation ID (or 'X' to exit): ", "Error: Donation ID cannot be blank.");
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

    public void displayDonationDetails(Donation donation) {
        if (donation != null) {
            System.out.println("\n\n==============================");
            System.out.println("Donation Details:");
            System.out.println("ID: " + donation.getDonationId());
            System.out.println("Donor ID: " + donation.getDonorId());
            System.out.println("Donee ID: " + donation.getDoneeId());
            System.out.println("Date: " + donation.getDonationDate());

            if (donation instanceof CashDonation) {
                System.out.println("Type: Cash");
                System.out.println("Amount: " + String.format("%.2f", ((CashDonation) donation).getAmount()));
            } else if (donation instanceof KindDonation) {
                System.out.println("Type: Kind");
                
                System.out.println("Quantity: " + String.format("%d", (int) ((KindDonation) donation).getQuantity()));
            }
            System.out.println("==============================");
        } else {
            messageUI.displayInvalidMessage("Donation not found.");
        }
    }

    public void displayDonationReport(DoublyLinkedList<Donation> donations, String title) {
        if (donations.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("=====================================================================");
            System.out.println(title);
            System.out.println("Total Donations: " + donations.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("=====================================================================");

            System.out.printf("%-15s %-15s %-15s %-15s %-15s %-20s%n",
                    "Donation ID", "Donor ID", "Donee ID", "Type", "Amount/Qty", "Date");

            System.out.println("---------------------------------------------------------------------");

            for (int i = 0; i < donations.sizeOf(); i++) {
                Donation donation = donations.get(i);

                String type, details;
                if (donation instanceof CashDonation) {
                    type = "Cash";
                    details = String.format("%.2f", ((CashDonation) donation).getAmount());
                } else {
                    type = "Kind";
                    details = String.format("%d", (int) ((KindDonation) donation).getQuantity());
                }

                System.out.printf("%-15s %-15s %-15s %-15s %-15s %-20s%n",
                        donation.getDonationId(),
                        donation.getDonorId(),
                        donation.getDoneeId(),
                        type,
                        details,
                        sdf.format(donation.getDonationDate()));
            }

            System.out.println("=====================================================================");
        } else {
            messageUI.displayInvalidMessage("No donations available to display.");
        }
    }

    
    
    
    public void displayDonationReport(ArrayList<Donation> donations, String title) {
        if (donations.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("=====================================================================");
            System.out.println(title);
            System.out.println("Total Donations: " + donations.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("=====================================================================");

            System.out.printf("%-15s %-15s %-15s %-15s %-15s %-20s%n",
                    "Donation ID", "Donor ID", "Donee ID", "Type", "Amount/Quantity", "Date");

            System.out.println("---------------------------------------------------------------------");

            for (int i = 1; i <= donations.sizeOf(); i++) {
                Donation donation = donations.getEntry(i);

                String type, details;
                if (donation instanceof CashDonation) {
                    type = "Cash";
                    details = String.format("%.2f", ((CashDonation) donation).getAmount());
                } else {
                    type = "Kind";
                    details = String.format("%d", (int) ((KindDonation) donation).getQuantity());
                }

                System.out.printf("%-15s %-15s %-15s %-15s %-15s %-20s%n",
                        donation.getDonationId(),
                        donation.getDonorId(),
                        donation.getDoneeId(),
                        type,
                        details,
                        sdf.format(donation.getDonationDate()));
            }

            System.out.println("=====================================================================");
        } else {
            messageUI.displayInvalidMessage("No donations available to display.");
        }
    }

    public String getUpdateChoice() {
        System.out.println("Which detail would you like to update?");
        System.out.println("1. Donor ID");
        System.out.println("2. Donee ID");
        
        System.out.println("3. Amount/Quantity");
        System.out.println("4. Exit");
        System.out.print("Enter your choice (1-4): ");
        return scanner.nextLine().trim();
    }

    public String getUpdatedValue(String field) {
        System.out.print("Enter new " + field + ": ");
        return scanner.nextLine().trim();
    }

    public String getFilterDonationChoice() {
        System.out.println("Select filter option:");
        System.out.println("1. Filter by Donation Type (Cash/Kind)");
        System.out.println("2. Filter by Last 10 Donations");
        System.out.println("3. Exit");
        System.out.print("Enter your choice (1-3): ");
        return scanner.nextLine().trim();
    }
    
    public String getListDonationChoice(){
        System.out.println("Select List option:");
        System.out.println("1. Acsending Order");
        System.out.println("2. Descending Order");
        System.out.print("Enter your choice (1-2): ");
        return scanner.nextLine().trim();
    }
}
