package com.caldova.production.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LineNotFoundExceptionTest {
    @Test
    void usesAFixedDescriptiveMessage() {
        LineNotFoundException exception = new LineNotFoundException();
        assertEquals("The requested production line was not found.", exception.getMessage());
    }

    @Test
    void isARuntimeExceptionSoItDoesNotRequireDeclaredThrows() {
        assertEquals(RuntimeException.class, LineNotFoundException.class.getSuperclass());
    }
}
