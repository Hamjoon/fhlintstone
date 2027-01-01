package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.Type;
import org.junit.Test;

import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionAccessorR4BTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations of the accessor interfaces required for the
     *  tests. They implement only the methods required by the super‑interfaces.
     *  -------------------------------------------------------------------- */
    private static class DummyTypeAccessor implements ITypeAccessor {
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    private static class DummyBindingAccessor implements IElementDefinitionBindingComponentAccessor {
        @Override public Optional<Boolean> isRequired() { return Optional.empty(); }
        @Override public Optional<BindingStrength> getStrength() { return Optional.empty(); }
        @Override public Optional<String> getValueSet() { return Optional.empty(); }
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    private static class DummyTypeRefAccessor implements IElementTypeRefComponentAccessor {
        @Override public Optional<String> getCode() { return Optional.empty(); }
        @Override public ImmutableList<ICanonicalTypeAccessor> getProfile() { return ImmutableList.of(); }
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    /** -----------------------------------------------------------------------
     *  Simple accessor cache that returns the dummy accessors above. It also
     *  records the last request so that we can assert that the accessor under
     *  test really delegates to the cache.
     *  -------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {
        Object lastRequestedObject = null;
        Class<?> lastRequestedClass = null;

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastRequestedObject = modelObject;
            this.lastRequestedClass = accessorType;

            if (accessorType == ITypeAccessor.class) {
                return (T) new DummyTypeAccessor();
            } else if (accessorType == IElementDefinitionBindingComponentAccessor.class) {
                return (T) new DummyBindingAccessor();
            } else if (accessorType == IElementTypeRefComponentAccessor.class) {
                return (T) new DummyTypeRefAccessor();
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // not used by the class under test
            return null;
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper to create a fresh accessor together with a cache.
     *  -------------------------------------------------------------------- */
    private static class TestFixture {
        final SimpleAccessorCache cache = new SimpleAccessorCache();
        final ElementDefinition elementDefinition = new ElementDefinition();
        final ElementDefinitionAccessorR4B accessor;

        TestFixture() {
            accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        }
    }

    /* ---------------------------  Simple scalar getters  --------------------------- */

    @Test
    public void testGetId_presentAndAbsent() {
        TestFixture f = new TestFixture();
        // absent
        assertFalse(f.accessor.getId().isPresent());

        // present
        f.elementDefinition.setId("my-id");
        Optional<String> id = f.accessor.getId();
        assertTrue(id.isPresent());
        assertEquals("my-id", id.get());
    }

    @Test
    public void testGetPath_presentAndAbsent() {
        TestFixture f = new TestFixture();
        assertFalse(f.accessor.getPath().isPresent());

        f.elementDefinition.setPath("Patient.name");
        Optional<String> path = f.accessor.getPath();
        assertTrue(path.isPresent());
        assertEquals("Patient.name", path.get());
    }

    @Test
    public void testGetMin_presentAndAbsent() {
        TestFixture f = new TestFixture();
        assertFalse(f.accessor.getMin().isPresent());

        f.elementDefinition.setMin(1);
        Optional<Integer> min = f.accessor.getMin();
        assertTrue(min.isPresent());
        assertEquals(Integer.valueOf(1), min.get());
    }

    @Test
    public void testGetMax_presentAndAbsent() {
        TestFixture f = new TestFixture();
        assertFalse(f.accessor.getMax().isPresent());

        f.elementDefinition.setMax("1");
        Optional<String> max = f.accessor.getMax();
        assertTrue(max.isPresent());
        assertEquals("1", max.get());
    }

    @Test
    public void testGetDefinition_presentAndAbsent() {
        TestFixture f = new TestFixture();
        assertFalse(f.accessor.getDefinition().isPresent());

        f.elementDefinition.setDefinition("A patient name");
        Optional<String> def = f.accessor.getDefinition();
        assertTrue(def.isPresent());
        assertEquals("A patient name", def.get());
    }

    @Test
    public void testGetShort_presentAndAbsent() {
        TestFixture f = new TestFixture();
        assertFalse(f.accessor.getShort().isPresent());

        f.elementDefinition.setShort("Name");
        Optional<String> shortVal = f.accessor.getShort();
        assertTrue(shortVal.isPresent());
        assertEquals("Name", shortVal.get());
    }

    /* ---------------------------  Fixed & Pattern  --------------------------- */

    @Test
    public void testGetFixed_delegatesToCache() {
        TestFixture f = new TestFixture();
        // no fixed value -> empty
        assertFalse(f.accessor.getFixed().isPresent());

        // set a fixed value (StringType is a subclass of org.hl7.fhir.r4b.model.Type)
        Type fixed = new StringType("fixedValue");
        f.elementDefinition.setFixed(fixed);

        Optional<ITypeAccessor> opt = f.accessor.getFixed();
        assertTrue(opt.isPresent());
        assertThat(opt.get(), instanceOf(ITypeAccessor.class));

        // verify that the cache was called with the exact object we set
        assertSame(fixed, f.cache.lastRequestedObject);
        assertEquals(ITypeAccessor.class, f.cache.lastRequestedClass);
    }

    @Test
    public void testGetPattern_delegatesToCache() {
        TestFixture f = new TestFixture();
        assertFalse(f.accessor.getPattern().isPresent());

        Type pattern = new StringType("patternValue");
        f.elementDefinition.setPattern(pattern);

        Optional<ITypeAccessor> opt = f.accessor.getPattern();
        assertTrue(opt.isPresent());
        assertThat(opt.get(), instanceOf(ITypeAccessor.class));

        assertSame(pattern, f.cache.lastRequestedObject);
        assertEquals(ITypeAccessor.class, f.cache.lastRequestedClass);
    }

    /* ---------------------------  Binding  --------------------------- */

    @Test
    public void testGetBinding_delegatesToCache() {
        TestFixture f = new TestFixture();
        assertFalse(f.accessor.getBinding().isPresent());

        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        // we do not need to populate the binding; only its existence matters
        f.elementDefinition.setBinding(binding);

        Optional<IElementDefinitionBindingComponentAccessor> opt = f.accessor.getBinding();
        assertTrue(opt.isPresent());
        assertThat(opt.get(), instanceOf(IElementDefinitionBindingComponentAccessor.class));

        assertSame(binding, f.cache.lastRequestedObject);
        assertEquals(IElementDefinitionBindingComponentAccessor.class, f.cache.lastRequestedClass);
    }

    /* ---------------------------  Type list  --------------------------- */

    @Test
    public void testGetType_returnsListFromCache() {
        TestFixture f = new TestFixture();

        // create two distinct type components
        ElementDefinition.TypeRefComponent type1 = new ElementDefinition.TypeRefComponent().setCode("typeCode1");
        ElementDefinition.TypeRefComponent type2 = new ElementDefinition.TypeRefComponent().setCode("typeCode2");

        f.elementDefinition.addType(type1);
        f.elementDefinition.addType(type2);

        ImmutableList<IElementTypeRefComponentAccessor> list = f.accessor.getType();

        // the accessor should have produced a list with the same size as the source
        assertThat(list, hasSize(2));
        // each element must be the dummy accessor returned by our cache
        for (IElementTypeRefComponentAccessor accessor : list) {
            assertThat(accessor, instanceOf(IElementTypeRefComponentAccessor.class));
        }

        // Verify that the cache was called for each component (the last call is for type2)
        assertSame(type2, f.cache.lastRequestedObject);
        assertEquals(IElementTypeRefComponentAccessor.class, f.cache.lastRequestedClass);
    }

    /* ---------------------------  Empty type list  --------------------------- */

    @Test
    public void testGetType_emptyWhenNoTypes() {
        TestFixture f = new TestFixture();
        // no types added
        ImmutableList<IElementTypeRefComponentAccessor> list = f.accessor.getType();
        assertThat(list, is(empty()));
    }
}
