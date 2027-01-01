package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

public class CodeSystemAccessorR4BTest {

    /** Simple stub cache that returns a dummy accessor for concept definition components. */
    private static class StubAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (IConceptDefinitionComponentAccessor.class.equals(accessorType)) {
                return (T) new DummyConceptDefinitionComponentAccessor();
            }
            // For the other method we do not need a real implementation in these tests.
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            return null; // not used by CodeSystemAccessorR4B tests
        }
    }

    /** Minimal dummy implementation of IConceptDefinitionComponentAccessor. */
    private static class DummyConceptDefinitionComponentAccessor implements IConceptDefinitionComponentAccessor {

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
    }

    // -------------------------------------------------------------------------
    //  Tests for optional scalar fields (name, url, description)
    // -------------------------------------------------------------------------

    @Test
    public void testGetNameWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TestSystem");
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new StubAccessorCache(), cs);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("TestSystem", name.get());
    }

    @Test
    public void testGetNameWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no name set
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new StubAccessorCache(), cs);

        Optional<String> name = accessor.getName();
        assertFalse(name.isPresent());
    }

    @Test
    public void testGetUrlWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/fhir/CodeSystem/test");
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new StubAccessorCache(), cs);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test", url.get());
    }

    @Test
    public void testGetUrlWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no url set
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new StubAccessorCache(), cs);

        Optional<String> url = accessor.getUrl();
        assertFalse(url.isPresent());
    }

    @Test
    public void testGetDescriptionWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A test code system");
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new StubAccessorCache(), cs);

        Optional<String> description = accessor.getDescription();
        assertTrue(description.isPresent());
        assertEquals("A test code system", description.get());
    }

    @Test
    public void testGetDescriptionWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no description set
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new StubAccessorCache(), cs);

        Optional<String> description = accessor.getDescription();
        assertFalse(description.isPresent());
    }

    // -------------------------------------------------------------------------
    //  Tests for getConcept()
    // -------------------------------------------------------------------------

    @Test
    public void testGetConceptEmptyList() {
        CodeSystem cs = new CodeSystem(); // no concepts added
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new StubAccessorCache(), cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
    }

    @Test
    public void testGetConceptMultipleEntries() {
        CodeSystem cs = new CodeSystem();

        // Add two concept definition components
        CodeSystem.ConceptDefinitionComponent c1 = cs.addConcept();
        c1.setCode("code1");
        c1.setDisplay("First code");

        CodeSystem.ConceptDefinitionComponent c2 = cs.addConcept();
        c2.setCode("code2");
        c2.setDisplay("Second code");

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(new StubAccessorCache(), cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // Verify that we receive exactly two accessors (one per concept)
        assertNotNull(concepts);
        assertEquals(2, concepts.size());

        // All elements should be instances of our dummy accessor (as returned by the stub cache)
        for (IConceptDefinitionComponentAccessor acc : concepts) {
            assertNotNull(acc);
            assertTrue(acc instanceof DummyConceptDefinitionComponentAccessor);
        }
    }
}
