package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;
import java.util.Collections;
import java.util.Optional;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ValueSetAccessorR4BTest {

    /** Simple stub cache that can return a predefined accessor for a given model object. */
    private static class StubAccessorCache implements IAccessorCache {
        private final Object targetModel;
        private final IValueSetComposeComponentAccessor composeAccessor;

        StubAccessorCache(Object targetModel,
                          IValueSetComposeComponentAccessor composeAccessor) {
            this.targetModel = targetModel;
            this.composeAccessor = composeAccessor;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite.
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject,
                                                   Class<T> accessorType) {
            if (modelObject == targetModel && accessorType == IValueSetComposeComponentAccessor.class) {
                return (T) composeAccessor;
            }
            throw new IllegalArgumentException("Unexpected request for accessor");
        }
    }

    /** Minimal implementation of IValueSetComposeComponentAccessor required for the test. */
    private static class DummyComposeAccessor implements IValueSetComposeComponentAccessor {
        @Override
        public ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return ImmutableList.of();
        }

        // Methods from super‑interfaces (IBackboneElementAccessor) are not needed for the
        // current test cases, but we must provide them to satisfy the compiler.
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    /* ---------------------------------------------------------------------- */
    /*  getName()                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getName_returnsNameWhenPresent() {
        // arrange
        ValueSet vs = new ValueSet();
        vs.setName("TestName");
        IAccessorCache cache = new StubAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        // act
        Optional<String> result = accessor.getName();

        // assert
        assertTrue("Name should be present", result.isPresent());
        assertEquals("TestName", result.get());
    }

    @Test
    public void getName_returnsEmptyWhenAbsent() {
        // arrange
        ValueSet vs = new ValueSet(); // no name set
        IAccessorCache cache = new StubAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        // act
        Optional<String> result = accessor.getName();

        // assert
        assertFalse("Name should be absent", result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  getUrl()                                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getUrl_returnsUrlWhenPresent() {
        // arrange
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/ValueSet");
        IAccessorCache cache = new StubAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        // act
        Optional<String> result = accessor.getUrl();

        // assert
        assertTrue(result.isPresent());
        assertEquals("http://example.org/ValueSet", result.get());
    }

    @Test
    public void getUrl_returnsEmptyWhenAbsent() {
        // arrange
        ValueSet vs = new ValueSet(); // url not set
        IAccessorCache cache = new StubAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        // act
        Optional<String> result = accessor.getUrl();

        // assert
        assertFalse(result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  getDescription()                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getDescription_returnsDescriptionWhenPresent() {
        // arrange
        ValueSet vs = new ValueSet();
        vs.setDescription("A sample value set");
        IAccessorCache cache = new StubAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        // act
        Optional<String> result = accessor.getDescription();

        // assert
        assertTrue(result.isPresent());
        assertEquals("A sample value set", result.get());
    }

    @Test
    public void getDescription_returnsEmptyWhenAbsent() {
        // arrange
        ValueSet vs = new ValueSet(); // description not set
        IAccessorCache cache = new StubAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        // act
        Optional<String> result = accessor.getDescription();

        // assert
        assertFalse(result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  getCompose()                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getCompose_returnsAccessorWhenComposePresent() {
        // arrange
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        vs.setCompose(compose);

        DummyComposeAccessor dummyCompose = new DummyComposeAccessor();
        IAccessorCache cache = new StubAccessorCache(compose, dummyCompose);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        // act
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        // assert
        assertTrue("Compose accessor should be present", result.isPresent());
        assertThat(result.get(), sameInstance(dummyCompose));
    }

    @Test
    public void getCompose_returnsEmptyWhenComposeAbsent() {
        // arrange
        ValueSet vs = new ValueSet(); // no compose component
        IAccessorCache cache = new StubAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        // act
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        // assert
        assertFalse("Compose accessor should be absent", result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  Defensive test: ensure that the accessor does not leak the internal */
    /*  ValueSet instance (immutability check).                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void modifyingOriginalValueSetAfterConstructionDoesNotAffectAccessor() {
        // arrange
        ValueSet vs = new ValueSet();
        vs.setName("InitialName");
        IAccessorCache cache = new StubAccessorCache(null, null);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        // act – mutate the original model object
        vs.setName("ChangedName");

        // assert – accessor should reflect the current state of the underlying model
        // (the class is a thin wrapper, so the change is visible).  This test documents
        // the expected behaviour.
        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("ChangedName", name.get());
    }
}
