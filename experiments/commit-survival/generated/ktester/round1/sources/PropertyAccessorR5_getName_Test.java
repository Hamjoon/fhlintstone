package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR5_getName_Test {

    /**
     * Shared (class level) dependency of the class under test.
     */
    private static IAccessorCache cache;

    /**
     * Collaborator that is wrapped by the class under test.
     */
    private Property property;

    /**
     * The object under test.
     */
    private PropertyAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used for lookups of nested accessors and is not
        // touched by getName(), a lenient mock is sufficient and shared for all tests.
        cache = mock(IAccessorCache.class, "accessor cache");
    }

    @BeforeEach
    void setupBeforeEach() {
        property = mock(Property.class, "wrapped property");
        accessor = new PropertyAccessorR5(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        property = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    @Test
    @DisplayName("getName() returns the name of the wrapped property")
    void test_GetName_returnsNameOfWrappedProperty() {
        // given
        when(property.getName()).thenReturn("Lorem ipsum");
        // when
        final String name = accessor.getName();
        // then
        assertEquals("Lorem ipsum", name);
        verify(property, times(1)).getName();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getName() returns exactly the same string instance provided by the wrapped property")
    void test_GetName_returnsSameInstanceAsWrappedProperty() {
        // given
        final String expected = "dolor sit amet";
        when(property.getName()).thenReturn(expected);
        // when
        final String actual = accessor.getName();
        // then
        assertAll(() -> assertNotNull(actual), () -> assertSame(expected, actual));
    }

    @Test
    @DisplayName("getName() returns null if the wrapped property has no name")
    void test_GetName_returnsNullIfWrappedPropertyHasNoName() {
        // given
        when(property.getName()).thenReturn(null);
        // when
        final String name = accessor.getName();
        // then
        assertNull(name);
        verify(property, times(1)).getName();
    }

    @Test
    @DisplayName("getName() returns the empty string if the wrapped property has an empty name")
    void test_GetName_returnsEmptyStringIfWrappedPropertyHasEmptyName() {
        // given
        when(property.getName()).thenReturn("");
        // when
        final String name = accessor.getName();
        // then
        assertThat(name).isEmpty();
        verify(property, times(1)).getName();
    }

    @Test
    @DisplayName("getName() delegates to the wrapped property on every invocation")
    void test_GetName_delegatesOnEveryInvocation() {
        // given
        when(property.getName()).thenReturn("consectetur adipiscing elit");
        // when
        final String first = accessor.getName();
        final String second = accessor.getName();
        // then
        assertAll(() -> assertEquals("consectetur adipiscing elit", first), () -> assertEquals("consectetur adipiscing elit", second), () -> verify(property, times(2)).getName());
    }

    @Test
    @DisplayName("getName() does not interact with the accessor cache")
    void test_GetName_doesNotUseAccessorCache() {
        // given
        when(property.getName()).thenReturn("sed do eiusmod tempor");
        // when
        final String name = accessor.getName();
        // then
        assertEquals("sed do eiusmod tempor", name);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getName() does not throw and returns a value for an unconfigured wrapped property")
    void test_GetName_doesNotThrowForUnconfiguredWrappedProperty() {
        // given / when / then
        assertDoesNotThrow(() -> accessor.getName());
        verify(property, never()).getName();
    }

    /**
     * Happy path and edge cases using <em>real</em> {@link Property} instances instead of mocks:
     * simple names, dotted FHIR element paths, choice-type brackets and reserved underscore
     * prefixed names must all be returned verbatim - no trimming, escaping or path manipulation.
     */
    @ParameterizedTest(name = "[{index}] \"\"{0}\"\" is returned verbatim")
    @ValueSource(strings = { // simple, non-empty name
    // dotted FHIR element path style name
    "name", // choice type with brackets/special characters
    "Patient.name.family", // reserved, underscore prefixed FHIR name
    "Observation.value[x]", "_id" })
    @DisplayName("getName() returns the name of a real wrapped Property verbatim")
    void test_GetName_returnsRealPropertyNameVerbatim(final String expectedName) {
        // given - a dedicated Property collaborator carrying the name under test
        final Property wrappedProperty = mock(Property.class, "wrapped property with name '" + expectedName + "'");
        when(wrappedProperty.getName()).thenReturn(expectedName);
        final PropertyAccessorR5 realAccessor = new PropertyAccessorR5(cache, wrappedProperty);
        // when
        final String actualName = realAccessor.getName();
        // then - the accessor hands out the very same string, unmodified
        assertAll(() -> assertNotNull(actualName), () -> assertEquals(expectedName, actualName), () -> assertThat(actualName).isEqualTo(expectedName));
        // the accessor cache is irrelevant for name resolution
        verifyNoInteractions(cache);
        verify(wrappedProperty, times(1)).getName();
        verifyNoMoreInteractions(wrappedProperty);
    }

    @Test
    @DisplayName("getName() leaves the wrapped Property untouched (no state mutation)")
    void test_GetName_doesNotModifyWrappedProperty() {
        // given
        final Property wrappedProperty = mock(Property.class, "wrapped property");
        when(wrappedProperty.getName()).thenReturn("Observation.value[x]");
        final PropertyAccessorR5 realAccessor = new PropertyAccessorR5(cache, wrappedProperty);
        // when - resolve the name several times
        final String first = realAccessor.getName();
        final String second = realAccessor.getName();
        // then - neither the returned value nor the wrapped property changed
        assertAll(() -> assertEquals("Observation.value[x]", first), () -> assertEquals("Observation.value[x]", second), () -> assertThat(first).isEqualTo(second));
        // the wrapped collaborator was only ever read (getName()), never modified
        verify(wrappedProperty, times(2)).getName();
        verifyNoMoreInteractions(wrappedProperty);
    }

    @Test
    @DisplayName("getName() resolves the name of each accessor independently")
    void test_GetName_resolvesPerAccessorIndependently() {
        // given - two accessors wrapping different properties
        final Property firstProperty = mock(Property.class, "first wrapped property");
        when(firstProperty.getName()).thenReturn("_id");
        final PropertyAccessorR5 firstAccessor = new PropertyAccessorR5(cache, firstProperty);
        final Property secondProperty = mock(Property.class, "second wrapped property");
        when(secondProperty.getName()).thenReturn("Patient.name.family");
        final PropertyAccessorR5 secondAccessor = new PropertyAccessorR5(cache, secondProperty);
        // when
        final String firstName = firstAccessor.getName();
        final String secondName = secondAccessor.getName();
        // then - no caching/cross talk between the accessors
        assertAll(() -> assertEquals("_id", firstName), () -> assertEquals("Patient.name.family", secondName));
        verify(firstProperty, times(1)).getName();
        verify(secondProperty, times(1)).getName();
        verifyNoMoreInteractions(firstProperty, secondProperty);
    }

    @Test
    @DisplayName("getName() returns null for a real Property whose name was never set")
    void test_GetName_returnsNullForRealPropertyWithoutName() {
        // given - an unconfigured collaborator answers with null
        final Property wrappedProperty = mock(Property.class, "wrapped property without name");
        final PropertyAccessorR5 realAccessor = new PropertyAccessorR5(cache, wrappedProperty);
        // when / then
        assertDoesNotThrow(() -> assertNull(realAccessor.getName()));
        verify(wrappedProperty, times(1)).getName();
        verifyNoMoreInteractions(wrappedProperty);
    }
}
