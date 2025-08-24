package com.example.hostelmanagement.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.hostelmanagement.dto.MetaData;
import com.example.hostelmanagement.dto.StudentResponseDto;
import com.example.hostelmanagement.entity.Student;
import com.example.hostelmanagement.service.StudentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Operation(summary = "Get all students", description = "Retrieve all students in the hostel", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping
    public List<StudentResponseDto> getAllStudents() {
        return studentService.getAllStudents();
    }

    @Operation(summary = "Get students by department", description = "Retrieve students filtered by department", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/department/{department}")
    public List<StudentResponseDto> getStudentsByDepartment(@PathVariable String department) {
        return studentService.getStudentsByDepartment(department);
    }

    @Operation(summary = "Get students by year", description = "Retrieve students filtered by academic year", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/year/{year}")
    public List<StudentResponseDto> getStudentsByYear(@PathVariable Integer year) {
        return studentService.getStudentsByYear(year);
    }

    @Operation(summary = "Get students without room", description = "Retrieve students who are not assigned to any room", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/without-room")
    public List<StudentResponseDto> getStudentsWithoutRoom() {
        return studentService.getStudentsWithoutRoom();
    }

    @Operation(summary = "Get paginated students", description = "Retrieve students with pagination and sorting", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/page")
    public ResponseEntity<Page<StudentResponseDto>> getAllStudentsPaginated(Pageable pageable) {
        Page<StudentResponseDto> students = studentService.getAllStudentsPaginated(pageable);
        return ResponseEntity.ok(students);
    }

    @Operation(summary = "Get pagination metadata", description = "Retrieve pagination metadata for students", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/metadata")
    public ResponseEntity<MetaData> getMetaInfo(Pageable pageable) {
        return ResponseEntity.ok(studentService.getMetaData(pageable));
    }

    @Operation(summary = "Search students", description = "Search students with filters and pagination", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/search")
    public ResponseEntity<Page<StudentResponseDto>> searchStudents(@RequestParam(required = false) String name,
                                                                  @RequestParam(required = false) String department,
                                                                  @RequestParam(required = false) String rollNumber,
                                                                  Pageable pageable) {
        return ResponseEntity.ok(studentService.searchStudents(name, department, rollNumber, pageable));
    }

    @Operation(summary = "Custom page indexing", description = "Get students with 1-based page indexing", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/changedefaultindex")
    public ResponseEntity<Page<StudentResponseDto>> changeIndexStudents(@RequestParam(defaultValue = "1") int pageNumber,
                                                                       @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(pageNumber - 1, size);
        return ResponseEntity.ok(studentService.changeDefaultIndex(pageable));
    }

    @Operation(summary = "Performance monitoring", description = "Get students with query performance metrics", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/performance")
    public ResponseEntity<MetaData> getPerformanceMetadata(Pageable pageable) {
        long startTime = System.currentTimeMillis();
        MetaData metadata = studentService.getMetaData(pageable);
        long endTime = System.currentTimeMillis();
        metadata.setSort(metadata.getSort() + " | Query Time: " + (endTime - startTime) + "ms");
        return ResponseEntity.ok(metadata);
    }

    @Operation(summary = "Sort with null handling", description = "Get students sorted by email with null handling", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/sorted-nulls")
    public ResponseEntity<Page<StudentResponseDto>> getStudentsSortedWithNulls(@RequestParam(defaultValue = "0") int page,
                                                                              @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.asc("email").nullsLast()));
        Page<StudentResponseDto> students = studentService.getAllStudentsPaginated(pageable);
        return ResponseEntity.ok(students);
    }

    @Operation(summary = "Create new student", description = "Create a new student record (ADMIN/WARDEN only)", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    public ResponseEntity<StudentResponseDto> createStudent(@RequestBody Student student) {
        StudentResponseDto createdStudent = studentService.createStudent(student);
        return ResponseEntity.ok(createdStudent);
    }

    @Operation(summary = "Update student", description = "Update an existing student record (ADMIN/WARDEN only)", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{id}")
    public ResponseEntity<StudentResponseDto> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        StudentResponseDto updatedStudent = studentService.updateStudent(id, student);
        return ResponseEntity.ok(updatedStudent);
    }

    @Operation(summary = "Delete student", description = "Delete a student record (ADMIN only)", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}