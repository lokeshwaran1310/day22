package com.example.bugtrackersecuritybasicauth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.example.bugtrackersecuritybasicauth.repository.BugRepository;
import com.example.bugtrackersecuritybasicauth.entity.Bug;
import com.example.bugtrackersecuritybasicauth.dto.BugResponseDTO;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class BugServiceTest {

    @Mock
    private BugRepository bugRepository;
    @InjectMocks
    private BugService bugService;

    @BeforeEach
    void setup(){
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllBugs(){
        List<Bug> bugs = new ArrayList<>();
        Bug bug1 = new Bug();
        bug1.setTitle("Bug 1");
        Bug bug2 = new Bug();
        bug2.setTitle("Bug 2");
        bugs.add(bug1);
        bugs.add(bug2);
        when(bugRepository.findAll()).thenReturn(bugs);
        List<BugResponseDTO> result = bugService.getAllBugs();
        assertEquals(2, result.size());
        assertEquals("Bug 1", result.get(0).getTitle());
        assertEquals("Bug 2", result.get(1).getTitle());
    }
    
    @Test
    void testCreateBug(){
        Bug bug = new Bug();
        bug.setTitle("Bug 1");
        when(bugRepository.save(bug)).thenReturn(bug);
        String result = bugService.createBug(bug);
        assertNotNull(result);
        assertEquals("Bug created successfully", result);
        verify(bugRepository, times(1)).save(bug);
    }

    @Test
    void testFilterByStatus(){
        List<Bug> bugs = new ArrayList<>();
        Bug bug1 = new Bug();
        bug1.setTitle("Bug 1");
        bug1.setStatus("OPEN");
        bugs.add(bug1);
        when(bugRepository.findAll()).thenReturn(bugs);
        List<BugResponseDTO> result = bugService.filterByStatus("OPEN");
        assertEquals(1, result.size());
        assertEquals("Bug 1", result.get(0).getTitle());
    }

    @Test
    void testFilterByAssignee(){
        List<Bug> bugs = new ArrayList<>();
        Bug bug1 = new Bug();
        bug1.setTitle("Bug 1");
        bug1.setAssignee("john.doe");
        bugs.add(bug1);
        when(bugRepository.findAll()).thenReturn(bugs);
        List<BugResponseDTO> result = bugService.filterByAssignee("john.doe");
        assertEquals(1, result.size());
        assertEquals("Bug 1", result.get(0).getTitle());
    }
}