package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link CodeSystemAccessorR4B}.
 */
public class CodeSystemAccessorR4BTest {

    private IAccessorCache cache;
    private CodeSystem codeSystem;
    private CodeSystemAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        codeSystem = new CodeSystem();
        accessor = new CodeSystemAccessorR4B(cache, codeSystem);
    }

    /** Stubs the cache so that every requested concept accessor is the very same mock. */
    private IConceptDefinitionComponentAccessor stubSingleConceptAccessor() {
        IConceptDefinitionComponentAccessor conceptAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(conceptAccessor);
        return conceptAccessor;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWorkingWrapper() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof ICodeSystemAccessor);
        assertTrue(accessor instanceof CanonicalResourceAccessorR4B);

        final ICodeSystemAccessor typed = accessor;
        assertNotNull(typed.getName());
        assertNotNull(typed.getUrl());
        assertNotNull(typed.getDescription());
        assertNotNull(typed.getConcept());
    }

    @Test
    public void testTwoAccessorsOverSameModelAgreeOnAllReadMethods() {
        codeSystem.setName("Same Name");
        codeSystem.setUrl("http://example.com/fhir/CodeSystem/same");
        codeSystem.setDescription("Same description");
        stubSingleConceptAccessor();
        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("c1"));

        CodeSystemAccessorR4B sibling = new CodeSystemAccessorR4B(cache, codeSystem);

        assertEquals(accessor.getName(), sibling.getName());
        assertEquals(accessor.getUrl(), sibling.getUrl());
        assertEquals(accessor.getDescription(), sibling.getDescription());
        assertEquals(accessor.getConcept(), sibling.getConcept());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsValueWhenNameIsSet() {
        codeSystem.setName("LOINC Codes");

        Optional<String> name = accessor.getName();

        assertNotNull(name);
        assertTrue(name.isPresent());
        assertEquals("LOINC Codes", name.get());
    }

    @Test
    public void testGetNameReturnsEmptyOptionalWhenNameIsMissing() {
        Optional<String> name = accessor.getName();

        assertNotNull(name);
        assertFalse(name.isPresent());
    }

    @Test
    public void testGetNameIsIndependentFromUrlAndDescription() {
        codeSystem.setUrl("http://example.com/fhir/CodeSystem/x");
        codeSystem.setDescription("only url and description set");

        assertFalse(accessor.getName().isPresent());
        assertTrue(accessor.getUrl().isPresent());
        assertTrue(accessor.getDescription().isPresent());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsValueWhenUrlIsSet() {
        codeSystem.setUrl("http://example.com/fhir/CodeSystem/test");

        Optional<String> url = accessor.getUrl();

        assertNotNull(url);
        assertTrue(url.isPresent());
        assertEquals("http://example.com/fhir/CodeSystem/test", url.get());
    }

    @Test
    public void testGetUrlReturnsEmptyOptionalWhenUrlIsMissing() {
        Optional<String> url = accessor.getUrl();

        assertNotNull(url);
        assertFalse(url.isPresent());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsValueWhenDescriptionIsSet() {
        codeSystem.setDescription("A code system used for unit tests");

        Optional<String> description = accessor.getDescription();

        assertNotNull(description);
        assertTrue(description.isPresent());
        assertEquals("A code system used for unit tests", description.get());
    }

    @Test
    public void testGetDescriptionReturnsEmptyOptionalWhenDescriptionIsMissing() {
        Optional<String> description = accessor.getDescription();

        assertNotNull(description);
        assertFalse(description.isPresent());
    }

    // ------------------------------------------------------------------
    // getConcept() - basic behaviour
    // ------------------------------------------------------------------

    @Test
    public void testGetConceptReturnsEmptyListWhenNoConceptsExist() {
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        assertEquals(0, concepts.size());
    }

    @Test
    public void testGetConceptMapsSingleConceptThroughCache() {
        IConceptDefinitionComponentAccessor conceptAccessor = stubSingleConceptAccessor();
        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("A"));

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(1, concepts.size());
        assertSame(conceptAccessor, concepts.get(0));
    }

    @Test
    public void testGetConceptPreservesOrderAndUsesCacheForEveryComponent() {
        final CodeSystem.ConceptDefinitionComponent c1 =
                new CodeSystem.ConceptDefinitionComponent().setCode("A");
        final CodeSystem.ConceptDefinitionComponent c2 =
                new CodeSystem.ConceptDefinitionComponent().setCode("B");
        final CodeSystem.ConceptDefinitionComponent c3 =
                new CodeSystem.ConceptDefinitionComponent().setCode("C");
        codeSystem.setConcept(new java.util.ArrayList<>(java.util.Arrays.asList(c1, c2, c3)));

        final IConceptDefinitionComponentAccessor a1 =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor a2 =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor a3 =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        final IAccessorCache localCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(localCache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(a1, a2, a3);

        CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(localCache, codeSystem);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = localAccessor.getConcept();

        assertEquals(3, concepts.size());
        assertSame(a1, concepts.get(0));
        assertSame(a2, concepts.get(1));
        assertSame(a3, concepts.get(2));

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(localCache, Mockito.times(3))
                .getAccessor(captor.capture(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
        assertSame(c1, captor.getAllValues().get(0));
        assertSame(c2, captor.getAllValues().get(1));
        assertSame(c3, captor.getAllValues().get(2));
    }

    @Test
    public void testGetConceptHandlesManyConcepts() {
        stubSingleConceptAccessor();
        for (int i = 0; i < 100; i++) {
            codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("code-" + i));
        }

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(100, concepts.size());
        Mockito.verify(cache, Mockito.times(100))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testGetConceptRepeatedCallsAreConsistent() {
        stubSingleConceptAccessor();
        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("A"));

        ImmutableList<IConceptDefinitionComponentAccessor> first = accessor.getConcept();
        ImmutableList<IConceptDefinitionComponentAccessor> second = accessor.getConcept();

        assertEquals(first, second);
        assertEquals(1, first.size());
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testGetConceptDoesNotModifyWrappedCodeSystem() {
        stubSingleConceptAccessor();
        codeSystem.setName("CS");
        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("A"));
        int sizeBefore = codeSystem.getConcept().size();

        accessor.getConcept();

        assertEquals(sizeBefore, codeSystem.getConcept().size());
        assertEquals("CS", codeSystem.getName());
        assertEquals("A", codeSystem.getConcept().get(0).getCode());
    }

    // ------------------------------------------------------------------
    // edge cases and exceptions
    // ------------------------------------------------------------------

    @Test
    public void testGetNameFollowsModelHasNameSemanticsForEmptyString() {
        codeSystem.setName("");

        Optional<String> name = accessor.getName();

        if (codeSystem.hasName()) {
            assertTrue(name.isPresent());
            assertEquals("", name.get());
        } else {
            assertFalse(name.isPresent());
        }
    }

    @Test
    public void testGetUrlFollowsModelHasUrlSemanticsForEmptyString() {
        codeSystem.setUrl("");

        Optional<String> url = accessor.getUrl();

        if (codeSystem.hasUrl()) {
            assertTrue(url.isPresent());
            assertEquals("", url.get());
        } else {
            assertFalse(url.isPresent());
        }
    }

    @Test
    public void testGetDescriptionFollowsModelHasDescriptionSemanticsForEmptyString() {
        codeSystem.setDescription("");

        Optional<String> description = accessor.getDescription();

        if (codeSystem.hasDescription()) {
            assertTrue(description.isPresent());
            assertEquals("", description.get());
        } else {
            assertFalse(description.isPresent());
        }
    }

    @Test
    public void testGettersPreserveWhitespaceOnlyValues() {
        codeSystem.setName("   ");
        codeSystem.setDescription("\t\n ");

        assertTrue(accessor.getName().isPresent());
        assertEquals("   ", accessor.getName().get());
        assertTrue(accessor.getDescription().isPresent());
        assertEquals("\t\n ", accessor.getDescription().get());
    }

    @Test
    public void testGettersPreserveSpecialCharactersAndUnicode() {
        final String name = "Pr\u00fcfsystem \u2013 \"Anf\u00fchrung\" <>&\\/\t%";
        final String url = "http://example.com/fhir/CodeSystem/a b?x=1&y=2#frag";
        final String description = "line1\nline2\ttab \u00e4\u00f6\u00fc";

        codeSystem.setName(name);
        codeSystem.setUrl(url);
        codeSystem.setDescription(description);

        assertEquals(name, accessor.getName().get());
        assertEquals(url, accessor.getUrl().get());
        assertEquals(description, accessor.getDescription().get());
    }

    @Test
    public void testGettersHandleVeryLongValues() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 500; i++) {
            sb.append("description-part-").append(i).append(' ');
        }
        final String longDescription = sb.toString();
        codeSystem.setDescription(longDescription);

        Optional<String> description = accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals(longDescription, description.get());
    }

    @Test
    public void testAccessorIsLiveViewOnWrappedCodeSystem() {
        CodeSystem fresh = new CodeSystem();
        CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(cache, fresh);

        assertFalse(localAccessor.getName().isPresent());
        assertFalse(localAccessor.getUrl().isPresent());
        assertFalse(localAccessor.getDescription().isPresent());

        fresh.setName("Late Name");
        fresh.setUrl("http://example.com/fhir/CodeSystem/late");
        fresh.setDescription("Late description");

        assertEquals("Late Name", localAccessor.getName().get());
        assertEquals("http://example.com/fhir/CodeSystem/late", localAccessor.getUrl().get());
        assertEquals("Late description", localAccessor.getDescription().get());
    }

    @Test
    public void testConceptAddedAfterConstructionIsPickedUp() {
        stubSingleConceptAccessor();
        assertTrue(accessor.getConcept().isEmpty());

        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("later"));

        assertEquals(1, accessor.getConcept().size());
    }

    @Test
    public void testGetConceptHandlesConceptWithoutCodeOrDisplay() {
        IConceptDefinitionComponentAccessor conceptAccessor = stubSingleConceptAccessor();
        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent());

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(1, concepts.size());
        assertSame(conceptAccessor, concepts.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetConceptResultRejectsAdd() {
        stubSingleConceptAccessor();
        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("A"));

        accessor.getConcept().add(Mockito.mock(IConceptDefinitionComponentAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetConceptResultRejectsRemove() {
        stubSingleConceptAccessor();
        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("A"));

        accessor.getConcept().remove(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetConceptResultRejectsSet() {
        stubSingleConceptAccessor();
        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("A"));

        accessor.getConcept().set(0, Mockito.mock(IConceptDefinitionComponentAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetConceptResultRejectsClear() {
        stubSingleConceptAccessor();
        codeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("A"));

        accessor.getConcept().clear();
    }

    @Test
    public void testGetConceptFailsWhenCacheCannotProvideAccessor() {
        // a cache that simply cannot resolve the concept component returns null
        final IAccessorCache unresolvingCache = Mockito.mock(IAccessorCache.class);
        final CodeSystem localCodeSystem = new CodeSystem();
        localCodeSystem.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("A"));
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(unresolvingCache, localCodeSystem);

        try {
            localAccessor.getConcept();
            fail("expected a NullPointerException when the cache returns no accessor");
        } catch (final NullPointerException expected) {
            // collecting a null element into an ImmutableList is rejected
            assertNotNull(expected);
        }
    }

    @Test
    public void testSimpleGettersNeverTouchTheCache() {
        codeSystem.setName("Name");
        codeSystem.setUrl("http://example.com/fhir/CodeSystem/name");
        codeSystem.setDescription("Description");

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();

        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testEqualsAndHashCodeBasics() {
        assertEquals(accessor, accessor);
        assertNotEquals(null, accessor);
        assertNotEquals("not an accessor", accessor);

        final int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
    }

    @Test
    public void testConceptListIsNotEmptyListInstance() {
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertEquals(java.util.Collections.emptyList(), concepts);
        assertTrue(concepts instanceof List);
    }
}
