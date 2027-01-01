/*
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
 */
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.UnsupportedTypeException;

import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link UnsupportedTypeException}.
 *
 * <p>The only constructor of the class under test is private, therefore every
 * instance used here is created through the public factory methods
 * {@link UnsupportedTypeException#forObjectType(Object)} and
 * {@link UnsupportedTypeException#forStringConversion(Object)}. Nothing is
 * mocked - the class has no collaborators.</p>
 */
public class UnsupportedTypeExceptionTest {

    private static final String ACCESSOR_PREFIX = "No accessor type for class ";
    private static final String ACCESSOR_SUFFIX = " available";
    private static final String CONVERSION_PREFIX = "An instance of class ";
    private static final String CONVERSION_SUFFIX = " cannot be converted to a string representation";

    /**
     * Stand-in for a domain type an accessor generator would refuse. Being a
     * static member of this test class its canonical name is dotted, not the
     * binary "$" form.
     */
    static class AccessorTarget {
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static void rethrowForObjectType(Object object) {
        throw UnsupportedTypeException.forObjectType(object);
    }

    private static void rethrowForStringConversion(Object object) {
        throw UnsupportedTypeException.forStringConversion(object);
    }

    // ------------------------------------------------------------------
    // UnsupportedTypeException.forObjectType(Object)
    // ------------------------------------------------------------------

    @Test
    public void forObjectTypeReportsCanonicalNameOfSimpleType() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Object());

        assertNotNull("the factory must always return an exception", exception);
        assertEquals(ACCESSOR_PREFIX + "java.lang.Object" + ACCESSOR_SUFFIX, exception.getMessage());
    }

    @Test
    public void forObjectTypeUsesCanonicalAndNotBinaryNameForNestedTypes() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new AccessorTarget());

        String expected = ACCESSOR_PREFIX + AccessorTarget.class.getCanonicalName() + ACCESSOR_SUFFIX;
        assertEquals(expected, exception.getMessage());
        // canonical names are dot separated, binary names would contain a '$'
        assertFalse("canonical name must be used", exception.getMessage().contains("$"));
    }

    @Test
    public void forObjectTypeRendersNullForTypeWithoutCanonicalName() {
        Object anonymousInstance = new Object() {
        };
        assertNull("anonymous classes have no canonical name",
                anonymousInstance.getClass().getCanonicalName());

        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(anonymousInstance);

        assertEquals(ACCESSOR_PREFIX + "null" + ACCESSOR_SUFFIX, exception.getMessage());
    }

    @Test
    public void forObjectTypeRejectsNullArgumentWithNullPointerException() {
        try {
            UnsupportedTypeException unexpected = UnsupportedTypeException.forObjectType(null);
            fail("Expected NullPointerException, but an exception was returned: " + unexpected);
        } catch (NullPointerException expected) {
            // documented behaviour: object.getClass() is dereferenced without a null guard
        }
    }

    @Test
    public void forObjectTypeReturnsFreshUncheckedExceptionOfExactType() {
        Object object = new Object();

        UnsupportedTypeException first = UnsupportedTypeException.forObjectType(object);
        UnsupportedTypeException second = UnsupportedTypeException.forObjectType(object);

        assertNotSame("every call must create a new exception", first, second);
        assertEquals(UnsupportedTypeException.class, first.getClass());
        assertTrue("the exception must be unchecked", first instanceof RuntimeException);
        assertEquals(first.getMessage(), second.getMessage());
    }

    @Test
    public void forObjectTypeExceptionEscapesWithoutBeingDeclared() {
        try {
            rethrowForObjectType(new Object());
            fail("Expected the factory produced exception to be thrown");
        } catch (UnsupportedTypeException thrown) {
            assertEquals(ACCESSOR_PREFIX + "java.lang.Object" + ACCESSOR_SUFFIX, thrown.getMessage());
        } catch (RuntimeException other) {
            fail("Unexpected exception type: " + other.getClass().getName());
        }
    }

    // ------------------------------------------------------------------
    // UnsupportedTypeException.forStringConversion(Object)
    // ------------------------------------------------------------------

    @Test
    public void forStringConversionReportsCanonicalNameOfSimpleType() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion("some text");

        assertNotNull(exception);
        assertEquals(CONVERSION_PREFIX + "java.lang.String" + CONVERSION_SUFFIX, exception.getMessage());
    }

    @Test
    public void forStringConversionUsesCanonicalNameForNestedTypes() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new AccessorTarget());

        String expected = CONVERSION_PREFIX + AccessorTarget.class.getCanonicalName() + CONVERSION_SUFFIX;
        assertEquals(expected, exception.getMessage());
        assertFalse("canonical name must be used", exception.getMessage().contains("$"));
    }

    @Test
    public void forStringConversionRendersNullForTypeWithoutCanonicalName() {
        Object anonymousInstance = new Object() {
        };

        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(anonymousInstance);

        assertEquals(CONVERSION_PREFIX + "null" + CONVERSION_SUFFIX, exception.getMessage());
    }

    @Test
    public void forStringConversionRejectsNullArgumentWithNullPointerException() {
        try {
            UnsupportedTypeException unexpected = UnsupportedTypeException.forStringConversion(null);
            fail("Expected NullPointerException, but an exception was returned: " + unexpected);
        } catch (NullPointerException expected) {
            // same fail-fast behaviour as forObjectType(..)
        }
    }

    @Test
    public void forStringConversionExceptionCanBeThrownAndCaughtAsRuntimeException() {
        try {
            rethrowForStringConversion(Integer.valueOf(42));
            fail("Expected the factory produced exception to be thrown");
        } catch (RuntimeException thrown) {
            assertTrue(thrown instanceof UnsupportedTypeException);
            assertEquals(CONVERSION_PREFIX + "java.lang.Integer" + CONVERSION_SUFFIX, thrown.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // interaction between both factories
    // ------------------------------------------------------------------

    @Test
    public void bothFactoriesUseDistinctWordingForTheSameObject() {
        Object object = new Object();

        String accessorMessage = UnsupportedTypeException.forObjectType(object).getMessage();
        String conversionMessage = UnsupportedTypeException.forStringConversion(object).getMessage();

        assertThat(accessorMessage, Matchers.startsWith(ACCESSOR_PREFIX));
        assertThat(accessorMessage, Matchers.endsWith(ACCESSOR_SUFFIX));
        assertThat(conversionMessage, Matchers.startsWith(CONVERSION_PREFIX));
        assertThat(conversionMessage, Matchers.endsWith(CONVERSION_SUFFIX));
        assertFalse("the two factories must not share a message", accessorMessage.equals(conversionMessage));
        assertTrue(conversionMessage.contains("java.lang.Object"));
    }

    @Test
    public void bothFactoriesDescribeAnyKindOfType() {
        Object[] samples = {
                "",                          // java.lang.String
                Character.valueOf('x'),      // java.lang.Character
                Integer.valueOf(7),          // java.lang.Integer
                Long.valueOf(7L),            // java.lang.Long
                Boolean.TRUE,                // java.lang.Boolean
                new int[]{1, 2, 3},          // primitive array type
                new String[]{"a"},           // reference array type
                new AccessorTarget()         // nested application type
        };

        for (Object sample : samples) {
            String canonicalName = sample.getClass().getCanonicalName();
            assertNotNull("sample must have a canonical name", canonicalName);

            assertEquals(ACCESSOR_PREFIX + canonicalName + ACCESSOR_SUFFIX,
                    UnsupportedTypeException.forObjectType(sample).getMessage());
            assertEquals(CONVERSION_PREFIX + canonicalName + CONVERSION_SUFFIX,
                    UnsupportedTypeException.forStringConversion(sample).getMessage());
        }
    }

    @Test
    public void messagesAlwaysMentionTheOffendingType() {
        Object object = new Object();

        String accessorMessage = UnsupportedTypeException.forObjectType(object).getMessage();
        String conversionMessage = UnsupportedTypeException.forStringConversion(object).getMessage();

        assertNotNull(accessorMessage);
        assertFalse(accessorMessage.trim().isEmpty());
        assertNotNull(conversionMessage);
        assertFalse(conversionMessage.trim().isEmpty());
        assertTrue(accessorMessage.contains(object.getClass().getCanonicalName()));
        assertTrue(conversionMessage.contains(object.getClass().getCanonicalName()));
    }

    @Test
    public void toStringCombinesExceptionTypeAndMessage() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Object());

        String rendered = exception.toString();

        assertThat(rendered, Matchers.startsWith(UnsupportedTypeException.class.getName() + ": "));
        assertThat(rendered, Matchers.endsWith(exception.getMessage()));
    }

    @Test
    public void factoryProducedExceptionsCarryNoCauseAndNoSuppressedExceptions() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Object());

        assertNull("no cause is chained", exception.getCause());
        assertEquals(0, exception.getSuppressed().length);
    }
}
