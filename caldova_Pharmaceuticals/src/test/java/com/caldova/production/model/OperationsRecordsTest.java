package com.caldova.production.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OperationsRecordsTest {
    @Test
    void maintenanceExposesHumanReadableStatusAndCssClassForEachKnownStatus() {
        assertEquals("Scheduled", maintenance("SCHEDULED").getStatusLabel());
        assertEquals("scheduled", maintenance("SCHEDULED").getCssClass());
        assertEquals("In progress", maintenance("IN_PROGRESS").getStatusLabel());
        assertEquals("in-progress", maintenance("IN_PROGRESS").getCssClass());
        assertEquals("Completed", maintenance("COMPLETED").getStatusLabel());
        assertEquals("completed", maintenance("COMPLETED").getCssClass());
    }

    @Test
    void maintenanceRejectsUnknownStatusWhenRenderingLabelOrCssClass() {
        assertThrows(IllegalStateException.class, () -> maintenance("BOGUS").getStatusLabel());
        assertThrows(IllegalStateException.class, () -> maintenance("BOGUS").getCssClass());
    }

    @Test
    void shiftSummaryResolvesNamesAndTimesForDayAndNightShifts() {
        OperationsRecords.ShiftSummary day = new OperationsRecords.ShiftSummary("NB", "North Bay", "DAY", 4);
        assertEquals("Day", day.getShiftName());
        assertEquals("06:00", day.getStartTime());
        assertEquals("18:00", day.getEndTime());

        OperationsRecords.ShiftSummary night = new OperationsRecords.ShiftSummary("NB", "North Bay", "NIGHT", 4);
        assertEquals("Night", night.getShiftName());
        assertEquals("18:00", night.getStartTime());
        assertEquals("06:00 (+1 day)", night.getEndTime());
    }

    @Test
    void shiftSummaryRejectsUnknownShiftCodes() {
        OperationsRecords.ShiftSummary bogus = new OperationsRecords.ShiftSummary("NB", "North Bay", "EARLY", 1);
        assertThrows(IllegalStateException.class, bogus::getShiftName);
    }

    @Test
    void rotaEntryResolvesNamesAndTimesForDayAndNightShifts() {
        OperationsRecords.RotaEntry entry = new OperationsRecords.RotaEntry(
                "E1", "Casey Gray", "Operator", "NB", "North Bay", "2026-11-20", "NIGHT");
        assertEquals("Night", entry.getShiftName());
        assertEquals("18:00", entry.getStartTime());
        assertEquals("06:00 (+1 day)", entry.getEndTime());
    }

    private static OperationsRecords.Maintenance maintenance(String status) {
        return new OperationsRecords.Maintenance(1, 1, "L1", "NB", "North Bay", "Title", status,
                "2026-11-01", null, "note");
    }
}
