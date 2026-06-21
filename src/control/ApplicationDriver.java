package control;


import java.util.Scanner;


public class ApplicationDriver {


    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("Main Menu:");
            System.out.println("1. Donor Management Subsystem");
            System.out.println("2. Donee Management Subsystem");
            System.out.println("3. Donation Management Subsystem");
            System.out.println("4. Volunteer Management Subsystem");
            System.out.println("5. Event Management Subsystem");
            System.out.println("6. Exit");
            System.out.print("Enter your choice (1-6): ");

            choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    DonorMaintenance.donorApplictionRun();
                    break;
                case 2:
                    DoneeMaintenance.doneeApplictionRun();
                    break;
                case 3:
                    DonationMaintenance.doonationApplicationRun();
                    break;
                case 4:
                    VolunteerMaintenance.volunteerApplictionRun();
                    break;
                case 5:
                    EventMaintenance.eventApplictionRun();
                    break;
                case 6:
                    System.out.println("Exiting...");
                    break;
                default:
                    System.out.println("Invalid choice, please enter a number between 1 and 6.");
                    break;
            }

        } while (choice != 6);

        scanner.close();
    }
}
