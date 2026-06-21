package boundary;

import adt.ArrayList;
import adt.DoublyLinkedList;
import entity.CashDonation;
import entity.Donor;
import entity.Donation;
import entity.KindDonation;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import utility.MessageUI;

public class DonorMaintenanceUI {

    private Scanner scanner = new Scanner(System.in);
    private MessageUI messageUI = new MessageUI();
    private Object donation;

    public Scanner getScanner() {
        return scanner;
    }

    public void displayDonorMenu() {
        System.out.println("=======================");
        System.out.println("Donor Management System");
        System.out.println("=======================");
        System.out.println("1. Add Donor");
        System.out.println("2. Remove Donor");
        System.out.println("3. Update Donor Details");
        System.out.println("4. Search Donor");
        System.out.println("5. List All Donors with Donations");
        System.out.println("6. Filter Donors");
        System.out.println("7. Generate Summary Reports");
        System.out.println("8. Exit");
    }

    public int getMenuChoice() {
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        return choice;

    }

    public Donor gatherDonorDetails() {
        String name = getUserInput("Enter Donor Name (or 'X' to exit): ", "Error: Donor Name cannot be blank.");
        if (name == null) {
            return null;
        }

        String type = getUserInputWithRegex("Enter Donor Type (Government - Organization = GO | Government - Individual = GI | Private - Organization = PO | Private - Individual = PI | Public - Organization = BO | Public - Individual = BI or 'X' to exit): ",
                "Error: Invalid Donor Type. Please enter [GO],[GI],[PO],[PI],[BO] OR [BI].",
                "^(GO|GI|PO|PI|BO|BI|X)$");
        if (type == null) {
            return null;
        }

        String phoneNum = getUserInputWithRegex("Enter Phone Number (or 'X' to exit): ", "Error: Invalid Phone Number. Please enter a 10-digit number.", "\\d{10}");
        if (phoneNum == null) {
            return null;
        }

        String address = getUserInput("Enter Address (or 'X' to exit): ", "Error: Address cannot be blank.");
        if (address == null) {
            return null;
        }

        return new Donor(name, type, phoneNum, address);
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

    public String getUserInputWithOneCharacter(String prompt, String errorMessage, String regex) {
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

    public String getDonorId() {
        return getUserInput("Enter Donor ID (or 'X' to exit): ", "Error: Donor ID cannot be blank.");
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

    public void displayDonorDetails(Donor donor) {
        if (donor != null) {
            System.out.println("\n\n==================================");
            System.out.println("Donor Details:");
            System.out.println("ID: " + donor.getDonorId());
            System.out.println("Name: " + donor.getDonorName());
            System.out.println("Type: " + donor.getDonorType());
            System.out.println("Phone Number: " + donor.getPhoneNum());
            System.out.println("Address: " + donor.getAddress());
            System.out.println("Date Register: " + donor.getDate());
            System.out.println("==================================");
        } else {
            messageUI.displayInvalidMessage("Donor not found.");
        }
    }

    public void displayDonorReport(DoublyLinkedList<Donor> donors, String title) {
        if (donors.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("==========================================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Donors: " + donors.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("==========================================================================================================================================================");

            System.out.printf("%-15s %-45s %-12s %-20s %-30s %-20s%n",
                    "Donor ID", "Name", "Type", "Phone Number", "Address", "Register Date");

            System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------");

            for (int i = 0; i < donors.sizeOf(); i++) {
                Donor donor = donors.get(i);

                System.out.printf("%-15s %-45s %-12s %-20s %-30s %-20s%n",
                        donor.getDonorId(),
                        donor.getDonorName(),
                        donor.getDonorType(),
                        donor.getPhoneNum(),
                        donor.getAddress(),
                        donor.getDate() != null ? sdf.format(donor.getDate()) : "N/A");
            }

            System.out.println("==========================================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No donors available to display.");
        }
    }

    public void displayDonorReport(ArrayList<Donor> donors, String title) {
        if (donors.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("==========================================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Donors: " + donors.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("==========================================================================================================================================================");

            System.out.printf("%-15s %-45s %-12s %-20s %-30s %-20s%n",
                    "Donor ID", "Name", "Type", "Phone Number", "Address", "Date");

            System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------");

            for (int i = 1; i <= donors.sizeOf(); i++) {
                Donor donor = donors.getEntry(i);

                System.out.printf("%-15s %-45s %-12s %-20s %-30s %-20s%n",
                        donor.getDonorId(),
                        donor.getDonorName(),
                        donor.getDonorType(),
                        donor.getPhoneNum(),
                        donor.getAddress(),
                        donor.getDate() != null ? sdf.format(donor.getDate()) : "N/A");
            }

            System.out.println("==========================================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No donors available to display.");
        }
    }

    public String getUpdateChoice() {
        System.out.println("Which detail would you like to update?");
        System.out.println("1. Name");
        System.out.println("2. Type");
        System.out.println("3. Phone Number");
        System.out.println("4. Address");
        System.out.println("5. Exit");
        System.out.print("Enter your choice (1-5): ");
        return scanner.nextLine().trim();
    }

    public String getUpdatedValue(String field) {
        System.out.print("Enter new " + field + ": ");
        return scanner.nextLine().trim();
    }

    public String getFilterDonorChoice() {
        System.out.println("Select filter option:");
        System.out.println("1. Filter by Donor Type");
        System.out.println("2. Filter by Last 10 Donors Registered");
        System.out.println("3. Filter by First Alphabet");
        System.out.println("4. Filter by Ascending Order");
        System.out.println("5. Filter by Descending Order");
        System.out.println("6. Exit");
        System.out.print("Enter your choice (1-6): ");
        return scanner.nextLine().trim();
    }

    public void displayDonorDonationTable(ArrayList<Donor> donors, String title) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
        Date date = new Date();
        System.out.println("======================================================================================================================================");
        System.out.println(title.toUpperCase());
        System.out.println("Date: " + sdf.format(date));
        System.out.println("======================================================================================================================================");
        System.out.printf("%-15s %-45s %-15s %-35s %-10s %-15s%n",
                "Donor ID", "Donor Name", "Donation ID", "Date", "Type", "Details");
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------");

        int totalDonations = 0;
        int totalDonors = 0;
        double totalCashDonations = 0;
        int totalKindDonations = 0;

        for (Donor donor : donors) {
            ArrayList<Donation> donations = donor.getDonations();

            if (donations != null && !donations.isEmpty()) {
                totalDonors++;
                for (Donation donation : donations) {
                    String type, details;

                    if (donation instanceof CashDonation) {
                        type = "Cash";
                        double amount = ((CashDonation) donation).getAmount();
                        details = String.format("RM %.2f", amount);
                        totalCashDonations += amount;
                    } else if (donation instanceof KindDonation) {
                        type = "Kind";
                        double quantity = ((KindDonation) donation).getQuantity();
                        details = String.valueOf(quantity);
                        totalKindDonations += quantity;
                    } else {
                        type = "Unknown";
                        details = "N/A";
                    }

                    System.out.printf("%-15s %-45s %-15s %-35s %-10s %-15s%n",
                            donor.getDonorId(), donor.getDonorName(),
                            donation.getDonationId(), sdf.format(donation.getDonationDate()),
                            type, details);

                    totalDonations++;
                }
            }
        }

        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("Total Donors: %d\nTotal Donation: %d\nTotal Cash Donations: RM %.2f\nTotal Kind Donations: %d items%n",
                totalDonors, totalDonations, totalCashDonations, totalKindDonations);
        System.out.println("======================================================================================================================================");
    }

}
