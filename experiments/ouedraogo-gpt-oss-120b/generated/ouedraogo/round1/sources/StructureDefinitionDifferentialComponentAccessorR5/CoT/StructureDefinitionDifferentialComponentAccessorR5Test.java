package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionDifferentialComponentAccessorR5Test {

    /** -----------------------------------------------------------------------
     *  Helper classes
     *  --------------------------------------------------------------------- */
    /**
     * Very small stub implementation of {@link IElementDefinitionAccessor}.  All
     * methods return empty {@link Optional}s or empty lists because the tests
     * only need the object identity – they never call the accessor’s own
     * behaviour.
     */
    private static class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {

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
    }

    /**
     * Minimal {@link IAccessorCache} implementation that always returns a new
     * {@link DummyElementDefinitionAccessor} for any model object when the
     * {@code getAccessor(Object, Class)} overload is used.
     */
    private static class DummyAccessorCache implements IAccessorCache {

        @Override public IAccessor getAccessor(Object modelObject) {
            // not used in this test suite
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (IElementDefinitionAccessor.class.equals(accessorType)) {
                return (T) new DummyElementDefinitionAccessor();
            }
            // For any other accessor type we simply return null – this mimics a
            // cache that does not know how to handle the request.
            return null;
        }
    }

    /**
     * Variant of {@link DummyAccessorCache} that deliberately returns {@code null}
     * for the first element, to provoke a {@link NullPointerException} inside the
     * stream mapping of {@link StructureDefinitionDifferentialComponentAccessorR5#getElement()}.
     */
    private static class NullReturningAccessorCache implements IAccessorCache {

        private boolean firstCall = true;

        @Override public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (firstCall) {
                firstCall = false;
                return null; // intentional null to trigger NPE
            }
            if (IElementDefinitionAccessor.class.equals(accessorType)) {
                return (T) new DummyElementDefinitionAccessor();
            }
            return null;
        }
    }

    /** -----------------------------------------------------------------------
     *  1. Public method extraction (for documentation purpose)
     *  --------------------------------------------------------------------- */
    // The class under test declares the following public members:
    //   • StructureDefinitionDifferentialComponentAccessorR5(IAccessorCache, StructureDefinitionDifferentialComponent)
    //   • ImmutableList<IElementDefinitionAccessor> getElement()

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        IAccessorCache cache = new DummyAccessorCache();
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, diff);

        // Basic sanity: the accessor should be non‑null and return an empty list
        // because we have not added any element definitions yet.
        assertNotNull("Accessor instance should not be null", accessor);
        assertThat(accessor.getElement(), is(empty()));
    }

    @Test
    public void testGetElementReturnsEmptyWhenNoElements() {
        IAccessorCache cache = new DummyAccessorCache();
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, diff);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertNotNull("Result list must not be null", result);
        assertTrue("Result list should be empty when differential component has no elements", result.isEmpty());
    }

    @Test
    public void testGetElementReturnsWrappedAccessors() {
        IAccessorCache cache = new DummyAccessorCache();
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();

        // Add two distinct ElementDefinition objects
        ElementDefinition ed1 = new ElementDefinition();
        ed1.setId("ed1");
        ElementDefinition ed2 = new ElementDefinition();
        ed2.setId("ed2");
        diff.addElement(ed1);
        diff.addElement(ed2);

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, diff);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Verify size matches the number of added elements
        assertThat(result, hasSize(2));

        // Verify that each returned accessor is an instance of our dummy accessor
        for (IElementDefinitionAccessor elementAccessor : result) {
            assertThat(elementAccessor, instanceOf(DummyElementDefinitionAccessor.class));
        }
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetElementThrowsNPEWhenCacheReturnsNull() {
        IAccessorCache cache = new NullReturningAccessorCache();
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();

        // Add two elements – the first will trigger the null return from the cache
        diff.addElement(new ElementDefinition().setId("first"));
        diff.addElement(new ElementDefinition().setId("second"));

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, diff);

        try {
            accessor.getElement();
            fail("Expected NullPointerException because cache returned null for an element");
        } catch (NullPointerException e) {
            // Expected path – the stream's map operation dereferences a null accessor
            assertThat(e.getMessage(), anything()); // message is not important
        }
    }

    @Test
    public void testGetElementThrowsNPEWhenDifferentialComponentIsNull() {
        IAccessorCache cache = new DummyAccessorCache();

        // Construct accessor with a null differential component
        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, null);

        try {
            accessor.getElement();
            fail("Expected NullPointerException because the wrapped differentialComponent is null");
        } catch (NullPointerException e) {
            // Expected – the implementation accesses differentialComponent.hasElement()
            assertThat(e.getMessage(), anything());
        }
    }

    @Test
    public void testConstructorAllowsNullCacheButFailsLater() {
        // The constructor itself does not validate the cache; however,
        // calling getElement() should fail with NPE when the cache is used.
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        diff.addElement(new ElementDefinition().setId("elem"));

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(null, diff);

        try {
            accessor.getElement();
            fail("Expected NullPointerException because cache is null");
        } catch (NullPointerException e) {
            // The accessor tries to call getCache().getAccessor(...), leading to NPE.
            assertThat(e.getMessage(), anything());
        }
    }
}
