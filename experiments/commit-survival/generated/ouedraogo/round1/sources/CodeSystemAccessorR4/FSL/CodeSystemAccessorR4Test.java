package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

public class CodeSystemAccessorR4Test {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static CodeSystemAccessorR4 newAccessor(final CodeSystem codeSystem) {
        return new CodeSystemAccessorR4(newCache(), codeSystem);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameEmptyIfNotSet() {
        final CodeSystem codeSystem = new CodeSystem();
        assertFalse(codeSystem.hasName());

        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        assertEquals(Optional.empty(), accessor.getName());
    }

    @Test
    public void testGetNamePresent() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("MyCodeSystem");

        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        assertEquals(Optional.of("MyCodeSystem"), accessor.getName());
    }

    @Test
    public void testGetNameReflectsLaterChanges() {
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);
        assertEquals(Optional.empty(), accessor.getName());

        codeSystem.setName("LaterName");

        assertEquals(Optional.of("LaterName"), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlEmptyIfNotSet() {
        final CodeSystem codeSystem = new CodeSystem();
        assertFalse(codeSystem.hasUrl());

        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        assertEquals(Optional.empty(), accessor.getUrl());
    }

    @Test
    public void testGetUrlPresent() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.com/fhir/CodeSystem/my-cs");

        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        assertEquals(Optional.of("http://example.com/fhir/CodeSystem/my-cs"), accessor.getUrl());
    }

    @Test
    public void testGetNameAndUrlIndependent() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.com/cs");

        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        assertEquals(Optional.of("http://example.com/cs"), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionEmptyIfNotSet() {
        final CodeSystem codeSystem = new CodeSystem();
        assertFalse(codeSystem.hasDescription());

        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        assertEquals(Optional.empty(), accessor.getDescription());
    }

    @Test
    public void testGetDescriptionPresent() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("A description of the code system");

        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        assertEquals(Optional.of("A description of the code system"), accessor.getDescription());
    }

    @Test
    public void testAllPropertiesTogether() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");
        codeSystem.setUrl("http://loinc.org");
        codeSystem.setDescription("Logical Observation Identifiers Names and Codes");

        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        assertEquals(Optional.of("LOINC"), accessor.getName());
        assertEquals(Optional.of("http://loinc.org"), accessor.getUrl());
        assertEquals(Optional.of("Logical Observation Identifiers Names and Codes"), accessor.getDescription());
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetConceptEmptyIfNoConcepts() {
        final CodeSystem codeSystem = new CodeSystem();
        assertTrue(codeSystem.getConcept().isEmpty());

        final CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertTrue(concepts.isEmpty());
        assertEquals(0, concepts.size());
    }

    @Test
    public void testGetConceptMapsEachComponentThroughCache() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystem.ConceptDefinitionComponent first = new CodeSystem.ConceptDefinitionComponent();
        first.setCode("A");
        first.setDisplay("First concept");
        final CodeSystem.ConceptDefinitionComponent second = new CodeSystem.ConceptDefinitionComponent();
        second.setCode("B");
        second.setDisplay("Second concept");
        codeSystem.addConcept(first);
        codeSystem.addConcept(second);

        final IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(first, IConceptDefinitionComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IConceptDefinitionComponentAccessor.class)).thenReturn(secondAccessor);

        final CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(2, concepts.size());
        assertEquals(firstAccessor, concepts.get(0));
        assertEquals(secondAccessor, concepts.get(1));

        Mockito.verify(cache).getAccessor(first, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(second, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void testGetConceptIsRecomputedOnEveryCall() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, codeSystem);

        assertEquals(0, accessor.getConcept().size());

        final CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        concept.setCode("C");
        codeSystem.addConcept(concept);

        final IConceptDefinitionComponentAccessor conceptAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(conceptAccessor);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertEquals(1, concepts.size());
        assertEquals(conceptAccessor, concepts.get(0));
    }

    @Test
    public void testGetConceptDoesNotTouchWrappedCodeSystemInstance() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // the wrapped model object must not be modified by merely reading the concepts
        assertTrue(codeSystem.getConcept().isEmpty());
        assertNotSame(concepts, codeSystem.getConcept());
        Mockito.verifyNoMoreInteractions(cache);
    }

    // ------------------------------------------------------------------
    // general / interface behaviour
    // ------------------------------------------------------------------

    @Test
    public void testIsAnICodeSystemAccessor() {
        final CodeSystemAccessorR4 accessor = newAccessor(new CodeSystem());

        assertTrue(accessor instanceof ICodeSystemAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof MetadataResourceAccessorR4);
    }

    @Test
    public void testDistinctAccessorsAreNotTheSameInstance() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("CS");

        final CodeSystemAccessorR4 first = newAccessor(codeSystem);
        final CodeSystemAccessorR4 second = newAccessor(codeSystem);

        assertNotSame(first, second);
        assertEquals(first.getName(), second.getName());
        assertEquals(first.getUrl(), second.getUrl());
        assertEquals(first.getDescription(), second.getDescription());
        assertEquals(first.getConcept(), second.getConcept());
    }

    @Test
    public void testWrapsTheGivenCodeSystemOnly() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final CodeSystem own = new CodeSystem();
        own.setName("Own");
        final CodeSystem other = new CodeSystem();
        other.setName("Other");

        final CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, own);

        assertEquals(Optional.of("Own"), accessor.getName());
        assertFalse(Optional.of("Other").equals(accessor.getName()));
    }
}
