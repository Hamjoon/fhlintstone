// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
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

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public boolean isList()
// @Override
//     public boolean isList() {
//         return this.property.isList();
//     }
public class PropertyAccessorR4B_isList_8_SBTest {

    /** Name of the field the implementation delegates to. */
    private static final String PROPERTY_FIELD_NAME = "property";

    @Test
    public void testIsList() throws Exception {
        Field propertyField = findField(PropertyAccessorR4B.class, PROPERTY_FIELD_NAME);
        assertNotNull("PropertyAccessorR4B is expected to hold a '" + PROPERTY_FIELD_NAME + "' field", propertyField);
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();

        // --- the wrapped property reports that it is a list -------------------
        Object listProperty = Mockito.mock(propertyType);
        stubIsList(propertyType, listProperty, true);

        PropertyAccessorR4B listAccessor = newAccessor(propertyField, listProperty);
        assertThat("isList() must return the value of the wrapped property",
                listAccessor.isList(), Matchers.is(true));

        // --- the wrapped property reports that it is not a list ---------------
        Object singleProperty = Mockito.mock(propertyType);
        stubIsList(propertyType, singleProperty, false);

        PropertyAccessorR4B singleAccessor = newAccessor(propertyField, singleProperty);
        assertThat("isList() must return the value of the wrapped property",
                singleAccessor.isList(), Matchers.is(false));
    }

    /**
     * Creates a PropertyAccessorR4B whose 'property' field points to the given mock.
     * The real implementation of isList() is executed.
     */
    private static PropertyAccessorR4B newAccessor(final Field propertyField, final Object property) throws Exception {
        try {
            PropertyAccessorR4B accessor =
                    Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
            propertyField.set(accessor, property);
            return accessor;
        } catch (RuntimeException mockingProblem) {
            // fall back to a genuine construction if the class cannot be mocked
            return constructedAccessor(propertyField, property);
        }
    }

    /** Builds an instance by invoking a constructor, filling every parameter with a mock. */
    private static PropertyAccessorR4B constructedAccessor(final Field propertyField, final Object property)
            throws Exception {
        for (Constructor<?> constructor : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (propertyField.getType().equals(parameterTypes[i])) {
                    arguments[i] = property;
                } else if (parameterTypes[i].isInterface() || !parameterTypes[i].isPrimitive()) {
                    try {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    } catch (RuntimeException notMockable) {
                        usable = false;
                        break;
                    }
                } else {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next constructor
            }
        }
        throw new IllegalStateException("Unable to create a PropertyAccessorR4B instance");
    }

    /** Stubs isList() of the given mock to return the requested value. */
    private static void stubIsList(final Class<?> propertyType, final Object propertyMock, final boolean value)
            throws Exception {
        Method isList = isListMethod(propertyType);
        Boolean recorded = (Boolean) isList.invoke(propertyMock); // registers the stubbing invocation
        Mockito.when(recorded).thenReturn(value);
    }

    private static Method isListMethod(final Class<?> type) throws NoSuchMethodException {
        try {
            return type.getMethod("isList");
        } catch (NoSuchMethodException notPublic) {
            Method method = type.getDeclaredMethod("isList");
            method.setAccessible(true);
            return method;
        }
    }

    /** Looks the field up in the class itself and in its super classes. */
    private static Field findField(final Class<?> type, final String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException notDeclaredHere) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
