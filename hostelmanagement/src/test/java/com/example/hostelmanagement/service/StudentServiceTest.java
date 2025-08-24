package com.example.hostelmanagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.example.hostelmanagement.dto.StudentResponseDto;
import com.example.hostelmanagement.entity.Room;
import com.example.hostelmanagement.entity.Student;
import com.example.hostelmanagement.exception.StudentNotFoundException;
import com.example.hostelmanagement.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student student1;
    private Student student2;
    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room();
        room.setRoomNumber("101");

        student1 = new Student();
        student1.setId(1L);
        student1.setRollNumber("CS001");
        student1.setName("John Doe");
        student1.setEmail("john@example.com");
        student1.setDepartment("Computer Science");
        student1.setContactNumber("1234567890");
        student1.setYear(2);
        student1.setRoom(room);

        student2 = new Student();
        student2.setId(2L);
        student2.setRollNumber("ME002");
        student2.setName("Jane Smith");
        student2.setEmail("jane@example.com");
        student2.setDepartment("Mechanical");
        student2.setContactNumber("0987654321");
        student2.setYear(3);
    }

    @Test
    void getAllStudents_ShouldReturnAllStudents() {
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student1, student2));

        List<StudentResponseDto> result = studentService.getAllStudents();

        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Smith", result.get(1).getName());
        verify(studentRepository).findAll();
    }

    @Test
    void getStudentsByDepartment_ShouldReturnFilteredStudents() {
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student1, student2));

        List<StudentResponseDto> result = studentService.getStudentsByDepartment("Computer Science");

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
    }

    @Test
    void getStudentsByDepartment_ShouldThrowException_WhenNoStudentsFound() {
        when(studentRepository.findAll()).thenReturn(Arrays.asList());

        assertThrows(StudentNotFoundException.class, 
            () -> studentService.getStudentsByDepartment("Physics"));
    }

    @Test
    void getStudentsByYear_ShouldReturnFilteredStudents() {
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student1, student2));

        List<StudentResponseDto> result = studentService.getStudentsByYear(2);

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
    }

    @Test
    void getStudentsWithoutRoom_ShouldReturnStudentsWithoutRoom() {
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student1, student2));

        List<StudentResponseDto> result = studentService.getStudentsWithoutRoom();

        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).getName());
    }

    @Test
    void createStudent_ShouldReturnCreatedStudent() {
        when(studentRepository.save(any(Student.class))).thenReturn(student1);

        StudentResponseDto result = studentService.createStudent(student1);

        assertEquals("John Doe", result.getName());
        assertEquals("CS001", result.getRollNumber());
        verify(studentRepository).save(student1);
    }

    @Test
    void updateStudent_ShouldReturnUpdatedStudent() {
        Student updatedData = new Student();
        updatedData.setName("John Updated");
        updatedData.setEmail("john.updated@example.com");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student1));
        when(studentRepository.save(any(Student.class))).thenReturn(student1);

        StudentResponseDto result = studentService.updateStudent(1L, updatedData);

        assertNotNull(result);
        verify(studentRepository).findById(1L);
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void updateStudent_ShouldThrowException_WhenStudentNotFound() {
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, 
            () -> studentService.updateStudent(1L, new Student()));
    }

    @Test
    void deleteStudent_ShouldDeleteStudent() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        studentService.deleteStudent(1L);

        verify(studentRepository).existsById(1L);
        verify(studentRepository).deleteById(1L);
    }

    @Test
    void deleteStudent_ShouldThrowException_WhenStudentNotFound() {
        when(studentRepository.existsById(1L)).thenReturn(false);

        assertThrows(StudentNotFoundException.class, 
            () -> studentService.deleteStudent(1L));
    }

    @Test
    void getAllStudentsPaginated_ShouldReturnPagedStudents() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> studentPage = new PageImpl<>(Arrays.asList(student1, student2));
        
        when(studentRepository.findAll(pageable)).thenReturn(studentPage);

        Page<StudentResponseDto> result = studentService.getAllStudentsPaginated(pageable);

        assertEquals(2, result.getContent().size());
        verify(studentRepository).findAll(pageable);
    }
}