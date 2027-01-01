/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.UnsupportedTypeException;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link UnsupportedTypeException}.
 */
public class UnsupportedTypeExceptionTest {

    /**
     * A simple named type used to verify that the canonical name of the failing
     * type ends up in the generated message.
     */
    private static final class SampleType {
        // marker type without any members
    }

    // ------------------------------------------------------------------
    // forObjectType(Object)
    // ------------------------------------------------------------------

    @Test
    public void testForObjectTypeReturnsNonNullException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("some string");
        assertNotNull("forObjectType must never return null", exception);
    }

    @Test
    public void testForObjectTypeReturnsInstanceOfUnsupportedTypeException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Object());
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));
    }

    @Test
    public void testForObjectTypeIsARuntimeException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Object());
        assertThat("UnsupportedTypeException must be an unchecked exception",
                exception, Matchers.instanceOf(RuntimeException.class));
        assertThat(exception, Matchers.instanceOf(Throwable.class));
    }

    @Test
    public void testForObjectTypeMessageUsesCanonicalNameOfString() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("text");
        assertThat(exception.getMessage(),
                Matchers.is("No accessor type for class java.lang.String available"));
    }

    @Test
    public void testForObjectTypeMessageUsesCanonicalNameOfObject() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Object());
        assertThat(exception.getMessage(),
                Matchers.is("No accessor type for class java.lang.Object available"));
    }

    @Test
    public void testForObjectTypeMessageUsesCanonicalNameOfNestedTestClass() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new SampleType());
        assertThat(exception.getMessage(), Matchers.is(
                "No accessor type for class de.fhlintstone.accessors.UnsupportedTypeExceptionTest.SampleType available"));
    }

    @Test
    public void testForObjectTypeMessageUsesCanonicalNameOfPrimitiveArray() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new int[0]);
        assertThat(exception.getMessage(),
                Matchers.is("No accessor type for class int[] available"));
    }

    @Test
    public void testForObjectTypeMessageMentionsTheFailingClass() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(Integer.valueOf(42));
        String message = exception.getMessage();
        assertThat(message, Matchers.containsString("java.lang.Integer"));
        assertThat(message, Matchers.containsString("accessor"));
        assertThat(message, Matchers.startsWith("No accessor type for class "));
    }

    @Test
    public void testForObjectTypeToStringContainsMessage() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(Boolean.TRUE);
        String text = exception.toString();
        assertThat(text, Matchers.notNullValue());
        assertThat(text, Matchers.containsString("de.fhlintstone.accessors.UnsupportedTypeException"));
        assertThat(text, Matchers.containsString("java.lang.Boolean"));
    }

    @Test
    public void testForObjectTypeHasNoCause() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Object());
        assertNull("The factory method must not attach a cause", exception.getCause());
        assertTrue(exception.getSuppressed().length == 0);
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testForObjectTypeResultCanBeThrownAsUnsupportedTypeException() {
        throw UnsupportedTypeException.forObjectType(new Object());
    }

    @Test
    public void testForObjectTypeResultCanBeCaughtAsRuntimeException() {
        try {
            throw UnsupportedTypeException.forObjectType("value");
        } catch (RuntimeException caught) {
            assertTrue(caught instanceof UnsupportedTypeException);
            assertEquals("No accessor type for class java.lang.String available", caught.getMessage());
            return;
        }
        fail("Expected the exception thrown by forObjectType to be catchable");
    }

    @Test(expected = NullPointerException.class)
    public void testForObjectTypeWithNullThrowsNullPointerException() {
        UnsupportedTypeException.forObjectType(null);
    }

    @Test
    public void testForObjectTypeCreatesDistinctInstances() {
        UnsupportedTypeException first = UnsupportedTypeException.forObjectType("a");
        UnsupportedTypeException second = UnsupportedTypeException.forObjectType("a");
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("Each call must create a new exception instance", first, second);
        assertEquals(first.getMessage(), second.getMessage());
    }

    @Test
    public void testForObjectTypeMessagesDifferForDifferentTypes() {
        String messageForObject = UnsupportedTypeException.forObjectType(new Object()).getMessage();
        String messageForString = UnsupportedTypeException.forObjectType("").getMessage();
        assertNotEquals(messageForObject, messageForString);
    }

    // ------------------------------------------------------------------
    // forStringConversion(Object)
    // ------------------------------------------------------------------

    @Test
    public void testForStringConversionReturnsNonNullException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Object());
        assertNotNull("forStringConversion must never return null", exception);
    }

    @Test
    public void testForStringConversionReturnsInstanceOfUnsupportedTypeException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(17);
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));
    }

    @Test
    public void testForStringConversionIsARuntimeException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(17);
        assertThat(exception, Matchers.instanceOf(RuntimeException.class));
        assertThat(exception, Matchers.instanceOf(Throwable.class));
    }

    @Test
    public void testForStringConversionMessageUsesCanonicalNameOfString() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion("text");
        assertThat(exception.getMessage(), Matchers.is(
                "An instance of class java.lang.String cannot be converted to a string representation"));
    }

    @Test
    public void testForStringConversionMessageUsesCanonicalNameOfObject() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Object());
        assertThat(exception.getMessage(), Matchers.is(
                "An instance of class java.lang.Object cannot be converted to a string representation"));
    }

    @Test
    public void testForStringConversionMessageUsesCanonicalNameOfNestedTestClass() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new SampleType());
        assertThat(exception.getMessage(), Matchers.is(
                "An instance of class de.fhlintstone.accessors.UnsupportedTypeExceptionTest.SampleType cannot be converted to a string representation"));
    }

    @Test
    public void testForStringConversionMessageUsesCanonicalNameOfPrimitiveArray() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new long[]{1L});
        assertThat(exception.getMessage(), Matchers.is(
                "An instance of class long[] cannot be converted to a string representation"));
    }

    @Test
    public void testForStringConversionMessageMentionsTheFailingClass() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(Double.valueOf(1.5d));
        String message = exception.getMessage();
        assertThat(message, Matchers.containsString("java.lang.Double"));
        assertThat(message, Matchers.containsString("cannot be converted to a string representation"));
        assertThat(message, Matchers.startsWith("An instance of class "));
    }

    @Test
    public void testForStringConversionToStringContainsMessage() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(Character.valueOf('x'));
        String text = exception.toString();
        assertThat(text, Matchers.notNullValue());
        assertThat(text, Matchers.containsString("de.fhlintstone.accessors.UnsupportedTypeException"));
        assertThat(text, Matchers.containsString("java.lang.Character"));
    }

    @Test
    public void testForStringConversionHasNoCause() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Object());
        assertNull("The factory method must not attach a cause", exception.getCause());
        assertTrue(exception.getSuppressed().length == 0);
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testForStringConversionResultCanBeThrownAsUnsupportedTypeException() {
        throw UnsupportedTypeException.forStringConversion(new Object());
    }

    @Test
    public void testForStringConversionResultCanBeCaughtAsRuntimeException() {
        try {
            throw UnsupportedTypeException.forStringConversion(1234);
        } catch (RuntimeException caught) {
            assertTrue(caught instanceof UnsupportedTypeException);
            assertEquals("An instance of class java.lang.Integer cannot be converted to a string representation",
                    caught.getMessage());
            return;
        }
        fail("Expected the exception thrown by forStringConversion to be catchable");
    }

    @Test(expected = NullPointerException.class)
    public void testForStringConversionWithNullThrowsNullPointerException() {
        UnsupportedTypeException.forStringConversion(null);
    }

    @Test
    public void testForStringConversionCreatesDistinctInstances() {
        UnsupportedTypeException first = UnsupportedTypeException.forStringConversion("a");
        UnsupportedTypeException second = UnsupportedTypeException.forStringConversion("a");
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("Each call must create a new exception instance", first, second);
        assertEquals(first.getMessage(), second.getMessage());
    }

    // ------------------------------------------------------------------
    // Relationship between both factory methods
    // ------------------------------------------------------------------

    @Test
    public void testFactoryMethodsProduceDifferentMessagesForTheSameInstance() {
        Object instance = new Object();
        String objectTypeMessage = UnsupportedTypeException.forObjectType(instance).getMessage();
        String stringConversionMessage = UnsupportedTypeException.forStringConversion(instance).getMessage();

        assertEquals("No accessor type for class java.lang.Object available", objectTypeMessage);
        assertEquals("An instance of class java.lang.Object cannot be converted to a string representation",
                stringConversionMessage);
        assertNotEquals(objectTypeMessage, stringConversionMessage);
    }

    @Test
    public void testBothFactoryMethodsIncludeTheCanonicalNameOfTheGivenType() {
        Object instance = "payload";
        String canonicalName = instance.getClass().getCanonicalName();

        assertThat(UnsupportedTypeException.forObjectType(instance).getMessage(),
                Matchers.containsString(canonicalName));
        assertThat(UnsupportedTypeException.forStringConversion(instance).getMessage(),
                Matchers.containsString(canonicalName));
    }

    @Test
    public void testExceptionsCarryAStackTrace() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("stacked");
        assertNotNull(exception.getStackTrace());
        assertTrue("The factory method should fill in the stack trace",
                exception.getStackTrace().length > 0);
    }
}
