package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR5}.
 */
public class StructureDefinitionSnapshotComponentAccessorR5Test {

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    @Test
    public void testConstructorCreatesWrapper() {
        final IAccessorCache cache = newCache();
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        final StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);

        assertNotNull(accessor);
        assertThat(accessor, instanceOf(BackboneElementAccessorR5.class));
        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testGetElementWithoutElements() {
        final IAccessorCache cache = newCache();
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        assertFalse(component.hasElement());

        final StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
        // no lookups into the cache may happen if there are no elements
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementMapsEveryElementThroughTheCache() {
        final IAccessorCache cache = newCache();

        final ElementDefinition element1 = new ElementDefinition();
        element1.setId("Patient.name");
        final ElementDefinition element2 = new ElementDefinition();
        element2.setId("Patient.name.given");

        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.addElement(element1);
        component.addElement(element2);
        assertTrue(component.hasElement());

        final IElementDefinitionAccessor accessor1 = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accessor2 = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.same((Object) element1),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(accessor1);
        Mockito.when(cache.getAccessor(Mockito.same((Object) element2),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(accessor2);

        final StructureDefinitionSnapshotComponentAccessorR5 wrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = wrapper.getElement();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(accessor1, result.get(0));
        assertSame(accessor2, result.get(1));
        assertThat(result, contains(accessor1, accessor2));
        assertThat(result, everyItem(notNullValue()));

        Mockito.verify(cache).getAccessor(Mockito.same((Object) element1),
                Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same((Object) element2),
                Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));

        // the wrapped model must not be modified
        assertEquals(2, component.getElement().size());
        assertSame(element1, component.getElement().get(0));
        assertSame(element2, component.getElement().get(1));
    }

    @Test
    public void testGetElementCreatesNewAccessorsOnEachCall() {
        final IAccessorCache cache = newCache();
        Mockito.when(cache.<IElementDefinitionAccessor>getAccessor(Mockito.any(),
                Mockito.eq(IElementDefinitionAccessor.class)))
                .thenAnswer(invocation -> Mockito.mock(IElementDefinitionAccessor.class));

        final ElementDefinition element = new ElementDefinition();
        element.setId("Observation.value");
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.addElement(element);

        final StructureDefinitionSnapshotComponentAccessorR5 wrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);

        final ImmutableList<IElementDefinitionAccessor> first = wrapper.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = wrapper.getElement();

        assertEquals(1, first.size());
        assertEquals(1, second.size());
        assertNotNull(first.get(0));
        assertNotNull(second.get(0));
        // the cache hands out fresh accessors, therefore the lists hold different instances
        assertNotSame(first.get(0), second.get(0));
        assertThat(first, not(sameInstance(second)));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementHandlesManyElementsInOrder() {
        final IAccessorCache cache = newCache();
        Mockito.when(cache.<IElementDefinitionAccessor>getAccessor(Mockito.any(),
                Mockito.eq(IElementDefinitionAccessor.class)))
                .thenAnswer(invocation -> Mockito.mock(IElementDefinitionAccessor.class));

        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        for (int i = 0; i < 5; i++) {
            final ElementDefinition element = new ElementDefinition();
            element.setId("Element.id." + i);
            component.addElement(element);
        }

        final StructureDefinitionSnapshotComponentAccessorR5 wrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = wrapper.getElement();

        assertEquals(5, result.size());
        assertThat(result, everyItem(notNullValue()));
        assertEquals(5, component.getElement().size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetElementReturnsImmutableList() {
        final IAccessorCache cache = newCache();
        Mockito.when(cache.<IElementDefinitionAccessor>getAccessor(Mockito.any(),
                Mockito.eq(IElementDefinitionAccessor.class)))
                .thenAnswer(invocation -> Mockito.mock(IElementDefinitionAccessor.class));

        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.addElement(new ElementDefinition());

        final StructureDefinitionSnapshotComponentAccessorR5 wrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = wrapper.getElement();
        result.add(Mockito.mock(IElementDefinitionAccessor.class));
    }

    @Test
    public void testEmptyResultIsEmptyImmutableList() {
        final IAccessorCache cache = newCache();
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        final StructureDefinitionSnapshotComponentAccessorR5 wrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = wrapper.getElement();
        assertEquals(ImmutableList.of(), result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testEqualsAndHashCode() {
        final IAccessorCache cache = newCache();

        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.setId("snapshot-component");

        final StructureDefinitionSnapshotComponent otherComponent = new StructureDefinitionSnapshotComponent();
        otherComponent.setId("other-snapshot-component");
        otherComponent.addElement(new ElementDefinition());

        final StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);
        final StructureDefinitionSnapshotComponentAccessorR5 sameWrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);
        final StructureDefinitionSnapshotComponentAccessorR5 differentWrapper =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, otherComponent);

        assertEquals(accessor, accessor);
        assertEquals(accessor, sameWrapper);
        assertEquals(accessor.hashCode(), sameWrapper.hashCode());
        assertNotEquals(accessor, differentWrapper);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not-an-accessor");
    }

    @Test
    public void testWrappersOfDifferentCachesAreNotEqual() {
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        final StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(newCache(), component);
        final StructureDefinitionSnapshotComponentAccessorR5 otherAccessor =
                new StructureDefinitionSnapshotComponentAccessorR5(newCache(), component);

        assertNotEquals(accessor, otherAccessor);
    }

    @Test
    public void testInheritedChildrenLookupsDelegateToCache() {
        final IAccessorCache cache = newCache();
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        final StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);

        assertNotNull(accessor.children());
        assertTrue(accessor.children().isEmpty());
        assertFalse(accessor.getChildByName("doesNotExist").isPresent());
        assertNull(accessor.getChildByName("element").orElse(null));
        assertNotNull(accessor.toString());
    }
}
