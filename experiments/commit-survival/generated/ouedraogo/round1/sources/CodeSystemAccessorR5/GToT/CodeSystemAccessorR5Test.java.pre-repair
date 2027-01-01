/*
 * JUnit 4 test suite for {@link CodeSystemAccessorR5}.
 *
 * Strategy agreed upon by the review panel:
 *  - the class under test and all HAPI FHIR R5 model objects are REAL objects,
 *    built through their public constructors/setters;
 *  - only the collaborator that is not part of the class under test
 *    (IAccessorCache and the accessor it hands out) is replaced by a Mockito
 *    double, because the published API of this library contains no concrete
 *    implementation of those contracts;
 *  - the private Lombok getter (AccessLevel.PRIVATE) is intentionally NOT
 *    tested, it is not part of the public API.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.mockito.Mockito;

public class CodeSystemAccessorR5Test {

    private static final String SAMPLE_URL = "http://terminology.hl7.org/CodeSystem/administrative-gender";
    private static final String SAMPLE_NAME = "Administrative Gender";
    private static final String SAMPLE_DESCRIPTION = "Codes defining administrative genders.";

    private IAccessorCache cache;
    private CodeSystem codeSystem;
    private CodeSystemAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);

        codeSystem = new CodeSystem();
        codeSystem.setUrl(SAMPLE_URL);
        codeSystem.setName(SAMPLE_NAME);
        codeSystem.setDescription(SAMPLE_DESCRIPTION);

        accessor = new CodeSystemAccessorR5(cache, codeSystem);
    }

    // ------------------------------------------------------------------
    // Basic functionality of every public member
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenCodeSystem() {
        CodeSystemAccessorR5 wrapper = new CodeSystemAccessorR5(cache, codeSystem);

        assertNotNull(wrapper);
        assertTrue("the accessor must be usable as an ICodeSystemAccessor",
                wrapper instanceof ICodeSystemAccessor);

        // the wrapped model is observable through the public getters
        assertEquals(Optional.of(SAMPLE_NAME), wrapper.getName());
        assertEquals(Optional.of(SAMPLE_URL), wrapper.getUrl());
        assertEquals(Optional.of(SAMPLE_DESCRIPTION), wrapper.getDescription());
    }

    @Test
    public void getNameReturnsTheNameOfTheWrappedCodeSystem() {
        assertEquals(Optional.of(SAMPLE_NAME), accessor.getName());
    }

    @Test
    public void getUrlReturnsTheUrlOfTheWrappedCodeSystem() {
        assertEquals(Optional.of(SAMPLE_URL), accessor.getUrl());
    }

    @Test
    public void getDescriptionReturnsTheDescriptionOfTheWrappedCodeSystem() {
        assertEquals(Optional.of(SAMPLE_DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void getConceptReturnsAnEmptyListForACodeSystemWithoutConcepts() {
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull("getConcept() must never return null", concepts);
        assertTrue(concepts.isEmpty());
        assertEquals(0, concepts.size());
    }

    // ------------------------------------------------------------------
    // Edge cases: absent / empty / exotic values
    // ------------------------------------------------------------------

    @Test
    public void getNameIsEmptyWhenNoNameIsSet() {
        CodeSystemAccessorR5 bare = new CodeSystemAccessorR5(cache, new CodeSystem());

        assertEquals(Optional.empty(), bare.getName());
        assertFalse(bare.getName().isPresent());
    }

    @Test
    public void getUrlIsEmptyWhenNoUrlIsSet() {
        CodeSystemAccessorR5 bare = new CodeSystemAccessorR5(cache, new CodeSystem());

        assertEquals(Optional.empty(), bare.getUrl());
        assertFalse(bare.getUrl().isPresent());
    }

    @Test
    public void getDescriptionIsEmptyWhenNoDescriptionIsSet() {
        CodeSystemAccessorR5 bare = new CodeSystemAccessorR5(cache, new CodeSystem());

        assertEquals(Optional.empty(), bare.getDescription());
        assertFalse(bare.getDescription().isPresent());
    }

    @Test
    public void getNameReportsAPresentEmptyStringBecausePresenceIsElementBased() {
        CodeSystem emptyName = new CodeSystem();
        emptyName.setName("");

        CodeSystemAccessorR5 wrapper = new CodeSystemAccessorR5(cache, emptyName);

        assertTrue("an empty element is still a present element", wrapper.getName().isPresent());
        assertEquals(Optional.of(""), wrapper.getName());
    }

    @Test
    public void gettersKeepUnicodeWhitespaceAndSpecialCharactersIntact() {
        String tricky = "  código✓ \n §\"&<  ";
        CodeSystem cs = new CodeSystem();
        cs.setName(tricky);
        cs.setUrl("http://ex.am/a?b=c&d=e#frag");
        cs.setDescription(tricky);

        CodeSystemAccessorR5 wrapper = new CodeSystemAccessorR5(cache, cs);

        assertEquals(Optional.of(tricky), wrapper.getName());
        assertEquals(Optional.of("http://ex.am/a?b=c&d=e#frag"), wrapper.getUrl());
        assertEquals(Optional.of(tricky), wrapper.getDescription());
    }

    @Test
    public void gettersAreIndependentFromEachOther() {
        CodeSystem cs = new CodeSystem();
        cs.setName("only a name");

        CodeSystemAccessorR5 wrapper = new CodeSystemAccessorR5(cache, cs);

        assertEquals(Optional.of("only a name"), wrapper.getName());
        assertEquals(Optional.empty(), wrapper.getUrl());
        assertEquals(Optional.empty(), wrapper.getDescription());
    }

    @Test
    public void gettersReflectChangesAppliedAfterConstruction() {
        CodeSystem cs = new CodeSystem();
        CodeSystemAccessorR5 wrapper = new CodeSystemAccessorR5(cache, cs);

        assertEquals(Optional.empty(), wrapper.getUrl());

        cs.setUrl("http://example.org/late/url");

        assertEquals("the accessor wraps the live model object",
                Optional.of("http://example.org/late/url"), wrapper.getUrl());
    }

    // ------------------------------------------------------------------
    // Edge cases: getConcept() mapping behaviour
    // ------------------------------------------------------------------

    @Test
    public void getConceptMapsEveryConceptComponentThroughTheCacheInDocumentOrder() {
        CodeSystem cs = new CodeSystem();
        CodeSystem.ConceptDefinitionComponent first = new CodeSystem.ConceptDefinitionComponent();
        first.setCode("M");
        CodeSystem.ConceptDefinitionComponent second = new CodeSystem.ConceptDefinitionComponent();
        second.setCode("F");
        cs.addConcept(first);
        cs.addConcept(second);

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        IAccessorCache mappingCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(mappingCache.getAccessor(Mockito.same(first),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(mappingCache.getAccessor(Mockito.same(second),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(secondAccessor);

        CodeSystemAccessorR5 wrapper = new CodeSystemAccessorR5(mappingCache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = wrapper.getConcept();

        assertThat(concepts, Matchers.hasSize(2));
        assertThat(concepts, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(mappingCache).getAccessor(Mockito.same(first),
                Mockito.eq(IConceptDefinitionComponentAccessor.class));
        Mockito.verify(mappingCache).getAccessor(Mockito.same(second),
                Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void getConceptReturnsAnUnmodifiableList() {
        CodeSystem cs = new CodeSystem();
        cs.addConcept(new CodeSystem.ConceptDefinitionComponent());

        IConceptDefinitionComponentAccessor mapped =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IAccessorCache mappingCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(mappingCache.getAccessor(Mockito.any(),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(mapped);

        CodeSystemAccessorR5 wrapper = new CodeSystemAccessorR5(mappingCache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = wrapper.getConcept();

        assertEquals(1, concepts.size());
        try {
            concepts.add(mapped);
            fail("the returned collection must be an ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected: Guava lists reject mutation
        }
    }

    @Test
    public void getConceptIsRepeatableAndStable() {
        CodeSystem cs = new CodeSystem();
        cs.addConcept(new CodeSystem.ConceptDefinitionComponent());
        cs.addConcept(new CodeSystem.ConceptDefinitionComponent());

        IConceptDefinitionComponentAccessor mapped =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IAccessorCache mappingCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(mappingCache.getAccessor(Mockito.any(),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(mapped);

        CodeSystemAccessorR5 wrapper = new CodeSystemAccessorR5(mappingCache, cs);

        assertEquals(2, wrapper.getConcept().size());
        assertEquals("repeated calls must not lose or duplicate elements",
                wrapper.getConcept().size(), wrapper.getConcept().size());
    }

    // ------------------------------------------------------------------
    // Error scenario: unusable cache
    // ------------------------------------------------------------------

    @Test
    public void getConceptWithoutAUsableCacheFailsWithNullPointerException() {
        CodeSystem cs = new CodeSystem();
        cs.addConcept(new CodeSystem.ConceptDefinitionComponent());

        try {
            CodeSystemAccessorR5 broken = new CodeSystemAccessorR5(null, cs);
            broken.getConcept();
            fail("mapping concepts requires a working accessor cache");
        } catch (NullPointerException expected) {
            // either the cache is rejected up-front, or the mapping lambda
            // dereferences a null cache - both are an error situation.
        }
    }

    @Test
    public void metadataGettersDoNotRequireAUsableCache() {
        CodeSystem cs = new CodeSystem();
        cs.setName("no cache needed");
        cs.addConcept(new CodeSystem.ConceptDefinitionComponent());

        CodeSystemAccessorR5 broken;
        try {
            broken = new CodeSystemAccessorR5(null, cs);
        } catch (RuntimeException earlyRejection) {
            // if the cache is validated in the constructor, nothing to test here
            return;
        }

        assertEquals(Optional.of("no cache needed"), broken.getName());
    }

    // ------------------------------------------------------------------
    // Generated equals()/hashCode() (@EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void twoAccessorsWrappingTheSameModelObjectAreEqual() {
        CodeSystemAccessorR5 twin = new CodeSystemAccessorR5(cache, codeSystem);

        assertEquals(accessor, twin);
        assertEquals(twin, accessor);
        assertEquals(accessor.hashCode(), twin.hashCode());
    }

    @Test
    public void equalsIsReflexiveAndRejectsNullAndForeignTypes() {
        assertEquals(accessor, accessor);
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
    }

    @Test
    public void accessorsWrappingDifferentCodeSystemsAreNotEqual() {
        CodeSystem other = new CodeSystem();
        other.setUrl("http://example.org/some-other-code-system");
        other.setName("Some Other Code System");

        CodeSystemAccessorR5 otherAccessor = new CodeSystemAccessorR5(cache, other);

        assertFalse(accessor.equals(otherAccessor));
        assertFalse(otherAccessor.equals(accessor));
    }

    // ------------------------------------------------------------------
    // Smoke check of an inherited public accessor method
    // ------------------------------------------------------------------

    @Test
    public void inheritedIdAccessorExposesTheResourceId() {
        codeSystem.setId("administrative-gender");

        assertEquals(Optional.of("administrative-gender"), accessor.getId());
    }

    @Test
    public void inheritedIdAccessorIsEmptyWhenNoIdIsSet() {
        assertEquals(Optional.empty(), accessor.getId());
    }
}
