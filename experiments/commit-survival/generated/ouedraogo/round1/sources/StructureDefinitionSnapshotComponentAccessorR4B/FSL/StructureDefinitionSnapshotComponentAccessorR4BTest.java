
package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR4B}.
 */
public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static IElementDefinitionAccessor newElementDefinitionAccessor() {
        return Mockito.mock(IElementDefinitionAccessor.class);
    }

    private static StructureDefinitionSnapshotComponent componentWithElements(
            ElementDefinition... elements) {
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.setElement(new ArrayList<ElementDefinition>(Arrays.asList(elements)));
        return component;
    }

    @Test
    public void testTypeHierarchy() {
        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(
                        newCache(), new StructureDefinitionSnapshotComponent());

        assertTrue(accessor instanceof StructureDefinitionSnapshotComponentAccessorR4B);
        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
    }

    @Test
    public void testConstructorAcceptsSnapshotComponent() {
        final IAccessorCache cache = newCache();
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertNotNull(accessor);
        // the wrapped component is read lazily, therefore the cache must not be touched yet
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementWithoutElementsReturnsEmptyList() {
        final IAccessorCache cache = newCache();
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        assertFalse(component.hasElement());

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(ImmutableList.of(), result);

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any());
    }

    @Test
    public void testGetElementWithExplicitlyEmptyElementList() {
        final IAccessorCache cache = newCache();
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.setElement(Collections.<ElementDefinition>emptyList());
        assertFalse(component.hasElement());

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetElementMapsEveryElementToItsOwnAccessor() {
        final IAccessorCache cache = newCache();
        final ElementDefinition first = new ElementDefinition();
        final ElementDefinition second = new ElementDefinition();
        final ElementDefinition third = new ElementDefinition();
        final StructureDefinitionSnapshotComponent component = componentWithElements(first, second, third);

        final IElementDefinitionAccessor firstAccessor = newElementDefinitionAccessor();
        final IElementDefinitionAccessor secondAccessor = newElementDefinitionAccessor();
        final IElementDefinitionAccessor thirdAccessor = newElementDefinitionAccessor();

        Mockito.when(cache.getAccessor(Mockito.same((Object) first),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same((Object) second),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(Mockito.same((Object) third),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(thirdAccessor);

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertEquals(3, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertSame(thirdAccessor, result.get(2));
        assertNotSame(firstAccessor, secondAccessor);
    }

    @Test
    public void testGetElementKeepsOrderAndDuplicates() {
        final IAccessorCache cache = newCache();
        final ElementDefinition first = new ElementDefinition();
        final ElementDefinition second = new ElementDefinition();
        final StructureDefinitionSnapshotComponent component =
                componentWithElements(second, first, second);

        final IElementDefinitionAccessor firstAccessor = newElementDefinitionAccessor();
        final IElementDefinitionAccessor secondAccessor = newElementDefinitionAccessor();

        Mockito.when(cache.getAccessor(Mockito.same((Object) first),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same((Object) second),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(secondAccessor);

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertEquals(ImmutableList.of(secondAccessor, firstAccessor, secondAccessor), result);
        assertEquals(3, result.size());
    }

    @Test
    public void testGetElementReturnsImmutableList() {
        final IAccessorCache cache = newCache();
        final ElementDefinition element = new ElementDefinition();
        final StructureDefinitionSnapshotComponent component = componentWithElements(element);

        final IElementDefinitionAccessor elementAccessor = newElementDefinitionAccessor();
        Mockito.when(cache.getAccessor(Mockito.same((Object) element),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(elementAccessor);

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        assertEquals(1, result.size());

        try {
            result.add(newElementDefinitionAccessor());
            fail("Expected an UnsupportedOperationException for an immutable list.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        assertEquals(1, result.size());
    }

    @Test
    public void testGetElementIsEmptyAndImmutableForEmptyComponent() {
        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(
                        newCache(), new StructureDefinitionSnapshotComponent());

        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertTrue(result.isEmpty());
        try {
            result.add(newElementDefinitionAccessor());
            fail("Expected an UnsupportedOperationException for an immutable list.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetElementReflectsChangesOfWrappedComponent() {
        final IAccessorCache cache = newCache();
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        assertTrue(accessor.getElement().isEmpty());

        final ElementDefinition element = new ElementDefinition();
        component.setElement(new ArrayList<ElementDefinition>(Arrays.asList(element)));
        assertTrue(component.hasElement());

        final IElementDefinitionAccessor elementAccessor = newElementDefinitionAccessor();
        Mockito.when(cache.getAccessor(Mockito.same((Object) element),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(elementAccessor);

        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        assertEquals(1, result.size());
        assertSame(elementAccessor, result.get(0));
    }

    @Test
    public void testGetElementIsStableOnRepeatedInvocation() {
        final IAccessorCache cache = newCache();
        final ElementDefinition first = new ElementDefinition();
        final ElementDefinition second = new ElementDefinition();
        final StructureDefinitionSnapshotComponent component = componentWithElements(first, second);

        final IElementDefinitionAccessor firstAccessor = newElementDefinitionAccessor();
        final IElementDefinitionAccessor secondAccessor = newElementDefinitionAccessor();
        Mockito.when(cache.getAccessor(Mockito.same((Object) first),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same((Object) second),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(secondAccessor);

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        final ImmutableList<IElementDefinitionAccessor> once = accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> twice = accessor.getElement();

        assertEquals(once, twice);
        assertEquals(ImmutableList.of(firstAccessor, secondAccessor), once);
        assertEquals(ImmutableList.of(firstAccessor, secondAccessor), twice);
    }

    @Test
    public void testUnknownElementIsMappedWithNullResultFromCache() {
        final IAccessorCache cache = newCache();
        final ElementDefinition unknown = new ElementDefinition();
        final StructureDefinitionSnapshotComponent component = componentWithElements(unknown);
        // the cache does not know anything about the element
        Mockito.when(cache.getAccessor(Mockito.same((Object) unknown),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(null);

        final StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        try {
            accessor.getElement();
            fail("Expected a NullPointerException because the cache returned no accessor.");
        } catch (final NullPointerException expected) {
            // expected: immutable lists reject null entries
        }
    }
}

