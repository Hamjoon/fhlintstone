package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link CodeSystemAccessorR5}.
 *
 * <p>The accessor is a thin wrapper around {@link CodeSystem}; therefore every test builds a real
 * {@link CodeSystem} instance and a real {@link CodeSystemAccessorR5}. Only the mandatory collaborator
 * {@link IAccessorCache} (an interface without any published implementation) is replaced by a Mockito
 * double, which additionally allows the delegation performed by {@code getConcept()} to be verified.</p>
 */
public class CodeSystemAccessorR5Test {

    private static final String NAME = "LOINC Code System";
    private static final String URL = "http://loinc.org";
    private static final String DESCRIPTION = "Describes the LOINC code system.";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------ helpers

    private static CodeSystem.ConceptDefinitionComponent concept(final String code) {
        final CodeSystem.ConceptDefinitionComponent component = new CodeSystem.ConceptDefinitionComponent();
        component.setCode(code);
        return component;
    }

    /** A code system carrying name, url and description. */
    private static CodeSystem populatedCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName(NAME);
        codeSystem.setUrl(URL);
        codeSystem.setDescription(DESCRIPTION);
        return codeSystem;
    }

    // ------------------------------------------------------------- construction

    @Test
    public void constructorShouldCreateAnAccessorForTheGivenCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);

        assertThat(accessor, is(notNullValue()));
        assertThat(accessor, is(instanceOf(ICodeSystemAccessor.class)));
        assertThat(accessor, is(instanceOf(CanonicalResourceAccessorR5.class)));
    }

    // ------------------------------------------------------------------- getName

    @Test
    public void getNameShouldReturnValueOfWrappedCodeSystemWhenNameIsPresent() {
        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, populatedCodeSystem());

        assertThat(accessor.getName(), is(Optional.of(NAME)));
    }

    @Test
    public void getNameShouldBeEmptyWhenCodeSystemHasNoName() {
        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, new CodeSystem());

        final Optional<String> name = accessor.getName();

        assertNotNull(name);
        assertFalse(name.isPresent());
    }

    @Test
    public void getNameShouldBeEmptyAgainAfterTheNameWasRemoved() {
        final CodeSystem codeSystem = populatedCodeSystem();
        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);
        assertThat(accessor.getName(), is(Optional.of(NAME)));

        codeSystem.setName(null);

        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void getNameShouldBePresentForAnEmptyNameValue() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("");

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);

        assertThat(accessor.getName(), is(Optional.of("")));
    }

    @Test
    public void getNameShouldNotAlterNonAsciiContent() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("CodeSystem für Prüfungen – Ω");

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);

        assertThat(accessor.getName(), is(Optional.of("CodeSystem für Prüfungen – Ω")));
    }

    // --------------------------------------------------------------------- getUrl

    @Test
    public void getUrlShouldReturnValueOfWrappedCodeSystemWhenUrlIsPresent() {
        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, populatedCodeSystem());

        assertThat(accessor.getUrl(), is(Optional.of(URL)));
    }

    @Test
    public void getUrlShouldBeEmptyWhenCodeSystemHasNoUrl() {
        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, new CodeSystem());

        final Optional<String> url = accessor.getUrl();

        assertNotNull(url);
        assertFalse(url.isPresent());
    }

    @Test
    public void getUrlShouldReturnInvalidValuesUnchanged() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("not a canonical url !!");

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);

        assertThat(accessor.getUrl(), is(Optional.of("not a canonical url !!")));
    }

    // ----------------------------------------------------------- getDescription

    @Test
    public void getDescriptionShouldReturnValueOfWrappedCodeSystemWhenDescriptionIsPresent() {
        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, populatedCodeSystem());

        assertThat(accessor.getDescription(), is(Optional.of(DESCRIPTION)));
    }

    @Test
    public void getDescriptionShouldBeEmptyWhenCodeSystemHasNoDescription() {
        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, new CodeSystem());

        final Optional<String> description = accessor.getDescription();

        assertNotNull(description);
        assertFalse(description.isPresent());
    }

    @Test
    public void getDescriptionShouldSupportMultiLineContent() {
        final String description = "first line\nsecond line\twith tab";
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription(description);

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);

        assertThat(accessor.getDescription(), is(Optional.of(description)));
    }

    // ------------------------------------------------------- attribute isolation

    @Test
    public void metadataAccessorsShouldStayIndependentForEachAttribute() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(URL);

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);

        assertFalse(accessor.getName().isPresent());
        assertThat(accessor.getUrl(), is(Optional.of(URL)));
        assertFalse(accessor.getDescription().isPresent());
    }

    // ----------------------------------------------------------------- getConcept

    @Test
    public void getConceptShouldReturnEmptyListWhenNoConceptsAreDefined() {
        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, new CodeSystem());

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, is(notNullValue()));
        assertTrue(concepts.isEmpty());
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void getConceptShouldResolveEveryConceptThroughTheCache() {
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystem.ConceptDefinitionComponent first = concept("A");
        final CodeSystem.ConceptDefinitionComponent second = concept("B");
        codeSystem.addConcept(first);
        codeSystem.addConcept(second);

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, is(notNullValue()));
        assertEquals(2, concepts.size());
        Mockito.verify(this.cache).getAccessor(first, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void getConceptShouldPreserveOrderAndCardinalityOfUnderlyingConcepts() {
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystem.ConceptDefinitionComponent first = concept("first");
        final CodeSystem.ConceptDefinitionComponent middle = concept("middle");
        final CodeSystem.ConceptDefinitionComponent last = concept("last");
        codeSystem.addConcept(first);
        codeSystem.addConcept(middle);
        codeSystem.addConcept(last);

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(3, concepts.size());

        final InOrder inOrder = Mockito.inOrder(this.cache);
        inOrder.verify(this.cache).getAccessor(first, IConceptDefinitionComponentAccessor.class);
        inOrder.verify(this.cache).getAccessor(middle, IConceptDefinitionComponentAccessor.class);
        inOrder.verify(this.cache).getAccessor(last, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void getConceptShouldQueryTheCacheAgainOnEveryInvocation() {
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystem.ConceptDefinitionComponent only = concept("only");
        codeSystem.addConcept(only);

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);

        assertEquals(1, accessor.getConcept().size());
        assertEquals(1, accessor.getConcept().size());

        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(only, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void getConceptShouldNotModifyTheWrappedCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(concept("A"));
        codeSystem.addConcept(concept("B"));

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);
        accessor.getConcept();

        assertEquals(2, codeSystem.getConcept().size());
        assertEquals("A", codeSystem.getConcept().get(0).getCode());
        assertEquals("B", codeSystem.getConcept().get(1).getCode());
    }

    @Test
    public void getConceptShouldReturnAnImmutableList() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(concept("A"));

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(this.cache, codeSystem);
        final List<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        try {
            concepts.add(null);
            fail("The returned concept list is expected to be immutable.");
        } catch (final UnsupportedOperationException expected) {
            // documented behaviour of ImmutableList
        }
    }
}
