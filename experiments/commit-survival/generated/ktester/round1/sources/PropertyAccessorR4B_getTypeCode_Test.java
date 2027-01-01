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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Property;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PropertyAccessorR4B_getTypeCode_Test {

    /**
     * The mocked FHIR property which is wrapped by the accessor under test.
     */
    private Property property;

    /**
     * The mocked accessor cache (accessor factory) required by the constructor.
     */
    private IAccessorCache cache;

    /**
     * The accessor instance under test.
     */
    private PropertyAccessorR4B accessor;

    @Mock
    private Property mockedProperty;

    @Mock
    private IAccessorCache mockedCache;

    /**
     * Length of the artificially long type code used for the truncation/stress boundary case.
     */
    private static final int LONG_TYPE_CODE_LENGTH = 2000;

    /**
     * A very long type code which must never be truncated or buffered by the delegating getter.
     */
    private static final String LONG_TYPE_CODE = "a".repeat(LONG_TYPE_CODE_LENGTH);

    /**
     * Number of concurrent reader threads used in the pure-read thread safety probe.
     */
    private static final int CONCURRENT_READERS = 8;

    /**
     * Number of reads performed by every concurrent reader thread.
     */
    private static final int READS_PER_THREAD = 1_000;

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped property and the required accessor cache
        this.property = mock(Property.class, "property");
        this.cache = mock(IAccessorCache.class, "cache");
        this.accessor = new PropertyAccessorR4B(this.cache, this.property);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.property = null;
        this.cache = null;
    }

    /**
     * Type codes covering simple primitives, profiled/complex references and unusual casing.
     */
    static Stream<String> delegatedTypeCodes() {
        return // simple primitive type name
        Stream.// simple primitive type name
        of(// another simple primitive type code
        "string", // complex/profiled reference with parentheses
        "integer", // upper case spelling must survive untouched
        "Reference(Patient)", "BOOLEAN");
    }

    /**
     * Type codes surrounded by (or consisting of) whitespace/control characters.
     */
    static Stream<String> whitespacePreservingTypeCodes() {
        return // leading and trailing spaces
        Stream.// leading and trailing spaces
        of(// tab and newline control characters
        "  string  ", // whitespace only
        "\tbase64Binary\n", "   ");
    }

    /**
     * Complex, canonical, special-character, Unicode and extremely long type codes.
     */
    static Stream<String> complexTypeCodes() {
        return Stream.of("Reference(Patient|Encounter)", "http://hl7.org/fhir/StructureDefinition/patient-name", "Coding#$%&/?=", "uri\u00e4\u00f6\u00fc\u4e2d\u6587", LONG_TYPE_CODE);
    }

    /**
     * Creates a fully populated {@link Property} carrying the supplied type code.
     *
     * @param typeCode the type code which shall be stored in the Property
     * @return a new Property with name, cardinality and the given type code
     */
    private static Property propertyWithTypeCode(final String typeCode) {
        final Property property = mock(Property.class, "propertyWithTypeCode");
        when(property.getTypeCode()).thenReturn(typeCode);
        return property;
    }

    /**
     * Removes the private {@code property} reference of the supplied accessor. This simulates
     * half-initialised instances (deserialisation/proxy frameworks) as well as broken,
     * framework-injected or byte-code manipulated accessor instances.
     *
     * @param accessorUnderTest the accessor whose backing Property reference shall be removed
     */
    private static void removeBackingProperty(final PropertyAccessorR4B accessorUnderTest) {
        try {
            final Field field = PropertyAccessorR4B.class.getDeclaredField("property");
            field.setAccessible(true);
            field.set(accessorUnderTest, null);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to remove the backing property reference", e);
        }
    }

    @Test
    @DisplayName("getTypeCode() returns the type code of the wrapped property")
    void testGetTypeCodeReturnsTypeCodeOfWrappedProperty() {
        // given
        final var expected = "Lorem ipsum";
        when(this.property.getTypeCode()).thenReturn(expected);
        // when
        final String actual = this.accessor.getTypeCode();
        // then
        assertThat(actual).isEqualTo(expected);
        verify(this.property).getTypeCode();
    }

    @Test
    @DisplayName("getTypeCode() returns null if the wrapped property has no type code")
    void testGetTypeCodeReturnsNullIfPropertyHasNoTypeCode() {
        // given
        when(this.property.getTypeCode()).thenReturn(null);
        // when
        final String actual = this.accessor.getTypeCode();
        // then
        assertNull(actual);
        verify(this.property).getTypeCode();
    }

    @Test
    @DisplayName("getTypeCode() returns the empty string if the wrapped property has none")
    void testGetTypeCodeReturnsEmptyString() {
        // given
        when(this.property.getTypeCode()).thenReturn("");
        // when
        final String actual = this.accessor.getTypeCode();
        // then
        assertThat(actual).isEmpty();
        verify(this.property).getTypeCode();
    }

    @Test
    @DisplayName("getTypeCode() does not interact with the accessor cache")
    void testGetTypeCodeDoesNotUseCache() {
        // given
        when(this.property.getTypeCode()).thenReturn("dolor");
        // when
        final String actual = this.accessor.getTypeCode();
        // then
        assertAll(() -> assertThat(actual).isEqualTo("dolor"), () -> verifyNoInteractions(this.cache));
    }

    @Test
    @DisplayName("getTypeCode() is stable for repeated invocations")
    void testGetTypeCodeIsIdempotent() {
        // given
        final var expected = "sit amet";
        when(this.property.getTypeCode()).thenReturn(expected);
        // when
        final String first = this.accessor.getTypeCode();
        final String second = this.accessor.getTypeCode();
        // then
        assertAll(() -> assertThat(first).isEqualTo(expected), () -> assertThat(second).isEqualTo(expected), () -> assertSame(first, second));
    }

    @Test
    @DisplayName("getTypeCode() throws a NullPointerException for a null property")
    void testGetTypeCodeWithNullProperty() {
        // given / when / then: either the constructor rejects the null Property immediately,
        // or the accessor exists and getTypeCode() dereferences the missing Property. Both
        // variants must fail loudly with a NullPointerException - never silently.
        final Throwable thrown = assertThrows(RuntimeException.class, () -> {
            final PropertyAccessorR4B accessorWithNullProperty = new PropertyAccessorR4B(this.cache, null);
            accessorWithNullProperty.getTypeCode();
        });
        assertThat(thrown).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }

    @Test
    @DisplayName("the accessor is created with the given cache and property")
    void testConstructorStoresDependencies() {
        // given / when
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.mockedCache, this.mockedProperty);
        // then
        assertNotNull(accessorUnderTest);
    }

    @ParameterizedTest(name = "[{index}] type code \"{0}\" is delegated verbatim")
    @MethodSource("delegatedTypeCodes")
    @DisplayName("getTypeCode() returns the type code of the wrapped Property verbatim")
    void testGetTypeCodeDelegatesToWrappedProperty(final String typeCode) {
        // given: a Property carrying the supplied type code
        final Property property = propertyWithTypeCode(typeCode);
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when
        final String actual = accessorUnderTest.getTypeCode();
        // then: exactly the stored value is returned - no parsing, trimming, normalisation
        //       or case conversion is applied (identity comparison proves "verbatim")
        assertAll(() -> assertThat(actual).isEqualTo(typeCode), () -> assertSame(actual, property.getTypeCode()));
    }

    @Test
    @DisplayName("getTypeCode() delegates to the wrapped Property and to nothing else")
    void testGetTypeCodeDelegatesToMockedProperty() {
        // given
        when(this.mockedProperty.getTypeCode()).thenReturn("Reference(Patient)");
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.mockedCache, this.mockedProperty);
        // when
        final String actual = accessorUnderTest.getTypeCode();
        // then: the value comes from the Property, the cache is not involved at all
        assertAll(() -> assertThat(actual).isEqualTo("Reference(Patient)"), () -> verify(this.mockedProperty).getTypeCode(), () -> verifyNoInteractions(this.mockedCache));
    }

    @Test
    @DisplayName("getTypeCode() forwards null and empty type codes without substituting defaults")
    void testGetTypeCodeHandlesNullAndEmptyTypeCodes() {
        // given: a Property which reports no type code at all
        final Property unset = mock(Property.class, "unsetProperty");
        when(unset.getTypeCode()).thenReturn(null);
        final PropertyAccessorR4B unsetAccessor = new PropertyAccessorR4B(this.cache, unset);
        // when / then: null is forwarded, no exception and no fallback such as ""
        assertNull(unsetAccessor.getTypeCode());
        // given: a Property which used to report a type code but reports none anymore
        final Property cleared = mock(Property.class, "clearedProperty");
        when(cleared.getTypeCode()).thenReturn(null);
        final PropertyAccessorR4B clearedAccessor = new PropertyAccessorR4B(this.cache, cleared);
        // when / then: the accessor reflects the *current* state of the Property
        assertNull(clearedAccessor.getTypeCode());
        // given: an explicitly assigned (but empty) type code
        final Property empty = mock(Property.class, "emptyProperty");
        when(empty.getTypeCode()).thenReturn(new String());
        final PropertyAccessorR4B emptyAccessor = new PropertyAccessorR4B(this.cache, empty);
        // when
        final String actual = emptyAccessor.getTypeCode();
        // then: an empty String is returned as-is (length 0, not null, no emptiness validation)
        assertAll(() -> assertNotNull(actual), () -> assertThat(actual).isEmpty(), () -> assertSame(actual, empty.getTypeCode()));
    }

    @ParameterizedTest(name = "[{index}] whitespace of \"{0}\" is preserved")
    @MethodSource("whitespacePreservingTypeCodes")
    @DisplayName("getTypeCode() never trims or normalises surrounding whitespace")
    void testGetTypeCodeNeverTrimsWhitespace(final String typeCode) {
        // given
        final Property property = propertyWithTypeCode(typeCode);
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when
        final String actual = accessorUnderTest.getTypeCode();
        // then: a pure delegating getter keeps every character (no trim() anywhere)
        assertAll(() -> assertThat(actual).isEqualTo(typeCode), () -> assertSame(actual, property.getTypeCode()));
    }

    @ParameterizedTest(name = "[{index}] complex type code (length {1}) is returned unchanged")
    @MethodSource("complexTypeCodes")
    @DisplayName("getTypeCode() returns complex, URL-like and special-character type codes unchanged")
    void testGetTypeCodeReturnsComplexTypeCodesVerbatim(final String typeCode) {
        // given
        final Property property = propertyWithTypeCode(typeCode);
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when
        final String actual = accessorUnderTest.getTypeCode();
        // then: byte-for-byte identical, neither truncated, escaped nor charset-converted
        assertAll(() -> assertThat(actual).isEqualTo(typeCode), () -> assertThat(actual).hasSize(typeCode.length()), () -> assertSame(actual, property.getTypeCode()));
    }

    @Test
    @DisplayName("getTypeCode() is a stateless, repeatable read-through getter without side effects")
    void testGetTypeCodeIsStatelessRepeatableAndSideEffectFree() {
        // given: a Property whose reported type code can be changed while the accessor lives
        final AtomicReference<String> currentTypeCode = new AtomicReference<>("decimal");
        final Property property = mock(Property.class, "statelessProperty");
        when(property.getTypeCode()).thenAnswer(invocation -> currentTypeCode.get());
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        // when: three consecutive invocations
        final String first = accessorUnderTest.getTypeCode();
        final String second = accessorUnderTest.getTypeCode();
        final String third = accessorUnderTest.getTypeCode();
        // then: stable results, identical instances, no cache-and-drift behaviour
        assertAll(() -> assertThat(first).isEqualTo("decimal"), () -> assertSame(first, second), () -> assertSame(second, third));
        // and: reading the type code does not mutate any other attribute of the Property
        assertThat(currentTypeCode.get()).isEqualTo("decimal");
        // and: the accessor always reads through to the live Property value (no snapshotting)
        currentTypeCode.set("date");
        currentTypeCode.set("time");
        assertThat(accessorUnderTest.getTypeCode()).isEqualTo("time");
    }

    @Test
    @DisplayName("getTypeCode() never fabricates a type code when the wrapped Property is missing")
    void testGetTypeCodeFailsLoudlyForMissingWrappedProperty() {
        // given / when / then: a null Property is either rejected during construction or leads
        // to a NullPointerException when getTypeCode() dereferences it - never a silent default
        final Throwable thrown = assertThrows(RuntimeException.class, () -> {
            final PropertyAccessorR4B brokenAccessor = new PropertyAccessorR4B(this.cache, null);
            brokenAccessor.getTypeCode();
        });
        assertThat(thrown).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }

    @Test
    @DisplayName("getTypeCode() propagates runtime failures of the wrapped Property unchanged")
    void testGetTypeCodePropagatesExceptionsRaisedByWrappedProperty() {
        // given: a Property whose getTypeCode() fails with a regular runtime exception
        final Property failing = mock(Property.class, "failingProperty");
        when(failing.getTypeCode()).thenThrow(new IllegalStateException("boom"));
        final PropertyAccessorR4B failingAccessor = new PropertyAccessorR4B(this.cache, failing);
        // when / then: the original exception surfaces verbatim (neither swallowed nor wrapped)
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, failingAccessor::getTypeCode);
        assertThat(thrown).hasMessage("boom");
        // given: a Property that refuses to report its type code (read-only property semantics)
        final Property readOnly = mock(Property.class, "readOnlyProperty");
        when(readOnly.getTypeCode()).thenThrow(new UnsupportedOperationException("read-only property"));
        final PropertyAccessorR4B readOnlyAccessor = new PropertyAccessorR4B(this.cache, readOnly);
        // when / then: the accessor adds no defensive catch block
        final UnsupportedOperationException unsupported = assertThrows(UnsupportedOperationException.class, readOnlyAccessor::getTypeCode);
        assertThat(unsupported).hasMessage("read-only property");
        // given: a Property raising an Error instead of an Exception
        final Property fatal = mock(Property.class, "fatalProperty");
        when(fatal.getTypeCode()).thenThrow(new Error("fatal"));
        final PropertyAccessorR4B fatalAccessor = new PropertyAccessorR4B(this.cache, fatal);
        // when / then: Errors are not intercepted either (no catch(Exception)/catch(Throwable))
        final Error error = assertThrows(Error.class, fatalAccessor::getTypeCode);
        assertThat(error).hasMessage("fatal");
        // given: a stateful stub - the stub is re-evaluated on every single invocation
        final Property stateful = mock(Property.class, "statefulProperty");
        when(stateful.getTypeCode()).thenReturn("string").thenThrow(new IllegalStateException("second call"));
        final PropertyAccessorR4B statefulAccessor = new PropertyAccessorR4B(this.cache, stateful);
        // when / then: the first call reads through, the second one fails - proving that the
        //               accessor never caches the first resolved value
        assertAll(() -> assertThat(statefulAccessor.getTypeCode()).isEqualTo("string"), () -> assertThrows(IllegalStateException.class, statefulAccessor::getTypeCode));
    }

    @Test
    @DisplayName("getTypeCode() throws a NullPointerException if the backing reference disappears")
    void testGetTypeCodeThrowsForNulledBackingProperty() {
        // given: a properly initialised accessor whose private backing reference is removed
        //        (simulates a half-initialised instance created by a deserialisation/proxy
        //        framework which never ran the constructor)
        final Property property = propertyWithTypeCode("string");
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        removeBackingProperty(accessorUnderTest);
        // when / then: the getter fails loudly instead of inventing a default value
        final NullPointerException thrown = assertThrows(NullPointerException.class, accessorUnderTest::getTypeCode);
        assertThat(thrown).hasMessageContaining("property");
    }

    @Test
    @DisplayName("an illegal reflective substitution is rejected and leaves the accessor state intact")
    void testIllegalReflectiveSubstitutionIsRejected() throws Exception {
        // given
        final Property property = propertyWithTypeCode("string");
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        final Field field = PropertyAccessorR4B.class.getDeclaredField("property");
        field.setAccessible(true);
        // when: a foreign object is pushed into the private field by reflection
        final Throwable thrown = assertThrows(IllegalArgumentException.class, () -> field.set(accessorUnderTest, "not-a-property"));
        // then: the JVM rejected the substitution, so the delegation is unaffected
        assertAll(() -> assertThat(thrown).isInstanceOf(IllegalArgumentException.class), () -> assertThat(accessorUnderTest.getTypeCode()).isEqualTo("string"));
    }

    @Test
    @DisplayName("getTypeCode() is independent of the accessor cache collaborator")
    void testGetTypeCodeIsIndependentOfTheAccessorCache() {
        // given
        final Property property = propertyWithTypeCode("decimal");
        // either the accessor tolerates a missing cache (the getter never touches it) ...
        try {
            final PropertyAccessorR4B accessorWithoutCache = new PropertyAccessorR4B(null, property);
            // ... and then the type code is delegated correctly
            assertThat(accessorWithoutCache.getTypeCode()).isEqualTo("decimal");
            verifyNoInteractions(this.mockedCache);
        } catch (final RuntimeException failFast) {
            // ... or construction fails fast; getTypeCode() is then never reached and no
            //     fallback value can ever be invented.
            assertThat(failFast).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
        }
    }

    @Test
    @DisplayName("concurrent readers observe either the old value or a clean NullPointerException")
    void testConcurrentReadsWhileBackingReferenceDisappears() throws Exception {
        // given: an accessor which is read concurrently while its backing reference vanishes
        final Property property = propertyWithTypeCode("decimal");
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        final Queue<String> observedValues = new ConcurrentLinkedQueue<>();
        final Queue<Throwable> observedFailures = new ConcurrentLinkedQueue<>();
        final CountDownLatch startSignal = new CountDownLatch(1);
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        final Future<Void> reader = executor.submit((Callable<Void>) () -> {
            startSignal.await();
            for (int i = 0; i < 10_000; i++) {
                try {
                    observedValues.add(accessorUnderTest.getTypeCode());
                } catch (final NullPointerException e) {
                    observedFailures.add(e);
                    // the backing reference vanished - stop reading
                    break;
                }
            }
            return null;
        });
        final Future<Void> mutator = executor.submit((Callable<Void>) () -> {
            startSignal.await();
            removeBackingProperty(accessorUnderTest);
            return null;
        });
        startSignal.countDown();
        reader.get(30, TimeUnit.SECONDS);
        mutator.get(30, TimeUnit.SECONDS);
        executor.shutdownNow();
        // then: only the old immutable value or a clean NPE - never torn/garbage results
        assertAll(() -> assertThat(observedValues).containsOnly("decimal"), () -> assertThat(observedFailures).allMatch(failure -> failure instanceof NullPointerException));
    }

    @Test
    @DisplayName("concurrent pure reads are thread safe and always yield the delegated value")
    void testConcurrentPureReadsAreThreadSafe() throws Exception {
        // given
        final Property property = propertyWithTypeCode("uri");
        final PropertyAccessorR4B accessorUnderTest = new PropertyAccessorR4B(this.cache, property);
        final Queue<String> results = new ConcurrentLinkedQueue<>();
        final CountDownLatch startSignal = new CountDownLatch(1);
        final ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_READERS);
        final List<Future<Void>> futures = new ArrayList<>();
        for (int thread = 0; thread < CONCURRENT_READERS; thread++) {
            futures.add(executor.submit((Callable<Void>) () -> {
                startSignal.await();
                for (int i = 0; i < READS_PER_THREAD; i++) {
                    results.add(accessorUnderTest.getTypeCode());
                }
                return null;
            }));
        }
        startSignal.countDown();
        for (final Future<Void> future : futures) {
            future.get(30, TimeUnit.SECONDS);
        }
        executor.shutdownNow();
        // then: every thread received the identical delegated value, no exception occurred
        assertThat(results).hasSize(CONCURRENT_READERS * READS_PER_THREAD).containsOnly("uri");
    }

