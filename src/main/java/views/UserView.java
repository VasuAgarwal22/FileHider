package views;

import DAO.DataDAO;
import model.Data;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class UserView {
    private final String email;

    public UserView(String email) {
        this.email = email;
    }

    public void home() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=============================");
            System.out.println("Welcome : " + this.email);
            System.out.println("0 ➤ Exit");
            System.out.println("1 ➤ Show all hidden files");
            System.out.println("2 ➤ Hide a new file");
            System.out.println("3 ➤ Reveal a hidden file");
            System.out.println("=============================");
            System.out.print("Enter your choice: ");

            int ch;
            try {
                ch = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println(" Invalid input. Please enter a number.");
                continue;
            }

            switch (ch) {
                // ---------------- SHOW ALL FILES ----------------
                case 1 -> {
                    try {
                        List<Data> files = DataDAO.getAllFiles(this.email);
                        if (files.isEmpty()) {
                            System.out.println(" No hidden files found for your account.");
                        } else {
                            System.out.println("\n Hidden Files List:");
                            System.out.println("ID\tFile Name\tPath");
                            for (Data file : files) {
                                System.out.println(file.getId() + "\t" + file.getFileName() + "\t" + file.getPath());
                            }
                        }
                    } catch (SQLException e) {
                        System.out.println(" Error fetching files: " + e.getMessage());
                    }
                }

                // ---------------- HIDE NEW FILE ----------------
                case 2 -> {
                    System.out.print("Enter the full path of the file to hide: ");
                    String path = sc.nextLine();
                    File f = new File(path);

                    if (!f.exists()) {
                        System.out.println(" File not found at path: " + path);
                        break;
                    }

                    // Create Data object properly (name, path, email)
                    Data file = new Data(f.getName(),f.getPath() , this.email);

                    try {
                        int result = DataDAO.hide(file);
                        if (result > 0) {
                            System.out.println(" File hidden successfully: " + f.getName());
                        } else {
                            System.out.println(" Failed to hide the file.");
                        }
                    } catch (SQLException | IOException e) {
                        System.out.println(" Error hiding file: " + e.getMessage());
                    }
                }

                // ---------------- REVEAL FILE ----------------
                case 3 -> {
                    try {
                        List<Data> files = DataDAO.getAllFiles(this.email);
                        if (files.isEmpty()) {
                            System.out.println(" You have no hidden files.");
                            break;
                        }

                        System.out.println("\n Hidden Files:");
                        System.out.println("ID\tFile Name\tPath");
                        for (Data file : files) {
                            System.out.println(file.getId() + "\t" + file.getFileName() + "\t" + file.getPath());
                        }

                        System.out.print("\nEnter the ID of the file to reveal: ");
                        int id = Integer.parseInt(sc.nextLine());

                        boolean exists = files.stream().anyMatch(f -> f.getId() == id);

                        if (exists) {
                            boolean success = DataDAO.unhide(this.email, id);
                            if (success) {
                                System.out.println(" File successfully revealed!");
                            } else {
                                System.out.println(" Could not reveal the file.");
                            }
                        } else {
                            System.out.println("️ Invalid ID. Please choose a valid one from the list.");
                        }
                    } catch (SQLException | IOException e) {
                        System.out.println(" Error revealing file: " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println(" Invalid input. Please enter a valid number.");
                    }
                }

                // ---------------- EXIT ----------------
                case 0 -> {
                    System.out.println(" Exiting... Goodbye!");
                    System.exit(0);
                }

                // ---------------- INVALID CHOICE ----------------
                default -> System.out.println(" Invalid choice. Please select 0–3.");
            }
        }
    }
}


