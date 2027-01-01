
package de.fhlintstone.accessors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import org.hamcrest.Matchers;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link UnsupportedTypeException}.
 */
public class UnsupportedTypeExceptionTest {

    /**
     * A plain helper type used to verify that arbitrary (non JDK) types are supported
     * by the factory methods.
     */
    public static final class CustomType {
        // no members needed, this type is only used as an argument
    }

    // ------------------------------------------------------------------
    // forObjectType
    // ------------------------------------------------------------------

    @Test
    public void testForObjectTypeReturnsNonNullException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("foo");
        assertNotNull(exception);
    }

    @Test
    public void testForObjectTypeIsAnUnsupportedTypeExceptionAndRuntimeException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("foo");
        assertTrue(exception instanceof UnsupportedTypeException);
        assertTrue("UnsupportedTypeException must be unchecked",
                exception instanceof RuntimeException);
    }

    @Test
    public void testForObjectTypeMessageForString() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("foo");
        assertEquals("No accessor type for class java.lang.String available", exception.getMessage());
    }

    @Test
    public void testForObjectTypeMessageForInteger() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(Integer.valueOf(42));
        assertEquals("No accessor type for class java.lang.Integer available", exception.getMessage());
    }

    @Test
    public void testForObjectTypeMessageForObject() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Object());
        assertEquals("No accessor type for class java.lang.Object available", exception.getMessage());
    }

    @Test
    public void testForObjectTypeMessageForCollection() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new ArrayList<String>());
        assertEquals("No accessor type for class java.util.ArrayList available", exception.getMessage());
    }

    @Test
    public void testForObjectTypeMessageForMap() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new HashMap<String, String>());
        assertEquals("No accessor type for class java.util.HashMap available", exception.getMessage());
    }

    @Test
    public void testForObjectTypeMessageForDate() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Date(0L));
        assertEquals("No accessor type for class java.util.Date available", exception.getMessage());
    }

    @Test
    public void testForObjectTypeMessageForBigDecimal() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(BigDecimal.ONE);
        assertEquals("No accessor type for class java.math.BigDecimal available", exception.getMessage());
    }

    @Test
    public void testForObjectTypeUsesCanonicalNameOfNestedClass() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new CustomType());
        assertNotNull(exception.getMessage());
        assertThat(exception.getMessage(), Matchers.startsWith("No accessor type for class "));
        assertThat(exception.getMessage(), Matchers.endsWith(" available"));
        assertThat(exception.getMessage(), Matchers.containsString("CustomType"));
    }

    @Test
    public void testForObjectTypeMessageForArray() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new String[] {"a", "b"});
        assertEquals("No accessor type for class [Ljava.lang.String; available", exception.getMessage());
    }

    @Test
    public void testForObjectTypeIgnoresActualValueOfTheObject() {
        UnsupportedTypeException empty = UnsupportedTypeException.forObjectType("");
        UnsupportedTypeException filled = UnsupportedTypeException.forObjectType("some content");
        assertEquals(empty.getMessage(), filled.getMessage());
    }

    @Test
    public void testForObjectTypeHasNoCause() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("foo");
        assertNull(exception.getCause());
    }

    @Test
    public void testForObjectTypeToStringContainsClassNameAndMessage() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("foo");
        String text = exception.toString();
        assertNotNull(text);
        assertTrue(text, text.startsWith(UnsupportedTypeException.class.getName()));
        assertTrue(text, text.contains("No accessor type for class java.lang.String available"));
    }

    @Test
    public void testForObjectTypeCreatesNewInstanceEveryTime() {
        Object object = "foo";
        UnsupportedTypeException first = UnsupportedTypeException.forObjectType(object);
        UnsupportedTypeException second = UnsupportedTypeException.forObjectType(object);
        assertNotNull(first);
        assertNotNull(second);
        assertFalse("each call must return a fresh exception instance", first == second);
        assertEquals(first.getMessage(), second.getMessage());
    }

    @Test
    public void testForObjectTypeWithNullThrowsNullPointerException() {
        try {
            UnsupportedTypeException.forObjectType(null);
            fail("expected a NullPointerException for a null argument");
        } catch (NullPointerException expected) {
            // expected: getClass() cannot be invoked on null
        }
    }

    @Test
    public void testForObjectTypeResultCanBeThrownAndCaught() {
        try {
            throw UnsupportedTypeException.forObjectType(new Object());
        } catch (UnsupportedTypeException caught) {
            assertEquals("No accessor type for class java.lang.Object available", caught.getMessage());
        }
    }

    @Test
    public void testForObjectTypeResultCanBeCaughtAsRuntimeException() {
        try {
            throw UnsupportedTypeException.forObjectType("foo");
        } catch (RuntimeException caught) {
            assertTrue(caught instanceof UnsupportedTypeException);
            assertEquals("No accessor type for class java.lang.String available", caught.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // forStringConversion
    // ------------------------------------------------------------------

    @Test
    public void testForStringConversionReturnsNonNullException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion("foo");
        assertNotNull(exception);
    }

    @Test
    public void testForStringConversionIsAnUnsupportedTypeExceptionAndRuntimeException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion("foo");
        assertTrue(exception instanceof UnsupportedTypeException);
        assertTrue("UnsupportedTypeException must be unchecked",
                exception instanceof RuntimeException);
    }

    @Test
    public void testForStringConversionMessageForString() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion("foo");
        assertEquals("An instance of class java.lang.String cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void testForStringConversionMessageForInteger() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(Integer.valueOf(7));
        assertEquals(
                "An instance of class java.lang.Integer cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void testForStringConversionMessageForObject() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Object());
        assertEquals(
                "An instance of class java.lang.Object cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void testForStringConversionMessageForArrayList() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new ArrayList<Object>());
        assertEquals(
                "An instance of class java.util.ArrayList cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void testForStringConversionMessageForDate() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Date());
        assertEquals("An instance of class java.util.Date cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void testForStringConversionUsesCanonicalNameOfNestedClass() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new CustomType());
        assertNotNull(exception.getMessage());
        assertThat(exception.getMessage(), Matchers.startsWith("An instance of class "));
        assertThat(exception.getMessage(), Matchers.endsWith(" cannot be converted to a string representation"));
        assertThat(exception.getMessage(), Matchers.containsString("CustomType"));
    }

    @Test
    public void testForStringConversionMessageForArray() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new int[] {1, 2, 3});
        assertEquals("An instance of class [I cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void testForStringConversionIgnoresActualValueOfTheObject() {
        UnsupportedTypeException empty = UnsupportedTypeException.forStringConversion("");
        UnsupportedTypeException filled = UnsupportedTypeException.forStringConversion("some content");
        assertEquals(empty.getMessage(), filled.getMessage());
    }

    @Test
    public void testForStringConversionHasNoCause() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion("foo");
        assertNull(exception.getCause());
    }

    @Test
    public void testForStringConversionToStringContainsClassNameAndMessage() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion("foo");
        String text = exception.toString();
        assertNotNull(text);
        assertTrue(text, text.startsWith(UnsupportedTypeException.class.getName()));
        assertTrue(text,
                text.contains("An instance of class java.lang.String cannot be converted to a string representation"));
    }

    @Test
    public void testForStringConversionCreatesNewInstanceEveryTime() {
        Object object = "foo";
        UnsupportedTypeException first = UnsupportedTypeException.forStringConversion(object);
        UnsupportedTypeException second = UnsupportedTypeException.forStringConversion(object);
        assertNotNull(first);
        assertNotNull(second);
        assertFalse("each call must return a fresh exception instance", first == second);
        assertEquals(first.getMessage(), second.getMessage());
    }

    @Test
    public void testForStringConversionWithNullThrowsNullPointerException() {
        try {
            UnsupportedTypeException.forStringConversion(null);
            fail("expected a NullPointerException for a null argument");
        } catch (NullPointerException expected) {
            // expected: getClass() cannot be invoked on null
        }
    }

    @Test
    public void testForStringConversionResultCanBeThrownAndCaught() {
        try {
            throw UnsupportedTypeException.forStringConversion(new Object());
        } catch (UnsupportedTypeException caught) {
            assertEquals(
                    "An instance of class java.lang.Object cannot be converted to a string representation",
                    caught.getMessage());
        }
    }

    @Test
    public void testForStringConversionResultCanBeCaughtAsRuntimeException() {
        try {
            throw UnsupportedTypeException.forStringConversion("foo");
        } catch (RuntimeException caught) {
            assertTrue(caught instanceof UnsupportedTypeException);
            assertEquals("An instance of class java.lang.String cannot be converted to a string representation",
                    caught.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Combination of both factory methods
    // ------------------------------------------------------------------

    @Test
    public void testBothFactoryMethodsProduceDifferentMessagesForSameType() {
        Object object = "foo";
        UnsupportedTypeException objectTypeException = UnsupportedTypeException.forObjectType(object);
        UnsupportedTypeException stringConversionException = UnsupportedTypeException.forStringConversion(object);

        assertNotTheSameMessage(objectTypeException, stringConversionException);

        assertTrue(objectTypeException.getMessage(),
                objectTypeException.getMessage().startsWith("No accessor type for class "));
        assertTrue(stringConversionException.getMessage(),
                stringConversionException.getMessage().startsWith("An instance of class "));
    }

    @Test
    public void testBothFactoryMethodsReportSameTypeName() {
        Object object = new Date(0L);
        String objectTypeMessage = UnsupportedTypeException.forObjectType(object).getMessage();
        String stringConversionMessage = UnsupportedTypeException.forStringConversion(object).getMessage();

        assertThat(objectTypeMessage, Matchers.containsString("java.util.Date"));
        assertThat(stringConversionMessage, Matchers.containsString("java.util.Date"));
    }

    private static void assertNotTheSameMessage(Throwable first, Throwable second) {
        assertNotNull(first.getMessage());
        assertNotNull(second.getMessage());
        assertFalse("the two factory methods must produce different messages",
                first.getMessage().equals(second.getMessage()));
    }

    /**
     * Sanity check that the exception type itself is stable and reusable.
     */
    @Test
    public void testExceptionIsReusableAfterCatching() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("foo");
        String firstMessage = exception.getMessage();
        String secondMessage = exception.getMessage();
        assertSame("message must not change between calls", firstMessage, secondMessage);
    }
}

