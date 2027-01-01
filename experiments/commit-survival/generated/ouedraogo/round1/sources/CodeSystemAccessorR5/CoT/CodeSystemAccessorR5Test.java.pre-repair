package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 tests for {@link CodeSystemAccessorR5}.
 */
public class CodeSystemAccessorR5Test {

    private static final String ID = "test-codesystem";
    private static final String NAME = "Test Code System";
    private static final String URL = "http://hl7.org/fhir/CodeSystem/test";
    private static final String DESCRIPTION = "A code system used by unit tests";

    private IAccessorCache cache;
    private CodeSystem codeSystem;
    private CodeSystemAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        codeSystem = new CodeSystem();
        codeSystem.setId(ID);
        codeSystem.setName(NAME);
        codeSystem.setUrl(URL);
        codeSystem.setDescription(DESCRIPTION);
        accessor = new CodeSystemAccessorR5(cache, codeSystem);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private CodeSystem.ConceptDefinitionComponent addConcept(CodeSystem cs, String code, String display) {
        CodeSystem.ConceptDefinitionComponent component = cs.addConcept();
        component.setCode(code);
        component.setDisplay(display);
        return component;
    }

    /**
     * Makes the mocked cache hand out {@code result} for every concept component.
     */
    private IConceptDefinitionComponentAccessor stubConceptMapping(IAccessorCache targetCache,
                                                                  IConceptDefinitionComponentAccessor result) {
        Mockito.when(targetCache.getAccessor(Mockito.any(CodeSystem.ConceptDefinitionComponent.class),
                        Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(result);
        return result;
    }

    private void verifyConceptLookups(IAccessorCache targetCache, int expectedTimes) {
        Mockito.verify(targetCache, Mockito.times(expectedTimes))
                .getAccessor(Mockito.any(CodeSystem.ConceptDefinitionComponent.class),
                        Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    // ==================================================================
    // 1. Constructor / wiring
    // ==================================================================

    @Test
    public void testConstructorProducesICodeSystemAccessor() {
        assertNotNull(accessor);
        assertTrue("accessor must implement ICodeSystemAccessor", accessor instanceof ICodeSystemAccessor);
        assertTrue("accessor must be a CanonicalResourceAccessorR5",
                accessor instanceof CanonicalResourceAccessorR5);
    }

    @Test
    public void testConstructorWithMinimalCodeSystem() {
        CodeSystem bare = new CodeSystem();
        CodeSystemAccessorR5 bareAccessor = new CodeSystemAccessorR5(cache, bare);

        assertNotNull(bareAccessor);
        assertEquals(Optional.empty(), bareAccessor.getName());
        assertEquals(Optional.empty(), bareAccessor.getUrl());
        assertEquals(Optional.empty(), bareAccessor.getDescription());
        assertNotNull(bareAccessor.getConcept());
        assertTrue(bareAccessor.getConcept().isEmpty());
    }

    // ==================================================================
    // 2. getName()
    // ==================================================================

    @Test
    public void testGetNameReturnsWrappedName() {
        assertEquals(Optional.of(NAME), accessor.getName());
    }

    @Test
    public void testGetNameReturnsEmptyWhenNameMissing() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl(URL);
        CodeSystemAccessorR5 a = new CodeSystemAccessorR5(cache, cs);

        assertFalse(a.getName().isPresent());
        assertEquals(Optional.empty(), a.getName());
    }

    @Test
    public void testGetNameReturnsEmptyStringWhenNameIsEmpty() {
        codeSystem.setName("");

        Optional<String> name = accessor.getName();

        assertTrue("an empty but present name must stay present", name.isPresent());
        assertEquals("", name.get());
    }

    @Test
    public void testGetNameHandlesUnicodeAndSpecialCharacters() {
        String exotic = "Kodsystem für „Prüfungen“ – ñ, ü, 漢字, \t\n";
        codeSystem.setName(exotic);

        assertEquals(Optional.of(exotic), accessor.getName());
    }

    @Test
    public void testGetNameReflectsLaterChanges() {
        assertEquals(Optional.of(NAME), accessor.getName());

        codeSystem.setName("Renamed Code System");

        assertEquals(Optional.of("Renamed Code System"), accessor.getName());
    }

    // ==================================================================
    // 3. getUrl()
    // ==================================================================

    @Test
    public void testGetUrlReturnsWrappedUrl() {
        assertEquals(Optional.of(URL), accessor.getUrl());
    }

    @Test
    public void testGetUrlReturnsEmptyWhenUrlMissing() {
        CodeSystem cs = new CodeSystem();
        cs.setName(NAME);
        CodeSystemAccessorR5 a = new CodeSystemAccessorR5(cache, cs);

        assertEquals(Optional.empty(), a.getUrl());
    }

    @Test
    public void testGetUrlReturnsEmptyStringWhenUrlIsEmpty() {
        codeSystem.setUrl("");

        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("", url.get());
    }

    @Test
    public void testGetUrlWithVeryLongValue() {
        StringBuilder sb = new StringBuilder("http://example.org/CodeSystem/");
        for (int i = 0; i < 200; i++) {
            sb.append('a');
        }
        String longUrl = sb.toString();
        codeSystem.setUrl(longUrl);

        assertEquals(Optional.of(longUrl), accessor.getUrl());
    }

    // ==================================================================
    // 4. getDescription()
    // ==================================================================

    @Test
    public void testGetDescriptionReturnsWrappedDescription() {
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void testGetDescriptionReturnsEmptyWhenDescriptionMissing() {
        CodeSystem cs = new CodeSystem();
        cs.setName(NAME);
        cs.setUrl(URL);
        CodeSystemAccessorR5 a = new CodeSystemAccessorR5(cache, cs);

        assertEquals(Optional.empty(), a.getDescription());
    }

    @Test
    public void testGetDescriptionReturnsEmptyStringWhenDescriptionIsEmpty() {
        codeSystem.setDescription("");

        Optional<String> description = accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals("", description.get());
    }

    @Test
    public void testGetDescriptionHandlesNewLinesAndQuotes() {
        String multiLine = "line1\nline2 \"quoted\" 'single' \\ backslash";
        codeSystem.setDescription(multiLine);

        assertEquals(Optional.of(multiLine), accessor.getDescription());
    }

    // ==================================================================
    // 5. getConcept() - happy paths
    // ==================================================================

    @Test
    public void testGetConceptReturnsEmptyListWhenNoConceptsDefined() {
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        verifyConceptLookups(cache, 0);
    }

    @Test
    public void testGetConceptMapsSingleConcept() {
        addConcept(codeSystem, "A", "Concept A");
        IConceptDefinitionComponentAccessor mapped =
                stubConceptMapping(cache, Mockito.mock(IConceptDefinitionComponentAccessor.class));

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(1, concepts.size());
        assertTrue(concepts.contains(mapped));
        verifyConceptLookups(cache, 1);
    }

    @Test
    public void testGetConceptMapsAllConceptsInDocumentOrder() {
        addConcept(codeSystem, "A", "Concept A");
        addConcept(codeSystem, "B", "Concept B");
        addConcept(codeSystem, "C", "Concept C");

        IConceptDefinitionComponentAccessor first = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor second = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor third = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(CodeSystem.ConceptDefinitionComponent.class),
                        Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(first, second, third);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(3, concepts.size());
        assertSameElements(concepts, first, second, third);
        verifyConceptLookups(cache, 3);
    }

    private void assertSameElements(ImmutableList<IConceptDefinitionComponentAccessor> actual,
                                    IConceptDefinitionComponentAccessor... expected) {
        for (int i = 0; i < expected.length; i++) {
            assertEquals("element at index " + i, expected[i], actual.get(i));
        }
    }

    @Test
    public void testGetConceptMapsConceptsWithoutCodeAndDisplay() {
        CodeSystem.ConceptDefinitionComponent empty = codeSystem.addConcept();
        IConceptDefinitionComponentAccessor mapped =
                stubConceptMapping(cache, Mockito.mock(IConceptDefinitionComponentAccessor.class));

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(1, concepts.size());
        assertSameElements(concepts, mapped);
    }

    @Test
    public void testGetConceptHandlesNestedChildConcepts() {
        CodeSystem.ConceptDefinitionComponent parent = addConcept(codeSystem, "PARENT", "Parent");
        parent.addConcept().setCode("CHILD").setDisplay("Child");
        IConceptDefinitionComponentAccessor mapped =
                stubConceptMapping(cache, Mockito.mock(IConceptDefinitionComponentAccessor.class));

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // only the top level concepts are mapped by the accessor
        assertEquals(1, concepts.size());
        assertSameElements(concepts, mapped);
    }

    @Test
    public void testGetConceptReflectsConceptsAddedAfterConstruction() {
        IConceptDefinitionComponentAccessor mapped =
                stubConceptMapping(cache, Mockito.mock(IConceptDefinitionComponentAccessor.class));

        assertTrue(accessor.getConcept().isEmpty());

        addConcept(codeSystem, "A", "Concept A");
        addConcept(codeSystem, "B", "Concept B");

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertEquals(2, concepts.size());
        assertSameElements(concepts, mapped, mapped);
        verifyConceptLookups(cache, 2);
    }

    @Test
    public void testGetConceptWithDuplicateConceptInstances() {
        addConcept(codeSystem, "DUPLICATE", "Dup");
        addConcept(codeSystem, "DUPLICATE", "Dup");
        IConceptDefinitionComponentAccessor mapped =
                stubConceptMapping(cache, Mockito.mock(IConceptDefinitionComponentAccessor.class));

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(2, concepts.size());
        assertSameElements(concepts, mapped, mapped);
        verifyConceptLookups(cache, 2);
    }

    @Test
    public void testGetConceptWithManyConcepts() {
        int count = 100;
        for (int i = 0; i < count; i++) {
            addConcept(codeSystem, "CODE-" + i, "Display " + i);
        }
        IConceptDefinitionComponentAccessor mapped =
                stubConceptMapping(cache, Mockito.mock(IConceptDefinitionComponentAccessor.class));

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(count, concepts.size());
        for (IConceptDefinitionComponentAccessor concept : concepts) {
            assertSame(mapped, concept);
        }
        verifyConceptLookups(cache, count);
    }

    @Test
    public void testGetConceptReturnsIndependentImmutableListsOnSuccessiveCalls() {
        addConcept(codeSystem, "A", "Concept A");
        stubConceptMapping(cache, Mockito.mock(IConceptDefinitionComponentAccessor.class));

        ImmutableList<IConceptDefinitionComponentAccessor> first = accessor.getConcept();
        ImmutableList<IConceptDefinitionComponentAccessor> second = accessor.getConcept();

        assertEquals(first, second);
        assertNotSame("each call must build a new list", first, second);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetConceptResultIsImmutable() {
        addConcept(codeSystem, "A", "Concept A");
        IConceptDefinitionComponentAccessor mapped =
                stubConceptMapping(cache, Mockito.mock(IConceptDefinitionComponentAccessor.class));

        accessor.getConcept().add(mapped);
    }

    // ==================================================================
    // 6. Inherited behaviour (sanity)
    // ==================================================================

    @Test
    public void testInheritedGetIdReturnsWrappedId() {
        assertEquals(Optional.of(ID), accessor.getId());
    }

    @Test
    public void testInheritedGetIdIsEmptyForFreshResource() {
        CodeSystemAccessorR5 a = new CodeSystemAccessorR5(cache, new CodeSystem());
        assertEquals(Optional.empty(), a.getId());
    }

    // ==================================================================
    // 7. Exception / error propagation
    // ==================================================================

    @Test
    public void testGetConceptThrowsNullPointerExceptionWhenCacheIsNull() {
        CodeSystem withConcept = new CodeSystem();
        withConcept.addConcept().setCode("A").setDisplay("A");

        try {
            CodeSystemAccessorR5 nullCacheAccessor = new CodeSystemAccessorR5(null, withConcept);
            nullCacheAccessor.getConcept();
            fail("expected a NullPointerException because the cache is unavailable");
        } catch (NullPointerException expected) {
            // documented behaviour: getCache() is null -> NPE while mapping concepts
        }
    }

    @Test
    public void testGetConceptThrowsNullPointerExceptionWhenCacheReturnsNull() {
        addConcept(codeSystem, "A", "Concept A");
        // cache deliberately not stubbed -> returns null for the concept component

        try {
            accessor.getConcept();
            fail("expected a NullPointerException because ImmutableList forbids null elements");
        } catch (NullPointerException expected) {
            // ImmutableList.toImmutableList() rejects null mappings
        }
    }

    @Test
    public void testGetConceptPropagatesCacheFailure() {
        addConcept(codeSystem, "A", "Concept A");
        Mockito.when(cache.getAccessor(Mockito.any(CodeSystem.ConceptDefinitionComponent.class),
                        Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenThrow(new IllegalStateException("cache failure"));

        try {
            accessor.getConcept();
            fail("expected the cache failure to be propagated");
        } catch (IllegalStateException expected) {
            assertEquals("cache failure", expected.getMessage());
        }
    }

    // ==================================================================
    // 8. Object contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ==================================================================

    @Test
    public void testEqualsIsReflexiveAndHashCodeStable() {
        assertEquals(accessor, accessor);
        int hash = accessor.hashCode();
        assertEquals(hash, accessor.hashCode());
    }

    @Test
    public void testIsNotEqualToNullOrForeignObject() {
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("http://hl7.org/fhir/CodeSystem/test"));
    }

    @Test
    public void testToStringIsAvailable() {
        assertNotNull(accessor.toString());
    }
}
