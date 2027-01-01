package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.Accessor;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptDefinitionComponentAccessorR5Test {

    /** Simple in‑memory cache that knows how to create the two accessor types we need for the tests. */
    private static class TestAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (modelObject instanceof ConceptDefinitionComponent && accessorType == IConceptDefinitionComponentAccessor.class) {
                return (T) new ConceptDefinitionComponentAccessorR5(this, (ConceptDefinitionComponent) modelObject);
            }
            if (modelObject instanceof ConceptDefinitionComponent.ConceptPropertyComponent
                    && accessorType == IConceptPropertyComponentAccessor.class) {
                return (T) new SimpleConceptPropertyAccessor(this,
                        (ConceptDefinitionComponent.ConceptPropertyComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported type: " + modelObject.getClass() + " for " + accessorType);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite
            throw new UnsupportedOperationException();
        }
    }

    /** Minimal accessor for a ConceptPropertyComponent – only the methods required by the test are implemented. */
    private static class SimpleConceptPropertyAccessor extends Accessor implements IConceptPropertyComponentAccessor {

        private final ConceptDefinitionComponent.ConceptPropertyComponent property;

        SimpleConceptPropertyAccessor(IAccessorCache cache,
                                      ConceptDefinitionComponent.ConceptPropertyComponent property) {
            super(cache);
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

        // ----- IBackboneElementAccessor / IBaseAccessor default implementations -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private TestAccessorCache cache;
    private ConceptDefinitionComponent conceptWithAll;
    private ConceptDefinitionComponent conceptEmpty;

    @Before
    public void setUp() {
        cache = new TestAccessorCache();

        // Concept that has display, code, one property and one child concept
        conceptWithAll = new ConceptDefinitionComponent();
        conceptWithAll.setCode("parentCode");
        conceptWithAll.setDisplay("Parent Display");

        // add a property
        ConceptDefinitionComponent.ConceptPropertyComponent prop = new ConceptDefinitionComponent.ConceptPropertyComponent();
        prop.setCode("propCode");
        conceptWithAll.addProperty(prop);

        // add a child concept
        ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("childCode");
        child.setDisplay("Child Display");
        conceptWithAll.addConcept(child);

        // Concept that has neither display nor code and no children/properties
        conceptEmpty = new ConceptDefinitionComponent();
    }

    @Test
    public void testGetDisplay_present() {
        IConceptDefinitionComponentAccessor accessor = new ConceptDefinitionComponentAccessorR5(cache, conceptWithAll);
        Optional<String> display = accessor.getDisplay();
        assertTrue("Display should be present", display.isPresent());
        assertEquals("Parent Display", display.get());
    }

    @Test
    public void testGetDisplay_absent() {
        IConceptDefinitionComponentAccessor accessor = new ConceptDefinitionComponentAccessorR5(cache, conceptEmpty);
        assertFalse("Display should be absent", accessor.getDisplay().isPresent());
    }

    @Test
    public void testGetCode_present() {
        IConceptDefinitionComponentAccessor accessor = new ConceptDefinitionComponentAccessorR5(cache, conceptWithAll);
        Optional<String> code = accessor.getCode();
        assertTrue("Code should be present", code.isPresent());
        assertEquals("parentCode", code.get());
    }

    @Test
    public void testGetCode_absent() {
        IConceptDefinitionComponentAccessor accessor = new ConceptDefinitionComponentAccessorR5(cache, conceptEmpty);
        assertFalse("Code should be absent", accessor.getCode().isPresent());
    }

    @Test
    public void testGetProperty_returnsWrappedAccessors() {
        IConceptDefinitionComponentAccessor accessor = new ConceptDefinitionComponentAccessorR5(cache, conceptWithAll);
        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();

        assertThat("Exactly one property should be returned", props, hasSize(1));
        IConceptPropertyComponentAccessor propAccessor = props.get(0);
        assertThat("Accessor should be of our test type",
                propAccessor, instanceOf(SimpleConceptPropertyAccessor.class));
        assertEquals(Optional.of("propCode"), propAccessor.getCode());
    }

    @Test
    public void testGetChildConcept_returnsWrappedAccessors() {
        IConceptDefinitionComponentAccessor accessor = new ConceptDefinitionComponentAccessorR5(cache, conceptWithAll);
        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertThat("Exactly one child concept should be returned", children, hasSize(1));
        IConceptDefinitionComponentAccessor childAccessor = children.get(0);
        assertThat("Child accessor should be a ConceptDefinitionComponentAccessorR5",
                childAccessor, instanceOf(ConceptDefinitionComponentAccessorR5.class));
        assertEquals(Optional.of("childCode"), childAccessor.getCode());
        assertEquals(Optional.of("Child Display"), childAccessor.getDisplay());
    }

    @Test
    public void testGetProperty_emptyWhenNoProperties() {
        IConceptDefinitionComponentAccessor accessor = new ConceptDefinitionComponentAccessorR5(cache, conceptEmpty);
        assertTrue("Property list should be empty", accessor.getProperty().isEmpty());
    }

    @Test
    public void testGetChildConcept_emptyWhenNoChildren() {
        IConceptDefinitionComponentAccessor accessor = new ConceptDefinitionComponentAccessorR5(cache, conceptEmpty);
        assertTrue("Child concept list should be empty", accessor.getChildConcept().isEmpty());
    }
}
