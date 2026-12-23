package com.elleined.quickresponsecodeapi.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

class QuickResponseExceptionTest {

    @Test
    void constructor_withMessage_preservesMessageAndIsRuntimeException() {
        QuickResponseException ex = new QuickResponseException("custom failure");

        assertInstanceOf(RuntimeException.class, ex);
        assertEquals("custom failure", ex.getMessage());
    }

    @Test
    void constructor_withNullMessage_allowsNullMessage() {
        QuickResponseException ex = new QuickResponseException(null);

        assertNull(ex.getMessage());
    }
}
