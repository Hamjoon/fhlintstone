package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptDefinitionComponentAccessorR5Test {

    /**
     * A very small {@link IAccessorCache} implementation used only for the
     * purpose of these unit tests.  The methods simply return {@code null}
     * because the tests are interested in the size of the collections
     * returned by {@code getProperty()} and {@code getChildConcept()} – not
     * in the concrete accessor instances themselves.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null; // always return null for the test cache
        }
    }

    private final IAccessorCache cache = new SimpleAccessorCache();

    /* ---------------------------------------------------------------------- */
    /* getDisplay()                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetDisplay_present() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("DisplayValue");

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getDisplay();
        assertTrue("Display should be present", result.isPresent());
        assertEquals("DisplayValue", result.get());
    }

    @Test
    public void testGetDisplay_absent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        // No display set

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getDisplay();
        assertFalse("Display should be absent", result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /* getCode()                                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetCode_present() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("CODE-123");

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getCode();
        assertTrue("Code should be present", result.isPresent());
        assertEquals("CODE-123", result.get());
    }

    @Test
    public void testGetCode_absent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        // No code set

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getCode();
        assertFalse("Code should be absent", result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /* getProperty() – empty list                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProperty_empty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        // No property added

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertNotNull("Property list must never be null", props);
        assertTrue("Property list should be empty", props.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* getProperty() – non‑empty list (cache returns null)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProperty_nonEmpty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        // Add a single property – details of the property are irrelevant for this test
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("propCode");
        concept.addProperty(property);

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertNotNull("Property list must never be null", props);
        assertEquals("Exactly one property should be returned", 1, props.size());
        assertNull("Because the test cache returns null, the element must be null", props.get(0));
    }

    /* ---------------------------------------------------------------------- */
    /* getChildConcept() – empty list                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetChildConcept_empty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        // No child concepts added

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertNotNull("Child list must never be null", children);
        assertTrue("Child list should be empty", children.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* getChildConcept() – non‑empty list (cache returns null)              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetChildConcept_nonEmpty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        // Add a single child concept
        ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("childCode");
        concept.addConcept(child);

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertNotNull("Child list must never be null", children);
        assertEquals("Exactly one child should be returned", 1, children.size());
        assertNull("Because the test cache returns null, the element must be null", children.get(0));
    }
}
