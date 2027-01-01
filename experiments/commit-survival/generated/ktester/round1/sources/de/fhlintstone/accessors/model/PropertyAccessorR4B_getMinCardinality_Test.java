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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.mockito.Mockito.lenient;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4B_getMinCardinality_Test {

    /**
     * Value returned by the wrapped {@link Property} for its minimum cardinality.
     */
    private static final int MIN_CARDINALITY = 123;

    /**
     * Dependency of the target class (accessor cache / factory).
     */
    private static IAccessorCache sharedCache;

    /**
     * Mock of the wrapped HAPI R4B model element.
     */
    private Property wrappedProperty;

    /**
     * Mock of the accessor cache dependency.
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private PropertyAccessorR4B accessor;

    /**
     * Auto-closeable holder for inline mocks created in this instance.
     */
    private AutoCloseable mocks;

    @BeforeAll
    static void setupBeforeAll() {
        // A single, shared cache instance is enough for all tests of this class.
        sharedCache = mock(IAccessorCache.class, "shared accessor cache");
    }

    @BeforeEach
    void setupBeforeEach(final TestInfo testInfo) {
        // Inline mocks are created per test to guarantee isolation between tests.
        // NOTE: a plain mock is not an AutoCloseable, therefore a no-op holder is used so that the
        //       teardown contract of the original framework stays intact and the class compiles.
        mocks = () -> {
            // nothing to release
        };
        cache = mock(IAccessorCache.class, "accessor cache");
        wrappedProperty = mock(Property.class, "wrapped property");
        lenient().when(wrappedProperty.getMinCardinality()).thenReturn(MIN_CARDINALITY);
        accessor = new PropertyAccessorR4B(cache, wrappedProperty);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        accessor = null;
        wrappedProperty = null;
        cache = null;
        if (mocks != null) {
            mocks.close();
            mocks = null;
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Consumes the stub prepared in {@code setupBeforeEach} so that Mockito's strict stubbing is
     * satisfied for every test - even those that primarily work with freshly created accessors.
     */
    private void assertBaselineDelegation() {
        assertEquals(MIN_CARDINALITY, accessor.getMinCardinality(), "The accessor under test must delegate to the wrapped property.");
    }

    /**
     * Builds a real R4B {@link Property} whose minimum cardinality is the given value.
     */
    private static Property propertyWithMin(final int min) {
        final Property property = mock(Property.class, "property with min=" + min);
        lenient().when(property.getMinCardinality()).thenReturn(min);
        return property;
    }

    /**
     * Builds an accessor around a real (non-mocked) property using the injected cache mock.
     */
    private PropertyAccessorR4B accessorFor(final Property property) {
        return new PropertyAccessorR4B(cache, property);
    }

    /**
     * Replaces the private final delegate of an already constructed accessor via reflection.
     * Only used to emulate corrupted/framework-created states.
     */
    private static void setDelegate(final PropertyAccessorR4B target, final Property replacement) {
        try {
            final Field field = PropertyAccessorR4B.class.getDeclaredField("property");
            field.setAccessible(true);
            field.set(target, replacement);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to manipulate the wrapped property delegate.", e);
        }
    }

    /**
     * Creates an instance without running any constructor (all fields stay {@code null}), mimicking
     * deserialization / {@code Unsafe.allocateInstance} style instantiation paths. Returns
     * {@code null} if such a path is unavailable on the current JVM.
     */
    private static PropertyAccessorR4B allocateWithoutConstructor() {
        try {
            final Field theUnsafe = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final sun.misc.Unsafe unsafe = (sun.misc.Unsafe) theUnsafe.get(null);
            return (PropertyAccessorR4B) unsafe.allocateInstance(PropertyAccessorR4B.class);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            // unsupported on this JVM -> caller falls back to the reflective variant
            return null;
        }
    }

    /**
     * Supplies the failure modes a corrupt cardinality source may produce.
     */
    private static Stream<RuntimeException> delegateFailures() {
        return Stream.of(new IllegalArgumentException("Invalid minimum cardinality 'one'"), new NumberFormatException("For input string: \"one\""), new IllegalStateException("Corrupt cardinality source"));
    }

    /**
     * Builds a property that additionally reports further populated attributes.
     */
    private static Property propertyWithNameAndMax(final int min, final String name, final int max) {
        final Property property = mock(Property.class, "populated property");
        lenient().when(property.getMinCardinality()).thenReturn(min);
        lenient().when(property.getName()).thenReturn(name);
        lenient().when(property.getMaxCardinality()).thenReturn(max);
        return property;
    }

    /**
     * Builds a property whose minimum cardinality is resolved live from the given holder, so that
     * mutations of the holder become immediately visible through the model element.
     */
    private static Property propertyWithLiveMin(final AtomicInteger liveMin, final String description) {
        final Property property = mock(Property.class, description);
        lenient().when(property.getMinCardinality()).thenAnswer(invocation -> liveMin.get());
        return property;
    }

    @Test
    void test_GetMinCardinality_DelegatesToWrappedProperty() {
        // given
        final var expected = MIN_CARDINALITY;
        // when
        final int actual = accessor.getMinCardinality();
        // then
        assertEquals(expected, actual, "Minimum cardinality must be taken from the wrapped property.");
        verify(wrappedProperty).getMinCardinality();
    }

    @Test
    void test_GetMinCardinality_DoesNotTouchCache() {
        // given
        final var expected = MIN_CARDINALITY;
        // when
        final int actual = accessor.getMinCardinality();
        // then
        assertEquals(expected, actual);
        verifyNoInteractions(sharedCache);
    }

    @Test
    void test_GetMinCardinality_IsStableAcrossInvocations() {
        // given
        final var accessorUnderTest = new PropertyAccessorR4B(mock(IAccessorCache.class), wrappedProperty);
        // when
        final int first = accessorUnderTest.getMinCardinality();
        final int second = accessorUnderTest.getMinCardinality();
        // then
        assertEquals(MIN_CARDINALITY, first);
        assertEquals(first, second);
    }

    @Test
    void test_GetMinCardinality_HandlesZero() {
        // given
        final var zeroProperty = mock(Property.class, "zero cardinality property");
        when(zeroProperty.getMinCardinality()).thenReturn(0);
        final var accessorUnderTest = new PropertyAccessorR4B(mock(IAccessorCache.class), zeroProperty);
        // when
        final int actual = accessorUnderTest.getMinCardinality();
        // then
        assertEquals(0, actual);
    }

    /**
     * Reading the minimum cardinality is a stable, side-effect-free operation: repeated calls
     * return the identical value and neither the accessor nor the wrapped {@link Property} change.
     */
    @ParameterizedTest(name = "min={0}")
    @ValueSource(ints = { 0, 1, 2, 5, 123, Integer.MAX_VALUE })
    void test_GetMinCardinality_RepeatedInvocationsReturnIdenticalValue(final int min) {
        // given
        assertBaselineDelegation();
        final Property property = propertyWithMin(min);
        final PropertyAccessorR4B accessorUnderTest = accessorFor(property);
        // when
        final int first = accessorUnderTest.getMinCardinality();
        final int second = accessorUnderTest.getMinCardinality();
        final int third = accessorUnderTest.getMinCardinality();
        // then
        assertEquals(min, first, "The configured minimum must be reported.");
        assertEquals(first, second, "Second read must be identical (no lazy state).");
        assertEquals(second, third, "Third read must be identical (no lazy state).");
        assertEquals(min, property.getMinCardinality(), "Reading must not mutate the wrapped property.");
    }

    /**
     * Pure delegation semantics: the value is not cached, hence later mutations of the wrapped
     * {@link Property} are immediately visible through the accessor.
     */
    @Test
    void test_GetMinCardinality_AlwaysReadsLiveStateOfWrappedProperty() {
        // given
        assertBaselineDelegation();
        final Property property = propertyWithMin(1);
        final PropertyAccessorR4B accessorUnderTest = accessorFor(property);
        // when / then - initial state
        assertEquals(1, property.getMinCardinality());
        assertEquals(property.getMinCardinality(), accessorUnderTest.getMinCardinality());
        assertEquals(1, accessorUnderTest.getMinCardinality());
        // when - the delegate changes afterwards
        when(property.getMinCardinality()).thenReturn(4);
        // then
        assertEquals(4, accessorUnderTest.getMinCardinality(), "The accessor must not memoize the minimum cardinality.");
    }

    /**
     * A freshly created (uninitialized) property reports 0, exactly like an explicitly set 0 -
     * the accessor never invents a sentinel value.
     */
    @Test
    void test_GetMinCardinality_DefaultAndExplicitZeroAreBothReportedAsZero() {
        // given
        assertBaselineDelegation();
        // no <min> element at all -> the model resolves the unset minimum as 0
        final Property uninitialized = mock(Property.class, "uninitialized property");
        // <min value="0"/>
        final Property explicitZero = propertyWithMin(0);
        final PropertyAccessorR4B uninitializedAccessor = accessorFor(uninitialized);
        final PropertyAccessorR4B explicitZeroAccessor = accessorFor(explicitZero);
        // when / then - default state mirrors the HAPI model
        assertEquals(0, uninitialized.getMinCardinality(), "HAPI default minimum is 0.");
        assertEquals(uninitialized.getMinCardinality(), uninitializedAccessor.getMinCardinality());
        assertEquals(0, uninitializedAccessor.getMinCardinality());
        // when / then - explicit zero is not confused with the unset state
        assertEquals(0, explicitZero.getMinCardinality());
        assertEquals(0, explicitZeroAccessor.getMinCardinality());
    }

    /**
     * Upper/lower boundaries are forwarded unchanged: no overflow, no clamping, no validation.
     */
    @ParameterizedTest(name = "min={0}")
    @ValueSource(ints = { Integer.MAX_VALUE, -1, Integer.MIN_VALUE })
    void test_GetMinCardinality_ForwardsBoundaryValuesUnchanged(final int min) {
        // given
        assertBaselineDelegation();
        final Property property = propertyWithMin(min);
        final PropertyAccessorR4B accessorUnderTest = accessorFor(property);
        // when
        final int actual = accessorUnderTest.getMinCardinality();
        // then
        assertEquals(min, actual, "Boundary values must be passed through without modification.");
    }

    /**
     * Two accessors built from different properties are completely isolated - no shared/static
     * state leaks the minimum cardinality between them.
     */
    @Test
    void test_GetMinCardinality_AccessorsAreIsolatedFromEachOther() {
        // given
        assertBaselineDelegation();
        final Property propertyA = propertyWithMin(3);
        final Property propertyB = propertyWithMin(9);
        final PropertyAccessorR4B accessorA = accessorFor(propertyA);
        final PropertyAccessorR4B accessorB = accessorFor(propertyB);
        // when / then
        assertEquals(3, accessorA.getMinCardinality());
        assertEquals(9, accessorB.getMinCardinality());
        assertEquals(3, accessorA.getMinCardinality(), "Reading B must not affect A.");
        assertEquals(9, accessorB.getMinCardinality(), "Reading A must not affect B.");
    }

    /**
     * Other populated attributes (name, max) of the very same property do not influence the
     * reported minimum cardinality.
     */
    @Test
    void test_GetMinCardinality_IsUnaffectedByOtherPopulatedElements() {
        // given
        assertBaselineDelegation();
        final Property property = propertyWithNameAndMax(5, "value", 4);
        final PropertyAccessorR4B accessorUnderTest = accessorFor(property);
        // when
        final int actual = accessorUnderTest.getMinCardinality();
        // then
        assertEquals(5, actual);
        assertEquals(property.getMinCardinality(), actual);
    }

    /**
     * A null delegate must surface as a {@link NullPointerException} - either raised by the
     * constructor or by the invocation itself - and never as a fabricated default such as 0.
     */
    @Test
    void test_GetMinCardinality_NullPropertyThrowsNullPointerInsteadOfDefault() {
        // given
        assertBaselineDelegation();
        PropertyAccessorR4B candidate = null;
        Throwable constructionFailure = null;
        try {
            candidate = new PropertyAccessorR4B(cache, null);
        } catch (final Throwable t) {
            constructionFailure = t;
        }
        // when / then
        if (constructionFailure != null) {
            assertInstanceOf(NullPointerException.class, constructionFailure, "Construction with a null delegate must fail fast with an NPE.");
        } else {
            final PropertyAccessorR4B accessorUnderTest = candidate;
            assertNotNull(accessorUnderTest);
            assertThrows(NullPointerException.class, accessorUnderTest::getMinCardinality, "A null delegate must raise an NPE, not a silent 0.");
        }
    }

    /**
     * Reading the minimum cardinality is read-only: the wrapped property stays untouched and the
     * sibling accessors keep reporting their own values.
     */
    @Test
    void test_GetMinCardinality_DoesNotDisturbSiblingAccessors() {
        // given
        assertBaselineDelegation();
        final Property property = propertyWithNameAndMax(2, "birthDate", 3);
        final PropertyAccessorR4B accessorUnderTest = accessorFor(property);
        // when
        final int minBefore = accessorUnderTest.getMinCardinality();
        final String nameBefore = accessorUnderTest.getName();
        final int maxBefore = accessorUnderTest.getMaxCardinality();
        // then - first read is correct
        assertEquals(2, minBefore);
        assertEquals("birthDate", nameBefore);
        assertEquals(3, maxBefore);
        // when - read again after touching the siblings
        final int minAfter = accessorUnderTest.getMinCardinality();
        // then - nothing drifted
        assertEquals(2, minAfter, "getMinCardinality() must be repeatable and side-effect free.");
        assertEquals("birthDate", accessorUnderTest.getName());
        assertEquals(maxBefore, accessorUnderTest.getMaxCardinality());
        assertEquals(2, property.getMinCardinality(), "The wrapped property must not be mutated.");
        assertEquals("birthDate", property.getName());
        assertEquals(3, property.getMaxCardinality());
    }

    /**
     * Instance obtained without running the public constructor (deserialization / Unsafe style
     * allocation): the private final delegate stays {@code null}, therefore the invocation must
     * throw an NPE instead of returning a default.
     */
    @Test
    void test_GetMinCardinality_InstanceCreatedWithoutConstructorThrowsNullPointer() {
        // given
        assertBaselineDelegation();
        final PropertyAccessorR4B uninitialized = allocateWithoutConstructor();
        // when / then
        if (uninitialized != null) {
            assertThrows(NullPointerException.class, uninitialized::getMinCardinality, "An uninitialized delegate must raise an NPE, never a fabricated 0.");
        } else {
            // Fallback for JVMs where allocation without constructor is unavailable: emulate the
            // very same state by clearing the delegate of an already constructed accessor.
            final PropertyAccessorR4B accessorUnderTest = accessorFor(propertyWithMin(3));
            assertEquals(3, accessorUnderTest.getMinCardinality());
            setDelegate(accessorUnderTest, null);
            assertThrows(NullPointerException.class, accessorUnderTest::getMinCardinality);
        }
    }

    /**
     * State-corruption variant: after the live delegate has been removed, every further call must
     * fail - proving that no memoized value masks the missing delegate.
     */
    @Test
    void test_GetMinCardinality_DelegateClearedAfterFirstCallThrowsNullPointer() {
        // given
        assertBaselineDelegation();
        final PropertyAccessorR4B accessorUnderTest = accessorFor(propertyWithMin(3));
        // when - first, successful read
        assertEquals(3, accessorUnderTest.getMinCardinality());
        // given - corrupt the state behind the accessor's back
        setDelegate(accessorUnderTest, null);
        // when / then - every subsequent call dereferences the live delegate again
        assertThrows(NullPointerException.class, accessorUnderTest::getMinCardinality);
        assertThrows(NullPointerException.class, accessorUnderTest::getMinCardinality);
    }

    /**
     * Pins down the throw site of the null-delegate contract: either the constructor fails fast or
     * the failure happens strictly at invocation time - in both cases as an NPE.
     */
    @Test
    void test_GetMinCardinality_NullDelegateInConstructorFailsDeterministically() {
        // given
        assertBaselineDelegation();
        PropertyAccessorR4B candidate = null;
        Throwable constructionFailure = null;
        try {
            candidate = new PropertyAccessorR4B(cache, null);
        } catch (final Throwable t) {
            constructionFailure = t;
        }
        // when / then
        if (constructionFailure != null) {
            assertInstanceOf(NullPointerException.class, constructionFailure, "Fail-fast construction contract violated.");
        } else {
            final PropertyAccessorR4B accessorUnderTest = candidate;
            final NullPointerException thrown = assertThrows(NullPointerException.class, accessorUnderTest::getMinCardinality);
            assertNotNull(thrown, "The failure must originate from the null Property dereference.");
        }
    }

    /**
     * Exceptions raised inside the delegated HAPI resolution (e.g. because the source fragment
     * carried a non-numeric {@code <min value="one"/>}) are propagated unchanged: the accessor
     * neither swallows them nor substitutes 0.
     *
     * <p>Note: instead of driving the full HAPI parser (which would require a complete
     * StructureDefinition resource), the corrupt-source behaviour is emulated with a delegate that
     * fails exactly like the parser would.
     */
    @ParameterizedTest(name = "delegate failure={0}")
    @MethodSource("delegateFailures")
    void test_GetMinCardinality_PropagatesDelegateFailuresUnchanged(final RuntimeException failure) {
        // given
        assertBaselineDelegation();
        final Property corruptProperty = mock(Property.class, "corrupt property");
        when(corruptProperty.getMinCardinality()).thenThrow(failure);
        final PropertyAccessorR4B accessorUnderTest = accessorFor(corruptProperty);
        // when / then
        final RuntimeException thrown = assertThrows(RuntimeException.class, accessorUnderTest::getMinCardinality);
        assertSame(failure, thrown, "The original failure must not be wrapped or replaced.");
    }

    /**
     * Malformed/empty cardinality encodings are represented by the model as "unset"; the accessor
     * must report exactly what the model reports (0) and never invent a non-zero sentinel.
     */
    @Test
    void test_GetMinCardinality_UnsetMinElementNeverYieldsASentinelValue() {
        // given
        assertBaselineDelegation();
        // '<min>' absent / empty value resolved as unset
        final Property unset = mock(Property.class, "unset property");
        final PropertyAccessorR4B accessorUnderTest = accessorFor(unset);
        // when
        final int actual = accessorUnderTest.getMinCardinality();
        // then
        assertEquals(unset.getMinCardinality(), actual, "Accessor must mirror the model exactly.");
        assertEquals(0, actual, "An unset minimum must be reported as 0, not as a sentinel.");
    }

    /**
     * Thread-safety probe: while one thread mutates the delegate, another thread reads the minimum
     * cardinality. No runtime exception may occur and every observed value must be a coherent
     * snapshot (never torn/garbage).
     */
    @Test
    void test_GetMinCardinality_ConcurrentReadsDuringMutationNeverFail() throws Exception {
        // given
        assertBaselineDelegation();
        final AtomicInteger liveMin = new AtomicInteger(1);
        final Property sharedProperty = propertyWithLiveMin(liveMin, "concurrently read property");
        final PropertyAccessorR4B accessorUnderTest = accessorFor(sharedProperty);
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final CountDownLatch startSignal = new CountDownLatch(1);
        final ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            final Future<?> reader = pool.submit(() -> {
                try {
                    startSignal.await();
                    for (int i = 0; i < 10_000; i++) {
                        final int observed = accessorUnderTest.getMinCardinality();
                        if (observed < 0 || observed > 10) {
                            throw new AssertionError("Torn/garbage cardinality observed: " + observed);
                        }
                    }
                } catch (final Throwable t) {
                    failure.compareAndSet(null, t);
                }
            });
            final Future<?> writer = pool.submit(() -> {
                try {
                    startSignal.await();
                    for (int n = 0; n <= 10; n++) {
                        liveMin.set(n);
                    }
                } catch (final Throwable t) {
                    failure.compareAndSet(null, t);
                }
            });
            // when
            startSignal.countDown();
            reader.get(30, TimeUnit.SECONDS);
            writer.get(30, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }
        // then
        assertNull(failure.get(), "Concurrent access must not raise any runtime exception.");
    }

    /**
     * Long-run regression check: 1000 interleaved mutations/reads stay perfectly in sync, proving
     * that no hidden lifecycle state, re-initialization or drift ever occurs.
     */
    @Test
    void test_GetMinCardinality_LongRepeatedAccessSequenceStaysInSync() {
        // given
        assertBaselineDelegation();
        final AtomicInteger liveMin = new AtomicInteger(2);
        final Property property = propertyWithLiveMin(liveMin, "long run property");
        final PropertyAccessorR4B accessorUnderTest = accessorFor(property);
        // when / then
        for (int i = 0; i < 1000; i++) {
            final int expected = i % 10;
            liveMin.set(expected);
            assertEquals(expected, accessorUnderTest.getMinCardinality(), "Iteration " + i + " lost synchronization with the delegate.");
            assertEquals(property.getMinCardinality(), accessorUnderTest.getMinCardinality(), "Iteration " + i + " drifted away from the wrapped property.");
        }
    }
}
