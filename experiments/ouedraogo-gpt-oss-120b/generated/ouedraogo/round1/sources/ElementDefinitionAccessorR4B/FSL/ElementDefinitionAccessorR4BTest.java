package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementDefinitionAccessorR4BTest {

    /** Simple dummy accessor that fulfills all accessor interfaces used in the tests. */
    private static final class DummyAccessor extends Accessor implements
            ITypeAccessor,
            IElementDefinitionBindingComponentAccessor,
            IElementTypeRefComponentAccessor {

        DummyAccessor(IAccessorCache cache) {
            super(cache);
        }

        // ---- IElementAccessor / IBaseAccessor methods ----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        // ---- IElementDefinitionBindingComponentAccessor methods ----
        @Override
        public Optional<Boolean> isRequired() {
            return Optional.empty();
        }

        @Override
        public Optional<BindingStrength> getStrength() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getValueSet() {
            return Optional.empty();
        }

        // ---- IElementTypeRefComponentAccessor methods ----
        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return ImmutableList.of();
        }
    }

    /**
     * Very small {@link IAccessorCache} implementation that always returns the same {@link DummyAccessor}
     * instance for any request.  This allows us to verify that the accessor methods forward the model
     * objects to the cache and return the cache‑provided accessor.
     */
    private static final class DummyCache implements IAccessorCache {
        private final DummyAccessor dummyAccessor = new DummyAccessor(this);

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used directly in the class under test.
            return dummyAccessor;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Return the dummy accessor cast to the requested type.
            return (T) dummyAccessor;
        }
    }

    // -------------------------------------------------------------------------
    // Simple scalar properties (id, path, min, max, definition, short)
    // -------------------------------------------------------------------------

    @Test
    public void testGetId_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("myId");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.of("myId"), accessor.getId());

        ed = new ElementDefinition(); // no id set
        accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.empty(), accessor.getId());
    }

    @Test
    public void testGetPath_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.of("Patient.name"), accessor.getPath());

        ed = new ElementDefinition(); // no path
        accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.empty(), accessor.getPath());
    }

    @Test
    public void testGetMin_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.of(1), accessor.getMin());

        ed = new ElementDefinition(); // min not set
        accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.empty(), accessor.getMin());
    }

    @Test
    public void testGetMax_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.of("1"), accessor.getMax());

        ed = new ElementDefinition(); // max not set
        accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.empty(), accessor.getMax());
    }

    @Test
    public void testGetDefinition_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("A human name");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.of("A human name"), accessor.getDefinition());

        ed = new ElementDefinition(); // definition not set
        accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.empty(), accessor.getDefinition());
    }

    @Test
    public void testGetShort_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("Name");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.of("Name"), accessor.getShort());

        ed = new ElementDefinition(); // short not set
        accessor = new ElementDefinitionAccessorR4B(new DummyCache(), ed);
        assertEquals(Optional.empty(), accessor.getShort());
    }

    // -------------------------------------------------------------------------
    // Complex properties that use the accessor cache (fixed, pattern, binding, type)
    // -------------------------------------------------------------------------

    @Test
    public void testGetFixed_presentAndAbsent() {
        DummyCache cache = new DummyCache();

        // ---- present case ----
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new StringType("fixedValue"));
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        Optional<ITypeAccessor> opt = accessor.getFixed();
        assertTrue(opt.isPresent());
        // The accessor returned must be the one supplied by the cache.
        assertSame(cache.dummyAccessor, opt.get());

        // ---- absent case ----
        ed = new ElementDefinition(); // no fixed value
        accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertEquals(Optional.empty(), accessor.getFixed());
    }

    @Test
    public void testGetPattern_presentAndAbsent() {
        DummyCache cache = new DummyCache();

        // ---- present case ----
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new StringType("patternValue"));
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        Optional<ITypeAccessor> opt = accessor.getPattern();
        assertTrue(opt.isPresent());
        assertSame(cache.dummyAccessor, opt.get());

        // ---- absent case ----
        ed = new ElementDefinition(); // no pattern
        accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertEquals(Optional.empty(), accessor.getPattern());
    }

    @Test
    public void testGetBinding_presentAndAbsent() {
        DummyCache cache = new DummyCache();

        // ---- present case ----
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        ed.setBinding(binding);
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        Optional<IElementDefinitionBindingComponentAccessor> opt = accessor.getBinding();
        assertTrue(opt.isPresent());
        assertSame(cache.dummyAccessor, opt.get());

        // ---- absent case ----
        ed = new ElementDefinition(); // no binding
        accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertEquals(Optional.empty(), accessor.getBinding());
    }

    @Test
    public void testGetType_multipleAndEmpty() {
        DummyCache cache = new DummyCache();

        // ---- multiple type components ----
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.TypeRefComponent t1 = new ElementDefinition.TypeRefComponent().setCode("string");
        ElementDefinition.TypeRefComponent t2 = new ElementDefinition.TypeRefComponent().setCode("boolean");
        ed.addType(t1);
        ed.addType(t2);
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        ImmutableList<IElementTypeRefComponentAccessor> list = accessor.getType();

        // We expect one accessor per type component, each supplied by the cache.
        assertEquals(2, list.size());
        // All elements should be the same dummy accessor instance (cache returns the same object).
        assertSame(cache.dummyAccessor, list.get(0));
        assertSame(cache.dummyAccessor, list.get(1));

        // ---- empty type list ----
        ed = new ElementDefinition(); // no types added
        accessor = new ElementDefinitionAccessorR4B(cache, ed);
        list = accessor.getType();
        assertTrue(list.isEmpty());
    }
}
