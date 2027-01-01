package de.fhlintstone.accessors.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Arrays;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ConceptReferenceComponentAccessorR4_getDisplay_Test {

    /**
     * Dependency of the target class (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR R4 model object.
     */
    @Mock
    private ConceptReferenceComponent component;

    /**
     * The object under test.
     */
    private ConceptReferenceComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: an accessor wrapping a (mocked) ConceptReferenceComponent
        accessor = new ConceptReferenceComponentAccessorR4(cache, component);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    /**
     * Creates an accessor around a real (non mocked) HAPI model object.
     *
     * @param model the model object to wrap
     * @return a freshly created accessor - never {@code null}
     */
    private ConceptReferenceComponentAccessorR4 accessorFor(final ConceptReferenceComponent model) {
        final ConceptReferenceComponentAccessorR4 result = new ConceptReferenceComponentAccessorR4(cache, model);
        assertNotNull(result, "The accessor under test must have been created.");
        return result;
    }

    /**
     * Supplies a set of "exotic" display values used by the boundary test below.
     *
     * @return the test arguments (label + value)
     */
    static Stream<Arguments> unusualDisplayValues() {
        final char[] filler = new char[10_000];
        Arrays.fill(filler, 'A');
        return Stream.of(Arguments.of("whitespace only", "   "), Arguments.of("single character", "x"), Arguments.of("10000 characters", new String(filler)), Arguments.of("control characters", "Line1\tLine2\nLine3\r"), Arguments.of("markup and quotes", "<b>Bold</b> & \"quoted\" &amp; text"), Arguments.of("emoji and CJK", "Emoji \uD83D\uDE00 and CJK \u6D4B\u8BD5"));
    }

    @Test
    @DisplayName("getDisplay() returns an empty Optional if the wrapped component has no display")
    void testGetDisplayWithoutValue() {
        // GIVEN
        when(component.hasDisplay()).thenReturn(false);
        // WHEN
        final Optional<String> result = accessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null.");
        assertTrue(result.isEmpty(), "getDisplay() must be empty when no display is present.");
        verify(component).hasDisplay();
        verify(component, never()).getDisplay();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getDisplay() returns the display of the wrapped component if present")
    void testGetDisplayWithValue() {
        // GIVEN
        final String expected = "Lorem ipsum";
        when(component.hasDisplay()).thenReturn(true);
        when(component.getDisplay()).thenReturn(expected);
        // WHEN
        final Optional<String> result = accessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null.");
        assertTrue(result.isPresent(), "getDisplay() must contain a value.");
        assertEquals(expected, result.get());
        verify(component).hasDisplay();
        verify(component).getDisplay();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getDisplay() returns an empty Optional for a real, empty component")
    void testGetDisplayWithRealEmptyComponent() {
        // GIVEN
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        assertFalse(realComponent.hasDisplay(), "Precondition: a fresh component has no display.");
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        // WHEN
        final Optional<String> result = realAccessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null.");
        assertTrue(result.isEmpty(), "A fresh component has no display, so the result must be empty.");
        assertEquals(Optional.empty(), result);
    }

    @Test
    @DisplayName("getDisplay() returns the display of a real, populated component")
    void testGetDisplayWithRealPopulatedComponent() {
        // GIVEN
        final String expected = "Display Value";
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplay(expected);
        assertTrue(realComponent.hasDisplay(), "Precondition: the component must report a display.");
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        // WHEN
        final Optional<String> result = realAccessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null.");
        assertTrue(result.isPresent(), "getDisplay() must contain a value.");
        assertEquals(expected, result.get());
        assertEquals(Optional.of(expected), result);
    }

    @Test
    @DisplayName("getDisplay() unwraps a display value set via setDisplayElement(...)")
    void testGetDisplayViaDisplayElementSetter() {
        // GIVEN: the display element is created through the element based setter
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplayElement(new StringType("Another Display"));
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        // WHEN
        final Optional<String> result = realAccessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null.");
        assertTrue(result.isPresent(), "The attached display element must be detected.");
        assertEquals("Another Display", result.get());
    }

    @ParameterizedTest(name = "display is returned untrimmed: \"{0}\"")
    @ValueSource(strings = { "  Spaced Display  ", "   " })
    @DisplayName("getDisplay() applies no trimming / no blank check (only presence matters)")
    void testGetDisplayPerformsNoTrimmingNorBlankCheck(final String rawDisplay) {
        // GIVEN: the model reports the display as present - the accessor must not inspect content
        when(component.hasDisplay()).thenReturn(true);
        when(component.getDisplay()).thenReturn(rawDisplay);
        // WHEN
        final Optional<String> result = accessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null.");
        assertTrue(result.isPresent(), "A present display must never be discarded by the accessor.");
        assertEquals(rawDisplay, result.get(), "The raw value must be returned unchanged.");
        assertEquals(rawDisplay.length(), result.get().length(), "No trimming may take place.");
        verify(component).hasDisplay();
        verify(component).getDisplay();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getDisplay() preserves special characters (umlauts, punctuation) verbatim")
    void testGetDisplayPreservesSpecialCharacters() {
        // GIVEN
        final String expected = "D\u00e4s original \u00c4rzte \u2013 Sonderzeichen!";
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplay(expected);
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        // WHEN
        final Optional<String> result = realAccessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null.");
        assertTrue(result.isPresent(), "getDisplay() must contain a value.");
        assertEquals(expected, result.get(), "No escaping / encoding may be applied by the accessor.");
    }

    @Test
    @DisplayName("getDisplay() returns an empty Optional after setDisplay(null)")
    void testGetDisplayAfterSetDisplayNull() {
        // GIVEN
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplay(null);
        assertFalse(realComponent.hasDisplay(), "Precondition: a null display is 'no value'.");
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        // WHEN
        final Optional<String> result = realAccessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null.");
        assertTrue(result.isEmpty(), "No display element -> empty Optional.");
        assertEquals(Optional.empty(), result);
    }

    @Test
    @DisplayName("getDisplay() returns an empty Optional after the display has been reset")
    void testGetDisplayAfterResettingPreviouslySetDisplay() {
        // GIVEN: a state transition set -> reset
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplay("Temporary Display");
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        assertTrue(realAccessor.getDisplay().isPresent(), "Precondition: display must be present.");
        // WHEN: the display is removed again
        realComponent.setDisplay(null);
        final Optional<String> result = realAccessor.getDisplay();
        // THEN: the accessor reflects the current state of the wrapped component
        assertNotNull(result, "getDisplay() must never return null.");
        assertFalse(realComponent.hasDisplay(), "The display element must be gone.");
        assertTrue(result.isEmpty(), "After resetting the display the result must be empty.");
    }

    @Test
    @DisplayName("getDisplay() mirrors the model's decision for an empty display string")
    void testGetDisplayWithEmptyString() {
        // GIVEN
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplay("");
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        // WHEN
        final Optional<String> result = realAccessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null.");
        // Whether an empty string counts as "present" is decided by the HAPI model itself
        // (an empty string is normally normalised to "no value"); the accessor must mirror it 1:1.
        assertEquals(realComponent.hasDisplay(), result.isPresent(), "The accessor must expose exactly what component.hasDisplay() reports.");
        if (result.isPresent()) {
            assertEquals("", result.get());
        } else {
            assertEquals(Optional.empty(), result, "An empty display must yield Optional.empty().");
        }
    }

    @Test
    @DisplayName("getDisplay() is idempotent and null safe for a component without display")
    void testGetDisplayIsIdempotentWithoutValue() {
        // GIVEN
        when(component.hasDisplay()).thenReturn(false);
        // WHEN
        final Optional<String> first = accessor.getDisplay();
        final Optional<String> second = accessor.getDisplay();
        // THEN
        assertNotNull(first, "The first call must never return null.");
        assertNotNull(second, "The second call must never return null.");
        assertTrue(first.isEmpty(), "The first result must be empty.");
        assertTrue(second.isEmpty(), "The second result must be empty as well.");
        assertEquals(first, second, "Repeated calls must deliver equal results.");
        verify(component, times(2)).hasDisplay();
        verify(component, never()).getDisplay();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getDisplay() is a pure read operation - the wrapped component stays untouched")
    void testGetDisplayIsAPureReadOperation() {
        // GIVEN
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplay("My Display");
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        // WHEN
        final Optional<String> first = realAccessor.getDisplay();
        final Optional<String> second = realAccessor.getDisplay();
        // THEN
        assertEquals(Optional.of("My Display"), first);
        assertEquals(first, second, "Repeated calls must deliver equal results.");
        assertEquals("My Display", realComponent.getDisplay(), "The model must not be modified.");
        assertTrue(realComponent.hasDisplay(), "The model must still report a display.");
    }

    @Test
    @DisplayName("getDisplay() is independent from other elements such as the code")
    void testGetDisplayIsIndependentFromOtherElements() {
        // GIVEN
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setCode("http://terminology.example.org/CodeSystem#abc");
        realComponent.setDisplay("My Display");
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        // WHEN
        final Optional<String> displayResult = realAccessor.getDisplay();
        final Optional<String> codeResult = realAccessor.getCode();
        // THEN
        assertNotNull(displayResult, "getDisplay() must never return null.");
        assertEquals(Optional.of("My Display"), displayResult, "getDisplay() must return only the display value.");
        assertNotNull(codeResult, "getCode() must never return null.");
        assertTrue(codeResult.isPresent(), "Setting a display must not destroy the code element.");
    }

    @Test
    @DisplayName("getDisplay() delivers the same result for an accessor built from a copied component")
    void testGetDisplayForCopiedComponent() {
        // GIVEN
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplay("Display");
        final ConceptReferenceComponent copy = (ConceptReferenceComponent) realComponent.copy();
        final ConceptReferenceComponentAccessorR4 originalAccessor = accessorFor(realComponent);
        final ConceptReferenceComponentAccessorR4 copyAccessor = accessorFor(copy);
        // WHEN
        final Optional<String> originalResult = originalAccessor.getDisplay();
        final Optional<String> copyResult = copyAccessor.getDisplay();
        // THEN
        assertEquals(Optional.of("Display"), originalResult);
        assertEquals(originalResult, copyResult, "A copy must behave identically.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("unusualDisplayValues")
    @DisplayName("getDisplay() passes unusual/boundary display values through unchanged")
    void testUnusualDisplayValuesArePassedThroughVerbatim(final String label, final String display) {
        // GIVEN
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplay(display);
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        // WHEN
        final Optional<String> result = realAccessor.getDisplay();
        // THEN
        assertNotNull(result, "getDisplay() must never return null - scenario: " + label);
        // Presence is decided exclusively by the model (hasDisplay()), never by the accessor.
        assertEquals(realComponent.hasDisplay(), result.isPresent(), "Presence must mirror component.hasDisplay() - scenario: " + label);
        if (result.isPresent()) {
            assertEquals(display, result.get(), "The value must be returned byte-for-byte - scenario: " + label);
            assertEquals(display.length(), result.get().length(), "No truncation, sanitising or re-encoding may happen - scenario: " + label);
        }
    }

    @Test
    @DisplayName("getDisplay() reads the live display element (late value assignment)")
    void testGetDisplayReadsLiveElementInstance() {
        // GIVEN: the element is attached first and its value assigned afterwards
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        final StringType element = new StringType();
        realComponent.setDisplayElement(element);
        assertFalse(realComponent.hasDisplay(), "Precondition: the element is still empty.");
        final ConceptReferenceComponentAccessorR4 realAccessor = accessorFor(realComponent);
        assertTrue(realAccessor.getDisplay().isEmpty(), "Precondition: no value yet -> empty Optional.");
        // WHEN: the already attached element receives its value
        element.setValue("Late Value");
        final Optional<String> result = realAccessor.getDisplay();
        // THEN: the accessor sees the live element, not a snapshot taken at construction time
        assertNotNull(result, "getDisplay() must never return null.");
        assertEquals(Optional.of("Late Value"), result);
    }
}
