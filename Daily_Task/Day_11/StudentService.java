import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

public class StudentService {

    // LinkedHashMap gives O(1) lookup by ID and preserves insertion order
    private final Map<String, Student> studentsById = new LinkedHashMap<>();

    public void addStudent(Student student) {
        Objects.requireNonNull(student, "Student must not be null");
        if (studentsById.containsKey(student.getId())) {
            throw new IllegalArgumentException("Duplicate student ID: " + student.getId());
        }
        studentsById.put(student.getId(), student);
    }

    public Student findById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Student ID must not be null or blank");
        }
        Student student = studentsById.get(id.trim());
        if (student == null) {
            throw new NoSuchElementException("Student not found with ID: " + id);
        }
        return student;
    }

    public List<Student> getAllStudents() {
        // Unmodifiable snapshot so callers cannot mutate internal service state
        return List.copyOf(studentsById.values());
    }

    public double calculateAverageGpa() {
        if (studentsById.isEmpty()) {
            return 0.0;
        }
        return studentsById.values().stream()
                .mapToDouble(Student::getGpa)
                .average()
                .orElse(0.0);
    }

    public boolean removeById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Student ID must not be null or blank");
        }
        return studentsById.remove(id.trim()) != null;
    }
}
