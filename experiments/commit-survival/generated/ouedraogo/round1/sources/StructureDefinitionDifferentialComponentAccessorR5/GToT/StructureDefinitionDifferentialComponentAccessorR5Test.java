/*
 * Test suite for StructureDefinitionDifferentialComponentAccessorR5.
 *
 * The tests only use the public API of the class under test and of the listed
 * dependency signatures. Library interfaces (IAccessorCache, IElementDefinitionAccessor, ...)
 * are neither mocked nor implemented; only real HAPI R5 model objects are constructed.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR5}.
 *
 * <p>Covered members:</p>
 * <ul>
 *     <li>{@code StructureDefinitionDifferentialComponentAccessorR5(IAccessorCache, StructureDefinitionDifferentialComponent)}</li>
 *     <li>{@code ImmutableList<IElementDefinitionAccessor> getElement()}</li>
 *     <li>inherited smoke test for {@code toString()}</li>
 * </ul>
 */
public class StructureDefinitionDifferentialComponentAccessorR5Test {

    /**
     * The public API exposes no concrete {@link IAccessorCache}, therefore the tests drive
     * exactly those code paths that never dereference the cache.
     */
    private static final IAccessorCache NO_CACHE = null;

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Creates a differential component holding {@code elementCount} (possibly zero) elements. */
    private static StructureDefinitionDifferentialComponent newComponent(final int elementCount) {
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        for (int i = 0; i < elementCount; i++) {
            component.addElement(new StructureDefinitionDifferentialComponent.ElementDefinitionComponent());
        }
        return component;
    }

    private static StructureDefinitionDifferentialComponentAccessorR5 newAccessor(
            final StructureDefinitionDifferentialComponent component) {
        return new StructureDefinitionDifferentialComponentAccessorR5(NO_CACHE, component);
    }

    // ------------------------------------------------------------------
    // 1) constructor
    // ------------------------------------------------------------------

    /**
     * Happy path: a real component is wrapped and the resulting object occupies the
     * complete accessor hierarchy up to {@link IAccessor}.
     */
    @Test
    public void constructorShouldWrapGivenDifferentialComponent() {
        final StructureDefinitionDifferentialComponent component = newComponent(0);

        final StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(component);

        assertNotNull("The accessor must be created", accessor);
        assertTrue("Must implement the differential component accessor",
                accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue("Must implement the backbone element accessor",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("Must implement the element accessor", accessor instanceof IElementAccessor);
        assertTrue("Must implement the base accessor", accessor instanceof IBaseAccessor);
        assertTrue("Must implement the root accessor", accessor instanceof IAccessor);
    }

    /**
     * Construction is lazy: wrapping a component that already contains elements must not
     * resolve any element accessors (and therefore must not need a usable cache).
     */
    @Test
    public void constructorShouldAcceptComponentAlreadyContainingElements() {
        final StructureDefinitionDifferentialComponent component = newComponent(2);
        assertTrue("Precondition: the component really carries elements", component.hasElement());

        final StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(component);

        assertNotNull("Construction must not eagerly resolve element accessors", accessor);
        assertTrue("The wrapped component must stay untouched", component.hasElement());
    }

    // ------------------------------------------------------------------
    // 2) getElement() - typical use cases
    // ------------------------------------------------------------------

    /**
     * Typical case: the differential component has no elements at all, so the
     * {@code else}-branch of the implementation must yield an empty, non-null list.
     */
    @Test
    public void getElementShouldReturnEmptyListWhenComponentHasNoElements() {
        final StructureDefinitionDifferentialComponent component = newComponent(0);
        assertFalse("Precondition: no elements present", component.hasElement());

        final ImmutableList<IElementDefinitionAccessor> elements = newAccessor(component).getElement();

        assertNotNull("getElement() must never return null", elements);
        assertTrue("The list must be empty", elements.isEmpty());
        assertThat(elements.size(), equalTo(0));
    }

    /**
     * The accessor is a pure reader: repeated calls return equivalent results and do not
     * modify the wrapped model.
     */
    @Test
    public void getElementShouldBeRepeatableAndSideEffectFree() {
        final StructureDefinitionDifferentialComponent component = newComponent(0);
        final StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(component);

        final ImmutableList<IElementDefinitionAccessor> first = accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = accessor.getElement();

        assertNotNull(first);
        assertNotNull(second);
        assertEquals("Repeated calls must deliver the same result", first, second);
        assertThat(second.size(), equalTo(0));
        assertFalse("The wrapped component must not gain elements", component.hasElement());
    }

    /**
     * The accessor must be usable through its interface type without any change of behaviour.
     */
    @Test
    public void getElementShouldBehaveIdenticallyThroughTheInterfaceType() {
        final IStructureDefinitionDifferentialComponentAccessor accessor = newAccessor(newComponent(0));

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertThat(elements.size(), equalTo(0));
    }

    // ------------------------------------------------------------------
    // 3) getElement() - edge cases and error scenarios
    // ------------------------------------------------------------------

    /**
     * Edge case: the contract promises an {@link ImmutableList}; mutating attempts must fail.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void getElementShouldReturnAnImmutableList() {
        final List<IElementDefinitionAccessor> elements = newAccessor(newComponent(0)).getElement();

        elements.add(null);
    }

    /**
     * Error scenario: when elements exist, the implementation dereferences the cache to map
     * every element onto an {@link IElementDefinitionAccessor}. Without a usable cache the
     * resulting {@link NullPointerException} must propagate to the caller (it must not be
     * swallowed and must not yield a partially built list).
     */
    @Test
    public void getElementShouldPropagateFailureWhenNoCacheIsAvailable() {
        final StructureDefinitionDifferentialComponent component = newComponent(1);
        final StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(component);

        try {
            final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
            fail("Expected a NullPointerException, but got a list of size " + elements.size());
        } catch (final NullPointerException expected) {
            assertNotNull("The failure must be reported to the caller", expected);
        }
    }

    // ------------------------------------------------------------------
    // 4) object contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    /**
     * Only the guarantees that follow from the shown source are asserted: reflexivity,
     * inequality against foreign objects / {@code null}, and a stable hash code.
     * Cross-instance equality is intentionally not asserted, because the inherited
     * {@code super.equals(..)} contract is not part of the visible API.
     */
    @Test
    public void objectContractShouldAtLeastBeReflexiveAndStable() {
        final StructureDefinitionDifferentialComponent component = newComponent(1);
        final StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(component);

        assertEquals("equals must be reflexive", accessor, accessor);

        final int firstHash = accessor.hashCode();
        assertEquals("hashCode must be stable", firstHash, accessor.hashCode());

        assertNotEquals("An accessor is never equal to null", accessor, null);
        assertNotEquals("An accessor is never equal to a foreign object", accessor, "not an accessor");
        assertNotEquals("Wrappers around different components are different objects",
                newAccessor(component), newAccessor(newComponent(1)));
    }

    /**
     * Smoke test for the inherited {@code toString()} of the accessor chain.
     */
    @Test
    public void toStringShouldNeverReturnNull() {
        final StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(newComponent(0));

        assertNotNull("toString() must never be null", accessor.toString());
    }
}
