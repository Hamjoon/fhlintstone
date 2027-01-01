package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent.PropertyComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptDefinitionComponentAccessorR4BTest {

    /** Simple mutable cache used only for the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        /** Register an accessor for a given model object. */
        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            return (T) accessor;
        }
    }

    /** Minimal stub for a property accessor – all methods return empty / default values. */
    private static class StubConceptPropertyAccessor implements IConceptPropertyComponentAccessor {

        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            return Optional.empty();
        }

        // ----- methods from IBackboneElementAccessor / IElementAccessor / IBaseAccessor -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Minimal stub for a child‑concept accessor – returns empty collections. */
    private static class StubConceptDefinitionAccessor implements IConceptDefinitionComponentAccessor {

        @Override
        public Optional<String> getDisplay() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            return ImmutableList.of();
        }

        // ----- methods from IBackboneElementAccessor / IElementAccessor / IBaseAccessor -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Helper to build a cache that returns the supplied accessor for the supplied model object. */
    private SimpleAccessorCache buildCache(Object modelObject, IAccessor accessor) {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        cache.register(modelObject, accessor);
        return cache;
    }

    @Test
    public void testGetDisplay_whenPresent_returnsValue() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("My Display");

        SimpleAccessorCache cache = new SimpleAccessorCache(); // no property/child look‑ups needed
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        Optional<String> result = accessor.getDisplay();
        assertTrue("Display should be present", result.isPresent());
        assertEquals("My Display", result.get());
    }

    @Test
    public void testGetDisplay_whenAbsent_returnsEmpty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no display set

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        Optional<String> result = accessor.getDisplay();
        assertFalse("Display should be absent", result.isPresent());
    }

    @Test
    public void testGetCode_whenPresent_returnsValue() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("ABC-123");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        Optional<String> result = accessor.getCode();
        assertTrue(result.isPresent());
        assertEquals("ABC-123", result.get());
    }

    @Test
    public void testGetCode_whenAbsent_returnsEmpty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no code set

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        Optional<String> result = accessor.getCode();
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetProperty_returnsMappedAccessors_andIsImmutable() {
        // Build a concept with two property components
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        PropertyComponent prop1 = new PropertyComponent().setCode("p1");
        PropertyComponent prop2 = new PropertyComponent().setCode("p2");
        concept.addProperty(prop1);
        concept.addProperty(prop2);

        // Prepare stub accessors for each property
        StubConceptPropertyAccessor accessor1 = new StubConceptPropertyAccessor();
        StubConceptPropertyAccessor accessor2 = new StubConceptPropertyAccessor();

        SimpleAccessorCache cache = new SimpleAccessorCache();
        cache.register(prop1, accessor1);
        cache.register(prop2, accessor2);

        ConceptDefinitionComponentAccessorR4B wrapper =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> list = wrapper.getProperty();

        // Verify size and order
        assertThat(list, hasSize(2));
        assertThat(list, contains((IConceptPropertyComponentAccessor) accessor1,
                                  (IConceptPropertyComponentAccessor) accessor2));

        // Verify immutability – an attempt to modify should throw UnsupportedOperationException
        try {
            list.add(accessor1);
            fail("Expected UnsupportedOperationException when modifying ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    @Test
    public void testGetProperty_whenNoProperties_returnsEmptyList() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no properties added
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();
        assertTrue("Property list should be empty", result.isEmpty());
    }

    @Test
    public void testGetChildConcept_returnsMappedAccessors_andIsImmutable() {
        // Parent concept
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent();

        // Two child concepts
        ConceptDefinitionComponent child1 = new ConceptDefinitionComponent().setCode("c1");
        ConceptDefinitionComponent child2 = new ConceptDefinitionComponent().setCode("c2");
        parent.addConcept(child1);
        parent.addConcept(child2);

        // Stub accessors for children
        StubConceptDefinitionAccessor childAcc1 = new StubConceptDefinitionAccessor();
        StubConceptDefinitionAccessor childAcc2 = new StubConceptDefinitionAccessor();

        SimpleAccessorCache cache = new SimpleAccessorCache();
        cache.register(child1, childAcc1);
        cache.register(child2, childAcc2);

        ConceptDefinitionComponentAccessorR4B wrapper =
                new ConceptDefinitionComponentAccessorR4B(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> list = wrapper.getChildConcept();

        assertThat(list, hasSize(2));
        assertThat(list, contains((IConceptDefinitionComponentAccessor) childAcc1,
                                  (IConceptDefinitionComponentAccessor) childAcc2));

        // Immutability check
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when modifying ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetChildConcept_whenNoChildren_returnsEmptyList() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no children
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        assertTrue(result.isEmpty());
    }
}
