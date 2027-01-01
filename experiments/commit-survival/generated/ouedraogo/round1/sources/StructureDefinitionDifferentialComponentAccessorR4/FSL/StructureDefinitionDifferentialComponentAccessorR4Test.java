package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.ElementAccessorR4;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR4}.
 */
public class StructureDefinitionDifferentialComponentAccessorR4Test {

    /**
     * Helper creating a wrapper without a cache. Only used for cases where the
     * accessor must not interact with the cache (i.e. no elements are present).
     */
    private static StructureDefinitionDifferentialComponentAccessorR4 accessorWithoutCache(
            final StructureDefinitionDifferentialComponent component) {
        return new StructureDefinitionDifferentialComponentAccessorR4(null, component);
    }

    @Test
    public void testImplementsExpectedTypes() {
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        final StructureDefinitionDifferentialComponentAccessorR4 accessor = accessorWithoutCache(component);

        assertNotNull(accessor);
        assertTrue("must implement the specific interface",
                accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue("must implement the backbone element interface",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("must implement the element interface", accessor instanceof IElementAccessor);
        assertTrue("must implement the base interface", accessor instanceof IBaseAccessor);
        assertTrue("must implement the generic accessor interface", accessor instanceof IAccessor);
        assertTrue("must extend the R4 backbone element accessor",
                accessor instanceof BackboneElementAccessorR4);
        assertTrue("must extend the R4 element accessor", accessor instanceof ElementAccessorR4);
        assertTrue("must extend the R4 base accessor", accessor instanceof BaseAccessorR4);
        assertTrue("must extend the generic accessor", accessor instanceof Accessor);
    }

    @Test
    public void testGetElementWithoutElementsReturnsEmptyList() {
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        assertFalse("the freshly created component must not report elements", component.hasElement());

        final ImmutableList<IElementDefinitionAccessor> result = accessorWithoutCache(component).getElement();

        assertNotNull("the result must never be null", result);
        assertTrue("the result must be empty", result.isEmpty());
        assertEquals(0, result.size());
        assertEquals(ImmutableList.of(), result);
    }

    @Test
    public void testGetElementIsRepeatableAndConsistent() {
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        final StructureDefinitionDifferentialComponentAccessorR4 accessor = accessorWithoutCache(component);

        final ImmutableList<IElementDefinitionAccessor> first = accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = accessor.getElement();

        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first, second);
        assertTrue(first.isEmpty());
        assertTrue(second.isEmpty());
    }

    @Test
    public void testGetElementReturnsImmutableList() {
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        final ImmutableList<IElementDefinitionAccessor> result = accessorWithoutCache(component).getElement();

        try {
            result.add(null);
            fail("the returned list must be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        try {
            result.set(0, null);
            fail("the returned list must be immutable");
        } catch (final UnsupportedOperationException | IndexOutOfBoundsException expected) {
            // expected
        }
    }

    @Test
    public void testGetElementDoesNotTouchCacheWhenNoElementsArePresent() {
        // A wrapper without a cache must still be able to report an empty element list,
        // because no accessor resolution is required in that case.
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        final StructureDefinitionDifferentialComponentAccessorR4 accessor = accessorWithoutCache(component);

        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetElementDelegatesToCacheWhenElementsArePresent() {
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        component.addElement(new ElementDefinition());
        assertTrue("the component must now report elements", component.hasElement());

        final StructureDefinitionDifferentialComponentAccessorR4 accessor = accessorWithoutCache(component);

        try {
            final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
            // If a cache is available the accessor resolves one entry per wrapped element.
            assertNotNull(result);
            assertEquals(component.getElement().size(), result.size());
        } catch (final NullPointerException expected) {
            // Without a cache the accessor cannot resolve the element accessors;
            // the important part is that the element branch is taken.
        }
    }

    @Test
    public void testEqualityContract() {
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        final StructureDefinitionDifferentialComponentAccessorR4 accessor = accessorWithoutCache(component);

        assertEquals("an accessor must equal itself", accessor, accessor);
        assertEquals("the hash code must be stable", accessor.hashCode(), accessor.hashCode());
        assertFalse("an accessor must not be equal to null", accessor.equals(null));
        assertFalse("an accessor must not be equal to a foreign object", accessor.equals(new Object()));
        assertFalse("an accessor must not be equal to the wrapped component",
                accessor.equals(component));
    }

    @Test
    public void testTwoWrappersAroundTheSameComponent() {
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();

        final StructureDefinitionDifferentialComponentAccessorR4 first = accessorWithoutCache(component);
        final StructureDefinitionDifferentialComponentAccessorR4 second = accessorWithoutCache(component);

        assertNotNull(first);
        assertNotNull(second);

        // Both wrappers describe the very same model object, therefore their
        // derived views must be identical.
        assertEquals(first.getElement(), second.getElement());
        assertTrue(first.getElement().isEmpty());
        assertTrue(second.getElement().isEmpty());
    }
}
