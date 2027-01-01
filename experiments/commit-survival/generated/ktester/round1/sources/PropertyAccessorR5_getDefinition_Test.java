package de.fhlintstone.accessors.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Property;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR5_getDefinition_Test {

    private static IAccessorCache sharedCache;

    @Mock
    private IAccessorCache cache;

    @Mock
    private Property property;

    private PropertyAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Nothing needs to be prepared once for the whole test class,
        // the accessor cache is a simple mock created per test.
        sharedCache = null;
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the accessor under test wraps a mocked FHIR property and
        // uses a mocked accessor cache (its only dependency).
        accessor = new PropertyAccessorR5(cache, property);
        assertNotNull(accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        reset(cache, property);
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Creates an additional accessor wrapping an arbitrary (usually freshly mocked) Property.
     * Used by the scenarios that require more than one accessor / property instance.
     */
    private PropertyAccessorR5 newAccessorWrapping(final Property target) {
        return new PropertyAccessorR5(cache, target);
    }

    /**
     * Representative definition values covering all boundary cases of group 1 and group 4.
     */
    static Stream<Arguments> definitionValues() {
        final String longDefinition = new String(new char[100000]).replace('\0', 'x');
        return // normal path
        Stream.// normal path
        of(// boundary: empty string must stay empty (and must not become null)
        Arguments.of("formal name definition", "The name of the patient, as it is known formally or informally."), // boundary: empty string must stay empty (and must not become null)
        Arguments.of("second distinct definition (no trimming/caching)", "Single-line string of characters"), // boundary: definition absent -> null must be propagated
        Arguments.of("explicitly empty definition", ""), // special / control / unicode characters
        Arguments.of("absent definition (setDefinition() never called)", null), // whitespace only -> no trimming, no blank handling
        Arguments.of("special characters and unicode", "The actual content of the element as literal bytes.  \n\t Special chars: <>&\"' and unicode: äöü\u00e9"), // supplementary (non-BMP) characters incl. ZWJ sequences
        Arguments.of("whitespace only definition", "   \t \r\n   "), // confusion guard: textual "null" is a real String
        Arguments.of("surrogate pairs / emoji", "Definition with surrogate pair: \uD83D\uDE00 \uD83D\uDC69\u200D\uD83D\uDC67 and ZWJ sequences"), // template / escape sensitive content
        Arguments.of("literal word null", "null"), // very large value -> no truncation
        Arguments.of("template and escape sensitive content", "A {{fhir}} definition with ${placeholder}, backslash \\, quote \" and semicolon ;"), Arguments.of("very large definition (100000 chars)", longDefinition));
    }

    static Stream<Arguments> mixedDefinitions() {
        return Stream.of("A", "B", "", null, "multi\nline", "  padded  ").map(Arguments::of);
    }

    @Test
    @DisplayName("getDefinition() returns the definition of the wrapped property")
    void testGetDefinitionReturnsDefinitionOfWrappedProperty() {
        // given
        final String expected = "Lorem ipsum";
        when(property.getDefinition()).thenReturn(expected);
        // when
        final String actual = accessor.getDefinition();
        // then
        assertEquals(expected, actual);
        verify(property).getDefinition();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getDefinition() returns the definition of the wrapped property (different value)")
    void testGetDefinitionReturnsAnotherDefinitionOfWrappedProperty() {
        // given
        final String expected = "http://example.org/StructureDefinition/dolor-sit-amet";
        when(property.getDefinition()).thenReturn(expected);
        // when
        final String actual = accessor.getDefinition();
        // then
        assertEquals(expected, actual);
        verify(property).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() returns null if the wrapped property has no definition")
    void testGetDefinitionReturnsNullIfWrappedPropertyHasNoDefinition() {
        // given: no stubbing -> the mock returns null by default
        // when
        final String actual = accessor.getDefinition();
        // then
        assertNull(actual);
        verify(property).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() returns an empty string if the wrapped property has an empty definition")
    void testGetDefinitionReturnsEmptyStringIfWrappedPropertyHasEmptyDefinition() {
        // given
        when(property.getDefinition()).thenReturn("");
        // when
        final String actual = accessor.getDefinition();
        // then
        assertNotNull(actual);
        assertTrue(actual.isEmpty());
        verify(property).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() delegates to the wrapped property on every invocation")
    void testGetDefinitionDelegatesOnEveryInvocation() {
        // given
        when(property.getDefinition()).thenReturn("dolor", "sit", "amet");
        // when / then
        assertEquals("dolor", accessor.getDefinition());
        assertEquals("sit", accessor.getDefinition());
        assertEquals("amet", accessor.getDefinition());
        verify(property, times(3)).getDefinition();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getDefinition() does not interact with the accessor cache")
    void testGetDefinitionDoesNotUseAccessorCache() {
        // given
        when(property.getDefinition()).thenReturn("consectetur adipiscing elit");
        // when
        final String actual = accessor.getDefinition();
        // then
        assertEquals("consectetur adipiscing elit", actual);
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("definitionValues")
    @DisplayName("getDefinition() returns the definition of the wrapped Property verbatim")
    void testGetDefinitionReturnsWrappedDefinitionVerbatim(final String scenario, final String definition) {
        // given: the wrapped Property stores the given definition
        when(property.getDefinition()).thenReturn(definition);
        // when
        final String actual = accessor.getDefinition();
        // then: the value is returned unchanged (no trimming, escaping, interpolation, …)
        assertEquals(definition, actual, () -> "Unexpected definition for scenario: " + scenario);
        verify(property).getDefinition();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getDefinition() returns a very large definition without truncation")
    void testGetDefinitionReturnsVeryLargeDefinitionUnchanged() {
        // given
        final String longDefinition = new String(new char[100000]).replace('\0', 'x');
        when(property.getDefinition()).thenReturn(longDefinition);
        // when
        final String actual = accessor.getDefinition();
        // then
        assertNotNull(actual, "A large definition must not be replaced by null.");
        assertEquals(100000, actual.length(), "The definition must not be truncated.");
        assertEquals(longDefinition, actual);
        assertSame(longDefinition, actual, "The stored String must be returned as-is.");
    }

    @Test
    @DisplayName("getDefinition() preserves whitespace-only definitions")
    void testGetDefinitionDoesNotTrimWhitespaceOnlyDefinition() {
        // given
        final String raw = "   \t \r\n   ";
        when(property.getDefinition()).thenReturn(raw);
        // when
        final String actual = accessor.getDefinition();
        // then: no trimming, no normalisation, not treated as blank
        assertNotNull(actual);
        assertFalse(actual.isEmpty());
        assertEquals(raw, actual);
        assertSame(raw, actual);
    }

    @Test
    @DisplayName("getDefinition() returns the literal word 'null' as a real String")
    void testGetDefinitionReturnsLiteralWordNullAsRealString() {
        // given
        when(property.getDefinition()).thenReturn("null");
        // when
        final String actual = accessor.getDefinition();
        // then: content is interpreted as plain text, not as a Java null reference
        assertNotNull(actual);
        assertEquals("null", actual);
        assertEquals(4, actual.length());
    }

    @Test
    @DisplayName("getDefinition() returns template/escape sensitive content unchanged")
    void testGetDefinitionReturnsTemplateSensitiveContentUnchanged() {
        // given
        final String raw = "A {{fhir}} definition with ${placeholder}, backslash \\, quote \" and semicolon ;";
        when(property.getDefinition()).thenReturn(raw);
        // when
        final String actual = accessor.getDefinition();
        // then
        assertEquals(raw, actual);
        verify(property, only()).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() is idempotent (side-effect free, stable result)")
    void testGetDefinitionIsIdempotent() {
        // given
        when(property.getDefinition()).thenReturn("First definition");
        // when
        final String first = accessor.getDefinition();
        final String second = accessor.getDefinition();
        // then
        assertEquals("First definition", first);
        assertEquals(first, second, "Repeated calls must return the same value.");
        assertSame(first, second);
        verify(property, times(2)).getDefinition();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getDefinition() reflects a changed definition of the wrapped property (no stale cache)")
    void testGetDefinitionReflectsChangedDefinitionOfWrappedProperty() {
        // given: the first call yields the old, the second call the updated definition
        when(property.getDefinition()).thenReturn("First definition", "Updated definition");
        // when / then
        assertEquals("First definition", accessor.getDefinition());
        assertEquals("Updated definition", accessor.getDefinition(), "The accessor holds a reference to the Property, therefore updates must be visible.");
        verify(property, times(2)).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() reads from the instance field, not from shared/global state")
    void testDifferentAccessorsReturnTheirOwnDefinitions() {
        // given
        final Property otherProperty = mock(Property.class);
        final PropertyAccessorR5 otherAccessor = newAccessorWrapping(otherProperty);
        when(property.getDefinition()).thenReturn("Definition A");
        when(otherProperty.getDefinition()).thenReturn("Definition B");
        // when / then
        assertEquals("Definition A", accessor.getDefinition());
        assertEquals("Definition B", otherAccessor.getDefinition());
        verify(property).getDefinition();
        verify(otherProperty).getDefinition();
        verifyNoMoreInteractions(property, otherProperty);
    }

    @Test
    @DisplayName("getDefinition() works for a Property derived from an ElementDefinition carrying a definition")
    void testGetDefinitionForPropertyDerivedFromElementDefinition() {
        // given: a Property modelling Patient.name whose source ElementDefinition has a definition
        when(property.getDefinition()).thenReturn("A name associated with the patient.");
        // when
        final String actual = accessor.getDefinition();
        // then
        assertEquals("A name associated with the patient.", actual);
        verify(property, only()).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() propagates null when the source ElementDefinition has no definition")
    void testGetDefinitionIsNullWhenSourceElementDefinitionHasNoDefinition() {
        // given: no stubbing -> Property#getDefinition() yields null (definition element absent)
        // when
        final String actual = accessor.getDefinition();
        // then
        assertNull(actual, "A missing definition must be propagated as null.");
        verify(property).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() tolerates a completely uninitialised Property")
    void testGetDefinitionToleratesCompletelyEmptyProperty() {
        // given: an entirely empty Property (no name, no definition)
        final Property emptyProperty = mock(Property.class);
        final PropertyAccessorR5 emptyPropertyAccessor = newAccessorWrapping(emptyProperty);
        // when / then: no NullPointerException may escape
        final String actual = assertDoesNotThrow(emptyPropertyAccessor::getDefinition);
        assertNull(actual);
    }

    @Test
    @DisplayName("getDefinition() propagates null after the definition has been cleared")
    void testGetDefinitionPropagatesNullAfterDefinitionWasCleared() {
        // given: value -> cleared with null
        when(property.getDefinition()).thenReturn("Value").thenReturn(null);
        // when / then
        assertEquals("Value", accessor.getDefinition());
        assertNull(accessor.getDefinition(), "Clearing the definition must be visible as null.");
    }

    @Test
    @DisplayName("getDefinition() returns a value that replaces a previously null definition")
    void testGetDefinitionReturnsValueAfterNullToValueTransition() {
        // given: null -> re-set value
        when(property.getDefinition()).thenReturn((String) null).thenReturn("Re-set value");
        // when / then: no sticky null / no cached null
        assertNull(accessor.getDefinition());
        assertEquals("Re-set value", accessor.getDefinition());
    }

    @Test
    @DisplayName("getDefinition() exposes a definition assigned through the underlying FHIR string element")
    void testGetDefinitionExposesDefinitionAssignedThroughUnderlyingElement() {
        // given: the value was written to the underlying FHIR string element
        // (observable for the accessor exactly as a value written via the fluent setter)
        when(property.getDefinition()).thenReturn("Set through the StringType element");
        // when
        final String actual = accessor.getDefinition();
        // then
        assertEquals("Set through the StringType element", actual);
        verify(property, only()).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() of an accessor wrapping a copied Property yields the same definition")
    void testGetDefinitionOfCopiedPropertyYieldsSameDefinition() {
        // given
        final Property copy = mock(Property.class);
        final PropertyAccessorR5 copyAccessor = newAccessorWrapping(copy);
        when(property.getDefinition()).thenReturn("Original definition");
        when(copy.getDefinition()).thenReturn("Original definition");
        // when / then
        assertEquals("Original definition", accessor.getDefinition());
        assertEquals("Original definition", copyAccessor.getDefinition());
    }

    @Test
    @DisplayName("getDefinition() raises a NullPointerException when no Property is wrapped")
    void testGetDefinitionRaisesNullPointerExceptionForNullProperty() {
        // given / when / then: whether the constructor rejects null or the field dereference
        // fails, a NullPointerException is the only acceptable observable behaviour.
        assertThrows(NullPointerException.class, () -> {
            final PropertyAccessorR5 broken = new PropertyAccessorR5(cache, null);
            broken.getDefinition();
        });
        verifyNoInteractions(property);
    }

    @Test
    @DisplayName("getDefinition() is a pure read and leaves the wrapped Property untouched")
    void testGetDefinitionHasNoSideEffectsOnWrappedProperty() {
        // given
        when(property.getDefinition()).thenReturn("Definition");
        // when
        assertEquals("Definition", accessor.getDefinition());
        // then: getDefinition() must be the *only* interaction with the Property,
        // i.e. no mutation, no lazy initialisation of other elements.
        verify(property, only()).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() is safe for concurrent use and never returns a torn value")
    void testGetDefinitionIsSafeForConcurrentUse() throws InterruptedException, ExecutionException, TimeoutException {
        // given
        final int threadCount = 16;
        final int callsPerThread = 1000;
        final String expected = "Concurrent definition";
        when(property.getDefinition()).thenReturn(expected);
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<List<String>>> futures = new ArrayList<>(threadCount);
        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    final List<String> results = new ArrayList<>(callsPerThread);
                    for (int i = 0; i < callsPerThread; i++) {
                        results.add(accessor.getDefinition());
                    }
                    return results;
                }));
            }
            startGate.countDown();
            // when / then
            for (final Future<List<String>> future : futures) {
                final List<String> results = future.get(60, TimeUnit.SECONDS);
                assertEquals(callsPerThread, results.size());
                for (final String result : results) {
                    assertNotNull(result, "No invocation may return null.");
                    assertEquals(expected, result, "No torn or interleaved value may be observed.");
                }
            }
        } finally {
            executor.shutdownNow();
        }
        verify(property, atLeast(threadCount * callsPerThread)).getDefinition();
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("getDefinition() returns the very same String instance stored in the Property")
    void testGetDefinitionReturnsIdenticalStringInstance() {
        // given
        final String stored = "Definition";
        when(property.getDefinition()).thenReturn(stored);
        // when
        final String actual = accessor.getDefinition();
        // then: no defensive copy, no concatenation, no re-encoding
        assertSame(stored, actual, "The accessor must delegate the exact stored instance.");
        assertEquals(stored, actual);
        verify(property).getDefinition();
    }

    @ParameterizedTest(name = "[{index}] definition = \"{0}\"")
    @MethodSource("mixedDefinitions")
    @DisplayName("getDefinition() mirrors Property#getDefinition() for every representative value")
    void testGetDefinitionMirrorsPropertyDefinitionForEveryValue(final String definition) {
        // given
        when(property.getDefinition()).thenReturn(definition);
        // when
        final String actual = accessor.getDefinition();
        // then
        assertEquals(definition, actual);
        verify(property).getDefinition();
    }

    @Test
    @DisplayName("getDefinition() mirrors each wrapped Property in order (mapping order preserved)")
    void testGetDefinitionMirrorsEachPropertyInOrder() {
        // given: a list of Properties with representative definitions
        final String[] definitions = { "A", "B", "", null, "multi\nline", "  padded  " };
        final List<Property> properties = new ArrayList<>();
        final List<PropertyAccessorR5> accessors = new ArrayList<>();
        for (final String definition : definitions) {
            final Property current = mock(Property.class);
            when(current.getDefinition()).thenReturn(definition);
            properties.add(current);
            accessors.add(newAccessorWrapping(current));
        }
        // when / then
        for (int i = 0; i < definitions.length; i++) {
            final String actual = accessors.get(i).getDefinition();
            assertEquals(definitions[i], actual, "Definition of index " + i + " differs.");
            assertEquals(properties.get(i).getDefinition(), actual);
        }
        for (final Property current : properties) {
            verify(current).getDefinition();
        }
        verifyNoMoreInteractions((Object[]) properties.toArray(new Property[0]));
    }

    @Test
    @DisplayName("getDefinition() agrees between two accessors wrapping the identical Property")
    void testGetDefinitionAgreesForTwoAccessorsWrappingSameProperty() {
        // given
        final PropertyAccessorR5 secondAccessor = newAccessorWrapping(property);
        when(property.getDefinition()).thenReturn("Shared definition");
        // when
        final String firstResult = accessor.getDefinition();
        final String secondResult = secondAccessor.getDefinition();
        // then
        assertEquals("Shared definition", firstResult);
        assertEquals("Shared definition", secondResult);
        assertEquals(firstResult, secondResult);
        verify(property, times(2)).getDefinition();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getDefinition() returns only the plain definition text of a rich ElementDefinition source")
    void testGetDefinitionReturnsPlainTextWithoutElementMetadata() {
        // given: the source element carries auxiliary metadata (id/extensions) which must not leak
        when(property.getDefinition()).thenReturn("A name associated with the patient.");
        // when
        final String actual = accessor.getDefinition();
        // then
        assertEquals("A name associated with the patient.", actual);
        assertFalse(actual.contains("#"), "Auxiliary element metadata must not leak into the result.");
        verify(property, only()).getDefinition();
    }

    /**
     * Sanity check that the accessor really is built from the injected collaborators
     * (documents the constructor contract used by all tests above).
     */
    @Test
    @DisplayName("the accessor is constructed from cache and property")
    void testAccessorConstruction() {
        // given / when
        final PropertyAccessorR5 local = new PropertyAccessorR5(cache, property);
        when(property.getDefinition()).thenReturn("null");
        // then
        assertNotNull(local);
        assertEquals("null", local.getDefinition());
    }
}
