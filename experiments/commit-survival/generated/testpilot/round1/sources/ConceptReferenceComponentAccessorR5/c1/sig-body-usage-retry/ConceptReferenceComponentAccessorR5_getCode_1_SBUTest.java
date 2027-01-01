// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ConceptReferenceComponentAccessorR5_getCode_1_SBUTest {

    private static final String EXPECTED_CODE = "LOINC#1234-5";

    @Test
    public void testGetCode() throws Exception {
        Class<?> accessorClass = ConceptReferenceComponentAccessorR5.class;

        // Resolve the declared type of the wrapped component through reflection so the
        // test does not hard-code the concrete FHIR type name.
        Field componentField = findWrappedComponentField(accessorClass);
        assertNotNull("Could not determine the type of the wrapped component", componentField);
        componentField.setAccessible(true);
        Class<?> componentType = componentField.getType();

        // Build a mock of the component that reports having a code.
        Object component = Mockito.mock(componentType);

        stubHasCode(componentType, component);
        Class<?> codeType = stubGetCode(componentType, component);

        // Instantiate the accessor, filling any additional constructor parameters.
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(accessorClass, component);
        assertNotNull("Could not instantiate the accessor under test", accessor);

        Optional<String> result = accessor.getCode();

        assertNotNull("The accessor must return an Optional", result);
        assertTrue("The accessor must report a code when the component has one", result.isPresent());

        if (String.class.equals(codeType)) {
            assertThat(result, is(equalTo(Optional.of(EXPECTED_CODE))));
        }
    }

    // ------------------------------------------------------------------ helpers

    private static Field findWrappedComponentField(Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getName().toLowerCase().contains("component")) {
                    return field;
                }
            }
        }
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive() || fieldType.isEnum()
                        || String.class.equals(fieldType)
                        || IAccessorCache.class.isAssignableFrom(fieldType)) {
                    continue;
                }
                return field;
            }
        }
        return null;
    }

    private static void stubHasCode(Class<?> componentType, Object component) {
        try {
            Method method = componentType.getMethod("hasCode");
            Class<?> returnType = method.getReturnType();
            if (!boolean.class.equals(returnType) && !Boolean.class.equals(returnType)) {
                return;
            }
            Object invocationResult = method.invoke(component);
            if (invocationResult != null) {
                Mockito.when((Boolean) invocationResult).thenReturn(Boolean.TRUE);
            }
        } catch (Throwable ignored) {
            // No boolean hasCode() available - nothing to stub.
        }
    }

    private static Class<?> stubGetCode(Class<?> componentType, Object component) {
        Method method;
        try {
            method = componentType.getMethod("getCode");
        } catch (NoSuchMethodException e) {
            return null;
        }

        Class<?> returnType = method.getReturnType();
        Object stubbedValue;
        if (String.class.equals(returnType)) {
            stubbedValue = EXPECTED_CODE;
        } else if (returnType.isPrimitive()) {
            stubbedValue = defaultValue(returnType);
        } else if (isMockable(returnType)) {
            try {
                stubbedValue = Mockito.mock(returnType);
                stubTextualGetters(returnType, stubbedValue);
            } catch (Throwable t) {
                return returnType;
            }
        } else {
            return returnType;
        }

        try {
            Object invocationResult = method.invoke(component);
            Mockito.when(invocationResult).thenReturn(stubbedValue);
        } catch (Throwable ignored) {
            // Stubbing not possible - keep the default answer.
        }
        return returnType;
    }

    private static void stubTextualGetters(Class<?> type, Object mock) {
        stubStringMethod(type, mock, "getSystem", "LOINC");
        stubStringMethod(type, mock, "getCode", "1234-5");
        stubStringMethod(type, mock, "getValue", "1234-5");
        stubStringMethod(type, mock, "getId", "1234-5");
        stubStringMethod(type, mock, "getDisplay", "Display");
        stubStringMethod(type, mock, "getText", "Text");
    }

    private static void stubStringMethod(Class<?> type, Object mock, String name, String value) {
        try {
            Method method = type.getMethod(name);
            if (!String.class.equals(method.getReturnType())) {
                return;
            }
            Object invocationResult = method.invoke(mock);
            if (invocationResult != null) {
                Mockito.when((String) invocationResult).thenReturn(value);
            }
        } catch (Throwable ignored) {
            // Getter not available - ignore.
        }
    }

    private static ConceptReferenceComponentAccessorR5 createAccessor(Class<?> accessorClass,
                                                                     Object component) {
        List<Constructor<?>> constructors = new ArrayList<>();
        for (Class<?> current = accessorClass; current != null && current != Object.class;
             current = current.getSuperclass()) {
            constructors.addAll(Arrays.asList(current.getDeclaredConstructors()));
        }

        constructors.sort(new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                int diff = Boolean.compare(!acceptsComponent(left), !acceptsComponent(right));
                if (diff != 0) {
                    return diff;
                }
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        Throwable lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Object[] arguments = buildArguments(constructor.getParameterTypes(), component);
                if (arguments == null) {
                    continue;
                }
                return (ConceptReferenceComponentAccessorR5) constructor.newInstance(arguments);
            } catch (Throwable t) {
                lastFailure = t;
            }
        }

        // Last resort: a static factory method returning the accessor.
        for (Method method : accessorClass.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())
                    || !accessorClass.equals(method.getReturnType())) {
                continue;
            }
            try {
                method.setAccessible(true);
                Object[] arguments = buildArguments(method.getParameterTypes(), component);
                if (arguments == null) {
                    continue;
                }
                return (ConceptReferenceComponentAccessorR5) method.invoke(null, arguments);
            } catch (Throwable t) {
                lastFailure = t;
            }
        }

        throw new AssertionError("Could not instantiate the accessor under test", lastFailure);
    }

    private static boolean acceptsComponent(Constructor<?> constructor) {
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isAssignableFrom(Object.class) && parameterType != Object.class) {
                // handled below
            }
            if (parameterType.getName().endsWith("Component")
                    || parameterType.getSimpleName().contains("Component")) {
                return true;
            }
        }
        return false;
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, Object component) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            try {
                if (parameterType.isInstance(component)) {
                    arguments[i] = component;
                } else if (IAccessorCache.class.isAssignableFrom(parameterType)
                        || parameterType.isInterface()) {
                    arguments[i] = Mockito.mock(parameterType);
                } else if (parameterType.isEnum()) {
                    Object[] constants = parameterType.getEnumConstants();
                    arguments[i] = (constants != null && constants.length > 0) ? constants[0] : null;
                } else if (String.class.equals(parameterType)) {
                    arguments[i] = "";
                } else if (Optional.class.equals(parameterType)) {
                    arguments[i] = Optional.empty();
                } else if (parameterType.isArray()) {
                    arguments[i] = Array.newInstance(parameterType.getComponentType(), 0);
                } else if (parameterType.isPrimitive()) {
                    arguments[i] = defaultValue(parameterType);
                } else if (isMockable(parameterType)) {
                    arguments[i] = Mockito.mock(parameterType);
                } else {
                    return null;
                }
            } catch (Throwable t) {
                return null;
            }
        }
        return arguments;
    }

    private static boolean isMockable(Class<?> type) {
        return !type.isPrimitive()
                && (type.isInterface() || !Modifier.isFinal(type.getModifiers()));
    }

    private static Object defaultValue(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return (byte) 0;
        }
        if (short.class.equals(type)) {
            return (short) 0;
        }
        if (int.class.equals(type)) {
            return 0;
        }
        if (long.class.equals(type)) {
            return 0L;
        }
        if (float.class.equals(type)) {
            return 0f;
        }
        if (double.class.equals(type)) {
            return 0d;
        }
        if (char.class.equals(type)) {
            return (char) 0;
        }
        return null;
    }
}
