package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link CodeSystemAccessorR4B}.
 *
 * <p>Real HAPI R4B model objects are constructed through their public constructors /
 * factory methods. Only the collaborator {@link IAccessorCache} is stubbed, since no
 * production implementation of it is part of the API under test.</p>
 */
public class CodeSystemAccessorR4BTest {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    private CodeSystemAccessorR4B newAccessor(CodeSystem codeSystem) {
        return new CodeSystemAccessorR4B(cache, codeSystem);
    }

    // --------------------------------------------------------------------------------
    // Constructor / wiring
    // --------------------------------------------------------------------------------

    @Test
    public void testConstructorWrapsTheGivenCodeSystem() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("cs-1");

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        assertNotNull(accessor);
        assertTrue("accessor must implement ICodeSystemAccessor", accessor instanceof ICodeSystemAccessor);
        assertTrue("accessor must implement IDomainResourceAccessor", accessor instanceof IDomainResourceAccessor);
        assertTrue("accessor must implement IResourceAccessor", accessor instanceof IResourceAccessor);
        assertTrue("accessor must implement IBaseAccessor", accessor instanceof IBaseAccessor);
    }

    @Test
    public void testConstructorExposesInheritedIdOfWrappedResource() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("http://example.org/CodeSystem/test");

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        assertThat(accessor.getId(), Matchers.is(Optional.of("http://example.org/CodeSystem/test")));
    }

    // --------------------------------------------------------------------------------
    // getName()
    // --------------------------------------------------------------------------------

    @Test
    public void testGetNameReturnsValueWhenNameIsSet() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LocalTestCodeSystem");

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        assertTrue(accessor.getName().isPresent());
        assertThat(accessor.getName(), Matchers.is(Optional.of("LocalTestCodeSystem")));
    }

    @Test
    public void testGetNameReturnsEmptyOptionalWhenNameIsNotSet() {
        CodeSystemAccessorR4B accessor = newAccessor(new CodeSystem());

        Optional<String> name = accessor.getName();

        assertNotNull("getName() must never return null", name);
        assertFalse(name.isPresent());
        assertEquals(Optional.empty(), name);
    }

    // --------------------------------------------------------------------------------
    // getUrl()
    // --------------------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsValueWhenUrlIsSet() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.org/CodeSystem/local-test");

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        assertThat(accessor.getUrl(), Matchers.is(Optional.of("http://example.org/CodeSystem/local-test")));
    }

    @Test
    public void testGetUrlReturnsEmptyOptionalWhenUrlIsNotSet() {
        CodeSystemAccessorR4B accessor = newAccessor(new CodeSystem());

        assertFalse(accessor.getUrl().isPresent());
        assertEquals(Optional.empty(), accessor.getUrl());
    }

    // --------------------------------------------------------------------------------
    // getDescription()
    // --------------------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsValueWhenDescriptionIsSet() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("A code system used for unit testing.");

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        assertThat(accessor.getDescription(), Matchers.is(Optional.of("A code system used for unit testing.")));
    }

    @Test
    public void testGetDescriptionReturnsEmptyOptionalWhenDescriptionIsNotSet() {
        CodeSystemAccessorR4B accessor = newAccessor(new CodeSystem());

        assertFalse(accessor.getDescription().isPresent());
        assertEquals(Optional.empty(), accessor.getDescription());
    }

    // --------------------------------------------------------------------------------
    // getConcept()
    // --------------------------------------------------------------------------------

    @Test
    public void testGetConceptReturnsEmptyListWhenNoConceptsExist() {
        CodeSystemAccessorR4B accessor = newAccessor(new CodeSystem());

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull("getConcept() must never return null", concepts);
        assertTrue(concepts.isEmpty());
        assertEquals(0, concepts.size());
    }

    @Test
    public void testGetConceptMapsEveryComponentThroughTheCacheInOrder() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystem.ConceptDefinitionComponent first = codeSystem.addConcept();
        first.setCode("code-a");
        CodeSystem.ConceptDefinitionComponent second = codeSystem.addConcept();
        second.setCode("code-b");

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(first, IConceptDefinitionComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IConceptDefinitionComponentAccessor.class)).thenReturn(secondAccessor);

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertEquals(2, concepts.size());
        assertSame("first component must map to its own accessor", firstAccessor, concepts.get(0));
        assertSame("second component must map to its own accessor", secondAccessor, concepts.get(1));
    }

    @Test
    public void testGetConceptAsksTheCacheExactlyOncePerConcept() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept();
        codeSystem.addConcept();
        codeSystem.addConcept();

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        assertEquals(3, accessor.getConcept().size());
        Mockito.verify(cache, Mockito.times(3))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testGetConceptReturnsImmutableList() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept();

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        try {
            concepts.add(Mockito.mock(IConceptDefinitionComponentAccessor.class));
            fail("Expected the returned concept list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList rejects mutation
        }
    }

    @Test
    public void testGetConceptThrowsNullPointerExceptionWhenCacheReturnsNull() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept();

        // the mock cache returns null by default -> ImmutableList.toImmutableList() rejects nulls
        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        try {
            accessor.getConcept();
            fail("Expected NullPointerException when the cache cannot provide an accessor");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // --------------------------------------------------------------------------------
    // equals / hashCode (generated by @EqualsAndHashCode(callSuper = true))
    // --------------------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeForAccessorsWrappingTheSameCodeSystem() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("shared");

        CodeSystemAccessorR4B first = newAccessor(codeSystem);
        CodeSystemAccessorR4B second = newAccessor(codeSystem);

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testNotEqualToAccessorWrappingADifferentCodeSystem() {
        CodeSystem a = new CodeSystem();
        a.setName("system-a");
        CodeSystem b = new CodeSystem();
        b.setName("system-b");

        CodeSystemAccessorR4B accessorA = newAccessor(a);
        CodeSystemAccessorR4B accessorB = newAccessor(b);

        assertNotEquals(accessorA, accessorB);
        assertNotEquals(accessorB, accessorA);
    }

    @Test
    public void testNotEqualToNullOrForeignObject() {
        CodeSystemAccessorR4B accessor = newAccessor(new CodeSystem());

        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals("http://example.org/CodeSystem/test"));
    }

    // --------------------------------------------------------------------------------
    // Cross-cutting edge cases
    // --------------------------------------------------------------------------------

    @Test
    public void testEmptyStringValuesAreReportedAsPresent() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("");
        codeSystem.setUrl("");
        codeSystem.setDescription("");

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        assertTrue(accessor.getName().isPresent());
        assertEquals("", accessor.getName().get());
        assertTrue(accessor.getUrl().isPresent());
        assertEquals("", accessor.getUrl().get());
        assertTrue(accessor.getDescription().isPresent());
        assertEquals("", accessor.getDescription().get());
    }

    @Test
    public void testGettersDoNotModifyTheWrappedModel() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();
        accessor.getConcept();

        assertFalse(codeSystem.hasName());
        assertFalse(codeSystem.hasUrl());
        assertFalse(codeSystem.hasDescription());
        assertTrue(codeSystem.getConcept().isEmpty());
    }

    @Test
    public void testAccessorsReflectChangesMadeToTheWrappedModel() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        assertFalse(accessor.getName().isPresent());
        assertEquals(0, accessor.getConcept().size());

        codeSystem.setName("added later");
        codeSystem.setUrl("http://example.org/CodeSystem/later");
        codeSystem.setDescription("added later");

        assertThat(accessor.getName(), Matchers.is(Optional.of("added later")));
        assertThat(accessor.getUrl(), Matchers.is(Optional.of("http://example.org/CodeSystem/later")));
        assertThat(accessor.getDescription(), Matchers.is(Optional.of("added later")));

        codeSystem.addConcept();
        IConceptDefinitionComponentAccessor componentAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(componentAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertEquals(1, concepts.size());
        assertSame(componentAccessor, concepts.get(0));
    }

    @Test
    public void testRepeatedCallsReturnStableResults() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("stable");
        codeSystem.setUrl("http://example.org/CodeSystem/stable");
        codeSystem.setDescription("stable description");

        CodeSystemAccessorR4B accessor = newAccessor(codeSystem);

        assertEquals(accessor.getName(), accessor.getName());
        assertEquals(accessor.getUrl(), accessor.getUrl());
        assertEquals(accessor.getDescription(), accessor.getDescription());
        assertEquals(accessor.getConcept(), accessor.getConcept());
    }
}
