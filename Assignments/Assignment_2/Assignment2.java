package Assignments.Assignment_2;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Assignment2 {

        public record Student(String id, String name, int marks) {
        }

        public static void main(String[] args) {
                List<Student> students = List.of(
                                new Student("S101", "Aarav", 92),
                                new Student("S102", "Diya", 78),
                                new Student("S103", "Rohan", 45),
                                new Student("S104", "Meera", 85),
                                new Student("S105", "Kabir", 50),
                                new Student("S106", "Sneha", 38),
                                new Student("S107", "Vikram", 68),
                                new Student("S108", "Ananya", 95),
                                new Student("S109", "Karan", 49),
                                new Student("S110", "Priya", 73));

                // 1. Stream pipeline: passed count, highest mark, average mark
                long passedCount = students.stream()
                                .filter(s -> s.marks() >= 50)
                                .count();

                int highestMark = students.stream()
                                .mapToInt(Student::marks)
                                .max()
                                .orElse(0);

                double averageMark = students.stream()
                                .mapToInt(Student::marks)
                                .average()
                                .orElse(0.0);

                // 2. Optional search handling (found vs not found)
                String foundSearch = findById(students, "S104")
                                .map(s -> s.name() + " (" + s.marks() + ", Grade " + mapGrade(s.marks()) + ")")
                                .orElse("Student not found");

                String missingSearch = findById(students, "S999")
                                .map(s -> s.name() + " (" + s.marks() + ")")
                                .orElse("Student not found");

                // 3. Switch expression mapping marks -> grade + Text-block report
                String gradeRows = students.stream()
                                .map(s -> String.format("  %-4s | %-8s | %3d   | %s",
                                                s.id(), s.name(), s.marks(), mapGrade(s.marks())))
                                .collect(Collectors.joining("\n"));

                String report = """
                                ========================================
                                  MODERN JAVA STUDENT REPORT (JAVA 17)
                                ========================================
                                Total Students : %d
                                Passed (>= 50) : %d
                                Highest Mark   : %d
                                Average Mark   : %.2f
                                ----------------------------------------
                                Search S104    : %s
                                Search S999    : %s
                                ----------------------------------------
                                  ID   | Name     | Marks | Grade
                                %s
                                ========================================
                                """.formatted(
                                students.size(),
                                passedCount,
                                highestMark,
                                averageMark,
                                foundSearch,
                                missingSearch,
                                gradeRows);

                System.out.print(report);
        }

        private static Optional<Student> findById(List<Student> students, String id) {
                return students.stream()
                                .filter(s -> s.id().equalsIgnoreCase(id))
                                .findFirst();
        }

        private static String mapGrade(int marks) {
                return switch (marks / 10) {
                        case 10, 9 -> "A+";
                        case 8 -> "A";
                        case 7 -> "B";
                        case 6 -> "C";
                        case 5 -> "D";
                        default -> "F";
                };
        }
}
