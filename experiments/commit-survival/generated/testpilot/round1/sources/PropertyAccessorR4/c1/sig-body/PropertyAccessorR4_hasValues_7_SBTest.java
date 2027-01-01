// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public boolean hasValues()
// @Override
//     public boolean hasValues() {
//         return this.property.hasValues();
//     }
public class PropertyAccessorR4_hasValues_7_SBTest {

    /**
     * Searches the whole class hierarchy for the field that stores the wrapped property.
     */
    private static Field findPropertyField(final Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                final Field field = current.getDeclaredField("property");
                field.setAccessible(true);
                return field;
            } catch (final NoSuchFieldException ignored) {
                // keep walking up the hierarchy
            }
        }
        return null;
    }

    /**
     * Searches the whole class hierarchy for a parameterless method with the given name.
     */
    private static Method findMethod(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                final Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (final NoSuchMethodException ignored) {
                // keep walking up the hierarchy
            }
        }
        throw new IllegalStateException("No method '" + name + "()' found on " + type.getName());
    }

    /**
     * Builds a PropertyAccessorR4 around the given (mocked) property, no matter which
     * constructor signature the accessor declares.
     */
    private static PropertyAccessorR4 newAccessor(final Object property) throws Exception {
        final Field propertyField = findPropertyField(PropertyAccessorR4.class);
        assertNotNull("PropertyAccessorR4 is expected to hold a 'property'", propertyField);

        for (final Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(property)) {
                    arguments[i] = property;
                } else if (parameterTypes[i].isPrimitive()) {
                    resolvable = false;
                    break;
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    } catch (final RuntimeException cannotMock) {
                        resolvable = false;
                        break;
                    }
                }
            }

            if (!resolvable) {
                continue;
            }

            try {
                return (PropertyAccessorR4) constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException ignored) {
                // try the next candidate constructor
            }
        }

        // Fallback: instantiate without running a constructor and inject the property directly.
        final PropertyAccessorR4 accessor =
                Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        propertyField.set(accessor, property);
        return accessor;
    }

    @Test
    public void testHasValues() throws Exception {
        final Class<?> propertyType = findPropertyField(PropertyAccessorR4.class).getType();
        final Object property = Mockito.mock(propertyType);
        final Method propertyHasValues = findMethod(propertyType, "hasValues");

        // property reports that it holds values -> the accessor must report the same
        Mockito.when(propertyHasValues.invoke(property)).thenReturn(Boolean.TRUE);
        final PropertyAccessorR4 accessor = newAccessor(property);
        assertThat(accessor.hasValues(), Matchers.is(true));

        // property reports that it holds no values -> the accessor must follow it
        Mockito.when(propertyHasValues.invoke(property)).thenReturn(Boolean.FALSE);
        assertThat(accessor.hasValues(), Matchers.is(false));
    }
}
