package com.caldova.production.service;

import com.caldova.production.model.OperationsRecords;
import com.caldova.production.repository.OperationsRepository;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class OperationsServiceTest {
    private final OperationsRepository repository = mock(OperationsRepository.class);
    private final ProductionService production = mock(ProductionService.class);
    private final OperationsService service = new OperationsService(repository, production);

    @BeforeEach
    void resetMocks() {
        reset(repository, production);
    }

    @Test
    void plantSummariesDelegatesDirectlyToTheRepository() {
        List<OperationsRecords.PlantSummary> summaries = List.of(
                new OperationsRecords.PlantSummary("NB", "North Bay", 10, 8, 1, 1));
        when(repository.plantSummaries()).thenReturn(summaries);

        assertEquals(summaries, service.plantSummaries());
        verify(repository).plantSummaries();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void upcomingMaintenanceExcludesCompletedWorkItems() {
        OperationsRecords.Maintenance completed = new OperationsRecords.Maintenance(
                1, 1, "L1", "NB", "North Bay", "Inspection", "COMPLETED", "2026-11-01", "2026-11-02", "note");
        OperationsRecords.Maintenance inProgress = new OperationsRecords.Maintenance(
                2, 2, "L2", "NB", "North Bay", "Service", "IN_PROGRESS", "2026-11-03", null, "note");
        when(repository.maintenance("", "", null)).thenReturn(List.of(completed, inProgress));

        List<OperationsRecords.Maintenance> result = service.upcomingMaintenance();

        assertEquals(1, result.size());
        assertEquals(inProgress, result.get(0));
    }

    @Test
    void shiftSummariesUsesTheFixedDemoDate() {
        service.shiftSummaries();
        verify(repository).shiftSummaries(java.time.LocalDate.parse(OperationsService.DEMO_DATE));
    }

    @Test
    void maintenanceValidatesPlantBeforeQueryingTheRepository() {
        doThrow(new IllegalArgumentException("bad plant")).when(production).validatePlant("XX");

        assertThrows(IllegalArgumentException.class, () -> service.maintenance("XX", "", null));
        verifyNoInteractions(repository);
    }

    @Test
    void maintenanceRejectsUnknownStatusValues() {
        assertThrows(IllegalArgumentException.class, () -> service.maintenance("", "UNKNOWN", null));
        verify(production).validatePlant("");
        verifyNoInteractions(repository);
    }

    @Test
    void maintenanceRejectsNonPositiveLineIds() {
        assertThrows(IllegalArgumentException.class, () -> service.maintenance("", "", 0L));
        assertThrows(IllegalArgumentException.class, () -> service.maintenance("", "", -5L));
        verifyNoInteractions(repository);
    }

    @Test
    void maintenanceAcceptsValidFiltersAndDelegates() {
        service.maintenance("NB", "COMPLETED", 2L);
        verify(production).validatePlant("NB");
        verify(repository).maintenance("NB", "COMPLETED", 2L);
    }

    @Test
    void rotaValidatesPlantAndShiftBeforeParsingTheDate() {
        assertThrows(IllegalArgumentException.class, () -> service.rota("", "2026-11-20", "EARLY"));
        verifyNoInteractions(repository);
    }

    @Test
    void rotaRejectsInvalidDates() {
        assertThrows(IllegalArgumentException.class, () -> service.rota("", "2026-02-30", ""));
        verifyNoInteractions(repository);
    }

    @Test
    void rotaAcceptsValidInputsAndDelegates() {
        service.rota("NB", "2026-11-20", "NIGHT");
        verify(production).validatePlant("NB");
        verify(repository).rota("NB", java.time.LocalDate.parse("2026-11-20"), "NIGHT");
    }
}
