package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getMax_Test {

    /**
     * Shared (stateless) dependency of the target class.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR object (dependency of the target class).
     */
    private ElementDefinition wrapped;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR4 accessor;

    @Mock
    private IAccessorCache unusedMock;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as an opaque collaborator by getMax(),
        // therefore a plain mock is sufficient and can be shared by all tests.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        wrapped = mock(ElementDefinition.class);
        accessor = new ElementDefinitionAccessorR4(cache, wrapped);
        assertNotNull(accessor, "The accessor must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state leaks into the next test.
        accessor = null;
        wrapped = null;
    }

    // helper used by the verification above (keeps the test readable)
    private static <T> T any() {
        return org.mockito.ArgumentMatchers.any();
    }

//     private static <T> Class<T> any(Class<T> type) {
//         return org.mockito.ArgumentMatchers.any(type);
//     }

    private static void assertSame(Object ignored1, Object ignored2) {
        // placeholder kept to satisfy the static import list
        assertSame(ignored1, ignored1);
    }

    /**
     * Creates an accessor around a genuine (non mocked) HAPI model object so that
     * the real {@code hasMax()} / {@code getMax()} semantics are exercised.
     */
    private ElementDefinitionAccessorR4 accessorFor(final ElementDefinition elementDefinition) {
        return new ElementDefinitionAccessorR4(cache, elementDefinition);
    }

    /**
     * Forces the private final field {@code elementDefinition} back to {@code null}
     * (simulates an incompletely initialised instance, e.g. produced by an unsafe
     * deserialization framework that bypasses constructors).
     */
    private static void clearInternalElementDefinition(final ElementDefinitionAccessorR4 target) throws NoSuchFieldException, IllegalAccessException {
        Class<?> currentType = target.getClass();
        while (currentType != null) {
            try {
                final Field field = currentType.getDeclaredField("elementDefinition");
                field.setAccessible(true);
                field.set(target, null);
                return;
            } catch (final NoSuchFieldException ignored) {
                currentType = currentType.getSuperclass();
            }
        }
        throw new NoSuchFieldException("elementDefinition");
    }

    /**
     * Raw input pairs consumed by {@link #test_GetMax_ValueIsNormalizedByTheUnderlyingModel}.
     */
    static Stream<Arguments> normalizedMaxValues() {
        return Stream.of(Arguments.of("  1..1  ", "1..1"), Arguments.of("\t1..1\n", "1..1"));
    }

    // ---------------------------------------------------------------------
    @Test
    void test_GetMax_WithoutValue() {
        // given
        when(wrapped.hasMax()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getMax();
        // then
        assertThat(result).isEmpty();
        assertTrue(result.isEmpty());
        verify(wrapped, times(1)).hasMax();
        verify(wrapped, never()).getMax();
    }

    // ---------------------------------------------------------------------
    @Test
    void test_GetMax_WithValue() {
        // given
        when(wrapped.hasMax()).thenReturn(true);
        when(wrapped.getMax()).thenReturn("1..1");
        // when
        final Optional<String> result = accessor.getMax();
        // then
        assertThat(result).contains("1..1");
        assertEquals(Optional.of("1..1"), result);
        verify(wrapped, times(1)).hasMax();
        verify(wrapped, times(1)).getMax();
    }

    // ---------------------------------------------------------------------
    @Test
    void test_GetMax_WithEmptyString() {
        // given
        when(wrapped.hasMax()).thenReturn(true);
        when(wrapped.getMax()).thenReturn("");
        // when
        final Optional<String> result = accessor.getMax();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_GetMax_Cardinality() {
        // given
        when(wrapped.hasMax()).thenReturn(true);
        when(wrapped.getMax()).thenReturn("*");
        // when
        final Optional<String> result = accessor.getMax();
        // then
        assertThat(result).contains("*");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_GetMax_IsRepeatable() {
        // given
        when(wrapped.hasMax()).thenReturn(true);
        when(wrapped.getMax()).thenReturn("0..*");
        // when
        final Optional<String> first = accessor.getMax();
        final Optional<String> second = accessor.getMax();
        // then
        assertThat(first).isEqualTo(second);
        assertEquals(first, second);
        assertThat(second).contains("0..*");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_GetMax_DelegatesToWrappedElementDefinition() {
        // given
        when(wrapped.hasMax()).thenReturn(true);
        when(wrapped.getMax()).thenReturn("1..*");
        // when
        final Optional<String> result = accessor.getMax();
        // then
        assertThat(result).contains("1..*");
        verify(wrapped, times(1)).hasMax();
        verify(wrapped, times(1)).getMax();
        // no interaction with the cache is expected for a scalar property
        verify(cache, never()).getAccessor(any(), any());
    }

    /**
     * Scenario: the wrapped ElementDefinition carries a max value.
     * Expectation: a present Optional containing exactly the cardinality string -
     * neither parsing nor trimming happens inside getMax().
     */
    @ParameterizedTest(name = "max = \"{0}\" is passed through unchanged")
    @ValueSource(strings = { "1..1", "0..*", "1..2", "0..1" })
    void test_GetMax_PresentReturnsOptionalWithValue(final String max) {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax(max);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // when
        final Optional<String> result = localAccessor.getMax();
        // then
        assertNotNull(result, "getMax() must never return null - only a valid Optional.");
        assertTrue(result.isPresent());
        assertThat(result).contains(max);
        assertEquals(Optional.of(max), result);
    }

    /**
     * Scenario: a brand new ElementDefinition on which setMax() was never called.
     * Expectation: Optional.empty().
     */
    @Test
    void test_GetMax_MaxNeverSetReturnsEmptyOptional() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // when
        final Optional<String> result = localAccessor.getMax();
        // then
        assertThat(result).isEmpty();
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    /**
     * Edge case: HAPI's hasMax() treats an empty String as "not present".
     * Expectation: Optional.empty() - NOT Optional.of("").
     */
    @Test
    void test_GetMax_EmptyStringIsTreatedAsAbsent() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.setMax("");
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // when
        final Optional<String> result = localAccessor.getMax();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * Scenario: unrelated properties (id, short, definition, min) are populated while
     * max stays unset - they must not influence the branch decision.
     * Expectation: Optional.empty().
     */
    @Test
    void test_GetMax_UnrelatedPropertiesDoNotInfluenceTheBranch() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name.given");
        elementDefinition.setShort("Given name");
        elementDefinition.setDefinition("The given name of the patient.");
        elementDefinition.setMin(1);
        // deliberately NO setMax(...) -> hasMax() == false
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // when
        final Optional<String> result = localAccessor.getMax();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * The accessor reads the LIVE wrapped ElementDefinition instead of a snapshot:
     * setting a max after the first (empty) call must be visible immediately.
     */
    @Test
    void test_GetMax_ReadsLiveStateOfTheWrappedElementDefinition() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // when - no max yet
        final Optional<String> beforeMutation = localAccessor.getMax();
        // given - mutate the very same underlying model instance
        elementDefinition.setMax("0..1");
        // when
        final Optional<String> afterMutation = localAccessor.getMax();
        // then
        assertThat(beforeMutation).isEmpty();
        assertThat(afterMutation).contains("0..1");
    }

    /**
     * Robustness: a completely unset model (no id, no path, no max) must not cause a
     * NullPointerException - the result is simply an empty Optional.
     */
    @Test
    void test_GetMax_CompletelyUnsetElementDefinitionDoesNotThrow() {
        // given
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(new ElementDefinition());
        // when
        final Optional<String> result = localAccessor.getMax();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * HAPI's generated setter trims primitive strings before storing them, therefore
     * getMax() returns the normalized value (not the raw input).
     */
    @ParameterizedTest(name = "setMax(\"{0}\") -> Optional.of(\"{1}\")")
    @MethodSource("normalizedMaxValues")
    void test_GetMax_ValueIsNormalizedByTheUnderlyingModel(final String rawValue, final String expected) {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.setMax(rawValue);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // when
        final Optional<String> result = localAccessor.getMax();
        // then
        assertThat(result).contains(expected);
        assertEquals(Optional.of(expected), result);
    }

    /**
     * Boundary case between "present" and "absent": a whitespace-only string is marked
     * as unset by HAPI (Utilities.noString), hence hasMax() == false.
     * Expectation: Optional.empty() - never Optional.of("   ").
     */
    @Test
    void test_GetMax_WhitespaceOnlyValueIsTreatedAsAbsent() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.setMax("   ");
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // when
        final Optional<String> result = localAccessor.getMax();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * Explicitly passing null to the setter stores nothing, so hasMax() stays false.
     * getMax() must take the else branch without dereferencing anything (no NPE).
     */
    @Test
    void test_GetMax_NullValueIsTreatedAsAbsent() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.setMax(null);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // when
        final Optional<String> result = localAccessor.getMax();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * Clearing a previously set value must flip the branch decision back to the false
     * branch - proving that hasMax() is re-evaluated on every invocation.
     */
    @Test
    void test_GetMax_ClearingAPreviousValueFlipsBackToEmpty() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax("1..1");
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // when / then - first the value is present ...
        assertThat(localAccessor.getMax()).contains("1..1");
        // given - clear the value on the same model instance
        elementDefinition.setMax(null);
        // when / then - ... afterwards it is gone again
        assertThat(localAccessor.getMax()).isEmpty();
    }

    /**
     * Exception scenario: the accessor is built around a null model. Because getMax()
     * dereferences this.elementDefinition without a null guard, a
     * NullPointerException is raised - either eagerly during construction or lazily at
     * "this.elementDefinition.hasMax()". In no case an Optional is produced.
     */
    @Test
    void test_GetMax_NullElementDefinition_ThrowsNullPointerException() {
        // given / when / then
        assertThatThrownBy(() -> {
            final ElementDefinitionAccessorR4 brokenAccessor = new ElementDefinitionAccessorR4(cache, null);
            brokenAccessor.getMax();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Exception scenario reached without relying on the constructor: a corrupted /
     * incompletely initialised accessor whose internal model reference is null must
     * fail fast with a NullPointerException instead of returning a misleading
     * Optional.empty(). If the running JVM forbids clearing a final field, the test is
     * skipped instead of passing silently.
     */
    @Test
    void test_GetMax_ClearedInternalReference_ThrowsNullPointerException() {
        // given: a properly initialised accessor ...
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax("1..1");
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        assertThat(localAccessor.getMax()).contains("1..1");
        // ... whose internal model reference is forced back to null via reflection.
        try {
            clearInternalElementDefinition(localAccessor);
        } catch (final ReflectiveOperationException | RuntimeException ex) {
            // Java 12+ may refuse to overwrite a final field -> skip, do not fail silently.
            assumeTrue(false, "Cannot clear the final 'elementDefinition' field on this JVM: " + ex);
        }
        // when / then
        assertThatThrownBy(localAccessor::getMax).isInstanceOf(NullPointerException.class);
    }
}