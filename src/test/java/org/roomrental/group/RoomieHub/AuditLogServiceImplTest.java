package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.auditLog.AuditLog;
import org.roomrental.group.RoomieHub.auditLog.AuditLogRepository;
import org.roomrental.group.RoomieHub.auditLog.AuditLogServiceImpl;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceImplTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditLogServiceImpl auditLogService;

    @Test
    void create_Success() {
        AuditLog log = new AuditLog();
        log.setAction("CREATE_ROOM");
        log.setEntityType("Room");
        log.setEntityId(5L);

        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> {
            AuditLog a = inv.getArgument(0);
            a.setLogId(1L);
            return a;
        });

        AuditLog result = auditLogService.create(log);

        assertNotNull(result.getLogId());
        assertEquals("CREATE_ROOM", result.getAction());
        verify(auditLogRepository).save(log);
    }

    @Test
    void findById_Success() {
        AuditLog log = new AuditLog();
        log.setLogId(1L);

        when(auditLogRepository.findById(1L)).thenReturn(Optional.of(log));

        AuditLog result = auditLogService.findById(1L);
        assertEquals(1L, result.getLogId());
    }

    @Test
    void findById_NotFound() {
        when(auditLogRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> auditLogService.findById(99L));
    }
}