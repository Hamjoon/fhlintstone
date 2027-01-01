package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;


import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4.model.StructureDefinition.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link StructureDefinitionSnapshotComponentAccessorR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor behaviour.</li>
 *   <li>Normal operation of {@code getElement()} when the snapshot has no elements.</li>
 *   <li>Normal operation of {@code getElement()} when the snapshot contains element definitions.</li>
 *   <li>Immutability of the returned {@link ImmutableList}.</li>
 *   <li>Edge‑case handling such as a {@code null} cache.</li>
 * </ul>
 *
 * No external mocking frameworks are used – a very small concrete implementation of
 * {@link IAccessorCache} is provided that returns a dynamic‑proxy implementing
 * {@link IElementDefinitionAccessor}.  This satisfies the “real objects” requirement
 * while keeping the test code concise.
 */
public class StructureDefinitionSnapshotComponentAccessorR4Test {

    /** Simple {@link IAccessorCache} that returns a proxy for {@link IElementDefinitionAccessor}. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // The only accessor type we need to support for the tests is
            // IElementDefinitionAccessor.  For any other type we return null.
            if (IElementDefinitionAccessor.class.isAssignableFrom(accessorType)) {
                InvocationHandler handler = new ElementDefinitionInvocationHandler();
                Object proxy = Proxy.newProxyInstance(
                        accessorType.getClassLoader(),
                        new Class[]{accessorType},
                        handler);
                return (T) proxy;
            }
            return null;
        }

        /** InvocationHandler that returns sensible “empty” values for the methods of
         * {@link IElementDefinitionAccessor}. */
        private static class ElementDefinitionInvocationHandler implements InvocationHandler {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                Class<?> returnType = method.getReturnType();

                // All accessor methods return Optional, ImmutableList or simple types.
                if (returnType.equals(Optional.class)) {
                    return Optional.empty();
                }
                if (returnType.equals(ImmutableList.class)) {
                    return ImmutableList.of();
                }
                if (returnType.isPrimitive()) {
                    // primitives are not used by the accessor, but return default values anyway.
                    if (returnType.equals(boolean.class)) {
                        return false;
                    }
                    if (returnType.equals(int.class) || returnType.equals(long.class)
                            || returnType.equals(short.class) || returnType.equals(byte.class)) {
                        return 0;
                    }
                    if (returnType.equals(char.class)) {
                        return '\0';
                    }
                }
                // For any other reference type return null.
                return null;
            }
        }
    }

    /** Helper to create an empty {@link StructureDefinitionSnapshotComponent}. */
    private StructureDefinitionSnapshotComponent emptySnapshot() {
        return new StructureDefinitionSnapshotComponent();
    }

    /** Helper to create a snapshot containing a single {@link ElementDefinition}. */
    private StructureDefinitionSnapshotComponent snapshotWithOneElement() {
        StructureDefinitionSnapshotComponent snap = new StructureDefinitionSnapshotComponent();
        ElementDefinition element = new ElementDefinition();
        element.setId("elem-1");
        snap.addElement(element);
        return snap;
    }

    /** --------------------------------------------------------------------- *
     *  Test 1 – constructor creates an accessor without throwing.               *
     *  --------------------------------------------------------------------- */
    @Test
    public void constructorCreatesInstance() {
        IAccessorCache cache = new SimpleAccessorCache();
        StructureDefinitionSnapshotComponent snap = emptySnapshot();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, snap);

        assertNotNull("Accessor instance should not be null", accessor);
    }

    /** --------------------------------------------------------------------- *
     *  Test 2 – getElement() returns an empty immutable list when the snapshot
     *  contains no elements.                                                    *
     *  --------------------------------------------------------------------- */
    @Test
    public void getElementReturnsEmptyListWhenNoElements() {
        IAccessorCache cache = new SimpleAccessorCache();
        StructureDefinitionSnapshotComponent snap = emptySnapshot();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, snap);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertNotNull("Result list must not be null", result);
        assertTrue("Result list should be empty", result.isEmpty());

        // Verify immutability – the Guava ImmutableList throws UnsupportedOperationException
        // on any mutating operation.
        try {
            result.add(null);
            fail("ImmutableList should throw UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /** --------------------------------------------------------------------- *
     *  Test 3 – getElement() returns a list wrapping each element definition
     *  with an {@link IElementDefinitionAccessor}.                              *
     *  --------------------------------------------------------------------- */
    @Test
    public void getElementWrapsElementsCorrectly() {
        IAccessorCache cache = new SimpleAccessorCache();
        StructureDefinitionSnapshotComponent snap = snapshotWithOneElement();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, snap);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertNotNull("Result list must not be null", result);
        assertEquals("Result list should contain exactly one accessor", 1, result.size());

        IElementDefinitionAccessor elementAccessor = result.get(0);
        assertNotNull("Wrapped accessor must not be null", elementAccessor);
        assertTrue("Wrapped accessor should be an instance of IElementDefinitionAccessor",
                elementAccessor instanceof IElementDefinitionAccessor);
    }

    /** --------------------------------------------------------------------- *
     *  Test 4 – edge case: passing a {@code null} cache.  The accessor itself
     *  can be constructed, but invoking {@code getElement()} should result in an
     *  NPE because the cache is dereferenced.                                   *
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void getElementThrowsWhenCacheIsNull() {
        StructureDefinitionSnapshotComponent snap = snapshotWithOneElement();

        // Intentionally pass null for the cache.
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(null, snap);

        // This call dereferences the cache and must throw NPE.
        accessor.getElement();
    }

    /** --------------------------------------------------------------------- *
     *  Test 5 – edge case: passing a {@code null} snapshot component.  The
     *  constructor should throw a NullPointerException immediately because the
     *  superclass constructor will attempt to use the supplied component.
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructorThrowsWhenSnapshotIsNull() {
        IAccessorCache cache = new SimpleAccessorCache();

        // The superclass (BackboneElementAccessorR4) forwards the snapshot to
        // ElementAccessorR4 which expects a non‑null BackboneElement; the FHIR
        // model will cause NPE.  We assert that behaviour here.
        new StructureDefinitionSnapshotComponentAccessorR4(cache, null);
    }
}
