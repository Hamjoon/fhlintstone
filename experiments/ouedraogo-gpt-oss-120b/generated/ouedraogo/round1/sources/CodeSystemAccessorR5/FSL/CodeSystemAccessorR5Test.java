package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class CodeSystemAccessorR5Test {

    /**
     * Simple stub implementation of {@link IAccessorCache}. It stores a mapping
     * from model objects to the accessor that should be returned for that object.
     */
    private static class TestAccessorCache implements IAccessorCache {
        private final Map<Object, Object> map = new HashMap<>();

        /** registers an accessor for a given model object */
        <T> void register(Object modelObject, T accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return (IAccessor) map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return (T) map.get(modelObject);
        }
    }

    /**
     * Minimal stub for {@link IConceptDefinitionComponentAccessor}.
     * It only implements the methods that are exercised by the tests.
     */
    private static class StubConceptAccessor implements IConceptDefinitionComponentAccessor {
        private final ConceptDefinitionComponent component;

        StubConceptAccessor(ConceptDefinitionComponent component) {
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
            // Not needed for current tests – return empty list.
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            // Not needed for current tests – return empty list.
            return ImmutableList.of();
        }
    }

    /**
     * Helper that creates a {@link CodeSystem} with the supplied values.
     */
    private static CodeSystem createCodeSystem(String name, String url, String description,
                                               ConceptDefinitionComponent... concepts) {
        CodeSystem cs = new CodeSystem();
        if (name != null) cs.setName(name);
        if (url != null) cs.setUrl(url);
        if (description != null) cs.setDescription(description);
        for (ConceptDefinitionComponent c : concepts) {
            cs.getConcept().add(c);
        }
        return cs;
    }

    @Test
    public void testGetName_presentAndAbsent() {
        // present
        CodeSystem csWithName = createCodeSystem("TestName", null, null);
        TestAccessorCache cache = new TestAccessorCache();
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, csWithName);
        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("TestName", name.get());

        // absent
        CodeSystem csWithoutName = createCodeSystem(null, null, null);
        CodeSystemAccessorR5 accessorNoName = new CodeSystemAccessorR5(cache, csWithoutName);
        assertFalse(accessorNoName.getName().isPresent());
    }

    @Test
    public void testGetUrl_presentAndAbsent() {
        // present
        CodeSystem csWithUrl = createCodeSystem(null, "http://example.org/cs", null);
        TestAccessorCache cache = new TestAccessorCache();
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, csWithUrl);
        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/cs", url.get());

        // absent
        CodeSystem csWithoutUrl = createCodeSystem(null, null, null);
        CodeSystemAccessorR5 accessorNoUrl = new CodeSystemAccessorR5(cache, csWithoutUrl);
        assertFalse(accessorNoUrl.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_presentAndAbsent() {
        // present
        CodeSystem csWithDesc = createCodeSystem(null, null, "A description");
        TestAccessorCache cache = new TestAccessorCache();
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, csWithDesc);
        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A description", desc.get());

        // absent
        CodeSystem csWithoutDesc = createCodeSystem(null, null, null);
        CodeSystemAccessorR5 accessorNoDesc = new CodeSystemAccessorR5(cache, csWithoutDesc);
        assertFalse(accessorNoDesc.getDescription().isPresent());
    }

    @Test
    public void testGetConcept_multipleAndEmpty() {
        // create two concept components
        ConceptDefinitionComponent c1 = new ConceptDefinitionComponent();
        c1.setCode("code1");
        c1.setDisplay("Display One");

        ConceptDefinitionComponent c2 = new ConceptDefinitionComponent();
        c2.setCode("code2");
        c2.setDisplay("Display Two");

        // CodeSystem containing the two concepts
        CodeSystem cs = createCodeSystem(null, null, null, c1, c2);

        // Prepare the cache so that each component is wrapped by our stub accessor
        TestAccessorCache cache = new TestAccessorCache();
        cache.register(c1, new StubConceptAccessor(c1));
        cache.register(c2, new StubConceptAccessor(c2));

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> conceptAccessors = accessor.getConcept();

        // Verify size
        assertEquals(2, conceptAccessors.size());

        // Verify that each accessor returns the expected values
        IConceptDefinitionComponentAccessor a1 = conceptAccessors.get(0);
        IConceptDefinitionComponentAccessor a2 = conceptAccessors.get(1);

        assertEquals(Optional.of("code1"), a1.getCode());
        assertEquals(Optional.of("Display One"), a1.getDisplay());

        assertEquals(Optional.of("code2"), a2.getCode());
        assertEquals(Optional.of("Display Two"), a2.getDisplay());
    }

    @Test
    public void testGetConcept_emptyList() {
        CodeSystem emptyCs = createCodeSystem(null, null, null); // no concepts added
        TestAccessorCache cache = new TestAccessorCache();
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, emptyCs);

        ImmutableList<IConceptDefinitionComponentAccessor> conceptAccessors = accessor.getConcept();
        assertNotNull(conceptAccessors);
        assertTrue(conceptAccessors.isEmpty());
    }
}
