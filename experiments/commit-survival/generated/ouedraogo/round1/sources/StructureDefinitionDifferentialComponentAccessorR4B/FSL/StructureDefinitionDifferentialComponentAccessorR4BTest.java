package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR4B}.
 */
public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    private final IAccessorCache cache = mock(IAccessorCache.class);

    private static StructureDefinitionDifferentialComponentAccessorR4B newAccessor(
            IAccessorCache cache, StructureDefinitionDifferentialComponent component) {
        return new StructureDefinitionDifferentialComponentAccessorR4B(cache, component);
    }

    @Test
    public void testConstructorCreatesInstanceOfAllAccessors() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        assertNotNull(accessor);
        assertTrue("must be an Accessor", accessor instanceof Accessor);
        assertTrue("must be an IAccessor", accessor instanceof IAccessor);
        assertTrue("must be an IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("must be an IElementAccessor", accessor instanceof IElementAccessor);
        assertTrue("must be an IBackboneElementAccessor", accessor instanceof IBackboneElementAccessor);
        assertTrue("must be an IStructureDefinitionDifferentialComponentAccessor",
                accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
    }

    @Test
    public void testGetElementOnEmptyDifferential() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat(result, is(notNullValue()));
        assertThat(result, is(empty()));
        assertThat(result, hasSize(0));
    }

    @Test
    public void testGetElementOnEmptyDifferentialIsStable() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        assertThat(accessor.getElement(), is(empty()));
        assertThat(accessor.getElement(), is(empty()));
        assertThat(accessor.getElement(), is(empty()));
    }

    @Test
    public void testGetElementWithSingleElement() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition elementDefinition = new ElementDefinition();
        component.addElement(elementDefinition);

        IElementDefinitionAccessor expected = mock(IElementDefinitionAccessor.class);
        when(cache.getAccessor(elementDefinition, IElementDefinitionAccessor.class)).thenReturn(expected);

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat(result, hasSize(1));
        assertThat(result, contains(sameInstance(expected)));
    }

    @Test
    public void testGetElementPreservesOrder() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition first = new ElementDefinition();
        ElementDefinition second = new ElementDefinition();
        ElementDefinition third = new ElementDefinition();
        component.addElement(first);
        component.addElement(second);
        component.addElement(third);

        IElementDefinitionAccessor firstAccessor = mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor thirdAccessor = mock(IElementDefinitionAccessor.class);

        when(cache.getAccessor(first, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        when(cache.getAccessor(second, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);
        when(cache.getAccessor(third, IElementDefinitionAccessor.class)).thenReturn(thirdAccessor);

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat(result, hasSize(3));
        assertThat(result, contains(sameInstance(firstAccessor),
                sameInstance(secondAccessor), sameInstance(thirdAccessor)));
    }

    @Test
    public void testGetElementWithRepeatedElement() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition repeated = new ElementDefinition();
        component.addElement(repeated);
        component.addElement(repeated);

        IElementDefinitionAccessor repeatedAccessor = mock(IElementDefinitionAccessor.class);
        when(cache.getAccessor(repeated, IElementDefinitionAccessor.class)).thenReturn(repeatedAccessor);

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat(result, hasSize(2));
        assertThat(result, contains(sameInstance(repeatedAccessor), sameInstance(repeatedAccessor)));
    }

    @Test
    public void testGetElementReflectsLaterChangesOfWrappedComponent() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        assertThat(accessor.getElement(), is(empty()));

        ElementDefinition elementDefinition = new ElementDefinition();
        component.addElement(elementDefinition);

        IElementDefinitionAccessor expected = mock(IElementDefinitionAccessor.class);
        when(cache.getAccessor(elementDefinition, IElementDefinitionAccessor.class)).thenReturn(expected);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        assertThat(result, hasSize(1));
        assertThat(result, contains(sameInstance(expected)));
    }

    @Test
    public void testGetElementReturnsImmutableList() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition elementDefinition = new ElementDefinition();
        component.addElement(elementDefinition);

        IElementDefinitionAccessor expected = mock(IElementDefinitionAccessor.class);
        when(cache.getAccessor(elementDefinition, IElementDefinitionAccessor.class)).thenReturn(expected);

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        assertThat(result, instanceOf(ImmutableList.class));

        try {
            result.add(expected);
            fail("Expected an UnsupportedOperationException for a modified immutable list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
    }

    @Test
    public void testToStringIsNotNull() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(cache, component);

        assertNotNull(accessor.toString());
    }
}
