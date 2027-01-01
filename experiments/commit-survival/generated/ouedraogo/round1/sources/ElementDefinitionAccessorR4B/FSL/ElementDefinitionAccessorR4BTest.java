package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StringDataType;
import org.hl7.fhir.r4b.model.UriType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ElementDefinitionAccessorR4B}.
 */
public class ElementDefinitionAccessorR4BTest {

    private static ElementDefinitionAccessorR4B newAccessor(final IAccessorCache cache,
            final ElementDefinition elementDefinition) {
        return new ElementDefinitionAccessorR4B(cache, elementDefinition);
    }

    @Test
    public void testConstructorDoesNotTouchTheCache() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinition elementDefinition = new ElementDefinition();

        final IElementDefinitionAccessor accessor = newAccessor(cache, elementDefinition);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IElementDefinitionAccessor);
        assertTrue(accessor instanceof IBackboneTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue("the constructor must not ask the cache for anything",
                cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetIdIfAbsent() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        assertEquals(Optional.empty(), accessor.getId());
        assertFalse(accessor.getId().isPresent());
        assertTrue(cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetId() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name.given");

        assertEquals(Optional.of("Patient.name.given"),
                newAccessor(new StubAccessorCache(), elementDefinition).getId());
    }

    @Test
    public void testGetPathIfAbsent() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        assertEquals(Optional.empty(), accessor.getPath());
        assertTrue(cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetPath() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name.family");

        assertEquals(Optional.of("Patient.name.family"),
                newAccessor(new StubAccessorCache(), elementDefinition).getPath());
    }

    @Test
    public void testGetMinIfAbsent() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        assertEquals(Optional.<Integer>empty(), accessor.getMin());
        assertTrue(cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetMin() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(3);

        assertEquals(Optional.of(3), newAccessor(new StubAccessorCache(), elementDefinition).getMin());
    }

    @Test
    public void testGetMinZeroIsStillPresent() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(0);

        assertEquals(Optional.of(0), newAccessor(new StubAccessorCache(), elementDefinition).getMin());
    }

    @Test
    public void testGetMaxIfAbsent() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        assertEquals(Optional.empty(), accessor.getMax());
        assertTrue(cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetMax() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax("*");

        assertEquals(Optional.of("*"), newAccessor(new StubAccessorCache(), elementDefinition).getMax());
    }

    @Test
    public void testGetDefinitionIfAbsent() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        assertEquals(Optional.empty(), accessor.getDefinition());
        assertTrue(cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetDefinition() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setDefinition("The family name of a patient.");

        assertEquals(Optional.of("The family name of a patient."),
                newAccessor(new StubAccessorCache(), elementDefinition).getDefinition());
    }

    @Test
    public void testGetShortIfAbsent() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        assertEquals(Optional.empty(), accessor.getShort());
        assertTrue(cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetShort() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort("Family name");

        assertEquals(Optional.of("Family name"), newAccessor(new StubAccessorCache(), elementDefinition).getShort());
    }

    @Test
    public void testGetFixedIfAbsent() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        assertEquals(Optional.empty(), accessor.getFixed());
        assertTrue(cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetFixed() {
        final StubAccessorCache cache = new StubAccessorCache();
        final TypeAccessorR4B fixedAccessor = new TypeAccessorR4B(cache, new StringDataType("male"));
        cache.provide(ITypeAccessor.class, fixedAccessor);

        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setFixed(new StringDataType("male"));

        final Optional<ITypeAccessor> fixed = newAccessor(cache, elementDefinition).getFixed();

        assertTrue(fixed.isPresent());
        assertSame(fixedAccessor, fixed.get());
        assertEquals(1, cache.requestedModelObjects.size());
        assertEquals(ITypeAccessor.class, cache.requestedAccessorTypes.get(0));
    }

    @Test
    public void testGetPatternIfAbsent() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        assertEquals(Optional.empty(), accessor.getPattern());
        assertTrue(cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetPattern() {
        final StubAccessorCache cache = new StubAccessorCache();
        final TypeAccessorR4B patternAccessor = new TypeAccessorR4B(cache, new StringDataType("[A-Z]+"));
        cache.provide(ITypeAccessor.class, patternAccessor);

        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPattern(new StringDataType("[A-Z]+"));

        final Optional<ITypeAccessor> pattern = newAccessor(cache, elementDefinition).getPattern();

        assertTrue(pattern.isPresent());
        assertSame(patternAccessor, pattern.get());
        assertEquals(1, cache.requestedModelObjects.size());
        assertEquals(ITypeAccessor.class, cache.requestedAccessorTypes.get(0));
    }

    @Test
    public void testGetBindingIfAbsent() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        assertEquals(Optional.empty(), accessor.getBinding());
        assertTrue(cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetBindingUsesTheCacheForTheBindingComponent() {
        final StubAccessorCache cache = new StubAccessorCache();

        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        binding.setValueSet(new UriType("http://example.com/ValueSet/administrative-gender"));

        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setBinding(binding);

        try {
            newAccessor(cache, elementDefinition).getBinding();
            fail("expected the accessor cache to be asked for a binding component accessor");
        } catch (final NoAccessorRegisteredException e) {
            assertSame(binding, e.getModelObject());
            assertEquals(IElementDefinitionBindingComponentAccessor.class, e.getAccessorType());
        }
        assertEquals(1, cache.requestedModelObjects.size());
        assertEquals(1, cache.requestedAccessorTypes.size());
    }

    @Test
    public void testGetTypeWithoutTypes() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, new ElementDefinition());

        final ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertNotNull(types);
        assertTrue(types.isEmpty());
        assertEquals(ImmutableList.of(), types);
        assertTrue("an element without types must not be resolved through the cache",
                cache.requestedModelObjects.isEmpty());
    }

    @Test
    public void testGetTypeUsesTheCacheForEveryTypeComponent() {
        final StubAccessorCache cache = new StubAccessorCache();

        final ElementDefinition.TypeRefComponent first = new ElementDefinition.TypeRefComponent();
        first.setCode("BackboneElement");
        final ElementDefinition.TypeRefComponent second = new ElementDefinition.TypeRefComponent();
        second.setCode("string");

        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.getType().add(first);
        elementDefinition.getType().add(second);

        try {
            newAccessor(cache, elementDefinition).getType();
            fail("expected the accessor cache to be asked for type ref component accessors");
        } catch (final NoAccessorRegisteredException e) {
            assertSame(first, e.getModelObject());
            assertEquals(IElementTypeRefComponentAccessor.class, e.getAccessorType());
        }

        assertEquals(2, cache.requestedModelObjects.size());
        assertSame(first, cache.requestedModelObjects.get(0));
        assertSame(second, cache.requestedModelObjects.get(1));
        assertEquals(IElementTypeRefComponentAccessor.class, cache.requestedAccessorTypes.get(0));
        assertEquals(IElementTypeRefComponentAccessor.class, cache.requestedAccessorTypes.get(1));
    }

    @Test
    public void testEqualityContract() {
        final StubAccessorCache cache = new StubAccessorCache();
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");

        final ElementDefinitionAccessorR4B accessor = newAccessor(cache, elementDefinition);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "Patient.name");
    }

    /**
     * Cache implementation that hands out pre-registered accessors and records every request.
     */
    private static final class StubAccessorCache implements IAccessorCache {

        private final Map<Class<?>, Object> accessors = new HashMap<>();
        private final List<Object> requestedModelObjects = new ArrayList<>();
        private final List<Class<?>> requestedAccessorTypes = new ArrayList<>();

        void provide(final Class<?> accessorType, final Object accessor) {
            accessors.put(accessorType, accessor);
        }

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            requestedModelObjects.add(modelObject);
            throw new NoAccessorRegisteredException(modelObject, null);
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            requestedModelObjects.add(modelObject);
            requestedAccessorTypes.add(accessorType);
            final Object accessor = accessors.get(accessorType);
            if (accessor == null) {
                throw new NoAccessorRegisteredException(modelObject, accessorType);
            }
            return accessorType.cast(accessor);
        }
    }

    /**
     * Signals that the stub cache has no accessor registered for the requested type.
     */
    private static final class NoAccessorRegisteredException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private final Object modelObject;
        private final Class<?> accessorType;

        NoAccessorRegisteredException(final Object modelObject, final Class<?> accessorType) {
            super("No accessor registered for " + (accessorType == null ? "<untyped>" : accessorType.getName()));
            this.modelObject = modelObject;
            this.accessorType = accessorType;
        }

        Object getModelObject() {
            return modelObject;
        }

        Class<?> getAccessorType() {
            return accessorType;
        }
    }
}
