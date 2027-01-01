package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Modifier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR4}.
 *
 * <p>The FHIR model objects ({@code StructureDefinitionDifferentialComponent},
 * {@code ElementDefinition}) are always real instances produced by their public
 * constructors. Only {@link IAccessorCache} – an interface for which this library
 * publishes no implementation – is replaced by a Mockito double.</p>
 */
public class StructureDefinitionDifferentialComponentAccessorR4Test {

    private IAccessorCache cache;
    private StructureDefinitionDifferentialComponent component;
    private StructureDefinitionDifferentialComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        component = new StructureDefinitionDifferentialComponent();
        accessor = new StructureDefinitionDifferentialComponentAccessorR4(cache, component);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    /**
     * Typical use case: the constructor must wrap the component and expose the
     * complete accessor interface hierarchy (and the accessor chain of the R4 model).
     */
    @Test
    public void constructorWrapsComponentAndExposesFullInterfaceHierarchy() {
        assertNotNull(accessor);
        assertTrue("must implement the differential component accessor contract",
                accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue("must be a backbone element accessor",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("must be an element accessor", accessor instanceof IElementAccessor);
        assertTrue("must be a base accessor", accessor instanceof IBaseAccessor);
        assertTrue("must extend the R4 backbone element accessor",
                accessor instanceof BackboneElementAccessorR4);
        assertTrue("must extend the R4 element accessor", accessor instanceof ElementAccessorR4);
        assertTrue("must extend the R4 base accessor", accessor instanceof BaseAccessorR4);
        assertTrue("must extend the common accessor", accessor instanceof Accessor);
    }

    /**
     * Structural contract: the class is declared final, i.e. it cannot be extended
     * and therefore cannot be substituted in the accessor hierarchy.
     */
    @Test
    public void accessorClassIsFinal() {
        assertTrue("the accessor must be declared final",
                Modifier.isFinal(StructureDefinitionDifferentialComponentAccessorR4.class.getModifiers()));
        assertFalse("the accessor must not be an interface",
                StructureDefinitionDifferentialComponentAccessorR4.class.isInterface());
    }

    // ------------------------------------------------------------------
    // getElement() - empty branch
    // ------------------------------------------------------------------

    /**
     * Edge case: a differential component without any {@code element} entries must
     * yield an empty (but never null) list, without ever touching the cache.
     */
    @Test
    public void getElementReturnsEmptyImmutableListWhenComponentHasNoElements() {
        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull("getElement() must never return null", elements);
        assertTrue("a fresh component has no elements", elements.isEmpty());
        assertThat(elements, hasSize(0));

        // the guard clause must short-circuit: no lookup may happen
        Mockito.verifyNoMoreInteractions(cache);
    }

    /**
     * Edge case: the returned empty list is a Guava ImmutableList, hence immutable.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void getElementEmptyResultIsImmutable() {
        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        elements.add(null);
    }

    // ------------------------------------------------------------------
    // getElement() - mapping branch
    // ------------------------------------------------------------------

    /**
     * Typical use case: exactly one element entry is mapped to its own accessor.
     */
    @Test
    public void getElementWrapsSingleElementWithItsOwnAccessor() {
        ElementDefinition name = newElementDefinition("Patient.name");
        component.addElement(name);

        IElementDefinitionAccessor nameAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(name, IElementDefinitionAccessor.class)).thenReturn(nameAccessor);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, hasSize(1));
        assertSame(nameAccessor, elements.get(0));
        Mockito.verify(cache).getAccessor(name, IElementDefinitionAccessor.class);
    }

    /**
     * Typical use case: several element entries are mapped one-to-one and the
     * original order of the differential component is preserved.
     */
    @Test
    public void getElementPreservesOrderOfAllWrappedElements() {
        ElementDefinition first = newElementDefinition("Patient.name");
        ElementDefinition second = newElementDefinition("Patient.gender");
        ElementDefinition third = newElementDefinition("Patient.birthDate");
        component.addElement(first);
        component.addElement(second);
        component.addElement(third);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor thirdAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(cache.getAccessor(first, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(third, IElementDefinitionAccessor.class)).thenReturn(thirdAccessor);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, hasSize(3));
        assertSame("first differential element must map to the first accessor", firstAccessor, elements.get(0));
        assertSame("second differential element must map to the second accessor", secondAccessor, elements.get(1));
        assertSame("third differential element must map to the third accessor", thirdAccessor, elements.get(2));

        Mockito.verify(cache).getAccessor(first, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(second, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(third, IElementDefinitionAccessor.class);
    }

    /**
     * Behavioural contract: the wrapper reads through to the wrapped model, so
     * elements added after construction show up on the next call.
     */
    @Test
    public void getElementReflectsElementsAddedAfterConstruction() {
        IElementDefinitionAccessor sharedAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ElementDefinition.class),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(sharedAccessor);

        assertTrue("nothing wrapped yet", accessor.getElement().isEmpty());

        component.addElement(newElementDefinition("Patient.telecom"));

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        assertThat(elements, hasSize(1));
        assertSame(sharedAccessor, elements.get(0));
    }

    /**
     * The accessor caches nothing internally: every invocation delegates again.
     */
    @Test
    public void getElementDelegatesToTheCacheOnEveryInvocation() {
        ElementDefinition identifier = newElementDefinition("Patient.identifier");
        component.addElement(identifier);

        IElementDefinitionAccessor identifierAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(identifier, IElementDefinitionAccessor.class)).thenReturn(identifierAccessor);

        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        assertNotNull(firstCall);
        assertEquals(firstCall, secondCall);
        assertSame(identifierAccessor, firstCall.get(0));
        assertSame(identifierAccessor, secondCall.get(0));
        Mockito.verify(cache, Mockito.times(2)).getAccessor(identifier, IElementDefinitionAccessor.class);
    }

    // ------------------------------------------------------------------
    // error scenarios
    // ------------------------------------------------------------------

    /**
     * Error scenario: if the cache cannot provide an accessor for a wrapped element,
     * Guava's ImmutableList.toImmutableList() rejects the null and the call fails loudly
     * instead of silently producing a broken list.
     */
    @Test
    public void getElementFailsWhenCacheProvidesNoAccessor() {
        component.addElement(newElementDefinition("Patient.name"));
        // no stubbing -> the cache returns null for the requested accessor

        try {
            accessor.getElement();
            fail("expected a NullPointerException because the cache returned no accessor");
        } catch (NullPointerException expected) {
            // documented failure mode of ImmutableList.toImmutableList()
        }
    }

    /**
     * Error scenario: a cache that blows up while resolving an element accessor must not
     * be swallowed by the wrapper – the original failure propagates unchanged.
     */
    @Test
    public void getElementPropagatesCacheFailures() {
        final ElementDefinition broken = newElementDefinition("Patient.name");
        component.addElement(broken);

        Mockito.when(cache.getAccessor(broken, IElementDefinitionAccessor.class))
                .thenThrow(new IllegalStateException("accessor resolution failed"));

        try {
            accessor.getElement();
            fail("expected the cache failure to propagate");
        } catch (IllegalStateException expected) {
            assertEquals("accessor resolution failed", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Creates a real {@link ElementDefinition}. Distinct paths are used so that the
     * model instances are not content-equal to each other (HAPI equals() compares
     * the whole element content), which keeps Mockito stubbing unambiguous.
     */
    private static ElementDefinition newElementDefinition(String path) {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(path);
        return elementDefinition;
    }
}
