package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.Coding;
import org.hl7.fhir.r4b.model.DecimalType;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.UriType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.hl7.fhir.r4b.model.DataType;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4B_getFixed_Test {

    /**
     * Mock of the accessor cache (also acting as accessor factory).
     */
    private IAccessorCache cache;

    /**
     * Mock of the wrapped FHIR R4B element definition.
     */
    private ElementDefinition elementDefinition;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR4B accessor;

    /**
     * Marker interface used to simulate a cache result which is <em>not</em> an {@link ITypeAccessor}.
     */
    private interface IBindingOnlyAccessor {
    }

    /**
     * Deliberately unrelated implementation of {@link IBindingOnlyAccessor} (no {@link ITypeAccessor}
     * supertype) used for the polymorphic boundary tests.
     */
    private static final class BindingOnlyAccessor implements IBindingOnlyAccessor {
    }

    /**
     * Custom runtime exception used to prove that cache failures are re-thrown with identity and
     * cause chain intact (i.e. never wrapped/translated by the accessor).
     */
    private static final class AccessorResolutionException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        AccessorResolutionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        cache = mock(IAccessorCache.class);
        elementDefinition = mock(ElementDefinition.class);
        accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        elementDefinition = null;
        cache = null;
    }

    /**
     * Prepares the "has fixed value" (true) branch of the wrapped {@link ElementDefinition}:
     * {@code hasFixed() == true}, {@code getFixed()} returns {@code fixedValue} and the cache hands
     * out {@code cachedAccessor} for exactly that value.
     */
