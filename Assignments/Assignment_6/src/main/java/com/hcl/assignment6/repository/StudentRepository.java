package com.hcl.assignment6.repository;

import com.hcl.assignment6.entity.Student;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class StudentRepository {

    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public StudentRepository() {
        save(new Student(null, "Aarav Sharma", "aarav@college.edu", "CSE", 88));
        save(new Student(null, "Meera Nair", "meera@college.edu", "IT", 92));
    }

    public List<Student> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Student save(Student student) {
        if (student.getId() == null) {
            long id = idSeq.getAndIncrement();
            Student created = new Student(id, student.getName(), student.getEmail(), student.getDepartment(), student.getMarks());
            store.put(id, created);
            return created;
        }
        store.put(student.getId(), student);
        return student;
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}
