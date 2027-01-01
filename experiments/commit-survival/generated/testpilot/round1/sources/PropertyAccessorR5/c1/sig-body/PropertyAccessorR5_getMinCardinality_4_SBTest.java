// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public int getMinCardinality()
// @Override
//     public int getMinCardinality() {
//         return this.property.getMinCardinality();
//     }
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

public class PropertyAccessorR5_getMinCardinality_4_SBTest {

    @Test
    public void testGetMinCardinality() throws Throwable {
        // An instance whose internal delegate can be replaced by a stub.
        PropertyAccessorR5 accessor = createAccessor();

        // Locate the delegate field ('property') somewhere in the class hierarchy.
        Field propertyField = findPropertyField();
        assertNotNull("PropertyAccessorR5 is expected to delegate to a 'property'", propertyField);
        propertyField.setAccessible(true);

        // Replace the delegate with a stub reporting a minimum cardinality of 2.
        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);
        propertyField.set(accessor, property);

        Method getMinCardinality = propertyType.getMethod("getMinCardinality");
        getMinCardinality.setAccessible(true);
        Mockito.when(getMinCardinality.invoke(property)).thenReturn(Integer.valueOf(2));

        // The accessor must hand over the minimum cardinality of its wrapped property.
        assertThat("getMinCardinality() must return the minimum cardinality of the wrapped property",
                accessor.getMinCardinality(), Matchers.is(2));

        // ... and it really has to ask the delegate for it.
        boolean forwarded = false;
        for (Invocation invocation : Mockito.mockingDetails(property).getInvocations()) {
            if ("getMinCardinality".equals(invocation.getMethod().getName())) {
                forwarded = true;
            }
        }
        assertTrue("getMinCardinality() has to be forwarded to the wrapped property", forwarded);
    }

    private static PropertyAccessorR5 createAccessor() {
        try {
            // Real methods are executed, no production constructor is required.
            return Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable notMockable) {
            for (Constructor<?> constructor : PropertyAccessorR5.class.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean mockable = true;
                for (int i = 0; i < parameterTypes.length; i++) {
                    if (parameterTypes[i].isPrimitive()) {
                        mockable = false;
                        break;
                    }
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
                if (!mockable) {
                    continue;
                }
                try {
                    constructor.setAccessible(true);
                    return (PropertyAccessorR5) constructor.newInstance(arguments);
                } catch (Throwable ignore) {
                    // try the next constructor
                }
            }
            throw new AssertionError("Unable to create a PropertyAccessorR5 instance");
        }
    }

    private static Field findPropertyField() {
        for (Class<?> type = PropertyAccessorR5.class; type != null; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField("property");
            } catch (NoSuchFieldException notHere) {
                // continue with the next entry of the class hierarchy
            }
        }
        return null;
    }
}
