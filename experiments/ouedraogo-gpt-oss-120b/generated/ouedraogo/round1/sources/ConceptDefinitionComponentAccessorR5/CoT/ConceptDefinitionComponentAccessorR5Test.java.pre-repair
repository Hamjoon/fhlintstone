package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent.PropertyComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptDefinitionComponentAccessorR5Test {

    /** Simple stub cache that creates the concrete accessors used in the tests. */
    private static class StubAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptPropertyComponentAccessor.class) {
                return (T) new StubConceptPropertyComponentAccessor(this,
                        (PropertyComponent) modelObject);
            }
            if (accessorType == IConceptDefinitionComponentAccessor.class) {
                return (T) new ConceptDefinitionComponentAccessorR5(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // not used in this test suite
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    /** Minimal implementation of IConceptPropertyComponentAccessor used only for testing. */
    private static class StubConceptPropertyComponentAccessor extends BackboneElementAccessorR5
            implements IConceptPropertyComponentAccessor {

        private final PropertyComponent property;

        StubConceptPropertyComponentAccessor(IAccessorCache cache, PropertyComponent property) {
            super(cache, property);
            this.property = property;
        }

        @Override
        public Optional<String> getCode() {
            return property.hasCode() ? Optional.of(property.getCode()) : Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            // For the purpose of these tests we do not need a real value accessor.
            return Optional.empty();
        }
    }

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = new StubAccessorCache();
    }

    /** Helper to create a ConceptDefinitionComponent with optional display and code. */
    private ConceptDefinitionComponent createConcept(String display, String code) {
        ConceptDefinitionComponent c = new ConceptDefinitionComponent();
        if (display != null) {
            c.setDisplay(display);
        }
        if (code != null) {
            c.setCode(code);
        }
        return c;
    }

    /** Helper to create a property component with a given code. */
    private PropertyComponent createProperty(String code) {
        PropertyComponent p = new PropertyComponent();
        p.setCode(code);
        return p;
    }

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetDisplay_WhenPresent_ReturnsOptional() {
        ConceptDefinitionComponent concept = createConcept("My Display", null);
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getDisplay();
        assertTrue("Display should be present", result.isPresent());
        assertEquals("My Display", result.get());
    }

    @Test
    public void testGetDisplay_WhenAbsent_ReturnsEmptyOptional() {
        ConceptDefinitionComponent concept = createConcept(null, null);
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getDisplay();
        assertFalse("Display should be empty", result.isPresent());
    }

    @Test
    public void testGetCode_WhenPresent_ReturnsOptional() {
        ConceptDefinitionComponent concept = createConcept(null, "ABC123");
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getCode();
        assertTrue("Code should be present", result.isPresent());
        assertEquals("ABC123", result.get());
    }

    @Test
    public void testGetCode_WhenAbsent_ReturnsEmptyOptional() {
        ConceptDefinitionComponent concept = createConcept(null, null);
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getCode();
        assertFalse("Code should be empty", result.isPresent());
    }

    @Test
    public void testGetProperty_EmptyList() {
        ConceptDefinitionComponent concept = createConcept(null, null);
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertNotNull(props);
        assertTrue("Property list should be empty", props.isEmpty());
    }

    @Test
    public void testGetProperty_NonEmptyList() {
        ConceptDefinitionComponent concept = createConcept(null, null);
        concept.addProperty(createProperty("prop1"));
        concept.addProperty(createProperty("prop2"));

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertThat(props, hasSize(2));
        assertThat(props.stream()
                .map(IConceptPropertyComponentAccessor::getCode)
                .map(Optional::orElse), containsInAnyOrder("prop1", "prop2"));
    }

    @Test
    public void testGetChildConcept_EmptyList() {
        ConceptDefinitionComponent concept = createConcept(null, null);
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertNotNull(children);
        assertTrue("Child concept list should be empty", children.isEmpty());
    }

    @Test
    public void testGetChildConcept_NonEmptyList() {
        ConceptDefinitionComponent parent = createConcept(null, null);
        ConceptDefinitionComponent child1 = createConcept("Child1", "c1");
        ConceptDefinitionComponent child2 = createConcept("Child2", "c2");
        parent.addConcept(child1);
        parent.addConcept(child2);

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertThat(children, hasSize(2));
        // Verify that the accessed children expose the same codes we set.
        assertThat(children.stream()
                .map(IConceptDefinitionComponentAccessor::getCode)
                .map(Optional::orElse), containsInAnyOrder("c1", "c2"));
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache_ThrowsNPE() {
        new ConceptDefinitionComponentAccessorR5(null, new ConceptDefinitionComponent());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullConcept_ThrowsNPE() {
        new ConceptDefinitionComponentAccessorR5(cache, null);
    }

    @Test
    public void testGetDisplay_WhenDisplayIsEmptyString_ReturnsOptionalWithEmptyString() {
        ConceptDefinitionComponent concept = createConcept("", null);
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getDisplay();
        assertTrue("Display should be present even if empty", result.isPresent());
        assertEquals("", result.get());
    }

    @Test
    public void testGetCode_WhenCodeIsEmptyString_ReturnsOptionalWithEmptyString() {
        ConceptDefinitionComponent concept = createConcept(null, "");
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        Optional<String> result = accessor.getCode();
        assertTrue("Code should be present even if empty", result.isPresent());
        assertEquals("", result.get());
    }
}
