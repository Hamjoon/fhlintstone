// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Unit test for ConceptPropertyComponentAccessorR4B#getValue().
 */
public class ConceptPropertyComponentAccessorR4B_getValue_2_SUTest {

    /** Candidate locations of the wrapped FHIR component (R4 / R4B / R5). */
    private static final String[] COMPONENT_CLASS_NAMES = {
            "org.hl7.fhir.r4.model.ConceptPropertyComponent",
            "org.hl7.fhir.r4b.model.ConceptPropertyComponent",
            "org.hl7.fhir.r5.model.ConceptPropertyComponent"
    };

    @Test
    public void testGetValue() throws Exception {
        // given a concept property component that carries a value
        Object component = newConceptPropertyComponent(true);
        ConceptPropertyComponentAccessorR4B accessor = newAccessor(component);

        // when the value is requested
        Optional<?> value = accessor.getValue();

        // then an accessor for that value is delivered
        assertThat("getValue() must never return null", value, Matchers.notNullValue());
        assertThat("getValue() must return the accessor of the value of the component",
                value.isPresent(), Matchers.is(true));
        assertThat("the accessor returned by getValue() must not be null",
                value.get(), Matchers.notNullValue());

        // given a concept property component that carries no value at all ...
        ConceptPropertyComponentAccessorR4B emptyAccessor = newAccessor(newConceptPropertyComponent(false));

        // ... then getValue() reports the absence of a value instead of failing
        Optional<?> emptyValue = emptyAccessor.getValue();
        assertThat("getValue() must never return null", emptyValue, Matchers.notNullValue());
        assertThat("getValue() must be empty if the component does not carry a value",
                emptyValue.isPresent(), Matchers.is(false));
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Creates a (possibly valued) concept property component of the FHIR version on the classpath. */
    private static Object newConceptPropertyComponent(boolean withValue) throws Exception {
        Class<?> componentClass = findComponentClass();
        Object component = componentClass.getDeclaredConstructor().newInstance();
        if (!withValue) {
            return component;
        }

        String packageName = componentClass.getName()
                .substring(0, componentClass.getName().lastIndexOf('.'));

        // a codeable concept is the most typical value of a concept property
        try {
            Class<?> codeableConceptClass = Class.forName(packageName + ".CodeableConcept");
            Object codeableConcept = codeableConceptClass.getDeclaredConstructor().newInstance();
            Class<?> codingClass = Class.forName(packageName + ".Coding");
            Object coding = codingClass.getDeclaredConstructor().newInstance();
            invokeSimpleSetter(coding, "setSystem", "http://terminology.hl7.org/CodeSystem/v3-ActReason");
            invokeSimpleSetter(coding, "setCode", "TEST");
            Method addCoding = findMethod(codeableConceptClass, "addCoding", codingClass);
            if (addCoding != null) {
                addCoding.invoke(codeableConcept, coding);
            }
            Method setter = findMethod(componentClass, "setValueCodeableConcept", codeableConceptClass);
            if (setter != null) {
                setter.invoke(component, codeableConcept);
                return component;
            }
        } catch (ClassNotFoundException ignored) {
            // fall through to the simple value types below
        }

        if (invokeSimpleSetter(component, "setValueString", "TEST")) {
            return component;
        }
        if (invokeSimpleSetter(component, "setValueInteger", 1)) {
            return component;
        }
        if (invokeSimpleSetter(component, "setValueBoolean", Boolean.TRUE)) {
            return component;
        }

        fail("Could not set a value on " + componentClass.getName());
        return component;
    }

    private static Class<?> findComponentClass() {
        for (String name : COMPONENT_CLASS_NAMES) {
            try {
                return Class.forName(name);
            } catch (ClassNotFoundException ignored) {
                // try the next candidate
            }
        }
        fail("No ConceptPropertyComponent class found on the classpath, tried: "
                + Arrays.toString(COMPONENT_CLASS_NAMES));
        return null;
    }

    /** Builds the accessor under test in the most forgiving way possible. */
    private static ConceptPropertyComponentAccessorR4B newAccessor(Object component) {
        Class<?> accessorClass = ConceptPropertyComponentAccessorR4B.class;
        List<String> attempts = new ArrayList<>();

        // 1) any constructor of the class under test
        for (Constructor<?> constructor : accessorClass.getDeclaredConstructors()) {
            if (constructor.isSynthetic()) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                Object instance = constructor.newInstance(
                        buildArguments(constructor.getParameterTypes(), component));
                if (instance instanceof ConceptPropertyComponentAccessorR4B) {
                    return (ConceptPropertyComponentAccessorR4B) instance;
                }
            } catch (Throwable t) {
                attempts.add(describe(constructor.toGenericString(), t));
            }
        }

        // 2) any static factory method returning such an accessor
        for (Method method : accessorClass.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || method.isSynthetic()) {
                continue;
            }
            if (!accessorClass.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            try {
                method.setAccessible(true);
                Object instance = method.invoke(null,
                        buildArguments(method.getParameterTypes(), component));
                if (instance instanceof ConceptPropertyComponentAccessorR4B) {
                    return (ConceptPropertyComponentAccessorR4B) instance;
                }
            } catch (Throwable t) {
                attempts.add(describe(method.toGenericString(), t));
            }
        }

        // 3) instantiate without a constructor and inject the state reflectively
        try {
            ConceptPropertyComponentAccessorR4B instance = Mockito.mock(
                    ConceptPropertyComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
            injectState(instance, component);
            return instance;
        } catch (Throwable t) {
            attempts.add(describe("Mockito.mock(ConceptPropertyComponentAccessorR4B.class)", t));
        }

        fail("Could not create an instance of " + accessorClass.getName() + ". Attempts: " + attempts);
        return null;
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, Object component) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = buildArgument(parameterTypes[i], component);
        }
        return arguments;
    }

    private static Object buildArgument(Class<?> type, Object component) {
        if (component != null && type.isInstance(component)) {
            return component;
        }
        if (IAccessorCache.class.isAssignableFrom(type)) {
            return Mockito.mock(IAccessorCache.class);
        }
        if (type.isInterface() && !type.isEnum()) {
            return Mockito.mock(type);
        }
        if (type == String.class) {
            return "";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }

    private static void injectState(Object target, Object component) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Class<?> fieldType = field.getType();
                    if (component != null && fieldType.isInstance(component)) {
                        field.set(target, component);
                    } else if (IAccessorCache.class.isAssignableFrom(fieldType)) {
                        field.set(target, Mockito.mock(IAccessorCache.class));
                    }
                } catch (Throwable ignored) {
                    // the field cannot be filled - that is acceptable
                }
            }
        }
    }

    private static boolean invokeSimpleSetter(Object target, String name, Object value) {
        try {
            Method method = findMethod(target.getClass(), name, value.getClass());
            if (method == null) {
                return false;
            }
            method.invoke(target, value);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static Method findMethod(Class<?> type, String name, Class<?> parameterType) {
        Method[] methods = type.getMethods();
        Method fallback = null;
        for (Method method : methods) {
            if (!method.getName().equals(name)) {
                continue;
            }
            if (parameterType == null) {
                if (fallback == null) {
                    fallback = method;
                }
                continue;
            }
            Class<?>[] parameterTypes = method.getParameterTypes();
            if (parameterTypes.length == 1 && isAssignable(parameterTypes[0], parameterType)) {
                return method;
            }
        }
        if (fallback != null) {
            return fallback;
        }
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 1) {
                return method;
            }
        }
        return null;
    }

    private static boolean isAssignable(Class<?> declared, Class<?> actual) {
        Class<?> declaredWrapper = wrap(declared);
        Class<?> actualWrapper = wrap(actual);
        return declaredWrapper.isAssignableFrom(actualWrapper);
    }

    private static Class<?> wrap(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.class;
        }
        if (type == int.class) {
            return Integer.class;
        }
        if (type == long.class) {
            return Long.class;
        }
        if (type == double.class) {
            return Double.class;
        }
        if (type == float.class) {
            return Float.class;
        }
        return type;
    }

    private static String describe(String signature, Throwable t) {
        return signature + " failed with " + t;
    }
}
