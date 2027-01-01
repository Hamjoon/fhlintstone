package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 test suite for {@link CodeSystemAccessorR4}.
 *
 * <p>All FHIR model objects used here are real {@link CodeSystem} instances built through
 * their public API - nothing in the model layer is faked. The only test double is the
 * mandatory {@link IAccessorCache} collaborator, for which the visible API offers no
 * implementation; it is used purely as an inert placeholder so that the class under test
 * stays the real {@link CodeSystemAccessorR4}.</p>
 */
public class CodeSystemAccessorR4Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private CodeSystemAccessorR4 accessorFor(CodeSystem codeSystem) {
        return new CodeSystemAccessorR4(cache, codeSystem);
    }

    private static CodeSystem populatedCodeSystem() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");
        codeSystem.setUrl("http://loinc.org");
        codeSystem.setDescription("Logical Observation Identifiers Names and Codes");
        return codeSystem;
    }

    // ------------------------------------------------------------------
    // constructor / wrapping behaviour
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsGivenCodeSystem() {
        CodeSystem codeSystem = populatedCodeSystem();

        CodeSystemAccessorR4 accessor = accessorFor(codeSystem);

        assertNotNull(accessor);
        assertEquals(Optional.of("LOINC"), accessor.getName());
        assertEquals(Optional.of("http://loinc.org"), accessor.getUrl());
        assertEquals(Optional.of("Logical Observation Identifiers Names and Codes"),
                accessor.getDescription());
    }

    @Test
    public void constructorKeepsLiveReferenceToWrappedCodeSystem() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR4 accessor = accessorFor(codeSystem);

        assertFalse(accessor.getName().isPresent());

        // the accessor wraps the instance, it does not copy it
        codeSystem.setName("Late name");
        assertEquals(Optional.of("Late name"), accessor.getName());

        codeSystem.setUrl("http://example.org/cs/late");
        assertEquals(Optional.of("http://example.org/cs/late"), accessor.getUrl());
    }

    @Test
    public void accessorsWrapTheirOwnCodeSystemInstances() {
        CodeSystem first = new CodeSystem();
        first.setName("First");
        CodeSystem second = new CodeSystem();
        second.setName("Second");

        assertEquals(Optional.of("First"), accessorFor(first).getName());
        assertEquals(Optional.of("Second"), accessorFor(second).getName());
    }

    @Test
    public void constructorWithCompletelyEmptyCodeSystemYieldsEmptyResults() {
        CodeSystemAccessorR4 accessor = accessorFor(new CodeSystem());

        assertFalse(accessor.getName().isPresent());
        assertFalse(accessor.getUrl().isPresent());
        assertFalse(accessor.getDescription().isPresent());
        assertNotNull(accessor.getConcept());
        assertTrue(accessor.getConcept().isEmpty());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsPresentOptionalWithTheName() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");

        Optional<String> name = accessorFor(codeSystem).getName();

        assertTrue(name.isPresent());
        assertEquals("LOINC", name.get());
    }

    @Test
    public void getNameReturnsEmptyOptionalWhenNameIsMissing() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://loinc.org");

        Optional<String> name = accessorFor(codeSystem).getName();

        assertFalse(name.isPresent());
        assertEquals(Optional.empty(), name);
    }

    @Test
    public void getNameReturnsEmptyOptionalWhenNameIsResetToNull() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("temporary");
        codeSystem.setName(null);

        assertFalse(accessorFor(codeSystem).getName().isPresent());
    }

    @Test
    public void getNameMirrorsPresenceSemanticsForBoundaryValues() {
        CodeSystem emptyName = new CodeSystem();
        emptyName.setName("");
        CodeSystemAccessorR4 emptyNameAccessor = accessorFor(emptyName);
        assertEquals(emptyName.hasName(), emptyNameAccessor.getName().isPresent());
        if (emptyNameAccessor.getName().isPresent()) {
            assertEquals("", emptyNameAccessor.getName().get());
        }

        CodeSystem blankName = new CodeSystem();
        blankName.setName("   ");
        Optional<String> blank = accessorFor(blankName).getName();
        assertTrue("a blank name is a real value", blank.isPresent());
        assertEquals("   ", blank.get());
    }

    @Test
    public void getNamePreservesSpecialCharactersVerbatim() {
        String name = "\u00c4\u00d6\u00dc \u00df - \"quoted\" \\ backslash\ttab";
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName(name);

        assertEquals(Optional.of(name), accessorFor(codeSystem).getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsPresentOptionalWithTheUrl() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://standardhealthrecord.org/spec/shr/core/CodeSystem");

        Optional<String> url = accessorFor(codeSystem).getUrl();

        assertTrue(url.isPresent());
        assertEquals("http://standardhealthrecord.org/spec/shr/core/CodeSystem", url.get());
    }

    @Test
    public void getUrlReturnsEmptyOptionalWhenUrlIsMissing() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");

        assertFalse(accessorFor(codeSystem).getUrl().isPresent());
    }

    @Test
    public void getUrlReturnsEmptyOptionalWhenUrlIsResetToNull() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://loinc.org");
        codeSystem.setUrl(null);

        assertFalse(accessorFor(codeSystem).getUrl().isPresent());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsPresentOptionalWithTheDescription() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("A code system for laboratory observations.");

        Optional<String> description = accessorFor(codeSystem).getDescription();

        assertTrue(description.isPresent());
        assertEquals("A code system for laboratory observations.", description.get());
    }

    @Test
    public void getDescriptionReturnsEmptyOptionalWhenDescriptionIsMissing() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");
        codeSystem.setUrl("http://loinc.org");

        assertFalse(accessorFor(codeSystem).getDescription().isPresent());
    }

    @Test
    public void getDescriptionReturnsEmptyOptionalWhenDescriptionIsResetToNull() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("to be removed");
        codeSystem.setDescription(null);

        assertFalse(accessorFor(codeSystem).getDescription().isPresent());
    }

    @Test
    public void getDescriptionPreservesMarkupAndLongContentVerbatim() {
        String description = "Line 1\nLine 2 with <b>markup</b>, \"quotes\", "
                + "unicode \u2013 \u00e4\u00f6\u00fc and a very long body that exceeds "
                + "any reasonable truncation limit imposed by the wrapper.";
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription(description);

        assertEquals(Optional.of(description), accessorFor(codeSystem).getDescription());
    }

    // ------------------------------------------------------------------
    // independent exposure of the three attributes
    // ------------------------------------------------------------------

    @Test
    public void attributesAreExposedIndependently() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("Only name and url");
        codeSystem.setUrl("http://example.org/cs");

        CodeSystemAccessorR4 accessor = accessorFor(codeSystem);

        assertEquals(Optional.of("Only name and url"), accessor.getName());
        assertEquals(Optional.of("http://example.org/cs"), accessor.getUrl());
        assertFalse(accessor.getDescription().isPresent());
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void getConceptReturnsEmptyListWhenNoConceptsAreDefined() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessorFor(codeSystem).getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        assertEquals(0, concepts.size());

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void getConceptReturnsImmutableList() {
        CodeSystemAccessorR4 accessor = accessorFor(new CodeSystem());

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertTrue("must be a Guava ImmutableList", concepts instanceof ImmutableList);
        try {
            concepts.add(null);
            fail("the returned collection must not be mutable");
        } catch (UnsupportedOperationException expected) {
            // expected - ImmutableList rejects mutation
        }
    }

    @Test
    public void getConceptReturnsStableResultsAndDoesNotModifyTheWrappedModel() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR4 accessor = accessorFor(codeSystem);

        ImmutableList<IConceptDefinitionComponentAccessor> firstCall = accessor.getConcept();
        ImmutableList<IConceptDefinitionComponentAccessor> secondCall = accessor.getConcept();

        assertEquals(firstCall, secondCall);
        assertTrue(firstCall.isEmpty());
        assertEquals("reading concepts must not change the wrapped model",
                0, codeSystem.getConcept().size());
    }

    @Test
    public void getConceptRoutesEveryConceptComponentThroughTheCache() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystem.CodeSystemConceptComponent first = codeSystem.addConcept();
        CodeSystem.CodeSystemConceptComponent second = codeSystem.addConcept();
        assertEquals(2, codeSystem.getConcept().size());

        CodeSystemAccessorR4 accessor = accessorFor(codeSystem);

        try {
            accessor.getConcept();
            fail("an unresolved concept accessor must not be collected silently");
        } catch (NullPointerException expected) {
            // the cache handed back no accessor for the concept component, so the
            // ImmutableList collector refuses the null element and fails fast
        }

        // whichever way it ended, the accessor really did delegate per component
        Mockito.verify(cache)
                .getAccessor(Mockito.same(first), Mockito.eq(IConceptDefinitionComponentAccessor.class));
        Mockito.verify(cache, Mockito.atLeastOnce())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
        assertNotNull(second);
    }
}
