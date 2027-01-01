package com.caldova.production.service;

import com.caldova.production.model.OperationsRecords;
import com.caldova.production.repository.OperationsRepository;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class OperationsServiceTest {
    private final OperationsRepository repository = mock(OperationsRepository.class);
    private final ProductionService production = mock(ProductionService.class);
    private final OperationsService service = new OperationsService(repository, production);

    @Test
    void upcomingMaintenanceExcludesCompletedWork() {
        OperationsRecords.Maintenance inProgress = new OperationsRecords.Maintenance(
                1, 10, "L1", "NB", "North Bay", "Inspection", "IN_PROGRESS", "2026-11-19", null, null);
        OperationsRecords.Maintenance completed = new OperationsRecords.Maintenance(
                2, 11, "L2", "NB", "North Bay", "Service", "COMPLETED", "2026-11-18", "2026-11-19", null);
        when(repository.maintenance("", "", null)).thenReturn(Arrays.asList(inProgress, completed));

        List<OperationsRecords.Maintenance> result = service.upcomingMaintenance();

        assertEquals(1, result.size());
        assertEquals("IN_PROGRESS", result.get(0).status);
    }

    @Test
    void shiftSummariesUsesTheDemoDate() {
        service.shiftSummaries();
        verify(repository).shiftSummaries(LocalDate.parse(OperationsService.DEMO_DATE));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void maintenanceRejectsUnknownStatus() {
        assertThrows(IllegalArgumentException.class, () -> service.maintenance("NB", "UNKNOWN", null));
        verify(production).validatePlant("NB");
    }

    @Test
    void maintenanceRejectsNonPositiveLineId() {
        assertThrows(IllegalArgumentException.class, () -> service.maintenance("", "", 0L));
        assertThrows(IllegalArgumentException.class, () -> service.maintenance("", "", -5L));
    }

    @Test
    void maintenanceDelegatesToRepositoryWhenValid() {
        when(repository.maintenance("NB", "SCHEDULED", 3L)).thenReturn(Collections.emptyList());

        List<OperationsRecords.Maintenance> result = service.maintenance("NB", "SCHEDULED", 3L);

        assertEquals(0, result.size());
        verify(repository).maintenance("NB", "SCHEDULED", 3L);
    }

    @Test
    void rotaRejectsUnknownShift() {
        assertThrows(IllegalArgumentException.class, () -> service.rota("", "2026-11-19", "EARLY"));
    }

    @Test
    void rotaRejectsInvalidDate() {
        assertThrows(IllegalArgumentException.class, () -> service.rota("", "not-a-date", ""));
    }

    @Test
    void rotaDelegatesToRepositoryWithParsedDate() {
        LocalDate date = LocalDate.parse("2026-11-19");
        when(repository.rota("NB", date, "NIGHT")).thenReturn(Collections.emptyList());

        List<OperationsRecords.RotaEntry> result = service.rota("NB", "2026-11-19", "NIGHT");

        assertEquals(0, result.size());
        verify(repository).rota("NB", date, "NIGHT");
    }
}
