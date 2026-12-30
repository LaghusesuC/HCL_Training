public class StudentValidator {
    public void validate(Student student) {
        if (student == null || student.name() == null || student.name().isBlank()) {
            throw new IllegalArgumentException("Student name is required");
        }
        if (student.email() == null || !student.email().contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        if (student.courseFee() < 0) {
            throw new IllegalArgumentException("Course fee cannot be negative");
        }
    }
}
