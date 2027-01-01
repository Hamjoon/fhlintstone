package de.fhlintstone.accessors;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class UnsupportedTypeExceptionTest {

    // -----------------------------------------------------------------
    // Tests for UnsupportedTypeException.forObjectType(Object)
    // -----------------------------------------------------------------

    @Test
    public void forObjectType_withStandardClass_returnsCorrectMessage() {
        String payload = "test";
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(payload);
        assertThat(ex, instanceOf(UnsupportedTypeException.class));
        assertEquals(
                "No accessor type for class java.lang.String available",
                ex.getMessage());
    }

    @Test
    public void forObjectType_withArray_returnsCorrectMessage() {
        int[] numbers = {1, 2, 3};
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(numbers);
        // int[] canonical name is "int[]"
        assertEquals(
                "No accessor type for class int[] available",
                ex.getMessage());
    }

    @Test
    public void forObjectType_withAnonymousClass_returnsCorrectMessage() {
        Object anon = new Object() {
            // anonymous subclass
        };
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(anon);
        // canonical name of anonymous class is null, fallback to null string in message
        // According to Class#getCanonicalName, anonymous classes return null.
        // The String.format will substitute "null" for the %s placeholder.
        assertEquals(
                "No accessor type for class null available",
                ex.getMessage());
    }

    @Test(expected = NullPointerException.class)
    public void forObjectType_withNull_throwsNullPointerException() {
        UnsupportedTypeException.forObjectType(null);
    }

    // -----------------------------------------------------------------
    // Tests for UnsupportedTypeException.forStringConversion(Object)
    // -----------------------------------------------------------------

    @Test
    public void forStringConversion_withStandardClass_returnsCorrectMessage() {
        Double payload = 3.14;
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(payload);
        assertThat(ex, instanceOf(UnsupportedTypeException.class));
        assertEquals(
                "An instance of class java.lang.Double cannot be converted to a string representation",
                ex.getMessage());
    }

    @Test
    public void forStringConversion_withArray_returnsCorrectMessage() {
        String[] words = {"hello", "world"};
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(words);
        assertEquals(
                "An instance of class java.lang.String[] cannot be converted to a string representation",
                ex.getMessage());
    }

    @Test
    public void forStringConversion_withAnonymousClass_returnsCorrectMessage() {
        Object anon = new Object() {
            // anonymous subclass
        };
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(anon);
        // As above, canonical name is null → "null" in the formatted string
        assertEquals(
                "An instance of class null cannot be converted to a string representation",
                ex.getMessage());
    }

    @Test(expected = NullPointerException.class)
    public void forStringConversion_withNull_throwsNullPointerException() {
        UnsupportedTypeException.forStringConversion(null);
    }

    // -----------------------------------------------------------------
    // Additional sanity checks
    // -----------------------------------------------------------------

    @Test
    public void exception_isRuntimeException() {
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(new Object());
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    public void exception_hasNoCauseByDefault() {
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(new Object());
        assertNull(ex.getCause());
    }
}
