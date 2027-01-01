package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;

/**
 * Tests for {@link ConceptDefinitionComponentAccessorR5}.
 */
public class ConceptDefinitionComponentAccessorR5Test {

    private static final String CODE = "active";
    private static final String DISPLAY = "Active";

    private IAccessorCache cache;
    private CodeSystem.ConceptDefinitionComponent concept;
    private ConceptDefinitionComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        // IAccessorCache is a registry/factory interface without a public implementation,
        // so it is the only stubbed collaborator. All models are real HAPI objects.
        cache = mock(IAccessorCache.class);
        concept = new CodeSystem.ConceptDefinitionComponent();
        accessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayReturnsValueWhenSet() {
        concept.setDisplay(DISPLAY);

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals(DISPLAY, display.get());
    }

    @Test
    public void testGetDisplayIsEmptyWhenNotSet() {
        Optional<String> display = accessor.getDisplay();

        assertNotNull(display);
        assertThat(display, is(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueWhenSet() {
        concept.setCode(CODE);

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
    }

    @Test
    public void testGetCodeIsEmptyWhenNotSet() {
        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertThat(code, is(Optional.empty()));
    }

    /**
     * Display and code must not influence each other (typical partial data set).
     */
    @Test
    public void testDisplayAndCodeAreIndependent() {
        concept.setDisplay(DISPLAY);
        assertThat(accessor.getCode(), is(Optional.empty()));

        CodeSystem.ConceptDefinitionComponent codedOnly = new CodeSystem.ConceptDefinitionComponent();
        codedOnly.setCode(CODE);
        ConceptDefinitionComponentAccessorR5 codedAccessor =
                new ConceptDefinitionComponentAccessorR5(cache, codedOnly);

        assertThat(codedAccessor.getDisplay(), is(Optional.empty()));
        assertThat(codedAccessor.getCode().orElse(null), is(CODE));
    }

    /**
     * The wrapper delegates to the wrapped model, therefore later mutations are visible.
     */
    @Test
    public void testAccessorsReflectLiveChangesOfWrappedConcept() {
        assertThat(accessor.getDisplay(), is(Optional.empty()));
        assertThat(accessor.getCode(), is(Optional.empty()));

        concept.setDisplay(DISPLAY);
        concept.setCode(CODE);

        assertThat(accessor.getDisplay().orElse(null), is(DISPLAY));
        assertThat(accessor.getCode().orElse(null), is(CODE));
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testPropertyIsEmptyByDefault() {
        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertThat(properties, is(empty()));
    }

    @Test
    public void testGetPropertyMapsEveryComponentThroughTheCacheInOrder() {
        CodeSystem.ConceptPropertyComponent first = new CodeSystem.ConceptPropertyComponent();
        first.setCode("status");
        CodeSystem.ConceptPropertyComponent second = new CodeSystem.ConceptPropertyComponent();
        second.setCode("version");
        concept.addProperty(first);
        concept.addProperty(second);

        IConceptPropertyComponentAccessor firstAccessor = mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondAccessor = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(eq(first), eq(IConceptPropertyComponentAccessor.class))).thenReturn(firstAccessor);
        when(cache.getAccessor(eq(second), eq(IConceptPropertyComponentAccessor.class))).thenReturn(secondAccessor);

        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        assertThat(result, contains(sameInstance(firstAccessor), sameInstance(secondAccessor)));
        verify(cache).getAccessor(eq(first), eq(IConceptPropertyComponentAccessor.class));
        verify(cache).getAccessor(eq(second), eq(IConceptPropertyComponentAccessor.class));
        verify(cache, never()).getAccessor(any(Object.class));
    }

    @Test
    public void testGetPropertyResultIsImmutable() {
        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        try {
            properties.add(mock(IConceptPropertyComponentAccessor.class));
            fail("expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetPropertyIsIdempotentAndAlwaysDelegatesToTheCache() {
        CodeSystem.ConceptPropertyComponent property = new CodeSystem.ConceptPropertyComponent();
        property.setCode("status");
        concept.addProperty(property);

        IConceptPropertyComponentAccessor propertyAccessor = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(eq(property), eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(propertyAccessor);

        ImmutableList<IConceptPropertyComponentAccessor> firstCall = accessor.getProperty();
        ImmutableList<IConceptPropertyComponentAccessor> secondCall = accessor.getProperty();

        assertThat(firstCall, is(not(nullValue())));
        assertThat(secondCall, is(equalToList(firstCall)));
        verify(cache, times(2)).getAccessor(eq(property), eq(IConceptPropertyComponentAccessor.class));
    }

    // ------------------------------------------------------------------
    // getChildConcept()
    // ------------------------------------------------------------------

    @Test
    public void testChildConceptIsEmptyByDefault() {
        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertNotNull(children);
        assertThat(children, is(empty()));
    }

    @Test
    public void testGetChildConceptMapsNestedConceptsThroughTheCache() {
        CodeSystem.ConceptDefinitionComponent childA = new CodeSystem.ConceptDefinitionComponent();
        childA.setCode("child-a");
        CodeSystem.ConceptDefinitionComponent childB = new CodeSystem.ConceptDefinitionComponent();
        childB.setCode("child-b");
        concept.addConcept(childA);
        concept.addConcept(childB);

        IConceptDefinitionComponentAccessor childAAccessor = mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor childBAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(cache.getAccessor(eq(childA), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(childAAccessor);
        when(cache.getAccessor(eq(childB), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(childBAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();

        assertThat(result, contains(sameInstance(childAAccessor), sameInstance(childBAccessor)));
        verify(cache).getAccessor(eq(childA), eq(IConceptDefinitionComponentAccessor.class));
        verify(cache).getAccessor(eq(childB), eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testGetChildConceptSupportsDeepNesting() {
        CodeSystem.ConceptDefinitionComponent leaf = new CodeSystem.ConceptDefinitionComponent();
        leaf.setCode("leaf");
        CodeSystem.ConceptDefinitionComponent middle = new CodeSystem.ConceptDefinitionComponent();
        middle.setCode("middle");
        middle.addConcept(leaf);
        concept.addConcept(middle);

        IConceptDefinitionComponentAccessor middleAccessor = mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor leafAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(cache.getAccessor(eq(middle), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(middleAccessor);
        when(cache.getAccessor(eq(leaf), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(leafAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertThat(children, contains(sameInstance(middleAccessor)));
        assertThat(middleAccessor.getChildConcept(), contains(sameInstance(leafAccessor)));
    }

    @Test
    public void testGetChildConceptResultIsImmutable() {
        CodeSystem.ConceptDefinitionComponent child = new CodeSystem.ConceptDefinitionComponent();
        child.setCode("child");
        concept.addConcept(child);
        when(cache.getAccessor(eq(child), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(mock(IConceptDefinitionComponentAccessor.class));

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        try {
            children.add(mock(IConceptDefinitionComponentAccessor.class));
            fail("expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // Cross cutting: interface contract, no eager work, equality
    // ------------------------------------------------------------------

    @Test
    public void testEmptyConceptExposesAllDefaultsThroughTheInterface() {
        IConceptDefinitionComponentAccessor view = accessor;

        assertTrue(view instanceof ConceptDefinitionComponentAccessorR5);
        assertThat(view.getDisplay(), is(Optional.empty()));
        assertThat(view.getCode(), is(Optional.empty()));
        assertThat(view.getProperty(), is(empty()));
        assertThat(view.getChildConcept(), is(empty()));
        verifyNoInteractions(cache);
    }

    @Test
    public void testEqualityIsReflexiveForIdenticalArguments() {
        ConceptDefinitionComponentAccessorR5 same = new ConceptDefinitionComponentAccessorR5(cache, concept);

        assertEquals(accessor, accessor);
        assertEquals(accessor, same);
        assertEquals(accessor.hashCode(), same.hashCode());
    }

    private static <T> org.hamcrest.Matcher<Iterable<? extends T>> equalToList(Iterable<? extends T> expected) {
        return org.hamcrest.Matchers.equalTo(com.google.common.collect.ImmutableList.copyOf(expected));
    }
}
