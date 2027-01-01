package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ConceptReferenceComponentAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal usage – when the wrapped {@link ConceptReferenceComponent} contains a code / display</li>
 *   <li>absence of values – when the wrapped component does not have a code / display</li>
 *   <li>edge cases – empty strings as values</li>
 *   <li>defensive behaviour – the accessor should not throw unexpected exceptions for a null cache</li>
 * </ul>
 */
public class ConceptReferenceComponentAccessorR4BTest {

    /** Minimal stub implementation of {@link IAccessorCache}. The accessor under test does not use the cache,
     *  therefore a no‑op implementation is sufficient. */
    private static class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache dummyCache = new DummyAccessorCache();

    /* ---------------------------------------------------------------------- */
    /* --------------------------- getCode() tests -------------------------- */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetCode_present() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("example-code");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("example-code", result.get());
    }

    @Test
    public void testGetCode_absent() {
        // Arrange – component without a code
        ConceptReferenceComponent component = new ConceptReferenceComponent();

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void testGetCode_emptyString() {
        // Arrange – explicitly set an empty string; FHIR's hasCode() returns true for non‑null values
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Empty string should be considered present", result.isPresent());
        assertEquals("", result.get());
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- getDisplay() tests ------------------------ */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetDisplay_present() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Example Display");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertTrue("Expected display to be present", result.isPresent());
        assertEquals("Example Display", result.get());
    }

    @Test
    public void testGetDisplay_absent() {
        // Arrange – component without a display
        ConceptReferenceComponent component = new ConceptReferenceComponent();

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertFalse("Expected display to be absent", result.isPresent());
    }

    @Test
    public void testGetDisplay_emptyString() {
        // Arrange – set an empty display string
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertTrue("Empty string should be considered present", result.isPresent());
        assertEquals("", result.get());
    }

    /* ---------------------------------------------------------------------- */
    /* ------------------------ Defensive / edge cases ---------------------- */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullComponent_throwsNPE_onMethodCall() {
        // Arrange – component is null; the accessor stores it directly.
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, null);

        // Act – any method that dereferences the component should throw NPE.
        accessor.getCode();
    }

    @Test
    public void testConstructor_nullCache_isAllowed() {
        // The accessor does not use the cache for getCode()/getDisplay(),
        // therefore a null cache should not cause failures.
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("c");
        component.setDisplay("d");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(null, component);

        assertEquals(Optional.of("c"), accessor.getCode());
        assertEquals(Optional.of("d"), accessor.getDisplay());
    }
}
