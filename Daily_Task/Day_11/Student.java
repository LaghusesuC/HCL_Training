import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Student {

    private final String id;
    private String name;
    private double gpa;
    private final List<String> courses;

    public Student(String id, String name, double gpa, List<String> courses) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Student ID must not be null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be null or blank");
        }
        if (gpa < 0.0 || gpa > 10.0) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 10.0");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.gpa = gpa;
        // Defensive copy to protect internal list from external mutation
        this.courses = (courses == null) ? new ArrayList<>() : new ArrayList<>(courses);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be null or blank");
        }
        this.name = name.trim();
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        if (gpa < 0.0 || gpa > 10.0) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 10.0");
        }
        this.gpa = gpa;
    }

    public void addCourse(String course) {
        if (course == null || course.isBlank()) {
            throw new IllegalArgumentException("Course must not be null or blank");
        }
        this.courses.add(course.trim());
    }

    // Return unmodifiable view so callers cannot mutate internal state
    public List<String> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Student{id='" + id + "', name='" + name + "', gpa=" + gpa + ", courses=" + courses + "}";
    }
}
