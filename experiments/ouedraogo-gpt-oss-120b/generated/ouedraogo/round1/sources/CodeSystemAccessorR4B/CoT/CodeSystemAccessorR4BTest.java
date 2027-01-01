package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CodeSystemAccessorR4BTest {

    /** -----------------------------------------------------------------
     *  Helper – a very small implementation of IAccessorCache that can
     *  return a dummy IConceptDefinitionComponentAccessor for any model
     *  object.  The dummy accessor returns empty optionals and empty
     *  immutable lists – sufficient for exercising CodeSystemAccessorR4B.
     *  ----------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType.equals(IConceptDefinitionComponentAccessor.class)) {
                // Return a fresh dummy accessor each call
                IConceptDefinitionComponentAccessor dummy = new IConceptDefinitionComponentAccessor() {
                    @Override public Optional<String> getDisplay() { return Optional.empty(); }
                    @Override public Optional<String> getCode() { return Optional.empty(); }
                    @Override public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
                        return ImmutableList.of();
                    }
                    @Override public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
                        return ImmutableList.of();
                    }
                };
                return (T) dummy;
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** -----------------------------------------------------------------
     *  Public methods of CodeSystemAccessorR4B (extracted from source)
     *
     *  1. public CodeSystemAccessorR4B(IAccessorCache cache,
     *                                CodeSystem codeSystem)
     *  2. public Optional<String> getName()
     *  3. public Optional<String> getUrl()
     *  4. public Optional<String> getDescription()
     *  5. public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
     *  ----------------------------------------------------------------- */

    /** -----------------------------------------------------------------
     *  1. Constructor – basic happy‑path test
     *  ----------------------------------------------------------------- */
    @Test
    public void constructorCreatesInstance() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem();
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);
        assertNotNull(accessor);
    }

    /** -----------------------------------------------------------------
     *  Constructor – null cache should result in NPE (the superclass does
     *  not guard against null, so a NPE is expected when the accessor later
     *  tries to use the cache).  We assert that the exception is thrown
     *  at construction time.
     *  ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructorNullCacheThrowsNPE() {
        CodeSystem cs = new CodeSystem();
        new CodeSystemAccessorR4B(null, cs);
    }

    /** -----------------------------------------------------------------
     *  2. getName – name present
     *  ----------------------------------------------------------------- */
    @Test
    public void getNameWhenPresent() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem();
        cs.setName("TestName");
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        Optional<String> result = accessor.getName();
        assertTrue(result.isPresent());
        assertEquals("TestName", result.get());
    }

    /** -----------------------------------------------------------------
     *  2. getName – name absent
     *  ----------------------------------------------------------------- */
    @Test
    public void getNameWhenAbsent() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem(); // no name set
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        Optional<String> result = accessor.getName();
        assertFalse(result.isPresent());
    }

    /** -----------------------------------------------------------------
     *  Edge case – name set to empty string (hasName() returns true in
     *  the FHIR model, so we expect Optional.of("") rather than empty).
     *  ----------------------------------------------------------------- */
    @Test
    public void getNameWhenEmptyString() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem();
        cs.setName("");
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        Optional<String> result = accessor.getName();
        assertTrue(result.isPresent());
        assertEquals("", result.get());
    }

    /** -----------------------------------------------------------------
     *  3. getUrl – present
     *  ----------------------------------------------------------------- */
    @Test
    public void getUrlWhenPresent() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/codesystem");
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        Optional<String> result = accessor.getUrl();
        assertTrue(result.isPresent());
        assertEquals("http://example.org/codesystem", result.get());
    }

    /** -----------------------------------------------------------------
     *  3. getUrl – absent
     *  ----------------------------------------------------------------- */
    @Test
    public void getUrlWhenAbsent() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem(); // no URL set
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        Optional<String> result = accessor.getUrl();
        assertFalse(result.isPresent());
    }

    /** -----------------------------------------------------------------
     *  4. getDescription – present
     *  ----------------------------------------------------------------- */
    @Test
    public void getDescriptionWhenPresent() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A test description");
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        Optional<String> result = accessor.getDescription();
        assertTrue(result.isPresent());
        assertEquals("A test description", result.get());
    }

    /** -----------------------------------------------------------------
     *  4. getDescription – absent
     *  ----------------------------------------------------------------- */
    @Test
    public void getDescriptionWhenAbsent() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem(); // no description
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        Optional<String> result = accessor.getDescription();
        assertFalse(result.isPresent());
    }

    /** -----------------------------------------------------------------
     *  Edge case – description set to empty string.
     *  ----------------------------------------------------------------- */
    @Test
    public void getDescriptionWhenEmptyString() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem();
        cs.setDescription("");
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        Optional<String> result = accessor.getDescription();
        assertTrue(result.isPresent());
        assertEquals("", result.get());
    }

    /** -----------------------------------------------------------------
     *  5. getConcept – no concepts defined (empty list)
     *  ----------------------------------------------------------------- */
    @Test
    public void getConceptWhenEmpty() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem(); // no concepts added
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
    }

    /** -----------------------------------------------------------------
     *  5. getConcept – multiple concepts – ensure list size matches and each
     *  element is an accessor returned by the cache.
     *  ----------------------------------------------------------------- */
    @Test
    public void getConceptWithMultipleEntries() {
        IAccessorCache cache = new SimpleAccessorCache();
        CodeSystem cs = new CodeSystem();

        // Add three concepts to the CodeSystem
        CodeSystem.ConceptDefinitionComponent c1 = cs.addConcept();
        c1.setCode("c1").setDisplay("Concept 1");
        CodeSystem.ConceptDefinitionComponent c2 = cs.addConcept();
        c2.setCode("c2").setDisplay("Concept 2");
        CodeSystem.ConceptDefinitionComponent c3 = cs.addConcept();
        c3.setCode("c3").setDisplay("Concept 3");

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertNotNull(concepts);
        assertEquals(3, concepts.size());

        // Verify that each entry is non‑null and of the expected interface type
        for (IConceptDefinitionComponentAccessor acc : concepts) {
            assertNotNull(acc);
            assertThat(acc, instanceOf(IConceptDefinitionComponentAccessor.class));
        }
    }

    /** -----------------------------------------------------------------
     *  Edge case – cache returns null for a concept (simulated by a custom
     *  cache).  The current implementation would throw a NullPointerException
     *  when trying to collect the stream.  The test confirms that such a
     *  situation is not silently ignored.
     *  ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void getConceptWhenCacheReturnsNullThrowsNPE() {
        // Cache that deliberately returns null for the specific accessor type
        IAccessorCache faultyCache = new IAccessorCache() {
            @Override public IAccessor getAccessor(Object modelObject) { return null; }
            @Override public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                return null; // simulate mis‑behaving cache
            }
        };

        CodeSystem cs = new CodeSystem();
        cs.addConcept(); // at least one concept so the stream is non‑empty
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(faultyCache, cs);

        // This call should trigger the NPE
        accessor.getConcept();
    }
}
