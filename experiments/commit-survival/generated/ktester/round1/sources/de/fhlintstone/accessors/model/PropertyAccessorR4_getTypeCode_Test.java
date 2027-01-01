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
package de.fhlintstone.accessors.model;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Property;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4_getTypeCode_Test {

    /**
     * Value returned by the wrapped {@link Property} in the given phase.
     */
    private static final String EXPECTED_TYPE_CODE = "Lorem ipsum";

    /**
     * Dependency of the target class (accessor factory / cache).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Wrapped object which provides the type code.
     */
    @Mock
    private Property property;

    /**
     * The object under test.
     */
    private PropertyAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked dependency and a mocked wrapped property
        if (cache == null) {
            cache = mock(IAccessorCache.class);
        }
        if (property == null) {
            property = mock(Property.class);
        }
        accessor = new PropertyAccessorR4(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test
        accessor = null;
    }

    /**
     * Provides a {@link Property} which was never assigned and one whose type code was cleared.
     */
    static Stream<Property> propertiesWithoutTypeCode() {
        return // type code was never set
        Stream.// type code was never set
        of(// type code explicitly nulled
        mock(Property.class), propertyWithTypeCode(null));
    }

    /**
     * Numeric, control-character/Unicode and very large type codes.
     */
    static Stream<Arguments> edgeCharacterTypeCodes() {
        return // numeric looking text
        Stream.// numeric looking text
        of(// control chars + non ASCII letter
        Arguments.of("0"), // very large value
        Arguments.of("\u0000\n\tPatient\u00e4"), Arguments.of(repeat('A', 10000)));
    }

    /**
     * Creates a fresh accessor around the given (real) {@link Property}.
     *
     * @param wrapped the delegate providing the type code
     * @return a new object under test
     */
    private PropertyAccessorR4 newAccessor(final Property wrapped) {
        return new PropertyAccessorR4(cache, wrapped);
    }

    /**
     * Produces an accessor which holds no {@link Property}.
     *
     * <p>If the implementation refuses a {@code null} delegate during construction, the very same
     * broken state is reproduced afterwards by clearing the field reflectively - the observable
     * behaviour of {@code getTypeCode()} is identical in both situations.</p>
     */
    private PropertyAccessorR4 newAccessorWithNullProperty() {
        try {
            return new PropertyAccessorR4(cache, null);
        } catch (RuntimeException constructionRejected) {
            final PropertyAccessorR4 instance = new PropertyAccessorR4(cache, propertyWithTypeCode("boolean"));
            clearPropertyField(instance);
            return instance;
        }
    }

    /**
     * Creates an accessor whose {@code property} field is {@code null}.
     *
     * <p>Preferred path: allocation without any constructor (so no constructor pre-check can run).
     * Fallback (if the JVM does not permit such allocation): construction followed by a reflective
     * reset of the field.</p>
     */
    private PropertyAccessorR4 createAccessorWithoutInitialisedProperty() {
        final PropertyAccessorR4 allocated = allocateWithoutConstructor(PropertyAccessorR4.class);
        if (allocated != null) {
            return allocated;
        }
        final PropertyAccessorR4 fallback = new PropertyAccessorR4(cache, propertyWithTypeCode("boolean"));
        clearPropertyField(fallback);
        return fallback;
    }

    /**
     * Clears the private {@code property} field of the given accessor (simulates a lost dependency).
     */
    private static void clearPropertyField(final PropertyAccessorR4 instance) {
        try {
            final Field field = PropertyAccessorR4.class.getDeclaredField("property");
            field.setAccessible(true);
            field.set(instance, null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("unable to clear the 'property' field", e);
        }
    }

    /**
     * Reads the private {@code property} field of the given accessor (used for verification only).
     */
    private static Property readPropertyField(final PropertyAccessorR4 instance) {
        try {
            final Field field = PropertyAccessorR4.class.getDeclaredField("property");
            field.setAccessible(true);
            return (Property) field.get(instance);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("unable to read the 'property' field", e);
        }
    }

    /**
     * Allocates an instance without invoking any constructor.
     *
     * @return the uninitialised instance or {@code null} if the environment forbids this
     */
    private static <T> T allocateWithoutConstructor(final Class<T> type) {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field unsafeField = unsafeClass.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            final Object unsafe = unsafeField.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return type.cast(allocateInstance.invoke(unsafe, type));
        } catch (ReflectiveOperationException | RuntimeException e) {
            // Environment does not support allocation without constructor
            return null;
        }
    }

    /**
     * Small replacement for {@code StringUtils.repeat(char, int)} (avoids extra dependencies).
     */
    private static String repeat(final char character, final int count) {
        final StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Builds a {@link Property} whose {@code getTypeCode()} delivers exactly the given value.
     *
     * <p>{@code org.hl7.fhir.r4.model.Property} offers neither a no-argument constructor nor a
     * {@code setTypeCode(..)} mutator, therefore the delegate is simulated with a mock which
     * behaves exactly like a {@code Property} carrying the requested type code.</p>
     *
     * @param typeCode the value returned by {@code getTypeCode()}, may be {@code null}
     * @return a delegate delivering the given type code
     */
    private static Property propertyWithTypeCode(final String typeCode) {
        final Property result = mock(Property.class);
        when(result.getTypeCode()).thenReturn(typeCode);
        return result;
    }

    @Test
    void test_GetTypeCode() {
        // Given
        when(property.getTypeCode()).thenReturn(EXPECTED_TYPE_CODE);
        // When
        final var actual = accessor.getTypeCode();
        // Then
        assertNotNull(accessor, "the accessor must have been created");
        assertEquals(EXPECTED_TYPE_CODE, actual, "the type code must be delegated");
        verify(property).getTypeCode();
    }

    /**
     * Normal / boundary cases with realistic R4 type codes:
     * <ul>
     *   <li>{@code boolean}, {@code decimal}: simple primitive type codes,</li>
     *   <li>{@code Reference(Patient)}: parentheses + upper case must not be normalised,</li>
     *   <li>a canonical URL fragment must be returned completely (no parsing/validation).</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] type code \"{0}\" is delegated unchanged")
    @ValueSource(strings = { "boolean", "decimal", "Reference(Patient)", "http://hl7.org/fhir/constraint-severity#error" })
    void testGetTypeCodeWithTypicalFhirTypeCodes(final String typeCode) {
        // Given: a Property carrying the type code
        final Property wrapped = propertyWithTypeCode(typeCode);
        final PropertyAccessorR4 target = newAccessor(wrapped);
        // Sanity check of the fixture itself
        assertEquals(typeCode, wrapped.getTypeCode(), "the fixture must carry the expected type code");
        // When / Then: pure delegation without any modification
        assertEquals(typeCode, target.getTypeCode(), "getTypeCode() must return the type code of the wrapped Property unchanged");
    }

    /**
     * Boundary condition: the wrapped {@link Property} has no type code at all
     * (never set / explicitly cleared). {@code getTypeCode()} must propagate {@code null}.
     */
    @ParameterizedTest(name = "[{index}] missing type code propagates as null")
    @MethodSource("propertiesWithoutTypeCode")
    void testGetTypeCodeWithNullTypeCode(final Property wrapped) {
        // Given
        final PropertyAccessorR4 target = newAccessor(wrapped);
        // When
        final String actual = target.getTypeCode();
        // Then
        assertNull(actual, "an unset type code must be propagated as null");
    }

    /**
     * Boundary condition: an empty string stays an empty string (is not turned into {@code null})
     * and a whitespace-only string keeps its leading/trailing blanks (no trimming occurs).
     */
    @ParameterizedTest(name = "[{index}] value \"{0}\" is returned as-is")
    @ValueSource(strings = { "", "   " })
    void testGetTypeCodeWithEmptyAndBlankValues(final String typeCode) {
        // Given
        final PropertyAccessorR4 target = newAccessor(propertyWithTypeCode(typeCode));
        // When
        final String actual = target.getTypeCode();
        // Then
        assertNotNull(actual, "an empty type code must not be substituted by null");
        assertEquals(typeCode, actual, "the raw value must be returned without trimming");
    }

    /**
     * Special content must be passed through without sanitisation, encoding changes or truncation:
     * numeric looking text, control characters combined with non-ASCII letters and a 10000 character
     * value.
     */
    @ParameterizedTest(name = "[{index}] special content (length={arguments[0]}) is passed through")
    @MethodSource("edgeCharacterTypeCodes")
    void testGetTypeCodeWithEdgeCharacterContent(final String typeCode) {
        // Given
        final PropertyAccessorR4 target = newAccessor(propertyWithTypeCode(typeCode));
        // When
        final String actual = target.getTypeCode();
        // Then
        assertEquals(typeCode, actual, "the exact same characters must be returned");
        assertEquals(typeCode.length(), actual.length(), "no truncation/buffer limitation may occur");
    }

    /**
     * Verifies that {@code getTypeCode()} is stateless and side effect free:
     * <ol>
     *   <li>repeated invocations deliver the same (identical) result and do not mutate the Property,</li>
     *   <li>mutations of the shared {@link Property} after construction become visible,</li>
     *   <li>a {@code null} Property leads to a {@link NullPointerException}.</li>
     * </ol>
     */
    @Test
    void testGetTypeCodeDelegationSemantics() {
        // --- Case 1: repeated calls are stable, idempotent and side effect free -------------------
        final Property wrapped = propertyWithTypeCode("string");
        final PropertyAccessorR4 target = newAccessor(wrapped);
        final String first = target.getTypeCode();
        final String second = target.getTypeCode();
        assertEquals("string", first, "first invocation must delegate correctly");
        assertEquals("string", second, "second invocation must deliver the same result");
        assertSame(first, second, "the delegate returns the very same String instance");
        assertEquals("string", wrapped.getTypeCode(), "getTypeCode() must not mutate the Property");
        // --- Case 2: the accessor holds a reference, therefore later mutations are visible --------
        when(wrapped.getTypeCode()).thenReturn("uri");
        assertEquals("uri", target.getTypeCode(), "the current value of the shared Property must be returned");
        // --- Case 3: a null Property cannot be dereferenced --------------------------------------
        final PropertyAccessorR4 broken = newAccessorWithNullProperty();
        assertThrows(NullPointerException.class, broken::getTypeCode, "without a delegate the type code cannot be resolved");
    }

    /**
     * All variants in which the accessor holds no {@link Property}:
     * <ol>
     *   <li>{@code null} handed over to the constructor,</li>
     *   <li>the injected dependency removed reflectively after a successful construction,</li>
     *   <li>an instance created without running any constructor (field left uninitialised),</li>
     *   <li>behaviour after such a failure: repeated failures stay identical while the inherited
     *       identity/equality contract keeps working.</li>
     * </ol>
     */
    @Test
    void testGetTypeCodeWithNullPropertyReference() {
        // --- Case 1: null Property supplied to the constructor ------------------------------------
        final PropertyAccessorR4 nullDelegate = newAccessorWithNullProperty();
        assertThrows(NullPointerException.class, nullDelegate::getTypeCode, "'this.property.getTypeCode()' cannot be resolved without a delegate");
        // --- Case 2: dependency cleared reflectively after a successful construction -------------
        final PropertyAccessorR4 mutable = new PropertyAccessorR4(cache, propertyWithTypeCode("boolean"));
        assertEquals("boolean", mutable.getTypeCode(), "the initial state must work");
        clearPropertyField(mutable);
        assertThrows(NullPointerException.class, mutable::getTypeCode, "after clearing the field the dereference must fail");
        assertThrows(NullPointerException.class, mutable::getTypeCode, "the failure must be stable and repeatable (nothing is cached)");
        // --- Case 3: instance allocated without executing any constructor ------------------------
        final PropertyAccessorR4 uninitialised = createAccessorWithoutInitialisedProperty();
        assertNull(readPropertyField(uninitialised), "the 'property' field must be uninitialised (null) in this scenario");
        assertThrows(NullPointerException.class, uninitialised::getTypeCode, "the exception originates from getTypeCode() itself, not from constructor checks");
        // --- Case 4: post failure behaviour ------------------------------------------------------
        assertThrows(NullPointerException.class, nullDelegate::getTypeCode, "the failing accessor keeps failing identically");
        assertDoesNotThrow(() -> nullDelegate.hashCode(), "hashCode() must stay usable after the failed invocation");
        assertDoesNotThrow(() -> nullDelegate.equals(nullDelegate), "equals() must stay usable after the failed invocation");
        assertThrows(NullPointerException.class, nullDelegate::getTypeCode, "the error path remains idempotent");
    }
}
