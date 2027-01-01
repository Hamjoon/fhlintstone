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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Property;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Arrays;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PropertyAccessorR4B_getName_Test {

    /**
     * Name that is returned by the wrapped {@link Property}.
     */
    private static final String WRAPPED_NAME = "Lorem ipsum";

    /**
     * Dependency of the target class (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Wrapped object that provides the actual value.
     */
    @Mock
    private Property property;

    /**
     * The test subject.
     */
    private PropertyAccessorR4B accessor;

    /**
     * Emulation of a mutable FHIR R4B {@link Property}.
     *
     * <p>The generated model class neither offers a public no-argument constructor nor any setter,
     * therefore the delegate is emulated by a Mockito mock backed by an atomic holder. Only
     * {@code getName()} is relevant for the accessor under test.</p>
     */
    private static final class MutableProperty {

        private final AtomicReference<String> name;

        private final Property property;

        private MutableProperty(final String initialName) {
            this.name = new AtomicReference<>(initialName);
            this.property = mock(Property.class);
            when(this.property.getName()).thenAnswer(invocation -> MutableProperty.this.name.get());
        }

        private Property property() {
            return property;
        }

        private void setName(final String newName) {
            name.set(newName);
        }

        private String getName() {
            return name.get();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the wrapped property returns a fixed name
        when(property.getName()).thenReturn(WRAPPED_NAME);
        // given: the test subject is instantiated with its dependencies
        accessor = new PropertyAccessorR4B(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        // when: releasing the reference to the test subject
        accessor = null;
    }

    /**
     * Creates a real (hand built) FHIR R4B {@link Property} carrying the given name.
     *
     * @param name the name to assign, may be {@code null}
     * @return a new property instance
     */
//     private static Property propertyWithName(final String name) {
//         return new MutableProperty(name);
//     }

    /**
     * Builds a test subject around the supplied (possibly {@code null}) property.
     *
     * @param wrapped the delegate property
     * @return a new accessor instance
     */
    private PropertyAccessorR4B accessorFor(final Property wrapped) {
        return new PropertyAccessorR4B(cache, wrapped);
    }

    /**
     * Builds a string consisting of {@code count} occurrences of {@code character}.
     *
     * @param character the character to repeat
     * @param count the number of repetitions
     * @return the repeated string
     */
    private static String repeat(final char character, final int count) {
        final char[] chars = new char[count];
        Arrays.fill(chars, character);
        return new String(chars);
    }

    /**
     * Test data for {@link #test_GetName_StandardNameResolution(String, int)}.
     */
    private static Stream<Arguments> standardNames() {
        return Stream.of(Arguments.of("given", 5), Arguments.of("patient-name", 12), Arguments.of(repeat('a', 5000), 5000), Arguments.of("größen", 7));
    }

    /**
     * Test data for {@link #test_GetName_NullAndEmptyBoundaryValues(String, String, int)}.
     */
    private static Stream<Arguments> nullAndBlankNames() {
        return Stream.of(Arguments.of((String) null, null, -1), Arguments.of("", "", 0), Arguments.of("   ", "   ", 3));
    }

    /**
     * Test data for {@link #test_GetName_PreservesSpecialCharacters(String, int)}.
     */
    private static Stream<Arguments> specialNames() {
        return // padded name, spaces preserved
        Stream.// padded name, spaces preserved
        of(// control characters (TAB, LF, CR) are neither stripped nor escaped
        Arguments.of(" family ", 8), // astral plane character (surrogate pair) stays intact
        Arguments.of("\ttab\nline\rcr", 12), // syntax sensitive characters are not interpreted
        Arguments.of("name\uD83D\uDE00", 6), // FHIR-path-like name is not split at the dots
        Arguments.of("$^[]{}\"'<>&|\\$", 14), // NFD sequence is not normalised to NFC
        Arguments.of("Patient.name.family", 19), Arguments.of("cafe\u0301", 5));
    }

    /**
     * Test data for {@link #test_GetName_MinimalLengthAndRepetitionBoundaries(String, int)}.
     */
    private static Stream<Arguments> minimalNames() {
        return Stream.of(Arguments.of("x", 1), Arguments.of(" ", 1), Arguments.of("aaaaaaaaaa", 10), Arguments.of(repeat('x', 65536), 65536));
    }

    @Test
    void test_GetName_ReturnsNameOfWrappedProperty() {
        // given
        assertNotNull(accessor);
        // when
        final var actual = accessor.getName();
        // then
        assertEquals(WRAPPED_NAME, actual);
        verify(property).getName();
        verifyNoMoreInteractions(property);
    }

    @Test
    void test_GetName_DelegatesToWrappedProperty() {
        // given
        final var anotherProperty = mock(Property.class);
        when(anotherProperty.getName()).thenReturn("dolor sit amet");
        final var anotherAccessor = new PropertyAccessorR4B(cache, anotherProperty);
        // when
        final var actual = anotherAccessor.getName();
        // then
        assertEquals("dolor sit amet", actual);
        verify(anotherProperty).getName();
        assertNull(accessor.getName() == null ? "" : null);
        assertSame(WRAPPED_NAME, accessor.getName());
    }

    /**
     * Scenario: standard name resolution.
     * Verifies that {@code getName()} hands back exactly the name held by the wrapped property -
     * simple names, camel/case identifiers, very long names and unicode names alike.
     */
//     @ParameterizedTest(name = "[{index}] name length = {1}")
//     @MethodSource("standardNames")
//     void test_GetName_StandardNameResolution(final String name, final int expectedLength) {
//         // given
//         final MutableProperty wrapped = propertyWithName(name);
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when
//         final String actual = subject.getName();
//         // then: value and length are passed through unchanged (no trimming/lower-casing/truncation)
//         assertEquals(name, actual);
//         assertEquals(expectedLength, actual.length());
//         assertEquals(name, wrapped.getName());
//     }

    /**
     * Scenario: null / empty boundary values.
     * An unnamed property propagates {@code null}, an empty name stays empty and a blank name keeps
     * its whitespace - no default value substitution ever happens.
     */
//     @ParameterizedTest(name = "[{index}] name = \"{0}\"")
//     @MethodSource("nullAndBlankNames")
//     void test_GetName_NullAndEmptyBoundaryValues(final String name, final String expected, final int expectedLength) {
//         // given: a property whose name is only assigned when it is not null
//         final MutableProperty wrapped = propertyWithName(name);
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when
//         final String actual = subject.getName();
//         // then
//         assertEquals(expected, actual);
//         if (expected == null) {
//             assertNull(actual);
//         } else {
//             assertEquals(expectedLength, actual.length());
//         }
//     }

    /**
     * Scenario: the getter is idempotent and mutates nothing.
     * Two consecutive calls return the very same value/reference and the delegate stays untouched.
     */
//     @Test
//     void test_GetName_RepeatedInvocationsAreIdempotent() {
//         // given
//         final MutableProperty wrapped = propertyWithName("name");
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when
//         final String first = subject.getName();
//         final String second = subject.getName();
//         // then
//         assertEquals(first, second);
//         assertSame(first, second);
//         assertEquals("name", wrapped.getName());
//         assertEquals("name", subject.getName());
//     }

    /**
     * Scenario: live state propagation.
     * After renaming the delegate the accessor reports the current name instead of a stale snapshot.
     */
//     @Test
//     void test_GetName_ReflectsLiveStateAfterRename() {
//         // given
//         final MutableProperty wrapped = propertyWithName("name");
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         assertEquals("name", subject.getName());
//         // when: the delegate is renamed
//         wrapped.setName("family");
//         // then
//         assertEquals("family", subject.getName());
//     }

    /**
     * Scenario: negative test.
     * The focal method dereferences {@code this.property} without a null guard, therefore a null
     * backing property leads to a {@link NullPointerException} instead of a silent {@code null}.
     */
    @Test
    void test_GetName_NullPropertyResultsInNullPointerException() {
        // expect: NPE is raised while constructing and/or invoking the accessor
        assertThrows(NullPointerException.class, () -> {
            final PropertyAccessorR4B brokenAccessor = new PropertyAccessorR4B(cache, null);
            brokenAccessor.getName();
        });
    }

    /**
     * Scenario: identity guarantee.
     * The accessor returns the very same {@link String} instance held by the delegate.
     */
//     @Test
//     void test_GetName_ReturnsIdenticalStringReference() {
//         // given
//         final MutableProperty wrapped = propertyWithName("given");
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when
//         final String actual = subject.getName();
//         // then: no copy, no wrapping, no re-encoding
//         assertSame(wrapped.getName(), actual);
//     }

    /**
     * Scenario: two structurally identical but distinct delegates.
     * Both accessors report equal names yet remain independent objects.
     */
//     @Test
//     void test_GetName_AccessorsWithEqualNamesRemainIndependent() {
//         // given
//         final MutableProperty propertyA = propertyWithName("family");
//         final MutableProperty propertyB = propertyWithName("family");
//         final PropertyAccessorR4B subjectA = accessorFor(propertyA.property());
//         final PropertyAccessorR4B subjectB = accessorFor(propertyB.property());
//         // when
//         final String nameA = subjectA.getName();
//         final String nameB = subjectB.getName();
//         // then
//         assertEquals(nameA, nameB);
//         assertNotSame(subjectA, subjectB);
//         assertNotSame(propertyA.property(), propertyB.property());
//         // and: mutating one delegate does not influence the other accessor
//         propertyA.setName("changed");
//         assertEquals("changed", subjectA.getName());
//         assertEquals("family", subjectB.getName());
//     }

    /**
     * Scenario: interleaved invocations on differently configured instances.
     * Guards against accidental static/shared caching inside the accessor.
     */
//     @Test
//     void test_GetName_InterleavedCallsReturnTheirOwnNames() {
//         // given
//         final PropertyAccessorR4B birthDateAccessor = accessorFor(propertyWithName("birthDate").property());
//         final PropertyAccessorR4B deceasedAccessor = accessorFor(propertyWithName("deceasedBoolean").property());
//         // when / then: any invocation order yields the individual names
//         assertEquals("birthDate", birthDateAccessor.getName());
//         assertEquals("deceasedBoolean", deceasedAccessor.getName());
//         assertEquals("deceasedBoolean", deceasedAccessor.getName());
//         assertEquals("birthDate", birthDateAccessor.getName());
//         assertEquals("birthDate", birthDateAccessor.getName());
//         assertEquals("deceasedBoolean", deceasedAccessor.getName());
//     }

    /**
     * Scenario: special characters / encodings.
     * Whitespace padding, control characters, surrogate pairs, syntax sensitive characters,
     * path-like names and decomposed unicode must survive the getter verbatim.
     */
//     @ParameterizedTest(name = "[{index}] name length = {1}")
//     @MethodSource("specialNames")
//     void test_GetName_PreservesSpecialCharacters(final String name, final int expectedLength) {
//         // given
//         final MutableProperty wrapped = propertyWithName(name);
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when
//         final String actual = subject.getName();
//         // then: no sanitising, escaping, splitting or unicode normalisation happens
//         assertEquals(name, actual);
//         assertEquals(expectedLength, actual.length());
//     }

    /**
     * Scenario: length/repetition boundaries.
     * Single characters, single whitespaces, repetitive content and strings larger than the classic
     * 16-bit buffer size are returned unchanged.
     */
//     @ParameterizedTest(name = "[{index}] name length = {1}")
//     @MethodSource("minimalNames")
//     void test_GetName_MinimalLengthAndRepetitionBoundaries(final String name, final int expectedLength) {
//         // given
//         final MutableProperty wrapped = propertyWithName(name);
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when
//         final String actual = subject.getName();
//         // then
//         assertEquals(expectedLength, actual.length());
//         assertEquals(name, actual);
//     }

    /**
     * Scenario: clearing the name.
     * Setting the delegate name back to {@code null} propagates {@code null} (no stale cache).
     */
//     @Test
//     void test_GetName_ReturnsNullAfterNameReset() {
//         // given
//         final MutableProperty wrapped = propertyWithName("family");
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         assertEquals("family", subject.getName());
//         // when: the name is cleared
//         wrapped.setName(null);
//         // then
//         assertNull(subject.getName());
//     }

    /**
     * Scenario: round trip mutations.
     * The getter always reflects the most recently written value.
     */
//     @Test
//     void test_GetName_ReflectsLastMutatedValue() {
//         // given
//         final MutableProperty wrapped = propertyWithName("a");
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when: a -> b -> a
//         wrapped.setName("b");
//         assertEquals("b", subject.getName());
//         wrapped.setName("a");
//         // then
//         assertEquals("a", subject.getName());
//     }

    /**
     * Scenario: transition from the empty-name boundary to a populated name.
     */
//     @Test
//     void test_GetName_ObservesTransitionFromEmptyToPopulatedName() {
//         // given
//         final MutableProperty wrapped = propertyWithName("");
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         assertEquals("", subject.getName());
//         // when
//         wrapped.setName("extension");
//         // then
//         assertEquals("extension", subject.getName());
//     }

    /**
     * Scenario: isolation from sibling fields.
     * Additional attributes of the {@link Property} have no influence on the reported name.
     */
//     @Test
//     void test_GetName_IsIsolatedFromSiblingAttributes() {
//         // given
//         final MutableProperty wrapped = propertyWithName("value");
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when
//         final String actual = subject.getName();
//         // then
//         assertEquals("value", actual);
//         // and: only the name is requested from the delegate
//         verify(wrapped.property()).getName();
//         verifyNoMoreInteractions(wrapped.property());
//     }

    /**
     * Scenario: cloned / deserialised property.
     * The accessor also works with copies of a source property (here emulated field by field).
     */
//     @Test
//     void test_GetName_WorksForClonedProperty() {
//         // given: a "source" property and a clone carrying the same state
//         final MutableProperty source = propertyWithName("system");
//         final MutableProperty clone = propertyWithName(source.getName());
//         final PropertyAccessorR4B subject = accessorFor(clone.property());
//         // when / then
//         assertEquals("system", subject.getName());
//         assertEquals(source.getName(), subject.getName());
//     }

    /**
     * Scenario: side-effect freedom.
     * Invoking the getter leaves the wrapped FHIR object structurally unchanged.
     */
//     @Test
//     void test_GetName_DoesNotMutateWrappedProperty() {
//         // given
//         final MutableProperty wrapped = propertyWithName("given");
//         final MutableProperty snapshot = propertyWithName("given");
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when
//         final String actual = subject.getName();
//         // then
//         assertEquals("given", actual);
//         assertEquals(snapshot.getName(), wrapped.getName());
//         assertEquals("given", wrapped.getName());
//     }

    /**
     * Scenario: repeatability at scale.
     * 10000 consecutive invocations always yield the same value without hidden caching or counters.
     */
//     @Test
//     void test_GetName_IsStableOverTenThousandInvocations() {
//         // given
//         final MutableProperty wrapped = propertyWithName("given");
//         final PropertyAccessorR4B subject = accessorFor(wrapped.property());
//         // when / then
//         for (int i = 0; i < 10_000; i++) {
//             assertEquals("given", subject.getName(), "unexpected name on iteration " + i);
//         }
//         assertEquals("given", wrapped.getName());
//     }

    /**
     * Scenario: concurrent readers on a shared property.
     * Because the backing field is private final, parallel reads must be safe and consistent.
     */
//     @Test
//     void test_GetName_ConcurrentReadersAlwaysSeeConsistentValue() throws InterruptedException {
//         // given
//         final int threadCount = 10;
//         final int readsPerThread = 100;
//         final MutableProperty shared = propertyWithName("given");
//         final PropertyAccessorR4B sharedAccessor = accessorFor(shared.property());
//         final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
//         final CountDownLatch startSignal = new CountDownLatch(1);
//         final CountDownLatch finished = new CountDownLatch(threadCount);
//         final ConcurrentLinkedQueue<String> results = new ConcurrentLinkedQueue<>();
//         final ConcurrentLinkedQueue<Throwable> errors = new ConcurrentLinkedQueue<>();
//         // when: 10 reader threads hammer the getter
//         for (int i = 0; i < threadCount; i++) {
//             pool.execute(() -> {
//                 try {
//                     startSignal.await();
//                     for (int r = 0; r < readsPerThread; r++) {
//                         results.add(sharedAccessor.getName());
//                     }
//                 } catch (final Throwable t) {
//                     errors.add(t);
//                 } finally {
//                     finished.countDown();
//                 }
//             });
//         }
//         startSignal.countDown();
//         assertTrue(finished.await(15, TimeUnit.SECONDS), "reader threads did not finish in time");
//         pool.shutdownNow();
//         // then: no error and every single read observed the complete value
//         assertTrue(errors.isEmpty(), "unexpected errors: " + errors);
//         assertFalse(results.isEmpty());
//         assertEquals(threadCount * readsPerThread, results.size());
//         results.forEach(result -> assertEquals("given", result));
//     }

    /**
     * Scenario: torn reads while the delegate mutates underneath the accessor.
     * Every read must observe exactly one complete value ("old" or "new"), never {@code null} nor a mix.
     */
//     @Test
//     void test_GetName_NeverReturnsTornValuesWhileNameIsToggled() throws Exception {
//         // given
//         final MutableProperty mutable = propertyWithName("old");
//         final PropertyAccessorR4B subject = accessorFor(mutable.property());
//         final AtomicBoolean running = new AtomicBoolean(true);
//         final ExecutorService pool = Executors.newSingleThreadExecutor();
//         final CountDownLatch writerStarted = new CountDownLatch(1);
//         // when: one writer thread continuously toggles the name
//         final Future<Void> writer = pool.submit(() -> {
//             writerStarted.countDown();
//             while (running.get()) {
//                 mutable.setName("old".equals(mutable.getName()) ? "new" : "old");
//             }
//             return null;
//         });
//         assertTrue(writerStarted.await(5, TimeUnit.SECONDS));
//         final int readCount = 10_000;
//         for (int i = 0; i < readCount; i++) {
//             final String read = subject.getName();
//             assertNotNull(read, "read must never be null");
//             assertTrue("old".equals(read) || "new".equals(read), "torn/partial value observed: " + read);
//         }
//         // then: the writer stops cleanly and both values were observed overall
//         running.set(false);
//         writer.get(10, TimeUnit.SECONDS);
//         pool.shutdownNow();
//         assertTrue("old".equals(mutable.getName()) || "new".equals(mutable.getName()));
//     }

    /**
     * Scenario: element resembling a parsed R4B snapshot element ({@code Patient.name.family}).
     * The element name is reported exactly as carried by the model.
     */
//     @Test
//     void test_GetName_ReturnsNameOfSnapshotLikeElement() {
//         // given: a property built like a parsed snapshot element
//         final MutableProperty familyElement = propertyWithName("family");
//         final PropertyAccessorR4B subject = accessorFor(familyElement.property());
//         // when / then
//         assertEquals("family", subject.getName());
//         verify(familyElement.property()).getName();
//         verifyNoMoreInteractions(familyElement.property());
//     }

    /**
     * Scenario: differential element without a name attribute.
     * There is no implicit fallback onto other identifiers (id, path, cardinality, ...).
     */
//     @Test
//     void test_GetName_DoesNotFallBackWhenNameIsAbsent() {
//         // given: an element carrying other attributes but no name
//         final MutableProperty unnamedElement = propertyWithName(null);
//         final PropertyAccessorR4B subject = accessorFor(unnamedElement.property());
//         // when
//         final String actual = subject.getName();
//         // then
//         assertNull(actual);
//     }

    /**
     * Scenario: the delegate throws an {@link IllegalStateException}.
     * The very same exception instance bubbles up - no wrapping, no catch-and-rethrow.
     */
    @Test
    void test_GetName_PropagatesIllegalStateExceptionUnwrapped() {
        // given
        final Property broken = mock(Property.class);
        final IllegalStateException boom = new IllegalStateException("corrupt property");
        when(broken.getName()).thenThrow(boom);
        final PropertyAccessorR4B subject = accessorFor(broken);
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, subject::getName);
        // then
        assertSame(boom, thrown);
        assertEquals("corrupt property", thrown.getMessage());
    }

    /**
     * Scenario: the delegate throws a {@link RuntimeException} without message.
     * The accessor adds neither context messages nor a cause chain.
     */
    @Test
    void test_GetName_DoesNotEnrichDelegateException() {
        // given
        final Property broken = mock(Property.class);
        final RuntimeException boom = new RuntimeException();
        when(broken.getName()).thenThrow(boom);
        final PropertyAccessorR4B subject = accessorFor(broken);
        // when
        final RuntimeException thrown = assertThrows(RuntimeException.class, subject::getName);
        // then
        assertSame(boom, thrown);
        assertNull(thrown.getMessage());
        assertNull(thrown.getCause());
    }

    /**
     * Scenario: JVM level {@link StackOverflowError}.
     * Errors are not intercepted nor converted into a returned {@code null} value.
     */
    @Test
    void test_GetName_PropagatesStackOverflowError() {
        // given
        final Property broken = mock(Property.class);
        when(broken.getName()).thenThrow(new StackOverflowError());
        final PropertyAccessorR4B subject = accessorFor(broken);
        // when / then
        assertThrows(StackOverflowError.class, subject::getName);
    }

    /**
     * Scenario: failing first, succeeding afterwards.
     * After a delegate failure the accessor remains usable and keeps no failed-call state.
     */
    @Test
    void test_GetName_RemainsUsableAfterAFailingInvocation() {
        // given
        final Property flaky = mock(Property.class);
        when(flaky.getName()).thenThrow(new IllegalStateException("transient")).thenReturn("given");
        final PropertyAccessorR4B subject = accessorFor(flaky);
        // when: call #1 fails ...
        assertThrows(IllegalStateException.class, subject::getName);
        // then: calls #2 and #3 behave like a pure live getter
        assertEquals("given", subject.getName());
        assertEquals("given", subject.getName());
    }
}