package de.fhlintstone.accessors.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptPropertyComponentAccessorR5_getCode_Test {

    private static IAccessorCache cache;

    @Mock
    private ConceptPropertyComponent property;

    private ConceptPropertyComponentAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator of the accessor and is not
        // touched by getCode(). A shared mock is sufficient for all test cases.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        property = mock(ConceptPropertyComponent.class);
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        property = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Test data supplier for {@link #test_GetCode_WhenCodeIsPresent_ShouldWrapValueVerbatim(String, String)}.
     */
    static Stream<Arguments> presentCodeValues() {
        return Stream.of(// Typical coded value / URI
        arguments("http://example.com/code-system#active", "http://example.com/code-system#active"), // Boundary: shortest possible valid value
        arguments("a", "a"), // Whitespace and special characters must be preserved verbatim
        arguments("   display text with spaces & symbols !@#$%   ", "   display text with spaces & symbols !@#$%   "));
    }

    @Test
    void test_GetCode_WithoutValue() {
        when(property.hasCode()).thenReturn(false);
        final Optional<String> code = accessor.getCode();
        assertNotNull(code, "The returned Optional must never be null.");
        assertTrue(code.isEmpty(), "Expected an empty Optional if the wrapped component has no code.");
        verify(property).hasCode();
        verify(property, never()).getCode();
    }

    @Test
    void test_GetCode_WithValue() {
        final String expected = "Lorem ipsum";
        when(property.hasCode()).thenReturn(true);
        when(property.getCode()).thenReturn(expected);
        final Optional<String> code = accessor.getCode();
        assertNotNull(code, "The returned Optional must never be null.");
        assertTrue(code.isPresent(), "Expected a present Optional if the wrapped component has a code.");
        assertEquals(expected, code.get());
        verify(property).hasCode();
        verify(property).getCode();
    }

    @Test
    void test_GetCode_WithEmptyStringValue() {
        final String expected = "";
        when(property.hasCode()).thenReturn(true);
        when(property.getCode()).thenReturn(expected);
        final Optional<String> code = accessor.getCode();
        assertNotNull(code, "The returned Optional must never be null.");
        assertTrue(code.isPresent(), "An empty but set code must still be reported as present.");
        assertEquals(expected, code.get());
    }

    @Test
    void test_GetCode_IsIdempotent() {
        final String expected = "dolor";
        when(property.hasCode()).thenReturn(true);
        when(property.getCode()).thenReturn(expected);
        final Optional<String> first = accessor.getCode();
        final Optional<String> second = accessor.getCode();
        assertEquals(first, second, "Repeated invocations must yield equal results.");
        assertEquals(expected, second.orElse(null));
        verify(property, times(2)).hasCode();
        verify(property, times(2)).getCode();
    }

    /**
     * Scenario (real object variant of the above): a freshly created
     * {@link ConceptPropertyComponent} without any code assigned.
     * Expected: {@code getCode()} yields an empty {@link Optional}.
     */
    @Test
    void test_GetCode_RealComponentWithoutCodeAssigned() {
        // Arrange: a real component whose "code" primitive is still unset (null).
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        accessor = new ConceptPropertyComponentAccessorR5(cache, component);
        // Act
        final Optional<String> code = accessor.getCode();
        // Assert
        assertNotNull(code, "The returned Optional must never be null.");
        assertTrue(code.isEmpty(), "A component without a code must result in an empty Optional.");
    }

    /**
     * Parameterized test covering the TRUE branch of
     * {@code if (this.property.hasCode())} with several representative values:
     * <ul>
     *   <li>a typical URI / coded value,</li>
     *   <li>the shortest possible valid value (single character),</li>
     *   <li>a value containing leading/trailing whitespace and special characters.</li>
     * </ul>
     * In all cases the accessor must pass the value through verbatim, i.e. no
     * trimming, escaping or validation may be applied.
     */
    @ParameterizedTest(name = "[{index}] code = \"{0}\"")
    @MethodSource("presentCodeValues")
    void test_GetCode_WhenCodeIsPresent_ShouldWrapValueVerbatim(final String codeValue, final String expected) {
        // Arrange: build a real (unmocked) component holding the given code and
        // wrap it in a dedicated accessor instance.
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode(codeValue);
        accessor = new ConceptPropertyComponentAccessorR5(cache, component);
        // Act
        final Optional<String> code = accessor.getCode();
        // Assert
        assertNotNull(code, "The returned Optional must never be null.");
        assertTrue(code.isPresent(), "A component with a code must result in a present Optional.");
        assertEquals(expected, code.get(), "The code must be returned unchanged (no normalization).");
        assertEquals(component.getCode(), code.get(), "The value must equal the one stored in the component.");
    }

    /**
     * Scenario: the code of the wrapped component is changed after the accessor
     * has been created.
     * Expected: because the accessor holds a live reference to the component, the
     * change is immediately reflected by subsequent calls.
     */
    @Test
    void test_GetCode_ReflectsLaterChangesOfTheWrappedComponent() {
        // Arrange
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode("first");
        accessor = new ConceptPropertyComponentAccessorR5(cache, component);
        assertEquals(Optional.of("first"), accessor.getCode(), "Initial code must be exposed.");
        // Act: mutate the wrapped element
        component.setCode("second");
        // Assert
        assertEquals(Optional.of("second"), accessor.getCode(), "The accessor must expose the current code.");
    }
}
