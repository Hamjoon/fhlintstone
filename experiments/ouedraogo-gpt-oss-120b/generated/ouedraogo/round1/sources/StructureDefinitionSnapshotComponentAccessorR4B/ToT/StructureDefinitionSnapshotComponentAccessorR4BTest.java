package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link StructureDefinitionSnapshotComponentAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour when the underlying {@code StructureDefinitionSnapshotComponent}
 *       contains no elements (empty list case).</li>
 *   <li>Correct transformation of model {@code ElementDefinition} objects into
 *       {@link IElementDefinitionAccessor} instances via the supplied {@link IAccessorCache}.</li>
 *   <li>Order preservation and immutability of the returned {@link ImmutableList}.</li>
 *   <li>Interaction with a minimal, real {@link IAccessorCache} implementation
 *       (no Mockito or other mocking frameworks are used).</li>
 * </ul>
 */
public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    /**
     * Minimal {@link IElementDefinitionAccessor} implementation used in the tests.
     * All optional data‑access methods return {@code Optional.empty()} and collections
     * are empty – the only purpose is to be a concrete, type‑safe object that the
     * {@link StructureDefinitionSnapshotComponentAccessorR4B} can return.
     */
    private static final class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {

        private final ElementDefinition elementDefinition;

        DummyElementDefinitionAccessor(ElementDefinition elementDefinition) {
            this.elementDefinition = elementDefinition;
        }

        // ----------------------------------------------------------------------
        // IElementDefinitionAccessor contract – all optional data are empty.
        // ----------------------------------------------------------------------
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }

        // ----------------------------------------------------------------------
        // The remaining methods come from super‑interfaces (IBackboneTypeAccessor,
        // IBackboneElementAccessor, IElementAccessor, IBaseAccessor). For the purpose
        // of these tests they are not required, so they are left with default
        // (unsupported) behaviour.
        // ----------------------------------------------------------------------
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    /**
     * Very small {@link IAccessorCache} implementation that maps a model object
     * to a pre‑registered accessor.  Only the generic {@code getAccessor(Object,T)}
     * method is used by the class under test.
     */
    private static final class SimpleAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> map = new IdentityHashMap<>();

        /** Register a model object together with the accessor that should be returned for it. */
        <T extends IAccessor> void register(Object modelObject, T accessor) {
            map.put(modelObject, accessor);
        }

        @Override public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests – return whatever is stored or null.
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                throw new IllegalArgumentException("No accessor registered for " + modelObject);
            }
            // The test registers only correctly typed accessors, so a cast is safe.
            return (T) accessor;
        }
    }

    /**
     * Helper that creates a {@link StructureDefinitionSnapshotComponent} containing
     * the given {@link ElementDefinition} instances.
     */
    private static StructureDefinitionSnapshotComponent snapshotWithElements(ElementDefinition... elements) {
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        for (ElementDefinition e : elements) {
            snapshot.addElement(e);
        }
        return snapshot;
    }

    /** -----------------------------------------------------------------------
     *  Test 1 – the snapshot component has no elements.
     * ------------------------------------------------------------------------ */
    @Test
    public void getElement_returnsEmptyListWhenNoElementsPresent() {
        // Arrange
        SimpleAccessorCache cache = new SimpleAccessorCache();
        StructureDefinitionSnapshotComponent emptySnapshot = new StructureDefinitionSnapshotComponent();
        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, emptySnapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertNotNull("Result must never be null", result);
        assertTrue("Result must be empty when snapshot has no elements", result.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  Test 2 – snapshot contains several elements and the cache returns matching
     *           accessors.  Verify order preservation and immutability of the list.
     * ------------------------------------------------------------------------ */
    @Test
    public void getElement_returnsAccessorsInSameOrderAndIsImmutable() {
        // Arrange – create three distinct ElementDefinition objects
        ElementDefinition e1 = new ElementDefinition().setId("e1");
        ElementDefinition e2 = new ElementDefinition().setId("e2");
        ElementDefinition e3 = new ElementDefinition().setId("e3");

        // Register a DummyElementDefinitionAccessor for each model element
        SimpleAccessorCache cache = new SimpleAccessorCache();
        cache.register(e1, new DummyElementDefinitionAccessor(e1));
        cache.register(e2, new DummyElementDefinitionAccessor(e2));
        cache.register(e3, new DummyElementDefinitionAccessor(e3));

        StructureDefinitionSnapshotComponent snapshot = snapshotWithElements(e1, e2, e3);
        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – correct size and order
        assertThat(result, hasSize(3));
        assertSame("First accessor must correspond to first element", cache.getAccessor(e1, IElementDefinitionAccessor.class), result.get(0));
        assertSame("Second accessor must correspond to second element", cache.getAccessor(e2, IElementDefinitionAccessor.class), result.get(1));
        assertSame("Third accessor must correspond to third element", cache.getAccessor(e3, IElementDefinitionAccessor.class), result.get(2));

        // Assert – the list is immutable
        try {
            result.add(cache.getAccessor(e1, IElementDefinitionAccessor.class));
            fail("ImmutableList should throw UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            result.remove(0);
            fail("ImmutableList should throw UnsupportedOperationException on remove()");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /** -----------------------------------------------------------------------
     *  Test 3 – cache does not contain an accessor for a present element.
     *           The accessor under test should propagate the IllegalArgumentException
     *           from the cache (this is the defined contract of the cache).
     * ------------------------------------------------------------------------ */
    @Test(expected = IllegalArgumentException.class)
    public void getElement_propagatesExceptionWhenCacheMissingAccessor() {
        // Arrange – one element but we deliberately do NOT register it in the cache
        ElementDefinition missing = new ElementDefinition().setId("missing");
        SimpleAccessorCache cache = new SimpleAccessorCache(); // empty registry

        StructureDefinitionSnapshotComponent snapshot = snapshotWithElements(missing);
        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act – this should throw IllegalArgumentException from SimpleAccessorCache
        accessor.getElement();
    }
}
