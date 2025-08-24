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

import com.example.hostelmanagement.dto.RoomResponseDto;
import com.example.hostelmanagement.entity.Room;
import com.example.hostelmanagement.entity.Staff;
import com.example.hostelmanagement.exception.RoomNotFoundException;
import com.example.hostelmanagement.repository.RoomRepository;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private RoomService roomService;

    private Room room1;
    private Room room2;
    private Staff staff;

    @BeforeEach
    void setUp() {
        staff = new Staff();
        staff.setName("Manager");

        room1 = new Room();
        room1.setRoomId(1L);
        room1.setRoomNumber("101");
        room1.setRoomType("Single");
        room1.setStatus("AVAILABLE");
        room1.setCapacity(1);
        room1.setFloor(1);
        room1.setManagedBy(staff);

        room2 = new Room();
        room2.setRoomId(2L);
        room2.setRoomNumber("102");
        room2.setRoomType("Double");
        room2.setStatus("OCCUPIED");
        room2.setCapacity(2);
        room2.setFloor(1);
    }

    @Test
    void getAllRooms_ShouldReturnAllRooms() {
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2));

        List<RoomResponseDto> result = roomService.getAllRooms();

        assertEquals(2, result.size());
        assertEquals("101", result.get(0).getRoomNumber());
        assertEquals("102", result.get(1).getRoomNumber());
        verify(roomRepository).findAll();
    }

    @Test
    void getAvailableRooms_ShouldReturnOnlyAvailableRooms() {
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2));

        List<RoomResponseDto> result = roomService.getAvailableRooms();

        assertEquals(1, result.size());
        assertEquals("101", result.get(0).getRoomNumber());
        assertEquals("AVAILABLE", result.get(0).getStatus());
    }

    @Test
    void getAvailableRooms_ShouldThrowException_WhenNoAvailableRooms() {
        room1.setStatus("OCCUPIED");
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2));

        assertThrows(RoomNotFoundException.class, 
            () -> roomService.getAvailableRooms());
    }

    @Test
    void getRoomsByFloor_ShouldReturnRoomsOnSpecificFloor() {
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2));

        List<RoomResponseDto> result = roomService.getRoomsByFloor(1);

        assertEquals(2, result.size());
    }

    @Test
    void getRoomsByFloor_ShouldThrowException_WhenNoRoomsOnFloor() {
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2));

        assertThrows(RoomNotFoundException.class, 
            () -> roomService.getRoomsByFloor(5));
    }

    @Test
    void getRoomsByType_ShouldReturnRoomsOfSpecificType() {
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2));

        List<RoomResponseDto> result = roomService.getRoomsByType("Single");

        assertEquals(1, result.size());
        assertEquals("Single", result.get(0).getRoomType());
    }

    @Test
    void createRoom_ShouldReturnCreatedRoom() {
        when(roomRepository.save(any(Room.class))).thenReturn(room1);

        RoomResponseDto result = roomService.createRoom(room1);

        assertEquals("101", result.getRoomNumber());
        assertEquals("Single", result.getRoomType());
        verify(roomRepository).save(room1);
    }

    @Test
    void updateRoom_ShouldReturnUpdatedRoom() {
        Room updatedData = new Room();
        updatedData.setRoomNumber("101A");
        updatedData.setStatus("MAINTENANCE");

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room1));
        when(roomRepository.save(any(Room.class))).thenReturn(room1);

        RoomResponseDto result = roomService.updateRoom(1L, updatedData);

        assertNotNull(result);
        verify(roomRepository).findById(1L);
        verify(roomRepository).save(any(Room.class));
    }

    @Test
    void updateRoom_ShouldThrowException_WhenRoomNotFound() {
        when(roomRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RoomNotFoundException.class, 
            () -> roomService.updateRoom(1L, new Room()));
    }

    @Test
    void deleteRoom_ShouldDeleteRoom() {
        when(roomRepository.existsById(1L)).thenReturn(true);

        roomService.deleteRoom(1L);

        verify(roomRepository).existsById(1L);
        verify(roomRepository).deleteById(1L);
    }

    @Test
    void deleteRoom_ShouldThrowException_WhenRoomNotFound() {
        when(roomRepository.existsById(1L)).thenReturn(false);

        assertThrows(RoomNotFoundException.class, 
            () -> roomService.deleteRoom(1L));
    }

    @Test
    void getAllRoomsPaginated_ShouldReturnPagedRooms() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Room> roomPage = new PageImpl<>(Arrays.asList(room1, room2));
        
        when(roomRepository.findAll(pageable)).thenReturn(roomPage);

        Page<RoomResponseDto> result = roomService.getAllRoomsPaginated(pageable);

        assertEquals(2, result.getContent().size());
        verify(roomRepository).findAll(pageable);
    }
}