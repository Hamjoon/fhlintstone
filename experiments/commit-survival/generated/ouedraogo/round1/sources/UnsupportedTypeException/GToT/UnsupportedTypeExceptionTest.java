/*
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

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit 4 test suite for {@link UnsupportedTypeException}.
 *
 * <p>The class under test exposes exactly two public factory methods:
 * <ul>
 *     <li>{@code public static UnsupportedTypeException forObjectType(Object object)}</li>
 *     <li>{@code public static UnsupportedTypeException forStringConversion(Object object)}</li>
 * </ul>
 * Its constructor is private, therefore every instance used here is created through one of the
 * factories (no mocking, no subclassing).</p>
 */
public class UnsupportedTypeExceptionTest {

    /** Fixture with a stable, fully qualified canonical name. */
    static class NestedUnsupportedType {
    }

    /** Fixture enum with a stable canonical name. */
    enum FixtureEnum {
        ONLY_VALUE
    }

    // ==========================================================================================
    // 1. Basic functionality - UnsupportedTypeException.forObjectType(Object)
    // ==========================================================================================

    @Test
    public void forObjectTypeReturnsNonNullExceptionOfTypeUnsupportedTypeException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("anything");

        assertNotNull("the factory must never return null", exception);
        assertTrue("returned object must be an UnsupportedTypeException",
                exception instanceof UnsupportedTypeException);
        assertEquals("exact runtime type expected", UnsupportedTypeException.class, exception.getClass());
    }

    @Test
    public void forObjectTypeBuildsMessageFromCanonicalNameOfRuntimeType() {
        UnsupportedTypeException exception =
                UnsupportedTypeException.forObjectType(Integer.valueOf(42));

        assertEquals("No accessor type for class java.lang.Integer available",
                exception.getMessage());
    }

    // ==========================================================================================
    // 2. Basic functionality - UnsupportedTypeException.forStringConversion(Object)
    // ==========================================================================================

    @Test
    public void forStringConversionReturnsNonNullExceptionOfTypeUnsupportedTypeException() {
        UnsupportedTypeException exception =
                UnsupportedTypeException.forStringConversion(Long.valueOf(7L));

        assertNotNull("the factory must never return null", exception);
        assertTrue("returned object must be an UnsupportedTypeException",
                exception instanceof UnsupportedTypeException);
        assertEquals("exact runtime type expected", UnsupportedTypeException.class, exception.getClass());
    }

    @Test
    public void forStringConversionBuildsMessageFromCanonicalNameOfRuntimeType() {
        UnsupportedTypeException exception =
                UnsupportedTypeException.forStringConversion(new double[]{1.0d});

        assertEquals("An instance of class double[] cannot be converted to a string representation",
                exception.getMessage());
    }

    // ==========================================================================================
    // 3. Throwable contract (class extends RuntimeException)
    // ==========================================================================================

    @Test
    public void bothFactoriesProduceUncheckedRuntimeException() {
        UnsupportedTypeException objectTypeException =
                UnsupportedTypeException.forObjectType(new Object());
        UnsupportedTypeException conversionException =
                UnsupportedTypeException.forStringConversion(new Object());

        assertTrue("must be a RuntimeException so it stays unchecked",
                objectTypeException instanceof RuntimeException);
        assertTrue("must be a RuntimeException so it stays unchecked",
                conversionException instanceof RuntimeException);
        assertTrue("RuntimeException is an Exception", objectTypeException instanceof Exception);
    }

    @Test
    public void exceptionCanBeThrownAndCaughtAsUncheckedRuntimeException() {
        try {
            throw UnsupportedTypeException.forObjectType(new NestedUnsupportedType());
        } catch (RuntimeException thrown) {
            assertTrue(thrown instanceof UnsupportedTypeException);
            assertEquals("No accessor type for class "
                            + "de.fhlintstone.accessors.UnsupportedTypeExceptionTest.NestedUnsupportedType available",
                    thrown.getMessage());
        }
    }

    @Test
    public void exceptionCarriesNoCause() {
        assertNull("forObjectType must not attach a cause",
                UnsupportedTypeException.forObjectType("subject").getCause());
        assertNull("forStringConversion must not attach a cause",
                UnsupportedTypeException.forStringConversion("subject").getCause());
    }

    @Test
    public void toStringCombinesFullyQualifiedClassNameAndMessage() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("boom");

        assertEquals("de.fhlintstone.accessors.UnsupportedTypeException: "
                        + "No accessor type for class java.lang.String available",
                exception.toString());
    }

    @Test
    public void stackTraceIsCapturedWhenExceptionIsCreated() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Object());

        assertTrue("stack trace must be populated at creation time",
                exception.getStackTrace().length > 0);
        assertEquals("no suppressed exceptions expected", 0, exception.getSuppressed().length);
    }

    @Test
    public void localizedMessageMatchesPlainMessage() {
        UnsupportedTypeException exception =
                UnsupportedTypeException.forStringConversion(Boolean.TRUE);

        assertEquals(exception.getMessage(), exception.getLocalizedMessage());
    }

    // ==========================================================================================
    // 4. Edge cases - null arguments
    // ==========================================================================================

    @Test
    public void forObjectTypePropagatesNullPointerExceptionForNullArgument() {
        try {
            UnsupportedTypeException.forObjectType(null);
            fail("expected a NullPointerException because null has no class");
        } catch (NullPointerException expected) {
            // the failure happens while dereferencing the argument - no exception object is built
        }
    }

    @Test
    public void forStringConversionPropagatesNullPointerExceptionForNullArgument() {
        try {
            UnsupportedTypeException.forStringConversion(null);
            fail("expected a NullPointerException because null has no class");
        } catch (NullPointerException expected) {
            // the failure happens while dereferencing the argument - no exception object is built
        }
    }

    // ==========================================================================================
    // 5. Edge cases - exotic types and canonical names
    // ==========================================================================================

    @Test
    public void forObjectTypeHandlesAnonymousClassWithoutCanonicalName() {
        Object anonymous = new Object() {
        };

        assertNull("anonymous classes have no canonical name",
                anonymous.getClass().getCanonicalName());

        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(anonymous);

        assertEquals("No accessor type for class null available", exception.getMessage());
    }

    @Test
    public void forStringConversionHandlesLocalClassWithoutCanonicalName() {
        class LocalUnsupportedType {
        }

        Object localInstance = new LocalUnsupportedType();
        assertNull("local classes have no canonical name",
                localInstance.getClass().getCanonicalName());

        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(localInstance);

        assertEquals("An instance of class null cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void forObjectTypeUsesRuntimeTypeInsteadOfDeclaredType() {
        CharSequence declaredAsCharSequence = "runtime-string";

        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(declaredAsCharSequence);

        assertEquals("No accessor type for class java.lang.String available", exception.getMessage());
    }

    @Test
    public void forObjectTypeHandlesArrayTypes() {
        assertEquals("No accessor type for class java.lang.String[] available",
                UnsupportedTypeException.forObjectType(new String[0]).getMessage());
        assertEquals("No accessor type for class int[] available",
                UnsupportedTypeException.forObjectType(new int[0]).getMessage());
    }

    @Test
    public void forObjectTypeTreatsAClassObjectAsANormalInstance() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(String.class);

        assertEquals("No accessor type for class java.lang.Class available", exception.getMessage());
    }

    @Test
    public void forStringConversionHandlesEnumInstances() {
        UnsupportedTypeException exception =
                UnsupportedTypeException.forStringConversion(FixtureEnum.ONLY_VALUE);

        assertEquals("An instance of class "
                        + "de.fhlintstone.accessors.UnsupportedTypeExceptionTest.FixtureEnum "
                        + "cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void forObjectTypeHandlesStaticNestedType() {
        UnsupportedTypeException exception =
                UnsupportedTypeException.forObjectType(new NestedUnsupportedType());

        assertEquals("No accessor type for class "
                        + "de.fhlintstone.accessors.UnsupportedTypeExceptionTest.NestedUnsupportedType available",
                exception.getMessage());
    }

    // ==========================================================================================
    // 6. Edge cases - factory semantics / message quality
    // ==========================================================================================

    @Test
    public void factoryCreatesFreshInstancesOnEveryInvocation() {
        UnsupportedTypeException first = UnsupportedTypeException.forObjectType("same");
        UnsupportedTypeException second = UnsupportedTypeException.forObjectType("same");

        assertNotSame("every invocation must build a new exception object", first, second);
        assertEquals("identical inputs must yield identical messages",
                first.getMessage(), second.getMessage());
    }

    @Test
    public void bothFactoriesProduceDifferentMessagesForTheSameObject() {
        Object subject = "shared";

        UnsupportedTypeException objectTypeException = UnsupportedTypeException.forObjectType(subject);
        UnsupportedTypeException conversionException = UnsupportedTypeException.forStringConversion(subject);

        assertNotEquals("the two factory methods must be distinguishable",
                objectTypeException.getMessage(), conversionException.getMessage());
        assertTrue(objectTypeException.getMessage().startsWith("No accessor type for class "));
        assertTrue(conversionException.getMessage().startsWith("An instance of class "));
    }

    @Test
    public void messageIsAlwaysPresentAndNeverEmpty() {
        Object[] subjects = {"", Long.valueOf(0L), Boolean.TRUE, new Object(), new int[0]};

        for (Object subject : subjects) {
            UnsupportedTypeException objectTypeException =
                    UnsupportedTypeException.forObjectType(subject);
            UnsupportedTypeException conversionException =
                    UnsupportedTypeException.forStringConversion(subject);

            assertNotNull("message of forObjectType must never be null",
                    objectTypeException.getMessage());
            assertFalse("message of forObjectType must never be empty",
                    objectTypeException.getMessage().isEmpty());
            assertNotNull("message of forStringConversion must never be null",
                    conversionException.getMessage());
            assertFalse("message of forStringConversion must never be empty",
                    conversionException.getMessage().isEmpty());
        }
    }
}
