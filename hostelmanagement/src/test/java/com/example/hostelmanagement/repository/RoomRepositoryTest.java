package com.example.hostelmanagement.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.transaction.annotation.Transactional;

import com.example.hostelmanagement.entity.Room;

@DataJpaTest
@Transactional
class RoomRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RoomRepository roomRepository;

    @Test
    void findById_ShouldReturnRoom_WhenExists() {
        Room room = new Room();
        room.setRoomNumber("R101");
        room.setRoomType("Single");
        room.setStatus("AVAILABLE");
        room.setCapacity(1);
        room.setFloor(1);
        
        Room saved = entityManager.persistAndFlush(room);

        Optional<Room> found = roomRepository.findById(saved.getRoomId());

        assertTrue(found.isPresent());
        assertEquals("R101", found.get().getRoomNumber());
    }

    @Test
    void save_ShouldPersistRoom() {
        Room room = new Room();
        room.setRoomNumber("R102");
        room.setRoomType("Double");
        room.setStatus("AVAILABLE");
        room.setCapacity(2);
        room.setFloor(1);

        Room saved = roomRepository.save(room);

        assertNotNull(saved.getRoomId());
        assertEquals("R102", saved.getRoomNumber());
    }

    @Test
    void deleteById_ShouldRemoveRoom() {
        Room room = new Room();
        room.setRoomNumber("R103");
        room.setRoomType("Single");
        room.setStatus("MAINTENANCE");
        room.setCapacity(1);
        room.setFloor(2);
        
        Room saved = entityManager.persistAndFlush(room);
        Long id = saved.getRoomId();

        roomRepository.deleteById(id);
        entityManager.flush();

        Optional<Room> found = roomRepository.findById(id);
        assertFalse(found.isPresent());
    }

    @Test
    void existsById_ShouldReturnTrue_WhenRoomExists() {
        Room room = new Room();
        room.setRoomNumber("R104");
        room.setRoomType("Triple");
        room.setStatus("OCCUPIED");
        room.setCapacity(3);
        room.setFloor(2);
        
        Room saved = entityManager.persistAndFlush(room);

        boolean exists = roomRepository.existsById(saved.getRoomId());

        assertTrue(exists);
    }
}