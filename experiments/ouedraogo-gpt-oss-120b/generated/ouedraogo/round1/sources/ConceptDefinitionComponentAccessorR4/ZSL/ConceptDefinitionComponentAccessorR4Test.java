package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent.PropertyComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptDefinitionComponentAccessorR4Test {

    private StubAccessorCache cache;

    @Before
    public void setUp() {
        cache = new StubAccessorCache();
    }

    /*** Helper stub cache ***/
    private static class StubAccessorCache implements IAccessorCache {

        private final AtomicInteger propertyAccessCount = new AtomicInteger(0);
        private final AtomicInteger childAccessCount = new AtomicInteger(0);

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptPropertyComponentAccessor.class) {
                propertyAccessCount.incrementAndGet();
                return (T) new StubConceptPropertyComponentAccessor(this, (PropertyComponent) modelObject);
            }
            if (accessorType == IConceptDefinitionComponentAccessor.class) {
                childAccessCount.incrementAndGet();
                return (T) new ConceptDefinitionComponentAccessorR4(this, (ConceptDefinitionComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite
            throw new UnsupportedOperationException("Not needed");
        }

        int getPropertyAccessCount() {
            return propertyAccessCount.get();
        }

        int getChildAccessCount() {
            return childAccessCount.get();
        }
    }

    /*** Minimal stub for a property accessor ***/
    private static class StubConceptPropertyComponentAccessor extends BackboneElementAccessorR4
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
            // For simplicity we return empty – the test does not need a concrete value accessor
            return Optional.empty();
        }
    }

    /*** Test getDisplay when value is present ***/
    @Test
    public void testGetDisplay_present() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Test display");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> display = accessor.getDisplay();
        assertTrue("Display should be present", display.isPresent());
        assertEquals("Test display", display.get());
    }

    /*** Test getDisplay when value is absent ***/
    @Test
    public void testGetDisplay_absent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no display set

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> display = accessor.getDisplay();
        assertFalse("Display should be empty", display.isPresent());
    }

    /*** Test getCode when value is present ***/
    @Test
    public void testGetCode_present() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("ABC-123");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> code = accessor.getCode();
        assertTrue("Code should be present", code.isPresent());
        assertEquals("ABC-123", code.get());
    }

    /*** Test getCode when value is absent ***/
    @Test
    public void testGetCode_absent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no code set

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> code = accessor.getCode();
        assertFalse("Code should be empty", code.isPresent());
    }

    /*** Test getProperty returns correct wrapped accessors ***/
    @Test
    public void testGetProperty_wrappedAccessors() {
        // Build a concept with two property components
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        PropertyComponent prop1 = new PropertyComponent();
        prop1.setCode("prop1");
        PropertyComponent prop2 = new PropertyComponent();
        prop2.setCode("prop2");
        concept.addProperty(prop1);
        concept.addProperty(prop2);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        // Verify list size and order
        assertThat(properties, hasSize(2));
        assertThat(properties.get(0).getCode().orElse(""), is("prop1"));
        assertThat(properties.get(1).getCode().orElse(""), is("prop2"));

        // Verify that cache was consulted exactly twice (once per property)
        assertEquals(2, cache.getPropertyAccessCount());
    }

    /*** Test getChildConcept returns correctly wrapped child accessors ***/
    @Test
    public void testGetChildConcept_wrappedAccessors() {
        // Build a parent concept with two child concepts
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent();

        ConceptDefinitionComponent child1 = new ConceptDefinitionComponent();
        child1.setCode("child1");
        child1.setDisplay("Child One");

        ConceptDefinitionComponent child2 = new ConceptDefinitionComponent();
        child2.setCode("child2");
        child2.setDisplay("Child Two");

        parent.addConcept(child1);
        parent.addConcept(child2);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        // Verify list size and that each child accessor delegates correctly
        assertThat(children, hasSize(2));

        IConceptDefinitionComponentAccessor first = children.get(0);
        IConceptDefinitionComponentAccessor second = children.get(1);

        assertThat(first.getCode().orElse(""), is("child1"));
        assertThat(first.getDisplay().orElse(""), is("Child One"));
        assertThat(second.getCode().orElse(""), is("child2"));
        assertThat(second.getDisplay().orElse(""), is("Child Two"));

        // Verify cache usage: two child concept accesses
        assertEquals(2, cache.getChildAccessCount());
    }

    /*** Test combined scenario with properties and child concepts ***/
    @Test
    public void testCombinedPropertiesAndChildren() {
        ConceptDefinitionComponent root = new ConceptDefinitionComponent();
        root.setCode("root");
        root.setDisplay("Root Concept");

        // Add one property
        PropertyComponent prop = new PropertyComponent();
        prop.setCode("rootProp");
        root.addProperty(prop);

        // Add one child concept
        ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("child");
        child.setDisplay("Only Child");
        root.addConcept(child);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, root);

        // Verify root values
        assertThat(accessor.getCode().orElse(""), is("root"));
        assertThat(accessor.getDisplay().orElse(""), is("Root Concept"));

        // Verify property wrapping
        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertThat(props, hasSize(1));
        assertThat(props.get(0).getCode().orElse(""), is("rootProp"));
        assertEquals(1, cache.getPropertyAccessCount());

        // Verify child concept wrapping
        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertThat(children, hasSize(1));
        IConceptDefinitionComponentAccessor childAcc = children.get(0);
        assertThat(childAcc.getCode().orElse(""), is("child"));
        assertThat(childAcc.getDisplay().orElse(""), is("Only Child"));
        assertEquals(1, cache.getChildAccessCount());
    }
}
