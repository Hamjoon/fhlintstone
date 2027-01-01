package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR4B}.
 *
 * <p>Covers the declared public API:
 * <ul>
 *   <li>{@code StructureDefinitionDifferentialComponentAccessorR4B(IAccessorCache, StructureDefinitionDifferentialComponent)}</li>
 *   <li>{@code ImmutableList<IElementDefinitionAccessor> getElement()}</li>
 * </ul>
 * plus the observable object contract ({@code equals} / {@code toString}).
 * Inherited members ({@code children()}, {@code getChildByName(String)}) are covered by
 * their own accessor test classes and are intentionally not duplicated here.</p>
 *
 * <p>No concrete {@link IAccessorCache} implementation is part of the tested API surface,
 * so the cache collaborator is replaced by a test double; the class under test itself is
 * always a real, unmodified object.</p>
 */
public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static StructureDefinition.StructureDefinitionDifferentialComponent newComponent() {
        return new StructureDefinition.StructureDefinitionDifferentialComponent();
    }

    private static StructureDefinitionDifferentialComponentAccessorR4B newAccessor(
            IAccessorCache cache,
            StructureDefinition.StructureDefinitionDifferentialComponent component) {
        return new StructureDefinitionDifferentialComponentAccessorR4B(cache, component);
    }

    private static ElementDefinition newElement() {
        return new ElementDefinition();
    }

    /* ------------------------------------------------------------------ */
    /* constructor                                                        */
    /* ------------------------------------------------------------------ */

    /**
     * Basic case: the constructor must build a fully typed accessor around the given component.
     */
    @Test
    public void testConstructorWrapsTheGivenComponent() {
        IAccessorCache cache = newCache();
        StructureDefinition.StructureDefinitionDifferentialComponent component = newComponent();

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, component);

        assertNotNull("The accessor must not be null", accessor);
        assertTrue(accessor instanceof StructureDefinitionDifferentialComponentAccessorR4B);
        assertTrue("Must extend BackboneElementAccessorR4B", accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
    }

    /**
     * The constructor only wraps - it must not resolve any element accessor from the cache.
     */
    @Test
    public void testConstructorDoesNotResolveElementAccessors() {
        IAccessorCache cache = newCache();

        newAccessor(cache, newComponent());

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementDefinitionAccessor.class));
    }

    /* ------------------------------------------------------------------ */
    /* getElement() - happy path                                          */
    /* ------------------------------------------------------------------ */

    /**
     * Basic case: a single element must be mapped to the accessor delivered by the cache.
     */
    @Test
    public void testGetElementMapsASingleElement() {
        IAccessorCache cache = newCache();
        StructureDefinition.StructureDefinitionDifferentialComponent component = newComponent();
        ElementDefinition element = newElement();
        component.getElement().add(element);

        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class))
                .thenReturn(elementAccessor);

        ImmutableList<IElementDefinitionAccessor> result = newAccessor(cache, component).getElement();

        assertNotNull(result);
        assertThat(result, Matchers.hasSize(1));
        assertSame("The cached accessor must be returned unchanged", elementAccessor, result.get(0));
        Mockito.verify(cache).getAccessor(element, IElementDefinitionAccessor.class);
    }

    /**
     * Basic case: all elements must be mapped, in the order of the wrapped component.
     */
    @Test
    public void testGetElementMapsAllElementsInOriginalOrder() {
        IAccessorCache cache = newCache();
        StructureDefinition.StructureDefinitionDifferentialComponent component = newComponent();
        ElementDefinition first = newElement();
        ElementDefinition second = newElement();
        ElementDefinition third = newElement();
        component.getElement().add(first);
        component.getElement().add(second);
        component.getElement().add(third);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor thirdAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(first, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(third, IElementDefinitionAccessor.class)).thenReturn(thirdAccessor);

        ImmutableList<IElementDefinitionAccessor> result = newAccessor(cache, component).getElement();

        assertEquals(3, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertSame(thirdAccessor, result.get(2));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor, thirdAccessor));
    }

    /* ------------------------------------------------------------------ */
    /* getElement() - boundaries                                          */
    /* ------------------------------------------------------------------ */

    /**
     * Edge case: the component reports no element at all -> empty (never null) list and
     * no interaction with the cache for element accessors.
     */
    @Test
    public void testGetElementReturnsEmptyListWhenNoElementsArePresent() {
        IAccessorCache cache = newCache();
        StructureDefinition.StructureDefinitionDifferentialComponent component = newComponent();

        ImmutableList<IElementDefinitionAccessor> result = newAccessor(cache, component).getElement();

        assertNotNull("An empty result must never be null", result);
        assertThat(result, Matchers.empty());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementDefinitionAccessor.class));
    }

    /**
     * Edge case: an existing but empty element list must lead to the same empty result.
     */
    @Test
    public void testGetElementReturnsEmptyListWhenTheElementListIsEmpty() {
        IAccessorCache cache = newCache();
        StructureDefinition.StructureDefinitionDifferentialComponent component = newComponent();
        // Touch the element list so that the component carries an (empty) element list.
        component.getElement();

        ImmutableList<IElementDefinitionAccessor> result = newAccessor(cache, component).getElement();

        assertNotNull(result);
        assertThat(result, Matchers.empty());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementDefinitionAccessor.class));
    }

    /**
     * Edge case: the returned list must be an immutable snapshot.
     */
    @Test
    public void testGetElementReturnsAnImmutableList() {
        IAccessorCache cache = newCache();
        StructureDefinition.StructureDefinitionDifferentialComponent component = newComponent();
        ElementDefinition element = newElement();
        component.getElement().add(element);
        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class))
                .thenReturn(Mockito.mock(IElementDefinitionAccessor.class));

        ImmutableList<IElementDefinitionAccessor> result = newAccessor(cache, component).getElement();

        try {
            result.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("The returned list must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected - ImmutableList rejects modification
        }
    }

    /**
     * Edge case: repeated calls must be stable and must not change the wrapped component.
     */
    @Test
    public void testGetElementIsRepeatableAndDoesNotModifyTheComponent() {
        IAccessorCache cache = newCache();
        StructureDefinition.StructureDefinitionDifferentialComponent component = newComponent();
        ElementDefinition first = newElement();
        ElementDefinition second = newElement();
        component.getElement().add(first);
        component.getElement().add(second);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(first, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, component);

        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        assertEquals(firstCall, secondCall);
        assertThat(secondCall, Matchers.hasSize(2));
        assertSame(firstAccessor, secondCall.get(0));
        assertSame(secondAccessor, secondCall.get(1));
        Mockito.verify(cache, Mockito.atLeastOnce()).getAccessor(first, IElementDefinitionAccessor.class);

        // the wrapped component is untouched
        assertEquals(2, component.getElement().size());
        assertSame(first, component.getElement().get(0));
        assertSame(second, component.getElement().get(1));
    }

    /* ------------------------------------------------------------------ */
    /* getElement() - failure modes                                       */
    /* ------------------------------------------------------------------ */

    /**
     * Error scenario: a failing cache must not be swallowed by the stream mapping.
     */
    @Test
    public void testGetElementPropagatesFailuresOfTheCache() {
        IAccessorCache cache = newCache();
        StructureDefinition.StructureDefinitionDifferentialComponent component = newComponent();
        ElementDefinition element = newElement();
        component.getElement().add(element);

        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class))
                .thenThrow(new IllegalStateException("no accessor registered for the element"));

        StructureDefinitionDifferentialComponentAccessorR4B accessor = newAccessor(cache, component);

        try {
            accessor.getElement();
            fail("The failure of the cache must be propagated to the caller");
        } catch (IllegalStateException expected) {
            assertEquals("no accessor registered for the element", expected.getMessage());
        }
    }

    /**
     * Error scenario: a null component is rejected - either while wrapping or on first access,
     * but never silently treated as "no elements".
     */
    @Test
    public void testGetElementFailsWhenNoComponentWasProvided() {
        try {
            new StructureDefinitionDifferentialComponentAccessorR4B(newCache(), null).getElement();
            fail("Expected a NullPointerException when the wrapped component is null");
        } catch (NullPointerException expected) {
            // expected - the null component is rejected
        }
    }

    /* ------------------------------------------------------------------ */
    /* object contract                                                    */
    /* ------------------------------------------------------------------ */

    /**
     * Contract: {@code @EqualsAndHashCode(callSuper = true)} must at least honour the
     * basic equals rules.
     */
    @Test
    public void testEqualsFollowsTheBasicContract() {
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(newCache(), newComponent());

        assertEquals("An accessor must be equal to itself", accessor, accessor);
        assertFalse("An accessor must never be equal to null", accessor.equals(null));
        assertFalse("An accessor must never be equal to an unrelated object",
                accessor.equals(new Object()));
        assertFalse(accessor.equals("StructureDefinitionDifferentialComponent"));
    }

    /**
     * Contract: a diagnostic string representation must be available.
     */
    @Test
    public void testToStringIsAvailable() {
        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                newAccessor(newCache(), newComponent());

        assertNotNull(accessor.toString());
    }
}
