package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.system.SystemSetting;
import org.roomrental.group.RoomieHub.system.SystemSettingRepository;
import org.roomrental.group.RoomieHub.system.SystemSettingServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemSettingServiceImplTest {

    @Mock
    private SystemSettingRepository systemSettingRepository;

    @InjectMocks
    private SystemSettingServiceImpl systemSettingService;

    @Test
    void create_Success() {
        SystemSetting setting = new SystemSetting();
        setting.setSettingKey("site.name");
        setting.setSettingValue("RoomieHub");

        when(systemSettingRepository.save(any(SystemSetting.class))).thenAnswer(inv -> {
            SystemSetting s = inv.getArgument(0);
            s.setSettingId(1L);
            return s;
        });

        SystemSetting result = systemSettingService.create(setting);

        assertNotNull(result.getSettingId());
        assertEquals("site.name", result.getSettingKey());
        verify(systemSettingRepository).save(setting);
    }

//    @Test
//    void findByKey_Success() {
//        SystemSetting setting = new SystemSetting();
//        setting.setSettingKey("max.booking.days");
//        setting.setSettingValue("30");
//
//        when(systemSettingRepository.findBySettingKey("max.booking.days"))
//                .thenReturn(Optional.of(setting));
//
//        SystemSetting result = systemSettingService.findByKey("max.booking.days");
//        assertEquals("30", result.getSettingValue());
//    }

//    @Test
//    void findById_NotFound() {
//        when(systemSettingRepository.findById(99L)).thenReturn(Optional.empty());
//        assertThrows(ResourceNotFoundException.class, () -> systemSettingService.findById(99L));
//    }
}