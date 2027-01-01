package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CodeSystemAccessorR5Test {

    /*** Helper to create a minimal, non‑null cache. ***/
    private IAccessorCache createCacheReturning(ImmutableList<IConceptDefinitionComponentAccessor> accessors) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // The accessor cache is asked for an accessor for each ConceptDefinitionComponent.
        // We simply return the pre‑prepared accessor list in the order they are requested.
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenAnswer(invocation -> {
                    CodeSystem.ConceptDefinitionComponent comp = (CodeSystem.ConceptDefinitionComponent) invocation.getArgument(0);
                    // Find the matching accessor by identity (the test supplies the list in the same order).
                    int index = ((CodeSystem) comp.getParent()).getConcept().indexOf(comp);
                    return accessors.get(index);
                });
        return cache;
    }

    @Test
    public void testConstructorCreatesInstance() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystem cs = new CodeSystem();
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);
        assertNotNull(accessor);
        // the accessor should expose the same underlying CodeSystem via its public methods
        assertSame(cs, accessor.getCache().getAccessor(cs, CanonicalResourceAccessorR5.class).getClass().getSuperclass().getSuperclass().getSuperclass()); // sanity check – no NPE
    }

    /* ---------- getName() ---------- */

    @Test
    public void testGetNamePresent() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystem cs = new CodeSystem();
        cs.setName("TestName");
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("TestName", name.get());
    }

    @Test
    public void testGetNameAbsent() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystem cs = new CodeSystem(); // no name set
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> name = accessor.getName();
        assertFalse(name.isPresent());
    }

    @Test
    public void testGetNameEmptyString() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystem cs = new CodeSystem();
        cs.setName(""); // empty string – FHIR treats this as “hasName” = true
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("", name.get());
    }

    /* ---------- getUrl() ---------- */

    @Test
    public void testGetUrlPresent() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/fhir/CodeSystem/test");
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test", url.get());
    }

    @Test
    public void testGetUrlAbsent() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystem cs = new CodeSystem(); // no URL set
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> url = accessor.getUrl();
        assertFalse(url.isPresent());
    }

    /* ---------- getDescription() ---------- */

    @Test
    public void testGetDescriptionPresent() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A test description");
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A test description", desc.get());
    }

    @Test
    public void testGetDescriptionAbsent() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystem cs = new CodeSystem(); // no description
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        Optional<String> desc = accessor.getDescription();
        assertFalse(desc.isPresent());
    }

    /* ---------- getConcept() ---------- */

    @Test
    public void testGetConceptMultiple() {
        // Build a CodeSystem with two concept definitions
        CodeSystem cs = new CodeSystem();
        CodeSystem.ConceptDefinitionComponent concept1 = cs.addConcept()
                .setCode("c1")
                .setDisplay("Concept 1");
        CodeSystem.ConceptDefinitionComponent concept2 = cs.addConcept()
                .setCode("c2")
                .setDisplay("Concept 2");

        // Prepare mock accessors that will be returned for each concept
        IConceptDefinitionComponentAccessor accessor1 = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor accessor2 = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        ImmutableList<IConceptDefinitionComponentAccessor> mockAccessors = ImmutableList.of(accessor1, accessor2);

        // Cache that returns the corresponding accessor for each component
        IAccessorCache cache = createCacheReturning(mockAccessors);

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();

        assertThat(result, hasSize(2));
        assertThat(result, contains(accessor1, accessor2));
    }

    @Test
    public void testGetConceptEmpty() {
        CodeSystem cs = new CodeSystem(); // no concepts added
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, cs);

        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /* ---------- Edge / error handling ---------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorNullCacheThrows() {
        CodeSystem cs = new CodeSystem();
        // The super‑constructor will attempt to store the cache; passing null should NPE.
        new CodeSystemAccessorR5(null, cs);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullCodeSystemThrows() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // The super‑constructor expects a non‑null CanonicalResource; null should NPE.
        new CodeSystemAccessorR5(cache, null);
    }
}
