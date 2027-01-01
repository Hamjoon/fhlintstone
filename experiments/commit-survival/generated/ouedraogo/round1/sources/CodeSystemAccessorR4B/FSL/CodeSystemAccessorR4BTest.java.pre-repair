package de.fhlintstone.accessors.model;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link CodeSystemAccessorR4B}.
 */
public class CodeSystemAccessorR4BTest {

    private static final String NAME = "My Code System";
    private static final String URL = "http://example.org/fhir/CodeSystem/my-code-system";
    private static final String DESCRIPTION = "A descriptive text of the code system.";

    private IAccessorCache cache;
    private IConceptDefinitionComponentAccessor conceptAccessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        conceptAccessor = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.<IConceptDefinitionComponentAccessor>getAccessor(any(),
                        eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(conceptAccessor);
    }

    private static CodeSystem newCodeSystem() {
        return new CodeSystem();
    }

    private static CodeSystem.ConceptDefinitionComponent newConcept(String code, String display) {
        final CodeSystem.ConceptDefinitionComponent component = new CodeSystem.ConceptDefinitionComponent();
        component.setCode(code);
        component.setDisplay(display);
        return component;
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameIfPresent() {
        final CodeSystem codeSystem = newCodeSystem();
        codeSystem.setName(NAME);

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final Optional<String> result = accessor.getName();
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(Optional.of(NAME), result);
    }

    @Test
    public void testGetNameIfAbsent() {
        final CodeSystem codeSystem = newCodeSystem();

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final Optional<String> result = accessor.getName();
        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetNameReflectsChangesOnWrappedResource() {
        final CodeSystem codeSystem = newCodeSystem();
        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        assertFalse(accessor.getName().isPresent());

        codeSystem.setName("Later Name");

        assertEquals(Optional.of("Later Name"), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlIfPresent() {
        final CodeSystem codeSystem = newCodeSystem();
        codeSystem.setUrl(URL);

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final Optional<String> result = accessor.getUrl();
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(Optional.of(URL), result);
    }

    @Test
    public void testGetUrlIfAbsent() {
        final CodeSystem codeSystem = newCodeSystem();

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final Optional<String> result = accessor.getUrl();
        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionIfPresent() {
        final CodeSystem codeSystem = newCodeSystem();
        codeSystem.setDescription(DESCRIPTION);

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final Optional<String> result = accessor.getDescription();
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(Optional.of(DESCRIPTION), result);
    }

    @Test
    public void testGetDescriptionIfAbsent() {
        final CodeSystem codeSystem = newCodeSystem();

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final Optional<String> result = accessor.getDescription();
        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetConceptWithoutConcepts() {
        final CodeSystem codeSystem = newCodeSystem();

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertNotNull(concepts);
        assertThat(concepts, is(empty()));
        assertEquals(0, concepts.size());
    }

    @Test
    public void testGetConceptWithSingleConcept() {
        final CodeSystem codeSystem = newCodeSystem();
        codeSystem.addConcept(newConcept("code-a", "Display A"));

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertNotNull(concepts);
        assertEquals(1, concepts.size());
        assertThat(concepts.get(0), is(sameInstance(conceptAccessor)));

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testGetConceptWithMultipleConcepts() {
        final CodeSystem codeSystem = newCodeSystem();
        codeSystem.addConcept(newConcept("code-a", "Display A"));
        codeSystem.addConcept(newConcept("code-b", "Display B"));
        codeSystem.addConcept(newConcept("code-c", "Display C"));

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertEquals(3, concepts.size());
        for (final IConceptDefinitionComponentAccessor concept : concepts) {
            assertThat(concept, is(sameInstance(conceptAccessor)));
        }

        Mockito.verify(cache, Mockito.times(3))
                .getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testGetConceptReturnsImmutableList() {
        final CodeSystem codeSystem = newCodeSystem();
        codeSystem.addConcept(newConcept("code-a", "Display A"));

        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        try {
            concepts.add(conceptAccessor);
            fail("Expected an UnsupportedOperationException for an immutable list.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetConceptReflectsChangesOnWrappedResource() {
        final CodeSystem codeSystem = newCodeSystem();
        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        assertEquals(0, accessor.getConcept().size());

        codeSystem.addConcept(newConcept("code-a", "Display A"));
        codeSystem.addConcept(newConcept("code-b", "Display B"));

        assertEquals(2, accessor.getConcept().size());
    }

    // ------------------------------------------------------------------
    // general behaviour / independence of the wrapped resource
    // ------------------------------------------------------------------

    @Test
    public void testAccessorsWrapTheGivenCodeSystem() {
        final CodeSystem first = newCodeSystem();
        first.setName(NAME);
        first.setUrl(URL);
        first.setDescription(DESCRIPTION);
        first.addConcept(newConcept("code-a", "Display A"));

        final CodeSystem second = newCodeSystem();

        final CodeSystemAccessorR4B firstAccessor = new CodeSystemAccessorR4B(cache, first);
        final CodeSystemAccessorR4B secondAccessor = new CodeSystemAccessorR4B(cache, second);

        assertEquals(Optional.of(NAME), firstAccessor.getName());
        assertEquals(Optional.of(URL), firstAccessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), firstAccessor.getDescription());
        assertEquals(1, firstAccessor.getConcept().size());

        assertEquals(Optional.empty(), secondAccessor.getName());
        assertEquals(Optional.empty(), secondAccessor.getUrl());
        assertEquals(Optional.empty(), secondAccessor.getDescription());
        assertEquals(0, secondAccessor.getConcept().size());

        assertNotNull(firstAccessor);
        assertNotNull(secondAccessor);
    }

    @Test
    public void testAccessorIsAssignableToItsInterfaces() {
        final CodeSystem codeSystem = newCodeSystem();
        final CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        assertTrue(accessor instanceof CodeSystemAccessorR4B);
        assertTrue(accessor instanceof ICodeSystemAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
        assertTrue(accessor instanceof IDomainResourceAccessor);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
    }
}
