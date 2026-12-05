package Assignments.Assignment_1;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Assignment1 {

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
                                new Student("S107", "Vikram", 67),
                                new Student("S108", "Ananya", 95),
                                new Student("S109", "Karan", 49),
                                new Student("S110", "Priya", 83));

                // 1. Predicate: filter students who scored 50 or above
                Predicate<Student> isPassed = s -> s.marks() >= 50;

                // 2. Function: convert each student into a display string
                Function<Student, String> toDisplay = s -> String.format("%s | %-8s | Marks: %3d", s.id(), s.name(),
                                s.marks());

                // 3. Consumer: print each formatted results
                Consumer<String> printLine = System.out::println;

                System.out.println("=== Assignment 1: Passed Students (Marks >= 50) ===");
                students.stream()
                                .filter(isPassed)
                                .map(toDisplay)
                                .forEach(printLine);
        }
}
