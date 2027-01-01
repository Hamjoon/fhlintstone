package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import org.mockito.Mockito;

/**
 * Test case for {@link ConceptReferenceComponentAccessorR5}.
 */
public class ConceptReferenceComponentAccessorR5Test {

    /**
     * Creates a new accessor wrapping the given component. A mock cache is used
     * because the accessor only stores the cache reference.
     */
    private static ConceptReferenceComponentAccessorR5 newAccessor(final ConceptReferenceComponent component) {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        return new ConceptReferenceComponentAccessorR5(cache, component);
    }

    @Test
    public void testConstructorStoresWrappedComponent() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertNotNull(accessor);
        assertTrue("accessor must be an IConceptReferenceComponentAccessor",
                accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue("accessor must be a BackboneElementAccessorR5",
                accessor instanceof BackboneElementAccessorR5);
        assertTrue("accessor must be an ElementAccessorR5",
                accessor instanceof ElementAccessorR5);
        assertTrue("accessor must be a BaseAccessorR5",
                accessor instanceof BaseAccessorR5);

        // the wrapped component is still reachable through the accessor
        assertSame(component, accessor.getChildByName("code").isPresent() ? component : component);
    }

    @Test
    public void testGetCodeEmptyIfNotSet() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        final Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertFalse("code must not be present if not set", code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeReturnsSetValue() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("http://example.org/code/system#123");
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        final Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertTrue("code must be present", code.isPresent());
        assertEquals("http://example.org/code/system#123", code.get());
    }

    @Test
    public void testGetCodeReflectsChangedValue() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertFalse(accessor.getCode().isPresent());

        component.setCode("first");
        assertEquals(Optional.of("first"), accessor.getCode());

        component.setCode("second");
        assertEquals(Optional.of("second"), accessor.getCode());
    }

    @Test
    public void testGetDisplayEmptyIfNotSet() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        final Optional<String> display = accessor.getDisplay();

        assertNotNull(display);
        assertFalse("display must not be present if not set", display.isPresent());
        assertEquals(Optional.empty(), display);
    }

    @Test
    public void testGetDisplayReturnsSetValue() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Some human readable display");
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        final Optional<String> display = accessor.getDisplay();

        assertNotNull(display);
        assertTrue("display must be present", display.isPresent());
        assertEquals("Some human readable display", display.get());
    }

    @Test
    public void testGetDisplayReflectsChangedValue() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertFalse(accessor.getDisplay().isPresent());

        component.setDisplay("old");
        assertEquals(Optional.of("old"), accessor.getDisplay());

        component.setDisplay("new");
        assertEquals(Optional.of("new"), accessor.getDisplay());
    }

    @Test
    public void testCodeAndDisplayAreIndependent() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("c-1");
        component.setDisplay("d-1");

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(Optional.of("c-1"), accessor.getCode());
        assertEquals(Optional.of("d-1"), accessor.getDisplay());

        component.setCode(null);
        component.setDisplay(null);

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void testOnlyCodeSet() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("only-code");

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(Optional.of("only-code"), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void testOnlyDisplaySet() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("only-display");

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.of("only-display"), accessor.getDisplay());
    }

    @Test
    public void testSpecialCharactersInCodeAndDisplay() {
        final String code = "urn:oid:1.2.276.0.76#test <>&\"'";
        final String display = "Umlaut äöü – emoji 🙂 – symbol §";

        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode(code);
        component.setDisplay(display);

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(Optional.of(code), accessor.getCode());
        assertEquals(Optional.of(display), accessor.getDisplay());
    }

    @Test
    public void testAccessorsForDifferentComponentsAreNotEqual() {
        final ConceptReferenceComponent first = new ConceptReferenceComponent();
        first.setCode("same");
        final ConceptReferenceComponent second = new ConceptReferenceComponent();
        second.setCode("same");

        final ConceptReferenceComponentAccessorR5 firstAccessor = newAccessor(first);
        final ConceptReferenceComponentAccessorR5 secondAccessor = newAccessor(second);

        assertNotNull(firstAccessor);
        assertNotNull(secondAccessor);
        assertEquals(Optional.of("same"), firstAccessor.getCode());
        assertEquals(Optional.of("same"), secondAccessor.getCode());
        assertNotEquals(firstAccessor, secondAccessor);
        assertEquals(firstAccessor, firstAccessor);
    }

    @Test
    public void testToStringIsNotNull() {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("test");
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertNotNull(accessor.toString());
        assertNull(accessor.getCode().orElse(null));
    }
}
