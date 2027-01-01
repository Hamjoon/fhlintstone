package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class PropertyAccessorR4Test {

    /** Simple {@link IAccessorCache} implementation used for the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Only IBaseAccessor is required for the tests.
            if (accessorType == IBaseAccessor.class) {
                return (T) new DummyBaseAccessor(modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            return null;
        }
    }

    /** Minimal {@link IBaseAccessor} implementation that simply wraps the supplied model object. */
    private static class DummyBaseAccessor implements IBaseAccessor {
        private final Object wrapped;

        DummyBaseAccessor(Object wrapped) {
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
            return "DummyBaseAccessor{" + wrapped + '}';
        }
    }

    /** Helper to create a {@link Property} with the supplied values. */
    private static Property createProperty(String name,
                                           String typeCode,
                                           String definition,
                                           int minCard,
                                           int maxCard,
                                           List<?> values) {
        // The first argument (base) can be null for the purpose of these unit tests.
        @SuppressWarnings("unchecked")
        List<org.hl7.fhir.instance.model.api.IBase> fhirValues = (List<org.hl7.fhir.instance.model.api.IBase>) values;
        return new Property(null, name, typeCode, definition, minCard, maxCard, fhirValues);
    }

    @Test
    public void testGetName() {
        Property p = createProperty("patientName", "string", "The name of the patient", 0, 1, new ArrayList<>());
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);
        assertEquals("patientName", accessor.getName());
    }

    @Test
    public void testGetTypeCode() {
        Property p = createProperty("age", "integer", "Patient age", 0, 1, new ArrayList<>());
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);
        assertEquals("integer", accessor.getTypeCode());
    }

    @Test
    public void testGetDefinition() {
        String def = "A short description of the element";
        Property p = createProperty("code", "code", def, 0, 1, new ArrayList<>());
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);
        assertEquals(def, accessor.getDefinition());
    }

    @Test
    public void testCardinality() {
        Property p = createProperty("identifier", "Identifier", "Patient identifier", 1, 3, new ArrayList<>());
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);
        assertEquals(1, accessor.getMinCardinality());
        assertEquals(3, accessor.getMaxCardinality());
    }

    @Test
    public void testHasValuesWhenEmpty() {
        Property p = createProperty("empty", "string", "no values", 0, 0, new ArrayList<>());
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);
        assertFalse(accessor.hasValues());
    }

    @Test
    public void testHasValuesWhenNotEmpty() {
        List<StringType> values = new ArrayList<>();
        values.add(new StringType("value1"));
        Property p = createProperty("filled", "string", "has values", 0, 1, values);
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);
        assertTrue(accessor.hasValues());
    }

    @Test
    public void testIsListTrueWhenMaxCardinalityGreaterThanOne() {
        Property p = createProperty("listProp", "string", "list example", 0, 5, new ArrayList<>());
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);
        assertTrue(accessor.isList());
    }

    @Test
    public void testIsListFalseWhenMaxCardinalityOne() {
        Property p = createProperty("singleProp", "string", "single example", 0, 1, new ArrayList<>());
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);
        assertFalse(accessor.isList());
    }

    @Test
    public void testGetValuesReturnsWrappedAccessors() {
        List<StringType> values = new ArrayList<>();
        values.add(new StringType("first"));
        values.add(new StringType("second"));
        Property p = createProperty("multi", "string", "multiple values", 0, 2, values);
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);

        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertEquals(2, result.size());
        // Verify that each element is a DummyBaseAccessor wrapping the original StringType.
        assertTrue(result.get(0) instanceof DummyBaseAccessor);
        assertTrue(result.get(1) instanceof DummyBaseAccessor);
        assertEquals(values.get(0), ((DummyBaseAccessor) result.get(0)).wrapped);
        assertEquals(values.get(1), ((DummyBaseAccessor) result.get(1)).wrapped);
    }

    @Test
    public void testToStringDelegatesToProperty() {
        Property p = createProperty("toStringTest", "string", "testing toString", 0, 1, new ArrayList<>());
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), p);
        assertEquals(p.toString(), accessor.toString());
    }
}
