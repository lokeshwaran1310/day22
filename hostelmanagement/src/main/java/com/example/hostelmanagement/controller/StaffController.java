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
import com.example.hostelmanagement.dto.StaffResponseDto;
import com.example.hostelmanagement.entity.Staff;
import com.example.hostelmanagement.service.StaffService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    @Autowired
    private StaffService staffService;

    @Operation(summary = "Get all staff", description = "Retrieve all staff members in the hostel", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping
    public List<StaffResponseDto> getAllStaff() {
        return staffService.getAllStaff();
    }

    @Operation(summary = "Get staff by role", description = "Retrieve staff members filtered by role", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/role/{role}")
    public List<StaffResponseDto> getStaffByRole(@PathVariable String role) {
        return staffService.getStaffByRole(role);
    }

    @Operation(summary = "Get staff by shift", description = "Retrieve staff members filtered by shift", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/shift/{shift}")
    public List<StaffResponseDto> getStaffByShift(@PathVariable String shift) {
        return staffService.getStaffByShift(shift);
    }

    @Operation(summary = "Get staff with rooms", description = "Retrieve staff members who are managing rooms", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/with-rooms")
    public List<StaffResponseDto> getStaffWithRooms() {
        return staffService.getStaffWithRooms();
    }

    @Operation(summary = "Get staff without rooms", description = "Retrieve staff members who are not managing any rooms", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/without-rooms")
    public List<StaffResponseDto> getStaffWithoutRooms() {
        return staffService.getStaffWithoutRooms();
    }

    @Operation(summary = "Get paginated staff", description = "Retrieve staff members with pagination and sorting", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/page")
    public ResponseEntity<Page<StaffResponseDto>> getAllStaffPaginated(Pageable pageable) {
        Page<StaffResponseDto> staff = staffService.getAllStaffPaginated(pageable);
        return ResponseEntity.ok(staff);
    }

    @Operation(summary = "Get pagination metadata", description = "Retrieve pagination metadata for staff", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/metadata")
    public ResponseEntity<MetaData> getMetaInfo(Pageable pageable) {
        return ResponseEntity.ok(staffService.getMetaData(pageable));
    }

    @Operation(summary = "Search staff", description = "Search staff members with filters and pagination", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/search")
    public ResponseEntity<Page<StaffResponseDto>> searchStaff(@RequestParam(required = false) String name,
                                                             @RequestParam(required = false) String role,
                                                             @RequestParam(required = false) String shift,
                                                             Pageable pageable) {
        return ResponseEntity.ok(staffService.searchStaff(name, role, shift, pageable));
    }

    @Operation(summary = "Custom page indexing", description = "Get staff members with 1-based page indexing", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/changedefaultindex")
    public ResponseEntity<Page<StaffResponseDto>> changeIndexStaff(@RequestParam(defaultValue = "1") int pageNumber,
                                                                  @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(pageNumber - 1, size);
        return ResponseEntity.ok(staffService.changeDefaultIndex(pageable));
    }

    @Operation(summary = "Performance monitoring", description = "Get staff members with query performance metrics", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/performance")
    public ResponseEntity<MetaData> getPerformanceMetadata(Pageable pageable) {
        long startTime = System.currentTimeMillis();
        MetaData metadata = staffService.getMetaData(pageable);
        long endTime = System.currentTimeMillis();
        metadata.setSort(metadata.getSort() + " | Query Time: " + (endTime - startTime) + "ms");
        return ResponseEntity.ok(metadata);
    }

    @Operation(summary = "Sort with null handling", description = "Get staff members sorted by shift with null handling", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/sorted-nulls")
    public ResponseEntity<Page<StaffResponseDto>> getStaffSortedWithNulls(@RequestParam(defaultValue = "0") int page,
                                                                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.asc("shift").nullsLast()));
        Page<StaffResponseDto> staff = staffService.getAllStaffPaginated(pageable);
        return ResponseEntity.ok(staff);
    }

    @Operation(summary = "Create new staff", description = "Create a new staff member record (ADMIN/WARDEN only)", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    public ResponseEntity<StaffResponseDto> createStaff(@RequestBody Staff staff) {
        StaffResponseDto createdStaff = staffService.createStaff(staff);
        return ResponseEntity.ok(createdStaff);
    }

    @Operation(summary = "Update staff", description = "Update an existing staff member record (ADMIN/WARDEN only)", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{id}")
    public ResponseEntity<StaffResponseDto> updateStaff(@PathVariable Long id, @RequestBody Staff staff) {
        StaffResponseDto updatedStaff = staffService.updateStaff(id, staff);
        return ResponseEntity.ok(updatedStaff);
    }

    @Operation(summary = "Delete staff", description = "Delete a staff member record (ADMIN only)", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStaff(@PathVariable Long id) {
        staffService.deleteStaff(id);
        return ResponseEntity.noContent().build();
    }
}