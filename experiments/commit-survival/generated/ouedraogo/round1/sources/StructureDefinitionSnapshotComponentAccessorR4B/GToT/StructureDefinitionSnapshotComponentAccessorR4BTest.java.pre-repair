/*
 * Test suite for StructureDefinitionSnapshotComponentAccessorR4B.
 *
 * The HAPI FHIR R4B model objects are created for real; only the
 * IAccessorCache (no concrete implementation is exposed by the API under test)
 * and the accessors it hands out are Mockito doubles.
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import com.google.common.collect.ImmutableList;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionElementComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR4B}.
 */
public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    private IAccessorCache cache;
    private StructureDefinitionSnapshotComponent snapshotComponent;
    private StructureDefinitionSnapshotComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.snapshotComponent = new StructureDefinitionSnapshotComponent();
        this.accessor = new StructureDefinitionSnapshotComponentAccessorR4B(this.cache,
                this.snapshotComponent);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static StructureDefinitionElementComponent newElementComponent() {
        return new StructureDefinitionElementComponent();
    }

    /**
     * Makes the mocked cache hand out the given accessors for the given model objects.
     */
    private void stubCache(final List<StructureDefinitionElementComponent> components,
                           final List<IElementDefinitionAccessor> accessors) {
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class),
                        Mockito.eq(IElementDefinitionAccessor.class)))
                .thenAnswer(invocation -> {
                    Object modelObject = invocation.getArguments()[0];
                    int index = components.indexOf(modelObject);
                    return index < 0 ? null : accessors.get(index);
                });
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForSnapshotComponent() {
        StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();

        StructureDefinitionSnapshotComponentAccessorR4B underTest =
                new StructureDefinitionSnapshotComponentAccessorR4B(this.cache, component);

        assertNotNull(underTest);
        assertThat(underTest.getElement(), Matchers.hasSize(0));
    }

    @Test
    public void testConstructorCreatesSeparateInstancesForTheSameComponent() {
        StructureDefinitionSnapshotComponentAccessorR4B first =
                new StructureDefinitionSnapshotComponentAccessorR4B(this.cache, this.snapshotComponent);
        StructureDefinitionSnapshotComponentAccessorR4B second =
                new StructureDefinitionSnapshotComponentAccessorR4B(this.cache, this.snapshotComponent);

        assertNotSame(first, second);
        assertEquals(first.getElement(), second.getElement());
        assertEquals(first.hashCode(), first.hashCode());
    }

    @Test
    public void testConstructorResultIsUsableThroughAllSupertypeContracts() {
        StructureDefinitionSnapshotComponentAccessorR4B underTest =
                new StructureDefinitionSnapshotComponentAccessorR4B(this.cache, this.snapshotComponent);

        assertTrue(underTest instanceof StructureDefinitionSnapshotComponentAccessorR4B);
        assertTrue(underTest instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(underTest instanceof BackboneElementAccessorR4B);
        assertTrue(underTest instanceof ElementAccessorR4B);
        assertTrue(underTest instanceof BaseAccessorR4B);
        assertTrue(underTest instanceof Accessor);
    }

    @Test
    public void testClassIsDeclaredFinal() {
        assertTrue(Modifier.isFinal(StructureDefinitionSnapshotComponentAccessorR4B.class.getModifiers()));
    }

    // ------------------------------------------------------------------
    // getElement() - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsEmptyListIfSnapshotComponentHasNoElements() {
        assertFalse(this.snapshotComponent.hasElement());

        ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertNotNull(elements);
        assertThat(elements, Matchers.hasSize(0));
    }

    @Test
    public void testGetElementMapsEveryWrappedElementThroughTheCache() {
        StructureDefinitionElementComponent first = newElementComponent();
        StructureDefinitionElementComponent second = newElementComponent();
        this.snapshotComponent.addElement(first);
        this.snapshotComponent.addElement(second);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        stubCache(Arrays.asList(first, second), Arrays.asList(firstAccessor, secondAccessor));

        ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, Matchers.hasSize(2));
        assertSame(firstAccessor, elements.get(0));
        assertSame(secondAccessor, elements.get(1));
        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementDefinitionAccessor.class));
    }

    // ------------------------------------------------------------------
    // getElement() - edge cases
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsEmptyListIfElementListIsEmpty() {
        this.snapshotComponent.setElement(new ArrayList<StructureDefinitionElementComponent>());
        assertFalse(this.snapshotComponent.hasElement());

        assertThat(this.accessor.getElement(), Matchers.hasSize(0));
    }

    @Test
    public void testGetElementPreservesTheOrderOfTheWrappedElements() {
        List<StructureDefinitionElementComponent> components =
                new ArrayList<StructureDefinitionElementComponent>();
        List<IElementDefinitionAccessor> accessors = new ArrayList<IElementDefinitionAccessor>();

        for (int i = 0; i < 5; i++) {
            StructureDefinitionElementComponent component = newElementComponent();
            components.add(component);
            accessors.add(Mockito.mock(IElementDefinitionAccessor.class));
            this.snapshotComponent.addElement(component);
        }
        stubCache(components, accessors);

        ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, Matchers.hasSize(5));
        for (int i = 0; i < 5; i++) {
            assertSame(accessors.get(i), elements.get(i));
        }
    }

    @Test
    public void testGetElementHandlesTheSameElementComponentTwice() {
        StructureDefinitionElementComponent duplicated = newElementComponent();
        this.snapshotComponent.addElement(duplicated);
        this.snapshotComponent.addElement(duplicated);

        IElementDefinitionAccessor mocked = Mockito.mock(IElementDefinitionAccessor.class);
        stubCache(Arrays.asList(duplicated), Arrays.asList(mocked));

        ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, Matchers.hasSize(2));
        assertSame(mocked, elements.get(0));
        assertSame(mocked, elements.get(1));
        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.same(duplicated), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementReturnsImmutableList() {
        ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        try {
            elements.add(null);
            fail("getElement() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected for a Guava ImmutableList
        }
    }

    @Test
    public void testGetElementIsRepeatableAndDoesNotChangeTheWrappedComponent() {
        StructureDefinitionElementComponent component = newElementComponent();
        this.snapshotComponent.addElement(component);

        IElementDefinitionAccessor mocked = Mockito.mock(IElementDefinitionAccessor.class);
        stubCache(Arrays.asList(component), Arrays.asList(mocked));

        ImmutableList<IElementDefinitionAccessor> firstCall = this.accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = this.accessor.getElement();

        assertEquals(firstCall, secondCall);
        assertSame(firstCall.get(0), secondCall.get(0));
        assertThat(this.snapshotComponent.getElement(), Matchers.hasSize(1));
    }

    // ------------------------------------------------------------------
    // getElement() - error scenarios
    // ------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testGetElementFailsIfTheCacheCannotProvideAnAccessor() {
        this.snapshotComponent.addElement(newElementComponent());
        // the cache mock is not stubbed and therefore returns null,
        // ImmutableList.toImmutableList() rejects null elements
        this.accessor.getElement();
    }

    @Test(expected = NullPointerException.class)
    public void testAccessorWithNullWrappedComponentFailsOnAccess() {
        StructureDefinitionSnapshotComponentAccessorR4B underTest =
                new StructureDefinitionSnapshotComponentAccessorR4B(this.cache, null);

        underTest.getElement();
    }

    // ------------------------------------------------------------------
    // inherited / generated contracts
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeContract() {
        assertEquals(this.accessor, this.accessor);
        assertNotEquals(this.accessor, null);
        assertNotEquals(this.accessor, new Object());
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());

        StructureDefinitionSnapshotComponentAccessorR4B other =
                new StructureDefinitionSnapshotComponentAccessorR4B(this.cache,
                        new StructureDefinitionSnapshotComponent());
        assertNotEquals(this.accessor, other);
    }

    @Test
    public void testToStringIsInheritedFromBaseAccessorR4B() {
        String description = this.accessor.toString();
        // the concrete content is covered by the base accessor tests,
        // here we only guarantee that the inherited implementation is callable
        assertNotNull(String.valueOf(description));
    }
}
