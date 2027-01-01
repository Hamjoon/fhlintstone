package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link ConceptReferenceComponentAccessorR4}.
 *
 * Public methods extracted from the class:
 * <ul>
 *   <li>public ConceptReferenceComponentAccessorR4(IAccessorCache cache,
 *       ConceptReferenceComponent component)</li>
 *   <li>public Optional<String> getCode()</li>
 *   <li>public Optional<String> getDisplay()</li>
 * </ul>
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behavior when the wrapped {@link ConceptReferenceComponent} has a code/display.</li>
 *   <li>Behaviour when the wrapped component does **not** have a code/display.</li>
 *   <li>Edge‑case handling when {@code null} is supplied as the wrapped component.</li>
 *   <li>Interaction between the two accessor methods (they are independent).</li>
 * </ul>
 */
public class ConceptReferenceComponentAccessorR4Test {

    /** Helper to create a dummy cache – the accessor does not use the cache in the current implementation. */
    private static IAccessorCache dummyCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void getCode_ReturnsPresentOptional_WhenComponentHasCode() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("ABC123");
        IAccessorCache cache = dummyCache();

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("ABC123", result.get());
    }

    @Test
    public void getCode_ReturnsEmptyOptional_WhenComponentHasNoCode() {
        // arrange – component without a code
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        IAccessorCache cache = dummyCache();

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected Optional to be empty", result.isPresent());
    }

    @Test
    public void getDisplay_ReturnsPresentOptional_WhenComponentHasDisplay() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Human readable");
        IAccessorCache cache = dummyCache();

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertTrue(result.isPresent());
        assertEquals("Human readable", result.get());
    }

    @Test
    public void getDisplay_ReturnsEmptyOptional_WhenComponentHasNoDisplay() {
        // arrange – component without a display
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        IAccessorCache cache = dummyCache();

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertFalse(result.isPresent());
    }

    @Test
    public void getCodeAndGetDisplay_AreIndependent() {
        // arrange – component with only code set
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("CODE_ONLY");
        IAccessorCache cache = dummyCache();

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // act
        Optional<String> codeResult = accessor.getCode();
        Optional<String> displayResult = accessor.getDisplay();

        // assert
        assertThat(codeResult, is(Optional.of("CODE_ONLY")));
        assertThat(displayResult, is(Optional.empty()));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_ThrowsNullPointerException_WhenComponentIsNull() {
        // The class does not guard against a null component; a later call to
        // getCode() or getDisplay() will dereference it and throw NPE.
        IAccessorCache cache = dummyCache();
        new ConceptReferenceComponentAccessorR4(cache, null);
    }

    @Test
    public void getCode_ThrowsNullPointerException_WhenComponentWasNull() {
        // arrange – create accessor with a null component via reflection to bypass the
        // constructor guard (the constructor itself would already NPE, but we still
        // verify the behaviour of the method when the internal field is null).
        IAccessorCache cache = dummyCache();
        ConceptReferenceComponentAccessorR4 accessor = createAccessorWithNullComponent(cache);

        // act & assert
        try {
            accessor.getCode();
            fail("Expected NullPointerException when component is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void getDisplay_ThrowsNullPointerException_WhenComponentWasNull() {
        // arrange
        IAccessorCache cache = dummyCache();
        ConceptReferenceComponentAccessorR4 accessor = createAccessorWithNullComponent(cache);

        // act & assert
        try {
            accessor.getDisplay();
            fail("Expected NullPointerException when component is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /**
     * Utility that uses reflection to create an instance whose {@code component}
     * field is {@code null}. This allows us to test the behaviour of the accessor
     * methods when the internal wrapped model object is missing.
     */
    private static ConceptReferenceComponentAccessorR4 createAccessorWithNullComponent(IAccessorCache cache) {
        try {
            // Use the public constructor with a non‑null dummy component first
            ConceptReferenceComponent dummy = new ConceptReferenceComponent();
            ConceptReferenceComponentAccessorR4 accessor =
                    new ConceptReferenceComponentAccessorR4(cache, dummy);

            // Then replace the private final field via reflection
            java.lang.reflect.Field field = ConceptReferenceComponentAccessorR4.class
                    .getDeclaredField("component");
            field.setAccessible(true);
            field.set(accessor, null);
            return accessor;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create accessor with null component", e);
        }
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks (optional but useful)
     * ---------------------------------------------------------------------- */

    @Test
    public void toString_DoesNotThrowAndReturnsNonNull() {
        // The toString implementation is inherited from BaseAccessorR4.
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        IAccessorCache cache = dummyCache();
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        String s = accessor.toString();

        assertNotNull("toString() should never return null", s);
        assertThat(s, not(isEmptyOrNullString()));
    }
}
