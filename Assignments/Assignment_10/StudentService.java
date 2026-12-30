public class StudentService {

    private final StudentValidator validator;
    private final StudentRepository repository;
    private final EmailNotifier notifier;
    private final DiscountStrategy discountStrategy;

    // Constructor injection: depends on abstractions (DIP)
    public StudentService(StudentValidator validator,
                          StudentRepository repository,
                          EmailNotifier notifier,
                          DiscountStrategy discountStrategy) {
        this.validator = validator;
        this.repository = repository;
        this.notifier = notifier;
        this.discountStrategy = discountStrategy;
    }

    public double register(Student student) {
        validator.validate(student);
        double finalFee = discountStrategy.apply(student.courseFee());
        repository.save(student);
        notifier.sendWelcomeEmail(student, finalFee);
        return finalFee;
    }
}
