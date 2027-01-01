package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link ValueSetAccessorR5}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods declared in {@code ValueSetAccessorR5}</li>
 *   <li>Typical (happy‑path) usage</li>
 *   <li>Edge cases such as missing optional elements</li>
 *   <li>Interaction with {@link IAccessorCache} for the {@code getCompose()} method</li>
 *   <li>Behaviour when the underlying {@link ValueSet} contains empty strings</li>
 * </ul>
 *
 * No external mocking frameworks are used – a tiny in‑memory {@code FakeAccessorCache}
 * together with a simple {@code DummyComposeAccessor} provide concrete implementations
 * required by the class under test.
 */
public class ValueSetAccessorR5Test {

    /* ---------------------------------------------------------------------- */
    /*  Helper / stub implementations                                          */
    /* ---------------------------------------------------------------------- */

    /**
     * Minimal stub for {@link IValueSetComposeComponentAccessor}.
     * Returns empty {@link com.google.common.collect.ImmutableList} for both
     * {@code getExclude()} and {@code getInclude()} – the actual content is
     * irrelevant for the tests of {@code ValueSetAccessorR5}.
     */
    private static class DummyComposeAccessor implements IValueSetComposeComponentAccessor {
        @Override
        public com.google.common.collect.ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return com.google.common.collect.ImmutableList.of();
        }

        @Override
        public com.google.common.collect.ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return com.google.common.collect.ImmutableList.of();
        }

        // Methods from IBackboneElementAccessor (and its super‑interfaces) are not needed
        // for the current test suite, therefore we leave them with default behaviour.
    }

    /**
     * Very small {@link IAccessorCache} implementation that records the last
     * request and always returns a predefined {@link IValueSetComposeComponentAccessor}
     * when the request matches a {@link ValueSet.ComposeComponent}.
     */
    private static class FakeAccessorCache implements IAccessorCache {
        private final IValueSetComposeComponentAccessor composeAccessor;
        private Object lastRequestedModelObject;
        private Class<?> lastRequestedType;

        FakeAccessorCache(IValueSetComposeComponentAccessor composeAccessor) {
            this.composeAccessor = composeAccessor;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by ValueSetAccessorR5 – return null to keep the contract simple.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastRequestedModelObject = modelObject;
            this.lastRequestedType = accessorType;
            if (accessorType.isAssignableFrom(IValueSetComposeComponentAccessor.class)
                    && modelObject instanceof ValueSet.ComposeComponent) {
                return (T) composeAccessor;
            }
            return null;
        }

        /** Accessors for verification in tests */
        Object getLastRequestedModelObject() { return lastRequestedModelObject; }
        Class<?> getLastRequestedType() { return lastRequestedType; }
    }

    /* ---------------------------------------------------------------------- */
    /*  Public methods of ValueSetAccessorR5 (extracted for reference)         */
    /* ---------------------------------------------------------------------- *
     *
     *  public ValueSetAccessorR5(IAccessorCache cache, ValueSet valueSet)
     *  public Optional<String> getName()
     *  public Optional<String> getUrl()
     *  public Optional<String> getDescription()
     *  public Optional<IValueSetComposeComponentAccessor> getCompose()
     *
     * ---------------------------------------------------------------------- */

    /* ---------------------------------------------------------------------- */
    /*  Test cases – happy path (each method once)                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetName_present() {
        ValueSet vs = new ValueSet();
        vs.setName("Test ValueSet");
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> name = accessor.getName();

        assertTrue("Name should be present", name.isPresent());
        assertEquals("Test ValueSet", name.get());
    }

    @Test
    public void testGetUrl_present() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/fhir/ValueSet/test");
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/ValueSet/test", url.get());
    }

    @Test
    public void testGetDescription_present() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A description for testing");
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> desc = accessor.getDescription();

        assertTrue(desc.isPresent());
        assertEquals("A description for testing", desc.get());
    }

    @Test
    public void testGetCompose_present() {
        // Build a ValueSet with a Compose component
        ValueSet vs = new ValueSet();
        ValueSet.ComposeComponent compose = vs.getCompose(); // creates the component lazily
        // (no need to fill include/exclude for this test)

        DummyComposeAccessor dummyCompose = new DummyComposeAccessor();
        FakeAccessorCache cache = new FakeAccessorCache(dummyCompose);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<IValueSetComposeComponentAccessor> optCompose = accessor.getCompose();

        assertTrue("Compose accessor should be present", optCompose.isPresent());
        assertSame("Returned accessor must be the one supplied by the cache",
                dummyCompose, optCompose.get());

        // Verify that the cache was called with the correct arguments
        assertSame("Cache should receive the same compose object",
                compose, cache.getLastRequestedModelObject());
        assertEquals("Cache should be asked for IValueSetComposeComponentAccessor",
                IValueSetComposeComponentAccessor.class, cache.getLastRequestedType());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case tests (absent optional fields)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetName_absent() {
        ValueSet vs = new ValueSet(); // no name set
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        assertFalse("Name should be absent when not set", accessor.getName().isPresent());
    }

    @Test
    public void testGetUrl_absent() {
        ValueSet vs = new ValueSet(); // no url set
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        assertFalse("Url should be absent when not set", accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_absent() {
        ValueSet vs = new ValueSet(); // no description set
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        assertFalse("Description should be absent when not set", accessor.getDescription().isPresent());
    }

    @Test
    public void testGetCompose_absent() {
        ValueSet vs = new ValueSet(); // compose not created
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<IValueSetComposeComponentAccessor> optCompose = accessor.getCompose();

        assertFalse("Compose should be absent when not set", optCompose.isPresent());
        // Cache must not have been consulted
        assertNull("Cache should not be called when compose is missing",
                ((FakeAccessorCache) cache).getLastRequestedModelObject());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge cases concerning empty strings                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetName_emptyString() {
        ValueSet vs = new ValueSet();
        vs.setName(""); // empty but still “present”
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> name = accessor.getName();

        assertTrue("Empty string name should still be considered present", name.isPresent());
        assertEquals("Empty string should be returned unchanged", "", name.get());
    }

    @Test
    public void testGetUrl_emptyString() {
        ValueSet vs = new ValueSet();
        vs.setUrl("");
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("", url.get());
    }

    @Test
    public void testGetDescription_emptyString() {
        ValueSet vs = new ValueSet();
        vs.setDescription("");
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> desc = accessor.getDescription();

        assertTrue(desc.isPresent());
        assertEquals("", desc.get());
    }

    /* ---------------------------------------------------------------------- */
    /*  Defensive test – null cache supplied to constructor                     */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache_throwsNPE() {
        ValueSet vs = new ValueSet();
        // The class does not guard against a null cache, so a NPE is expected
        // when the super‑constructor (ResourceAccessorR5) attempts to store it.
        new ValueSetAccessorR5(null, vs);
    }

    /* ---------------------------------------------------------------------- */
    /*  Defensive test – null ValueSet supplied to constructor                 */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullValueSet_throwsNPE() {
        IAccessorCache cache = new FakeAccessorCache(new DummyComposeAccessor());
        new ValueSetAccessorR5(cache, null);
    }
}
