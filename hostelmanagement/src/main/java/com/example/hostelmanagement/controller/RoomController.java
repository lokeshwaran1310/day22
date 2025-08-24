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
import com.example.hostelmanagement.dto.RoomResponseDto;
import com.example.hostelmanagement.entity.Room;
import com.example.hostelmanagement.service.RoomService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @Operation(summary = "Get all rooms", description = "Retrieve all rooms in the hostel", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping
    public List<RoomResponseDto> getAllRooms() {
        return roomService.getAllRooms();
    }

    @Operation(summary = "Get available rooms", description = "Retrieve all available rooms for allocation", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/available")
    public List<RoomResponseDto> getAvailableRooms() {
        return roomService.getAvailableRooms();
    }

    @Operation(summary = "Get rooms by floor", description = "Retrieve rooms filtered by floor number", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/floor/{floor}")
    public List<RoomResponseDto> getRoomsByFloor(@PathVariable Integer floor) {
        return roomService.getRoomsByFloor(floor);
    }

    @Operation(summary = "Get rooms by type", description = "Retrieve rooms filtered by room type", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/type/{roomType}")
    public List<RoomResponseDto> getRoomsByType(@PathVariable String roomType) {
        return roomService.getRoomsByType(roomType);
    }

    @Operation(summary = "Get occupied rooms", description = "Retrieve all occupied rooms", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/occupied")
    public List<RoomResponseDto> getOccupiedRooms() {
        return roomService.getOccupiedRooms();
    }

    @Operation(summary = "Get paginated rooms", description = "Retrieve rooms with pagination and sorting", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/page")
    public ResponseEntity<Page<RoomResponseDto>> getAllRoomsPaginated(Pageable pageable) {
        Page<RoomResponseDto> rooms = roomService.getAllRoomsPaginated(pageable);
        return ResponseEntity.ok(rooms);
    }

    @Operation(summary = "Get pagination metadata", description = "Retrieve pagination metadata for rooms", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/metadata")
    public ResponseEntity<MetaData> getMetaInfo(Pageable pageable) {
        return ResponseEntity.ok(roomService.getMetaData(pageable));
    }

    @Operation(summary = "Search rooms", description = "Search rooms with filters and pagination", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/search")
    public ResponseEntity<Page<RoomResponseDto>> searchRooms(@RequestParam(required = false) String roomNumber,
                                                            @RequestParam(required = false) String status,
                                                            @RequestParam(required = false) String roomType,
                                                            Pageable pageable) {
        return ResponseEntity.ok(roomService.searchRooms(roomNumber, status, roomType, pageable));
    }

    @Operation(summary = "Custom page indexing", description = "Get rooms with 1-based page indexing", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/changedefaultindex")
    public ResponseEntity<Page<RoomResponseDto>> changeIndexRooms(@RequestParam(defaultValue = "1") int pageNumber,
                                                                 @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(pageNumber - 1, size);
        return ResponseEntity.ok(roomService.changeDefaultIndex(pageable));
    }

    @Operation(summary = "Performance monitoring", description = "Get rooms with query performance metrics", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/performance")
    public ResponseEntity<MetaData> getPerformanceMetadata(Pageable pageable) {
        long startTime = System.currentTimeMillis();
        MetaData metadata = roomService.getMetaData(pageable);
        long endTime = System.currentTimeMillis();
        
        metadata.setSort(metadata.getSort() + " | Query Time: " + (endTime - startTime) + "ms");
        return ResponseEntity.ok(metadata);
    }

    @Operation(summary = "Sort with null handling", description = "Get rooms sorted by status with null handling", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/sorted-nulls")
    public ResponseEntity<Page<RoomResponseDto>> getRoomsSortedWithNulls(@RequestParam(defaultValue = "0") int page,
                                                                        @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.asc("status").nullsLast()));
        Page<RoomResponseDto> rooms = roomService.getAllRoomsPaginated(pageable);
        return ResponseEntity.ok(rooms);
    }

    @Operation(summary = "Create new room", description = "Create a new room record (ADMIN/WARDEN only)", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    public ResponseEntity<RoomResponseDto> createRoom(@RequestBody Room room) {
        RoomResponseDto createdRoom = roomService.createRoom(room);
        return ResponseEntity.ok(createdRoom);
    }

    @Operation(summary = "Update room", description = "Update an existing room record (ADMIN/WARDEN only)", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{id}")
    public ResponseEntity<RoomResponseDto> updateRoom(@PathVariable Long id, @RequestBody Room room) {
        RoomResponseDto updatedRoom = roomService.updateRoom(id, room);
        return ResponseEntity.ok(updatedRoom);
    }

    @Operation(summary = "Delete room", description = "Delete a room record (ADMIN only)", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }
}