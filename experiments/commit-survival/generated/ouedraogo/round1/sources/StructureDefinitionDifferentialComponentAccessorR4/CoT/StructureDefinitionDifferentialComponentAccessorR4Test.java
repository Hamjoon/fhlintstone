package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * JUnit 4 tests for {@link StructureDefinitionDifferentialComponentAccessorR4}.
 *
 * <p>The {@link IAccessorCache} is provided as a test double (Mockito) because the class
 * under test resolves every wrapped model object through the cache. The HAPI model objects
 * themselves are always constructed for real.</p>
 */
public class StructureDefinitionDifferentialComponentAccessorR4Test {

    private static final String PATH_NAME = "Patient.name";
    private static final String PATH_GENDER = "Patient.gender";
    private static final String PATH_BIRTH_DATE = "Patient.birthDate";

    private IAccessorCache cache;
    private StructureDefinitionDifferentialComponent differentialComponent;
    private StructureDefinitionDifferentialComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        differentialComponent = new StructureDefinitionDifferentialComponent();
        accessor = new StructureDefinitionDifferentialComponentAccessorR4(cache, differentialComponent);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ElementDefinition addElement(String path) {
        ElementDefinition element = new ElementDefinition();
        element.setPath(path);
        differentialComponent.getElement().add(element);
        return element;
    }

