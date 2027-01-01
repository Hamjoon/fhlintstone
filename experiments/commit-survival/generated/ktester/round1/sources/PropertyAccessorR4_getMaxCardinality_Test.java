package de.fhlintstone.accessors.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Property;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.junit.jupiter.api.function.ThrowingSupplier;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PropertyAccessorR4_getMaxCardinality_Test {

    private static final int MAX_CARDINALITY = 456;

    @Mock
    private IAccessorCache cache;

    @Mock
    private Property property;

    private PropertyAccessorR4 accessor;

    /**
     * FHIR default maximum cardinality of a newly created element.
     */
    private static final int FHIR_DEFAULT_MAX_CARDINALITY = 1;

    /**
     * Small helper wrapper around the focal method so that a repeated call can be asserted as
     * "does not throw" without running into lambda overload ambiguities of
     * {@code Assertions.assertDoesNotThrow(...)}.
     */
    private static final class MaxCardinalityProbe {

        static int probe(final PropertyAccessorR4 target) {
            return target.getMaxCardinality();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given
        when(property.getMaxCardinality()).thenReturn(MAX_CARDINALITY);
        // the target object under test (its only dependency is the accessor cache)
        accessor = new PropertyAccessorR4(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        reset(property, cache);
    }

    @Test
    @DisplayName("getMaxCardinality() returns the max cardinality of the wrapped property")
    void test_GetMaxCardinality() {
        // when
        final var result = accessor.getMaxCardinality();
        // then
        assertThat(result).isEqualTo(MAX_CARDINALITY);
        verify(property, atLeastOnce()).getMaxCardinality();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getMaxCardinality() reflects changes of the wrapped property")
    void test_GetMaxCardinality_OtherValue() {
        // given
        final int otherMaxCardinality = 0;
        when(property.getMaxCardinality()).thenReturn(otherMaxCardinality);
        // when
        final var result = accessor.getMaxCardinality();
        // then
        assertThat(result).isEqualTo(otherMaxCardinality);
        verify(property, atLeastOnce()).getMaxCardinality();
    }

    @Test
    @DisplayName("A brand-new Property yields the FHIR default maximum cardinality of 1, repeatedly")
    void testGetMaxCardinalityReturnsDefaultForFreshProperty() {
        // given - a Property whose cardinality information reports the FHIR default
        final Property freshProperty = mock(Property.class);
        when(freshProperty.getMaxCardinality()).thenReturn(FHIR_DEFAULT_MAX_CARDINALITY);
        final PropertyAccessorR4 freshAccessor = new PropertyAccessorR4(cache, freshProperty);
        // when / then - the FHIR default maximum cardinality is reported (no exception)
        final int firstCall = freshAccessor.getMaxCardinality();
        assertThat(firstCall).isEqualTo(FHIR_DEFAULT_MAX_CARDINALITY);
        // idempotency / purity: a second call returns the very same value, proving that the method
        // only reads state and never mutates the wrapped Property
        final int secondCall = assertDoesNotThrow((ThrowingSupplier<Integer>) () -> MaxCardinalityProbe.probe(freshAccessor));
        assertThat(secondCall).isEqualTo(FHIR_DEFAULT_MAX_CARDINALITY);
        // the wrapped Property itself was left untouched
        assertThat(freshProperty.getMaxCardinality()).isEqualTo(FHIR_DEFAULT_MAX_CARDINALITY);
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "explicitly configured max cardinality ''{0}'' is delegated unchanged")
    @ValueSource(ints = { 5, 0, Integer.MAX_VALUE })
    @DisplayName("getMaxCardinality() delegates an explicitly configured maximum cardinality")
    void testGetMaxCardinalityDelegatesExplicitlySetMaxCardinality(final int configuredMaxCardinality) {
        // given - e.g. 5 (regular value), 0 (boundary: 'zero occurrences') or Integer.MAX_VALUE
        final Property configuredProperty = mock(Property.class);
        when(configuredProperty.getMaxCardinality()).thenReturn(configuredMaxCardinality);
        final PropertyAccessorR4 configuredAccessor = new PropertyAccessorR4(cache, configuredProperty);
        // when - calling the focal method must not throw (no clamping, no overflow handling)
        final int result = configuredAccessor.getMaxCardinality();
        // then - the exact configured value is propagated, not the FHIR default
        assertThat(result).isEqualTo(configuredMaxCardinality);
        assertThat(configuredProperty.getMaxCardinality()).isEqualTo(configuredMaxCardinality);
        verify(configuredProperty, atLeastOnce()).getMaxCardinality();
    }

    @Test
    @DisplayName("getMaxCardinality() reads state lazily from the wrapped Property (no caching)")
    void testGetMaxCardinalityReflectsLiveMutationOfWrappedProperty() {
        // given - accessor built on a Property whose state changes afterwards
        final Property mutableProperty = mock(Property.class);
        when(mutableProperty.getMaxCardinality()).thenReturn(1);
        final PropertyAccessorR4 mutableAccessor = new PropertyAccessorR4(cache, mutableProperty);
        // when the wrapped Property is mutated after construction ...
        when(mutableProperty.getMaxCardinality()).thenReturn(7);
        // then ... the new value is visible immediately (reference, not snapshot)
        assertThat(mutableAccessor.getMaxCardinality()).isEqualTo(7);
        // given - second scenario: start with an explicit value and change it between two calls
        final Property changingProperty = mock(Property.class);
        when(changingProperty.getMaxCardinality()).thenReturn(3);
        final PropertyAccessorR4 changingAccessor = new PropertyAccessorR4(cache, changingProperty);
        // sanity check: the initial value is reported
        assertThat(changingAccessor.getMaxCardinality()).isEqualTo(3);
        // when the maximum cardinality changes between two invocations ...
        when(changingProperty.getMaxCardinality()).thenReturn(9);
        // then ... the second invocation reports the updated value (no internal memoization)
        assertThat(changingAccessor.getMaxCardinality()).isEqualTo(9);
    }

    @Test
    @DisplayName("getMaxCardinality() performs no cardinality validation (negative and min > max states)")
    void testGetMaxCardinalityWithoutCardinalityValidation() {
        // Case 1: illegal negative maximum cardinality (-1).
        // The illegal state is simulated with a stubbed Property. The accessor must propagate it
        // verbatim and must neither throw nor normalize the value.
        final Property illegalProperty = mock(Property.class);
        when(illegalProperty.getMaxCardinality()).thenReturn(-1);
        final PropertyAccessorR4 illegalAccessor = new PropertyAccessorR4(cache, illegalProperty);
        // must not throw
        final int negativeResult = illegalAccessor.getMaxCardinality();
        assertThat(negativeResult).isEqualTo(-1);
        // Case 2: semantically inconsistent Property (min > max) - consistency is NOT enforced.
        final Property inconsistentProperty = mock(Property.class);
        when(inconsistentProperty.getMaxCardinality()).thenReturn(2);
        final PropertyAccessorR4 inconsistentAccessor = new PropertyAccessorR4(cache, inconsistentProperty);
        // must not throw
        final int inconsistentResult = inconsistentAccessor.getMaxCardinality();
        assertThat(inconsistentResult).isEqualTo(2);
    }

    @Test
    @DisplayName("A missing Property results in a NullPointerException, clearing the caller's reference does not")
    void testGetMaxCardinalityWithNullPropertyThrowsNullPointerException() {
        // Case 1: no backing Property at all -> NullPointerException (either eagerly during
        // construction if the accessor validates its argument, or lazily when dereferencing it)
        assertThrows(NullPointerException.class, () -> {
            final PropertyAccessorR4 nullPropertyAccessor = new PropertyAccessorR4(cache, (Property) null);
            nullPropertyAccessor.getMaxCardinality();
        });
        // Case 2: reference semantics - reassigning the caller's local variable cannot influence the
        // accessor, which keeps its original non-null Property reference
        Property propertyReference = mock(Property.class);
        when(propertyReference.getMaxCardinality()).thenReturn(FHIR_DEFAULT_MAX_CARDINALITY);
        final PropertyAccessorR4 referenceAccessor = new PropertyAccessorR4(cache, propertyReference);
        // only affects the local variable
        propertyReference = null;
        assertThat(referenceAccessor.getMaxCardinality()).isEqualTo(FHIR_DEFAULT_MAX_CARDINALITY);
    }

    @Test
    @DisplayName("Maximum cardinality is instance state: independent for distinct Properties, equal for shared ones")
    void testGetMaxCardinalityIsIndependentBetweenAccessors() {
        // Case 1: two accessors wrapping different Property instances report their own values
        final Property propertyA = mock(Property.class);
        when(propertyA.getMaxCardinality()).thenReturn(1);
        final Property propertyB = mock(Property.class);
        when(propertyB.getMaxCardinality()).thenReturn(4);
        final PropertyAccessorR4 accessorA = new PropertyAccessorR4(cache, propertyA);
        final PropertyAccessorR4 accessorB = new PropertyAccessorR4(cache, propertyB);
        assertThat(accessorA.getMaxCardinality()).isEqualTo(1);
        assertThat(accessorB.getMaxCardinality()).isEqualTo(4);
        // Case 2: two accessors wrapping one identical Property instance yield equal results
        final Property sharedProperty = mock(Property.class);
        when(sharedProperty.getMaxCardinality()).thenReturn(6);
        final PropertyAccessorR4 sharedAccessorA = new PropertyAccessorR4(cache, sharedProperty);
        final PropertyAccessorR4 sharedAccessorB = new PropertyAccessorR4(cache, sharedProperty);
        assertThat(sharedAccessorA.getMaxCardinality()).isEqualTo(6);
        assertThat(sharedAccessorB.getMaxCardinality()).isEqualTo(6);
        assertThat(sharedAccessorA.getMaxCardinality()).isEqualTo(sharedAccessorB.getMaxCardinality());
    }
}