//     private void givenFixedValue(final Type fixedValue, final ITypeAccessor cachedAccessor) {
//         when(elementDefinition.hasFixed()).thenReturn(true);
//         when(elementDefinition.getFixed()).thenReturn(fixedValue);
//         when(cache.getAccessor(fixedValue, ITypeAccessor.class)).thenReturn(cachedAccessor);
//     }

    /**
     * Detaches the injected {@link IAccessorCache} reference from the object under test using
     * reflection (scans the whole class hierarchy for a non static, writable cache field).
     *
     * @return {@code true} if such a field existed and could be set to {@code null}
     */
    private static boolean detachInjectedCache(final Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (!IAccessorCache.class.isAssignableFrom(field.getType()) || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(target, null);
                    return true;
                } catch (RuntimeException | ReflectiveOperationException ignored) {
                    return false;
                }
            }
        }
        return false;
    }

    /**
     * Provides one representative instance per interesting fixed[x] flavour.
     */
    static Stream<Arguments> fixedValueFlavours() {
        return Stream.of(Arguments.of("fixedString", new StringType("urn:oid:1.2.3")), Arguments.of("fixedUri", new UriType("http://example.com/fhir/StructureDefinition/x")), Arguments.of("fixedBoolean(FALSE)", new BooleanType(Boolean.FALSE)), Arguments.of("fixedInteger(0)", new IntegerType(0)), Arguments.of("fixedCoding", new Coding("http://snomed.info/sct", "12345", null)), Arguments.of("fixedDecimal(-0.00)", new DecimalType("-0.00")));
    }

    @Test
    @DisplayName("getFixed() returns an empty Optional if the wrapped ElementDefinition has no fixed value")
    void testGetFixedWithoutFixedValue() {
        // given
        when(elementDefinition.hasFixed()).thenReturn(false);
        // when
        final var result = accessor.getFixed();
        // then
        assertThat(result).isEmpty();
        assertThat(result).isEqualTo(java.util.Optional.empty());
        verify(cache, never()).getAccessor(any(), any());
    }

    @Test
    @DisplayName("getFixed() returns the cached ITypeAccessor if the wrapped ElementDefinition has a fixed value")
    void testGetFixedWithFixedValue() {
        // given
        final DataType fixedValue = mock(DataType.class);
        final ITypeAccessor expected = mock(ITypeAccessor.class);
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        when(cache.getAccessor(fixedValue, ITypeAccessor.class)).thenReturn(expected);
        // when
        final var result = accessor.getFixed();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(expected);
        verify(elementDefinition).hasFixed();
        verify(elementDefinition).getFixed();
        verify(cache).getAccessor(fixedValue, ITypeAccessor.class);
    }

    @Test
    @DisplayName("getFixed() passes the very fixed value provided by the wrapped ElementDefinition to the cache")
    void testGetFixedUsesFixedValueOfWrappedElement() {
        // given
        final DataType fixedValue = mock(DataType.class);
        final ITypeAccessor expected = mock(ITypeAccessor.class);
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        when(cache.getAccessor(fixedValue, ITypeAccessor.class)).thenReturn(expected);
        // when
        accessor.getFixed();
        // then
        verify(elementDefinition).hasFixed();
        verify(elementDefinition).getFixed();
        verify(cache).getAccessor(fixedValue, ITypeAccessor.class);
    }

    @Test
    @DisplayName("true branch: the present Optional wraps the exact accessor instance delivered by the cache (identity)")
    void testGetFixedReturnsPresentOptionalHoldingExactCachedInstance() {
        // given
        final DataType fixedValue = new StringType("abc");
        final ITypeAccessor cached = mock(ITypeAccessor.class);
        givenFixedValue(fixedValue, cached);
        // when
        final Optional<ITypeAccessor> result = accessor.getFixed();
        // then - the cached accessor is unwrapped into Optional.of(...) without copying/wrapping
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(cached);
    }

    @Test
    @DisplayName("true branch: the cache is queried exactly once with the fixed element and the ITypeAccessor token")
    void testGetFixedQueriesCacheExactlyOnceWithFixedElementAndTypeToken() {
        // given
        final DataType fixedValue = new StringType("abc");
        final ITypeAccessor cached = mock(ITypeAccessor.class);
        givenFixedValue(fixedValue, cached);
        // when
        final Optional<ITypeAccessor> result = accessor.getFixed();
        // then - exactly one lookup, using the very fixed element instance and the type token
        assertThat(result).contains(cached);
        verify(cache, times(1)).getAccessor(fixedValue, ITypeAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("true branch: a null cache result makes getFixed() fail fast with a NullPointerException")
    void testGetFixedThrowsNullPointerExceptionWhenCacheResolvesToNull() {
        // given - the fixed value is present, but the cache cannot resolve an accessor for it
        final DataType fixedValue = new StringType("abc");
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        doReturn(null).when(cache).getAccessor(fixedValue, ITypeAccessor.class);
        // when / then - Optional.of(null) rejects the null accessor (no silent Optional.empty())
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("true branch: repeated invocations are idempotent and do not mutate the wrapped ElementDefinition")
    void testGetFixedIsRepeatableAndDoesNotMutateTheWrappedElementDefinition() {
        // given
        final DataType fixedValue = new StringType("abc");
        final ITypeAccessor cached = mock(ITypeAccessor.class);
        givenFixedValue(fixedValue, cached);
        // when
        final Optional<ITypeAccessor> first = accessor.getFixed();
        final Optional<ITypeAccessor> second = accessor.getFixed();
        // then - identical results, the fixed value is neither consumed nor cleared
        assertThat(first).contains(cached);
        assertThat(second).contains(cached);
        assertThat(first.get()).isSameAs(second.get());
        verify(elementDefinition, times(2)).hasFixed();
        verify(elementDefinition, times(2)).getFixed();
        verify(cache, times(2)).getAccessor(fixedValue, ITypeAccessor.class);
    }

    @Test
    @DisplayName("false branch: a fresh ElementDefinition without fixed[x] yields an empty Optional")
    void testGetFixedReturnsEmptyOptionalForElementDefinitionWithoutFixedValue() {
        // given
        when(elementDefinition.hasFixed()).thenReturn(false);
        // when
        final Optional<ITypeAccessor> result = accessor.getFixed();
        // then
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("false branch: the accessor cache is never touched when hasFixed() is false")
    void testGetFixedNeverTouchesTheCacheWhenNoFixedValueIsPresent() {
        // given
        when(elementDefinition.hasFixed()).thenReturn(false);
        // when
        accessor.getFixed();
        // then - short circuit: no cache lookup at all
        verify(cache, never()).getAccessor(any(), any());
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("false branch: unrelated properties (path/short) do not change the empty result")
    void testGetFixedIsEmptyEvenThoughOtherPropertiesArePopulated() {
        // given - a real ElementDefinition carrying unrelated information but no fixed[x]
        final ElementDefinition definition = new ElementDefinition();
        definition.setPath("Patient.name");
        definition.setShort("A name");
        final ElementDefinitionAccessorR4B accessorWithoutFixed = new ElementDefinitionAccessorR4B(cache, definition);
        // when
        final Optional<ITypeAccessor> result = accessorWithoutFixed.getFixed();
        // then - only the presence of fixed[x] drives the decision
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("false branch: clearing a previously set fixed value switches the result from present to empty")
    void testGetFixedSwitchesFromPresentToEmptyWhenFixedValueIsCleared() {
        // given - hasFixed() reports true for the first and false for the second evaluation
        final DataType fixedValue = new StringType("abc");
        final ITypeAccessor cached = mock(ITypeAccessor.class);
        when(elementDefinition.hasFixed()).thenReturn(true, false);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        when(cache.getAccessor(fixedValue, ITypeAccessor.class)).thenReturn(cached);
        // when / then - present first, empty afterwards
        assertThat(accessor.getFixed()).contains(cached);
        assertThat(accessor.getFixed()).isEmpty();
        // the cache was only consulted while the fixed value existed
        verify(cache, times(1)).getAccessor(fixedValue, ITypeAccessor.class);
    }

    @Test
    @DisplayName("an accessor without an ElementDefinition fails fast with a NullPointerException")
    void testGetFixedWithNullElementDefinitionFailsFast() {
        // given / when / then - dereferencing this.elementDefinition.hasFixed() cannot succeed
        assertThatThrownBy(() -> new ElementDefinitionAccessorR4B(cache, null).getFixed()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("contract: getFixed() never returns a null Optional (present fixed value)")
    void testGetFixedNeverReturnsNullOptionalForPresentFixedValue() {
        // given
        final DataType fixedValue = new StringType("abc");
        givenFixedValue(fixedValue, mock(ITypeAccessor.class));
        // when
        final Optional<ITypeAccessor> result = accessor.getFixed();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("contract: getFixed() never returns a null Optional (absent fixed value)")
    void testGetFixedNeverReturnsNullOptionalForAbsentFixedValue() {
        // given
        when(elementDefinition.hasFixed()).thenReturn(false);
        // when
        final Optional<ITypeAccessor> result = accessor.getFixed();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("type safety: the Optional carries the untouched ITypeAccessor implementation from the cache")
    void testGetFixedDeliversTheUntouchedCachedITypeAccessorImplementation() {
        // given
        final DataType fixedValue = new StringType("abc");
        final ITypeAccessor cached = mock(ITypeAccessor.class);
        givenFixedValue(fixedValue, cached);
        // when
        final Class<?> deliveredType = accessor.getFixed().map(ITypeAccessor::getClass).orElseThrow();
        // then - no casting/conversion applied, polymorphic behaviour is preserved
        assertThat(ITypeAccessor.class).isAssignableFrom(deliveredType);
        assertThat(deliveredType).isSameAs(cached.getClass());
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("fixedValueFlavours")
//     @DisplayName("true branch: every fixed[x] flavour is forwarded unchanged to the accessor cache")
//     void testGetFixedForVariousFixedValueTypes(final String flavour, final Type fixedValue) {
//         // given
//         final ITypeAccessor cached = mock(ITypeAccessor.class);
//         givenFixedValue(fixedValue, cached);
//         // when
//         final Optional<ITypeAccessor> result = accessor.getFixed();
//         // then - present Optional built from a lookup of the identical fixed element instance
//         assertThat(result).isPresent();
//         assertThat(result.get()).isSameAs(cached);
//         verify(cache, times(1)).getAccessor(eq(fixedValue), eq(ITypeAccessor.class));
//     }

    @Test
    @DisplayName("presence semantics: falsy fixed values (false / 0) still produce a present Optional")
    void testGetFixedTreatsFalsyFixedValuesAsPresent() {
        // given - Boolean.FALSE and the integer 0 are "set", therefore hasFixed() is true
        final DataType falsyBoolean = new BooleanType(Boolean.FALSE);
        final DataType zeroInteger = new IntegerType(0);
        final ITypeAccessor booleanAccessor = mock(ITypeAccessor.class);
        final ITypeAccessor integerAccessor = mock(ITypeAccessor.class);
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(falsyBoolean, zeroInteger);
        when(cache.getAccessor(falsyBoolean, ITypeAccessor.class)).thenReturn(booleanAccessor);
        when(cache.getAccessor(zeroInteger, ITypeAccessor.class)).thenReturn(integerAccessor);
        // when / then - presence is driven by HAPI's isPresent(), not by truthiness
        assertThat(accessor.getFixed()).contains(booleanAccessor);
        assertThat(accessor.getFixed()).contains(integerAccessor);
    }

    @Test
    @DisplayName("an IllegalArgumentException raised by the cache bubbles up unchanged")
    void testGetFixedPropagatesIllegalArgumentExceptionFromCache() {
        // given
        final DataType fixedValue = new StringType("abc");
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        doThrow(new IllegalArgumentException("unknown model")).when(cache).getAccessor(any(), eq(ITypeAccessor.class));
        // when / then
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(IllegalArgumentException.class).hasMessage("unknown model");
        verify(cache).getAccessor(fixedValue, ITypeAccessor.class);
    }

    @Test
    @DisplayName("an IllegalStateException raised by the cache is never degraded into Optional.empty()")
    void testGetFixedPropagatesIllegalStateExceptionFromCache() {
        // given
        final DataType fixedValue = new IntegerType(7);
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        doThrow(new IllegalStateException("accessor cache not initialised")).when(cache).getAccessor(any(), eq(ITypeAccessor.class));
        // when / then
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(IllegalStateException.class).hasMessage("accessor cache not initialised");
    }

    @Test
    @DisplayName("the very exception instance (including its cause chain) is re-thrown")
    void testGetFixedRethrowsTheVeryExceptionInstanceIncludingItsCause() {
        // given
        final DataType fixedValue = new Coding("http://snomed.info/sct", "12345", null);
        final AccessorResolutionException boom = new AccessorResolutionException("reference cycle", new IllegalStateException("root cause"));
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        doThrow(boom).when(cache).getAccessor(any(), eq(ITypeAccessor.class));
        // when / then - identity and cause are preserved, nothing is translated
        assertThatThrownBy(() -> accessor.getFixed()).isSameAs(boom).isInstanceOf(AccessorResolutionException.class).hasCauseInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("JVM level Errors raised by the cache are not swallowed")
    void testGetFixedPropagatesAssertionErrorFromCache() {
        // given
        final DataType fixedValue = new BooleanType(Boolean.TRUE);
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        doThrow(new AssertionError("cache invariant violated")).when(cache).getAccessor(any(), eq(ITypeAccessor.class));
        // when / then - no over-broad "catch (Exception)" logic exists
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(AssertionError.class).hasMessage("cache invariant violated");
    }

    @Test
    @DisplayName("getFixed() performs no memoisation: a later cache failure becomes visible on the next call")
    void testGetFixedDoesNotMemoiseItsResultSoALaterCacheFailureBecomesVisible() {
        // given - first lookup succeeds, the very next one explodes
        final DataType fixedValue = new UriType("http://example.com/x");
        final ITypeAccessor cached = mock(ITypeAccessor.class);
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        when(cache.getAccessor(fixedValue, ITypeAccessor.class)).thenReturn(cached).thenThrow(new RuntimeException("boom"));
        // when / then
        assertThat(accessor.getFixed()).contains(cached);
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(RuntimeException.class).hasMessage("boom");
        verify(cache, times(2)).getAccessor(fixedValue, ITypeAccessor.class);
    }

    @Test
    @DisplayName("cache failures are isolated per fixed element: unrelated lookups stay unaffected")
    void testGetFixedIsolatesCacheFailuresPerFixedElement() {
        // given
        final DataType failingFixed = new StringType("bad");
        final DataType workingFixed = new StringType("good");
        final ITypeAccessor workingAccessor = mock(ITypeAccessor.class);
        final ElementDefinition failingDefinition = mock(ElementDefinition.class);
        when(failingDefinition.hasFixed()).thenReturn(true);
        when(failingDefinition.getFixed()).thenReturn(failingFixed);
        final ElementDefinition workingDefinition = mock(ElementDefinition.class);
        when(workingDefinition.hasFixed()).thenReturn(true);
        when(workingDefinition.getFixed()).thenReturn(workingFixed);
        when(cache.getAccessor(failingFixed, ITypeAccessor.class)).thenThrow(new RuntimeException("boom"));
        when(cache.getAccessor(workingFixed, ITypeAccessor.class)).thenReturn(workingAccessor);
        final ElementDefinitionAccessorR4B failingAccessor = new ElementDefinitionAccessorR4B(cache, failingDefinition);
        final ElementDefinitionAccessorR4B healthyAccessor = new ElementDefinitionAccessorR4B(cache, workingDefinition);
        // when / then
        assertThatThrownBy(failingAccessor::getFixed).isInstanceOf(RuntimeException.class).hasMessage("boom");
        assertThat(healthyAccessor.getFixed()).contains(workingAccessor);
    }

    @Test
    @DisplayName("a missing cache makes the true branch fail with a NullPointerException")
    void testGetFixedThrowsNullPointerExceptionWhenNoCacheWasInjected() {
        // given - accessor constructed without any IAccessorCache
        final DataType fixedValue = new StringType("abc");
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        final ElementDefinitionAccessorR4B accessorWithoutCache = new ElementDefinitionAccessorR4B(null, elementDefinition);
        // when / then - the NPE originates from the receiver of getAccessor(...)
        assertThatThrownBy(() -> accessorWithoutCache.getFixed()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("the cache dependency is resolved lazily on every call: removing it breaks subsequent calls")
    void testGetFixedFailsFastWhenTheInjectedCacheReferenceDisappears() {
        // given
        final DataType fixedValue = new StringType("abc");
        final ITypeAccessor cached = mock(ITypeAccessor.class);
        givenFixedValue(fixedValue, cached);
        // first call succeeds
        assertThat(accessor.getFixed()).contains(cached);
        // remove the injected cache reference (only possible if the accessor exposes such a field)
        assumeTrue(detachInjectedCache(accessor), "the accessor does not expose an injectable IAccessorCache field");
        // when / then - the next call fails fast instead of returning a stale result
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("contrast: a missing cache is harmless as long as no fixed value is present")
    void testGetFixedReturnsEmptyWithoutTouchingTheCacheWhenCacheIsMissingAndNoFixedValue() {
        // given
        when(elementDefinition.hasFixed()).thenReturn(false);
        final ElementDefinitionAccessorR4B accessorWithoutCache = new ElementDefinitionAccessorR4B(null, elementDefinition);
        // when
        final Optional<ITypeAccessor> result = accessorWithoutCache.getFixed();
        // then - the false branch short circuits safely (no spurious NPE)
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("a plain String returned by the cache is rejected by the inserted checkcast")
    void testGetFixedRejectsCacheResultThatIsAPlainString() {
        // given
        final DataType fixedValue = new StringType("abc");
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        doReturn("not-an-accessor").when(cache).getAccessor(fixedValue, ITypeAccessor.class);
        // when / then
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("a sibling accessor (IElementDefinitionAccessor) is not accepted as ITypeAccessor")
    void testGetFixedRejectsSiblingAccessorInterfaceImplementation() {
        // given
        final DataType fixedValue = new Coding("sys", "code", null);
        final IElementDefinitionAccessor sibling = mock(IElementDefinitionAccessor.class);
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        doReturn(sibling).when(cache).getAccessor(fixedValue, ITypeAccessor.class);
        // when / then
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("raw HAPI model objects returned by the cache are rejected")
    void testGetFixedRejectsRawFhirModelObject() {
        // given
        final DataType fixedValue = new BooleanType(Boolean.FALSE);
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        doReturn(elementDefinition).when(cache).getAccessor(fixedValue, ITypeAccessor.class);
        // when / then - unwrapped FHIR objects must never reach downstream consumers
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("objects implementing only an unrelated marker interface are rejected")
    void testGetFixedRejectsObjectImplementingAnUnrelatedMarkerInterface() {
        // given
        final DataType fixedValue = new UriType("http://example.com/fhir/x");
        when(elementDefinition.hasFixed()).thenReturn(true);
        when(elementDefinition.getFixed()).thenReturn(fixedValue);
        doReturn(new BindingOnlyAccessor()).when(cache).getAccessor(fixedValue, ITypeAccessor.class);
        // when / then - the Optional is never constructed with the offending instance
        assertThatThrownBy(() -> accessor.getFixed()).isInstanceOf(ClassCastException.class);
    }
}