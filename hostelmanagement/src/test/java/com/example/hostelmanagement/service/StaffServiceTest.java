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

import com.example.hostelmanagement.dto.StaffResponseDto;
import com.example.hostelmanagement.entity.Room;
import com.example.hostelmanagement.entity.Staff;
import com.example.hostelmanagement.exception.StaffNotFoundException;
import com.example.hostelmanagement.repository.StaffRepository;

@ExtendWith(MockitoExtension.class)
class StaffServiceTest {

    @Mock
    private StaffRepository staffRepository;

    @InjectMocks
    private StaffService staffService;

    private Staff staff1;
    private Staff staff2;
    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room();
        room.setRoomNumber("101");

        staff1 = new Staff();
        staff1.setId(1L);
        staff1.setName("John Manager");
        staff1.setEmail("john.manager@example.com");
        staff1.setRole("Manager");
        staff1.setContactNumber("1234567890");
        staff1.setShift("Day");
        staff1.setManagedRooms(Arrays.asList(room));

        staff2 = new Staff();
        staff2.setId(2L);
        staff2.setName("Jane Cleaner");
        staff2.setEmail("jane.cleaner@example.com");
        staff2.setRole("Cleaner");
        staff2.setContactNumber("0987654321");
        staff2.setShift("Night");
    }

    @Test
    void getAllStaff_ShouldReturnAllStaff() {
        when(staffRepository.findAll()).thenReturn(Arrays.asList(staff1, staff2));

        List<StaffResponseDto> result = staffService.getAllStaff();

        assertEquals(2, result.size());
        assertEquals("John Manager", result.get(0).getName());
        assertEquals("Jane Cleaner", result.get(1).getName());
        verify(staffRepository).findAll();
    }

    @Test
    void getStaffByRole_ShouldReturnFilteredStaff() {
        when(staffRepository.findAll()).thenReturn(Arrays.asList(staff1, staff2));

        List<StaffResponseDto> result = staffService.getStaffByRole("Manager");

        assertEquals(1, result.size());
        assertEquals("John Manager", result.get(0).getName());
        assertEquals("Manager", result.get(0).getRole());
    }

    @Test
    void getStaffByRole_ShouldThrowException_WhenNoStaffFound() {
        when(staffRepository.findAll()).thenReturn(Arrays.asList());

        assertThrows(StaffNotFoundException.class, 
            () -> staffService.getStaffByRole("Security"));
    }

    @Test
    void getStaffByShift_ShouldReturnFilteredStaff() {
        when(staffRepository.findAll()).thenReturn(Arrays.asList(staff1, staff2));

        List<StaffResponseDto> result = staffService.getStaffByShift("Day");

        assertEquals(1, result.size());
        assertEquals("John Manager", result.get(0).getName());
        assertEquals("Day", result.get(0).getShift());
    }

    @Test
    void getStaffByShift_ShouldThrowException_WhenNoStaffFound() {
        when(staffRepository.findAll()).thenReturn(Arrays.asList());

        assertThrows(StaffNotFoundException.class, 
            () -> staffService.getStaffByShift("Evening"));
    }

    @Test
    void getStaffWithRooms_ShouldReturnStaffWithManagedRooms() {
        when(staffRepository.findAll()).thenReturn(Arrays.asList(staff1, staff2));

        List<StaffResponseDto> result = staffService.getStaffWithRooms();

        assertEquals(1, result.size());
        assertEquals("John Manager", result.get(0).getName());
        assertFalse(result.get(0).getManagedRoomNumbers().isEmpty());
    }

    @Test
    void getStaffWithoutRooms_ShouldReturnStaffWithoutManagedRooms() {
        when(staffRepository.findAll()).thenReturn(Arrays.asList(staff1, staff2));

        List<StaffResponseDto> result = staffService.getStaffWithoutRooms();

        assertEquals(1, result.size());
        assertEquals("Jane Cleaner", result.get(0).getName());
    }

    @Test
    void createStaff_ShouldReturnCreatedStaff() {
        when(staffRepository.save(any(Staff.class))).thenReturn(staff1);

        StaffResponseDto result = staffService.createStaff(staff1);

        assertEquals("John Manager", result.getName());
        assertEquals("Manager", result.getRole());
        verify(staffRepository).save(staff1);
    }

    @Test
    void updateStaff_ShouldReturnUpdatedStaff() {
        Staff updatedData = new Staff();
        updatedData.setName("John Updated");
        updatedData.setEmail("john.updated@example.com");

        when(staffRepository.findById(1L)).thenReturn(Optional.of(staff1));
        when(staffRepository.save(any(Staff.class))).thenReturn(staff1);

        StaffResponseDto result = staffService.updateStaff(1L, updatedData);

        assertNotNull(result);
        verify(staffRepository).findById(1L);
        verify(staffRepository).save(any(Staff.class));
    }

    @Test
    void updateStaff_ShouldThrowException_WhenStaffNotFound() {
        when(staffRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(StaffNotFoundException.class, 
            () -> staffService.updateStaff(1L, new Staff()));
    }

    @Test
    void deleteStaff_ShouldDeleteStaff() {
        when(staffRepository.existsById(1L)).thenReturn(true);

        staffService.deleteStaff(1L);

        verify(staffRepository).existsById(1L);
        verify(staffRepository).deleteById(1L);
    }

    @Test
    void deleteStaff_ShouldThrowException_WhenStaffNotFound() {
        when(staffRepository.existsById(1L)).thenReturn(false);

        assertThrows(StaffNotFoundException.class, 
            () -> staffService.deleteStaff(1L));
    }

    @Test
    void getAllStaffPaginated_ShouldReturnPagedStaff() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Staff> staffPage = new PageImpl<>(Arrays.asList(staff1, staff2));
        
        when(staffRepository.findAll(pageable)).thenReturn(staffPage);

        Page<StaffResponseDto> result = staffService.getAllStaffPaginated(pageable);

        assertEquals(2, result.getContent().size());
        verify(staffRepository).findAll(pageable);
    }
}