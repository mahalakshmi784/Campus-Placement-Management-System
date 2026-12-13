package com.codegnan.app.cpms;

import com.codegnan.app.cpms.service.PlacementService;
import com.codegnan.app.cpms.util.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
            return;
        }

        Scanner sc = new Scanner(System.in);
        PlacementService service = new PlacementService();
        boolean running = true;

        while (running) {
            System.out.println("\n===== CAMPUS PLACEMENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Register Student");
            System.out.println("2. Admin Menu");
            System.out.println("3. Student Menu");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                System.out.print("Enter student name: ");
                String name = sc.nextLine().trim();
                System.out.print("Enter department: ");
                String department = sc.nextLine().trim();
                int[] marks = new int[6];
                for (int i = 0; i < 6; i++) {
                    System.out.print("Enter semester " + (i + 1) + " percentage: ");
                    marks[i] = sc.nextInt();
                }
                sc.nextLine();
                System.out.print("Enter skills separated by commas: ");
                String skillInput = sc.nextLine();
                service.registerStudent(name, department, marks, skillInput);

            } else if (choice == 2) {
                boolean adminRunning = true;
                while (adminRunning) {
                    System.out.println("\n===== ADMIN MENU =====");
                    System.out.println("Admin ID: 0 - College Admin");
                    System.out.println("1. View All Students");
                    System.out.println("2. Add a Job");
                    System.out.println("3. View All Jobs");
                    System.out.println("4. View All Applications");
                    System.out.println("5. Update Application Status");
                    System.out.println("6. View Reports");
                    System.out.println("0. Back to Main Menu");
                    System.out.print("Enter admin choice: ");
                    int adminChoice = sc.nextInt();
                    sc.nextLine();

                    switch (adminChoice) {
                        case 1 -> service.viewAllStudents();
                        case 2 -> {
                            System.out.println("\n===== ADD JOB =====");
                            System.out.print("Company Name: ");
                            String company = sc.nextLine().trim();
                            System.out.print("Job Title: ");
                            String title = sc.nextLine().trim();
                            System.out.print("Minimum Average Percentage: ");
                            double min = sc.nextDouble();
                            sc.nextLine();
                            service.addJob(company, title, min);
                        }
                        case 3 -> service.viewJobs(true);
                        case 4 -> service.viewAllApplications();
                        case 5 -> {
                            System.out.print("Enter Application ID: ");
                            int appId = sc.nextInt();
                            System.out.println("1. SELECTED\n2. REJECTED");
                            System.out.print("Choose status: ");
                            int statusChoice = sc.nextInt();
                            sc.nextLine();
                            service.updateApplicationStatus(appId, statusChoice);
                        }
                        case 6 -> service.viewReports();
                        case 0 -> adminRunning = false;
                        default -> System.out.println("Invalid admin choice.");
                    }
                }

            } else if (choice == 3) {
                System.out.print("Enter your Student ID: ");
                int studentId = sc.nextInt();
                sc.nextLine();
                if (!service.checkStudentExists(studentId)) {
                    System.out.println("Student not found!");
                    continue;
                }

                boolean studentRunning = true;
                while (studentRunning) {
                    System.out.println("\n===== STUDENT MENU =====");
                    System.out.println("1. View My Profile");
                    System.out.println("2. View Jobs");
                    System.out.println("3. Apply for a Job");
                    System.out.println("4. View My Applications");
                    System.out.println("0. Back to Main Menu");
                    System.out.print("Enter student choice: ");
                    int studentChoice = sc.nextInt();
                    sc.nextLine();

                    switch (studentChoice) {
                        case 1 -> service.viewProfile(studentId);
                        case 2 -> service.viewJobs(false);
                        case 3 -> {
                            System.out.print("Enter Job ID: ");
                            int jobId = sc.nextInt();
                            sc.nextLine();
                            service.applyForJob(studentId, jobId);
                        }
                        case 4 -> service.viewStudentApplications(studentId);
                        case 0 -> studentRunning = false;
                        default -> System.out.println("Invalid student choice.");
                    }
                }

            } else if (choice == 0) {
                System.out.println("Thank you for using CPMS!");
                running = false;
            } else {
                System.out.println("Invalid choice!");
            }
        }
        sc.close();
    }
}