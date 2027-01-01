package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ConceptReferenceComponentAccessorR5}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal behaviour of {@code getCode()} and {@code getDisplay()} when the underlying
 *       {@link ConceptReferenceComponent} contains values.</li>
 *   <li>Behaviour when the underlying component does <em>not</em> contain the requested values.</li>
 *   <li>Edge‑case handling such as {@code null} arguments to the constructor.</li>
 * </ul>
 *
 * <p>Only the public API that is visible in the supplied source code and its direct
 * dependencies is used – no additional mocking of library classes is performed.
 */
public class ConceptReferenceComponentAccessorR5Test {

    /**
     * Very small {@link IAccessorCache} stub used for construction of the accessor.
     * The accessor under test does not query the cache, therefore returning {@code null}
     * is sufficient.
     */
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

    /*** ---------------------------------------------------------------------- ***/
    /***  Public methods of ConceptReferenceComponentAccessorR5 (extracted list) ***/
    /*** ---------------------------------------------------------------------- ***/
    // public ConceptReferenceComponentAccessorR5(IAccessorCache cache,
    //                                          ConceptReferenceComponent component)
    // public Optional<String> getCode()
    // public Optional<String> getDisplay()

    /*** ---------------------------------------------------------------------- ***/
    /***  Basic “happy‑path” tests                                               ***/
    /*** ---------------------------------------------------------------------- ***/

    @Test
    public void testGetCode_whenCodeIsPresent_returnsOptionalWithValue() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("example-code");
        IAccessorCache cache = new DummyAccessorCache();

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("example-code", result.get());
    }

    @Test
    public void testGetCode_whenCodeIsAbsent_returnsEmptyOptional() {
        // arrange – leave code unset (null)
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        IAccessorCache cache = new DummyAccessorCache();

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void testGetDisplay_whenDisplayIsPresent_returnsOptionalWithValue() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Human readable label");
        IAccessorCache cache = new DummyAccessorCache();

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertTrue("Expected display to be present", result.isPresent());
        assertEquals("Human readable label", result.get());
    }

    @Test
    public void testGetDisplay_whenDisplayIsAbsent_returnsEmptyOptional() {
        // arrange – leave display unset (null)
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        IAccessorCache cache = new DummyAccessorCache();

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertFalse("Expected display to be absent", result.isPresent());
    }

    /*** ---------------------------------------------------------------------- ***/
    /***  Edge‑case & exception tests                                          ***/
    /*** ---------------------------------------------------------------------- ***/

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache_throwsNPE() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();

        // act – cache is null
        new ConceptReferenceComponentAccessorR5(null, component);
        // assert – exception expected
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullComponent_throwsNPE() {
        // arrange
        IAccessorCache cache = new DummyAccessorCache();

        // act – component is null
        new ConceptReferenceComponentAccessorR5(cache, null);
        // assert – exception expected
    }

    @Test
    public void testGetCode_whenCodeIsEmptyString_returnsOptionalWithEmptyString() {
        // Some FHIR implementations treat an empty string as a valid code.
        // This test documents the current behaviour of the accessor.
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("");   // explicitly set empty string
        IAccessorCache cache = new DummyAccessorCache();

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        Optional<String> result = accessor.getCode();

        // The underlying model reports {@code hasCode()} == true for an empty string,
        // therefore the accessor should return an Optional containing the empty string.
        assertTrue("Empty string code should be considered present", result.isPresent());
        assertEquals("", result.get());
    }

    @Test
    public void testGetDisplay_whenDisplayIsEmptyString_returnsOptionalWithEmptyString() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay(""); // empty display
        IAccessorCache cache = new DummyAccessorCache();

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        Optional<String> result = accessor.getDisplay();

        assertTrue("Empty string display should be considered present", result.isPresent());
        assertEquals("", result.get());
    }
}
