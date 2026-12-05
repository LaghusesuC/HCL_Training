import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) {

        // Student collection
        List<Student> students = List.of(
                new Student("S001", "Arun", 85),
                new Student("S002", "Bala", 42),
                new Student("S003", "Charan", 67),
                new Student("S004", "Divya", 91),
                new Student("S005", "Eswar", 50),
                new Student("S006", "Farah", 38),
                new Student("S007", "Gokul", 76),
                new Student("S008", "Harini", 59),
                new Student("S009", "Irfan", 100),
                new Student("S010", "Jaya", 47));

        // 1. Streams API

        long passedCount = students.stream()
                .filter(s -> s.getMarks() >= 50)
                .count();

        int highestMark = students.stream()
                .mapToInt(Student::getMarks)
                .max()
                .orElse(0);

        double averageMark = students.stream()
                .mapToInt(Student::getMarks)
                .average()
                .orElse(0.0);

        System.out.println("Passed Students: " + passedCount);
        System.out.println("Highest Mark: " + highestMark);
        System.out.println("Average Mark: " + averageMark);

        // 2. Optional - Student Search

        String searchId = "S005";

        Optional<Student> result = students.stream()
                .filter(s -> s.getStudentId().equals(searchId))
                .findFirst();

        result.ifPresentOrElse(
                s -> System.out.println(
                        "Student Found: " + s.getName()
                                + " - " + s.getMarks()),
                () -> System.out.println("Student Not Found"));

        // 3. Switch Expression - Grade Calculation

        System.out.println("\nStudent Grades:");

        for (Student s : students) {
            System.out.println(
                    s.getName() + " : " + grade(s.getMarks()));
        }

        // 4. Text Block - Student Report

        String reportRows = students.stream()
                .map(s -> String.format(
                        "%-6s %-12s %5d %5s",
                        s.getStudentId(),
                        s.getName(),
                        s.getMarks(),
                        grade(s.getMarks())))
                .collect(Collectors.joining("\n"));

        String report = """
                ==========================================
                         STUDENT MARKS REPORT
                ==========================================
                ID     NAME          MARKS GRADE
                ------------------------------------------
                %s
                ------------------------------------------
                Total Students: %d
                ==========================================
                """.formatted(reportRows, students.size());

        System.out.println("\n" + report);
    }

    // Switch Expression
    public static String grade(int marks) {

        return switch (marks / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }
}