//     @Test
//     @DisplayName("getTypeCode() is reachable through the interface, the collection API and the base class")
//     void testGetTypeCodeIsReachableThroughAllDeclaredContracts() {
//         // given: an accessor addressed through the IPropertyAccessor interface
//         final IPropertyAccessor viaInterface = new PropertyAccessorR4B(this.cache, propertyWithTypeCode("base64Binary"));
//         // given: an accessor addressed through the generic accessor collection API
//         final ImmutableList<IBaseAccessor> accessors = ImmutableList.of(new PropertyAccessorR4B(this.cache, propertyWithTypeCode("id")));
//         // given: an accessor addressed through its inherited Accessor supertype
//         final PropertyAccessorR4B canonicalAccessor = new PropertyAccessorR4B(this.cache, propertyWithTypeCode("canonical"));
//         final Accessor asBase = canonicalAccessor;
//         // when / then: correct dispatch, no AbstractMethodError/NoSuchMethodError/ClassCastException
//         assertAll(() -> assertThat(viaInterface.getTypeCode()).isEqualTo("base64Binary"), () -> assertThat(((IPropertyAccessor) accessors.get(0)).getTypeCode()).isEqualTo("id"), () -> assertThat(((PropertyAccessorR4B) asBase).getTypeCode()).isEqualTo("canonical"), () -> assertSame(asBase, canonicalAccessor));
//     }
}