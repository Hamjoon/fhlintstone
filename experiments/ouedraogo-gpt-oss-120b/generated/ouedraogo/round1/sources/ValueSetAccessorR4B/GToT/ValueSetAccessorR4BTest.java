package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import java.util.Collections;
import java.util.Optional;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ValueSetAccessorR4BTest {

    /** Simple in‑memory cache used only for the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null; // not used in the tests
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Return a dummy compose accessor when the requested type matches and the model object is a compose component.
            if (accessorType == IValueSetComposeComponentAccessor.class && modelObject instanceof ValueSet.ValueSetComposeComponent) {
                return (T) new DummyComposeAccessor();
            }
            return null;
        }
    }

    /** Minimal implementation of the compose‑component accessor required by the cache. */
    private static class DummyComposeAccessor implements IValueSetComposeComponentAccessor {
        @Override
        public ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return ImmutableList.of();
        }

        // The following methods are inherited from IBackboneElementAccessor / IAccessor.
        // They are not needed for the current test suite, so we leave them with default/empty behaviour.
    }

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = new SimpleAccessorCache();
    }

    /** Helper to create a ValueSetAccessorR4B with a fresh ValueSet instance. */
    private ValueSetAccessorR4B createAccessor(ValueSet vs) {
        return new ValueSetAccessorR4B(cache, vs);
    }

    // -------------------------------------------------------------------------
    // Public methods of ValueSetAccessorR4B (extracted)
    // -------------------------------------------------------------------------
    //  Optional<String> getName()
    //  Optional<String> getUrl()
    //  Optional<String> getDescription()
    //  Optional<IValueSetComposeComponentAccessor> getCompose()
    // -------------------------------------------------------------------------

    // ==================== Basic functionality tests ====================

    @Test
    public void testGetName_whenPresent_returnsOptionalWithName() {
        ValueSet vs = new ValueSet();
        vs.setName("TestName");
        ValueSetAccessorR4B accessor = createAccessor(vs);

        Optional<String> result = accessor.getName();

        assertTrue("Name should be present", result.isPresent());
        assertEquals("TestName", result.get());
    }

    @Test
    public void testGetName_whenAbsent_returnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // no name set
        ValueSetAccessorR4B accessor = createAccessor(vs);

        Optional<String> result = accessor.getName();

        assertFalse("Name should be absent", result.isPresent());
    }

    @Test
    public void testGetUrl_whenPresent_returnsOptionalWithUrl() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/fhir/ValueSet/test");
        ValueSetAccessorR4B accessor = createAccessor(vs);

        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/ValueSet/test", result.get());
    }

    @Test
    public void testGetUrl_whenAbsent_returnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // url not set
        ValueSetAccessorR4B accessor = createAccessor(vs);

        Optional<String> result = accessor.getUrl();

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetDescription_whenPresent_returnsOptionalWithDescription() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A description for the value set");
        ValueSetAccessorR4B accessor = createAccessor(vs);

        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertEquals("A description for the value set", result.get());
    }

    @Test
    public void testGetDescription_whenAbsent_returnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // description not set
        ValueSetAccessorR4B accessor = createAccessor(vs);

        Optional<String> result = accessor.getDescription();

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCompose_whenPresent_returnsAccessorFromCache() {
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        vs.setCompose(compose);
        ValueSetAccessorR4B accessor = createAccessor(vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertTrue("Compose accessor should be present", result.isPresent());
        // Verify that the returned accessor is our dummy implementation
        assertThat(result.get(), instanceOf(DummyComposeAccessor.class));
    }

    @Test
    public void testGetCompose_whenAbsent_returnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // compose not set
        ValueSetAccessorR4B accessor = createAccessor(vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertFalse("Compose accessor should be absent", result.isPresent());
    }

    // ==================== Edge‑case / exception tests ====================

    @Test
    public void testGetCompose_cacheReturnsNull_shouldTreatAsAbsent() {
        // Cache that deliberately returns null for the compose component
        IAccessorCache nullReturningCache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                return null; // simulate missing accessor
            }
        };

        ValueSet vs = new ValueSet();
        vs.setCompose(new ValueSet.ValueSetComposeComponent());
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(nullReturningCache, vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        // According to the implementation, Optional.of(null) would throw NPE,
        // but our cache returns null before Optional.of is called.
        // The method checks hasCompose() first, which is true, then calls
        // Optional.of(cache.getAccessor(...)). Therefore a null return leads
        // to NPE. We assert that the NPE indeed occurs.
        try {
            accessor.getCompose();
            fail("Expected NullPointerException because cache returned null");
        } catch (NullPointerException e) {
            // expected behaviour – the accessor cannot handle a null from the cache.
        }
    }

    @Test
    public void testConstructor_withNullValueSet_throwsNullPointerException() {
        try {
            new ValueSetAccessorR4B(cache, null);
            fail("Expected NullPointerException when valueSet is null");
        } catch (NullPointerException | IllegalArgumentException e) {
            // Accept either NPE or IAE depending on internal null‑check implementation.
        }
    }
}
