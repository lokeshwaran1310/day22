package com.example.hostelmanagement.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.example.hostelmanagement.entity.Student;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void findById_ShouldReturnStudent_WhenExists() {
        Student student = new Student();
        student.setRollNumber("CS001");
        student.setName("John Doe");
        student.setEmail("john@example.com");
        student.setDepartment("Computer Science");
        student.setYear(2);
        
        Student saved = entityManager.persistAndFlush(student);

        Optional<Student> found = studentRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getName());
    }

    @Test
    void save_ShouldPersistStudent() {
        Student student = new Student();
        student.setRollNumber("CS002");
        student.setName("Jane Smith");
        student.setEmail("jane@example.com");
        student.setDepartment("Computer Science");
        student.setYear(3);

        Student saved = studentRepository.save(student);

        assertNotNull(saved.getId());
        assertEquals("Jane Smith", saved.getName());
    }

    @Test
    void deleteById_ShouldRemoveStudent() {
        Student student = new Student();
        student.setRollNumber("CS003");
        student.setName("Bob Wilson");
        student.setEmail("bob@example.com");
        student.setDepartment("Computer Science");
        student.setYear(1);
        
        Student saved = entityManager.persistAndFlush(student);
        Long id = saved.getId();

        studentRepository.deleteById(id);

        Optional<Student> found = studentRepository.findById(id);
        assertFalse(found.isPresent());
    }

    @Test
    void existsById_ShouldReturnTrue_WhenStudentExists() {
        Student student = new Student();
        student.setRollNumber("CS004");
        student.setName("Alice Brown");
        student.setEmail("alice@example.com");
        student.setDepartment("Computer Science");
        student.setYear(4);
        
        Student saved = entityManager.persistAndFlush(student);

        boolean exists = studentRepository.existsById(saved.getId());

        assertTrue(exists);
    }
}