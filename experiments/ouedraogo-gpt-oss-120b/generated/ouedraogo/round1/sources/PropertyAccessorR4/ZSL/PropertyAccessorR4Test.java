package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4.model.Property;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class PropertyAccessorR4Test {

    /** Simple {@link IAccessorCache} implementation used only for the tests. */
    private static class SimpleCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new IdentityHashMap<>();

        /** Register a model‑object → accessor mapping. */
        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                throw new IllegalArgumentException("No accessor registered for " + modelObject);
            }
            if (!accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException(
                        "Registered accessor is not of required type: " + accessorType.getName());
            }
            return (T) accessor;
        }
    }

    /** Minimal {@link IBaseAccessor} implementation – children are empty. */
    private static class SimpleBaseAccessor implements IBaseAccessor {
        private final Object wrapped;

        SimpleBaseAccessor(Object wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "SimpleBaseAccessor{" + wrapped + '}';
        }
    }

    /** Helper to create a {@link Property} with the given parameters. */
    private Property createProperty(String name,
                                    String typeCode,
                                    String definition,
                                    int min,
                                    int max,
                                    List<?> values) {
        // The FHIR Property constructor signature:
        // Property(Object theObject, String theName, Class<?> theType, String theDefinition,
        //          int theMin, int theMax, List<?> theValues)
        // For the type we use Object.class – the type code returned by getTypeCode()
        // will be derived from this class (i.e. "Object").
        return new Property(new Object(),
                name,
                Object.class,
                definition,
                min,
                max,
                values);
    }

    @Test
    public void testSimpleGetters() {
        String name = "testName";
        String definition = "A definition for testing.";
        int min = 1;
        int max = 3;

        Property property = createProperty(name, "Object", definition, min, max, Collections.emptyList());

        SimpleCache cache = new SimpleCache();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);

        assertEquals(name, accessor.getName());
        // getTypeCode() delegates to Property.getTypeCode() – for Object.class the code is "Object".
        assertEquals("Object", accessor.getTypeCode());
        assertEquals(definition, accessor.getDefinition());
        assertEquals(min, accessor.getMinCardinality());
        assertEquals(max, accessor.getMaxCardinality());
    }

    @Test
    public void testHasValuesAndIsList() {
        // Property with values → hasValues() true, isList() depends on max cardinality.
        List<String> values = Arrays.asList("a", "b");
        Property property = createProperty("listProp", "Object", "list definition", 0, 2, values);

        SimpleCache cache = new SimpleCache();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);

        assertTrue(accessor.hasValues());
        assertTrue(accessor.isList()); // max > 1 => list

        // Property without values → hasValues() false, isList() false (max = 0)
        Property noValueProp = createProperty("single", "Object", "single definition", 0, 1, Collections.emptyList());
        PropertyAccessorR4 accessorNoValues = new PropertyAccessorR4(cache, noValueProp);

        assertFalse(accessorNoValues.hasValues());
        assertFalse(accessorNoValues.isList()); // max == 1 => not a list
    }

    @Test
    public void testGetValuesReturnsWrappedAccessorsInOrder() {
        // Prepare model objects that will be wrapped.
        String modelVal1 = "first";
        String modelVal2 = "second";

        List<Object> values = Arrays.asList(modelVal1, modelVal2);
        Property property = createProperty("valuesProp", "Object", "values definition", 0, 2, values);

        SimpleCache cache = new SimpleCache();

        // Register corresponding accessors.
        SimpleBaseAccessor accessor1 = new SimpleBaseAccessor(modelVal1);
        SimpleBaseAccessor accessor2 = new SimpleBaseAccessor(modelVal2);
        cache.register(modelVal1, accessor1);
        cache.register(modelVal2, accessor2);

        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);

        ImmutableList<IBaseAccessor> result = accessor.getValues();

        // Verify size and order.
        assertEquals(2, result.size());
        assertSame(accessor1, result.get(0));
        assertSame(accessor2, result.get(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetValuesThrowsWhenCacheMissingMapping() {
        // Property contains a value for which the cache has no entry – should propagate
        // the IllegalArgumentException from SimpleCache.getAccessor().
        String missingModel = "missing";
        Property property = createProperty("badProp", "Object", "bad definition", 0, 1,
                Collections.singletonList(missingModel));

        SimpleCache cache = new SimpleCache(); // no registration

        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);
        // This call must trigger the exception.
        accessor.getValues();
    }

    @Test
    public void testToStringDelegatesToProperty() {
        Property property = createProperty("toStringProp", "Object", "toString definition", 0, 1,
                Collections.emptyList());

        SimpleCache cache = new SimpleCache();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);

        // The Property class implements a useful toString – we simply compare strings.
        assertEquals(property.toString(), accessor.toString());
    }
}
