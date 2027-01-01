package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR4B}.
 *
 * <p>The wrapped FHIR R4B model objects are always real instances; only the
 * collaborator {@link IAccessorCache} (for which no implementation is in scope)
 * is stubbed.</p>
 */
public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    private IAccessorCache cache;

    private StructureDefinition.StructureDefinitionSnapshotComponent snapshotComponent;

    private StructureDefinitionSnapshotComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.snapshotComponent = new StructureDefinition.StructureDefinitionSnapshotComponent();
        this.accessor = new StructureDefinitionSnapshotComponentAccessorR4B(this.cache, this.snapshotComponent);
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Puts {@code count} freshly created elements onto the wrapped component and
     * returns them, so the test can assert on the very same instances.
     */
    private List<ElementDefinition> putElements(int count) {
        List<ElementDefinition> elements = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            elements.add(new ElementDefinition());
        }
        this.snapshotComponent.setElement(elements);
        return elements;
    }

    /** Every element definition lookup answered by the cache yields a fresh accessor. */
    private void stubCacheCreatingFreshAccessors() {
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.<Class<IElementDefinitionAccessor>>any()))
                .thenAnswer(invocation -> Mockito.mock(IElementDefinitionAccessor.class));
    }

    // -------------------------------------------------------------- constructor

    @Test
    public void testConstructorWrapsTheGivenComponentAndImplementsTheAccessorContracts() {
        StructureDefinitionSnapshotComponentAccessorR4B wrapper =
                new StructureDefinitionSnapshotComponentAccessorR4B(this.cache, this.snapshotComponent);

        assertNotNull(wrapper);
        assertTrue(wrapper instanceof StructureDefinitionSnapshotComponentAccessorR4B);
        assertTrue(wrapper instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(wrapper instanceof IBackboneElementAccessor);
        assertTrue(wrapper instanceof IElementAccessor);
        assertTrue(wrapper instanceof Accessor);
        assertTrue(wrapper instanceof IAccessor);

        // a brand new component carries no elements at all
        assertTrue(wrapper.getElement().isEmpty());
    }

    // --------------------------------------------------------------- getElement

    @Test
    public void testGetElementWithoutElementsReturnsEmptyListAndNeverTouchesTheCache() {
        assertFalse(this.snapshotComponent.hasElement());

        ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertNotNull(elements);
        assertThat(elements, hasSize(0));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.<Class<IElementDefinitionAccessor>>any());
    }

    @Test
    public void testGetElementWithExplicitlyEmptyElementListReturnsEmptyList() {
        this.snapshotComponent.setElement(new ArrayList<ElementDefinition>());

        assertTrue(this.snapshotComponent.getElement().isEmpty());
        assertThat(this.accessor.getElement(), hasSize(0));
    }

    @Test
    public void testGetElementMapsEveryElementToItsOwnAccessorInOriginalOrder() {
        List<ElementDefinition> elements = putElements(3);

        final List<IElementDefinitionAccessor> created = new ArrayList<>();
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.<Class<IElementDefinitionAccessor>>any()))
                .thenAnswer(invocation -> {
                    IElementDefinitionAccessor definitionAccessor = Mockito.mock(IElementDefinitionAccessor.class);
                    created.add(definitionAccessor);
                    return definitionAccessor;
                });

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, hasSize(3));
        assertEquals(3, created.size());
        for (int i = 0; i < result.size(); i++) {
            assertSame(created.get(i), result.get(i));
        }

        ArgumentCaptor<Object> requested = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(this.cache, Mockito.times(3))
                .getAccessor(requested.capture(), Mockito.eq(IElementDefinitionAccessor.class));
        for (int i = 0; i < elements.size(); i++) {
            assertSame(elements.get(i), requested.getAllValues().get(i));
        }
    }

    @Test
    public void testGetElementReturnsASingleElementListForASingleElement() {
        List<ElementDefinition> elements = putElements(1);
        IElementDefinitionAccessor definitionAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(elements.get(0), IElementDefinitionAccessor.class))
                .thenReturn(definitionAccessor);

        ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, hasSize(1));
        assertThat(result, contains(definitionAccessor));
        Mockito.verify(this.cache).getAccessor(elements.get(0), IElementDefinitionAccessor.class);
    }

    @Test
    public void testGetElementFollowsLaterChangesOfTheWrappedComponent() {
        putElements(2);
        stubCacheCreatingFreshAccessors();

        assertThat(this.accessor.getElement(), hasSize(2));

        // elements removed again
        this.snapshotComponent.setElement(new ArrayList<ElementDefinition>());
        assertThat(this.accessor.getElement(), hasSize(0));

        // elements added afterwards
        List<ElementDefinition> moreElements = putElements(4);
        assertEquals(4, moreElements.size());
        assertThat(this.accessor.getElement(), hasSize(4));
    }

    @Test
    public void testGetElementCanBeCalledRepeatedlyWithoutModifyingTheWrappedComponent() {
        List<ElementDefinition> elements = putElements(2);
        stubCacheCreatingFreshAccessors();

        ImmutableList<IElementDefinitionAccessor> first = this.accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> second = this.accessor.getElement();

        assertThat(first, hasSize(2));
        assertThat(second, hasSize(2));
        assertEquals(first, second);
        assertEquals(2, this.snapshotComponent.getElement().size());
        assertEquals(2, elements.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetElementReturnsAnImmutableList() {
        putElements(1);
        stubCacheCreatingFreshAccessors();

        ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();
        assertThat(elements, hasSize(1));

        elements.add(Mockito.mock(IElementDefinitionAccessor.class));
    }

    @Test(expected = NullPointerException.class)
    public void testGetElementFailsWhenTheCacheCannotResolveAnElementAccessor() {
        putElements(1);
        // the cache is deliberately left un-stubbed: it answers with null,
        // which ImmutableList.toImmutableList() refuses to collect
        this.accessor.getElement();
    }
}
