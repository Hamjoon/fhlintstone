// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addFixedValue(ITypeFixedValue value)
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class TypeInformation_addFixedValue_5_STest {

    @Test
    public void testAddFixedValue() throws Exception {
        // The parameter type of addFixedValue(...) is resolved dynamically, so that the test
        // does not depend on the (possibly relocated) declaration of the fixed value interface.
        Method addFixedValue = findAddFixedValueMethod();
        Class<?> fixedValueType = addFixedValue.getParameterTypes()[0];

        Object fixedValue = Mockito.mock(fixedValueType);
        assertNotNull("Could not create a test instance of " + fixedValueType + ".", fixedValue);

        TypeInformation typeInformation = createTypeInformation();
        assertNotNull("Could not create an instance of TypeInformation.", typeInformation);

        addFixedValue.invoke(typeInformation, fixedValue);

        assertTrue("addFixedValue(...) did not store the given fixed value.",
                holdsFixedValue(typeInformation, fixedValue));
    }

    private static Method findAddFixedValueMethod() throws NoSuchMethodException {
        for (Class<?> current = TypeInformation.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if ("addFixedValue".equals(method.getName())
                        && method.getParameterCount() == 1
                        && !method.isSynthetic()) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new NoSuchMethodException("TypeInformation#addFixedValue");
    }

    /**
     * Creates a TypeInformation instance using the constructor with the fewest parameters and
     * fills the parameters with harmless dummy values (mocks for reference types).
     */
    private static TypeInformation createTypeInformation() throws Exception {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : TypeInformation.class.getDeclaredConstructors()) {
            if (chosen == null || candidate.getParameterCount() < chosen.getParameterCount()) {
                chosen = candidate;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException("TypeInformation declares no constructor.");
        }
        chosen.setAccessible(true);

        Class<?>[] parameterTypes = chosen.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = dummyValue(parameterTypes[i]);
        }
        return (TypeInformation) chosen.newInstance(arguments);
    }

    private static Object dummyValue(Class<?> type) {
        if (type.isPrimitive()) {
            if (type == boolean.class) return Boolean.FALSE;
            if (type == byte.class) return (byte) 0;
            if (type == char.class) return (char) 0;
            if (type == short.class) return (short) 0;
            if (type == int.class) return Integer.valueOf(0);
            if (type == long.class) return Long.valueOf(0L);
            if (type == float.class) return Float.valueOf(0f);
            if (type == double.class) return Double.valueOf(0d);
            return null;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable throwable) {
            return null;
        }
    }

    /**
     * Checks whether the given value is kept by the instance, either in a field or behind a
     * getter returning a collection.
     */
    private static boolean holdsFixedValue(Object target, Object value) throws Exception {
        for (Class<?> current = target.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {

            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic()) {
                    continue;
                }
                field.setAccessible(true);
                if (contains(field.get(target), value)) {
                    return true;
                }
            }

            for (Method method : current.getDeclaredMethods()) {
                if (method.getParameterCount() != 0
                        || !method.getName().startsWith("get")
                        || !Collection.class.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                try {
                    method.setAccessible(true);
                    if (contains(method.invoke(target), value)) {
                        return true;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // ignore accessors that cannot be evaluated
                }
            }
        }
        return false;
    }

    private static boolean contains(Object holder, Object value) {
        return holder instanceof Collection && ((Collection<?>) holder).contains(value);
    }
}
