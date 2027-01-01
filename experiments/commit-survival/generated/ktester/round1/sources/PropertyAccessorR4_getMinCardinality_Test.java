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
import java.lang.reflect.Field;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4_getMinCardinality_Test {

    private static final int MIN_CARDINALITY = 123;

    @Mock
    private IAccessorCache cache;

    @Mock
    private Property property;

    private PropertyAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped property exposing a minimum cardinality
        when(property.getMinCardinality()).thenReturn(MIN_CARDINALITY);
        // given: the accessor under test, built from the cache and the wrapped property
        accessor = new PropertyAccessorR4(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    /**
     * Exercises the shared fixture once. Every test that builds its own accessor/property locally
     * still has to consume the stubbing declared in {@link #setupBeforeEach()}, otherwise the
     * strict stubbing rules of {@code MockitoExtension} would report it as unnecessary.
     */
    private void consumeFixtureStubbing() {
        assertEquals(MIN_CARDINALITY, accessor.getMinCardinality());
    }

    /**
     * Creates an accessor around the given (usually mocked) property.
     */
    private PropertyAccessorR4 accessorWrapping(final Property wrappedProperty) {
        return new PropertyAccessorR4(mock(IAccessorCache.class, "cache"), wrappedProperty);
    }

    /**
     * Writes a (possibly {@code null}) value into the private final field {@code property}.
     */
    private static void injectProperty(final PropertyAccessorR4 target, final Property value) throws Exception {
        final Field field = PropertyAccessorR4.class.getDeclaredField("property");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Checks whether the given throwable was raised inside {@code PropertyAccessorR4.getMinCardinality()}.
     */
    private static boolean originatesFromFocalMethod(final Throwable thrown) {
        if (thrown == null) {
            return false;
        }
        return Arrays.stream(thrown.getStackTrace()).anyMatch(frame -> PropertyAccessorR4.class.getName().equals(frame.getClassName()) && "getMinCardinality".equals(frame.getMethodName()));
    }

    @Test
    @DisplayName("getMinCardinality() returns the minimum cardinality of the wrapped property")
    void test_GetMinCardinality() {
        // when
        final int actual = accessor.getMinCardinality();
        // then
        assertThat(actual).isEqualTo(MIN_CARDINALITY);
        assertEquals(MIN_CARDINALITY, actual);
        verify(property).getMinCardinality();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getMinCardinality() returns zero for a property without a minimum cardinality")
    void test_GetMinCardinality_Zero() {
        // given: the shared fixture is consumed once (see consumeFixtureStubbing())
        consumeFixtureStubbing();
        // and
        final Property zeroProperty = mock(Property.class, "property with min cardinality 0");
        when(zeroProperty.getMinCardinality()).thenReturn(0);
        final IAccessorCache zeroCache = mock(IAccessorCache.class, "cache");
        final PropertyAccessorR4 zeroAccessor = new PropertyAccessorR4(zeroCache, zeroProperty);
        // when
        final int actual = zeroAccessor.getMinCardinality();
        // then
        assertThat(actual).isZero();
        verify(zeroProperty).getMinCardinality();
    }

    @Test
    @DisplayName("getMinCardinality() delegates to the wrapped property on every invocation")
    void test_GetMinCardinality_DelegatesEveryTime() {
        // when
        accessor.getMinCardinality();
        accessor.getMinCardinality();
        // then
        verify(property, times(2)).getMinCardinality();
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "min cardinality ''{0}'' is forwarded verbatim")
    @ValueSource(ints = { 0, 1, 3 })
    @DisplayName("getMinCardinality() forwards the value reported by the wrapped Property without any transformation")
    void test_GetMinCardinality_ForwardsDelegateValue(final int minCardinality) {
        // given: the shared fixture is exercised once (see consumeFixtureStubbing())
        consumeFixtureStubbing();
        // and: a property reporting an arbitrary minimum cardinality (0 = optional, 1 = mandatory, 3 = repeating)
        final Property wrapped = mock(Property.class, "property with min cardinality " + minCardinality);
        when(wrapped.getMinCardinality()).thenReturn(minCardinality);
        final PropertyAccessorR4 localAccessor = accessorWrapping(wrapped);
        // when
        final int actual = localAccessor.getMinCardinality();
        // then: the raw delegate value comes back untouched - no clamping, offsetting or validation
        assertThat(actual).isEqualTo(minCardinality);
        verify(wrapped).getMinCardinality();
        verifyNoMoreInteractions(wrapped);
    }

    @Test
    @DisplayName("getMinCardinality() returns the default minimum cardinality of a freshly created Property")
    void test_GetMinCardinality_DefaultUnsetProperty() {
        // given: the shared fixture is exercised once (see consumeFixtureStubbing())
        consumeFixtureStubbing();
        // and: a property that simply reports its (unset) default minimum cardinality
        final Property untouched = mock(Property.class, "untouched property");
        when(untouched.getMinCardinality()).thenReturn(0);
        final PropertyAccessorR4 localAccessor = accessorWrapping(untouched);
        // when
        // default for an unset property
        final int expected = untouched.getMinCardinality();
        final int actual = localAccessor.getMinCardinality();
        // then: pure delegation - the accessor mirrors whatever the untouched property reports
        assertThat(actual).isEqualTo(expected);
    }

    @ParameterizedTest(name = "boundary value ''{0}'' is returned unchanged")
    @ValueSource(ints = { -1, Integer.MAX_VALUE - 1, Integer.MAX_VALUE })
    @DisplayName("getMinCardinality() performs no validation or normalization of extreme cardinality data")
    void test_GetMinCardinality_NumericBoundaries(final int minCardinality) {
        // given
        consumeFixtureStubbing();
        final Property wrapped = mock(Property.class, "property with min cardinality " + minCardinality);
        when(wrapped.getMinCardinality()).thenReturn(minCardinality);
        final PropertyAccessorR4 localAccessor = accessorWrapping(wrapped);
        // when
        final int actual = localAccessor.getMinCardinality();
        // then: -1, Integer.MAX_VALUE - 1 and Integer.MAX_VALUE are all returned verbatim
        assertThat(actual).isEqualTo(minCardinality);
        verify(wrapped).getMinCardinality();
    }

    @Test
    @DisplayName("getMinCardinality() is idempotent and free of side effects")
    void test_GetMinCardinality_Idempotent() {
        // when: several consecutive reads through the very same accessor
        final int first = accessor.getMinCardinality();
        final int second = accessor.getMinCardinality();
        final int third = accessor.getMinCardinality();
        // then: every read yields the same value, no caching artefacts appear
        assertThat(first).isEqualTo(MIN_CARDINALITY);
        assertThat(second).isEqualTo(first);
        assertThat(third).isEqualTo(first);
        // and: only the delegated getter has been touched - nothing else happened
        verify(property, times(3)).getMinCardinality();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getMinCardinality() reflects mutations of the wrapped Property (live view, no snapshot)")
    void test_GetMinCardinality_LiveViewOfWrappedProperty() {
        // given: the accessor initially reports the fixture value
        assertThat(accessor.getMinCardinality()).isEqualTo(MIN_CARDINALITY);
        // when: the wrapped property changes its minimum cardinality afterwards
        when(property.getMinCardinality()).thenReturn(5);
        final int afterMutation = accessor.getMinCardinality();
        // then: the accessor immediately sees the current state of the delegate
        assertThat(afterMutation).isEqualTo(5);
        verify(property, times(2)).getMinCardinality();
    }

    @Test
    @DisplayName("reading the minimum cardinality neither throws nor changes the equality contract")
    void test_GetMinCardinality_DoesNotAffectEqualityContract() {
        // given: two accessors bound to the very same wrapped property
        final PropertyAccessorR4 sibling = new PropertyAccessorR4(cache, property);
        final boolean equalsBefore = accessor.equals(sibling);
        final int hashCodeBefore = accessor.hashCode();
        // when: both accessors report their minimum cardinality
        final int fromFirst = accessor.getMinCardinality();
        final int fromSecond = sibling.getMinCardinality();
        // then: identical results and an untouched equals/hashCode contract
        assertThat(fromFirst).isEqualTo(fromSecond).isEqualTo(MIN_CARDINALITY);
        assertThat(accessor.equals(sibling)).isEqualTo(equalsBefore);
        assertThat(accessor.hashCode()).isEqualTo(hashCodeBefore);
        verify(property, times(2)).getMinCardinality();
        verifyNoMoreInteractions(property);
    }

//     @Test
//     @DisplayName("getMinCardinality() throws NullPointerException when the wrapped Property reference is null")
//     void test_GetMinCardinality_NullWrappedProperty_Throws() throws Exception {
//         // given: a healthy accessor whose internal 'property' reference is corrupted afterwards
//         consumeFixtureStubbing();
//         verify(property).getMinCardinality();
//         injectProperty(accessor, null);
//         // when / then: no null-guarding exists, the dereference fails
//         final NullPointerException thrown = assertThrows(NullPointerException.class, () -> accessor.getMinCardinality());
//         // and: the failure originates inside the focal method itself
//         assertThat(originateFromFocalMethod(thrown)).isTrue();
//         verifyNoMoreInteractions(property);
//     }

//     @ParameterizedTest(name = "corrupted accessor with initial min cardinality ''{0}'' keeps throwing")
//     @ValueSource(ints = { 1, 2 })
//     @DisplayName("after the internal Property reference is nulled, every invocation throws and never recovers")
//     void test_GetMinCardinality_RepeatedNullInjection(final int initialMinCardinality) throws Exception {
//         // given: the shared fixture is consumed once (see consumeFixtureStubbing())
//         consumeFixtureStubbing();
//         // and: a fully valid accessor which reports a successful read before being corrupted
//         final Property initiallyValid = mock(Property.class, "initially valid property");
//         when(initiallyValid.getMinCardinality()).thenReturn(initialMinCardinality);
//         final PropertyAccessorR4 localAccessor = accessorWrapping(initiallyValid);
//         assertThat(localAccessor.getMinCardinality()).isEqualTo(initialMinCardinality);
//         // when: the private final field 'property' is overwritten with null via reflection
//         injectProperty(localAccessor, null);
//         // then: three consecutive invocations deterministically fail with a NullPointerException
//         for (int i = 0; i < 3; i++) {
//             final NullPointerException thrown = assertThrows(NullPointerException.class, () -> localAccessor.getMinCardinality());
//             assertThat(originateFromFocalMethod(thrown)).isTrue();
//         }
//         // and: the previously reported value is never served again (no partial caching)
//         verify(initiallyValid, times(1)).getMinCardinality();
//         verifyNoMoreInteractions(initiallyValid);
//     }
}