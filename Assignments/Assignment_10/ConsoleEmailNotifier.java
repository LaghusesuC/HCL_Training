public class ConsoleEmailNotifier implements EmailNotifier {
    @Override
    public void sendWelcomeEmail(Student student, double finalFee) {
        System.out.printf("[EMAIL] To: %s | Enrolled! Final Fee: $%.2f%n", student.email(), finalFee);
    }
}
