package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class CodeSystemAccessorR4Test {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the tests
     *  --------------------------------------------------------------------- */

    /**
     * Very small stub implementation of {@link IAccessorCache}. It stores a map
     * from model objects to the accessor that should be returned.  The generic
     * {@code getAccessor(Object, Class<T>)} method simply casts the stored value.
     */
    private static class StubAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void put(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return (T) map.get(modelObject);
        }
    }

    /**
     * Minimal implementation of {@link IConceptDefinitionComponentAccessor}.
     * All methods return empty optionals / empty lists because the tests only
     * verify that the accessor instance itself is returned from the cache.
     */
    private static class DummyConceptAccessor implements IConceptDefinitionComponentAccessor {
        @Override public Optional<String> getDisplay() { return Optional.empty(); }
        @Override public Optional<String> getCode() { return Optional.empty(); }
        @Override public ImmutableList<IConceptPropertyComponentAccessor> getProperty() { return ImmutableList.of(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() { return ImmutableList.of(); }
        // Methods from super‑interfaces (IBackboneElementAccessor, IAccessor) are not required for the tests
    }

    /** -----------------------------------------------------------------------
     *  1. Public methods of CodeSystemAccessorR4 (including constructor)
     *  --------------------------------------------------------------------- */
    // public CodeSystemAccessorR4(IAccessorCache cache, CodeSystem codeSystem)
    // public Optional<String> getName()
    // public Optional<String> getUrl()
    // public Optional<String> getDescription()
    // public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetName_WhenNameIsSet_ReturnsOptional() {
        StubAccessorCache cache = new StubAccessorCache();
        CodeSystem cs = new CodeSystem();
        cs.setName("Test CodeSystem");
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        Optional<String> result = accessor.getName();
        assertTrue(result.isPresent());
        assertEquals("Test CodeSystem", result.get());
    }

    @Test
    public void testGetName_WhenNameIsNotSet_ReturnsEmptyOptional() {
        StubAccessorCache cache = new StubAccessorCache();
        CodeSystem cs = new CodeSystem(); // no name set
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        Optional<String> result = accessor.getName();
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetUrl_WhenUrlIsSet_ReturnsOptional() {
        StubAccessorCache cache = new StubAccessorCache();
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/codesystem");
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        Optional<String> result = accessor.getUrl();
        assertTrue(result.isPresent());
        assertEquals("http://example.org/codesystem", result.get());
    }

    @Test
    public void testGetUrl_WhenUrlIsNotSet_ReturnsEmptyOptional() {
        StubAccessorCache cache = new StubAccessorCache();
        CodeSystem cs = new CodeSystem(); // no URL
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        Optional<String> result = accessor.getUrl();
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetDescription_WhenDescriptionIsSet_ReturnsOptional() {
        StubAccessorCache cache = new StubAccessorCache();
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A description for testing");
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        Optional<String> result = accessor.getDescription();
        assertTrue(result.isPresent());
        assertEquals("A description for testing", result.get());
    }

    @Test
    public void testGetDescription_WhenDescriptionIsNotSet_ReturnsEmptyOptional() {
        StubAccessorCache cache = new StubAccessorCache();
        CodeSystem cs = new CodeSystem(); // no description
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        Optional<String> result = accessor.getDescription();
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetConcept_WhenNoConcepts_ReturnsEmptyList() {
        StubAccessorCache cache = new StubAccessorCache();
        CodeSystem cs = new CodeSystem(); // empty concept list
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertTrue(concepts.isEmpty());
    }

    @Test
    public void testGetConcept_WithTwoConcepts_ReturnsAccessorsInSameOrder() {
        // Prepare two concept definition components
        ConceptDefinitionComponent c1 = new ConceptDefinitionComponent().setCode("code1");
        ConceptDefinitionComponent c2 = new ConceptDefinitionComponent().setCode("code2");

        // Build the CodeSystem containing those concepts
        CodeSystem cs = new CodeSystem();
        cs.setConcept(Arrays.asList(c1, c2));

        // Stub cache that returns a dummy accessor for each component
        StubAccessorCache cache = new StubAccessorCache();
        DummyConceptAccessor dummy1 = new DummyConceptAccessor();
        DummyConceptAccessor dummy2 = new DummyConceptAccessor();
        cache.put(c1, dummy1);
        cache.put(c2, dummy2);

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();
        assertEquals(2, result.size());
        assertSame(dummy1, result.get(0));
        assertSame(dummy2, result.get(1));
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     *  --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetConcept_WhenCacheReturnsNull_ThrowsNPE() {
        // One concept component, but cache deliberately returns null
        ConceptDefinitionComponent comp = new ConceptDefinitionComponent().setCode("nullTest");
        CodeSystem cs = new CodeSystem();
        cs.addConcept(comp);

        StubAccessorCache cache = new StubAccessorCache(); // no entry for comp → returns null

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        // This call must raise NPE because Guava ImmutableList does not accept null elements
        accessor.getConcept();
    }

    @Test
    public void testConstructor_NullCache_ThrowsNPE() {
        try {
            new CodeSystemAccessorR4(null, new CodeSystem());
            fail("Expected NullPointerException when cache is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testConstructor_NullCodeSystem_ThrowsNPE() {
        try {
            new CodeSystemAccessorR4(new StubAccessorCache(), null);
            fail("Expected NullPointerException when codeSystem is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
