package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;

/**
 * Unit tests for {@link ConceptDefinitionComponentAccessorR4B}.
 */
public class ConceptDefinitionComponentAccessorR4BTest {

    private static IAccessorCache newCache() {
        // No concrete cache implementation is exposed by the public API under test,
        // hence a collaborator double is used here (the class under test itself is
        // instantiated with its real constructor).
        return mock(IAccessorCache.class);
    }

    private static ConceptDefinitionComponent concept(String code, String display) {
        final ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        if (code != null) {
            component.setCode(code);
        }
        if (display != null) {
            component.setDisplay(display);
        }
        return component;
    }

    @Test
    public void testImplementsInterface() {
        final ConceptDefinitionComponent component = concept("c", "d");
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        assertTrue(accessor instanceof IConceptDefinitionComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void testGetDisplayWithDisplay() {
        final ConceptDefinitionComponent component = concept("code-a", "Some display");
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        final Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals("Some display", display.get());
    }

    @Test
    public void testGetDisplayWithoutDisplay() {
        final ConceptDefinitionComponent component = concept("code-a", null);
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        final Optional<String> display = accessor.getDisplay();

        assertFalse(display.isPresent());
        assertThat(display, is(Optional.empty()));
    }

    @Test
    public void testGetDisplayEmptyStringIsStillPresent() {
        final ConceptDefinitionComponent component = concept(null, "");
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        final Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals("", display.get());
    }

    @Test
    public void testGetCodeWithCode() {
        final ConceptDefinitionComponent component = concept("http://example.com/code#x", "display-x");
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        final Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals("http://example.com/code#x", code.get());
    }

    @Test
    public void testGetCodeWithoutCode() {
        final ConceptDefinitionComponent component = concept(null, "display-y");
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        final Optional<String> code = accessor.getCode();

        assertFalse(code.isPresent());
        assertThat(code, is(nullValue()));
    }

    @Test
    public void testGetDisplayAndCodeOnEmptyComponent() {
        final ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        assertThat(accessor.getDisplay(), is(Optional.empty()));
        assertThat(accessor.getCode(), is(Optional.empty()));
        assertThat(accessor.getProperty(), is(empty()));
        assertThat(accessor.getChildConcept(), is(empty()));
    }

    @Test
    public void testGetPropertyIsEmptyIfNoProperties() {
        final ConceptDefinitionComponent component = concept("only-code", null);
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        final ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertThat(properties, is(empty()));
        assertThat(properties, hasSize(0));
    }

    @Test
    public void testGetPropertyMapsEveryPropertyToAnAccessor() {
        final IAccessorCache cache = newCache();

        final ConceptDefinitionComponent component = concept("parent", "parent display");

        final ConceptPropertyComponent property1 = new ConceptPropertyComponent();
        property1.setCode("property-1");
        property1.setValue(new StringType("value-1"));

        final ConceptPropertyComponent property2 = new ConceptPropertyComponent();
        property2.setCode("property-2");
        property2.setValue(new StringType("value-2"));

        component.addProperty(property1);
        component.addProperty(property2);

        final IConceptPropertyComponentAccessor accessor1 = mock(IConceptPropertyComponentAccessor.class);
        final IConceptPropertyComponentAccessor accessor2 = mock(IConceptPropertyComponentAccessor.class);

        when(cache.getAccessor(eq(property1), eq(IConceptPropertyComponentAccessor.class))).thenReturn(accessor1);
        when(cache.getAccessor(eq(property2), eq(IConceptPropertyComponentAccessor.class))).thenReturn(accessor2);

        final ConceptDefinitionComponentAccessorR4B subject =
                new ConceptDefinitionComponentAccessorR4B(cache, component);

        final ImmutableList<IConceptPropertyComponentAccessor> result = subject.getProperty();

        assertThat(result, hasSize(2));
        // order of the wrapped model list is preserved
        assertThat(result, contains(sameInstance(accessor1), sameInstance(accessor2)));
        assertThat(result, not(empty()));
    }

    @Test
    public void testGetPropertyReturnsImmutableList() {
        final IAccessorCache cache = newCache();

        final ConceptDefinitionComponent component = concept("immutable-check", null);
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("a-property");
        component.addProperty(property);

        final IConceptPropertyComponentAccessor propertyAccessor = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(eq(property), eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(propertyAccessor);

        final ConceptDefinitionComponentAccessorR4B subject =
                new ConceptDefinitionComponentAccessorR4B(cache, component);

        final ImmutableList<IConceptPropertyComponentAccessor> result = subject.getProperty();

        assertTrue(result instanceof ImmutableList);
        try {
            result.add(propertyAccessor);
            org.junit.Assert.fail("Expected the returned list to be immutable.");
        } catch (final UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetChildConceptIsEmptyIfNoChildren() {
        final ConceptDefinitionComponent component = concept("no-children", "no children display");
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        final ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertNotNull(children);
        assertThat(children, is(empty()));
    }

    @Test
    public void testGetChildConceptMapsEveryChildToAnAccessor() {
        final IAccessorCache cache = newCache();

        final ConceptDefinitionComponent parent = concept("parent-code", "parent display");

        final ConceptDefinitionComponent child1 = concept("child-1", "child 1 display");
        final ConceptDefinitionComponent child2 = concept("child-2", null);

        parent.addConcept(child1);
        parent.addConcept(child2);

        final IConceptDefinitionComponentAccessor childAccessor1 = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor childAccessor2 = mock(IConceptDefinitionComponentAccessor.class);

        when(cache.getAccessor(eq(child1), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(childAccessor1);
        when(cache.getAccessor(eq(child2), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(childAccessor2);

        final ConceptDefinitionComponentAccessorR4B subject =
                new ConceptDefinitionComponentAccessorR4B(cache, parent);

        final ImmutableList<IConceptDefinitionComponentAccessor> children = subject.getChildConcept();

        assertThat(children, hasSize(2));
        assertThat(children, contains(sameInstance(childAccessor1), sameInstance(childAccessor2)));

        // no lookup happened for the wrapped component itself
        verify(cache, never()).getAccessor(eq(parent), eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testNestedAccessorsAreIndependent() {
        final IAccessorCache cache = newCache();

        final ConceptDefinitionComponent root = concept("root", "root display");
        final ConceptDefinitionComponent leaf = concept("leaf", "leaf display");
        root.addConcept(leaf);

        final IConceptDefinitionComponentAccessor leafAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(cache.getAccessor(eq(leaf), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(leafAccessor);

        final ConceptDefinitionComponentAccessorR4B rootAccessor =
                new ConceptDefinitionComponentAccessorR4B(cache, root);

        assertEquals(Optional.of("root display"), rootAccessor.getDisplay());
        assertEquals(Optional.of("root"), rootAccessor.getCode());
        assertThat(rootAccessor.getChildConcept(), hasSize(1));
        assertThat(rootAccessor.getChildConcept().get(0), is(sameInstance((IConceptDefinitionComponentAccessor) leafAccessor)));
    }

    @Test
    public void testRepeatedCallsReturnConsistentResults() {
        final ConceptDefinitionComponent component = concept("stable", "stable display");
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        assertEquals(Optional.of("stable"), accessor.getDisplay());
        assertEquals(Optional.of("stable"), accessor.getDisplay());
        assertEquals(Optional.of("stable"), accessor.getCode());
        assertEquals(Optional.of("stable"), accessor.getCode());
        assertThat(accessor.getProperty(), is(empty()));
        assertThat(accessor.getProperty(), is(empty()));
    }

    @Test
    public void testHashCodeAndEqualityContract() {
        final ConceptDefinitionComponent component = concept("eq-code", "eq-display");
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not an accessor");
        assertFalse(accessor.equals(new Object()));
    }

    @Test
    public void testWrappedModelIsNotModifiedByAccessors() {
        final ConceptDefinitionComponent component = concept("keep-me", "keep this display");
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("kept-property");
        component.addProperty(property);
        final ConceptDefinitionComponent child = concept("kept-child", null);
        component.addConcept(child);

        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(newCache(), component);

        accessor.getDisplay();
        accessor.getCode();
        accessor.getProperty();
        accessor.getChildConcept();

        assertEquals("keep-me", component.getCode());
        assertEquals("keep this display", component.getDisplay());
        assertThat(component.getProperty(), hasSize(1));
        assertThat(component.getConcept(), hasSize(1));
        assertTrue(component.hasDisplay());
        assertTrue(component.hasCode());
        Mockito.verifyNoInteractions(Mockito.mock(IAccessorCache.class));
    }
}
