public class Main {
    public static void main(String[] args) {
        Student student = new Student("S101", "Aarav", "aarav@college.edu", 1000.0);

        StudentValidator validator = new StudentValidator();
        StudentRepository repository = new InMemoryStudentRepository();
        EmailNotifier notifier = new ConsoleEmailNotifier();

        System.out.println("=== Strategy 1: Regular (0% off) ===");
        StudentService regularService = new StudentService(
                validator, repository, notifier, new RegularDiscountStrategy());
        regularService.register(student);

        System.out.println("\n=== Strategy 2: Festival (15% off) ===");
        StudentService festivalService = new StudentService(
                validator, repository, notifier, new FestivalDiscountStrategy());
        festivalService.register(student);
    }
}
