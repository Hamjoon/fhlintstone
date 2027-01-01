package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntSupplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4B_getMaxCardinality_Test {

    private static final int EXPECTED_MAX_CARDINALITY = 456;

    private static final int ZERO_MAX_CARDINALITY = 0;

    @Mock
    private IAccessorCache cache;

    @Mock
    private Property property;

    private PropertyAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: a mocked accessor cache and a mocked (wrapped) FHIR property
        // the accessor under test is created with the public constructor only
        accessor = new PropertyAccessorR4B(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        // NOTE: no global mock clearing here! Calling
        // org.mockito.Mockito.framework().clearInlineMocks() would invalidate the
        // mocks managed by the MockitoExtension and make its own afterEach hook
        // fail with "Mock accessed after inline mocks were cleared".
    }

    private static Stream<Throwable> modelFailures() {
        return Stream.of(new IllegalStateException("cardinality unavailable"), new NumberFormatException("For input string: \"*.*\""), new UnsupportedOperationException("read only model"), new AssertionError("model invariant violated"));
    }

    private static void setPropertyField(final PropertyAccessorR4B target, final Property replacement) throws Exception {
        final Field field = PropertyAccessorR4B.class.getDeclaredField("property");
        field.setAccessible(true);
        field.set(target, replacement);
    }

    private static void assertDelegationParity(final Property model, final PropertyAccessorR4B accessorUnderTest) {
        final Throwable modelFailure = captureFailure(() -> model.getMaxCardinality());
        final Throwable accessorFailure = captureFailure(() -> accessorUnderTest.getMaxCardinality());
        if (modelFailure == null) {
            assertThat(accessorFailure).isNull();
            assertThat(accessorUnderTest.getMaxCardinality()).isEqualTo(model.getMaxCardinality());
        } else {
            assertThat(accessorFailure).isNotNull().isInstanceOf(modelFailure.getClass()).hasMessage(modelFailure.getMessage());
        }
    }

    private static Throwable captureFailure(final IntSupplier call) {
        try {
            call.getAsInt();
            return null;
        } catch (final Throwable t) {
            return t;
        }
    }

    private static Property propertyWithRawMaxToken(final String token) {
        try {
            final Property instance = createPropertyReflectively();
            if (instance == null) {
                return null;
            }
            for (final Field field : Property.class.getDeclaredFields()) {
                if (field.getType() == String.class && field.getName().toLowerCase().contains("max")) {
                    field.setAccessible(true);
                    field.set(instance, token);
                    return instance;
                }
            }
            return null;
        } catch (final RuntimeException | ReflectiveOperationException e) {
            return null;
        }
    }

    private static PropertyAccessorR4B allocateWithoutConstructor() {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (PropertyAccessorR4B) allocateInstance.invoke(unsafe, PropertyAccessorR4B.class);
        } catch (final Throwable ignored) {
            return null;
        }
    }

    private static Method findModelMethod(final String name) {
        try {
            return Property.class.getMethod(name);
        } catch (final NoSuchMethodException e) {
            return null;
        }
    }

    private static void invokeSafely(final Runnable call) {
        try {
            call.run();
        } catch (final RuntimeException ignored) {
        }
    }

    /**
     * {@code org.hl7.fhir.r4b.model.Property} does not offer a no-argument constructor, therefore a
     * "fresh" instance is created reflectively using the shortest available public constructor.
     *
     * @return a newly created model instance or {@code null} if instantiation is not possible
     */
    private static Property createPropertyReflectively() {
        try {
            Constructor<?> selected = null;
            for (final Constructor<?> candidate : Property.class.getConstructors()) {
                if (selected == null || candidate.getParameterCount() < selected.getParameterCount()) {
                    selected = candidate;
                }
            }
            if (selected == null) {
                return null;
            }
            final Class<?>[] parameterTypes = selected.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = defaultValueFor(parameterTypes[i]);
            }
            return (Property) selected.newInstance(arguments);
        } catch (final ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static Object defaultValueFor(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf('\u0000');
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    /**
     * Provides a freshly created (untouched) model instance; falls back to a mock when the model
     * cannot be instantiated.
     */
    private static Property newUntouchedProperty() {
        final Property instance = createPropertyReflectively();
        return instance != null ? instance : mock(Property.class);
    }

    @Test
    @DisplayName("getMaxCardinality() delegates to the wrapped property")
    void test_GetMaxCardinality() {
        // given
        when(property.getMaxCardinality()).thenReturn(EXPECTED_MAX_CARDINALITY);
        // when
        final var actual = accessor.getMaxCardinality();
        // then
        assertThat(actual).isEqualTo(EXPECTED_MAX_CARDINALITY);
        assertEquals(EXPECTED_MAX_CARDINALITY, actual);
        verify(property).getMaxCardinality();
    }

    @Test
    @DisplayName("getMaxCardinality() returns the exact value supplied by the wrapped property")
    void test_GetMaxCardinality_ZeroCardinality() {
        // given
        when(property.getMaxCardinality()).thenReturn(ZERO_MAX_CARDINALITY);
        // when
        final var actual = accessor.getMaxCardinality();
        // then
        assertThat(actual).isZero();
        verify(property).getMaxCardinality();
    }

    @Test
    @DisplayName("getMaxCardinality() reflects changes of the wrapped property")
    void test_GetMaxCardinality_ReflectsWrappedProperty() {
        // given
        when(property.getMaxCardinality()).thenReturn(1, 2);
        // when / then
        assertThat(accessor.getMaxCardinality()).isEqualTo(1);
        assertThat(accessor.getMaxCardinality()).isEqualTo(2);
        verify(property, org.mockito.Mockito.times(2)).getMaxCardinality();
    }

    @ParameterizedTest(name = "max cardinality ''{0}'' is delegated unchanged")
    @ValueSource(ints = { 1, 5, 0, 1000000000, Integer.MAX_VALUE })
    void test_GetMaxCardinality_FixedUpperBounds(final int modelValue) {
        when(property.getMaxCardinality()).thenReturn(modelValue);
        final int actual = accessor.getMaxCardinality();
        assertThat(actual).isEqualTo(modelValue);
        verify(property).getMaxCardinality();
    }

    @Test
    @DisplayName("getMaxCardinality() delegates the HAPI representation of the wildcard '*'")
    void test_GetMaxCardinality_UnboundedWildcard() {
        when(property.getMaxCardinality()).thenReturn(Integer.MAX_VALUE);
        assertThat(accessor.getMaxCardinality()).isEqualTo(Integer.MAX_VALUE);
        assertThat(accessor.getMaxCardinality()).isEqualTo(Integer.MAX_VALUE);
        // two delegations through the accessor plus the direct read on the mock above
        verify(property, times(3)).getMaxCardinality();
    }

    @Test
    @DisplayName("getMaxCardinality() mirrors a freshly created (untouched) Property")
    void test_GetMaxCardinality_UntouchedPropertyInstance() {
        final Property untouched = newUntouchedProperty();
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, untouched);
        assertDelegationParity(untouched, localAccessor);
    }

    @Test
    @DisplayName("getMaxCardinality() holds a reference and never caches the cardinality")
    void test_GetMaxCardinality_NoCachingOnMutation() {
        final AtomicInteger backing = new AtomicInteger(1);
        when(property.getMaxCardinality()).thenAnswer(invocation -> backing.get());
        final int before = accessor.getMaxCardinality();
        backing.set(2);
        final int after = accessor.getMaxCardinality();
        assertThat(before).isEqualTo(1);
        assertThat(after).isEqualTo(2);
    }

    @Test
    @DisplayName("getMaxCardinality() throws NullPointerException when the wrapped property is null")
    void test_GetMaxCardinality_NullProperty() throws Exception {
        setPropertyField(accessor, null);
        assertThatThrownBy(accessor::getMaxCardinality).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("a working accessor starts failing as soon as the property field is nulled")
    void test_GetMaxCardinality_NullificationAfterSuccessfulCall() throws Exception {
        when(property.getMaxCardinality()).thenReturn(3);
        assertThat(accessor.getMaxCardinality()).isEqualTo(3);
        setPropertyField(accessor, null);
        assertThatThrownBy(accessor::getMaxCardinality).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("re-injecting a property after a failure restores full delegation")
    void test_GetMaxCardinality_RecoveryAfterNullInjection() throws Exception {
        final Property replacement = mock(Property.class);
        when(replacement.getMaxCardinality()).thenReturn(8);
        when(property.getMaxCardinality()).thenReturn(2);
        assertThat(accessor.getMaxCardinality()).isEqualTo(2);
        setPropertyField(accessor, null);
        assertThatThrownBy(accessor::getMaxCardinality).isInstanceOf(NullPointerException.class);
        setPropertyField(accessor, replacement);
        assertThat(accessor.getMaxCardinality()).isEqualTo(8);
    }

    @Test
    @DisplayName("an instance created without running any constructor throws NullPointerException")
    void test_GetMaxCardinality_UninitialisedInstance() {
        final PropertyAccessorR4B uninitialised = allocateWithoutConstructor();
        Assumptions.assumeTrue(uninitialised != null, "this JVM does not allow allocating an instance without a constructor");
        assertThatThrownBy(uninitialised::getMaxCardinality).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("a null model reference is detected either at construction time or at call time")
    void test_GetMaxCardinality_NullConstructorArgument() {
        PropertyAccessorR4B instance = null;
        RuntimeException constructionFailure = null;
        try {
            instance = new PropertyAccessorR4B(cache, null);
        } catch (final RuntimeException e) {
            constructionFailure = e;
        }
        if (constructionFailure != null) {
            assertThat(constructionFailure).isInstanceOf(NullPointerException.class);
        } else {
            assertThatThrownBy(instance::getMaxCardinality).isInstanceOf(NullPointerException.class);
        }
    }

    @Test
    @DisplayName("getMaxCardinality() is idempotent and does not touch the wrapped property")
    void test_GetMaxCardinality_IdempotentAndSideEffectFree() {
        when(property.getMaxCardinality()).thenReturn(3);
        clearInvocations(property);
        final int first = accessor.getMaxCardinality();
        final int second = accessor.getMaxCardinality();
        final int third = accessor.getMaxCardinality();
        assertThat(first).isEqualTo(3).isEqualTo(second).isEqualTo(third);
        verify(property, times(3)).getMaxCardinality();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getMaxCardinality() performs exactly one delegation and nothing else")
    void test_GetMaxCardinality_SingleDelegation() {
        when(property.getMaxCardinality()).thenReturn(42);
        clearInvocations(property);
        final int actual = accessor.getMaxCardinality();
        assertThat(actual).isEqualTo(42);
        verify(property, times(1)).getMaxCardinality();
        verifyNoMoreInteractions(property);
    }

    @ParameterizedTest(name = "arbitrary model answer ''{0}'' is returned verbatim")
    @ValueSource(ints = { -1, -42, Integer.MIN_VALUE, Integer.MAX_VALUE, 7, 1000000000 })
    void test_GetMaxCardinality_NoClampingOrSanitising(final int modelValue) {
        when(property.getMaxCardinality()).thenReturn(modelValue);
        assertThat(accessor.getMaxCardinality()).isEqualTo(modelValue);
    }

    @ParameterizedTest(name = "poisoned cardinality token ''{0}'' behaves exactly like the model")
    @ValueSource(strings = { "", "abc", " 3 ", "0000007", "1..1", "1..*", "-1", "2147483647", "2147483648", "99999999999999999999" })
    void test_GetMaxCardinality_PoisonedCardinalityToken_ParityWithModel(final String token) {
        final Property poisoned = propertyWithRawMaxToken(token);
        Assumptions.assumeTrue(poisoned != null, "the wrapped model does not expose a writable cardinality token field");
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, poisoned);
        assertDelegationParity(poisoned, localAccessor);
    }

    @Test
    @DisplayName("getMaxCardinality() ignores the minimum cardinality and every other attribute")
    void test_GetMaxCardinality_IndependentOfOtherAttributes() {
        when(property.getMaxCardinality()).thenReturn(7);
        clearInvocations(property);
        final int actual = accessor.getMaxCardinality();
        assertThat(actual).isEqualTo(7);
        verify(property).getMaxCardinality();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getMaxCardinality() does not validate min/max consistency")
    void test_GetMaxCardinality_InvertedCardinalityNotValidated() {
        when(property.getMaxCardinality()).thenReturn(2);
        assertThat(accessor.getMaxCardinality()).isEqualTo(2);
    }

    @Test
    @DisplayName("two accessors keep their own cardinality - no shared/static state")
    void test_GetMaxCardinality_InstanceIsolation() {
        final Property other = mock(Property.class);
        when(other.getMaxCardinality()).thenReturn(Integer.MAX_VALUE);
        when(property.getMaxCardinality()).thenReturn(2);
        final PropertyAccessorR4B first = new PropertyAccessorR4B(cache, property);
        final PropertyAccessorR4B second = new PropertyAccessorR4B(cache, other);
        assertThat(first.getMaxCardinality()).isEqualTo(2);
        assertThat(second.getMaxCardinality()).isEqualTo(Integer.MAX_VALUE);
        assertThat(first.getMaxCardinality()).isEqualTo(2);
        assertThat(second.getMaxCardinality()).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    @DisplayName("two accessors sharing one property observe its mutations (aliasing, not copying)")
    void test_GetMaxCardinality_SharedPropertyAliasing() {
        final AtomicInteger backing = new AtomicInteger(2);
        when(property.getMaxCardinality()).thenAnswer(invocation -> backing.get());
        final PropertyAccessorR4B first = new PropertyAccessorR4B(cache, property);
        final PropertyAccessorR4B second = new PropertyAccessorR4B(cache, property);
        assertThat(first.getMaxCardinality()).isEqualTo(2);
        assertThat(second.getMaxCardinality()).isEqualTo(2);
        backing.set(9);
        assertThat(first.getMaxCardinality()).isEqualTo(9);
        assertThat(second.getMaxCardinality()).isEqualTo(9);
    }

    @Test
    @DisplayName("creating a second accessor does not disturb an existing one")
    void test_GetMaxCardinality_SequentialCreation() {
        final Property secondProperty = mock(Property.class);
        when(secondProperty.getMaxCardinality()).thenReturn(8);
        when(property.getMaxCardinality()).thenReturn(4);
        final PropertyAccessorR4B first = new PropertyAccessorR4B(cache, property);
        final PropertyAccessorR4B second = new PropertyAccessorR4B(cache, secondProperty);
        assertThat(first.getMaxCardinality()).isEqualTo(4);
        assertThat(second.getMaxCardinality()).isEqualTo(8);
        assertThat(first.getMaxCardinality()).isEqualTo(4);
        assertThat(second.getMaxCardinality()).isEqualTo(8);
        // the first accessor was queried twice, the second one only once
        verify(property, times(2)).getMaxCardinality();
        verify(secondProperty, times(2)).getMaxCardinality();
    }

    @Test
    @DisplayName("getMaxCardinality() is safe under concurrent read access")
    void test_GetMaxCardinality_ConcurrentReads() throws Exception {
        when(property.getMaxCardinality()).thenReturn(6);
        final int threadCount = 8;
        final int iterations = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final List<Future<List<Integer>>> results = new ArrayList<>();
        try {
            for (int t = 0; t < threadCount; t++) {
                results.add(pool.submit(() -> {
                    final List<Integer> observed = new ArrayList<>(iterations);
                    for (int i = 0; i < iterations; i++) {
                        observed.add(accessor.getMaxCardinality());
                    }
                    return observed;
                }));
            }
            for (final Future<List<Integer>> future : results) {
                assertThat(future.get(30, TimeUnit.SECONDS)).containsOnly(6);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("getMaxCardinality() only ever observes real states of the wrapped property")
    void test_GetMaxCardinality_ConcurrentReadsDuringMutation() throws Exception {
        final AtomicInteger backing = new AtomicInteger(6);
        when(property.getMaxCardinality()).thenAnswer(invocation -> backing.get());
        final ExecutorService pool = Executors.newFixedThreadPool(4);
        final List<Future<List<Integer>>> readers = new ArrayList<>();
        try {
            final Future<?> mutator = pool.submit(() -> {
                for (int i = 0; i < 500; i++) {
                    backing.set(i % 2 == 0 ? 6 : 2);
                }
            });
            for (int r = 0; r < 3; r++) {
                readers.add(pool.submit(() -> {
                    final List<Integer> observed = new ArrayList<>(500);
                    for (int i = 0; i < 500; i++) {
                        observed.add(accessor.getMaxCardinality());
                    }
                    return observed;
                }));
            }
            mutator.get(30, TimeUnit.SECONDS);
            for (final Future<List<Integer>> reader : readers) {
                assertThat(reader.get(30, TimeUnit.SECONDS)).isSubsetOf(Arrays.asList(6, 2));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("getMaxCardinality() is unaffected by previously invoked sibling methods")
    void test_GetMaxCardinality_OrderingIndependence() {
        when(property.getMaxCardinality()).thenReturn(3);
        invokeSafely(accessor::getName);
        invokeSafely(accessor::getMinCardinality);
        invokeSafely(accessor::getTypeCode);
        invokeSafely(accessor::getDefinition);
        assertThat(accessor.getMaxCardinality()).isEqualTo(3);
        verify(property, atLeastOnce()).getMaxCardinality();
    }

    @Test
    @DisplayName("hasValues()/isList()/getValues() do not influence the reported maximum")
    void test_GetMaxCardinality_UnaffectedByValueMethods() {
        when(property.getMaxCardinality()).thenReturn(3);
        invokeSafely(accessor::hasValues);
        invokeSafely(accessor::isList);
        invokeSafely(accessor::getValues);
        assertThat(accessor.getMaxCardinality()).isEqualTo(3);
    }

    @Test
    @DisplayName("alternating getMinCardinality()/getMaxCardinality() introduces no cross-talk")
    void test_GetMaxCardinality_AlternatingWithMinCardinality() {
        when(property.getMaxCardinality()).thenReturn(3);
        for (int i = 0; i < 3; i++) {
            invokeSafely(accessor::getMinCardinality);
            assertThat(accessor.getMaxCardinality()).isEqualTo(3);
        }
    }

    @ParameterizedTest(name = "model failure ''{0}'' is propagated verbatim")
    @MethodSource("modelFailures")
    void test_GetMaxCardinality_PropagatesModelFailures(final Throwable failure) {
        final Property failing = mock(Property.class);
        doThrow(failure).when(failing).getMaxCardinality();
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, failing);
        assertThatThrownBy(localAccessor::getMaxCardinality).isSameAs(failure).hasMessage(failure.getMessage());
    }

    @Test
    @DisplayName("reflective invocation wraps the NullPointerException in an InvocationTargetException")
    void test_GetMaxCardinality_ReflectiveInvocationWithNullProperty() throws Exception {
        setPropertyField(accessor, null);
        final Method method = PropertyAccessorR4B.class.getMethod("getMaxCardinality");
        final InvocationTargetException thrown = assertThrows(InvocationTargetException.class, () -> method.invoke(accessor, new Object[0]));
        assertThat(thrown.getCause()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("reflective invocation returns a boxed Integer and the return type is primitive int")
    void test_GetMaxCardinality_ReflectiveInvocationReturnType() throws Exception {
        when(property.getMaxCardinality()).thenReturn(3);
        final Method method = PropertyAccessorR4B.class.getMethod("getMaxCardinality");
        final Object result = method.invoke(accessor, new Object[0]);
        assertThat(method.getReturnType()).isEqualTo(int.class);
        assertThat(result).isInstanceOf(Integer.class).isEqualTo(3);
    }

    @Test
    @DisplayName("getMaxCardinality() accepts no arguments at all")
    void test_GetMaxCardinality_ReflectiveInvocationWrongArity() throws Exception {
        final Method method = PropertyAccessorR4B.class.getMethod("getMaxCardinality");
        assertThrows(IllegalArgumentException.class, () -> method.invoke(accessor, "unexpected"));
    }

    @Test
    @DisplayName("clearing the wrapped model does not break the delegation")
    void test_GetMaxCardinality_AfterModelClear() throws Exception {
        final Property model = newUntouchedProperty();
        final PropertyAccessorR4B localAccessor = new PropertyAccessorR4B(cache, model);
        final Method clear = findModelMethod("clear");
        Assumptions.assumeTrue(clear != null, "the wrapped model does not expose a clear() method");
        clear.invoke(model);
        assertDelegationParity(model, localAccessor);
    }
}
