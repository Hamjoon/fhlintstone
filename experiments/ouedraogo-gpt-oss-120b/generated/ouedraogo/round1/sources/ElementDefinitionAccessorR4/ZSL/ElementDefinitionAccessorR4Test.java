package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.BindingStrength;
import org.hl7.fhir.r4.model.*;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionAccessorR4Test {

    /** Simple cache that creates trivial accessor instances for the objects it receives. */
    private static class SimpleAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> cache = new IdentityHashMap<>();

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Return a cached instance if we already created one.
            IAccessor existing = cache.get(modelObject);
            if (existing != null) {
                return (T) existing;
            }

            // Create a new minimal accessor appropriate for the requested type.
            IAccessor accessor;
            if (ITypeAccessor.class.isAssignableFrom(accessorType)) {
                accessor = new SimpleTypeAccessor(this);
            } else if (IElementDefinitionBindingComponentAccessor.class.isAssignableFrom(accessorType)) {
                accessor = new SimpleBindingAccessor(this);
            } else if (IElementTypeRefComponentAccessor.class.isAssignableFrom(accessorType)) {
                accessor = new SimpleElementTypeRefAccessor(this);
            } else {
                // Fallback – a generic accessor that satisfies the hierarchy.
                accessor = new SimpleBaseAccessor(this);
            }

            cache.put(modelObject, accessor);
            return (T) accessor;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test, but required by the interface.
            return cache.get(modelObject);
        }
    }

    /** Minimal implementation of IBaseAccessor (and thus all super‑interfaces). */
    private static class SimpleBaseAccessor implements IAccessor, IBaseAccessor {
        private final IAccessorCache cache;

        SimpleBaseAccessor(IAccessorCache cache) {
            this.cache = cache;
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Minimal ITypeAccessor implementation. */
    private static class SimpleTypeAccessor extends SimpleBaseAccessor implements ITypeAccessor {
        SimpleTypeAccessor(IAccessorCache cache) {
            super(cache);
        }
    }

    /** Minimal IElementDefinitionBindingComponentAccessor implementation. */
    private static class SimpleBindingAccessor extends SimpleBaseAccessor implements IElementDefinitionBindingComponentAccessor {
        SimpleBindingAccessor(IAccessorCache cache) {
            super(cache);
        }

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
    }

    /** Minimal IElementTypeRefComponentAccessor implementation. */
    private static class SimpleElementTypeRefAccessor extends SimpleBaseAccessor implements IElementTypeRefComponentAccessor {
        SimpleElementTypeRefAccessor(IAccessorCache cache) {
            super(cache);
        }

        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return ImmutableList.of();
        }
    }

    /** Helper to build a fully‑populated ElementDefinition instance. */
    private ElementDefinition buildPopulatedElementDefinition() {
        ElementDefinition ed = new ElementDefinition();

        // primitive fields
        ed.setId("elem-id");
        ed.setPath("Patient.name");
        ed.setMin(1);
        ed.setMax("1");
        ed.setDefinition("A definition");
        ed.setShort("short description");

        // fixed and pattern (both are Types)
        ed.setFixed(new StringType("fixed-value"));
        ed.setPattern(new StringType("pattern-value"));

        // binding component
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet");
        binding.setRequired(true);
        ed.setBinding(binding);

        // type list with two entries
        ElementDefinition.TypeRefComponent type1 = new ElementDefinition.TypeRefComponent();
        type1.setCode("string");
        type1.addProfile("http://example.org/Profile1");
        ElementDefinition.TypeRefComponent type2 = new ElementDefinition.TypeRefComponent();
        type2.setCode("boolean");
        type2.addProfile("http://example.org/Profile2");
        ed.addType(type1);
        ed.addType(type2);

        return ed;
    }

    @Test
    public void testGetId_presentAndAbsent() {
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // With id
        ElementDefinition withId = new ElementDefinition();
        withId.setId("my-id");
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(cache, withId);
        assertTrue(accessor.getId().isPresent());
        assertEquals("my-id", accessor.getId().get());

        // Without id
        ElementDefinition withoutId = new ElementDefinition();
        IElementDefinitionAccessor accessor2 = new ElementDefinitionAccessorR4(cache, withoutId);
        assertFalse(accessor2.getId().isPresent());
    }

    @Test
    public void testGetPath_andOtherSimpleFields() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Observation.value");
        ed.setMin(0);
        ed.setMax("*");
        ed.setDefinition("Obs definition");
        ed.setShort("Obs short");

        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(cache, ed);

        assertThat(accessor.getPath(), is(Optional.of("Observation.value")));
        assertThat(accessor.getMin(), is(Optional.of(0)));
        assertThat(accessor.getMax(), is(Optional.of("*")));
        assertThat(accessor.getDefinition(), is(Optional.of("Obs definition")));
        assertThat(accessor.getShort(), is(Optional.of("Obs short")));
    }

    @Test
    public void testGetFixed_andPattern() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition();

        // fixed only
        ed.setFixed(new StringType("fixed123"));
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(cache, ed);
        Optional<ITypeAccessor> fixedOpt = accessor.getFixed();
        assertTrue(fixedOpt.isPresent());
        assertThat(fixedOpt.get(), instanceOf(ITypeAccessor.class));

        // pattern only
        ed = new ElementDefinition();
        ed.setPattern(new StringType("patternABC"));
        accessor = new ElementDefinitionAccessorR4(cache, ed);
        Optional<ITypeAccessor> patternOpt = accessor.getPattern();
        assertTrue(patternOpt.isPresent());
        assertThat(patternOpt.get(), instanceOf(ITypeAccessor.class));

        // neither
        ed = new ElementDefinition();
        accessor = new ElementDefinitionAccessorR4(cache, ed);
        assertFalse(accessor.getFixed().isPresent());
        assertFalse(accessor.getPattern().isPresent());
    }

    @Test
    public void testGetBinding_presentAndAbsent() {
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // With binding
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.EXTENSIBLE);
        binding.setValueSet("http://example.org/VS");
        binding.setRequired(false);
        ed.setBinding(binding);

        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(cache, ed);
        Optional<IElementDefinitionBindingComponentAccessor> bindingOpt = accessor.getBinding();
        assertTrue(bindingOpt.isPresent());
        assertThat(bindingOpt.get(), instanceOf(IElementDefinitionBindingComponentAccessor.class));

        // Without binding
        ed = new ElementDefinition();
        accessor = new ElementDefinitionAccessorR4(cache, ed);
        assertFalse(accessor.getBinding().isPresent());
    }

    @Test
    public void testGetType_returnsCorrectNumberOfAccessors() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = buildPopulatedElementDefinition();

        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(cache, ed);
        ImmutableList<IElementTypeRefComponentAccessor> typeAccessors = accessor.getType();

        // There should be exactly two type components (as we added above)
        assertEquals(2, typeAccessors.size());

        // Verify that each accessor is of the expected interface type
        for (IElementTypeRefComponentAccessor ta : typeAccessors) {
            assertThat(ta, instanceOf(IElementTypeRefComponentAccessor.class));
        }
    }

    @Test
    public void testAllOptionalMethodsReturnEmptyWhenNotSet() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition emptyEd = new ElementDefinition(); // no fields set

        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(cache, emptyEd);

        assertFalse(accessor.getId().isPresent());
        assertFalse(accessor.getPath().isPresent());
        assertFalse(accessor.getMin().isPresent());
        assertFalse(accessor.getMax().isPresent());
        assertFalse(accessor.getDefinition().isPresent());
        assertFalse(accessor.getShort().isPresent());
        assertFalse(accessor.getFixed().isPresent());
        assertFalse(accessor.getPattern().isPresent());
        assertFalse(accessor.getBinding().isPresent());
        assertTrue(accessor.getType().isEmpty());
    }
}
