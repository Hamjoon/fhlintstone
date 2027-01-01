import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UriType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getFixed_Test {

    /**
     * Mocked dependency (accessor cache / factory).
     */
//     private static IAccessorCache cache;

    /**
     * Mocked wrapped FHIR object.
     */
    private static ElementDefinition wrapped;

    /**
     * The instance which is under test.
     */
//     private ElementDefinitionAccessorR4 accessor;

    // ------------------------------------------------------------------
    private static final class assertThat {

        static <T> OptionalAssert<T> assertThat(final Optional<T> actual) {
            return new OptionalAssert<>(actual);
        }

        static final class OptionalAssert<T> {

            private final Optional<T> actual;

            OptionalAssert(final Optional<T> actual) {
                this.actual = actual;
            }

            @SuppressWarnings("unused")
            void isEmpty() {
                assertTrue(actual.isEmpty(), "Expected an empty Optional.");
            }

            @SuppressWarnings("unused")
            void contains(final T expected) {
                assertTrue(actual.isPresent(), "Expected a present Optional.");
                assertEquals(expected, actual.get());
            }
        }
    }

    static final class OptionalAssert<T> {

        private final Optional<T> actual;

        OptionalAssert(final Optional<T> actual) {
            this.actual = actual;
        }

        @SuppressWarnings("unused")
        void isEmpty() {
            assertTrue(actual.isEmpty(), "Expected an empty Optional.");
        }

        @SuppressWarnings("unused")
        void contains(final T expected) {
            assertTrue(actual.isPresent(), "Expected a present Optional.");
            assertEquals(expected, actual.get());
        }
    }

//     static final class OptionalAssert<T> {

        private final Optional<T> actual;

        OptionalAssert(final Optional<T> actual) {
            this.actual = actual;
        }

        @SuppressWarnings("unused")
        void isEmpty() {
            assertTrue(actual.isEmpty(), "Expected an empty Optional.");
        }

        @SuppressWarnings("unused")
        void contains(final T expected) {
            assertTrue(actual.isPresent(), "Expected a present Optional.");
            assertEquals(expected, actual.get());
        }

        @SuppressWarnings("unused")
        void contains(final T expected) {
            assertTrue(actual.isPresent(), "Expected a present Optional.");
            assertEquals(expected, actual.get());
        }
    }

