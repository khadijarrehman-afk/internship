
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Collections;

public class GradeManager {

    static ArrayList<student> students = new ArrayList<>();
    static Scanner input = new Scanner(System.in);

    // Add student
    public static void addStudent() {

        System.out.print("Enter Student ID: ");
        int id = input.nextInt();
        input.nextLine();

        System.out.print("Enter Student Name: ");
        String name = input.nextLine();

        student s = new student(id, name);
        students.add(s);

        System.out.println("Student added successfully!");
    }

    // Find student
    public static student findStudent(int id) {

        for (student s : students) {
            if (s.getId() == id) {
                return s;
            }
        }

        return null;
    }

    // Record marks
    public static void recordMarks() {

        System.out.print("Enter Student ID: ");
        int id = input.nextInt();
        input.nextLine();

        student s = findStudent(id);

        if (s == null) {
            System.out.println("Student not found!");
            return;
        }

        System.out.print("Enter Subject Name: ");
        String subject = input.nextLine();

        System.out.print("Enter Marks (0-100): ");
        double marks = input.nextDouble();

        s.setGrade(subject, marks);
    }

    // Display all students
    public static void displayStudents() {

        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }

        for (student s : students) {
            s.display();
            System.out.println("-------------------------");
        }
    }

    // Calculate class average
    public static void classAverage() {

        double total = 0;
        int count = 0;

        for (student s : students) {
            if (!s.getGrades().isEmpty()) {
                total += s.getAverage();
                count++;
            }
        }

        if (count == 0) {
            System.out.println("No grades available.");
        } else {
            System.out.printf("Class Average: %.2f%%\n",
                    total / count);
        }
    }

    // Calculate class median
    public static void classMedian() {

        ArrayList<Double> averages = new ArrayList<>();

        for (student s : students) {
            if (!s.getGrades().isEmpty()) {
                averages.add(s.getAverage());
            }
        }

        if (averages.isEmpty()) {
            System.out.println("No grades available.");
            return;
        }

        Collections.sort(averages);

        int n = averages.size();
        double median;

        if (n % 2 == 0) {
            median = (averages.get(n / 2)
                    + averages.get(n / 2 - 1)) / 2;
        } else {
            median = averages.get(n / 2);
        }

        System.out.printf("Class Median: %.2f%%\n", median);
    }

    // Main menu
    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== STUDENT GRADE MANAGER =====");
            System.out.println("1. Add Student");
            System.out.println("2. Record Marks");
            System.out.println("3. Display Report Cards");
            System.out.println("4. Class Average");
            System.out.println("5. Class Median");
            System.out.println("6. Exit");

            System.out.print("Enter your choice: ");
            choice = input.nextInt();

            switch (choice) {

                case 1:
                    addStudent();
                    break;

                case 2:
                    recordMarks();
                    break;

                case 3:
                    displayStudents();
                    break;

                case 4:
                    classAverage();
                    break;

                case 5:
                    classMedian();
                    break;

                case 6:
                    System.out.println("Program ended.");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);

        input.close();
    }
}
