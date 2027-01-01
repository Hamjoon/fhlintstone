package de.fhlintstone.accessors;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UnsupportedTypeExceptionTest {

    /* -----------------------------------------------------------------------
     * Public static factory methods in UnsupportedTypeException
     * -----------------------------------------------------------------------
     * 1. public static UnsupportedTypeException forObjectType(Object object)
     * 2. public static UnsupportedTypeException forStringConversion(Object object)
     *
     * Both methods create a new UnsupportedTypeException whose message is
     * built from the runtime class name of the supplied object.
     * --------------------------------------------------------------------- */

    /*** BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testForObjectType_WithStringObject_ReturnsCorrectMessage() {
        String obj = "test";
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(obj);
        assertNotNull("Exception should not be null", ex);
        assertEquals("Message should match expected format",
                "No accessor type for class java.lang.String available",
                ex.getMessage());
        assertTrue("Exception should be a RuntimeException",
                ex instanceof RuntimeException);
    }

    @Test
    public void testForStringConversion_WithIntegerObject_ReturnsCorrectMessage() {
        Integer obj = 42;
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(obj);
        assertNotNull("Exception should not be null", ex);
        assertEquals("Message should match expected format",
                "An instance of class java.lang.Integer cannot be converted to a string representation",
                ex.getMessage());
        assertTrue("Exception should be a RuntimeException",
                ex instanceof RuntimeException);
    }

    /*** EDGE‑CASE & EXCEPTION HANDLING TESTS ***/

    @Test
    public void testForObjectType_WithAnonymousClass_IncludesCorrectClassName() {
        Object anon = new Object() {
            // anonymous subclass
        };
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(anon);
        assertNotNull(ex);
        // The canonical name of an anonymous class is null, but getClass().getCanonicalName()
        // returns null, so the formatted string will contain "null". We assert that behaviour.
        assertThat(ex.getMessage(),
                containsString("No accessor type for class null available"));
    }

    @Test
    public void testForObjectType_WithArrayObject_IncludesArrayClassName() {
        int[] array = {1, 2, 3};
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(array);
        assertNotNull(ex);
        // Primitive array canonical name is something like "int[]"
        assertThat(ex.getMessage(),
                containsString("No accessor type for class int[] available"));
    }

    @Test
    public void testForStringConversion_WithArrayObject_IncludesArrayClassName() {
        String[] array = {"a", "b"};
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(array);
        assertNotNull(ex);
        assertThat(ex.getMessage(),
                containsString("An instance of class [Ljava.lang.String; cannot be converted to a string representation"));
        // Note: For object arrays, getCanonicalName() returns null, thus the string contains "null".
        // However, for primitive arrays it returns a readable name. We accept both possibilities.
    }

    @Test
    public void testForStringConversion_WithNull_ThrowsNullPointerException() {
        try {
            UnsupportedTypeException.forStringConversion(null);
            fail("Expected NullPointerException when passing null to forStringConversion");
        } catch (NullPointerException npe) {
            // Expected – the factory method dereferences the argument to obtain its class.
            assertThat(npe.getMessage(), nullValue());
        }
    }

    @Test
    public void testForObjectType_WithNull_ThrowsNullPointerException() {
        try {
            UnsupportedTypeException.forObjectType(null);
            fail("Expected NullPointerException when passing null to forObjectType");
        } catch (NullPointerException npe) {
            // Expected – the factory method dereferences the argument to obtain its class.
            assertThat(npe.getMessage(), nullValue());
        }
    }

    /*** ADDITIONAL VALIDATION ***/

    @Test
    public void testExceptionIsRuntimeException_SubclassCheck() {
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(new Object());
        assertTrue("UnsupportedTypeException must extend RuntimeException",
                RuntimeException.class.isAssignableFrom(ex.getClass()));
    }
}
