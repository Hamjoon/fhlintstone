package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptReferenceComponentAccessorR4Test {

    /** Simple stub implementation of {@link IAccessorCache} – it never returns another accessor. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new DummyCache();

    @Test
    public void getCode_returnsOptionalWhenCodeIsSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("ABC123");

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        Optional<String> result = accessor.getCode();
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("ABC123", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptionalWhenCodeIsNotSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no code set

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        Optional<String> result = accessor.getCode();
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void getDisplay_returnsOptionalWhenDisplayIsSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("A display string");

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        Optional<String> result = accessor.getDisplay();
        assertTrue("Expected display to be present", result.isPresent());
        assertEquals("A display string", result.get());
    }

    @Test
    public void getDisplay_returnsEmptyOptionalWhenDisplayIsNotSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no display set

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        Optional<String> result = accessor.getDisplay();
        assertFalse("Expected display to be absent", result.isPresent());
    }

    @Test
    public void getCodeAndDisplayBothPresent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("code-001");
        component.setDisplay("Human readable");

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        assertEquals(Optional.of("code-001"), accessor.getCode());
        assertEquals(Optional.of("Human readable"), accessor.getDisplay());
    }

    @Test
    public void equality_sameComponentAndCache() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("same");

        ConceptReferenceComponentAccessorR4 accessor1 =
                new ConceptReferenceComponentAccessorR4(cache, component);
        ConceptReferenceComponentAccessorR4 accessor2 =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // Lombok generated equals should consider both the wrapped component and the super fields.
        assertEquals("Accessors wrapping the same component and cache must be equal", accessor1, accessor2);
        assertEquals("Hash codes must be identical for equal objects", accessor1.hashCode(), accessor2.hashCode());
    }

    @Test
    public void inequality_differentComponent() {
        ConceptReferenceComponent componentA = new ConceptReferenceComponent();
        componentA.setCode("A");

        ConceptReferenceComponent componentB = new ConceptReferenceComponent();
        componentB.setCode("B");

        ConceptReferenceComponentAccessorR4 accessorA =
                new ConceptReferenceComponentAccessorR4(cache, componentA);
        ConceptReferenceComponentAccessorR4 accessorB =
                new ConceptReferenceComponentAccessorR4(cache, componentB);

        assertNotEquals("Accessors wrapping different components must not be equal", accessorA, accessorB);
    }

    @Test
    public void toString_isNotNullAndContainsComponentClassName() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        String txt = accessor.toString();
        assertNotNull("toString must not return null", txt);
        assertTrue("toString should contain the class name of the wrapped component",
                txt.contains(ConceptReferenceComponent.class.getSimpleName()));
    }
}
