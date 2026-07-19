import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * StudentGradeManager
 * -------------------
 * A console-based Java program to input and manage student grades.
 * Features:
 *   - Add student records (name + score) using an ArrayList
 *   - Calculate average, highest, and lowest scores
 *   - Display a formatted summary report of all students
 *   - Basic input validation
 */
public class StudentGradeManager {

    // Simple data class representing one student's record
    static class Student {
        String name;
        double score;

        Student(String name, double score) {
            this.name = name;
            this.score = score;
        }
    }

    private final List<Student> students = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        StudentGradeManager app = new StudentGradeManager();
        app.run();
    }

    private void run() {
        boolean running = true;
        System.out.println("=========================================");
        System.out.println("   STUDENT GRADE MANAGEMENT SYSTEM");
        System.out.println("=========================================");

        while (running) {
            printMenu();
            int choice = readIntChoice();

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    showStatistics();
                    break;
                case 4:
                    showSummaryReport();
                    break;
                case 5:
                    removeStudent();
                    break;
                case 0:
                    running = false;
                    System.out.println("Exiting program. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please choose a number from the menu.\n");
            }
        }
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println("1. Add student grade");
        System.out.println("2. View all students");
        System.out.println("3. Show statistics (avg / highest / lowest)");
        System.out.println("4. Display summary report");
        System.out.println("5. Remove a student");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    // ---------- Core Operations ----------

    private void addStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty. Student not added.\n");
            return;
        }

        double score = readValidScore();
        students.add(new Student(name, score));
        System.out.printf("Added: %s (%.2f)%n%n", name, score);
    }

    private void viewAllStudents() {
        if (students.isEmpty()) {
            System.out.println("\nNo student records yet.\n");
            return;
        }
        System.out.println("\n---- All Students ----");
        System.out.printf("%-4s %-20s %-8s%n", "No.", "Name", "Score");
        System.out.println("----------------------------------");
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            System.out.printf("%-4d %-20s %-8.2f%n", i + 1, s.name, s.score);
        }
        System.out.println();
    }

    private void showStatistics() {
        if (students.isEmpty()) {
            System.out.println("\nNo data available to calculate statistics.\n");
            return;
        }

        double sum = 0;
        Student highest = students.getFirst();
        Student lowest = students.getFirst();

        for (Student s : students) {
            sum += s.score;
            if (s.score > highest.score) highest = s;
            if (s.score < lowest.score) lowest = s;
        }

        double average = sum / students.size();

        System.out.println("\n---- Statistics ----");
        System.out.printf("Total Students : %d%n", students.size());
        System.out.printf("Average Score  : %.2f%n", average);
        System.out.printf("Highest Score  : %.2f (%s)%n", highest.score, highest.name);
        System.out.printf("Lowest Score   : %.2f (%s)%n%n", lowest.score, lowest.name);
    }

    private void showSummaryReport() {
        if (students.isEmpty()) {
            System.out.println("\nNo data available to generate a report.\n");
            return;
        }

        double sum = 0;
        Student highest = students.getFirst();
        Student lowest = students.getFirst();

        for (Student s : students) {
            sum += s.score;
            if (s.score > highest.score) highest = s;
            if (s.score < lowest.score) lowest = s;
        }
        double average = sum / students.size();

        System.out.println("\n===================================");
        System.out.println("        STUDENT SUMMARY REPORT");
        System.out.println("===================================");
        System.out.printf("%-4s %-20s %-8s %-6s%n", "No.", "Name", "Score", "Grade");
        System.out.println("-----------------------------------");
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            System.out.printf("%-4d %-20s %-8.2f %-6s%n",
                    i + 1, s.name, s.score, letterGrade(s.score));
        }
        System.out.println("-----------------------------------");
        System.out.printf("Average Score : %.2f%n", average);
        System.out.printf("Highest Score : %.2f (%s)%n", highest.score, highest.name);
        System.out.printf("Lowest Score  : %.2f (%s)%n", lowest.score, lowest.name);
        System.out.println("===================================\n");
    }

    private void removeStudent() {
        if (students.isEmpty()) {
            System.out.println("\nNo students to remove.\n");
            return;
        }
        viewAllStudents();
        System.out.print("Enter the number of the student to remove (0 to cancel): ");
        int index = readIntChoice();
        if (index == 0) {
            System.out.println("Cancelled.\n");
            return;
        }
        if (index < 1 || index > students.size()) {
            System.out.println("Invalid selection.\n");
            return;
        }
        Student removed = students.remove(index - 1);
        System.out.printf("Removed: %s%n%n", removed.name);
    }

    // ---------- Input Helpers ----------

    private int readIntChoice() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid whole number: ");
            }
        }
    }

    private double readValidScore() {
        while (true) {
            System.out.print("Enter score (0-100): ");
            String line = scanner.nextLine().trim();
            try {
                double score = Double.parseDouble(line);
                if (score < 0 || score > 100) {
                    System.out.println("Score must be between 0 and 100.");
                    continue;
                }
                return score;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String letterGrade(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

}