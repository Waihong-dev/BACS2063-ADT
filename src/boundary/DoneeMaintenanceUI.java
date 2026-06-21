package boundary;

import adt.ArrayList;
import adt.ArrayStack;
import adt.DoublyLinkedList;
import entity.CashDonation;
import entity.Donation;
import entity.Donee;
import entity.KindDonation;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import utility.Command;
import utility.MessageUI;

public class DoneeMaintenanceUI {

    private Scanner scanner = new Scanner(System.in);
    private MessageUI messageUI = new MessageUI();
    private Command command = new Command();

    public Scanner getScanner() {
        return scanner;
    }

    public void displayDoneeMenu() {
        System.out.println("=======================");
        System.out.println("Donee Management System");
        System.out.println("=======================");
        System.out.println("1. Add Donee");
        System.out.println("2. Remove Donee");
        System.out.println("3. Update Donee Details");
        System.out.println("4. Search Donee");
        System.out.println("5. List All Donees with Donations");
        System.out.println("6. Filter Donees");
        System.out.println("7. Generate Summary Reports");
        System.out.println("8. Exit");
    }

    public int getMenuChoice() {
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        return choice;

    }

    public Donee gatherDoneeDetails() {
        String name = getUserInput("Enter Donee Name (or 'X' to exit): ", "Error: Donee Name cannot be blank.");
        if (name == null) {
            return null;
        }

        String type = getUserInputWithRegex("Enter Donee Type (Individual = I | Organization = O | Family = F, or 'X' to exit): ", "Error: Invalid Donee Type. Please enter 'I', 'O', or 'F'.", "[IOF]");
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

        return new Donee(name, type, phoneNum, address);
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
            command.pressEnterToContinue();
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
            command.pressEnterToContinue();
        }
    }

    public String getDoneeId() {
        return getUserInput("Enter Donee ID (or 'X' to exit): ", "Error: Donee ID cannot be blank.");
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
                command.pressEnterToContinue();
            }
        }
    }

    public void displayDoneeDetails(Donee donee) {
        if (donee != null) {
            System.out.println("\n\n==================================");
            System.out.println("Donee Details:");
            System.out.println("ID: " + donee.getDoneeId());
            System.out.println("Name: " + donee.getDoneeName());
            System.out.println("Type: " + donee.getDoneeType());
            System.out.println("Phone Number: " + donee.getPhoneNum());
            System.out.println("Address: " + donee.getAddress());
            System.out.println("Date Register: " + donee.getDate());
            System.out.println("==================================");
        } else {
            messageUI.displayInvalidMessage("Donee not found.");
        }
    }

    public void displayDoneeReport(ArrayList<Donee> donees, String title) {
        if (donees.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("=========================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Donees: " + donees.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("=========================================================================================================================================");

            System.out.printf("%-15s %-15s %-12s %-20s %-30s %-20s%n",
                    "Donee ID", "Name", "Type", "Phone Number", "Address", "Register Date");

            System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");

            for (Donee donee : donees) {
                System.out.printf("%-15s %-15s %-12s %-20s %-30s %-20s%n",
                        donee.getDoneeId(),
                        donee.getDoneeName(),
                        donee.getDoneeType(),
                        donee.getPhoneNum(),
                        donee.getAddress(),
                        donee.getDate() != null ? sdf.format(donee.getDate()) : "N/A");
            }

            System.out.println("=========================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No donees available to display.");
        }
    }

    public void displayDoneeReport(DoublyLinkedList<Donee> donees, String title) {
        if (donees.sizeOf() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("=========================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Donees: " + donees.sizeOf());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("=========================================================================================================================================");

            System.out.printf("%-15s %-15s %-12s %-20s %-30s %-20s%n",
                    "Donee ID", "Name", "Type", "Phone Number", "Address", "Date");

            System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");

            for (int i = 1; i <= donees.sizeOf(); i++) {
                Donee donee = donees.get(i);

                System.out.printf("%-15s %-15s %-12s %-20s %-30s %-20s%n",
                        donee.getDoneeId(),
                        donee.getDoneeName(),
                        donee.getDoneeType(),
                        donee.getPhoneNum(),
                        donee.getAddress(),
                        donee.getDate() != null ? sdf.format(donee.getDate()) : "N/A");
            }

            System.out.println("=========================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No donees available to display.");
        }
    }

    public void displayDoneeReport(ArrayStack<Donee> donees, String title) {
        if (donees.size() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("=========================================================================================================================================");
            System.out.println(title);
            System.out.println("Total Donees: " + donees.size());
            System.out.println("Date: " + sdf.format(date));
            System.out.println("=========================================================================================================================================");

            System.out.printf("%-15s %-15s %-12s %-20s %-30s %-20s%n",
                    "Donee ID", "Name", "Type", "Phone Number", "Address", "Register Date");

            System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");

            for (Donee donee : donees) {
                System.out.printf("%-15s %-15s %-12s %-20s %-30s %-20s%n",
                        donee.getDoneeId(),
                        donee.getDoneeName(),
                        donee.getDoneeType(),
                        donee.getPhoneNum(),
                        donee.getAddress(),
                        donee.getDate() != null ? sdf.format(donee.getDate()) : "N/A");
            }

            System.out.println("=========================================================================================================================================");
        } else {
            messageUI.displayInvalidMessage("No donees available to display.");
        }
    }

    public void displayDoneeWithDonationMadeByAsc(ArrayList<Donee> doneeList, String title) {
        if (!doneeList.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("===================================================================================================================================================================");
            System.out.println(title);
            System.out.println("Date: " + sdf.format(date));
            System.out.println("===================================================================================================================================================================");

            System.out.printf("%-15s %-15s %-18s %-20s %-30s %-15s %-15s %-20s%n",
                    "Donee ID", "Name", "Donee Type", "Phone Number", "Address", "Donation Type", "Value/Qty", "Donation Date");
            System.out.println("-------------------------------------------------------------------------------------------------------------------------------------------------------------------");

            boolean hasDonation = false;
            double totalCashDonations = 0.0;
            int totalKindDonations = 0;
            int totalDonations = 0;
            int totalDonee = 0;

            for (Donee donee : doneeList) {
                if (donee.getDonations() != null && !donee.getDonations().isEmpty()) {
                    hasDonation = true;
                    totalDonee++;

                    String doneeLine = String.format("%-15s %-15s %-18s %-20s %-30s",
                            donee.getDoneeId(),
                            donee.getDoneeName(),
                            donee.getDoneeType(),
                            donee.getPhoneNum(),
                            donee.getAddress());

                    boolean firstDonation = true;

                    for (Donation donation : donee.getDonations()) {
                        String type;
                        String details;
                        if (donation instanceof CashDonation) {
                            type = "Cash";
                            double amount = ((CashDonation) donation).getAmount();
                            details = String.format("%.2f", amount);
                            totalCashDonations += amount;
                            totalDonations++;
                        } else if (donation instanceof KindDonation) {
                            type = "Kind";
                            int quantity = (int) ((KindDonation) donation).getQuantity();
                            details = String.format("%d", quantity);
                            totalKindDonations += quantity;
                            totalDonations++;
                        } else {
                            type = "Unknown";
                            details = "N/A";
                        }

                        if (firstDonation) {
                            System.out.printf("%s %-15s %-15s %-20s%n",
                                    doneeLine, type, details, sdf.format(donation.getDonationDate()));
                            firstDonation = false;
                        } else {
                            System.out.printf("%-15s %-15s %-18s %-20s %-30s %-15s %-15s %-20s%n",
                                    "", "", "", "", "", type, details, sdf.format(donation.getDonationDate()));
                        }
                    }

                }
            }

            if (!hasDonation) {
                System.out.println("No donees with donations available.");
            } else {
                System.out.println("===================================================================================================================================================================");
                System.out.printf("Total Donees with Donations: %d%n", totalDonee);
                System.out.printf("Total Donations Processed: %d%n", totalDonations);
                System.out.printf("Total Cash Donations: RM %.2f%n", totalCashDonations);
                System.out.printf("Total Kind Donations Quantity: %d%n", totalKindDonations);
                System.out.println("===================================================================================================================================================================");
            }

        } else {
            messageUI.displayInvalidMessage("No donees available to display.");
        }
    }

    public void displayDoneeWithDonationMadeByDesc(ArrayStack<Donee> doneeStack, String title) {
        if (!doneeStack.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
            Date date = new Date();

            System.out.println("===================================================================================================================================================================");
            System.out.println(title);
            System.out.println("Date: " + sdf.format(date));
            System.out.println("===================================================================================================================================================================");

            System.out.printf("%-15s %-15s %-18s %-20s %-30s %-15s %-15s %-20s%n",
                    "Donee ID", "Name", "Donee Type", "Phone Number", "Address", "Donation Type", "Value/Qty", "Donation Date");
            System.out.println("-------------------------------------------------------------------------------------------------------------------------------------------------------------------");

            boolean hasDonation = false;
            double totalCashDonations = 0.0;
            int totalKindDonations = 0;
            int totalDonations = 0;
            int totalDonee = 0;

            while (!doneeStack.isEmpty()) {
                Donee donee = doneeStack.pop();

                if (donee.getDonations() != null && !donee.getDonations().isEmpty()) {
                    hasDonation = true;
                    totalDonee++;

                    String doneeLine = String.format("%-15s %-15s %-18s %-20s %-30s",
                            donee.getDoneeId(),
                            donee.getDoneeName(),
                            donee.getDoneeType(),
                            donee.getPhoneNum(),
                            donee.getAddress());

                    boolean firstDonation = true;

                    for (Donation donation : donee.getDonations()) {
                        String type;
                        String details;
                        if (donation instanceof CashDonation) {
                            type = "Cash";
                            double amount = ((CashDonation) donation).getAmount();
                            details = String.format("%.2f", amount);
                            totalCashDonations += amount;
                            totalDonations++;
                        } else if (donation instanceof KindDonation) {
                            type = "Kind";
                            int quantity = (int) ((KindDonation) donation).getQuantity();
                            details = String.format("%d", quantity);
                            totalKindDonations += quantity;
                            totalDonations++;
                        } else {
                            type = "Unknown";
                            details = "N/A";
                        }

                        if (firstDonation) {
                            System.out.printf("%s %-15s %-15s %-20s%n",
                                    doneeLine, type, details, sdf.format(donation.getDonationDate()));
                            firstDonation = false;
                        } else {
                            System.out.printf("%-15s %-15s %-18s %-20s %-30s %-15s %-15s %-20s%n",
                                    "", "", "", "", "", type, details, sdf.format(donation.getDonationDate()));
                        }
                    }

                }
            }

            if (!hasDonation) {
                System.out.println("No donees with donations available.");
            } else {
                System.out.println("===================================================================================================================================================================");
                System.out.printf("Total Donees with Donations: %d%n", totalDonee);
                System.out.printf("Total Donations Processed: %d%n", totalDonations);
                System.out.printf("Total Cash Donations: RM %.2f%n", totalCashDonations);
                System.out.printf("Total Kind Donations Quantity: %d%n", totalKindDonations);
                System.out.println("===================================================================================================================================================================");
            }

        } else {
            messageUI.displayInvalidMessage("No donees available to display.");
        }
    }

    public String getUserSortingPreference() {
        Scanner scanner = new Scanner(System.in);
        String choice = "";

        while (!choice.equals("1") && !choice.equals("2") && !choice.equals("3")) {
            System.out.println("Please choose sorting order:");
            System.out.println("1. Ascending Order");
            System.out.println("2. Descending Order");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            choice = scanner.nextLine().trim();

            if (!choice.equals("1") && !choice.equals("2") && !choice.equals("3")) {
                messageUI.displayInvalidMessage("Invalid input. Please enter '1', '2', or '3'.");
                command.pressEnterToContinue();
            }
        }
        return choice;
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

    public String getFilterDoneeChoice() {
        System.out.println("Select filter option:");
        System.out.println("1. Filter by Donee Type");
        System.out.println("2. Filter by Recent 10 Donees Registered");
        System.out.println("3. Filter Donee Ascending");
        System.out.println("4. Filter Donee Descending");
        System.out.println("5. Exit");
        System.out.print("Enter your choice (1-3): ");
        return scanner.nextLine().trim();
    }

}
