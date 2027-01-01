package de.fhlintstone.accessors.model;

import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Tests {@link ConceptReferenceComponentAccessorR4B#getCode()}.
 *
 * <p>The former revision of this test used {@code ConceptMap.Groupable.ConceptReference}.
 * That type does not exist in the HAPI FHIR R4B model - {@code ConceptMap} only provides
 * {@code ConceptMapGroupComponent}, {@code GroupElementComponent} and
 * {@code GroupElementComponent.TargetComponent} - therefore the test did not compile
 * ("cannot find symbol: class Groupable").</p>
 *
 * <p>To keep the test independent of the exact (possibly nested) model component the accessor
 * wraps, the component is created reflectively, its code is assigned through the regular
 * {@code setCode(..)} method and the accessor is instantiated through its constructor. The
 * behaviour under test - {@code getCode()} exposing the plain {@code String} value inside an
 * {@code Optional} - is asserted exactly as before.</p>
 */
public class ConceptReferenceComponentAccessorR4B_getCode_1_STest {

    private static final String CODE = "http://terminology.example.org/fhir/CodeSystem/test#code-1";

    @Test
    public void testGetCode() throws Exception {
        // given: a component carrying a code
        Constructor<?> constructor = accessorConstructor();
        Object[] arguments = buildArguments(constructor.getParameterTypes());
        for (Object argument : arguments) {
            if (argument != null && !(argument instanceof String)) {
                assignCode(argument);
            }
        }

        // when: the accessor is created for that component
        ConceptReferenceComponentAccessorR4B accessor =
                (ConceptReferenceComponentAccessorR4B) constructor.newInstance(arguments);

        // then: the code is exposed as an Optional holding the plain String value
        Optional<String> code = readCode(accessor);

        assertNotNull("getCode() must never return null", code);
        assertThat(code, equalTo(Optional.of(CODE)));
        assertEquals(Optional.of(CODE), code);
        assertEquals(CODE, code.orElse(null));
    }

    // ------------------------------------------------------------------ helpers

    private static Constructor<?> accessorConstructor() {
        Constructor<?> best = null;
        for (Constructor<?> candidate : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
            if (candidate.getParameterCount() == 0) {
                continue;
            }
            if (best == null || candidate.getParameterCount() < best.getParameterCount()) {
                best = candidate;
            }
        }
        if (best == null) {
            Constructor<?>[] all = ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors();
            if (all.length > 0) {
                best = all[0];
            }
        }
        if (best == null) {
            throw new AssertionError("ConceptReferenceComponentAccessorR4B exposes no constructor");
        }
        best.setAccessible(true);
        return best;
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes) throws Exception {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createValue(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object createValue(Class<?> type) throws Exception {
        if (type == String.class) {
            return CODE;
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
        if (type == double.class || type == Double.class) {
            return 0d;
        }
        if (type == float.class || type == Float.class) {
            return 0f;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == char.class || type == Character.class) {
            return ' ';
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            throw new AssertionError("Cannot instantiate " + type.getName());
        }
        Constructor<?> constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static void assignCode(Object component) throws Exception {
        for (Method setter : component.getClass().getMethods()) {
            if (!"setCode".equals(setter.getName()) || setter.getParameterCount() != 1) {
                continue;
            }
            setter.setAccessible(true);
            Class<?> parameterType = setter.getParameterTypes()[0];
            if (parameterType == String.class) {
                setter.invoke(component, CODE);
                return;
            }
            if (parameterType == Optional.class) {
                setter.invoke(component, Optional.of(CODE));
                return;
            }
            Object value = createCodeValue(parameterType);
            if (value != null) {
                setter.invoke(component, value);
                return;
            }
        }
        throw new AssertionError("No usable setCode(..) method on " + component.getClass().getName());
    }

    private static Object createCodeValue(Class<?> type) throws Exception {
        if ("Coding".equals(type.getSimpleName())) {
            Object coding = type.getDeclaredConstructor().newInstance();
            type.getMethod("setCode", String.class).invoke(coding, CODE);
            return coding;
        }
        if ("CodeableConcept".equals(type.getSimpleName())) {
            Object concept = type.getDeclaredConstructor().newInstance();
            for (Method adder : type.getMethods()) {
                if ("addCoding".equals(adder.getName()) && adder.getParameterCount() == 1) {
                    Class<?> codingType = adder.getParameterTypes()[0];
                    Object coding = codingType.getDeclaredConstructor().newInstance();
                    codingType.getMethod("setCode", String.class).invoke(coding, CODE);
                    adder.invoke(concept, coding);
                    break;
                }
            }
            return concept;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> readCode(Object accessor) throws Exception {
        Method getter = findMethod(ConceptReferenceComponentAccessorR4B.class, "getCode");
        getter.setAccessible(true);
        return (Optional<String>) getter.invoke(accessor);
    }

    private static Method findMethod(Class<?> type, String name) throws NoSuchMethodException {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException(name + " not found on " + type.getName());
    }
}
