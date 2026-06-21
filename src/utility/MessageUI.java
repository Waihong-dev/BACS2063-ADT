package utility;

/**
 *
 * @author Chew Lip Sin
 */
public class MessageUI {

    public static void displayInvalidMessage(String message) {
        printFormattedText(message + "\n", ConsoleColor.RED);
    }

    public static void displayValidMessage(String message) {
        printFormattedText(message + "\n", ConsoleColor.GREEN);
    }

    public static void displayInvalidChoiceMessage() {
        printFormattedText("Invalid choice. Please try again.\n", ConsoleColor.RED);
    }

    public static void displayInvalidChoiceIntegerMessage() {
        printFormattedText("Invalid input. Please enter a number.\n", ConsoleColor.RED);
    }

    public static void displayExitMessage() {
        printFormattedText("\nExiting system...", ConsoleColor.GREEN);

    }

    public static void displayInvalidFormat() {
        printFormattedText("Your input is not in correct format: ", ConsoleColor.RED);
    }

    public static void printFormattedText(String text, ConsoleColor color) {
        System.out.print(color + text + ConsoleColor.RESET);
    }

    public static void displayNotFoundMessage() {
        printFormattedText("The result has not found!\n", ConsoleColor.YELLOW);
    }

    public static void displayFoundMessage(String val) {
        printFormattedText("The result " + val + " has found!\n", ConsoleColor.GREEN);
    }

    public static void displayAskAgainMessage(String val) {
        printFormattedText("Do you want to " + val + " again?(1 is Yes and 0 is No): ", ConsoleColor.BRIGHTBLUE);
    }

    public void clearScreen() {
        System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n");
    }
}
