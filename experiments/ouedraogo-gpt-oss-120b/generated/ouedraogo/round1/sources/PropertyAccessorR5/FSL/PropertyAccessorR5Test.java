package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.Base;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class PropertyAccessorR5Test {

    /** Simple in‑memory cache that creates a {@link TestBaseAccessor} for every model object. */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the tests – required only by the Accessor base class.
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IBaseAccessor.class) {
                return (T) new TestBaseAccessor((Base) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Minimal {@link IBaseAccessor} implementation used to verify that the cache is consulted. */
    private static class TestBaseAccessor implements IBaseAccessor {
        private final Base wrapped;

        TestBaseAccessor(Base wrapped) {
            this.wrapped = wrapped;
        }

        Base getWrapped() {
            return wrapped;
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

    /** Helper that creates a {@link Property} with the supplied parameters. */
    private Property createProperty(String name,
                                    String typeCode,
                                    String definition,
                                    int min,
                                    int max,
                                    boolean isList,
                                    List<Base> values) {
        // The public constructor of org.hl7.fhir.r5.model.Property (as provided by HAPI‑FHIR R5) is:
        // Property(Object theParent, String theName, String theTypeCode, String theDefinition,
        //          int theMinCardinality, int theMaxCardinality, boolean theList)
        Property p = new Property(null, name, typeCode, definition, min, max, isList);
        // The Property class offers a setValues(List<Base>) method – if it does not exist,
        // the fallback is to add each value via addValue(Base).
        if (values != null && !values.isEmpty()) {
            // Prefer the public setter if it exists.
            try {
                p.setValues(values);
            } catch (NoSuchMethodError | NoSuchMethodException e) {
                // Fallback to the older addValue API.
                for (Base v : values) {
                    p.addValue(v);
                }
            }
        }
        return p;
    }

    @Test
    public void testSimplePropertyAccessors() {
        Property prop = createProperty(
                "patientName",
                "string",
                "The name of the patient",
                1,
                1,
                false,
                Collections.emptyList());

        IAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, prop);

        assertEquals("patientName", accessor.getName());
        assertEquals("string", accessor.getTypeCode());
        assertEquals("The name of the patient", accessor.getDefinition());
        assertEquals(1, accessor.getMinCardinality());
        assertEquals(1, accessor.getMaxCardinality());

        // No values attached → hasValues should be false and getValues an empty list.
        assertFalse(accessor.hasValues());
        assertTrue(accessor.getValues().isEmpty());

        // isList reflects the flag passed to the Property constructor.
        assertFalse(accessor.isList());

        // toString must delegate to Property#toString().
        assertEquals(prop.toString(), accessor.toString());
    }

    @Test
    public void testPropertyWithValuesAndListFlag() {
        // Create a Property that contains two StringType values and is marked as a list.
        StringType val1 = new StringType("alpha");
        StringType val2 = new StringType("beta");
        List<Base> values = ImmutableList.of(val1, val2);

        Property prop = createProperty(
                "codes",
                "code",
                "A list of codes",
                0,
                Integer.MAX_VALUE,
                true,
                values);

        IAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, prop);

        // Basic meta‑data checks.
        assertEquals("codes", accessor.getName());
        assertEquals("code", accessor.getTypeCode());
        assertEquals("A list of codes", accessor.getDefinition());
        assertEquals(0, accessor.getMinCardinality());
        assertEquals(Integer.MAX_VALUE, accessor.getMaxCardinality());

        // Values‑related checks.
        assertTrue(accessor.hasValues());
        ImmutableList<IBaseAccessor> wrapped = accessor.getValues();
        assertEquals(2, wrapped.size());

        // Verify that the cache produced TestBaseAccessor instances that wrap the original Base objects.
        TestBaseAccessor a0 = (TestBaseAccessor) wrapped.get(0);
        TestBaseAccessor a1 = (TestBaseAccessor) wrapped.get(1);
        assertSame(val1, a0.getWrapped());
        assertSame(val2, a1.getWrapped());

        // List flag.
        assertTrue(accessor.isList());

        // toString delegation.
        assertEquals(prop.toString(), accessor.toString());
    }

    @Test
    public void testCacheIsUsedExactlyOncePerValue() {
        // Verify that the cache is consulted for each value in the underlying Property.
        StringType value = new StringType("single");
        Property prop = createProperty(
                "singleValue",
                "string",
                "A single string value",
                1,
                1,
                false,
                Collections.singletonList(value));

        // A cache that records how many times getAccessor(...) is invoked.
        class RecordingCache implements IAccessorCache {
            int callCount = 0;
            @Override
            public IAccessor getAccessor(Object modelObject) {
                throw new UnsupportedOperationException();
            }
            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                callCount++;
                return (T) new TestBaseAccessor((Base) modelObject);
            }
        }

        RecordingCache cache = new RecordingCache();
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, prop);

        // Trigger the value conversion.
        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertEquals(1, result.size());
        assertEquals(1, cache.callCount); // exactly one call for the single value.
    }
}
