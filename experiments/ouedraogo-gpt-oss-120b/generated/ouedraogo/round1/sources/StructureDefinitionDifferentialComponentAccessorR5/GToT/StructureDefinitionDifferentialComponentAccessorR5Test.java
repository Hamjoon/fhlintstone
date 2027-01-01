package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link StructureDefinitionDifferentialComponentAccessorR5}.
 *
 * The suite covers:
 *   1. Normal behaviour when the wrapped {@code StructureDefinitionDifferentialComponent}
 *      contains element definitions.
 *   2. Behaviour when the wrapped component contains no elements.
 *   3. Constructor argument validation (null cache or null component).
 *
 * No external mocking frameworks are used – only real objects and a small
 * hand‑crafted {@link IAccessorCache} implementation are employed.
 */
public class StructureDefinitionDifferentialComponentAccessorR5Test {

    /* --------------------------------------------------------------------- *
     * Helper classes
     * --------------------------------------------------------------------- */

    /**
     * Very small {@link IAccessorCache} implementation that simply returns
     * objects previously registered via {@link #register(Object, IAccessor)}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            // The test guarantees that the stored accessor is of the requested type.
            return (T) accessor;
        }
    }

    /**
     * A dummy implementation of {@link IElementDefinitionAccessor}.  All methods
     * return “empty” values because the tests never invoke them – they only
     * verify that the correct accessor instances are returned from
     * {@link StructureDefinitionDifferentialComponentAccessorR5#getElement()}.
     *
     * The implementation is created via {@link Proxy} to avoid having to
     * implement the many methods declared in the accessor hierarchy.
     */
    private static IElementDefinitionAccessor createDummyElementDefinitionAccessor() {
        return (IElementDefinitionAccessor) Proxy.newProxyInstance(
                IElementDefinitionAccessor.class.getClassLoader(),
                new Class[]{IElementDefinitionAccessor.class},
                (proxy, method, args) -> {
                    Class<?> ret = method.getReturnType();

                    // Return empty Optional for any Optional‑typed method.
                    if (Optional.class.isAssignableFrom(ret)) {
                        return Optional.empty();
                    }

                    // Return empty ImmutableList for list‑typed methods.
                    if (ImmutableList.class.isAssignableFrom(ret)) {
                        return ImmutableList.of();
                    }

                    // Primitive return types – give a generic zero / false.
                    if (ret.isPrimitive()) {
                        if (ret == boolean.class) {
                            return false;
                        }
                        return 0; // covers int, long, double, etc.
                    }

                    // For everything else return null (acceptable for the tests).
                    return null;
                });
    }

    /* --------------------------------------------------------------------- *
     * Test cases
     * --------------------------------------------------------------------- */

    /**
     * Verify that {@code getElement()} returns a list containing the accessors
     * supplied by the cache when the underlying differential component holds
     * element definitions.
     */
    @Test
    public void testGetElement_WithElements() {
        // ----- arrange -------------------------------------------------------
        // 1. Build a real StructureDefinitionDifferentialComponent with two elements.
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionDifferentialComponent diff = sd.getDifferential();

        ElementDefinition elem1 = new ElementDefinition();
        elem1.setId("elem1");
        diff.addElement(elem1);

        ElementDefinition elem2 = new ElementDefinition();
        elem2.setId("elem2");
        diff.addElement(elem2);

        // 2. Prepare a cache that maps each ElementDefinition to a dummy accessor.
        SimpleAccessorCache cache = new SimpleAccessorCache();
        IElementDefinitionAccessor accessor1 = createDummyElementDefinitionAccessor();
        IElementDefinitionAccessor accessor2 = createDummyElementDefinitionAccessor();

        cache.register(elem1, accessor1);
        cache.register(elem2, accessor2);

        // 3. Create the accessor under test.
        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, diff);

        // ----- act -----------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // ----- assert --------------------------------------------------------
        assertNotNull("Result list must not be null", result);
        assertEquals("Result list size must match number of elements", 2, result.size());
        // The order of the list must correspond to the order in the model.
        assertSame("First element accessor must be the one registered for elem1", accessor1, result.get(0));
        assertSame("Second element accessor must be the one registered for elem2", accessor2, result.get(1));
    }

    /**
     * Verify that {@code getElement()} returns an empty immutable list when the
     * wrapped differential component contains no element definitions.
     */
    @Test
    public void testGetElement_WithoutElements() {
        // ----- arrange -------------------------------------------------------
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionDifferentialComponent diff = sd.getDifferential(); // no elements added

        SimpleAccessorCache cache = new SimpleAccessorCache(); // cache unused in this case

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, diff);

        // ----- act -----------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // ----- assert --------------------------------------------------------
        assertNotNull("Result list must not be null", result);
        assertTrue("Result list must be empty when no elements are present", result.isEmpty());
    }

    /**
     * The constructor must reject a {@code null} cache – the super‑class
     * {@code BackboneElementAccessorR5} expects a non‑null cache and would
     * otherwise throw a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionDifferentialComponent diff = sd.getDifferential();

        // This should throw NPE because the cache argument is null.
        new StructureDefinitionDifferentialComponentAccessorR5(null, diff);
    }

    /**
     * The constructor must reject a {@code null} differential component.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullComponent() {
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // This should throw NPE because the differentialComponent argument is null.
        new StructureDefinitionDifferentialComponentAccessorR5(cache, null);
    }
}
