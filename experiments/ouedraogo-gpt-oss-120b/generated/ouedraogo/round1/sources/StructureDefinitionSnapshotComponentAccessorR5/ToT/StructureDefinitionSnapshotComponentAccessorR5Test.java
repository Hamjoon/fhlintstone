package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link StructureDefinitionSnapshotComponentAccessorR5}.
 *
 * <p>The tests cover the two logical branches of {@code getElement()}:
 *
 * <ul>
 *   <li>when the wrapped {@code StructureDefinitionSnapshotComponent} contains
 *       element definitions, the accessor must return an {@link ImmutableList}
 *       of the corresponding {@link IElementDefinitionAccessor} instances
 *       obtained from the {@link IAccessorCache};
 *   </li>
 *   <li>when the component has no elements, an empty immutable list must be
 *       returned.</li>
 * </ul>
 *
 * <p>Additional edge‑case tests verify that the constructor rejects a {@code null}
 * snapshot component (a {@link NullPointerException} is expected) and that the
 * accessor behaves correctly when the cache does not contain an entry for a
 * model object (the resulting list will contain {@code null} entries – this is
 * the behaviour of the production code, and the test asserts it).</p>
 */
public class StructureDefinitionSnapshotComponentAccessorR5Test {

    /**
     * Minimal, in‑memory implementation of {@link IAccessorCache}.  It stores a
     * mapping from model objects to their corresponding {@link IAccessor}
     * instances and returns them on demand.
     */
    private static final class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        /** Register a model object together with its accessor. */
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
            return (T) map.get(modelObject);
        }
    }

    /**
     * Creates a dummy {@link IElementDefinitionAccessor} using a dynamic proxy.
     * All methods return sensible defaults (empty {@link Optional},
     * empty {@link ImmutableList}, {@code null} or {@code false} as appropriate).
     *
     * @return a proxy implementing {@link IElementDefinitionAccessor}
     */
    private static IElementDefinitionAccessor createDummyElementDefinitionAccessor() {
        InvocationHandler handler = (proxy, method, args) -> {
            Class<?> returnType = method.getReturnType();
            if (returnType.equals(Optional.class)) {
                return Optional.empty();
            }
            if (returnType.equals(ImmutableList.class)) {
                return ImmutableList.of();
            }
            if (returnType.equals(boolean.class) || returnType.equals(Boolean.class)) {
                return false;
            }
            if (returnType.isPrimitive()) {
                // primitives other than boolean default to zero
                return 0;
            }
            // for any other reference type return null
            return null;
        };
        return (IElementDefinitionAccessor) Proxy.newProxyInstance(
                StructureDefinitionSnapshotComponentAccessorR5Test.class.getClassLoader(),
                new Class[]{IElementDefinitionAccessor.class},
                handler);
    }

    /*** --------------------------------------------------------------------- ***/
    /***                     NORMAL (has‑elements) scenario                    ***/
    /*** --------------------------------------------------------------------- ***/

    @Test
    public void getElement_returnsAccessorsWhenElementsExist() {
        // --- arrange ---------------------------------------------------------
        // 1. Build a real FHIR snapshot component with two element definitions.
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        ElementDefinition elem1 = new ElementDefinition();
        elem1.setId("elem1");
        ElementDefinition elem2 = new ElementDefinition();
        elem2.setId("elem2");

        // the FHIR API provides {@code addElement} – if it is not present we
        // fall back to the public {@code getElement().add(...)} pattern.
        snapshot.addElement(elem1);
        snapshot.addElement(elem2);

        // 2. Prepare a cache that knows how to turn the model objects into
        //    accessors.
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IElementDefinitionAccessor accessor1 = createDummyElementDefinitionAccessor();
        IElementDefinitionAccessor accessor2 = createDummyElementDefinitionAccessor();

        cache.register(elem1, accessor1);
        cache.register(elem2, accessor2);

        // 3. Create the accessor under test.
        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshot);

        // --- act -------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // --- assert ----------------------------------------------------------
        assertNotNull("Result must never be null", result);
        assertEquals("Exactly two accessors should be returned", 2, result.size());
        // order is preserved – the stream uses the original list order
        assertSame("First accessor must be the one registered for elem1", accessor1, result.get(0));
        assertSame("Second accessor must be the one registered for elem2", accessor2, result.get(1));
    }

    /*** --------------------------------------------------------------------- ***/
    /***                     EDGE (no‑elements) scenario                       ***/
    /*** --------------------------------------------------------------------- ***/

    @Test
    public void getElement_returnsEmptyListWhenNoElements() {
        // --- arrange ---------------------------------------------------------
        StructureDefinitionSnapshotComponent emptySnapshot = new StructureDefinitionSnapshotComponent();
        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, emptySnapshot);

        // --- act -------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // --- assert ----------------------------------------------------------
        assertNotNull("Result must never be null", result);
        assertTrue("Result must be empty when the component has no elements", result.isEmpty());
    }

    /*** --------------------------------------------------------------------- ***/
    /***                     ERROR (null snapshot) scenario                    ***/
    /*** --------------------------------------------------------------------- ***/

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPEWhenSnapshotIsNull() {
        // The superclass constructor expects a non‑null BackboneElement.
        // Passing {@code null} should cause a NPE (the JDK throws it before any
        // user code runs because the argument is dereferenced in the super‑call).
        new StructureDefinitionSnapshotComponentAccessorR5(new SimpleAccessorCache(), null);
    }

    /*** --------------------------------------------------------------------- ***/
    /***                     EDGE (missing cache entry) scenario               ***/
    /*** --------------------------------------------------------------------- ***/

    @Test
    public void getElement_includesNullWhenCacheHasNoEntry() {
        // This test demonstrates the current implementation's behaviour
        // when the cache does not contain a mapping for a model object.
        // The method will collect a {@code null} into the resulting list.

        // --- arrange ---------------------------------------------------------
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        ElementDefinition elem = new ElementDefinition();
        elem.setId("lonely");
        snapshot.addElement(elem); // one element, but we will NOT register it

        SimpleAccessorCache cache = new SimpleAccessorCache(); // empty cache

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshot);

        // --- act -------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // --- assert ----------------------------------------------------------
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull("When the cache lacks an entry, the list contains null", result.get(0));
    }
}
