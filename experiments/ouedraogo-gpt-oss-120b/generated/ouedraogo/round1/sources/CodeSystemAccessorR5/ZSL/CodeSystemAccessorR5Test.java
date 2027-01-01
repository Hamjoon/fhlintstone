package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;

import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CodeSystemAccessorR5Test {

    /** Simple in‑memory cache used only for the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        /** Register an accessor for a model object. */
        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                throw new IllegalArgumentException("No accessor registered for " + modelObject);
            }
            if (!accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException(
                        "Registered accessor is not of type " + accessorType.getName());
            }
            return (T) accessor;
        }
    }

    /** Minimal accessor for a ConceptDefinitionComponent – enough for the tests. */
    private static class SimpleConceptAccessor implements IConceptDefinitionComponentAccessor {
        private final ConceptDefinitionComponent component;

        SimpleConceptAccessor(ConceptDefinitionComponent component) {
            this.component = component;
        }

        @Override
        public Optional<String> getDisplay() {
            return component.hasDisplay() ? Optional.of(component.getDisplay()) : Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return component.hasCode() ? Optional.of(component.getCode()) : Optional.empty();
        }

        // The remaining methods are not needed for the current test suite.
        @Override public ImmutableList<IConceptPropertyComponentAccessor> getProperty() { return ImmutableList.of(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() { return ImmutableList.of(); }
    }

    private SimpleAccessorCache cache;
    private CodeSystem codeSystem;
    private CodeSystemAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = new SimpleAccessorCache();
        codeSystem = new CodeSystem();
        // Populate the cache with a dummy entry for the CodeSystem itself – the accessor itself does not query it,
        // but the super‑classes expect a non‑null cache.
        cache.register(codeSystem, new Accessor(cache) {}); // anonymous concrete Accessor
        accessor = new CodeSystemAccessorR5(cache, codeSystem);
    }

    @Test
    public void getName_whenNameIsSet_returnsOptionalWithValue() {
        String name = "Test CodeSystem";
        codeSystem.setName(name);

        Optional<String> result = accessor.getName();

        assertTrue("Name should be present", result.isPresent());
        assertEquals(name, result.get());
    }

    @Test
    public void getName_whenNameIsNotSet_returnsEmptyOptional() {
        // Ensure the name is cleared
        codeSystem.setName(null);

        Optional<String> result = accessor.getName();

        assertFalse("Name should be absent", result.isPresent());
    }

    @Test
    public void getUrl_whenUrlIsSet_returnsOptionalWithValue() {
        String url = "http://example.org/fhir/CodeSystem/test";
        codeSystem.setUrl(url);

        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertEquals(url, result.get());
    }

    @Test
    public void getUrl_whenUrlIsNotSet_returnsEmptyOptional() {
        codeSystem.setUrl(null);

        Optional<String> result = accessor.getUrl();

        assertFalse(result.isPresent());
    }

    @Test
    public void getDescription_whenDescriptionIsSet_returnsOptionalWithValue() {
        String description = "A test description";
        codeSystem.setDescription(description);

        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertEquals(description, result.get());
    }

    @Test
    public void getDescription_whenDescriptionIsNotSet_returnsEmptyOptional() {
        codeSystem.setDescription(null);

        Optional<String> result = accessor.getDescription();

        assertFalse(result.isPresent());
    }

    @Test
    public void getConcept_returnsImmutableListOfWrappedConcepts() {
        // Create two concept components with distinct values
        ConceptDefinitionComponent concept1 = new ConceptDefinitionComponent()
                .setCode("c1")
                .setDisplay("Concept One");
        ConceptDefinitionComponent concept2 = new ConceptDefinitionComponent()
                .setCode("c2")
                .setDisplay("Concept Two");

        // Add them to the CodeSystem
        codeSystem.addConcept(concept1);
        codeSystem.addConcept(concept2);

        // Register corresponding accessors in the cache
        cache.register(concept1, new SimpleConceptAccessor(concept1));
        cache.register(concept2, new SimpleConceptAccessor(concept2));

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // Verify size and order
        assertThat(concepts, hasSize(2));
        assertThat(concepts.get(0).getCode().orElse(null), is("c1"));
        assertThat(concepts.get(0).getDisplay().orElse(null), is("Concept One"));
        assertThat(concepts.get(1).getCode().orElse(null), is("c2"));
        assertThat(concepts.get(1).getDisplay().orElse(null), is("Concept Two"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void getConcept_whenCacheHasNoAccessor_throwsException() {
        // Add a concept but deliberately do NOT register an accessor for it.
        ConceptDefinitionComponent missing = new ConceptDefinitionComponent()
                .setCode("missing")
                .setDisplay("Missing Concept");
        codeSystem.addConcept(missing);

        // This call should trigger the cache lookup and fail.
        accessor.getConcept();
    }
}
