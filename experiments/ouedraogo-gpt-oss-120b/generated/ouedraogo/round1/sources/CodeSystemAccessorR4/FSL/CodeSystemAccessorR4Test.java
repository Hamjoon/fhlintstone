package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link CodeSystemAccessorR4}.
 *
 * The tests verify the behaviour of all public methods:
 * <ul>
 *   <li>{@link CodeSystemAccessorR4#getName()}</li>
 *   <li>{@link CodeSystemAccessorR4#getUrl()}</li>
 *   <li>{@link CodeSystemAccessorR4#getDescription()}</li>
 *   <li>{@link CodeSystemAccessorR4#getConcept()}</li>
 * </ul>
 *
 * A very small in‑memory implementation of {@link IAccessorCache} is provided
 * ( {@code SimpleAccessorCache}) together with a minimal stub for
 * {@link IConceptDefinitionComponentAccessor} ( {@code SimpleConceptAccessor} ).
 * This satisfies the requirement to use real objects and not to mock library
 * interfaces.
 */
public class CodeSystemAccessorR4Test {

    /** Simple mutable cache used only by the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> registry = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            registry.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return registry.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = registry.get(modelObject);
            if (accessor == null) {
                return null;
            }
            return accessorType.cast(accessor);
        }
    }

    /** Minimal stub that implements {@link IConceptDefinitionComponentAccessor}. */
    private static class SimpleConceptAccessor implements IConceptDefinitionComponentAccessor {
        private final CodeSystem.ConceptDefinitionComponent component;

        SimpleConceptAccessor(CodeSystem.ConceptDefinitionComponent component) {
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

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            // For the purpose of these tests we return an empty immutable list.
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            // For the purpose of these tests we return an empty immutable list.
            return ImmutableList.of();
        }
    }

    /** Helper to create a fresh cache and register concept components automatically. */
    private SimpleAccessorCache createCacheWithConcepts(CodeSystem cs) {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        for (CodeSystem.ConceptDefinitionComponent comp : cs.getConcept()) {
            cache.register(comp, new SimpleConceptAccessor(comp));
        }
        // The cache is also required for the accessor hierarchy (resource -> metadata -> …)
        // but the hierarchy does not call back into the cache for anything else than
        // concept components, therefore a plain instance is sufficient.
        return cache;
    }

    @Test
    public void testGetNameWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setName("Test CodeSystem");
        SimpleAccessorCache cache = createCacheWithConcepts(cs);
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        Optional<String> nameOpt = accessor.getName();
        assertTrue("Name should be present", nameOpt.isPresent());
        assertEquals("Test CodeSystem", nameOpt.get());
    }

    @Test
    public void testGetNameWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no name set
        SimpleAccessorCache cache = createCacheWithConcepts(cs);
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertFalse("Name should be empty when not set", accessor.getName().isPresent());
    }

    @Test
    public void testGetUrlWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/fhir/CodeSystem/test");
        SimpleAccessorCache cache = createCacheWithConcepts(cs);
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        Optional<String> urlOpt = accessor.getUrl();
        assertTrue(urlOpt.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test", urlOpt.get());
    }

    @Test
    public void testGetUrlWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no url set
        SimpleAccessorCache cache = createCacheWithConcepts(cs);
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescriptionWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A test description");
        SimpleAccessorCache cache = createCacheWithConcepts(cs);
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        Optional<String> descOpt = accessor.getDescription();
        assertTrue(descOpt.isPresent());
        assertEquals("A test description", descOpt.get());
    }

    @Test
    public void testGetDescriptionWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no description
        SimpleAccessorCache cache = createCacheWithConcepts(cs);
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetConceptWithMultipleEntries() {
        CodeSystem cs = new CodeSystem();

        // first concept
        CodeSystem.ConceptDefinitionComponent c1 = new CodeSystem.ConceptDefinitionComponent();
        c1.setCode("code1");
        c1.setDisplay("First concept");
        cs.addConcept(c1);

        // second concept
        CodeSystem.ConceptDefinitionComponent c2 = new CodeSystem.ConceptDefinitionComponent();
        c2.setCode("code2");
        c2.setDisplay("Second concept");
        cs.addConcept(c2);

        SimpleAccessorCache cache = createCacheWithConcepts(cs);
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertEquals("There should be exactly two concept accessors", 2, concepts.size());

        // Verify that the returned accessors expose the underlying data
        IConceptDefinitionComponentAccessor first = concepts.get(0);
        assertTrue(first.getCode().isPresent());
        assertEquals("code1", first.getCode().get());
        assertTrue(first.getDisplay().isPresent());
        assertEquals("First concept", first.getDisplay().get());

        IConceptDefinitionComponentAccessor second = concepts.get(1);
        assertTrue(second.getCode().isPresent());
        assertEquals("code2", second.getCode().get());
        assertTrue(second.getDisplay().isPresent());
        assertEquals("Second concept", second.getDisplay().get());
    }

    @Test
    public void testGetConceptWhenEmpty() {
        CodeSystem cs = new CodeSystem(); // no concepts added
        SimpleAccessorCache cache = createCacheWithConcepts(cs);
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertNotNull("Concept list must never be null", concepts);
        assertTrue("Concept list should be empty when CodeSystem has none", concepts.isEmpty());
    }
}
