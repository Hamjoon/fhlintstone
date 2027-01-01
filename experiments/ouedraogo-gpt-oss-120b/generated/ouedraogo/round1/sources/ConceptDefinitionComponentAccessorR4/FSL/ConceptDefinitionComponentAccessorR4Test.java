package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptDefinitionComponentAccessorR4Test {

    /** -----------------------------------------------------------------------
     *  Simple test implementation of {@link IAccessorCache}.  It knows how to
     *  create the concrete accessor types that are required by the class under
     *  test (ConceptDefinitionComponentAccessorR4) – namely
     *  {@link ConceptDefinitionComponentAccessorR4} itself and a minimal
     *  {@link SimpleConceptPropertyAccessor}.
     * ----------------------------------------------------------------------- */
    private static class TestAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests – fail fast if it ever is called.
            throw new UnsupportedOperationException("getAccessor(Object) not supported in tests");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType.equals(IConceptDefinitionComponentAccessor.class)) {
                return (T) new ConceptDefinitionComponentAccessorR4(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            if (accessorType.equals(IConceptPropertyComponentAccessor.class)) {
                return (T) new SimpleConceptPropertyAccessor(this,
                        (ConceptPropertyComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** -----------------------------------------------------------------------
     *  Very small concrete accessor for {@link ConceptPropertyComponent}.  It
     *  implements only the methods required by {@link IConceptPropertyComponentAccessor}
     *  and delegates to the wrapped FHIR model object.
     * ----------------------------------------------------------------------- */
    private static class SimpleConceptPropertyAccessor extends BackboneElementAccessorR4
            implements IConceptPropertyComponentAccessor {

        private final ConceptPropertyComponent property;

        SimpleConceptPropertyAccessor(IAccessorCache cache, ConceptPropertyComponent property) {
            super(cache, property);
            this.property = property;
        }

        @Override
        public Optional<String> getCode() {
            return property.hasCode() ? Optional.of(property.getCode()) : Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            // Value handling is out of scope for these tests – return empty.
            return Optional.empty();
        }
    }

    /** -----------------------------------------------------------------------
     *  getDisplay() – present and absent cases
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetDisplay_present() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("display‑value");

        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> display = accessor.getDisplay();
        assertTrue("Display should be present", display.isPresent());
        assertEquals("display‑value", display.get());
    }

    @Test
    public void testGetDisplay_absent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no display set

        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        assertFalse("Display should be absent", accessor.getDisplay().isPresent());
    }

    /** -----------------------------------------------------------------------
     *  getCode() – present and absent cases
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetCode_present() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("code‑123");

        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> code = accessor.getCode();
        assertTrue("Code should be present", code.isPresent());
        assertEquals("code‑123", code.get());
    }

    @Test
    public void testGetCode_absent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no code set

        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        assertFalse("Code should be absent", accessor.getCode().isPresent());
    }

    /** -----------------------------------------------------------------------
     *  getProperty() – verifies list content, element type, immutability and that
     *  the accessor returned by the cache correctly exposes the property code.
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetProperty_multiple() {
        // Build a concept with two properties
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        ConceptPropertyComponent p1 = new ConceptPropertyComponent();
        p1.setCode("prop1");
        concept.addProperty(p1);

        ConceptPropertyComponent p2 = new ConceptPropertyComponent();
        p2.setCode("prop2");
        concept.addProperty(p2);

        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();

        // Size check
        assertEquals(2, props.size());

        // Verify that each element is the accessor type produced by the cache
        assertTrue(props.get(0) instanceof SimpleConceptPropertyAccessor);
        assertTrue(props.get(1) instanceof SimpleConceptPropertyAccessor);

        // Verify that the property accessor correctly reports its code
        assertEquals(Optional.of("prop1"), props.get(0).getCode());
        assertEquals(Optional.of("prop2"), props.get(1).getCode());

        // Immutability check – ImmutableList implements List but throws on modification
        List<IConceptPropertyComponentAccessor> mutableView = props;
        try {
            mutableView.add(null);
            fail("Expected UnsupportedOperationException when modifying ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /** -----------------------------------------------------------------------
     *  getChildConcept() – verifies child wrapping, recursive accessor creation,
     *  and immutability of the returned list.
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetChildConcept_hierarchy() {
        // Parent concept
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent();
        parent.setCode("parentCode");

        // Child 1
        ConceptDefinitionComponent child1 = new ConceptDefinitionComponent();
        child1.setCode("child1Code");
        parent.addConcept(child1);

        // Child 2
        ConceptDefinitionComponent child2 = new ConceptDefinitionComponent();
        child2.setCode("child2Code");
        parent.addConcept(child2);

        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4 parentAccessor =
                new ConceptDefinitionComponentAccessorR4(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> children = parentAccessor.getChildConcept();

        // Verify list size
        assertEquals(2, children.size());

        // Verify each child accessor is a ConceptDefinitionComponentAccessorR4 instance
        assertTrue(children.get(0) instanceof ConceptDefinitionComponentAccessorR4);
        assertTrue(children.get(1) instanceof ConceptDefinitionComponentAccessorR4);

        // Verify that the child accessors expose the correct codes
        assertEquals(Optional.of("child1Code"), children.get(0).getCode());
        assertEquals(Optional.of("child2Code"), children.get(1).getCode());

        // Immutability check
        List<IConceptDefinitionComponentAccessor> mutableView = children;
        try {
            mutableView.clear();
            fail("Expected UnsupportedOperationException when modifying ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /** -----------------------------------------------------------------------
     *  Edge case – concept without any properties or children returns empty
     *  immutable lists.
     * ----------------------------------------------------------------------- */
    @Test
    public void testEmptyLists() {
        ConceptDefinitionComponent emptyConcept = new ConceptDefinitionComponent();

        IAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, emptyConcept);

        assertTrue("Property list should be empty", accessor.getProperty().isEmpty());
        assertTrue("Child concept list should be empty", accessor.getChildConcept().isEmpty());

        // Verify immutability of the empty list as well
        try {
            accessor.getProperty().add(null);
            fail("Expected UnsupportedOperationException when adding to empty property list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            accessor.getChildConcept().add(null);
            fail("Expected UnsupportedOperationException when adding to empty child list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
