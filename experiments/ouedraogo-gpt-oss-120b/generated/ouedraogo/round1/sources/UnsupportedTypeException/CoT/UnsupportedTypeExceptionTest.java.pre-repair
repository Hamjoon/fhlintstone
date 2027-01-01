package de.fhlintstone.accessors;

import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UnsupportedTypeExceptionTest {

    /* ----------------------------------------------------------------------
     * List of public methods (signatures) in UnsupportedTypeException
     * ----------------------------------------------------------------------
     * public static UnsupportedTypeException forObjectType(Object object)
     * public static UnsupportedTypeException forStringConversion(Object object)
     * ---------------------------------------------------------------------- */

    /** 
     * Verify that {@code forObjectType(Object)} returns an exception with the
     * expected message when a normal (non‑null) object is supplied.
     */
    @Test
    public void testForObjectTypeMessage() {
        String sample = "sample string";
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(sample);
        assertNotNull("Exception should not be null", ex);
        assertThat(ex, instanceOf(RuntimeException.class));
        String expectedMessage = "No accessor type for class java.lang.String available";
        assertEquals("Message should match expected format", expectedMessage, ex.getMessage());
    }

    /**
     * Verify that {@code forObjectType(Object)} throws a {@link NullPointerException}
     * when the supplied argument is {@code null}. The method dereferences the
     * argument to obtain its class, so a NPE is the documented behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testForObjectTypeWithNull() {
        UnsupportedTypeException.forObjectType(null);
    }

    /**
     * Verify that {@code forStringConversion(Object)} returns an exception with the
     * expected message for a regular object.
     */
    @Test
    public void testForStringConversionMessage() {
        Integer number = 42;
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(number);
        assertNotNull("Exception should not be null", ex);
        assertThat(ex, instanceOf(RuntimeException.class));
        String expectedMessage = "An instance of class java.lang.Integer cannot be converted to a string representation";
        assertEquals("Message should match expected format", expectedMessage, ex.getMessage());
    }

    /**
     * Verify that {@code forStringConversion(Object)} throws a {@link NullPointerException}
     * when the supplied argument is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testForStringConversionWithNull() {
        UnsupportedTypeException.forStringConversion(null);
    }

    /**
     * Edge case: pass an anonymous class instance.  Anonymous classes have a
     * {@code null} canonical name, which should be rendered as the literal string
     * “null” in the exception message, not cause a failure.
     */
    @Test
    public void testForObjectTypeWithAnonymousClass() {
        Object anonymous = new Object() { /* anonymous subclass */ };
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(anonymous);
        assertNotNull(ex);
        // The canonical name for an anonymous class is null, so the message should contain "null"
        assertThat(ex.getMessage(), containsString("class null"));
        assertThat(ex.getMessage(), startsWith("No accessor type for class "));
        assertThat(ex.getMessage(), endsWith("available"));
    }

    /**
     * Edge case: pass a local (non‑static) class instance which also may have a
     * {@code null} canonical name. The method should still build a message
     * without throwing an exception.
     */
    @Test
    public void testForStringConversionWithLocalClass() {
        class LocalClass { }
        LocalClass localInstance = new LocalClass();
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(localInstance);
        assertNotNull(ex);
        // If canonical name is null, the message will contain "class null"
        assertThat(ex.getMessage(), containsString("class null"));
        assertThat(ex.getMessage(), startsWith("An instance of class "));
        assertThat(ex.getMessage(), endsWith("cannot be converted to a string representation"));
    }
}
