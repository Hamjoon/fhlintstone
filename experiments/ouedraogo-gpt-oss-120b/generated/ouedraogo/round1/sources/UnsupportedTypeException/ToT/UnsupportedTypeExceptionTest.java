package de.fhlintstone.accessors;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UnsupportedTypeExceptionTest {

    /** Simple POJO used for testing */
    private static class SamplePojo {
        // no content needed
    }

    /** Inner class to verify canonical name handling for inner types */
    private static class Outer {
        static class Inner {
        }
    }

    @Test
    public void forObjectType_withString_returnsCorrectMessage() {
        String payload = "test";
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(payload);
        assertNotNull("Exception should not be null", ex);
        String expected = "No accessor type for class java.lang.String available";
        assertEquals("Message should match the expected format", expected, ex.getMessage());
    }

    @Test
    public void forObjectType_withCustomPojo_returnsCorrectMessage() {
        SamplePojo pojo = new SamplePojo();
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(pojo);
        assertNotNull(ex);
        String expected = "No accessor type for class de.fhlintstone.accessors.UnsupportedTypeExceptionTest$SamplePojo available";
        assertEquals(expected, ex.getMessage());
    }

    @Test
    public void forObjectType_withInnerClass_returnsCorrectMessage() {
        Outer.Inner inner = new Outer.Inner();
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(inner);
        assertNotNull(ex);
        String expected = "No accessor type for class de.fhlintstone.accessors.UnsupportedTypeExceptionTest$Outer$Inner available";
        assertEquals(expected, ex.getMessage());
    }

    @Test
    public void forObjectType_withAnonymousClass_handlesNullCanonicalName() {
        Object anonymous = new Object() {
            // anonymous subclass
        };
        UnsupportedTypeException ex = UnsupportedTypeException.forObjectType(anonymous);
        assertNotNull(ex);
        // For anonymous classes getCanonicalName() returns null, so the message should contain the literal "null"
        assertThat(ex.getMessage(), containsString("class null"));
    }

    @Test(expected = NullPointerException.class)
    public void forObjectType_withNull_throwsNullPointerException() {
        UnsupportedTypeException.forObjectType(null);
    }

    @Test
    public void forStringConversion_withInteger_returnsCorrectMessage() {
        Integer number = 42;
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(number);
        assertNotNull(ex);
        String expected = "An instance of class java.lang.Integer cannot be converted to a string representation";
        assertEquals(expected, ex.getMessage());
    }

    @Test
    public void forStringConversion_withArray_returnsCorrectMessage() {
        int[] array = {1, 2, 3};
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(array);
        assertNotNull(ex);
        // canonical name for int[] is "int[]"
        String expected = "An instance of class int[] cannot be converted to a string representation";
        assertEquals(expected, ex.getMessage());
    }

    @Test
    public void forStringConversion_withAnonymousClass_handlesNullCanonicalName() {
        Object anonymous = new Object() {
            // anonymous subclass
        };
        UnsupportedTypeException ex = UnsupportedTypeException.forStringConversion(anonymous);
        assertNotNull(ex);
        assertThat(ex.getMessage(), containsString("class null"));
    }

    @Test(expected = NullPointerException.class)
    public void forStringConversion_withNull_throwsNullPointerException() {
        UnsupportedTypeException.forStringConversion(null);
    }
}
