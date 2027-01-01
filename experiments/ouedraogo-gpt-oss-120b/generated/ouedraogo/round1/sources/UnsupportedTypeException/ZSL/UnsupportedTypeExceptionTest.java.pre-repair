package de.fhlintstone.accessors;

import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;

import static org.junit.Assert.*;

public class UnsupportedTypeExceptionTest {

    @Test
    public void testForObjectTypeMessage_WithString() {
        String obj = "sample";
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(obj);

        // verify type
        assertTrue(ex instanceof UnsupportedTypeException);
        // verify message format
        assertEquals(
                "No accessor type for class java.lang.String available",
                ex.getMessage()
        );
        // verify no cause is set
        assertNull(ex.getCause());
    }

    @Test
    public void testForStringConversionMessage_WithInteger() {
        Integer obj = 42;
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(obj);

        assertTrue(ex instanceof UnsupportedTypeException);
        assertEquals(
                "An instance of class java.lang.Integer cannot be converted to a string representation",
                ex.getMessage()
        );
        assertNull(ex.getCause());
    }

    @Test(expected = NullPointerException.class)
    public void testForObjectType_NullObject_ThrowsNPE() {
        UnsupportedTypeException.forObjectType(null);
    }

    @Test(expected = NullPointerException.class)
    public void testForStringConversion_NullObject_ThrowsNPE() {
        UnsupportedTypeException.forStringConversion(null);
    }

    @Test
    public void testForObjectType_WithAnonymousClass_UsesNullCanonicalName() {
        Object anon = new Object() {
            // anonymous subclass
        };
        // Anonymous classes have a null canonical name
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(anon);
        assertEquals(
                "No accessor type for class null available",
                ex.getMessage()
        );
    }

    @Test
    public void testForStringConversion_WithAnonymousClass_UsesNullCanonicalName() {
        Object anon = new Object() {
            // anonymous subclass
        };
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(anon);
        assertEquals(
                "An instance of class null cannot be converted to a string representation",
                ex.getMessage()
        );
    }

    @Test
    public void testExceptionIsRuntimeException() {
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(new Object());
        assertTrue(ex instanceof RuntimeException);
        assertTrue(RuntimeException.class.isAssignableFrom(ex.getClass()));
    }
}
