
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Before;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;

import org.mockito.Mockito;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR5}.
 */
public class StructureDefinitionDifferentialComponentAccessorR5Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    private static StructureDefinitionDifferentialComponent component() {
        return new StructureDefinitionDifferentialComponent();
    }

    private static ElementDefinition element(final String path) {
        final ElementDefinition element = new ElementDefinition();
        element.setPath(path);
        return element;
    }

    @Test
    public void testConstructor() {
        final StructureDefinitionDifferentialComponent differentialComponent = component();

        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differentialComponent);

        assertNotNull(accessor);
        assertTrue("must be an IStructureDefinitionDifferentialComponentAccessor",
                accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue("must be an IBackboneElementAccessor", accessor instanceof IBackboneElementAccessor);
        assertTrue("must be an IElementAccessor", accessor instanceof IElementAccessor);
        assertTrue("must be an IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("must be a BackboneElementAccessorR5", accessor instanceof BackboneElementAccessorR5);
    }

    @Test
    public void testConstructorWithoutCache() {
        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(null, component());

        assertNotNull(accessor);
        assertTrue(accessor.getElement().isEmpty());
    }

    @Test
    public void testGetElementWithoutElements() {
        final StructureDefinitionDifferentialComponent differentialComponent = component();
        assertTrue("the component must not report any element",
                !differentialComponent.hasElement());

        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differentialComponent);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertThat(elements, is(empty()));
        assertThat(elements, hasSize(0));
        // no lookup must be performed in the cache if there is no element at all
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetElementWithoutElementsIsImmutable() {
        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, component());

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        elements.add(Mockito.mock(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementWithSingleElement() {
        final StructureDefinitionDifferentialComponent differentialComponent = component();
        final ElementDefinition elementDefinition = element("ElementDefinition.id");
        differentialComponent.addElement(elementDefinition);

        final IElementDefinitionAccessor expected = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(elementDefinition),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(expected);

        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differentialComponent);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, hasSize(1));
        assertThat(elements, contains(sameInstance(expected)));
        assertThat(elements.get(0), is(sameInstance(expected)));
        Mockito.verify(cache).getAccessor(Mockito.same(elementDefinition),
                Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementWithMultipleElementsKeepsOrder() {
        final StructureDefinitionDifferentialComponent differentialComponent = component();
        final ElementDefinition first = element("ElementDefinition.id");
        final ElementDefinition second = element("ElementDefinition.value");
        final ElementDefinition third = element("ElementDefinition.type");
        differentialComponent.addElement(first);
        differentialComponent.addElement(second);
        differentialComponent.addElement(third);

        final IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor thirdAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(third),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(thirdAccessor);

        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differentialComponent);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, hasSize(3));
        assertThat(elements, contains(sameInstance(firstAccessor), sameInstance(secondAccessor),
                sameInstance(thirdAccessor)));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetElementWithElementsIsImmutable() {
        final StructureDefinitionDifferentialComponent differentialComponent = component();
        final ElementDefinition elementDefinition = element("ElementDefinition.id");
        differentialComponent.addElement(elementDefinition);
        Mockito.when(cache.getAccessor(Mockito.same(elementDefinition),
                Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(Mockito.mock(IElementDefinitionAccessor.class));

        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differentialComponent);

        accessor.getElement().add(Mockito.mock(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementReflectsElementsAddedAfterCreation() {
        final StructureDefinitionDifferentialComponent differentialComponent = component();
        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differentialComponent);

        assertThat(accessor.getElement(), is(empty()));

        final ElementDefinition elementDefinition = element("ElementDefinition.min");
        differentialComponent.addElement(elementDefinition);
        final IElementDefinitionAccessor expected = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(elementDefinition),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(expected);

        assertThat(accessor.getElement(), hasSize(1));
        assertThat(accessor.getElement(), contains(sameInstance(expected)));
    }

    @Test
    public void testGetElementQueriesCacheOnEachInvocation() {
        final StructureDefinitionDifferentialComponent differentialComponent = component();
        final ElementDefinition elementDefinition = element("ElementDefinition.max");
        differentialComponent.addElement(elementDefinition);

        final IElementDefinitionAccessor expected = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(elementDefinition),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(expected);

        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differentialComponent);

        final ImmutableList<IElementDefinitionAccessor> first = accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = accessor.getElement();

        assertThat(first, is(not(nullValue())));
        assertThat(second, is(not(nullValue())));
        assertThat(first, contains(sameInstance(expected)));
        assertThat(second, contains(sameInstance(expected)));
        assertThat(first, is(not(sameInstance(second))));
        assertNotSame(first, second);
        Mockito.verify(cache, Mockito.times(2)).getAccessor(Mockito.same(elementDefinition),
                Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementWithNullCacheAccessor() {
        final StructureDefinitionDifferentialComponent differentialComponent = component();
        final ElementDefinition elementDefinition = element("ElementDefinition.short");
        differentialComponent.addElement(elementDefinition);
        Mockito.when(cache.getAccessor(Mockito.same(elementDefinition),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(null);

        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differentialComponent);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, hasSize(1));
        assertThat(elements.get(0), is(nullValue()));
    }

    @Test
    public void testEqualsAndHashCode() {
        final StructureDefinitionDifferentialComponent differentialComponent = component();
        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differentialComponent);

        assertEquals(accessor, accessor);
        org.junit.Assert.assertNotEquals(accessor, null);
        org.junit.Assert.assertNotEquals(accessor, new Object());
        assertNotNull(Integer.valueOf(accessor.hashCode()));
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testToString() {
        final StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, component());

        assertThat(accessor.toString(), is(notNullValue()));
    }
}

