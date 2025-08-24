package com.example.hostelmanagement.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.example.hostelmanagement.entity.Staff;

@DataJpaTest
class StaffRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StaffRepository staffRepository;

    @Test
    void findById_ShouldReturnStaff_WhenExists() {
        Staff staff = new Staff();
        staff.setName("John Manager");
        staff.setEmail("john.manager@example.com");
        staff.setRole("Manager");
        staff.setContactNumber("1234567890");
        staff.setShift("Day");
        
        Staff saved = entityManager.persistAndFlush(staff);

        Optional<Staff> found = staffRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("John Manager", found.get().getName());
    }

    @Test
    void save_ShouldPersistStaff() {
        Staff staff = new Staff();
        staff.setName("Jane Cleaner");
        staff.setEmail("jane.cleaner@example.com");
        staff.setRole("Cleaner");
        staff.setContactNumber("0987654321");
        staff.setShift("Night");

        Staff saved = staffRepository.save(staff);

        assertNotNull(saved.getId());
        assertEquals("Jane Cleaner", saved.getName());
    }

    @Test
    void deleteById_ShouldRemoveStaff() {
        Staff staff = new Staff();
        staff.setName("Bob Security");
        staff.setEmail("bob.security@example.com");
        staff.setRole("Security");
        staff.setContactNumber("5555555555");
        staff.setShift("Night");
        
        Staff saved = entityManager.persistAndFlush(staff);
        Long id = saved.getId();

        staffRepository.deleteById(id);

        Optional<Staff> found = staffRepository.findById(id);
        assertFalse(found.isPresent());
    }

    @Test
    void existsById_ShouldReturnTrue_WhenStaffExists() {
        Staff staff = new Staff();
        staff.setName("Alice Warden");
        staff.setEmail("alice.warden@example.com");
        staff.setRole("Warden");
        staff.setContactNumber("1111111111");
        staff.setShift("Day");
        
        Staff saved = entityManager.persistAndFlush(staff);

        boolean exists = staffRepository.existsById(saved.getId());

        assertTrue(exists);
    }
}