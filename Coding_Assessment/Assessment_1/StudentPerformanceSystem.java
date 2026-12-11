package Coding_Assessment.Assessment_1;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class StudentPerformanceSystem {

    public record Student(
            String id,
            String name,
            String department,
            int semester,
            int mark1,
            int mark2,
            int mark3
    ) {
        public int totalMarks() {
            return mark1 + mark2 + mark3;
        }

        public double percentage() {
            return totalMarks() / 3.0;
        }
    }

    public static void main(String[] args) {
        // 1. Immutable collection with 10 student records
        List<Student> students = List.of(
                new Student("S101", "Aarav",  "CSE", 4, 88, 92, 85),
                new Student("S102", "Diya",   "ECE", 4, 76, 81, 79),
                new Student("S103", "Rohan",  "CSE", 6, 55, 60, 58),
                new Student("S104", "Meera",  "IT",  2, 91, 89, 94),
                new Student("S105", "Kabir",  "ME",  6, 68, 72, 70),
                new Student("S106", "Sneha",  "ECE", 2, 84, 79, 88),
                new Student("S107", "Vikram", "CSE", 4, 45, 52, 49),
                new Student("S108", "Ananya", "IT",  6, 95, 93, 96),
                new Student("S109", "Karan",  "ME",  4, 62, 58, 65),
                new Student("S110", "Priya",  "ECE", 6, 74, 77, 76)
        );

        // 2. Display all student details
        System.out.println("=== 1. All Student Records ===");
        students.forEach(s -> System.out.printf("%s | %-7s | %-3s | Sem %d | Marks: %d, %d, %d | Total: %d (%.2f%%)%n",
                s.id(), s.name(), s.department(), s.semester(),
                s.mark1(), s.mark2(), s.mark3(), s.totalMarks(), s.percentage()));

        // 3. Filter students who scored > 75% using Predicate + Streams
        Predicate<Student> above75Percent = s -> s.percentage() > 75.0;
        System.out.println("\n=== 2. Students Scoring > 75% ===");
        students.stream()
                .filter(above75Percent)
                .map(s -> String.format("%s - %s (%.2f%%)", s.id(), s.name(), s.percentage()))
                .forEach(System.out::println);

        // 4. Average percentage using mapToDouble() and average()
        double avgPercentage = students.stream()
                .mapToDouble(Student::percentage)
                .average()
                .orElse(0.0);
        System.out.printf("%n=== 3. Overall Average Percentage: %.2f%% ===%n", avgPercentage);

        // 5. Student with highest total marks
        Optional<Student> topper = students.stream()
                .max(Comparator.comparingInt(Student::totalMarks));
        System.out.println("\n=== 4. Topper (Highest Total Marks) ===");
        topper.ifPresentOrElse(
                s -> System.out.printf("%s - %s (%s) | Total: %d (%.2f%%)%n",
                        s.id(), s.name(), s.department(), s.totalMarks(), s.percentage()),
                () -> System.out.println("No students available.")
        );

        // 6. Sort students by total marks (descending) using Comparator
        System.out.println("\n=== 5. Students Sorted by Total Marks (Top to Bottom) ===");
        students.stream()
                .sorted(Comparator.comparingInt(Student::totalMarks).reversed())
                .limit(5)
                .forEach(s -> System.out.printf("%s | %-7s | Total: %d%n", s.id(), s.name(), s.totalMarks()));

        // 7. Optional search handling (found vs unavailable)
        System.out.println("\n=== 6. Optional Student Search ===");
        System.out.println("Search S104: " + findById(students, "S104")
                .map(s -> s.name() + " (" + s.department() + ", " + s.totalMarks() + " marks)")
                .orElse("Student record not available"));
        System.out.println("Search S999: " + findById(students, "S999")
                .map(Student::name)
                .orElse("Student record not available"));

        // 8. Asynchronous Department-Wise Performance Report using CompletableFuture
        System.out.println("\n=== 7. Async Department-Wise Performance Report ===");
        CompletableFuture<String> reportFuture = CompletableFuture.supplyAsync(() -> buildDepartmentReport(students));
        System.out.print(reportFuture.join());
    }

    private static Optional<Student> findById(List<Student> students, String id) {
        return students.stream()
                .filter(s -> s.id().equalsIgnoreCase(id))
                .findFirst();
    }

    private static String buildDepartmentReport(List<Student> students) {
        Map<String, List<Student>> byDept = students.stream()
                .collect(Collectors.groupingBy(Student::department));

        StringBuilder sb = new StringBuilder();
        byDept.forEach((dept, deptStudents) -> {
            double deptAvg = deptStudents.stream()
                    .mapToDouble(Student::percentage)
                    .average()
                    .orElse(0.0);
            long distinctionCount = deptStudents.stream()
                    .filter(s -> s.percentage() > 75.0)
                    .count();
            sb.append(String.format("Dept: %-3s | Students: %d | Avg: %.2f%% | >75%% Count: %d%n",
                    dept, deptStudents.size(), deptAvg, distinctionCount));
        });
        return sb.toString();
    }
}
