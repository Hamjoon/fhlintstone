package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptReferenceComponentAccessorR4Test {

    /**
     * Very small stub implementation of {@link IAccessorCache}.  It does not
     * perform any caching – it merely satisfies the constructor contract of
     * {@link ConceptReferenceComponentAccessorR4}.  Because the accessor under
     * test does not call back into the cache, a no‑op implementation is sufficient.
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

    private final IAccessorCache dummyCache = new DummyAccessorCache();

    /* -------------------------------------------------
     *  getCode() – happy path (code present)
     * ------------------------------------------------- */
    @Test
    public void testGetCodeWhenPresent() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("test-code");
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected getCode() to return a non‑empty Optional", result.isPresent());
        assertEquals("test-code", result.get());
    }

    /* -------------------------------------------------
     *  getCode() – edge case (code absent)
     * ------------------------------------------------- */
    @Test
    public void testGetCodeWhenAbsent() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no code set
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected getCode() to return an empty Optional when no code is set", result.isPresent());
    }

    /* -------------------------------------------------
     *  getDisplay() – happy path (display present)
     * ------------------------------------------------- */
    @Test
    public void testGetDisplayWhenPresent() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Test Display");
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertTrue("Expected getDisplay() to return a non‑empty Optional", result.isPresent());
        assertEquals("Test Display", result.get());
    }

    /* -------------------------------------------------
     *  getDisplay() – edge case (display absent)
     * ------------------------------------------------- */
    @Test
    public void testGetDisplayWhenAbsent() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no display set
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertFalse("Expected getDisplay() to return an empty Optional when no display is set", result.isPresent());
    }

    /* -------------------------------------------------
     *  equals() / hashCode() – typical usage
     * ------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        // arrange – two different accessor instances wrapping the *same* component
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("c1");
        component.setDisplay("d1");

        ConceptReferenceComponentAccessorR4 accessor1 =
                new ConceptReferenceComponentAccessorR4(dummyCache, component);
        ConceptReferenceComponentAccessorR4 accessor2 =
                new ConceptReferenceComponentAccessorR4(dummyCache, component);

        // act / assert
        assertEquals("Accessors wrapping the same component should be equal", accessor1, accessor2);
        assertEquals("Equal objects must have identical hash codes", accessor1.hashCode(), accessor2.hashCode());

        // now a different component – should *not* be equal
        ConceptReferenceComponent otherComponent = new ConceptReferenceComponent();
        otherComponent.setCode("c2");
        ConceptReferenceComponentAccessorR4 accessor3 =
                new ConceptReferenceComponentAccessorR4(dummyCache, otherComponent);

        assertNotEquals("Accessors wrapping different components must not be equal", accessor1, accessor3);
    }

    /* -------------------------------------------------
     *  Constructor validation – null component
     * ------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullComponentThrows() {
        // The implementation stores the component directly, so a NPE is expected
        // when the component argument is null.
        new ConceptReferenceComponentAccessorR4(dummyCache, null);
    }

    /* -------------------------------------------------
     *  Constructor validation – null cache
     * ------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullCacheThrows() {
        // The super‑constructor (BackboneElementAccessorR4) requires a non‑null cache.
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        new ConceptReferenceComponentAccessorR4(null, component);
    }
}
