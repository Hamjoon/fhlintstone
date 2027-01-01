package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.hamcrest.Matchers;

/**
 * Tests for {@link CodeSystemAccessorR4}.
 *
 * <p>The wrapped FHIR resource is always a real {@link CodeSystem} instance created through
 * its public constructor and setters. The only test doubles are the collaborators that the
 * permitted API surface does not expose any implementation for: the {@link IAccessorCache}
 * the accessor is managed by and the concept accessors handed out by that cache.</p>
 */
public class CodeSystemAccessorR4Test {

    private static final String NAME = "LOINC Code System";
    private static final String URL = "http://www.loinc.org/CodeSystem/LOINC";
    private static final String DESCRIPTION = "Codes and names defining the contents of LOINC.";

    private IAccessorCache cache;
    private CodeSystem codeSystem;
    private CodeSystemAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        codeSystem = new CodeSystem();
        accessor = new CodeSystemAccessorR4(cache, codeSystem);
    }

    // ------------------------------------------------------------------
    // construction
    // ------------------------------------------------------------------

    @Test
    public void constructorShouldCreateWorkingWrapperAroundGivenCodeSystem() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof ICodeSystemAccessor);

        // an empty CodeSystem must still be usable right away
        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
        assertNotNull(accessor.getConcept());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameShouldReturnNameIfCodeSystemHasOne() {
        codeSystem.setName(NAME);

        assertEquals(Optional.of(NAME), accessor.getName());
    }

    @Test
    public void getNameShouldReturnEmptyOptionalIfCodeSystemHasNoName() {
        assertFalse(accessor.getName().isPresent());
        assertEquals(Optional.empty(), accessor.getName());
    }

    @Test
    public void getNameShouldReturnEmptyOptionalForEmptyName() {
        codeSystem.setName("");

        assertEquals(Optional.empty(), accessor.getName());
    }

    @Test
    public void getNameShouldTreatWhitespaceAsPresentName() {
        codeSystem.setName(" ");

        assertEquals(Optional.of(" "), accessor.getName());
    }

    @Test
    public void getNameShouldReflectLateChangesOfWrappedCodeSystem() {
        assertEquals(Optional.empty(), accessor.getName());

        codeSystem.setName(NAME);
        assertEquals(Optional.of(NAME), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlShouldReturnUrlIfCodeSystemHasOne() {
        codeSystem.setUrl(URL);

        assertEquals(Optional.of(URL), accessor.getUrl());
    }

    @Test
    public void getUrlShouldReturnEmptyOptionalIfCodeSystemHasNoUrl() {
        assertFalse(accessor.getUrl().isPresent());
        assertEquals(Optional.empty(), accessor.getUrl());
    }

    @Test
    public void getUrlShouldReturnEmptyOptionalForEmptyUrl() {
        codeSystem.setUrl("");

        assertEquals(Optional.empty(), accessor.getUrl());
    }

    @Test
    public void getUrlShouldReflectLateChangesOfWrappedCodeSystem() {
        assertEquals(Optional.empty(), accessor.getUrl());

        codeSystem.setUrl(URL);
        assertEquals(Optional.of(URL), accessor.getUrl());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionShouldReturnDescriptionIfCodeSystemHasOne() {
        codeSystem.setDescription(DESCRIPTION);

        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void getDescriptionShouldReturnEmptyOptionalIfCodeSystemHasNoDescription() {
        assertFalse(accessor.getDescription().isPresent());
        assertEquals(Optional.empty(), accessor.getDescription());
    }

    @Test
    public void getDescriptionShouldReturnEmptyOptionalForEmptyDescription() {
        codeSystem.setDescription("");

        assertEquals(Optional.empty(), accessor.getDescription());
    }

    @Test
    public void getDescriptionShouldReflectLateChangesOfWrappedCodeSystem() {
        assertEquals(Optional.empty(), accessor.getDescription());

        codeSystem.setDescription(DESCRIPTION);
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    // ------------------------------------------------------------------
    // cross cutting behaviour of the metadata properties
    // ------------------------------------------------------------------

    @Test
    public void metadataPropertiesShouldStayIndependent() {
        codeSystem.setName(NAME);

        assertTrue(accessor.getName().isPresent());
        assertFalse(accessor.getUrl().isPresent());
        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void readingPropertiesShouldNotModifyWrappedCodeSystem() {
        codeSystem.setName(NAME);
        codeSystem.setDescription(DESCRIPTION);

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();

        assertTrue(codeSystem.hasName());
        assertTrue(codeSystem.hasDescription());
        assertFalse(codeSystem.hasUrl());
        assertNull(codeSystem.getUrl());
    }

    @Test
    public void equalsAndHashCodeShouldAtLeastFollowIdentityRules() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "no accessor");
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void getConceptShouldReturnEmptyListIfCodeSystemHasNoConcepts() {
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertThat(concepts, Matchers.hasSize(0));
        assertTrue(concepts instanceof ImmutableList);

        // nothing to wrap, therefore the cache must not be consulted at all
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void getConceptShouldWrapEveryConceptThroughCacheInOriginalOrder() {
        codeSystem.addConcept().setCode("A").setDisplay("First concept");
        codeSystem.addConcept().setCode("B").setDisplay("Second concept");
        codeSystem.addConcept().setCode("C");

        IConceptDefinitionComponentAccessor first = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor second = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor third = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(first, second, third);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, Matchers.hasSize(3));
        assertSame(first, concepts.get(0));
        assertSame(second, concepts.get(1));
        assertSame(third, concepts.get(2));
        Mockito.verify(cache, Mockito.times(3))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void getConceptShouldPickUpConceptsAddedAfterConstruction() {
        IConceptDefinitionComponentAccessor conceptAccessor = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(conceptAccessor);

        assertThat(accessor.getConcept(), Matchers.hasSize(0));

        codeSystem.addConcept().setCode("A");

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, Matchers.hasSize(1));
        assertSame(conceptAccessor, concepts.get(0));
    }

    @Test
    public void getConceptShouldReturnImmutableList() {
        codeSystem.addConcept().setCode("A");
        IConceptDefinitionComponentAccessor conceptAccessor = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(conceptAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        try {
            concepts.add(conceptAccessor);
            fail("The returned concept list must not be modifiable");
        } catch (UnsupportedOperationException expected) {
            // expected: Guava's ImmutableList rejects modification
        }
    }

    @Test
    public void getConceptShouldPropagateFailuresOfTheAccessorCache() {
        codeSystem.addConcept().setCode("A");
        IllegalStateException failure = new IllegalStateException("accessor cache is broken");
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenThrow(failure);

        try {
            accessor.getConcept();
            fail("A failing accessor cache must not be swallowed");
        } catch (IllegalStateException e) {
            assertSame(failure, e);
        }
    }

    @Test
    public void getConceptShouldFailIfCacheProvidesNoAccessor() {
        codeSystem.addConcept().setCode("A");
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(null);

        try {
            accessor.getConcept();
            fail("Guava's ImmutableList rejects null elements, so a missing accessor must surface");
        } catch (NullPointerException expected) {
            // expected: ImmutableList.toImmutableList() refuses null entries
        }
    }
}
