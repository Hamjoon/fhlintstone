/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR5;
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.model.DomainResourceAccessorR5;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR5;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CodeSystemAccessorR5}.
 */
public class CodeSystemAccessorR5Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        // the accessor cache is a collaborator that hands out accessors for model objects,
        // it is created by the framework - here a stub is used to observe the delegation
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    private CodeSystemAccessorR5 createAccessor(CodeSystem codeSystem) {
        return new CodeSystemAccessorR5(this.cache, codeSystem);
    }

    private CodeSystem createCodeSystem() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("code-system-id");
        codeSystem.setName("My Code System");
        codeSystem.setUrl("http://example.org/fhir/CodeSystem/my-code-system");
        codeSystem.setDescription("A code system used for testing.");
        return codeSystem;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstanceOfAllInterfaces() {
        CodeSystemAccessorR5 accessor = createAccessor(createCodeSystem());

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(CodeSystemAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(CanonicalResourceAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(DomainResourceAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(ResourceAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(BaseAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(Accessor.class));
        assertThat(accessor, Matchers.instanceOf(ICodeSystemAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IMetadataResourceAccessor.class));
        assertThat(accessor, Matchers.instanceOf(ICanonicalResourceAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IDomainResourceAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IResourceAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBaseAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IAccessor.class));
    }

    @Test
    public void testToStringIsAvailable() {
        CodeSystemAccessorR5 accessor = createAccessor(createCodeSystem());

        assertThat(accessor.toString(), Matchers.notNullValue());
    }

    @Test
    public void testChildrenAreAvailable() {
        CodeSystemAccessorR5 accessor = createAccessor(createCodeSystem());

        ImmutableList<IPropertyAccessor> children = accessor.children();
        assertThat(children, Matchers.notNullValue());
    }

    @Test
    public void testGetChildByNameReturnsOptional() {
        CodeSystemAccessorR5 accessor = createAccessor(createCodeSystem());

        Optional<IPropertyAccessor> child = accessor.getChildByName("url");
        assertThat(child, Matchers.notNullValue());
    }

    @Test
    public void testGetIdIsInheritedFromResourceAccessor() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("cs-123");
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        Optional<String> id = accessor.getId();
        assertThat(id, Matchers.notNullValue());
        assertThat(id, Matchers.equalTo(Optional.of("cs-123")));
    }

    @Test
    public void testGetIdIsEmptyIfNotSet() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        Optional<String> id = accessor.getId();
        assertThat(id, Matchers.notNullValue());
        assertThat(id.isPresent(), Matchers.is(false));
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameIsPresentIfCodeSystemHasName() {
        CodeSystem codeSystem = createCodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.notNullValue());
        assertThat(name, Matchers.equalTo(Optional.of("My Code System")));
        assertThat(name.get(), Matchers.is("My Code System"));
    }

    @Test
    public void testGetNameIsEmptyIfCodeSystemHasNoName() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.notNullValue());
        assertThat(name.isPresent(), Matchers.is(false));
        assertThat(name, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetNameReflectsChangesOnWrappedCodeSystem() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        assertThat(accessor.getName().isPresent(), Matchers.is(false));

        codeSystem.setName("Later Name");

        assertThat(accessor.getName(), Matchers.equalTo(Optional.of("Later Name")));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlIsPresentIfCodeSystemHasUrl() {
        CodeSystem codeSystem = createCodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        Optional<String> url = accessor.getUrl();

        assertThat(url, Matchers.notNullValue());
        assertThat(url, Matchers.equalTo(Optional.of("http://example.org/fhir/CodeSystem/my-code-system")));
    }

    @Test
    public void testGetUrlIsEmptyIfCodeSystemHasNoUrl() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        Optional<String> url = accessor.getUrl();

        assertThat(url, Matchers.notNullValue());
        assertThat(url.isPresent(), Matchers.is(false));
        assertThat(url, Matchers.equalTo(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionIsPresentIfCodeSystemHasDescription() {
        CodeSystem codeSystem = createCodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        Optional<String> description = accessor.getDescription();

        assertThat(description, Matchers.notNullValue());
        assertThat(description, Matchers.equalTo(Optional.of("A code system used for testing.")));
    }

    @Test
    public void testGetDescriptionIsEmptyIfCodeSystemHasNoDescription() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        Optional<String> description = accessor.getDescription();

        assertThat(description, Matchers.notNullValue());
        assertThat(description.isPresent(), Matchers.is(false));
        assertThat(description, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetNameUrlAndDescriptionAreIndependent() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.org/cs");
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        assertThat(accessor.getName().isPresent(), Matchers.is(false));
        assertThat(accessor.getUrl().isPresent(), Matchers.is(true));
        assertThat(accessor.getDescription().isPresent(), Matchers.is(false));
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetConceptIsEmptyIfCodeSystemHasNoConcepts() {
        CodeSystem codeSystem = createCodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, Matchers.notNullValue());
        assertThat(concepts.isEmpty(), Matchers.is(true));
        assertThat(concepts, Matchers.empty());
        Mockito.verifyNoInteractions(this.cache);
    }

    @Test
    public void testGetConceptDelegatesToCacheForSingleConcept() {
        CodeSystem codeSystem = createCodeSystem();
        CodeSystem.CodeSystemConcept concept = new CodeSystem.CodeSystemConcept();
        codeSystem.getConcept().add(concept);
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        IConceptDefinitionComponentAccessor expectedAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(expectedAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, Matchers.hasSize(1));
        assertThat(concepts.get(0), Matchers.sameInstance(expectedAccessor));
        Mockito.verify(this.cache).getAccessor(concept, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void testGetConceptPreservesOrderAndSize() {
        CodeSystem codeSystem = createCodeSystem();
        CodeSystem.CodeSystemConcept first = new CodeSystem.CodeSystemConcept();
        CodeSystem.CodeSystemConcept second = new CodeSystem.CodeSystemConcept();
        CodeSystem.CodeSystemConcept third = new CodeSystem.CodeSystemConcept();
        codeSystem.getConcept().add(first);
        codeSystem.getConcept().add(second);
        codeSystem.getConcept().add(third);
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor thirdAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        Mockito.when(this.cache.getAccessor(Mockito.same(first),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(Mockito.same(second),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(secondAccessor);
        Mockito.when(this.cache.getAccessor(Mockito.same(third),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(thirdAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, Matchers.hasSize(3));
        assertThat(concepts.get(0), Matchers.sameInstance(firstAccessor));
        assertThat(concepts.get(1), Matchers.sameInstance(secondAccessor));
        assertThat(concepts.get(2), Matchers.sameInstance(thirdAccessor));
        Mockito.verify(this.cache).getAccessor(first, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(this.cache).getAccessor(third, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void testGetConceptIsImmutableResult() {
        CodeSystem codeSystem = createCodeSystem();
        codeSystem.getConcept().add(new CodeSystem.CodeSystemConcept());
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        IConceptDefinitionComponentAccessor conceptAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(conceptAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, Matchers.instanceOf(ImmutableList.class));

        try {
            concepts.add(conceptAccessor);
            fail("expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetConceptReflectsConceptsAddedAfterConstruction() {
        CodeSystem codeSystem = createCodeSystem();
        CodeSystemAccessorR5 accessor = createAccessor(codeSystem);

        assertThat(accessor.getConcept().isEmpty(), Matchers.is(true));

        codeSystem.getConcept().add(new CodeSystem.CodeSystemConcept());

        IConceptDefinitionComponentAccessor conceptAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(conceptAccessor);

        assertThat(accessor.getConcept(), Matchers.hasSize(1));
    }

    // ------------------------------------------------------------------
    // equals / hashCode contract (Lombok generated with callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        CodeSystemAccessorR5 accessor = createAccessor(createCodeSystem());

        assertEquals(accessor, accessor);
        assertThat(accessor.hashCode(), Matchers.notNullValue());
    }

    @Test
    public void testEqualsIsNullSafe() {
        CodeSystemAccessorR5 accessor = createAccessor(createCodeSystem());

        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
    }

    // ------------------------------------------------------------------
    // separate instances wrap their own code systems
    // ------------------------------------------------------------------

    @Test
    public void testTwoAccessorsWrapDifferentCodeSystemsIndependently() {
        CodeSystem firstCodeSystem = createCodeSystem();
        firstCodeSystem.setName("First");
        CodeSystem secondCodeSystem = createCodeSystem();
        secondCodeSystem.setName("Second");

        CodeSystemAccessorR5 firstAccessor = createAccessor(firstCodeSystem);
        CodeSystemAccessorR5 secondAccessor = createAccessor(secondCodeSystem);

        assertThat(firstAccessor.getName(), Matchers.equalTo(Optional.of("First")));
        assertThat(secondAccessor.getName(), Matchers.equalTo(Optional.of("Second")));

        assertThat(firstAccessor.getUrl(), Matchers.equalTo(
                Optional.of("http://example.org/fhir/CodeSystem/my-code-system")));
        assertThat(secondAccessor.getUrl(), Matchers.equalTo(
                Optional.of("http://example.org/fhir/CodeSystem/my-code-system")));
    }

    @Test
    public void testInterfaceMethodsAreUsableThroughInterfaceType() {
        CodeSystem codeSystem = createCodeSystem();
        codeSystem.getConcept().add(new CodeSystem.CodeSystemConcept());
        ICodeSystemAccessor accessor = createAccessor(codeSystem);

        IConceptDefinitionComponentAccessor conceptAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(conceptAccessor);

        assertThat(accessor.getName().isPresent(), Matchers.is(true));
        assertThat(accessor.getUrl().isPresent(), Matchers.is(true));
        assertThat(accessor.getDescription().isPresent(), Matchers.is(true));
        assertThat(accessor.getConcept(), Matchers.hasSize(1));
        assertThat((IBackboneElementAccessor) accessor.getConcept().get(0),
                Matchers.notNullValue());
    }
}
