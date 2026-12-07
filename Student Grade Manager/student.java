
import java.util.HashMap;
import java.util.Map;

public class student {

    private int id;
    private String name;
    private HashMap<String, Double> grades;

    public student(int id, String name) {
        this.id = id;
        this.name = name;
        grades = new HashMap<>();
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public HashMap<String, Double> getGrades() {
        return grades;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Record marks with validation
    public void setGrade(String subject, double marks) {
        if (marks >= 0 && marks <= 100) {
            grades.put(subject, marks);
        } else {
            System.out.println("Marks must be between 0 and 100.");
        }
    }

    // Calculate average
    public double getAverage() {
        if (grades.isEmpty()) {
            return 0;
        }

        double total = 0;

        for (double marks : grades.values()) {
            total += marks;
        }

        return total / grades.size();
    }

    // Calculate GPA
    public double getGPA() {
        return getAverage() / 25.0;
    }

    // Display student information
    public void display() {
        System.out.println("\nStudent ID: " + id);
        System.out.println("Name: " + name);

        if (grades.isEmpty()) {
            System.out.println("No grades recorded.");
        } else {
            for (Map.Entry<String, Double> entry : grades.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue());
            }

            System.out.printf("Average: %.2f%%\n", getAverage());
            System.out.printf("GPA: %.2f / 4.00\n", getGPA());
        }
    }
}
