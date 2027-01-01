package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ValueSetComposeComponentAccessorR5Test {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the tests.
     *  --------------------------------------------------------------------- */

    /**
     * Very small stub implementation of {@link IAccessorCache}. It knows how to
     * create an {@link IConceptSetComponentAccessor} for a {@link ValueSet.ConceptSetComponent}
     * and returns {@code null} for any other request.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptSetComponentAccessor.class && modelObject instanceof ValueSet.ConceptSetComponent) {
                return (T) new SimpleConceptSetComponentAccessor(this,
                        (ValueSet.ConceptSetComponent) modelObject);
            }
            // For the purpose of these tests we never need the single‑arg version,
            // but we provide a simple delegate to keep the contract satisfied.
            return (T) getAccessor(modelObject);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not required for the current test suite.
            return null;
        }
    }

    /**
     * Minimal concrete accessor for {@link ValueSet.ConceptSetComponent}.
     * All optional/collection returning methods are stubbed with empty values.
     */
    private static class SimpleConceptSetComponentAccessor
            extends BackboneElementAccessorR5
            implements IConceptSetComponentAccessor {

        private final ValueSet.ConceptSetComponent component;

        SimpleConceptSetComponentAccessor(IAccessorCache cache,
                                          ValueSet.ConceptSetComponent component) {
            super(cache, component);
            this.component = component;
        }

        @Override
        public Optional<String> getSystem() {
            return Optional.empty();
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
    }

    /** -----------------------------------------------------------------------
     *  1.  Public API extraction (for documentation / sanity‑check)
     *  --------------------------------------------------------------------- */
    // Constructor:
    // public ValueSetComposeComponentAccessorR5(IAccessorCache cache,
    //                                          ValueSet.ValueSetComposeComponent composeComponent)

    // Methods:
    // public ImmutableList<IConceptSetComponentAccessor> getInclude()
    // public ImmutableList<IConceptSetComponentAccessor> getExclude()

    /** -----------------------------------------------------------------------
     *  2.  Basic happy‑path tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testConstructor_NonNullParameters_ShouldCreateInstance() {
        IAccessorCache cache = new SimpleAccessorCache();
        ValueSetComposeComponent compose = new ValueSetComposeComponent();

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        assertNotNull("Accessor instance must not be null", accessor);
    }

    @Test
    public void testGetInclude_WithTwoIncludes_ShouldReturnTwoAccessors() {
        // Arrange --------------------------------------------------------------
        IAccessorCache cache = new SimpleAccessorCache();

        ValueSetComposeComponent compose = new ValueSetComposeComponent();

        // create two dummy ConceptSetComponent objects
        ValueSet.ConceptSetComponent inc1 = compose.addInclude();
        inc1.setSystem("http://example.org/system1");
        ValueSet.ConceptSetComponent inc2 = compose.addInclude();
        inc2.setSystem("http://example.org/system2");

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        // Act ------------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Assert ---------------------------------------------------------------
        assertThat(includes, is(notNullValue()));
        assertThat(includes, hasSize(2));
        // Verify that each element is indeed an IConceptSetComponentAccessor
        for (IConceptSetComponentAccessor a : includes) {
            assertThat(a, instanceOf(IConceptSetComponentAccessor.class));
        }
    }

    @Test
    public void testGetExclude_WithOneExclude_ShouldReturnOneAccessor() {
        // Arrange --------------------------------------------------------------
        IAccessorCache cache = new SimpleAccessorCache();

        ValueSetComposeComponent compose = new ValueSetComposeComponent();

        // create a single dummy exclude component
        ValueSet.ConceptSetComponent exc = compose.addExclude();
        exc.setSystem("http://example.org/exclude");

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        // Act ------------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Assert ---------------------------------------------------------------
        assertThat(excludes, is(notNullValue()));
        assertThat(excludes, hasSize(1));
        assertThat(excludes.get(0), instanceOf(IConceptSetComponentAccessor.class));
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case / exception tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetInclude_WithEmptyList_ShouldReturnEmptyImmutableList() {
        IAccessorCache cache = new SimpleAccessorCache();
        ValueSetComposeComponent compose = new ValueSetComposeComponent(); // no includes added
        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertThat(includes, is(notNullValue()));
        assertThat(includes, hasSize(0));
    }

    @Test
    public void testGetExclude_WithEmptyList_ShouldReturnEmptyImmutableList() {
        IAccessorCache cache = new SimpleAccessorCache();
        ValueSetComposeComponent compose = new ValueSetComposeComponent(); // no excludes added
        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, is(notNullValue()));
        assertThat(excludes, hasSize(0));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_WithNullCache_ShouldThrowNPE() {
        // The superclass constructor expects a non‑null cache; passing null must NPE.
        new ValueSetComposeComponentAccessorR5(null, new ValueSetComposeComponent());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_WithNullComposeComponent_ShouldThrowNPE() {
        // Passing a null compose component should also result in NPE from the super‑call.
        new ValueSetComposeComponentAccessorR5(new SimpleAccessorCache(), null);
    }

    /** -----------------------------------------------------------------------
     *  4.  Defensive test – cache returns null accessor (should propagate as null)
     *  --------------------------------------------------------------------- */
    private static class NullReturningCache implements IAccessorCache {
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null; // deliberately return null
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            return null;
        }
    }

    @Test
    public void testGetInclude_WhenCacheReturnsNull_ShouldContainNullElements() {
        IAccessorCache cache = new NullReturningCache();

        ValueSetComposeComponent compose = new ValueSetComposeComponent();
        compose.addInclude(); // single include element

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // The stream will map the include to null, resulting in a list with a single null entry.
        assertThat(includes, hasSize(1));
        assertNull(includes.get(0));
    }

    @Test
    public void testGetExclude_WhenCacheReturnsNull_ShouldContainNullElements() {
        IAccessorCache cache = new NullReturningCache();

        ValueSetComposeComponent compose = new ValueSetComposeComponent();
        compose.addExclude(); // single exclude element

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, hasSize(1));
        assertNull(excludes.get(0));
    }
}
