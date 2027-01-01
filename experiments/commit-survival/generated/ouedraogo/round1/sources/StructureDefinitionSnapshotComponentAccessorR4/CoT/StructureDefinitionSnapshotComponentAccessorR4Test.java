package de.fhlintstone.accessors.model;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;

/**
 * Comprehensive JUnit 4 tests for {@link StructureDefinitionSnapshotComponentAccessorR4}.
 */
public class StructureDefinitionSnapshotComponentAccessorR4Test {

    private IAccessorCache cache;

    private StructureDefinition.StructureDefinitionSnapshotComponent snapshotComponent;

    /** Maps a wrapped element instance to the accessor the cache produced for it. */
    private Map<Object, IElementDefinitionAccessor> resolvedAccessors;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        snapshotComponent = new StructureDefinition.StructureDefinitionSnapshotComponent();
        resolvedAccessors = new IdentityHashMap<>();
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static StructureDefinition.StructureDefinitionElementComponent newElement(String id) {
        StructureDefinition.StructureDefinitionElementComponent element =
                new StructureDefinition.StructureDefinitionElementComponent();
        if (id != null) {
            element.setId(id);
        }
        return element;
    }

    private StructureDefinitionSnapshotComponentAccessorR4 newAccessor() {
        return new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshotComponent);
    }

    /**
     * Makes the cache resolve every element into a stable (per instance) mock accessor.
     */
    private void stubElementResolution() {
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenAnswer(invocation -> resolvedAccessors.computeIfAbsent(invocation.getArgument(0),
                        ignored -> Mockito.mock(IElementDefinitionAccessor.class)));
    }

    // ------------------------------------------------------------------
    // constructor / type contract
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsGivenSnapshotComponent() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor = newAccessor();

        assertNotNull(accessor);
        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
    }

    @Test
    public void accessorExposesAllDeclaredAndInheritedInterfaces() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor = newAccessor();

        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
    }

    @Test
    public void accessorIsUsableThroughItsInterface() {
        stubElementResolution();
        snapshotComponent.getElement().add(newElement("a"));

        IStructureDefinitionSnapshotComponentAccessor accessor = newAccessor();

        assertThatListHasSize(accessor.getElement(), 1);
    }

    // ------------------------------------------------------------------
    // getElement() - basic behaviour
    // ------------------------------------------------------------------

    @Test
    public void getElementReturnsEmptyListWhenComponentHasNoElements() {
        stubElementResolution();

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor().getElement();

        assertNotNull(elements);
        assertThatListHasSize(elements, 0);
        assertTrue(elements.isEmpty());
        assertTrue(elements instanceof ImmutableList);
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void getElementReturnsEmptyListWhenInitialisedElementListIsEmpty() {
        // force the internal list of the component to be created but stay empty
        assertNotNull(snapshotComponent.getElement());
        stubElementResolution();

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor().getElement();

        assertThatListHasSize(elements, 0);
    }

    @Test
    public void getElementMapsEveryElementToItsOwnAccessor() {
        stubElementResolution();
        StructureDefinition.StructureDefinitionElementComponent first = newElement("first");
        StructureDefinition.StructureDefinitionElementComponent second = newElement("second");
        StructureDefinition.StructureDefinitionElementComponent third = newElement("third");
        snapshotComponent.getElement().add(first);
        snapshotComponent.getElement().add(second);
        snapshotComponent.getElement().add(third);

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor().getElement();

        assertThatListHasSize(elements, 3);
        assertNotNull(elements.get(0));
        assertNotNull(elements.get(1));
        assertNotNull(elements.get(2));
        assertSame(resolvedAccessors.get(first), elements.get(0));
        assertSame(resolvedAccessors.get(second), elements.get(1));
        assertSame(resolvedAccessors.get(third), elements.get(2));
    }

    @Test
    public void getElementPreservesTheOrderOfTheWrappedComponent() {
        final List<StructureDefinition.StructureDefinitionElementComponent> requested = new ArrayList<>();
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenAnswer(invocation -> {
                    StructureDefinition.StructureDefinitionElementComponent model = invocation.getArgument(0);
                    requested.add(model);
                    return Mockito.mock(IElementDefinitionAccessor.class);
                });

        StructureDefinition.StructureDefinitionElementComponent first = newElement("0");
        StructureDefinition.StructureDefinitionElementComponent second = newElement("1");
        StructureDefinition.StructureDefinitionElementComponent third = newElement("2");
        snapshotComponent.getElement().add(first);
        snapshotComponent.getElement().add(second);
        snapshotComponent.getElement().add(third);

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor().getElement();

        assertThatListHasSize(elements, 3);
        assertThat(requested, contains(first, second, third));
    }

    @Test
    public void getElementAsksTheCacheExactlyOncePerElement() {
        stubElementResolution();
        StructureDefinition.StructureDefinitionElementComponent first = newElement("one");
        StructureDefinition.StructureDefinitionElementComponent second = newElement("two");
        snapshotComponent.getElement().add(first);
        snapshotComponent.getElement().add(second);

        newAccessor().getElement();

        Mockito.verify(cache).getAccessor(Mockito.same(first), Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void toStringReturnsARepresentationOfTheWrappedComponent() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor = newAccessor();

        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // getElement() - edge cases
    // ------------------------------------------------------------------

    @Test
    public void getElementReflectsElementsAddedAfterConstruction() {
        stubElementResolution();
        StructureDefinitionSnapshotComponentAccessorR4 accessor = newAccessor();

        assertThatListHasSize(accessor.getElement(), 0);

        snapshotComponent.getElement().add(newElement("late"));

        assertThatListHasSize(accessor.getElement(), 1);

        snapshotComponent.getElement().add(newElement("even-later"));

        assertThatListHasSize(accessor.getElement(), 2);
    }

    @Test
    public void getElementSupportsDuplicateElementReferences() {
        stubElementResolution();
        StructureDefinition.StructureDefinitionElementComponent shared = newElement("shared");
        snapshotComponent.getElement().add(shared);
        snapshotComponent.getElement().add(shared);

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor().getElement();

        assertThatListHasSize(elements, 2);
        assertSame(elements.get(0), elements.get(1));
        assertSame(resolvedAccessors.get(shared), elements.get(0));
    }

    @Test
    public void getElementAlsoMapsCompletelyEmptyElements() {
        stubElementResolution();
        snapshotComponent.getElement().add(newElement(null));
        snapshotComponent.getElement().add(new Element_without_id_placeholder());

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor().getElement();

        assertThatListHasSize(elements, 2);
        assertNotNull(elements.get(0));
        assertNotNull(elements.get(1));
    }

    @Test
    public void getElementHandlesManyElements() {
        stubElementResolution();
        for (int i = 0; i < 50; i++) {
            snapshotComponent.getElement().add(newElement("element-" + i));
        }

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor().getElement();

        assertThatListHasSize(elements, 50);
        Mockito.verify(cache, Mockito.times(50))
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void returnedElementListIsImmutable() {
        stubElementResolution();
        snapshotComponent.getElement().add(newElement("only"));

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor().getElement();

        elements.add(Mockito.mock(IElementDefinitionAccessor.class));
    }

    @Test
    public void getElementFailsWhenCacheCannotResolveAnElement() {
        // the cache is not stubbed here, therefore it resolves elements to null
        snapshotComponent.getElement().add(newElement("unresolvable"));

        StructureDefinitionSnapshotComponentAccessorR4 accessor = newAccessor();

        try {
            accessor.getElement();
            fail("Expected an exception because the cache returned no accessor");
        } catch (NullPointerException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void nullSnapshotComponentIsRejected() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor;
        try {
            accessor = new StructureDefinitionSnapshotComponentAccessorR4(cache, null);
        } catch (RuntimeException e) {
            // rejected eagerly by the accessor hierarchy - acceptable
            return;
        }

        try {
            accessor.getElement();
            fail("Expected an exception when the wrapped snapshot component is null");
        } catch (NullPointerException | IllegalArgumentException | IllegalStateException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void nullCacheIsReportedWhenResolvingElements() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor;
        try {
            accessor = new StructureDefinitionSnapshotComponentAccessorR4(null, snapshotComponent);
        } catch (RuntimeException e) {
            // rejected eagerly by the accessor hierarchy - acceptable
            return;
        }

        snapshotComponent.getElement().add(newElement("a"));

        try {
            accessor.getElement();
            fail("Expected an exception when no cache is available");
        } catch (NullPointerException | IllegalArgumentException | IllegalStateException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void nullCacheDoesNotBreakEmptyComponents() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor;
        try {
            accessor = new StructureDefinitionSnapshotComponentAccessorR4(null, snapshotComponent);
        } catch (RuntimeException e) {
            // eager rejection is also fine
            return;
        }

        // no elements -> the cache is never consulted
        assertThatListHasSize(accessor.getElement(), 0);
    }

    // ------------------------------------------------------------------
    // equals / hashCode (generated by @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void accessorIsEqualToItself() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor = newAccessor();

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void accessorIsNotEqualToNull() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor = newAccessor();

        assertFalse(accessor.equals(null));
    }

    @Test
    public void accessorIsNotEqualToForeignObjects() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor = newAccessor();

        assertFalse(accessor.equals(snapshotComponent));
        assertFalse(accessor.equals("snapshot component"));
        assertFalse(accessor.equals(new Object()));
    }

    @Test
    public void accessorsWrappingDifferentComponentsAreNotEqual() {
        StructureDefinition.StructureDefinitionSnapshotComponent other =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        other.getElement().add(newElement("other"));

        StructureDefinitionSnapshotComponentAccessorR4 first = newAccessor();
        StructureDefinitionSnapshotComponentAccessorR4 second =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, other);

        assertNotEquals(first, second);
        assertNotEquals(second, first);
    }

    @Test
    public void accessorsUsingDifferentCachesAreNotEqual() {
        IAccessorCache otherCache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionSnapshotComponentAccessorR4 first = newAccessor();
        StructureDefinitionSnapshotComponentAccessorR4 second =
                new StructureDefinitionSnapshotComponentAccessorR4(otherCache, snapshotComponent);

        assertNotEquals(first, second);
    }

    // ------------------------------------------------------------------
    // small assertion helper (keeps Hamcrest usage free of raw-type issues)
    // ------------------------------------------------------------------

    private static void assertThatListHasSize(List<?> list, int expectedSize) {
        assertNotNull(list);
        assertEquals(expectedSize, list.size());
        org.hamcrest.MatcherAssert.assertThat(list, hasSize(expectedSize));
    }
}
