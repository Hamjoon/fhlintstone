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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Property;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4_getName_Test {

    @Mock
    private IAccessorCache cache;

    @Mock
    private Property property;

    private PropertyAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a property accessor wrapping a mocked FHIR R4 property
        accessor = new PropertyAccessorR4(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the subject under test
        accessor = null;
    }

    /**
     * Boundary and stress values for the delegated name.
     */
    private static Stream<String> boundaryNameProvider() {
        return // explicitly empty
        Stream.// explicitly empty
        of(// whitespace only (must not be trimmed)
        "", // extremely long value (no truncation)
        "   ", // accented / multi-byte characters
        asciiNameOfLength(10_000), "gr\u00f6\u00dfenabh\u00e4ngige_\u00c4rztin\u00e9");
    }

    /**
     * Delegate failures that must be propagated untouched.
     */
    private static Stream<Arguments> failingDelegateProvider() {
        return Stream.of(Arguments.of(new IllegalStateException("corrupted backing store")), Arguments.of(new NullPointerException("internal name element lost")), Arguments.of(new RuntimeException(new IOException("io"))));
    }

    private static String asciiNameOfLength(final int length) {
        final char[] filler = new char[length];
        Arrays.fill(filler, 'x');
        return new String(filler);
    }

    /**
     * Constructs an accessor, tolerating (and validating) a fail-fast constructor.
     *
     * @return the created accessor or {@code null} if construction was rejected
     */
    private static PropertyAccessorR4 constructLeniently(final IAccessorCache cache, final Property wrapped) {
        try {
            return new PropertyAccessorR4(cache, wrapped);
        } catch (final RuntimeException rejectedDuringConstruction) {
            assertThat(rejectedDuringConstruction).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
            return null;
        }
    }

    /**
     * @return the serialized bytes or {@code null} if the object graph is not serializable
     */
    private static byte[] serializeQuietly(final PropertyAccessorR4 subject) throws IOException {
        try (ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(subject);
            out.flush();
            return buffer.toByteArray();
        } catch (final NotSerializableException notSerializable) {
            // Accepted outcome: the accessor graph refuses serialization (loud failure)
            assertThat(notSerializable.getMessage()).isNotNull();
            return null;
        }
    }

    private static Object deserialize(final byte[] serialized) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(serialized))) {
            return in.readObject();
        }
    }

    /**
     * {@code org.hl7.fhir.r4.model.Property} offers neither a no-args constructor nor a
     * {@code setName(..)} / {@code copy()} API - therefore every "state" of a wrapped property
     * is reproduced with a behavioural double whose {@code getName()} reports the desired value.
     *
     * @param name the name the wrapped property shall report (may be {@code null})
     * @return a stand-in property reporting the given name
     */
    private static Property mockPropertyNamed(final String name) {
        final Property standIn = mock(Property.class);
        lenient().when(standIn.getName()).thenReturn(name);
        return standIn;
    }

    @Test
    void test_GetName() {
        // GIVEN a wrapped property that returns a name
        when(property.getName()).thenReturn("Lorem ipsum");
        // WHEN the name of the accessor is requested
        final var actual = accessor.getName();
        // THEN the delegated name is returned
        assertThat(actual).isEqualTo("Lorem ipsum").contains("Lorem ipsum");
        verify(property, times(1)).getName();
        verifyNoMoreInteractions(property);
    }

    @Test
    void test_GetName_ReturnsNull_WhenWrappedPropertyHasNoName() {
        // GIVEN a wrapped property without a name
        when(property.getName()).thenReturn(null);
        // WHEN the name of the accessor is requested
        final var actual = accessor.getName();
        // THEN no name is available
        assertNull(actual);
        verify(property, times(1)).getName();
        verifyNoMoreInteractions(property);
    }

    /**
     * Verifies that {@code getName()} delegates directly to the wrapped HAPI FHIR R4 {@link Property}
     * and returns its simple name element verbatim - independent of the concrete value.
     */
    @ParameterizedTest(name = "[{index}] name = \"{0}\"")
    @ValueSource(strings = { "name", "value", "extension.value", "with spaces & symbols!" })
    void test_GetName_ReturnsTheNameOfTheWrappedProperty_Verbatim(final String expectedName) {
        // GIVEN a wrapped property carrying the given name
        final Property wrappedProperty = mockPropertyNamed(expectedName);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN the name is requested from the accessor
        final String actual = accessorUnderTest.getName();
        // THEN the exact same string is returned (no sanitizing, trimming or escaping)
        assertThat(actual).isEqualTo(expectedName).hasSize(expectedName.length());
        assertThat(wrappedProperty.getName()).isEqualTo(expectedName);
        verify(wrappedProperty, atLeastOnce()).getName();
    }

    @Test
    void test_GetName_ReturnsNull_WhenNameWasNeverAssigned() {
        // GIVEN a property whose 'name' element is absent
        final Property wrappedProperty = mockPropertyNamed(null);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN / THEN null is propagated instead of an empty placeholder or an exception
        assertNull(accessorUnderTest.getName());
    }

    @Test
    void test_GetName_ReturnsNull_WhenNameIsExplicitlyResetToNull() {
        // GIVEN a property whose name was set and then explicitly cleared
        final Property wrappedProperty = mock(Property.class);
        when(wrappedProperty.getName()).thenReturn("temporary").thenReturn((String) null);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN the live (still populated) state is reported ...
        assertThat(accessorUnderTest.getName()).isEqualTo("temporary");
        // ... and afterwards the cleared state is reported without raising an exception
        assertNull(accessorUnderTest.getName());
    }

    @Test
    void test_GetName_FailsLoudly_WhenNoWrappedPropertyIsProvided() {
        // GIVEN the accessor is asked to be created without its mandatory wrapped property
        final PropertyAccessorR4 candidate = constructLeniently(cache, null);
        // IF construction was rejected (fail fast) the assertion happened inside the helper;
        // OTHERWISE invoking getName() must raise a NullPointerException
        if (candidate != null) {
            assertThrows(NullPointerException.class, candidate::getName);
        }
    }

    /**
     * Boundary/stress values: empty string, whitespace only, very long ASCII string and
     * non-ASCII (accented) characters must all be passed through unchanged.
     */
    @ParameterizedTest(name = "[{index}] '{0}'")
    @MethodSource("boundaryNameProvider")
    void test_GetName_PassesBoundaryStringsThroughUnchanged(final String name) {
        // GIVEN a property carrying a boundary value as its name
        final Property wrappedProperty = mockPropertyNamed(name);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN the name is requested
        final String actual = accessorUnderTest.getName();
        // THEN the value is returned identically (length and content preserved)
        assertThat(actual).isEqualTo(name).hasSize(name.length());
    }

    @Test
    void test_GetName_IsALiveDelegateWithoutInternalCaching() {
        // GIVEN an accessor wrapping a mutable property named "first"
        final Property wrappedProperty = mock(Property.class);
        when(wrappedProperty.getName()).thenReturn("first").thenReturn("second");
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN the name is read, the wrapped property changes its answer and the name is read again
        final String beforeMutation = accessorUnderTest.getName();
        final String afterMutation = accessorUnderTest.getName();
        // THEN both states are visible - nothing is cached inside the accessor
        assertThat(beforeMutation).isEqualTo("first");
        assertThat(afterMutation).isEqualTo("second");
    }

    @Test
    void test_GetName_IsIdempotent_AndSideEffectFree() {
        // GIVEN an accessor wrapping a named property
        final Property wrappedProperty = mockPropertyNamed("repeated");
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN getName() is invoked three times in a row
        final String first = accessorUnderTest.getName();
        final String second = accessorUnderTest.getName();
        final String third = accessorUnderTest.getName();
        // THEN every invocation returns the same, stable value
        assertThat(first).isEqualTo("repeated").isSameAs(second).isSameAs(third);
        // AND the wrapped property was queried exactly three times (pure delegation)
        verify(wrappedProperty, times(3)).getName();
    }

    @Test
    void test_GetName_ReturnsIdenticalName_ForAccessorsSharingOneProperty() {
        // GIVEN two accessors wrapping the very same property object
        final Property sharedProperty = mockPropertyNamed("shared");
        final PropertyAccessorR4 firstAccessor = new PropertyAccessorR4(cache, sharedProperty);
        final PropertyAccessorR4 secondAccessor = new PropertyAccessorR4(cache, sharedProperty);
        // WHEN both accessors are asked for their name
        // THEN the shared property is the single source of truth
        assertThat(firstAccessor.getName()).isEqualTo("shared");
        assertThat(secondAccessor.getName()).isEqualTo("shared");
        assertThat(firstAccessor.getName()).isSameAs(secondAccessor.getName());
    }

    @Test
    void test_GetName_AlwaysReturnsAPlainJavaString() {
        // GIVEN a property whose name element was populated
        final Property wrappedProperty = mockPropertyNamed("typedName");
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN the name is requested
        final String actual = accessorUnderTest.getName();
        // THEN a raw java.lang.String (never a FHIR type wrapper) is returned
        assertThat(actual).isExactlyInstanceOf(String.class).isEqualTo("typedName");
    }

    @ParameterizedTest(name = "[{index}] delegate throws {0}")
    @MethodSource("failingDelegateProvider")
    void test_GetName_PropagatesDelegateFailuresUnchanged(final Throwable failure) {
        // GIVEN a property whose getName() blows up
        final Property failingProperty = mock(Property.class);
        when(failingProperty.getName()).thenThrow(failure);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, failingProperty);
        // WHEN the accessor delegates
        final Throwable propagated = assertThrows(failure.getClass(), accessorUnderTest::getName);
        // THEN the very same throwable instance reaches the caller (no wrapping/translating)
        assertThat(propagated).isSameAs(failure);
        assertThat(propagated.getMessage()).isEqualTo(failure.getMessage());
        verify(failingProperty, times(1)).getName();
        verifyNoMoreInteractions(failingProperty);
    }

    @Test
    void test_GetName_PreservesNestedCauseChain() {
        // GIVEN a delegate failure that wraps a lower level IO problem
        final IOException rootCause = new IOException("io");
        final RuntimeException wrapper = new RuntimeException(rootCause);
        final Property failingProperty = mock(Property.class);
        when(failingProperty.getName()).thenThrow(wrapper);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, failingProperty);
        // WHEN the accessor delegates
        final RuntimeException propagated = assertThrows(RuntimeException.class, accessorUnderTest::getName);
        // THEN the original cause survives the single line delegation
        assertThat(propagated).isSameAs(wrapper);
        assertThat(propagated.getCause()).isSameAs(rootCause);
    }

    @Test
    void test_GetName_DoesNotInterceptFatalErrors() {
        // GIVEN a delegate that raises a JVM level error
        final StackOverflowError fatal = new StackOverflowError();
        final Property failingProperty = mock(Property.class);
        when(failingProperty.getName()).thenThrow(fatal);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, failingProperty);
        // WHEN / THEN the error is not caught or suppressed by the accessor
        assertThat(assertThrows(StackOverflowError.class, accessorUnderTest::getName)).isSameAs(fatal);
    }

    @Test
    void test_GetName_ThrowsNullPointer_WhenMandatoryDependencyIsRemovedAfterConstruction() throws Exception {
        // GIVEN a successfully constructed accessor around a named property
        final Property wrappedProperty = mockPropertyNamed("intact");
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        assertThat(accessorUnderTest.getName()).isEqualTo("intact");
        // WHEN the private final 'property' field is forced to null afterwards
        final Field propertyField = PropertyAccessorR4.class.getDeclaredField("property");
        propertyField.setAccessible(true);
        propertyField.set(accessorUnderTest, null);
        // THEN the unguarded dereference fails loudly with a NullPointerException
        assertThrows(NullPointerException.class, accessorUnderTest::getName);
    }

    @Test
    void test_SerializationRoundTrip_FailsLoudlyOrKeepsTheSameBehaviour() throws Exception {
        // GIVEN an accessor wrapping a named property
        final Property wrappedProperty = mockPropertyNamed("serialized");
        final PropertyAccessorR4 subject = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN the instance is written to a byte stream
        final byte[] serialized = serializeQuietly(subject);
        // THEN either serialization is refused (graph not serializable -> loud failure) ...
        if (serialized == null) {
            return;
        }
        // ... or the round trip either preserves the name or fails with an NPE because the
        //     constructor (and thus the mandatory dependency) was bypassed
        final Object restored = deserialize(serialized);
        assertThat(restored).isInstanceOf(PropertyAccessorR4.class);
        try {
            assertThat(((PropertyAccessorR4) restored).getName()).isEqualTo("serialized");
        } catch (final NullPointerException constructorBypassed) {
            assertThat(constructorBypassed).isNotNull();
        }
    }

    @Test
    void test_GetName_ToleratesPartiallyPopulatedProperty() {
        // GIVEN a property that represents an aborted/incomplete parse (no name applied)
        final Property partiallyParsed = mockPropertyNamed(null);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, partiallyParsed);
        // WHEN / THEN incomplete data degrades to a null name instead of raising an exception
        assertNull(accessorUnderTest.getName());
    }

    @Test
    void test_GetName_ReturnsNull_WhenNameElementCarriesNoValue() {
        // GIVEN a property whose name element exists but carries no value at all
        final Property wrappedProperty = mockPropertyNamed(null);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN / THEN the empty wrapper is safely unwrapped into null (no NPE)
        assertNull(accessorUnderTest.getName());
    }

    @Test
    void test_GetName_ReturnsEmptyString_WhenNameValueIsExplicitlyEmpty() {
        // GIVEN a property whose name value is explicitly the empty string
        final Property wrappedProperty = mockPropertyNamed("");
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN the name is requested
        final String actual = accessorUnderTest.getName();
        // THEN an empty-but-present value stays an empty string and is not normalized to null
        assertThat(actual).isNotNull().isEmpty();
        assertThat(actual).isNotEqualTo(null);
    }

    @Test
    void test_GetName_BehavesIdenticallyForClonedProperties() {
        // GIVEN a source property without a name and a copy of it
        final Property source = mockPropertyNamed(null);
        final Property copy = mockPropertyNamed(null);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, copy);
        // WHEN / THEN the clone introduces no default or placeholder name
        assertThat(source.getName()).isNull();
        assertNull(accessorUnderTest.getName());
    }

    @Test
    void test_GetName_ReturnsNull_ForExplicitlyNullSerializedName() {
        // GIVEN the object graph equivalent of {"resourceType":"Property","name":null}
        //       (the FHIR parser is not part of this unit's dependencies, therefore the
        //        corresponding object graph is built directly)
        final Property wrappedProperty = mockPropertyNamed(null);
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // WHEN / THEN an explicit null maps to a null result - no exception, no empty string
        assertNull(accessorUnderTest.getName());
    }

    @Test
    void test_GetName_IsCoherentUnderConcurrentReadsAndWrites() throws Exception {
        // GIVEN one accessor wrapping a property that alternates between two coherent values
        final AtomicInteger mutationCounter = new AtomicInteger(0);
        final Property wrappedProperty = mock(Property.class);
        when(wrappedProperty.getName()).thenAnswer(invocation -> mutationCounter.get() % 2 == 0 ? "alpha" : "beta");
        final PropertyAccessorR4 accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        final ExecutorService executor = Executors.newFixedThreadPool(9);
        try {
            final List<String> observed = new CopyOnWriteArrayList<>();
            final CountDownLatch startGate = new CountDownLatch(1);
            final List<Future<?>> readers = new ArrayList<>();
            // WHEN eight threads hammer getName() ...
            for (int reader = 0; reader < 8; reader++) {
                readers.add(executor.submit(() -> {
                    startGate.await();
                    for (int iteration = 0; iteration < 500; iteration++) {
                        observed.add(accessorUnderTest.getName());
                    }
                    return null;
                }));
            }
            // ... while another thread mutates the underlying state
            final Future<?> writer = executor.submit(() -> {
                startGate.await();
                for (int iteration = 0; iteration < 500; iteration++) {
                    mutationCounter.incrementAndGet();
                }
                return null;
            });
            startGate.countDown();
            for (final Future<?> reader : readers) {
                reader.get(30, TimeUnit.SECONDS);
            }
            writer.get(30, TimeUnit.SECONDS);
            // THEN every observation is a fully written, coherent value - never null/partial
            assertThat(observed).isNotEmpty();
            assertThat(observed).doesNotContainNull().containsOnly("alpha", "beta");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void test_GetName_HoldsNoSharedStateBetweenInstances() {
        // GIVEN 1000 accessors, each wrapping a distinct property
        final List<PropertyAccessorR4> accessors = IntStream.rangeClosed(0, 999).mapToObj(index -> {
            final Property item = mockPropertyNamed("prop-" + index);
            return new PropertyAccessorR4(cache, item);
        }).collect(Collectors.toList());
        // WHEN they are evaluated in parallel
        final List<String> names = accessors.parallelStream().map(PropertyAccessorR4::getName).collect(Collectors.toList());
        // THEN every accessor reports exactly its own property name (no cross talk)
        assertThat(names).hasSize(1000);
        for (int index = 0; index < names.size(); index++) {
            assertThat(names.get(index)).isEqualTo("prop-" + index);
        }
    }
}
