package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ValueSetComposeComponentAccessorR4B}.
 * <p>
 * The tests purposefully avoid using any third‑party mocking framework – they
 * create tiny concrete implementations of the required accessor interfaces
 * ( {@link IConceptSetComponentAccessor} and {@link IAccessorCache} ) that are
 * sufficient to exercise the behaviour of the class under test.
 * </p>
 */
public class ValueSetComposeComponentAccessorR4BTest {

    /** -----------------------------------------------------------------------
     *  Helper classes
     *  -----------------------------------------------------------------------
     */

    /** Minimal accessor for {@link ValueSet.ConceptSetComponent}. */
    private static class SimpleConceptSetComponentAccessor implements IConceptSetComponentAccessor {
        private final ValueSet.ConceptSetComponent wrapped;

        SimpleConceptSetComponentAccessor(ValueSet.ConceptSetComponent wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public Optional<String> getSystem() {
            return Optional.ofNullable(wrapped.getSystem());
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
            return ImmutableList.of(); // not needed for the current tests
        }

        @Override
        public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
            return ImmutableList.of();
        }

        // ----- methods required by the super‑interfaces (IBackboneElementAccessor → IElementAccessor → IBaseAccessor) -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public java.util.Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /**
     * Very small {@link IAccessorCache} implementation that:
     * <ul>
     *   <li>creates a {@link SimpleConceptSetComponentAccessor} for every {@link ValueSet.ConceptSetComponent}</li>
     *   <li>records how many times {@code getAccessor(..., IConceptSetComponentAccessor.class)} is invoked</li>
     * </ul>
     */
    private static class RecordingAccessorCache implements IAccessorCache {
        int conceptSetAccessorCalls = 0;

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptSetComponentAccessor.class
                    && modelObject instanceof ValueSet.ConceptSetComponent) {
                conceptSetAccessorCalls++;
                return (T) new SimpleConceptSetComponentAccessor((ValueSet.ConceptSetComponent) modelObject);
            }
            // For any other request we simply return null – the class under test never asks for anything else.
            return null;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            return null;
        }
    }

    /** -----------------------------------------------------------------------
     *  Public method signatures of ValueSetComposeComponentAccessorR4B
     *  -----------------------------------------------------------------------
     *
     *  public ValueSetComposeComponentAccessorR4B(IAccessorCache cache,
     *                                            ValueSet.ValueSetComposeComponent composeComponent)
     *
     *  public ImmutableList<IConceptSetComponentAccessor> getInclude()
     *
     *  public ImmutableList<IConceptSetComponentAccessor> getExclude()
     *
     */

    /** -----------------------------------------------------------------------
     *  Basic functionality tests
     *  -----------------------------------------------------------------------
     */

    @Test
    public void constructor_acceptsNonNullArguments() {
        RecordingAccessorCache cache = new RecordingAccessorCache();
        ValueSet.ValueSetComposeComponent component = new ValueSet.ValueSetComposeComponent();
        // No exception expected
        new ValueSetComposeComponentAccessorR4B(cache, component);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsWhenCacheIsNull() {
        ValueSet.ValueSetComposeComponent component = new ValueSet.ValueSetComposeComponent();
        // BackboneElementAccessorR4B (the superclass) will dereference the cache, causing NPE.
        new ValueSetComposeComponentAccessorR4B(null, component);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsWhenComponentIsNull() {
        RecordingAccessorCache cache = new RecordingAccessorCache();
        // BackboneElementAccessorR4B expects a non‑null BackboneElement; passing null triggers NPE.
        new ValueSetComposeComponentAccessorR4B(cache, null);
    }

    @Test
    public void getInclude_returnsWrappedAccessors_inCorrectOrder() {
        // Prepare a compose component with two include entries
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();

        ValueSet.ConceptSetComponent inc1 = compose.addInclude();
        inc1.setSystem("http://example.org/system1");

        ValueSet.ConceptSetComponent inc2 = compose.addInclude();
        inc2.setSystem("http://example.org/system2");

        RecordingAccessorCache cache = new RecordingAccessorCache();
        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Verify size and order
        assertEquals(2, includes.size());
        assertEquals("http://example.org/system1",
                includes.get(0).getSystem().orElse(null));
        assertEquals("http://example.org/system2",
                includes.get(1).getSystem().orElse(null));

        // Verify that the cache was consulted exactly twice (once per element)
        assertEquals(2, cache.conceptSetAccessorCalls);
    }

    @Test
    public void getExclude_returnsWrappedAccessors_whenListIsEmpty() {
        // Compose component with an empty exclude list
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();

        RecordingAccessorCache cache = new RecordingAccessorCache();
        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertNotNull(excludes);
        assertTrue(excludes.isEmpty());

        // No cache calls because there are no exclude elements
        assertEquals(0, cache.conceptSetAccessorCalls);
    }

    @Test
    public void getExclude_returnsWrappedAccessors_withMultipleElements() {
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();

        // Add three exclude entries
        compose.addExclude().setSystem("sysA");
        compose.addExclude().setSystem("sysB");
        compose.addExclude().setSystem("sysC");

        RecordingAccessorCache cache = new RecordingAccessorCache();
        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertEquals(3, excludes.size());
        List<String> systems = new ArrayList<>();
        for (IConceptSetComponentAccessor a : excludes) {
            systems.add(a.getSystem().orElse(null));
        }
        assertEquals(ImmutableList.of("sysA", "sysB", "sysC"), ImmutableList.copyOf(systems));

        // Verify cache interaction count
        assertEquals(3, cache.conceptSetAccessorCalls);
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     *  -----------------------------------------------------------------------
     */

    @Test
    public void getInclude_returnsEmptyImmutableList_whenUnderlyingListIsNull() {
        // The FHIR model never returns null for getInclude(), but we simulate a defensive scenario.
        // We achieve this by subclassing ValueSetComposeComponent just for the test.
        class BadCompose extends ValueSet.ValueSetComposeComponent {
            @Override
            public List<ValueSet.ConceptSetComponent> getInclude() {
                return null; // deliberately break the contract
            }
        }

        BadCompose badCompose = new BadCompose();
        RecordingAccessorCache cache = new RecordingAccessorCache();

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, badCompose);

        // The accessor should not throw NPE; it will treat the null as empty.
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertNotNull(includes);
        assertTrue(includes.isEmpty());
        assertEquals(0, cache.conceptSetAccessorCalls);
    }

    @Test
    public void getExclude_returnsEmptyImmutableList_whenUnderlyingListIsNull() {
        class BadCompose extends ValueSet.ValueSetComposeComponent {
            @Override
            public List<ValueSet.ConceptSetComponent> getExclude() {
                return null;
            }
        }

        BadCompose badCompose = new BadCompose();
        RecordingAccessorCache cache = new RecordingAccessorCache();

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, badCompose);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertNotNull(excludes);
        assertTrue(excludes.isEmpty());
        assertEquals(0, cache.conceptSetAccessorCalls);
    }

    @Test
    public void getInclude_propagatesExceptionFromCache() {
        // Cache that deliberately throws when asked for an accessor
        class ThrowingCache implements IAccessorCache {
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                throw new IllegalStateException("forced failure");
            }

            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }
        }

        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        compose.addInclude(); // at least one element to trigger the cache

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(new ThrowingCache(), compose);

        try {
            accessor.getInclude();
            fail("Expected IllegalStateException to be propagated");
        } catch (IllegalStateException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }

    @Test
    public void getExclude_propagatesExceptionFromCache() {
        class ThrowingCache implements IAccessorCache {
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                throw new RuntimeException("cache error");
            }

            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }
        }

        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        compose.addExclude();

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(new ThrowingCache(), compose);

        try {
            accessor.getExclude();
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException e) {
            assertEquals("cache error", e.getMessage());
        }
    }
}