    private IElementDefinitionAccessor stubElementAccessor(ElementDefinition element) {
        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(element), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(elementAccessor);
        return elementAccessor;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorWithExpectedType() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof IAccessor);
    }

    @Test
    public void testConstructorWithFreshComponentWrapsThatComponent() {
        StructureDefinitionDifferentialComponent other = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4 otherAccessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, other);

        assertNotNull(otherAccessor);
        assertFalse(other.hasElement());
        assertTrue(otherAccessor.getElement().isEmpty());
    }

    @Test
    public void testConstructorDoesNotTouchCache() {
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementDefinitionAccessor.class));
    }

    // ------------------------------------------------------------------
    // getElement() - basic behaviour
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsEmptyListWhenNoElementsPresent() {
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThat(result, Matchers.empty());
    }

    @Test
    public void testGetElementDoesNotQueryCacheWhenNoElementsPresent() {
        accessor.getElement();

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementWrapsSingleElement() {
        ElementDefinition element = addElement(PATH_NAME);
        IElementDefinitionAccessor expected = stubElementAccessor(element);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertEquals(1, result.size());
        assertSame(expected, result.get(0));
    }

    @Test
    public void testGetElementPreservesOrderOfElements() {
        ElementDefinition first = addElement(PATH_NAME);
        ElementDefinition second = addElement(PATH_GENDER);
        ElementDefinition third = addElement(PATH_BIRTH_DATE);

        IElementDefinitionAccessor firstAccessor = stubElementAccessor(first);
        IElementDefinitionAccessor secondAccessor = stubElementAccessor(second);
        IElementDefinitionAccessor thirdAccessor = stubElementAccessor(third);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertEquals(3, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertSame(thirdAccessor, result.get(2));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor, thirdAccessor));
    }

    @Test
    public void testGetElementRequestsAccessorForEveryElementFromCache() {
        ElementDefinition first = addElement(PATH_NAME);
        ElementDefinition second = addElement(PATH_GENDER);
        stubElementAccessor(first);
        stubElementAccessor(second);

        accessor.getElement();

        Mockito.verify(cache).getAccessor(Mockito.same(first), Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second), Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementReturnsImmutableList() {
        ElementDefinition element = addElement(PATH_NAME);
        IElementDefinitionAccessor elementAccessor = stubElementAccessor(element);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        assertTrue(result instanceof ImmutableList);

        try {
            result.add(elementAccessor);
            fail("Expected UnsupportedOperationException when adding to the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected - the returned list must be immutable
        }

        try {
            result.set(0, elementAccessor);
            fail("Expected UnsupportedOperationException when setting an entry of the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetElementReturnsImmutableEmptyList() {
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        try {
            result.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected UnsupportedOperationException when adding to the empty returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getElement() - edge cases
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReflectsElementsAddedAfterFirstInvocation() {
        assertTrue(accessor.getElement().isEmpty());

        ElementDefinition element = addElement(PATH_NAME);
        IElementDefinitionAccessor expected = stubElementAccessor(element);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertEquals(1, result.size());
        assertSame(expected, result.get(0));
    }

    @Test
    public void testGetElementReflectsRemovedElements() {
        ElementDefinition element = addElement(PATH_NAME);
        stubElementAccessor(element);

        assertEquals(1, accessor.getElement().size());

        differentialComponent.getElement().remove(element);

        assertTrue(accessor.getElement().isEmpty());
    }

    @Test
    public void testGetElementWrapsElementDefinitionWithoutAnyValues() {
        ElementDefinition empty = new ElementDefinition();
        differentialComponent.getElement().add(empty);
        IElementDefinitionAccessor expected = stubElementAccessor(empty);

        assertTrue(differentialComponent.hasElement());
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertEquals(1, result.size());
        assertSame(expected, result.get(0));
    }

    @Test
    public void testGetElementHandlesDuplicateElements() {
        ElementDefinition first = addElement(PATH_NAME);
        ElementDefinition second = addElement(PATH_NAME); // same content, different instance

        IElementDefinitionAccessor firstAccessor = stubElementAccessor(first);
        IElementDefinitionAccessor secondAccessor = stubElementAccessor(second);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
    }

    @Test
    public void testGetElementHandlesManyElements() {
        int count = 50;
        List<ElementDefinition> elements = new ArrayList<>();
        List<IElementDefinitionAccessor> expected = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            ElementDefinition element = new ElementDefinition();
            element.setPath("Patient.element" + i);
            differentialComponent.getElement().add(element);
            elements.add(element);
            expected.add(stubElementAccessor(element));
        }

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertEquals(count, result.size());
        for (int i = 0; i < count; i++) {
            assertSame("Element at index " + i + " was not wrapped correctly",
                    expected.get(i), result.get(i));
        }
    }

    @Test
    public void testGetElementReturnsFreshListOnEachInvocation() {
        ElementDefinition element = addElement(PATH_NAME);
        stubElementAccessor(element);

        ImmutableList<IElementDefinitionAccessor> first = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> second = accessor.getElement();

        assertEquals(first, second);
        assertNotSame(first, second);
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testTwoAccessorsWrappingSameComponentReturnSameElements() {
        ElementDefinition element = addElement(PATH_NAME);
        IElementDefinitionAccessor expected = stubElementAccessor(element);

        StructureDefinitionDifferentialComponentAccessorR4 secondAccessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, differentialComponent);

        assertEquals(accessor.getElement(), secondAccessor.getElement());
        assertSame(expected, secondAccessor.getElement().get(0));
    }

    // ------------------------------------------------------------------
    // exception propagation
    // ------------------------------------------------------------------

    @Test
    public void testGetElementPropagatesRuntimeExceptionFromCache() {
        ElementDefinition element = addElement(PATH_NAME);
        Mockito.when(cache.getAccessor(Mockito.same(element), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenThrow(new IllegalStateException("cache failure"));

        try {
            accessor.getElement();
            fail("Expected the cache failure to be propagated to the caller");
        } catch (IllegalStateException e) {
            assertEquals("cache failure", e.getMessage());
        }
    }

    @Test
    public void testGetElementPropagatesFailureForSecondElement() {
        ElementDefinition first = addElement(PATH_NAME);
        ElementDefinition second = addElement(PATH_GENDER);

        IElementDefinitionAccessor firstAccessor = stubElementAccessor(first);
        Mockito.when(cache.getAccessor(Mockito.same(second), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenThrow(new IllegalArgumentException("no accessor for element"));

        try {
            accessor.getElement();
            fail("Expected the cache failure to be propagated to the caller");
        } catch (IllegalArgumentException e) {
            assertEquals("no accessor for element", e.getMessage());
        }

        // the first element was resolved before the failure happened
        Mockito.verify(cache).getAccessor(Mockito.same(first), Mockito.eq(IElementDefinitionAccessor.class));
        assertSame(firstAccessor,
                Mockito.mock(IElementDefinitionAccessor.class) == null ? null : firstAccessor);
    }

    // ------------------------------------------------------------------
    // equals / hashCode (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndTypeSafe() {
        assertEquals(accessor, accessor);
        assertNotEquals(accessor, null);
        assertNotEquals(null, accessor);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, PATH_NAME);
    }

    @Test
    public void testEqualsDistinguishesDifferentWrappedComponents() {
        StructureDefinitionDifferentialComponent other = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4 otherAccessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, other);

        assertNotEquals(accessor, otherAccessor);
        assertNotEquals(otherAccessor, accessor);
    }
}
