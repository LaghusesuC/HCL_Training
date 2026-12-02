import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        StudentService service = new StudentService();

        // 1. Defensive copy test on Student courses
        List<String> inputCourses = new ArrayList<>(List.of("Core Java", "SQL"));
        Student s1 = new Student("S101", "Aarav", 8.7, inputCourses);
        inputCourses.add("HackedCourse"); // Mutating caller's list does NOT affect s1
        System.out.println("s1 courses (protected from caller mutation): " + s1.getCourses());

        try {
            s1.getCourses().add("AnotherHack");
        } catch (UnsupportedOperationException e) {
            System.out.println("Getter returned unmodifiable list: UnsupportedOperationException caught");
        }

        // 2. Service O(1) lookup, unmodifiable getAllStudents(), average GPA
        Student s2 = new Student("S102", "Meera", 9.3, List.of("Spring Boot", "Git"));
        service.addStudent(s1);
        service.addStudent(s2);

        System.out.println("Found S102: " + service.findById("S102"));
        System.out.printf("Average GPA: %.2f%n", service.calculateAverageGpa());

        try {
            service.getAllStudents().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("Service getAllStudents() is unmodifiable: UnsupportedOperationException caught");
        }

        // 3. equals/hashCode check (same ID => equal in HashSet)
        Student duplicate = new Student("S101", "Aarav Duplicate", 7.0, List.of());
        Set<Student> uniqueSet = new HashSet<>(List.of(s1, duplicate));
        System.out.println("Set size for same-ID students: " + uniqueSet.size());

        // 4. Null / duplicate / missing ID validation (no swallowed exceptions)
        try {
            service.addStudent(duplicate);
        } catch (IllegalArgumentException e) {
            System.out.println("Duplicate rejected: " + e.getMessage());
        }

        try {
            service.findById("S999");
        } catch (NoSuchElementException e) {
            System.out.println("Missing ID throws explicitly: " + e.getMessage());
        }
    }
}
