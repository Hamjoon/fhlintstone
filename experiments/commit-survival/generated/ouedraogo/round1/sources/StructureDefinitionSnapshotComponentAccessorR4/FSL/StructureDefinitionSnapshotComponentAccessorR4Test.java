package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;

public class StructureDefinitionSnapshotComponentAccessorR4Test {

    /**
     * The accessor must be usable through its own type as well as through all
     * implemented interfaces.
     */
    @Test
    public void testTypeHierarchy() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionSnapshotComponentAccessorR4);
        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    /**
     * A freshly created snapshot component has no elements, therefore the
     * accessor must return an empty (but non-null) list and must not touch the
     * cache at all.
     */
    @Test
    public void testGetElementWithoutElementsReturnsEmptyList() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        assertFalse(component.hasElement());

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertTrue(elements.isEmpty());
        assertEquals(0, elements.size());
        // The cache must not be queried because there are no elements.
        Mockito.verifyNoMoreInteractions(cache);
    }

    /**
     * A single element must be wrapped by exactly one accessor taken from the
     * cache.
     */
    @Test
    public void testGetElementWithSingleElement() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        ElementDefinition element = component.addElement();
        element.setId("Patient.name");

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class))
                .thenReturn(elementAccessor);

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(1, elements.size());
        assertSame(elementAccessor, elements.get(0));
        Mockito.verify(cache).getAccessor(element, IElementDefinitionAccessor.class);
    }

    /**
     * Multiple elements must be mapped in their original order.
     */
    @Test
    public void testGetElementPreservesOrder() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        ElementDefinition first = component.addElement();
        first.setId("Patient.name");
        ElementDefinition second = component.addElement();
        second.setId("Patient.name.use");
        ElementDefinition third = component.addElement();
        third.setId("Patient.name.given");

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor thirdAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(cache.getAccessor(first, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(third, IElementDefinitionAccessor.class)).thenReturn(thirdAccessor);

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(3, elements.size());
        assertSame(firstAccessor, elements.get(0));
        assertSame(secondAccessor, elements.get(1));
        assertSame(thirdAccessor, elements.get(2));

        Mockito.verify(cache).getAccessor(first, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(second, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(third, IElementDefinitionAccessor.class);
    }

    /**
     * The returned list is an immutable list, so modifications must fail.
     */
    @Test
    public void testGetElementReturnsImmutableList() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.addElement();

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(Mockito.any(Object.class), Mockito.eq(IElementDefinitionAccessor.class))
                .thenReturn(elementAccessor);

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        assertEquals(1, elements.size());

        try {
            elements.add(elementAccessor);
            fail("Expected an UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            elements.remove(0);
            fail("Expected an UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        assertEquals(1, accessor.getElement().size());
    }

    /**
     * Calling getElement() repeatedly must always deliver the same results.
     */
    @Test
    public void testGetElementIsRepeatable() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        ElementDefinition element = component.addElement();
        element.setId("Observation.code");

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(elementAccessor);

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        assertEquals(firstCall, secondCall);
        assertEquals(1, secondCall.size());
        assertSame(elementAccessor, secondCall.get(0));
    }

    /**
     * Basic equality contract of the generated equals()/hashCode() methods.
     */
    @Test
    public void testEqualityBasics() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, component);

        assertTrue(accessor.equals(accessor));
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals("not an accessor"));
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    /**
     * Two accessors wrapping different components must not be equal.
     */
    @Test
    public void testDifferentComponentsAreNotEqual() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent firstComponent = new StructureDefinitionSnapshotComponent();
        firstComponent.addElement();
        StructureDefinitionSnapshotComponent secondComponent = new StructureDefinitionSnapshotComponent();

        StructureDefinitionSnapshotComponentAccessorR4 firstAccessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, firstComponent);
        StructureDefinitionSnapshotComponentAccessorR4 secondAccessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, secondComponent);

        assertEquals(1, firstAccessor.getElement().size());
        assertEquals(0, secondAccessor.getElement().size());
        assertFalse(firstAccessor.equals(secondAccessor));
    }
}
