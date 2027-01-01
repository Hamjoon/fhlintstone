package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ValueSetComposeComponentAccessorR4BTest {

    /**
     * Minimal {@link IAccessorCache} implementation used by the tests.
     * It creates a dummy {@link IConceptSetComponentAccessor} for every
     * {@link ValueSet.ConceptSetComponent} it receives.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not required for the tests.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptSetComponentAccessor.class) {
                return (T) new DummyConceptSetComponentAccessor((ValueSet.ConceptSetComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /**
     * Very small concrete implementation of {@link IConceptSetComponentAccessor}.
     * All collection‑returning methods return empty immutable lists and all
     * optional‑returning methods return {@link Optional#empty()}.
     */
    private static class DummyConceptSetComponentAccessor implements IConceptSetComponentAccessor {
        final ValueSet.ConceptSetComponent component;

        DummyConceptSetComponentAccessor(ValueSet.ConceptSetComponent component) {
            this.component = component;
        }

        @Override
        public Optional<String> getSystem() {
            return Optional.ofNullable(component.getSystem());
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
            return ImmutableList.of();
        }

        // ----- IBackboneElementAccessor / IElementAccessor / IBaseAccessor methods -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /*** 1. Empty include / exclude collections ***********************************************/

    @Test
    public void getInclude_returnsEmptyImmutableListWhenNoIncludes() {
        ValueSet valueSet = new ValueSet(); // compose component is empty by default
        IAccessorCache cache = new SimpleAccessorCache();

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, valueSet.getCompose());

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertNotNull(includes);
        assertTrue(includes.isEmpty());

        // ImmutableList must be unmodifiable
        try {
            includes.add(new DummyConceptSetComponentAccessor(null));
            fail("Expected UnsupportedOperationException because the list is immutable");
        } catch (UnsupportedOperationException expected) {
            // OK
        }
    }

    @Test
    public void getExclude_returnsEmptyImmutableListWhenNoExcludes() {
        ValueSet valueSet = new ValueSet();
        IAccessorCache cache = new SimpleAccessorCache();

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, valueSet.getCompose());

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertNotNull(excludes);
        assertTrue(excludes.isEmpty());

        // ImmutableList must be unmodifiable
        try {
            excludes.add(new DummyConceptSetComponentAccessor(null));
            fail("Expected UnsupportedOperationException because the list is immutable");
        } catch (UnsupportedOperationException expected) {
            // OK
        }
    }

    /*** 2. Populated include / exclude collections *********************************************/

    @Test
    public void getInclude_and_getExclude_returnWrappedComponentsInCorrectOrder() {
        ValueSet valueSet = new ValueSet();

        // Build includes
        ValueSet.ConceptSetComponent inc1 = valueSet.getCompose().addInclude();
        inc1.setSystem("http://example.org/system1");
        ValueSet.ConceptSetComponent inc2 = valueSet.getCompose().addInclude();
        inc2.setSystem("http://example.org/system2");

        // Build excludes
        ValueSet.ConceptSetComponent exc1 = valueSet.getCompose().addExclude();
        exc1.setSystem("http://example.org/exclude1");

        IAccessorCache cache = new SimpleAccessorCache();

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, valueSet.getCompose());

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Verify size
        assertThat(includes, hasSize(2));
        assertThat(excludes, hasSize(1));

        // Verify that the returned accessors wrap the original model objects
        assertEquals("http://example.org/system1",
                ((DummyConceptSetComponentAccessor) includes.get(0)).component.getSystem());
        assertEquals("http://example.org/system2",
                ((DummyConceptSetComponentAccessor) includes.get(1)).component.getSystem());
        assertEquals("http://example.org/exclude1",
                ((DummyConceptSetComponentAccessor) excludes.get(0)).component.getSystem());

        // Immutability checks
        try {
            includes.add(includes.get(0));
            fail("Expected UnsupportedOperationException on immutable include list");
        } catch (UnsupportedOperationException ignored) { }

        try {
            excludes.add(excludes.get(0));
            fail("Expected UnsupportedOperationException on immutable exclude list");
        } catch (UnsupportedOperationException ignored) { }
    }

    /*** 3. Cache invocation count *************************************************************/

    @Test
    public void cache_isInvokedExactlyOncePerComponent() {
        // Cache that counts how many times getAccessor(.., IConceptSetComponentAccessor.class) is called
        class CountingCache extends SimpleAccessorCache {
            int invocationCount = 0;

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                if (accessorType == IConceptSetComponentAccessor.class) {
                    invocationCount++;
                }
                return super.getAccessor(modelObject, accessorType);
            }
        }

        CountingCache cache = new CountingCache();

        ValueSet valueSet = new ValueSet();
        // 1 include, 2 excludes
        valueSet.getCompose().addInclude();
        valueSet.getCompose().addExclude();
        valueSet.getCompose().addExclude();

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, valueSet.getCompose());

        // Trigger the accessor methods
        accessor.getInclude();
        accessor.getExclude();

        // Expected invocations: 1 include + 2 excludes = 3
        assertEquals(3, cache.invocationCount);
    }
}
