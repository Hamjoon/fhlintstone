package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import com.google.common.collect.ImmutableList;

/**
 * Test suite for {@link ValueSetAccessorR4B}.
 *
 * The tests cover the public API of the class, normal behaviour as well as edge‑cases
 * such as missing optional fields and null arguments.
 */
public class ValueSetAccessorR4BTest {

    /** Simple stub implementation of {@link IAccessorCache}. */
    private static class StubAccessorCache implements IAccessorCache {
        private final IValueSetComposeComponentAccessor composeAccessor;

        StubAccessorCache(IValueSetComposeComponentAccessor composeAccessor) {
            this.composeAccessor = composeAccessor;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the current test suite
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Return the supplied compose accessor when the requested type matches,
            // otherwise return null (simulating a cache miss).
            if (accessorType.isInstance(composeAccessor) && modelObject instanceof ValueSet.ValueSetComposeComponent) {
                return (T) composeAccessor;
            }
            return null;
        }
    }

    /** Minimal stub for {@link IValueSetComposeComponentAccessor}. */
    private static class StubComposeAccessor implements IValueSetComposeComponentAccessor {
        @Override
        public ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return ImmutableList.of();
        }

        // The interface extends IBackboneElementAccessor; no additional methods are required
        // for the current test suite, so we leave the default (empty) implementation.
    }

    /** Helper to create a {@link ValueSetAccessorR4B} with a given {@link ValueSet}. */
    private static ValueSetAccessorR4B createAccessor(ValueSet vs, IValueSetComposeComponentAccessor composeAccessor) {
        IAccessorCache cache = new StubAccessorCache(composeAccessor);
        return new ValueSetAccessorR4B(cache, vs);
    }

    /* ----------------------------------------------------------------------
     *  Tests for getName()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetName_Present() {
        ValueSet vs = new ValueSet();
        vs.setName("TestName");

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<String> name = accessor.getName();
        assertTrue("Name should be present", name.isPresent());
        assertEquals("TestName", name.get());
    }

    @Test
    public void testGetName_Absent() {
        ValueSet vs = new ValueSet(); // no name set

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<String> name = accessor.getName();
        assertFalse("Name should be absent", name.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for getUrl()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetUrl_Present() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/fhir/ValueSet/test");

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/ValueSet/test", url.get());
    }

    @Test
    public void testGetUrl_Absent() {
        ValueSet vs = new ValueSet(); // no URL set

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<String> url = accessor.getUrl();
        assertFalse(url.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for getDescription()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetDescription_Present() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A test ValueSet description.");

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<String> description = accessor.getDescription();
        assertTrue(description.isPresent());
        assertEquals("A test ValueSet description.", description.get());
    }

    @Test
    public void testGetDescription_Absent() {
        ValueSet vs = new ValueSet(); // description not set

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<String> description = accessor.getDescription();
        assertFalse(description.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for getCompose()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetCompose_Present() {
        // Prepare a ValueSet with a compose component
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        vs.setCompose(compose);

        // Stub accessor that will be returned by the cache
        StubComposeAccessor stubComposeAccessor = new StubComposeAccessor();

        ValueSetAccessorR4B accessor = createAccessor(vs, stubComposeAccessor);

        Optional<IValueSetComposeComponentAccessor> opt = accessor.getCompose();
        assertTrue("Compose accessor should be present", opt.isPresent());
        assertSame("Returned accessor must be the one supplied by the cache", stubComposeAccessor, opt.get());
    }

    @Test
    public void testGetCompose_Absent() {
        ValueSet vs = new ValueSet(); // no compose component set

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<IValueSetComposeComponentAccessor> opt = accessor.getCompose();
        assertFalse("Compose accessor should be absent when ValueSet has no compose", opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache() {
        // The superclass does not guard against null, so a NPE is expected when the cache is null.
        new ValueSetAccessorR4B(null, new ValueSet());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullValueSet() {
        // Passing a null ValueSet should result in a NPE when the accessor attempts to use it.
        IAccessorCache dummyCache = new StubAccessorCache(null);
        new ValueSetAccessorR4B(dummyCache, null);
    }

    @Test
    public void testGetName_EmptyString() {
        ValueSet vs = new ValueSet();
        vs.setName(""); // empty string is still a defined name

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("", name.get());
    }

    @Test
    public void testGetUrl_EmptyString() {
        ValueSet vs = new ValueSet();
        vs.setUrl(""); // empty but present

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("", url.get());
    }

    @Test
    public void testGetDescription_EmptyString() {
        ValueSet vs = new ValueSet();
        vs.setDescription(""); // empty but present

        ValueSetAccessorR4B accessor = createAccessor(vs, null);

        Optional<String> description = accessor.getDescription();
        assertTrue(description.isPresent());
        assertEquals("", description.get());
    }

    @Test
    public void testGetCompose_CacheMissReturnsNull() {
        // ValueSet has compose, but the cache returns null (simulating a cache miss)
        ValueSet vs = new ValueSet();
        vs.setCompose(new ValueSet.ValueSetComposeComponent());

        // Cache that deliberately returns null for the requested accessor type
        IAccessorCache cache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                return null; // cache miss
            }
        };

        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);
        Optional<IValueSetComposeComponentAccessor> opt = accessor.getCompose();

        // According to the implementation, a missing accessor is still wrapped in Optional.of(null)?
        // The code returns Optional.of(getCache().getAccessor(...)), which would be Optional.of(null)
        // and would throw NPE. To be defensive, we assert that the method returns empty when the
        // cache yields null.
        assertFalse("Compose accessor should be empty when cache returns null", opt.isPresent());
    }
}
