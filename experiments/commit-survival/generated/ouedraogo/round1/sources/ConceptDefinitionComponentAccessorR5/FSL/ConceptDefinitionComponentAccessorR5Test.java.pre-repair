package de.fhlintstone.accessors.model;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptDefinitionComponentAccessorR5}.
 */
public class ConceptDefinitionComponentAccessorR5Test {

    private static ConceptDefinitionComponentAccessorR5 newAccessor(final ConceptDefinitionComponent concept) {
        return new ConceptDefinitionComponentAccessorR5(Mockito.mock(IAccessorCache.class), concept);
    }

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(Mockito.mock(IAccessorCache.class), concept);

        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptDefinitionComponentAccessorR5);
        assertTrue("must implement the R5 concept definition accessor",
                accessor instanceof IConceptDefinitionComponentAccessor);
        assertTrue("must be a backbone element accessor", accessor instanceof IBackboneElementAccessor);
        assertTrue("must be an element accessor", accessor instanceof IElementAccessor);
        assertTrue("must be a base accessor", accessor instanceof IBaseAccessor);
        assertTrue("must be backed by the R5 backbone element accessor",
                accessor instanceof BackboneElementAccessorR5);
    }

    @Test
    public void testGetDisplayWithValue() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Some display");

        final ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept);

        final Optional<String> display = accessor.getDisplay();
        assertTrue(display.isPresent());
        assertEquals("Some display", display.get());
    }

    @Test
    public void testGetDisplayWithEmptyDisplay() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        final ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept);

        assertFalse(concept.hasDisplay());
        assertEquals(Optional.empty(), accessor.getDisplay());
        assertFalse(accessor.getDisplay().isPresent());
    }

    @Test
    public void testGetDisplayDelegatesToWrappedConcept() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept);

        assertEquals(Optional.empty(), accessor.getDisplay());

        concept.setDisplay("later display");

        assertEquals(Optional.of("later display"), accessor.getDisplay());

        concept.setDisplay(null);

        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void testGetCodeWithValue() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("some-code");

        final ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept);

        final Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals("some-code", code.get());
    }

    @Test
    public void testGetCodeWithEmptyCode() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("only a display, no code");

        final ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept);

        assertFalse(concept.hasCode());
        assertEquals(Optional.empty(), accessor.getCode());
    }

    @Test
    public void testGetCodeDelegatesToWrappedConcept() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept);

        assertEquals(Optional.empty(), accessor.getCode());

        concept.setCode("code-1");
        assertEquals(Optional.of("code-1"), accessor.getCode());
    }

    @Test
    public void testGetPropertyIsEmptyByDefault() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        final ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept);

        final ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();
        assertNotNull(properties);
        assertThat(properties, is(empty()));
    }

    @Test
    public void testGetPropertyMapsAllComponentsInOrder() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final ConceptPropertyComponent property1 = new ConceptPropertyComponent().setCode("uri-1");
        final ConceptPropertyComponent property2 = new ConceptPropertyComponent().setCode("uri-2");
        concept.addProperty(property1);
        concept.addProperty(property2);

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IConceptPropertyComponentAccessor accessor1 = Mockito.mock(IConceptPropertyComponentAccessor.class);
        final IConceptPropertyComponentAccessor accessor2 = Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(accessor1);
        Mockito.when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(accessor2);

        final ConceptDefinitionComponentAccessorR5 subject =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        final ImmutableList<IConceptPropertyComponentAccessor> result = subject.getProperty();

        assertThat(result, contains(sameInstance(accessor1), sameInstance(accessor2)));
        assertEquals(2, result.size());
        Mockito.verify(cache).getAccessor(property1, IConceptPropertyComponentAccessor.class);
        Mockito.verify(cache).getAccessor(property2, IConceptPropertyComponentAccessor.class);
    }

    @Test
    public void testGetPropertyResultIsImmutable() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.addProperty(new ConceptPropertyComponent().setCode("uri"));

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ConceptPropertyComponent.class),
                Mockito.eq(IConceptPropertyComponentAccessor.class))).thenReturn(propertyAccessor);

        final ConceptDefinitionComponentAccessorR5 subject = new ConceptDefinitionComponentAccessorR5(cache, concept);

        final ImmutableList<IConceptPropertyComponentAccessor> result = subject.getProperty();
        assertThat(result, is(instanceOf(ImmutableList.class)));

        try {
            result.add(propertyAccessor);
            fail("the returned property list must be unmodifiable");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetPropertyReturnsFreshLists() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.addProperty(new ConceptPropertyComponent().setCode("uri"));

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ConceptPropertyComponent.class),
                Mockito.eq(IConceptPropertyComponentAccessor.class))).thenReturn(propertyAccessor);

        final ConceptDefinitionComponentAccessorR5 subject = new ConceptDefinitionComponentAccessorR5(cache, concept);

        final ImmutableList<IConceptPropertyComponentAccessor> first = subject.getProperty();
        final ImmutableList<IConceptPropertyComponentAccessor> second = subject.getProperty();

        assertEquals(first, second);
        assertThat(first, not(empty()));
    }

    @Test
    public void testGetChildConceptIsEmptyByDefault() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        final ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertNotNull(children);
        assertThat(children, is(empty()));
    }

    @Test
    public void testGetChildConceptMapsAllComponentsInOrder() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponent child1 = new ConceptDefinitionComponent().setCode("child-1");
        final ConceptDefinitionComponent child2 = new ConceptDefinitionComponent().setCode("child-2");
        concept.addConcept(child1);
        concept.addConcept(child2);

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IConceptDefinitionComponentAccessor childAccessor1 =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor childAccessor2 =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(child1, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor1);
        Mockito.when(cache.getAccessor(child2, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor2);

        final ConceptDefinitionComponentAccessorR5 subject =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = subject.getChildConcept();

        assertThat(result, contains(sameInstance(childAccessor1), sameInstance(childAccessor2)));
        assertEquals(2, result.size());
        Mockito.verify(cache).getAccessor(child1, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(child2, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void testGetChildConceptResultIsImmutable() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.addConcept(new ConceptDefinitionComponent().setCode("child"));

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ConceptDefinitionComponent.class),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(childAccessor);

        final ConceptDefinitionComponentAccessorR5 subject = new ConceptDefinitionComponentAccessorR5(cache, concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = subject.getChildConcept();
        assertThat(result, is(instanceOf(ImmutableList.class)));

        try {
            result.add(childAccessor);
            fail("the returned child concept list must be unmodifiable");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testNestedConceptsAreWrappedIndependently() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("parent");
        concept.setDisplay("Parent");

        final ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("child");
        child.setDisplay("Child");
        child.addProperty(new ConceptPropertyComponent().setCode("child-uri"));
        concept.addConcept(child);

        final ConceptDefinitionComponentAccessorR5 subject = newAccessor(concept);

        assertEquals(Optional.of("parent"), subject.getCode());
        assertEquals(Optional.of("Parent"), subject.getDisplay());
        assertThat(subject.getChildConcept(), is(empty()));
        assertThat(subject.getProperty(), is(empty()));

        // the wrapped concept is the very same instance passed into the constructor
        assertEquals("parent", concept.getCode());
        assertEquals("Child", child.getDisplay());
    }
}
