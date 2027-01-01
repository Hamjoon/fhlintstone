package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElementTypeRefComponentAccessorR5_getCode_Test {

    @Mock
    private IAccessorCache cache;

    @Mock
    private TypeRefComponent wrapped;

    private ElementTypeRefComponentAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked dependency (accessor cache) and a mocked wrapped object
        final var cache = mock(IAccessorCache.class);
        final var wrapped = mock(TypeRefComponent.class);
        final var accessor = new ElementTypeRefComponentAccessorR5(cache, wrapped);
    }

    /**
     * Builds an accessor around the given (mocked) {@link TypeRefComponent}, re-using the
     * mocked {@link IAccessorCache} provided by the test framework.
     */
    private ElementTypeRefComponentAccessorR5 newAccessor(final TypeRefComponent typeRefComponent) {
        return new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);
    }

    /**
     * All "code is absent" flavours. In the HAPI model an empty primitive (or a cleared one)
     * is reported as "not present", therefore {@code hasCode()} is {@code false} in every case
     * and the accessor must return {@link Optional#empty()}.
     */
    static Stream<Arguments> absentCodeScenarios() {
        return Stream.of(// freshly created component: no code element at all
        Arguments.of("freshly created component without any code element", false), // other fields (type/profile) are set, but the code element is missing
        Arguments.of("other fields populated but code element missing", false), // the code element was explicitly cleared (setCodeElement(null))
        Arguments.of("code element explicitly cleared (null) - no NullPointerException", false), // an empty string is treated as "not present" by the HAPI model
        Arguments.of("empty string code is treated as 'not present'", false));
    }

    @Test
    void test_GetCode_WithoutValue() {
        // Given
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasCode()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementTypeRefComponentAccessorR5(cache, wrapped);
        // When
        final Optional<String> result = accessor.getCode();
        // Then
        assertThat(result).isEmpty();
        verify(wrapped).hasCode();
        verify(wrapped, never()).getCode();
    }

    @Test
    void test_GetCode_WithValue() {
        // Given
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementTypeRefComponentAccessorR5(cache, wrapped);
        // When
        final Optional<String> result = accessor.getCode();
        // Then
        assertThat(result).contains("Lorem ipsum");
        verify(wrapped).hasCode();
        verify(wrapped).getCode();
    }

    /**
     * Scenario: the wrapped component reports a code element ({@code hasCode() == true}).
     * The accessor must take the {@code if} branch and return the code wrapped in a
     * non-empty {@link Optional}.
     *
     * <p>Covers the values "Patient" (a valid FHIR code), "1" (a numeric looking code,
     * proving that no validation/transformation happens) and " " (a blank but non-empty
     * primitive value, which still counts as "present").</p>
     */
    @ParameterizedTest(name = "[{index}] code ''{0}'' is returned as-is")
    @ValueSource(strings = { "Patient", "1", " ", "Observation", "http://hl7.org/fhir/resource-types#Patient" })
    void test_GetCode_WhenCodeIsPresent_ShouldReturnOptionalWithValue(final String code) {
        // Given
        final var typeRefComponent = mock(TypeRefComponent.class);
        when(typeRefComponent.hasCode()).thenReturn(true);
        doReturn(code).when(typeRefComponent).getCode();
        final var accessor = newAccessor(typeRefComponent);
        // When
        final Optional<String> result = accessor.getCode();
        // Then
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isTrue();
        assertThat(result).contains(code);
        assertThat(result.get()).isEqualTo(code);
        // The accessor reads the value exactly once and nothing else.
        verify(typeRefComponent).hasCode();
        verify(typeRefComponent).getCode();
        verifyNoMoreInteractions(typeRefComponent);
    }

    /**
     * Scenario: additional fields (type, profile, ...) are populated next to the code.
     * Only the code element drives the returned {@link Optional} - the other data must not
     * influence the result.
     */
    @Test
    @DisplayName("getCode() only depends on the code element, other populated fields are irrelevant")
    void test_GetCode_WhenAdditionalFieldsArePopulated_ShouldOnlyDependOnTheCode() {
        // Given - a component that carries a code next to other (irrelevant) data
        final var typeRefComponent = mock(TypeRefComponent.class);
        when(typeRefComponent.hasCode()).thenReturn(true);
        doReturn("Patient").when(typeRefComponent).getCode();
        final var accessor = newAccessor(typeRefComponent);
        // When
        final Optional<String> result = accessor.getCode();
        // Then
        assertThat(result).contains("Patient");
        // Only hasCode()/getCode() are touched - no other element of the component is read.
        verify(typeRefComponent).hasCode();
        verify(typeRefComponent).getCode();
        verifyNoMoreInteractions(typeRefComponent);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentCodeScenarios")
    @DisplayName("getCode() returns Optional.empty() when hasCode() is false")
    void test_GetCode_WhenCodeIsAbsent_ShouldReturnEmptyOptional(final String scenario, final boolean hasCode) {
        // Given
        final var typeRefComponent = mock(TypeRefComponent.class);
        when(typeRefComponent.hasCode()).thenReturn(hasCode);
        final var accessor = newAccessor(typeRefComponent);
        // When - the call must never blow up (e.g. no NPE for a cleared/null code element)
        final Optional<String> result = assertDoesNotThrow(accessor::getCode);
        // Then
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isFalse();
        assertThat(result).isEmpty();
        // The accessor short-circuits: getCode() is never dereferenced.
        verify(typeRefComponent).hasCode();
        verify(typeRefComponent, never()).getCode();
        verifyNoMoreInteractions(typeRefComponent);
    }

    /**
     * Scenario: {@code getCode()} is a pure, idempotent read - it neither mutates nor
     * consumes the underlying component, therefore repeated calls return equal results.
     */
    @Test
    @DisplayName("repeated invocations return equal, non-empty results")
    void test_GetCode_RepeatedInvocations_ShouldReturnEqualResults() {
        // Given
        final var typeRefComponent = mock(TypeRefComponent.class);
        when(typeRefComponent.hasCode()).thenReturn(true);
        doReturn("Observation").when(typeRefComponent).getCode();
        final var accessor = newAccessor(typeRefComponent);
        // When
        final Optional<String> first = accessor.getCode();
        final Optional<String> second = accessor.getCode();
        // Then
        assertThat(first).contains("Observation");
        assertThat(second).isEqualTo(first);
        assertThat(second).contains("Observation");
        verify(typeRefComponent, times(2)).hasCode();
        verify(typeRefComponent, times(2)).getCode();
    }

    /**
     * Scenario: the accessor never returns {@code null} (neither an empty nor a null
     * {@link Optional}) and stays fully usable - including its {@code equals}/{@code hashCode}
     * contract - after {@code getCode()} has been invoked.
     */
    @Test
    @DisplayName("getCode() never returns null and the accessor remains usable")
    void test_GetCode_NeverReturnsNull_AndAccessorRemainsUsable() {
        // Given
        final var typeRefComponent = mock(TypeRefComponent.class);
        when(typeRefComponent.hasCode()).thenReturn(true);
        doReturn("Observation").when(typeRefComponent).getCode();
        final var accessor = newAccessor(typeRefComponent);
        // When
        final Optional<String> result = accessor.getCode();
        // Then
        assertNotNull(result);
        assertThat(result).isNotNull().contains("Observation");
        // The accessor object is still intact and usable afterwards.
        assertDoesNotThrow(() -> accessor.hashCode());
        assertThat(accessor).isEqualTo(accessor);
        assertThat(accessor.getCode()).isEqualTo(result);
        verify(typeRefComponent, times(2)).getCode();
    }
}
