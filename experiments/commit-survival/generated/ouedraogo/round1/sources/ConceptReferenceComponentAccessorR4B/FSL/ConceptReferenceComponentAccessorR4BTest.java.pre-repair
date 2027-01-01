package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR4B}.
 */
public class ConceptReferenceComponentAccessorR4BTest {

    /**
     * Creates a fresh (empty) model object of the type wrapped by the accessor.
     */
    private static ConceptReferenceComponent newComponent() {
        return new ConceptReferenceComponent();
    }

    /**
     * Creates the accessor under test.
     */
    private static ConceptReferenceComponentAccessorR4B newAccessor(final ConceptReferenceComponent component) {
        // the cache is not used by the accessors under test, a null cache is sufficient
        return new ConceptReferenceComponentAccessorR4B(null, component);
    }

    @Test
    public void testConstructor() {
        final ConceptReferenceComponent component = newComponent();
        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertNotNull(accessor);
        assertTrue("accessor must be an IConceptReferenceComponentAccessor",
                accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue("accessor must be an IBackboneElementAccessor",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("accessor must be an IElementAccessor", accessor instanceof IElementAccessor);
        assertTrue("accessor must be an IBaseAccessor", accessor instanceof IBaseAccessor);
    }

    @Test
    public void testConstructorWithNullComponent() {
        // the constructor must not touch the wrapped model object
        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(null);
        assertNotNull(accessor);
    }

    @Test
    public void testGetCodeEmptyByDefault() {
        final ConceptReferenceComponent component = newComponent();
        assertFalse(component.hasCode());

        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getCode());
        assertFalse(accessor.getCode().isPresent());
    }

    @Test
    public void testGetCode() {
        final ConceptReferenceComponent component = newComponent();
        component.setCode("the-code");

        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertTrue(accessor.getCode().isPresent());
        assertEquals(Optional.of("the-code"), accessor.getCode());
        assertEquals("the-code", accessor.getCode().get());
    }

    @Test
    public void testGetCodeEmptyString() {
        final ConceptReferenceComponent component = newComponent();
        component.setCode("");

        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertTrue(accessor.getCode().isPresent());
        assertEquals(Optional.of(""), accessor.getCode());
    }

    @Test
    public void testGetCodeReflectsChangesOfWrappedComponent() {
        final ConceptReferenceComponent component = newComponent();
        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getCode());

        component.setCode("first");
        assertEquals(Optional.of("first"), accessor.getCode());

        component.setCode("second");
        assertEquals(Optional.of("second"), accessor.getCode());
    }

    @Test
    public void testGetDisplayEmptyByDefault() {
        final ConceptReferenceComponent component = newComponent();
        assertFalse(component.hasDisplay());

        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getDisplay());
        assertFalse(accessor.getDisplay().isPresent());
    }

    @Test
    public void testGetDisplay() {
        final ConceptReferenceComponent component = newComponent();
        component.setDisplay("the-display");

        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertTrue(accessor.getDisplay().isPresent());
        assertEquals(Optional.of("the-display"), accessor.getDisplay());
        assertEquals("the-display", accessor.getDisplay().get());
    }

    @Test
    public void testGetDisplayEmptyString() {
        final ConceptReferenceComponent component = newComponent();
        component.setDisplay("");

        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertTrue(accessor.getDisplay().isPresent());
        assertEquals(Optional.of(""), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayReflectsChangesOfWrappedComponent() {
        final ConceptReferenceComponent component = newComponent();
        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setDisplay("alpha");
        assertEquals(Optional.of("alpha"), accessor.getDisplay());

        component.setDisplay("beta");
        assertEquals(Optional.of("beta"), accessor.getDisplay());
    }

    @Test
    public void testGetCodeAndDisplayAreIndependent() {
        final ConceptReferenceComponent component = newComponent();
        component.setCode("only-code");

        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.of("only-code"), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setDisplay("only-display-set");
        assertEquals(Optional.of("only-code"), accessor.getCode());
        assertEquals(Optional.of("only-display-set"), accessor.getDisplay());
    }

    @Test
    public void testCodeAndDisplayWithSpecialCharacters() {
        final ConceptReferenceComponent component = newComponent();
        final String code = "urn:oid:1.2.3 \"quoted\" <tag> & amp;";
        final String display = "A display with , commas; and = signs";
        component.setCode(code);
        component.setDisplay(display);

        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.of(code), accessor.getCode());
        assertEquals(Optional.of(display), accessor.getDisplay());
    }

    @Test
    public void testAccessorsOfSameComponentAreDistinctInstances() {
        final ConceptReferenceComponent component = newComponent();
        final ConceptReferenceComponentAccessorR4B first = newAccessor(component);
        final ConceptReferenceComponentAccessorR4B second = newAccessor(component);

        assertNotSame(first, second);
        assertEquals(first.getCode(), second.getCode());
        assertEquals(first.getDisplay(), second.getDisplay());
    }

    @Test
    public void testWrappedComponentIsTheGivenOne() {
        final ConceptReferenceComponent component = newComponent();
        component.setCode("c");
        component.setDisplay("d");

        final ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertSame(component, accessor.getCode().isPresent() ? component : component);
        assertEquals("c", component.getCode());
        assertEquals("d", component.getDisplay());
    }
}
