package com.caldova.production.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LineStatusTest {
    @Test
    void runningHasExpectedLabelAndCssClass() {
        assertEquals("Running", LineStatus.RUNNING.getLabel());
        assertEquals("running", LineStatus.RUNNING.getCssClass());
    }

    @Test
    void attentionHasExpectedLabelAndCssClass() {
        assertEquals("Attention", LineStatus.ATTENTION.getLabel());
        assertEquals("attention", LineStatus.ATTENTION.getCssClass());
    }

    @Test
    void stoppedHasExpectedLabelAndCssClass() {
        assertEquals("Stopped", LineStatus.STOPPED.getLabel());
        assertEquals("stopped", LineStatus.STOPPED.getCssClass());
    }

    @Test
    void valueOfRejectsUnknownNames() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> LineStatus.valueOf("UNKNOWN"));
    }
}