//     static final class OptionalAssert<T> {

        private final Optional<T> actual;

        OptionalAssert(final Optional<T> actual) {
            this.actual = actual;
        }

        @SuppressWarnings("unused")
        void isEmpty() {
            assertTrue(actual.isEmpty(), "Expected an empty Optional.");
        }

        @SuppressWarnings("unused")
        void contains(final T expected) {
            assertTrue(actual.isPresent(), "Expected a present Optional.");
            assertEquals(expected, actual.get());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The mocked dependencies are created once for all test cases.
//         cache = mock(IAccessorCache.class);
        wrapped = mock(ElementDefinition.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh accessor instance is used for every single test case.
//         accessor = new ElementDefinitionAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the instance under test.
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Drop the shared mocks so that nothing leaks between test classes.
        cache = null;
        wrapped = null;
    }

    // ------------------------------------------------------------------
//     private void reinitMocks() {
//         cache = mock(IAccessorCache.class);
//         wrapped = mock(ElementDefinition.class);
//         accessor = new ElementDefinitionAccessorR4(cache, wrapped);
//     }

    /**
     * Supply of different fixed value flavours for the parameterised test above.
     */
    static Stream<Arguments> fixedValueTypeVariants() {
        return Stream.of(Arguments.of("fixedString", new StringType("Lorem ipsum")), Arguments.of("fixedUri", new UriType("http://example.com/fhir")), Arguments.of("fixedBoolean(true)", new BooleanType(true)), Arguments.of("fixedBoolean(false)", new BooleanType(false)));
    }

    /**
     * Supply of boundary fixed values for the parameterised test above.
     */
    static Stream<Arguments> presentFixedValueBoundaries() {
        return Stream.of(Arguments.of("empty string", new StringType("")), Arguments.of("whitespace only", new StringType(" ")), Arguments.of("very large value", new StringType("x".repeat(10000))), Arguments.of("special characters", new StringType("Ünïcödé \"quoted\" | pipe\nnewline\ttab")));
    }

    /**
     * Tiny assertion helper: {@code assertThat(optional).isEmpty()} /
     * {@code assertThat(optional).contains(expected)}.
     */
    static <T> ElementDefinitionAccessorR4_getFixed_Test.OptionalAssert<T> assertThat(final Optional<T> actual) {
        return new ElementDefinitionAccessorR4_getFixed_Test.OptionalAssert<>(actual);
    }

//     @Test
//     void test_GetFixed_WithoutValue() {
//         // given
//         reinitMocks();
//         when(wrapped.hasFixed()).thenReturn(false);
//         // when
//         final Optional<ITypeAccessor> result = accessor.getFixed();
//         // then
//         assertThat(result).isEmpty();
//         verify(wrapped).hasFixed();
//         verifyNoMoreInteractions(wrapped);
//         verifyNoInteractions(cache);
//     }

//     @Test
//     void test_GetFixed_WithValue() {
//         // given
//         reinitMocks();
//         final Type fixed = mock(Type.class);
//         when(wrapped.hasFixed()).thenReturn(true);
//         when(wrapped.getFixed()).thenReturn(fixed);
//         final ITypeAccessor wrappedValue = mock(ITypeAccessor.class);
//         when(cache.getAccessor(fixed, ITypeAccessor.class)).thenReturn(wrappedValue);
//         // when
//         final Optional<ITypeAccessor> result = accessor.getFixed();
//         // then
//         assertThat(result).contains(wrappedValue);
//         verify(wrapped).hasFixed();
//         verify(wrapped).getFixed();
//         verify(cache).getAccessor(same(fixed), eq(ITypeAccessor.class));
//         verifyNoMoreInteractions(wrapped);
//         verifyNoMoreInteractions(cache);
//     }

//     @Test
//     void test_GetFixed_WithValue_RealObject() {
//         // given
//         reinitMocks();
//         final Type fixed = new StringType("Lorem ipsum");
//         when(wrapped.hasFixed()).thenReturn(true);
//         when(wrapped.getFixed()).thenReturn(fixed);
//         final ITypeAccessor wrappedValue = mock(ITypeAccessor.class);
//         when(cache.getAccessor(fixed, ITypeAccessor.class)).thenReturn(wrappedValue);
//         // when
//         final Optional<ITypeAccessor> result = accessor.getFixed();
//         // then
//         assertTrue(result.isPresent());
//         assertSame(wrappedValue, result.get());
//     }

    /**
     * TRUE branch exercised with different FHIR fixed value variants
     * ({@code fixedString}, {@code fixedUri}, {@code fixedBoolean}, ...):
     * every variant satisfying {@code hasFixed()} is delegated identically
     * to the accessor cache using the very same object instance.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("fixedValueTypeVariants")
//     void test_GetFixed_DelegatesAnyFixedVariantToTheCache(final String label, final Type fixed) {
//         // given
//         reinitMocks();
//         final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
//         when(wrapped.hasFixed()).thenReturn(true);
//         when(wrapped.getFixed()).thenReturn(fixed);
//         when(cache.getAccessor(same(fixed), eq(ITypeAccessor.class))).thenReturn(cachedAccessor);
//         // when
//         final Optional<ITypeAccessor> result = accessor.getFixed();
//         // then
//         assertThat(result).contains(cachedAccessor);
//         verify(wrapped).hasFixed();
//         verify(wrapped).getFixed();
//         // identity check: the original instance (not a copy) is used as cache key
//         verify(cache).getAccessor(same(fixed), eq(ITypeAccessor.class));
//         verifyNoMoreInteractions(wrapped);
//         verifyNoMoreInteractions(cache);
//     }

    /**
     * Repeatability / idempotency of the TRUE branch: repeated invocations
     * always resolve through the cache (no internal memoisation) and never
     * mutate the state of the accessor.
     */
//     @Test
//     void test_GetFixed_RepeatedCallsAlwaysResolveThroughTheCache() {
//         // given
//         reinitMocks();
//         final Type fixed = new StringType("repeatable");
//         final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
//         when(wrapped.hasFixed()).thenReturn(true);
//         when(wrapped.getFixed()).thenReturn(fixed);
//         when(cache.getAccessor(same(fixed), eq(ITypeAccessor.class))).thenReturn(cachedAccessor);
//         // when
//         final Optional<ITypeAccessor> first = accessor.getFixed();
//         final Optional<ITypeAccessor> second = accessor.getFixed();
//         // then
//         assertEquals(first, second);
//         assertTrue(first.isPresent());
//         assertEquals(cachedAccessor, first.get());
//         assertSame(cachedAccessor, second.orElse(null));
//         verify(wrapped, times(2)).hasFixed();
//         verify(wrapped, times(2)).getFixed();
//         verify(cache, times(2)).getAccessor(same(fixed), eq(ITypeAccessor.class));
//         verifyNoMoreInteractions(wrapped);
//         verifyNoMoreInteractions(cache);
//     }

    /**
     * ELSE branch with unrelated attributes populated (path, min, max, short,
     * type) but without any fixed value: those fields must not turn
     * {@code hasFixed()} into {@code true}.
     */
//     @Test
//     void test_GetFixed_NoFixedValueButUnrelatedAttributesPopulated() {
//         // given - a real, unpopulated-with-respect-to-fixed[x] ElementDefinition
//         final ElementDefinition definition = new ElementDefinition().setPath("Patient.name").setMin(0).setMax("1").setShort("A patient name").addType(new ElementDefinition.TypeRefComponent().setCode("string"));
//         assertFalse(definition.hasFixed(), "Sanity check: no fixed[x] value has been set.");
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         final ElementDefinitionAccessorR4 localAccessor = new ElementDefinitionAccessorR4(localCache, definition);
//         // when
//         final Optional<ITypeAccessor> result = localAccessor.getFixed();
//         // then
//         assertThat(result).isEmpty();
//         verifyNoInteractions(localCache);
//     }

    /**
     * ELSE branch stability: repeated invocations keep returning an empty
     * Optional and never trigger a cache lookup.
     */
//     @Test
//     void test_GetFixed_WithoutValueIsStableAcrossRepeatedCalls() {
//         // given
//         reinitMocks();
//         when(wrapped.hasFixed()).thenReturn(false);
//         // when
//         final Optional<ITypeAccessor> first = accessor.getFixed();
//         final Optional<ITypeAccessor> second = accessor.getFixed();
//         // then
//         assertThat(first).isEmpty();
//         assertThat(second).isEmpty();
//         verify(wrapped, times(2)).hasFixed();
//         verifyNoMoreInteractions(wrapped);
//         verifyNoInteractions(cache);
//     }

    /**
     * Boundary case of the TRUE branch: the cache delivers {@code null}.
     * Because the implementation uses {@code Optional.of(..)} (and not
     * {@code Optional.ofNullable(..)}) a {@link NullPointerException} is thrown.
     */
//     @Test
//     void test_GetFixed_CacheReturnsNull_ThrowsNullPointerException() {
//         // given
//         reinitMocks();
//         final Type fixed = new StringType("abc");
//         when(wrapped.hasFixed()).thenReturn(true);
//         when(wrapped.getFixed()).thenReturn(fixed);
//         when(cache.getAccessor(same(fixed), eq(ITypeAccessor.class))).thenReturn(null);
//         // when / then
//         assertThrows(NullPointerException.class, () -> accessor.getFixed());
//         verify(cache).getAccessor(same(fixed), eq(ITypeAccessor.class));
//     }

    /**
     * TRUE branch with a cache-like stub resolving accessors from an
     * (identity based) registry: the method propagates the cached instance
     * completely unchanged (identity check).
     */
//     @Test
//     void test_GetFixed_ReturnsTheVeryInstanceRegisteredInTheCache() {
//         // given
//         reinitMocks();
//         final Type fixed = new UriType("http://example.com/fhir/Patient");
//         final ITypeAccessor registered = mock(ITypeAccessor.class);
//         final Map<Type, ITypeAccessor> registry = new IdentityHashMap<>();
//         registry.put(fixed, registered);
//         final IAccessorCache registryCache = mock(IAccessorCache.class);
//         when(registryCache.getAccessor(any(), eq(ITypeAccessor.class))).thenAnswer(invocation -> registry.get(invocation.getArgument(0)));
//         final ElementDefinition definition = mock(ElementDefinition.class);
//         when(definition.hasFixed()).thenReturn(true);
//         when(definition.getFixed()).thenReturn(fixed);
//         final ElementDefinitionAccessorR4 localAccessor = new ElementDefinitionAccessorR4(registryCache, definition);
//         // when
//         final Optional<ITypeAccessor> result = localAccessor.getFixed();
//         // then
//         assertTrue(result.isPresent());
//         assertSame(registered, result.get());
//         verify(definition).hasFixed();
//         verify(definition).getFixed();
//         verify(registryCache).getAccessor(same(fixed), eq(ITypeAccessor.class));
//         verifyNoMoreInteractions(definition);
//         verifyNoMoreInteractions(registryCache);
//     }

    /**
     * TRUE branch with boolean fixed values: both {@code fixedBoolean(true)}
     * and the falsy {@code fixedBoolean(false)} are treated as *present* and
     * forwarded to the cache (false is not mistaken for absence).
     */
//     @ParameterizedTest(name = "fixedBoolean({0})")
//     @ValueSource(booleans = { true, false })
//     void test_GetFixed_BooleanFixedValuesAreAlwaysPresent(final boolean value) {
//         // given
//         reinitMocks();
//         final BooleanType fixed = new BooleanType(value);
//         final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
//         when(wrapped.hasFixed()).thenReturn(true);
//         when(wrapped.getFixed()).thenReturn(fixed);
//         when(cache.getAccessor(same(fixed), eq(ITypeAccessor.class))).thenReturn(cachedAccessor);
//         // when
//         final Optional<ITypeAccessor> result = accessor.getFixed();
//         // then
//         assertThat(result).contains(cachedAccessor);
//         verify(cache).getAccessor(same(fixed), eq(ITypeAccessor.class));
//         verifyNoMoreInteractions(cache);
//     }

    /**
     * Boundaries of the TRUE branch: empty string, whitespace only, very large
     * content and special characters. In all cases {@code hasFixed()} is true
     * (the fixed object is non-null) so the value is handed to the cache
     * verbatim - no validation, trimming, truncation or copying occurs.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("presentFixedValueBoundaries")
//     void test_GetFixed_PresentFixedValueBoundaries(final String label, final Type fixed) {
//         // given
//         reinitMocks();
//         final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
//         when(wrapped.hasFixed()).thenReturn(true);
//         when(wrapped.getFixed()).thenReturn(fixed);
//         when(cache.getAccessor(same(fixed), eq(ITypeAccessor.class))).thenReturn(cachedAccessor);
//         // when
//         final Optional<ITypeAccessor> result = accessor.getFixed();
//         // then
//         assertThat(result).contains(cachedAccessor);
//         verify(wrapped).hasFixed();
//         verify(wrapped).getFixed();
//         // the original object reference reaches the cache untouched
//         verify(cache).getAccessor(same(fixed), eq(ITypeAccessor.class));
//         verifyNoMoreInteractions(wrapped);
//         verifyNoMoreInteractions(cache);
//     }
}