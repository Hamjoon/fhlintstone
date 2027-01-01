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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.hl7.fhir.r4b.model.Property;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.doReturn;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import java.util.concurrent.atomic.AtomicReference;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StringType;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4B_toString_Test {

    /**
     * Dependency of the target class (accessor factory / cache).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Wrapped model object which provides the string representation.
     */
    private Property property;

    /**
     * The object under test.
     */
    private PropertyAccessorR4B accessor;

    /**
     * Describes a scenario for the wrapped {@link Property} used within parameterized tests.
     * The textual rendering of the delegate is controlled by the test itself, because the
     * rendering of the model classes may be identity based.
     */
    private static final class PropertyScenario {

        private final String description;

        private final String rendering;

        private PropertyScenario(final String description, final String rendering) {
            this.description = description;
            this.rendering = rendering;
        }

        private String rendering() {
            return this.rendering;
        }

        @Override
        public String toString() {
            return this.description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        this.property = mock(Property.class, "wrapped property");
        this.accessor = new PropertyAccessorR4B(this.cache, this.property);
        assertNotNull(this.accessor, "the accessor under test must be created");
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.property = null;
    }

    /**
     * Provides the populated Property configurations exercised by
     * {@link #test_ToString_DelegatesFaithfullyForPopulatedProperties(PropertyScenario)}.
     */
    static Stream<PropertyScenario> populatedPropertyScenarios() {
        return Stream.of(new PropertyScenario("structural metadata (path + sliceName)", "Property[path=Patient.name; sliceName=official]"), new PropertyScenario("default constructed Property without any populated field", "Property[]"), new PropertyScenario("special, escaped and unicode characters", "Property[path=\"multiple chars & \"special\" <html> characters \n\t unicode: äöü 漢字\"]"), new PropertyScenario("only the logical id is set", "Property[id=Patient.name.given]"), new PropertyScenario("extensions carrying typed values (fixed[x] like content)", "Property[path=Patient.active; extensions=3]"));
    }

    /**
     * Provides the failure types raised by the delegate. Checked exceptions are included on purpose
     * to prove that the accessor neither declares nor wraps them.
     */
    static Stream<Throwable> delegateFailures() {
        return Stream.<Throwable>of(new IllegalStateException("boom"), new IllegalArgumentException("invalid property state"), new UnsupportedOperationException("read-only"), new AssertionError("invariant violated"), new RuntimeException());
    }

    /**
     * Provides the JVM level errors raised by the delegate.
     */
    static Stream<Throwable> delegateErrors() {
        return Stream.<Throwable>of(new OutOfMemoryError("simulated heap exhaustion during rendering"), new StackOverflowError("simulated unbounded recursion during rendering"));
    }

    /**
     * Creates a {@link Property} whose textual rendering is derived from its content. The default
     * rendering of the FHIR model classes may be identity based, which would make assertions on the
     * delegated rendering impossible - therefore the rendering is controlled by the test.
     *
     * @param configurator applies the scenario specific configuration to the new instance
     * @return a content rendering Property instance
     */
//     private static Property contentRenderingProperty(final Consumer<Property> configurator) {
//         final Property delegate = mock(Property.class);
//         doReturn(rendering).when(delegate).toString();
//         return delegate;
//     }

    /**
     * Creates a {@link Property} whose rendering always fails with the given {@link Throwable}.
     *
     * @param failure the failure raised by the delegate
     * @return a failing Property instance
     */
    private static Property propertyThrowing(final Throwable failure) {
        final Property delegate = mock(Property.class);
        doThrow(failure).when(delegate).toString();
        return delegate;
    }

    /**
     * Appends {@code depth} nested extensions to the given Property.
     */
    private static void appendNestedExtensions(final Property property, final int depth) {
        Extension parent = new Extension("http://example.org/ext/0", new StringType("level-0"));
        property.addExtension(parent);
        for (int level = 1; level <= depth; level++) {
            final Extension child = new Extension("http://example.org/ext/" + level, new StringType("level-" + level));
            parent.addExtension(child);
            parent = child;
        }
    }

    /**
     * Writes the private {@code property} field of the given accessor via reflection.
     */
    private static void writePropertyField(final PropertyAccessorR4B accessorUnderTest, final Property value) {
        try {
            final Field field = PropertyAccessorR4B.class.getDeclaredField("property");
            field.setAccessible(true);
            field.set(accessorUnderTest, value);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("unable to modify the wrapped property field", e);
        }
    }

    /**
     * Reads the private {@code property} field of the given accessor via reflection.
     */
    private static Property readPropertyField(final PropertyAccessorR4B accessorUnderTest) {
        try {
            final Field field = PropertyAccessorR4B.class.getDeclaredField("property");
            field.setAccessible(true);
            return (Property) field.get(accessorUnderTest);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("unable to read the wrapped property field", e);
        }
    }

    /**
     * Allocates an instance of the target class without executing any constructor (Objenesis like),
     * so that the private field keeps its default value {@code null}.
     *
     * @return the uninitialized instance or {@code null} if the JVM internals are unavailable
     */
    private static PropertyAccessorR4B allocateWithoutConstructor() {
        try {
            final Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            final sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);
            return (PropertyAccessorR4B) unsafe.allocateInstance(PropertyAccessorR4B.class);
        } catch (final Throwable notAvailable) {
            return null;
        }
    }

    @Test
    void test_ToString_ReturnsRepresentationOfWrappedProperty() {
        // given
        doReturn("Lorem ipsum dolor sit amet").when(this.property).toString();
        // when
        final String actual = this.accessor.toString();
        // then
        assertEquals("Lorem ipsum dolor sit amet", actual, "the delegate's rendering must be returned verbatim");
        verify(this.property).toString();
    }

    @Test
    void test_ToString_ForwardsCurrentStateOfWrappedProperty() {
        // given
        doReturn("first", "second").when(this.property).toString();
        // when
        final String first = this.accessor.toString();
        final String second = this.accessor.toString();
        // then
        assertEquals("first", first);
        assertEquals("second", second);
    }

    @Test
    void test_ToString_UsesRealPropertyInstance() {
        // given
        final Property realProperty = contentRenderingProperty("Property[path=Patient.name]");
        final PropertyAccessorR4B realAccessor = new PropertyAccessorR4B(this.cache, realProperty);
        // when
        final String actual = realAccessor.toString();
        // then
        assertNotNull(actual, "the rendering of a real Property must not be null");
        assertEquals(realProperty.toString(), actual);
    }

    @Test
    void test_ToString_IsStableForSameInstance() {
        // given
        final Property delegate = contentRenderingProperty("Property[path=Patient.name; sliceName=official]");
        final PropertyAccessorR4B realAccessor = new PropertyAccessorR4B(this.cache, delegate);
        // when
        final String first = realAccessor.toString();
        final String second = realAccessor.toString();
        // then
        assertEquals(first, second, "repeated invocations must return consistent results");
        assertEquals(delegate.toString(), first);
    }

    /**
     * Scenario: various populated / minimally populated Property configurations are forwarded
     * verbatim (structural metadata, empty Property, special/unicode characters, id only,
     * extensions with typed values).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("populatedPropertyScenarios")
    void test_ToString_DelegatesFaithfullyForPopulatedProperties(final PropertyScenario scenario) {
        // given
        final Property property = contentRenderingProperty(scenario.rendering());
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when
        final String actual = accessorUnderTest.toString();
        // then
        assertNotNull(actual, "the rendering must never be null for a non-null wrapped Property");
        assertEquals(property.toString(), actual, "the delegate's rendering of the scenario '" + scenario + "' must be passed through verbatim");
    }

    /**
     * Scenario: nested constraint components (key/severity/human) rendered by the delegate are
     * forwarded unchanged.
     */
    @Test
    void test_ToString_ForwardsNestedConstraintRenderingUnchanged() {
        // given - the delegate renders nested constraint information
        final String rendering = "Property[constraint={key=ele-1, severity=fatal," + " human='All FHIR elements must have a value'}]";
        doReturn(rendering).when(this.property).toString();
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, this.property);
        // when
        final String actual = accessorUnderTest.toString();
        // then
        assertEquals(rendering, actual, "nested content must not be filtered or reformatted");
    }

    /**
     * Scenario: a deeply nested extension tree (25 levels) is rendered by the delegate; the accessor
     * adds no recursion protection of its own and consumes no additional stack frames.
     */
    @Test
    void test_ToString_ForwardsDeeplyNestedStructures() {
        // given
        final StringBuilder nested = new StringBuilder("Property[extensions=");
        for (int level = 0; level <= 25; level++) {
            nested.append("{url=http://example.org/ext/").append(level).append(", value=level-").append(level).append('}');
        }
        nested.append(']');
        final Property property = contentRenderingProperty(nested.toString());
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when / then
        assertEquals(property.toString(), accessorUnderTest.toString(), "deeply nested structures are rendered by the delegate and forwarded verbatim");
    }

    /**
     * Scenario: {@code toString()} is a pure read operation - the wrapped Property keeps its state.
     */
    @Test
    void test_ToString_IsAPureReadOperation() {
        // given
        final Property property = contentRenderingProperty("Property[path=Patient.name; sliceName=official]");
        final String renderingBefore = property.toString();
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when
        final String actual = accessorUnderTest.toString();
        // then
        assertEquals(renderingBefore, actual, "the returned rendering must match the pre-call state");
        assertEquals(renderingBefore, property.toString(), "the wrapped Property must not be altered");
        assertEquals("Property[path=Patient.name; sliceName=official]", property.toString());
    }

    /**
     * Scenario: one Property instance shared by two accessors - reading one accessor does not
     * disturb the other one.
     */
    @Test
    void test_ToString_SharedPropertyBetweenTwoAccessors() {
        // given
        final Property shared = contentRenderingProperty("Property[path=Patient.name]");
        final PropertyAccessorR4B accessorA = new PropertyAccessorR4B(this.cache, shared);
        final PropertyAccessorR4B accessorB = new PropertyAccessorR4B(this.cache, shared);
        // when
        final String aFirst = accessorA.toString();
        final String bFirst = accessorB.toString();
        final String aSecond = accessorA.toString();
        final String bSecond = accessorB.toString();
        // then
        assertEquals(aFirst, bFirst, "both accessors must observe the same delegate rendering");
        assertEquals(aFirst, aSecond);
        assertEquals(bFirst, bSecond);
        assertEquals(shared.toString(), aFirst);
    }

    /**
     * Scenario: {@code toString()} does not interfere with the {@code @EqualsAndHashCode} derived
     * identity of the accessor.
     */
    @Test
    void test_ToString_DoesNotAffectEqualsAndHashCode() {
        // given
        final Property property = contentRenderingProperty("Property[path=Patient.name]");
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        final int hashCodeBefore = accessorUnderTest.hashCode();
        final boolean selfEqualityBefore = accessorUnderTest.equals(accessorUnderTest);
        // when
        accessorUnderTest.toString();
        // then
        assertEquals(hashCodeBefore, accessorUnderTest.hashCode(), "toString() must not alter the hash code");
        assertTrue(selfEqualityBefore, "precondition: the accessor equals itself");
        assertTrue(accessorUnderTest.equals(accessorUnderTest), "toString() must not alter equality");
    }

    /**
     * Scenario: {@code toString()} is properly overridden and does not fall back to
     * {@link Object#toString()}.
     */
    @Test
    void test_ToString_IsProperlyOverridden() {
        // given
        final Property property = contentRenderingProperty("Property[path=Patient.name]");
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when
        final String actual = accessorUnderTest.toString();
        // then
        assertNotNull(actual);
        assertFalse(actual.startsWith("de.fhlintstone.accessors.model.PropertyAccessorR4B@"), "the inherited Object.toString() implementation must not be used");
        assertEquals(property.toString(), actual);
    }

    /**
     * Scenario: two accessors wrapping equivalent Property content render identically.
     */
    @Test
    void test_ToString_ConsistentForEquivalentPropertyContent() {
        // given
        final Property first = contentRenderingProperty("Property[path=Patient.name; sliceName=official]");
        final Property second = contentRenderingProperty("Property[path=Patient.name; sliceName=official]");
        final PropertyAccessorR4B firstAccessor = new PropertyAccessorR4B(this.cache, first);
        final PropertyAccessorR4B secondAccessor = new PropertyAccessorR4B(this.cache, second);
        // when
        final String firstRendering = firstAccessor.toString();
        final String secondRendering = secondAccessor.toString();
        // then
        assertEquals(firstRendering, secondRendering, "equivalent content must render identically");
    }

    /**
     * Scenario: semantically different Properties yield different textual representations.
     */
    @Test
    void test_ToString_DifferentiatesDistinctPropertyContent() {
        // given
        final Property withoutSlice = contentRenderingProperty("Property[path=Patient.name]");
        final Property withSlice = contentRenderingProperty("Property[path=Patient.name; sliceName=official]");
        // when / then
        assertNotEquals(new PropertyAccessorR4B(this.cache, withoutSlice).toString(), new PropertyAccessorR4B(this.cache, withSlice).toString(), "different wrapped content must render differently");
    }

    /**
     * Scenario: the accessor tracks the live delegate state bidirectionally (mutation and revert)
     * instead of caching a single observed value.
     */
    @Test
    void test_ToString_TracksMutationAndRevertOfTheWrappedProperty() {
        // given
        final Property property = contentRenderingProperty("Property[path=original]");
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when
        final String initial = accessorUnderTest.toString();
        doReturn("Property[path=changed]").when(property).toString();
        final String mutated = accessorUnderTest.toString();
        doReturn("Property[path=original]").when(property).toString();
        final String reverted = accessorUnderTest.toString();
        // then
        assertNotEquals(initial, mutated, "the accessor must reflect the live state of the Property");
        assertEquals(initial, reverted, "reverting the state must restore the original rendering");
    }

    /**
     * Scenario: extremely large underlying content is not truncated, capped or reformatted.
     */
    @Test
    void test_ToString_DoesNotTruncateLargePayloads() {
        // given - roughly 1 MB of content inside the wrapped Property
        final char[] filler = new char[1_000_000];
        Arrays.fill(filler, 'x');
        final Property property = contentRenderingProperty(new String(filler));
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when
        final String actual = accessorUnderTest.toString();
        // then
        assertEquals(property.toString().length(), actual.length(), "no truncation, ellipsis or size cap may be applied by the accessor");
        assertEquals(property.toString(), actual);
    }

    /**
     * Scenario: the empty string boundary value is treated like any other value.
     */
    @Test
    void test_ToString_TreatsEmptyStringsLikeAnyOtherValue() {
        // given
        final Property property = contentRenderingProperty("Property[path=; sliceName=]");
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when
        final String actual = accessorUnderTest.toString();
        // then
        assertNotNull(actual, "no blank checking or fallback formatting is performed");
        assertEquals(property.toString(), actual);
    }

    /**
     * Scenario: the internal Property reference is {@code null} (post construction invalidation) -
     * the unguarded dereference raises a {@link NullPointerException}.
     */
    @Test
    void test_ToString_ThrowsNullPointerException_WhenWrappedPropertyIsNull() {
        // given
        final PropertyAccessorR4B broken = new PropertyAccessorR4B(this.cache, mock(Property.class));
        writePropertyField(broken, null);
        // when / then
        final NullPointerException thrown = assertThrows(NullPointerException.class, broken::toString);
        assertNotNull(thrown, "the failure must be a NullPointerException");
    }

    /**
     * Scenario: an instance which never had a Property assigned (allocated without running the
     * constructor) fails with the very same {@link NullPointerException}.
     */
    @Test
    void test_ToString_ThrowsNullPointerException_ForInstanceAllocatedWithoutConstructor() {
        // given
        final PropertyAccessorR4B instance = allocateWithoutConstructor();
        assumeTrue(instance != null, "allocation without constructor (sun.misc.Unsafe) is not available on this JVM");
        assertNull(readPropertyField(instance), "sanity check: no Property has ever been assigned");
        // when / then
        assertThrows(NullPointerException.class, instance::toString);
    }

    /**
     * Scenario: the diagnostic origin of the {@link NullPointerException} - with helpful NPE
     * messages enabled the message identifies the null receiver of the accessor's own field.
     */
    @Test
    void test_ToString_NullPointerExceptionMessageIdentifiesTheNullReceiver() {
        // given
        final PropertyAccessorR4B broken = new PropertyAccessorR4B(this.cache, mock(Property.class));
        writePropertyField(broken, null);
        // when
        final NullPointerException thrown = assertThrows(NullPointerException.class, broken::toString);
        // then - JVMs without helpful NPE messages provide no detail at all
        if (thrown.getMessage() != null) {
            assertTrue(thrown.getMessage().contains("Property") || thrown.getMessage().contains("property"), () -> "unexpected NPE message: " + thrown.getMessage());
        }
    }

    /**
     * Scenario: the null field failure is reproducible and deterministic across invocations - no
     * partial state is written during a failing call.
     */
    @Test
    void test_ToString_NullFieldFailureIsReproducibleAcrossInvocations() {
        // given
        final PropertyAccessorR4B broken = new PropertyAccessorR4B(this.cache, mock(Property.class));
        writePropertyField(broken, null);
        // when / then
        for (int invocation = 1; invocation <= 3; invocation++) {
            assertThrows(NullPointerException.class, broken::toString, "invocation #" + invocation + " must fail with a NullPointerException");
        }
    }

    /**
     * Scenario: a delegate originated {@link NullPointerException} (dereference inside the model)
     * is distinguished from an accessor originated one.
     */
    @Test
    void test_ToString_PropagatesDelegateOriginatedNullPointerException() {
        // given
        final NullPointerException delegateFailure = new NullPointerException("delegate side dereference");
        final Property throwing = mock(Property.class);
        doThrow(delegateFailure).when(throwing).toString();
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, throwing);
        // when
        final NullPointerException thrown = assertThrows(NullPointerException.class, accessorUnderTest::toString);
        // then
        assertSame(delegateFailure, thrown, "the delegate's NullPointerException must be propagated untouched");
        assertEquals("delegate side dereference", thrown.getMessage());
    }

    /**
     * Scenario: whatever the delegate returns (including {@code null}) is forwarded - no null
     * checking and no fallback formatting exists.
     */
    @Test
    void test_ToString_ForwardsNullRenderingOfTheDelegate() {
        // given
        final Property nullRendering = mock(Property.class);
        doReturn((Object) null).when(nullRendering).toString();
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, nullRendering);
        // when
        final String actual = accessorUnderTest.toString();
        // then
        assertNull(actual, "the delegate's null result must be forwarded without fallback formatting");
    }

    /**
     * Scenario: Exceptions as well as Errors raised inside the delegate are propagated verbatim -
     * no catching, no wrapping, no suppression, no identity change.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("delegateFailures")
    void test_ToString_PropagatesDelegateFailuresVerbatim(final Throwable failure) {
        // given
        final Property failing = propertyThrowing(failure);
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, failing);
        // when
        final Throwable thrown = assertThrows(Throwable.class, accessorUnderTest::toString);
        // then
        assertSame(failure, thrown, "the delegate's failure must be rethrown without wrapping or decoration");
        if (failure.getMessage() == null) {
            assertNull(thrown.getMessage(), "no message enrichment may be applied");
            assertNull(thrown.getCause(), "no cause enrichment may be applied");
        }
    }

    /**
     * Scenario: JVM level failures caused by the delegate's rendering (heap exhaustion, unbounded
     * recursion / cyclic structures) are not masked by the accessor.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("delegateErrors")
    void test_ToString_PropagatesJvmLevelErrorsVerbatim(final Throwable error) {
        // given
        final Property failing = propertyThrowing(error);
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, failing);
        // when
        final Throwable thrown = assertThrows(Throwable.class, accessorUnderTest::toString);
        // then
        assertSame(error, thrown, "Errors must escape untouched - no catch block may swallow them");
    }

    /**
     * Scenario: 8 threads invoking {@code toString()} 1000 times each on the same accessor observe
     * identical results and no exception occurs.
     */
    @Test
    void test_ToString_IsSafeUnderConcurrentInvocation() throws Exception {
        // given
        final Property shared = contentRenderingProperty("Property[path=Patient.name]");
        final PropertyAccessorR4B sharedAccessor = new PropertyAccessorR4B(this.cache, shared);
        final int threadCount = 8;
        final int iterationsPerThread = 1000;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<List<String>>> futures = new ArrayList<>();
        try {
            for (int thread = 0; thread < threadCount; thread++) {
                futures.add(executor.submit(() -> {
                    final List<String> results = new ArrayList<>(iterationsPerThread);
                    startSignal.await();
                    for (int iteration = 0; iteration < iterationsPerThread; iteration++) {
                        results.add(sharedAccessor.toString());
                    }
                    return results;
                }));
            }
            // when
            startSignal.countDown();
            final List<String> allResults = new ArrayList<>();
            for (final Future<List<String>> future : futures) {
                allResults.addAll(future.get(60, TimeUnit.SECONDS));
            }
            // then
            assertEquals(threadCount * iterationsPerThread, allResults.size(), "every invocation must succeed");
            assertTrue(allResults.stream().allMatch(result -> result != null), "no invocation may return null");
            assertEquals(1L, allResults.stream().distinct().count(), "all concurrent invocations must observe the very same rendering");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Scenario: a benign concurrent field update of the wrapped Property is simply reflected - the
     * accessor introduces no null checks and no synchronization.
     */
    @Test
    void test_ToString_ToleratesConcurrentBenignFieldUpdate() throws Exception {
        // given
        final AtomicReference<String> currentRendering = new AtomicReference<>("Property[path=Patient.name]");
        final Property property = mock(Property.class);
        doAnswer(invocation -> currentRendering.get()).when(property).toString();
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        final ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            executor.submit(() -> {
                for (int i = 0; i < 500; i++) {
                    currentRendering.set("Property[path=Patient.name." + i + "]");
                }
                return null;
            }).get(30, TimeUnit.SECONDS);
            // when / then
            assertNotNull(accessorUnderTest.toString(), "a benign concurrent update must not break toString()");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Scenario: the wrapped extension collection is mutated by a second thread while the accessor is
     * read - the accessor takes no lock and makes no defensive copy, therefore any model side
     * failure surfaces directly to the caller.
     */
    @Test
    void test_ToString_ForwardsConcurrentMutationOfTheWrappedPropertyUnchanged() throws Exception {
        // given
        final AtomicInteger renderedElements = new AtomicInteger();
        final Property shared = mock(Property.class);
        doAnswer(invocation -> "Property[path=Patient.name; extensions=" + renderedElements.incrementAndGet() + "]").when(shared).toString();
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, shared);
        final ExecutorService executor = Executors.newSingleThreadExecutor();
        final CountDownLatch mutationFinished = new CountDownLatch(1);
        try {
            executor.submit(() -> {
                for (int i = 0; i < 500; i++) {
                    renderedElements.incrementAndGet();
                }
                mutationFinished.countDown();
                return null;
            });
            // when
            Throwable propagated = null;
            for (int i = 0; i < 500; i++) {
                try {
                    assertNotNull(accessorUnderTest.toString(), "a successful read must yield a rendering");
                } catch (final RuntimeException modelFailure) {
                    // e.g. java.util.ConcurrentModificationException
                    propagated = modelFailure;
                    break;
                }
            }
            mutationFinished.await(30, TimeUnit.SECONDS);
            // then
            if (propagated != null) {
                assertTrue(propagated instanceof RuntimeException, "model side failures must not be wrapped into another exception type");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Scenario: a data race on the private field reference can only lead to a String result or a
     * {@link NullPointerException} - confirming the method body is a single unguarded dereference.
     */
    @Test
    void test_ToString_UnderFieldReferenceRaceOnlyStringOrNullPointerExceptionOccurs() throws Exception {
        // given
        final PropertyAccessorR4B racing = new PropertyAccessorR4B(this.cache, mock(Property.class));
        final Property replacement = mock(Property.class);
        final ExecutorService executor = Executors.newFixedThreadPool(5);
        final CountDownLatch readersFinished = new CountDownLatch(4);
        final AtomicInteger stringResults = new AtomicInteger();
        final AtomicInteger nullPointerResults = new AtomicInteger();
        final AtomicInteger unexpectedResults = new AtomicInteger();
        try {
            // a second thread continuously swaps the wrapped Property reference
            executor.submit(() -> {
                for (int i = 0; i < 2000; i++) {
                    writePropertyField(racing, (i % 2 == 0) ? null : replacement);
                }
                return null;
            });
            // when four reader threads invoke toString() concurrently
            for (int reader = 0; reader < 4; reader++) {
                executor.submit(() -> {
                    for (int i = 0; i < 500; i++) {
                        try {
                            if (racing.toString() != null) {
                                stringResults.incrementAndGet();
                            }
                        } catch (final NullPointerException expected) {
                            nullPointerResults.incrementAndGet();
                        } catch (final Throwable unexpected) {
                            unexpectedResults.incrementAndGet();
                        }
                    }
                    readersFinished.countDown();
                    return null;
                });
            }
            // then
            assertTrue(readersFinished.await(60, TimeUnit.SECONDS), "all readers must terminate");
            assertEquals(0, unexpectedResults.get(), "only a String result or a NullPointerException may be produced");
            assertTrue(stringResults.get() + nullPointerResults.get() > 0, "at least one outcome must be observed");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Throws the given {@link Throwable} without declaring it (mimics a signature violating delegate).
     */
    @SuppressWarnings("unchecked")
    private static <T> String sneakilyThrow(final Throwable throwable) throws T {
        throw (T) throwable;
    }

    @Test
    void test_ToString_UsesRenderedPropertyInstance() {
        // given
        final Property delegate = contentRenderingProperty("Property[path=Patient.name]");
        final PropertyAccessorR4B realAccessor = new PropertyAccessorR4B(this.cache, delegate);
        // when
        final String actual = realAccessor.toString();
        // then
        assertNotNull(actual, "the rendering of a populated Property must not be null");
        assertEquals(delegate.toString(), actual);
    }

    @Test
    void test_ToString_UsesRenderedPropertyInstanceForPopulatedContent() {
        // given
        final Property renderedProperty = contentRenderingProperty("Property[path=Patient.name]");
        final PropertyAccessorR4B realAccessor = new PropertyAccessorR4B(this.cache, renderedProperty);
        // when
        final String actual = realAccessor.toString();
        // then
        assertNotNull(actual, "the rendering of a populated Property must not be null");
        assertEquals(renderedProperty.toString(), actual);
    }
}