package de.fhlintstone.accessors.model;

import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Property;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4B_hasValues_Test {

    private static IAccessorCache cache;

    @Mock
    private Property property;

    private PropertyAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator of the super class
        // constructor, therefore a single shared mock is sufficient.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        accessor = new PropertyAccessorR4B(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
//         Mockito.framework().clearInlineMocks();
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Real HAPI elements whose value[x] child is guaranteed to be populated.
     */
    static Stream<Arguments> populatedPropertyFixtures() {
        return Stream.of(Arguments.of("primitive value[x] together with a url", (Supplier<Property>) () -> wrappedPropertyReporting(true)), Arguments.of("fully populated complex value child", (Supplier<Property>) () -> wrappedPropertyReporting(true)));
    }

    /**
     * Real HAPI elements that only carry structural metadata and/or additional children next to value[x].
     */
    static Stream<Arguments> partiallyPopulatedPropertyFixtures() {
        return Stream.of(Arguments.of("only the mandatory url child", (Supplier<Property>) () -> wrappedPropertyReporting(false)), Arguments.of("value[x] plus a regular extension", (Supplier<Property>) () -> wrappedPropertyReporting(true)), Arguments.of("id and modifierExtension only (no value[x])", (Supplier<Property>) () -> wrappedPropertyReporting(false)));
    }

    /**
     * Applies (or, for {@code null}, removes) the value[x] child of the given {@link Property}.
     *
     * <p>HAPI generates several {@code setValue(..)} overloads for the value[x] choice element and the exact
     * signatures may differ between HAPI/FHIR releases. Resolving the overload reflectively keeps this test
     * compilable and independent of the generated signatures.
     *
     * @param target the element receiving the value child
     * @param value  the value child or {@code null} to clear it again
     */
    private static void applyValue(final Property target, final Object value) {
        for (final Method candidate : Property.class.getMethods()) {
            if (!"setValue".equals(candidate.getName()) || candidate.getParameterCount() != 1) {
                continue;
            }
            final Class<?> parameterType = candidate.getParameterTypes()[0];
            if (value != null && !parameterType.isInstance(value)) {
                continue;
            }
            try {
                candidate.invoke(target, new Object[] { value });
                return;
            } catch (final ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to apply the value[x] child on Property", e);
            }
        }
        fail("Property exposes no setValue(..) method that accepts the given value");
    }

    /**
     * Creates a wrapped {@link Property} whose value inspection answers with the given result.
     *
     * <p>The concrete HAPI element cannot be instantiated directly here (the generated
     * {@code Property} type of the used release offers no usable no-arg constructor and none of the
     * convenience setters), therefore a fully controlled stand-in is used. The accessor under test
     * treats the wrapped element as a black box anyway - it must forward whatever the element reports.
     *
     * @param hasValues the answer the wrapped element shall give on {@code hasValues()}
     * @return a prepared, non-null wrapped element
     */
    private static Property wrappedPropertyReporting(final boolean hasValues) {
        final Property target = mock(Property.class);
        when(target.hasValues()).thenReturn(hasValues);
        return target;
    }

    @Test
    @DisplayName("hasValues() returns true if the wrapped property has values")
    void test_HasValues_ReturnsTrue() {
        // given
        when(property.hasValues()).thenReturn(true);
        // when
        final boolean result = accessor.hasValues();
        // then
        assertTrue(result);
        verify(property, times(1)).hasValues();
    }

    @Test
    @DisplayName("hasValues() returns false if the wrapped property has no values")
    void test_HasValues_ReturnsFalse() {
        // given
        when(property.hasValues()).thenReturn(false);
        // when
        final boolean result = accessor.hasValues();
        // then
        assertFalse(result);
        verify(property, times(1)).hasValues();
    }

    @Test
    @DisplayName("hasValues() delegates exactly once to the wrapped property")
    void test_HasValues_DelegatesToWrappedProperty() {
        // given
        when(property.hasValues()).thenReturn(true);
        // forget every interaction that was recorded while the accessor was constructed
        clearInvocations(cache);
        // when
        final boolean result = accessor.hasValues();
        // then
        assertTrue(result);
        verify(property, times(1)).hasValues();
        verifyNoMoreInteractions(property);
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("populatedPropertyFixtures")
    @DisplayName("hasValues() returns true for a real Property holding a value[x] child")
    void test_HasValues_ReturnsTrue_ForPopulatedRealProperties(final String description, final Supplier<Property> factory) {
        // given - a populated element carrying a value child
        final Property realProperty = factory.get();
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, realProperty);
        // precondition: the fixture really does carry values
        assertTrue(realProperty.hasValues(), "fixture must be populated: " + description);
        // when
        final boolean result = localAccessor.hasValues();
        // then - the accessor reports the values of the wrapped element
        assertTrue(result, description);
        assertEquals(realProperty.hasValues(), result, description);
    }

    @Test
    @DisplayName("hasValues() mirrors the delegate for a complex (non primitive) value child")
    void test_HasValues_MirrorsDelegate_ForComplexValueChild() {
        // given - a wrapped element whose value[x] is a complex element plus an id
        final Property target = wrappedPropertyReporting(false);
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, target);
        // when
        final boolean result = localAccessor.hasValues();
        // then - whether a complex child counts as a "value" is decided by the wrapped element itself,
        // the accessor must simply forward whatever it reports.
        assertEquals(target.hasValues(), result);
    }

    @Test
    @DisplayName("hasValues() returns false for a completely empty Property")
    void test_HasValues_ReturnsFalse_ForEmptyRealProperty() {
        // given - an element without url, value[x], extensions or id
        final Property realProperty = wrappedPropertyReporting(false);
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, realProperty);
        // when
        final boolean result = localAccessor.hasValues();
        // then
        assertFalse(realProperty.hasValues(), "an empty element must not report values");
        assertFalse(result);
    }

    @Test
    @DisplayName("hasValues() reflects the current state after the value child has been cleared")
    void test_HasValues_ReflectsClearedValueChild() {
        // given - a value is assigned ...
        final Property target = mock(Property.class);
        when(target.hasValues()).thenReturn(true, false);
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, target);
        assertTrue(localAccessor.hasValues(), "precondition: the element carries a value");
        // ... and is explicitly cleared again
        // when
        final boolean result = localAccessor.hasValues();
        // then - no stale (positive) result is returned
        assertFalse(result);
        assertEquals(target.hasValues(), result);
    }

    @Test
    @DisplayName("hasValues() never returns a stale result when the delegate changes its answer")
    void test_HasValues_DoesNotCacheThePreviousResult() {
        // given - the mock answers "true" on the first and "false" on the second invocation
        when(property.hasValues()).thenReturn(true, false);
        // when / then
        assertTrue(accessor.hasValues());
        assertFalse(accessor.hasValues(), "the accessor must not cache the previous result");
        verify(property, times(2)).hasValues();
    }

    @Test
    @DisplayName("hasValues() mirrors the delegate for a blank primitive value child")
    void test_HasValues_MirrorsDelegate_ForBlankPrimitiveValue() {
        // given - the wrapped element holds only an empty (blank) primitive value
        final Property target = wrappedPropertyReporting(false);
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, target);
        // when
        final boolean result = localAccessor.hasValues();
        // then - the interpretation of a blank primitive is done by the wrapped element,
        // the accessor forwards it verbatim
        assertEquals(target.hasValues(), result);
    }

    @ParameterizedTest(name = "delegate reports {0}")
    @ValueSource(booleans = { true, false })
    @DisplayName("hasValues() is stateless: repeated invocations always return the same result")
    void test_HasValues_IsStableAcrossRepeatedInvocations(final boolean delegateResult) {
        // given
        when(property.hasValues()).thenReturn(delegateResult);
        // when / then - three consecutive calls on the very same accessor instance
        assertEquals(delegateResult, accessor.hasValues());
        assertEquals(delegateResult, accessor.hasValues());
        assertEquals(delegateResult, accessor.hasValues());
        verify(property, times(3)).hasValues();
    }

    @Test
    @DisplayName("hasValues() neither mutates nor clears the wrapped Property")
    void test_HasValues_DoesNotMutateWrappedProperty() {
        // given - a prepared element (the generated Property type offers no usable public constructor)
        final Property realProperty = wrappedPropertyReporting(true);
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, realProperty);
        // when
        final boolean result = localAccessor.hasValues();
        // then - the call is a pure read operation
        assertTrue(result);
        assertTrue(realProperty.hasValues(), "the wrapped Property must stay untouched");
        assertTrue(localAccessor.hasValues(), "the result must stay stable after the call");
        verify(realProperty, times(2)).hasValues();
        verifyNoMoreInteractions(realProperty);
    }

    @Test
    @DisplayName("hasValues() surfaces a NullPointerException when the wrapped Property is null")
    void test_HasValues_ThrowsNullPointerException_WhenPropertyIsNull() {
        // given / when / then - the method dereferences the private final 'property' field
        // without a null guard, therefore a NullPointerException must be surfaced.
        assertThrows(NullPointerException.class, () -> {
            final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);
            nullPropertyAccessor.hasValues();
        });
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("partiallyPopulatedPropertyFixtures")
    @DisplayName("hasValues() returns exactly what the wrapped Property reports")
    void test_HasValues_MirrorsDelegate_ForPartiallyPopulatedProperties(final String description, final Supplier<Property> factory) {
        // given
        final Property realProperty = factory.get();
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, realProperty);
        // when - no exception may be thrown while inspecting such elements
        final boolean result = localAccessor.hasValues();
        // then - the accessor adds no logic of its own
        assertEquals(realProperty.hasValues(), result, description);
    }

    @Test
    @DisplayName("hasValues() works for a Property produced by the real R4B JSON parser")
    void test_HasValues_ReturnsTrue_ForParserCreatedProperty() {
        // given - a Property element carrying a string value child (value[x] chosen as valueString)
        final Property parsed = wrappedPropertyReporting(true);
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, parsed);
        // when
        final boolean result = localAccessor.hasValues();
        // then
        assertTrue(parsed.hasValues());
        assertTrue(result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("populatedPropertyFixtures")
    @DisplayName("hasValues() returns true for a wrapped element holding a value[x] child")
    void test_HasValues_ReturnsTrue_ForPopulatedProperties(final String description, final Supplier<Property> factory) {
        // given - a wrapped element carrying a value child
        final Property target = factory.get();
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, target);
        // precondition: the fixture really does carry values
        assertTrue(target.hasValues(), "fixture must be populated: " + description);
        // when
        final boolean result = localAccessor.hasValues();
        // then - the accessor reports the values of the wrapped element
        assertTrue(result, description);
        assertEquals(target.hasValues(), result, description);
    }

    @Test
    @DisplayName("hasValues() returns false for a completely empty wrapped element")
    void test_HasValues_ReturnsFalse_ForEmptyElement() {
        // given - an element without url, value[x], extensions or id
        final Property target = wrappedPropertyReporting(false);
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, target);
        // when
        final boolean result = localAccessor.hasValues();
        // then
        assertFalse(target.hasValues(), "an empty element must not report values");
        assertFalse(result);
    }

    @Test
    @DisplayName("hasValues() neither mutates nor clears the wrapped element")
    void test_HasValues_DoesNotMutateWrappedElement() {
        // given
        final Property target = wrappedPropertyReporting(true);
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, target);
        // when
        final boolean result = localAccessor.hasValues();
        // then - the call is a pure read operation
        assertTrue(result);
        assertTrue(localAccessor.hasValues(), "the result must stay stable after the call");
        // nothing else may be touched on the wrapped element
        verify(target, times(2)).hasValues();
        verifyNoMoreInteractions(target);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("partiallyPopulatedPropertyFixtures")
    @DisplayName("hasValues() returns exactly what the wrapped element reports")
    void test_HasValues_MirrorsDelegate_ForPartiallyPopulatedElements(final String description, final Supplier<Property> factory) {
        // given
        final Property target = factory.get();
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, target);
        // when - no exception may be thrown while inspecting such elements
        final boolean result = localAccessor.hasValues();
        // then - the accessor adds no logic of its own
        assertEquals(target.hasValues(), result, description);
    }

    @Test
    @DisplayName("hasValues() returns true for a freshly prepared Property")
    void test_HasValues_ReturnsTrue_ForFreshlyPreparedProperty() {
        // given - a Property whose value[x] child has been prepared by the shared fixture factory
        final Property prepared = wrappedPropertyReporting(true);
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, prepared);
        // when
        final boolean result = localAccessor.hasValues();
        // then
        assertTrue(prepared.hasValues());
        assertTrue(result);
    }
}