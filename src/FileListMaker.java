import javax.swing.*;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.*;

public class FileListMaker {

    static boolean isModified = false;
    static String fileName = "";
    static boolean done = false;

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        ArrayList<String> list = new ArrayList<>();

        while (!done) {
            displayMenu();
            displayList(list);
            System.out.println();
            String choice = SafeInput.getRegExString(in, "Enter a command [AaDdIiVvOoSsCcMmQq]: ", "[AaDdIiVvOoSsCcMmQq]");


            if (choice.equalsIgnoreCase("A")) {
                addItem(list, in);
            } else if (choice.equalsIgnoreCase("D")) {
                deleteItem(list, in);
            } else if (choice.equalsIgnoreCase("I")) {
                insertItem(list, in);
            } else if (choice.equalsIgnoreCase("V")) {
                displayList(list);
            } else if (choice.equalsIgnoreCase("Q")) {
                done = quit(list, in);
            } else if (choice.equalsIgnoreCase("S")) {
                saveFile(list, in);
            } else if (choice.equalsIgnoreCase("C")) {
                clearList(list, in);
            } else if (choice.equalsIgnoreCase("M")) {
                moveItem(list, in);
            } else if (choice.equalsIgnoreCase("O")) {
                openFile(list, in);
            } else {
                System.out.println("Invalid choice. Please input [AaDdIiVvOoSsCcMmQq] ");
            }
        }
    }
    private static void displayMenu() {
        System.out.println("List Maker Menu:");
        System.out.println("A - Add || D - Delete || I - Insert || V - View");
        System.out.println("O - Open || S - Save || C - Clear || M - Move || Q - Quit");
    }

    private static void displayList(ArrayList<String> list) {
        System.out.println("\nList:");
        for (int i = 0; i < list.size(); i++) {
            System.out.printf("%d: %s%n", i, list.get(i));
        }
    }

    private static void addItem(ArrayList<String> list, Scanner in) {
        String item = SafeInput.getNonZeroLenString(in, "Enter an item: ");
        list.add(item);
        isModified = true;
        System.out.println("New Item: " + item + " has been added!");
    }

    private static void deleteItem(ArrayList<String> list, Scanner in) {
        int index = SafeInput.getRangeInt(in, "Enter item number to delete: ", 0, list.size() -1);
        list.remove(index);
        isModified = true;
    }

    private static void insertItem(ArrayList<String> list, Scanner in) {
        String item = SafeInput.getNonZeroLenString(in, "Insert an item: ");
        int index = SafeInput.getRangeInt(in, "Enter location to insert item: ", 0, list.size());
        list.add(index, item);
        isModified = true;
        System.out.println("New Item: " + item + " has been inserted!");
    }

    private static void moveItem(ArrayList<String> list, Scanner in) {
        if (list.size() < 2) {
            System.out.println("Two items required to move!");
            return;
        }
        int fromIndex = SafeInput.getRangeInt(in, "Enter item number to move: ", 0, list.size() -1);
        int toIndex = SafeInput.getRangeInt(in, "Enter new position: ", 0, list.size() -1);
        String item = list.remove(fromIndex);
        list.add(toIndex, item);
        isModified = true;
        System.out.println("Moved: " + item);
    }

    private static void openFile(ArrayList<String> list, Scanner in) {
        if (isModified) {
            boolean saveFirst = SafeInput.getYNConfirm(in, "You have unsaved changes. Save before loading?");
            if (saveFirst) saveFile(list, in);
        }

        fileName = SafeInput.getNonZeroLenString(in, "Enter file name to open: ") + ".txt";
        try (Scanner fileScanner = new Scanner(new File(fileName))) {
            list.clear();
            while (fileScanner.hasNextLine()) {
                list.add(fileScanner.nextLine());
            }
            isModified = false;
            System.out.println("Loaded from " + fileName);
        } catch (IOException e) {
            System.out.println("Error opening file: " + e.getMessage());
        }
    }

    private static void saveFile(ArrayList<String> list, Scanner in) {
        if (fileName.isEmpty()) {
            fileName = SafeInput.getNonZeroLenString(in, "Enter file name to save: ") + ".txt";
        }
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            for (String item : list) {
                out.println(item);
            }
            isModified = false;
            System.out.println("Saved to " + fileName);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    private static void clearList(ArrayList<String> list, Scanner in) {
        boolean confirm = SafeInput.getYNConfirm(in, "Are you sure you want to clear the list?");
        if (confirm) {
            list.clear();
            isModified = true;
            System.out.println("List cleared!");
        }
    }

    private static boolean quit(ArrayList<String> list, Scanner in) {
        if (isModified) {
            boolean saveFirst = SafeInput.getYNConfirm(in, "You have unsaved changes. Save before quitting?");
            if (saveFirst) saveFile(list, in);
        }
        return SafeInput.getYNConfirm(in, "Are you sure you want to quit?");
    }
}