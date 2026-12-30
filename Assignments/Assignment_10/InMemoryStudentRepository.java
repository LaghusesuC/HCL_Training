public class InMemoryStudentRepository implements StudentRepository {
    @Override
    public void save(Student student) {
        System.out.println("[DB] Saved student: " + student.id() + " (" + student.name() + ")");
    }
}
