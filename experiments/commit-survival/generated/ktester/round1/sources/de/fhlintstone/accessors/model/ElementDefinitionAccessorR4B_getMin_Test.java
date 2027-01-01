package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.hl7.fhir.r4b.model.ElementDefinition;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
// import org.hl7.fhir.r4b.datatypes.IntegerType;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4B_getMin_Test {

    /**
     * Dependency of the class under test (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR R4B model object.
     */
    @Mock
    private ElementDefinition elementDefinition;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a fresh accessor wrapping the mocked ElementDefinition.
        accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test.
        accessor = null;
    }

    /**
     * Builds a fresh accessor around a real (non mocked) {@link ElementDefinition}.
     */
    private ElementDefinitionAccessorR4B accessorFor(final ElementDefinition definition) {
        return new ElementDefinitionAccessorR4B(cache, definition);
    }

    /**
     * Creates a real {@link ElementDefinition} carrying the given path and cardinality.
     */
    private static ElementDefinition realElementDefinition(final String path, final int min) {
        final ElementDefinition definition = new ElementDefinition();
        definition.setPath(path);
        definition.setMin(min);
        return definition;
    }

    /**
     * Forces the private final field {@code elementDefinition} of the accessor to {@code null}
     * (reflection is required because the field is neither visible nor assignable directly).
     */
    private static void nullifyBackingModel(final ElementDefinitionAccessorR4B target) throws Exception {
        final Field field = ElementDefinitionAccessorR4B.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(target, null);
        assertNull(field.get(target), "precondition: the backing model must be null now");
    }

    @Test
    void test_GetMin_WithoutValue() {
        // Given
        when(elementDefinition.hasMin()).thenReturn(false);
        // When
        final Optional<Integer> result = accessor.getMin();
        // Then
        assertThat(result).isEmpty();
        assertFalse(result.isPresent());
        verify(elementDefinition).hasMin();
        verify(elementDefinition, never()).getMin();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetMin_WithValue() {
        // Given
        final int min = 3;
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(min);
        // When
        final Optional<Integer> result = accessor.getMin();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains(min);
        assertEquals(min, result.get().intValue());
        verify(elementDefinition).hasMin();
        verify(elementDefinition).getMin();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetMin_WithZeroValue() {
        // Given
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(0);
        // When
        final Optional<Integer> result = accessor.getMin();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains(0);
        verify(elementDefinition).hasMin();
        verify(elementDefinition).getMin();
    }

    /**
     * True branch driven by the mock: every value reported by the underlying model must be
     * wrapped into a present {@link Optional}. Covers 0 (falsy-looking boundary), typical
     * mandatory cardinalities and a large value close to {@code Integer.MAX_VALUE}.
     */
    @ParameterizedTest(name = "min = {0} is reported as present")
    @ValueSource(ints = { 0, 1, 3, 5, 987654321 })
    @DisplayName("getMin(): hasMin() == true -> Optional.of(value)")
    void test_GetMin_HasMinTrue_WrapsValueIntoPresentOptional(final int min) {
        // Given
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(min);
        // When
        final Optional<Integer> result = accessor.getMin();
        // Then
        assertThat(result).isPresent().contains(min);
        assertTrue(result.isPresent(), "the Optional must be present whenever hasMin() is true");
        assertEquals(Integer.valueOf(min), result.get(), "the value must be delegated unchanged");
        verify(elementDefinition).hasMin();
        verify(elementDefinition).getMin();
        verifyNoMoreInteractions(elementDefinition);
        verifyNoInteractions(cache);
    }

    /**
     * Same true branch, but exercised against a real (non mocked) {@link ElementDefinition}
     * carrying realistic paths such as "Patient.name" / "Patient.name.family".
     */
    @ParameterizedTest(name = "real model path ''{0}'' with min = {1}")
    @CsvSource({ "Patient.name, 0", "Patient.name, 1", "Patient.name.family, 5", "Patient, 987654321" })
    @DisplayName("getMin(): real ElementDefinition with min -> value passed through")
    void test_GetMin_RealElementDefinitionsWithMin_ReturnsValue(final String path, final int min) {
        // Given
        final ElementDefinition definition = realElementDefinition(path, min);
        final ElementDefinitionAccessorR4B realAccessor = accessorFor(definition);
        // When
        final Optional<Integer> result = realAccessor.getMin();
        // Then
        assertTrue(definition.hasMin(), "precondition: the real model really carries a min");
        assertThat(result).isPresent().contains(min);
        assertEquals(Integer.valueOf(min), result.get());
        verifyNoInteractions(cache);
    }

    /**
     * Idempotency / statelessness: repeated invocations consistently take the true branch and
     * return equal results; the underlying model is never mutated by the accessor.
     */
    @Test
    @DisplayName("getMin(): repeated invocations are idempotent and do not mutate the model")
    void test_GetMin_RepeatedInvocations_AreIdempotent() {
        // Given
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(1);
        // When
        final Optional<Integer> first = accessor.getMin();
        final Optional<Integer> second = accessor.getMin();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(1);
        assertThat(second).contains(1);
        verify(elementDefinition, times(2)).hasMin();
        verify(elementDefinition, times(2)).getMin();
        verifyNoMoreInteractions(elementDefinition);
        verifyNoInteractions(cache);
    }

    /**
     * Cleared-value case: the min was assigned and removed again afterwards, so {@code hasMin()}
     * falls back to {@code false} and the else branch must be executed.
     */
    @Test
    @DisplayName("getMin(): min removed again -> Optional.empty()")
    void test_GetMin_MinAssignedAndClearedAgain_ReturnsEmptyOptional() {
        // Given
        final ElementDefinition definition = new ElementDefinition();
        definition.setPath("Patient.name");
        definition.setMin(4);
        assertThat(definition.hasMin()).isTrue();
        // ... and cleared afterwards (an empty primitive is treated as "absent")
        definition.setMinElement(new IntegerType());
        assertThat(definition.hasMin()).isFalse();
        // When
        final Optional<Integer> result = accessorFor(definition).getMin();
        // Then
        assertThat(result).isEmpty();
        assertFalse(result.isPresent());
    }

    /**
     * Deserialization scenario: the snapshot element {@code {"id":"Patient","path":"Patient"}} of
     * the minimal StructureDefinition payload
     * {@code {"resourceType":"Bundle","entry":[{"resource":{"resourceType":"StructureDefinition",
     * "snapshot":{"element":[{"id":"Patient","path":"Patient"}]}}}]}} carries no "min" attribute.
     * The resulting object shape is identical to the programmatic construction used here, hence the
     * false branch behaves exactly the same.
     */
    @Test
    @DisplayName("getMin(): element parsed from a minimal payload without 'min' -> Optional.empty()")
    void test_GetMin_DeserializedMinimalPayloadWithoutMin_ReturnsEmptyOptional() {
        // Given
        final ElementDefinition definition = new ElementDefinition();
        definition.setPath("Patient");
        // When
        final Optional<Integer> result = accessorFor(definition).getMin();
        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertFalse(result.isPresent());
    }

    /**
     * Null-safety of the absence branch: the method always returns a non-null {@link Optional}
     * wrapper (no NPE for the caller) when the min element is missing.
     */
    @Test
    @DisplayName("getMin(): absence branch always returns a non-null Optional wrapper")
    void test_GetMin_MissingMin_ReturnsNonNullOptionalWrapper() {
        // Given
        when(elementDefinition.hasMin()).thenReturn(false);
        // When
        final Optional<Integer> result = accessor.getMin();
        // Then
        assertNotNull(result, "the returned Optional itself must never be null");
        assertThat(result).isEmpty();
        assertDoesNotThrow(() -> result.orElse(0));
        assertEquals(0, result.orElse(0).intValue());
    }

    /**
     * Representation path: a min supplied through the primitive wrapper element
     * ({@code setMinElement(new IntegerType(7))}) instead of the convenience setter
     * {@code setMin(7)} must be reported identically.
     */
    @Test
    @DisplayName("getMin(): min supplied via setMinElement(...) is reported identically")
    void test_GetMin_ValueSuppliedViaPrimitiveWrapperElement_ReturnsSameValue() {
        // Given
        final ElementDefinition definition = new ElementDefinition();
        definition.setPath("Patient.name");
        final IntegerType minElement = new IntegerType();
        minElement.setValue(7);
        definition.setMinElement(minElement);
        assertThat(definition.hasMin()).isTrue();
        // When
        final Optional<Integer> result = accessorFor(definition).getMin();
        // Then
        assertThat(result).isPresent().contains(7);
        assertEquals(7, result.get().intValue());
    }

    /**
     * Upper boundary of the Integer domain: no overflow, sign flip or NumberFormatException.
     */
    @Test
    @DisplayName("getMin(): Integer.MAX_VALUE is passed through unchanged")
    void test_GetMin_IntegerMaxValue_NoOverflow() {
        // Given
        final ElementDefinition definition = realElementDefinition("Patient.birthDate", Integer.MAX_VALUE);
        // When
        final Optional<Integer> result = accessorFor(definition).getMin();
        // Then
        assertThat(result).isPresent().contains(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, result.get().intValue());
    }

    /**
     * Negative-value robustness: the accessor performs no validation, clamping or sanitisation,
     * therefore a semantically invalid cardinality is wrapped and returned as-is.
     */
    @Test
    @DisplayName("getMin(): negative min is returned as-is (no validation)")
    void test_GetMin_NegativeValue_NoValidationOrClamping() {
        // Given
        final ElementDefinition definition = realElementDefinition("Patient.deceased[x]", -1);
        // When
        final Optional<Integer> result = accessorFor(definition).getMin();
        // Then
        assertThat(result).isPresent().contains(-1);
        assertEquals(-1, result.get().intValue());
    }

    /**
     * The nesting depth / array index of the element path has no influence on the true branch -
     * only the presence of the min element matters.
     */
    @Test
    @DisplayName("getMin(): deeply nested path with array index does not affect the result")
    void test_GetMin_DeeplyNestedPathWithArrayIndex_ReturnsValue() {
        // Given
        final ElementDefinition definition = realElementDefinition("Patient.address.line[3].city", 2);
        // When
        final Optional<Integer> result = accessorFor(definition).getMin();
        // Then
        assertThat(result).isPresent().contains(2);
        assertEquals(2, result.get().intValue());
    }

    /**
     * Null-safety probe: the focal method dereferences {@code this.elementDefinition} without any
     * null guard, so a null backed accessor must fail fast with a {@link NullPointerException}
     * instead of silently returning {@code Optional.empty()}. If the creation route already
     * rejects the null source model, that is accepted as well - the caller must never receive an
     * empty Optional for a null model.
     */
    @Test
    @DisplayName("getMin(): accessor created with a null model fails fast (NPE), never Optional.empty()")
    void test_GetMin_AccessorCreatedWithNullModel_FailsFast() {
        // Given
        final ElementDefinitionAccessorR4B nullBackedAccessor;
        try {
            nullBackedAccessor = new ElementDefinitionAccessorR4B(cache, (ElementDefinition) null);
        } catch (final RuntimeException creationFailure) {
            // Equally acceptable: the factory/creation route rejects the null source model.
            assertThat(creationFailure).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
            verifyNoInteractions(cache);
            return;
        }
        // When / Then
        assertNotNull(nullBackedAccessor);
        assertThrows(NullPointerException.class, nullBackedAccessor::getMin, "the missing null check must surface as a NullPointerException");
        verifyNoInteractions(cache);
    }

    /**
     * Integration level view of the same null-dereference path: the accessor is completely
     * self contained, therefore a corrupted (nulled) backing model must never trigger a fallback
     * lookup in the {@link IAccessorCache} nor produce an empty Optional.
     */
    @Test
    @DisplayName("getMin(): nulled backing model does not fall back to a cache lookup")
    void test_GetMin_NulledBackingModel_DoesNotFallBackToCacheLookup() throws Exception {
        // Given: a valid accessor whose private backing field is forced to null
        final ElementDefinitionAccessorR4B validAccessor = accessorFor(realElementDefinition("Patient.name", 1));
        assertThat(validAccessor.getMin()).contains(1);
        nullifyBackingModel(validAccessor);
        // When / Then
        assertThrows(NullPointerException.class, validAccessor::getMin);
        verifyNoInteractions(cache);
    }

    /**
     * Reproducibility of the missing defensive null handling after successful construction:
     * the exception originates from the absent null check, not from the constructor.
     */
    @Test
    @DisplayName("getMin(): private field nulled via reflection afterwards -> NPE")
    void test_GetMin_PrivateFieldNulledByReflection_ThrowsNullPointerException() throws Exception {
        // Given
        final ElementDefinition definition = realElementDefinition("Patient.name", 1);
        final ElementDefinitionAccessorR4B validAccessor = accessorFor(definition);
        assertThat(validAccessor.getMin()).contains(1);
        // When: the private final backing field is nulled out afterwards
        nullifyBackingModel(validAccessor);
        // Then
        assertThrows(NullPointerException.class, validAccessor::getMin);
    }
}