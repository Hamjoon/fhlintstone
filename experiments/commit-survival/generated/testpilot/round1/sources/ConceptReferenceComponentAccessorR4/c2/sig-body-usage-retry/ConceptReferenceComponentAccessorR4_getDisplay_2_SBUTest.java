// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_SBUTest {

    private static final String DATA_ABSENT_REASON_SYSTEM =
            "http://terminology.hl7.org/CodeSystem/data-absent-reason";

    @Test
    public void testGetDisplay() throws Exception {
        // --- case 1: the wrapped component provides a display -------------------
        CodeableConcept withDisplay = new CodeableConcept();
        withDisplay.addCoding(new Coding(DATA_ABSENT_REASON_SYSTEM, "asked-declined", "Asked But Declined"));

        ConceptReferenceComponentAccessorR4 accessor = newAccessor(withDisplay);
        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("getDisplay() must be present when the component has a display", display.isPresent());
        assertEquals("Asked But Declined", display.get());

        // --- case 2: the wrapped component provides no display ------------------
        CodeableConcept withoutDisplay = new CodeableConcept();
        withoutDisplay.addCoding(new Coding(DATA_ABSENT_REASON_SYSTEM, "not-asked", null));

        ConceptReferenceComponentAccessorR4 emptyAccessor = newAccessor(withoutDisplay);
        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("getDisplay() must be empty when the component has no display", emptyDisplay.isPresent());
    }

    /**
     * Builds the accessor under test. The previous version of this helper only accepted
     * parameters that were either assignable from {@link CodeableConcept} or from
     * {@link IAccessorCache}; every other constructor signature made the helper bail out
     * with "Could not instantiate ...". The version below tries every declared constructor
     * and fills the parameters with sensible candidates (the component, its first coding,
     * mocks for interfaces/abstract/non-final types, defaults for primitives, ...) and only
     * falls back to a real-method mock with reflective field injection as a last resort.
     */
    private static ConceptReferenceComponentAccessorR4 newAccessor(CodeableConcept component) throws Exception {
        Coding coding = component.getCodingFirstRep();
        List<String> problems = new ArrayList<>();

        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            for (Object[] arguments : argumentCombinations(parameterTypes, component, coding)) {
                try {
                    constructor.setAccessible(true);
                    return (ConceptReferenceComponentAccessorR4) constructor.newInstance(arguments);
                } catch (Throwable t) {
                    problems.add(describe(constructor) + " -> " + rootCause(t));
                }
            }
        }

        // Last resort: create the instance without running a constructor and inject the data.
        try {
            ConceptReferenceComponentAccessorR4 accessor =
                    mock(ConceptReferenceComponentAccessorR4.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
            injectData(accessor, component, coding);
            return accessor;
        } catch (Throwable t) {
            problems.add("fallback mock -> " + rootCause(t));
        }

        throw new IllegalStateException(
                "Could not instantiate ConceptReferenceComponentAccessorR4: " + problems);
    }

    private static List<Object[]> argumentCombinations(Class<?>[] parameterTypes,
                                                       CodeableConcept component,
                                                       Coding coding) {
        List<List<Object>> optionsPerParameter = new ArrayList<>();
        for (Class<?> type : parameterTypes) {
            List<Object> options = new ArrayList<>();

            if (type.isAssignableFrom(component.getClass())) {
                options.add(component);
            }
            if (type.isAssignableFrom(coding.getClass())) {
                options.add(coding);
            }
            if (type == String.class) {
                options.add("");
            }
            if (type.isPrimitive()) {
                options.add(defaultPrimitive(type));
            } else if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                if (constants != null && constants.length > 0) {
                    options.add(constants[0]);
                }
            } else if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
                Object mock = tryMock(type);
                if (mock != null) {
                    options.add(mock);
                }
            }
            if (options.isEmpty()) {
                options.add(null);
            }
            optionsPerParameter.add(options);
        }

        List<Object[]> result = new ArrayList<>();
        combine(optionsPerParameter, 0, new Object[parameterTypes.length], result, 64);
        return result;
    }

    private static void combine(List<List<Object>> optionsPerParameter,
                                int index,
                                Object[] current,
                                List<Object[]> result,
                                int limit) {
        if (result.size() >= limit) {
            return;
        }
        if (index == optionsPerParameter.size()) {
            result.add(current.clone());
            return;
        }
        for (Object option : optionsPerParameter.get(index)) {
            current[index] = option;
            combine(optionsPerParameter, index + 1, current, result, limit);
            if (result.size() >= limit) {
                return;
            }
        }
    }

    private static Object tryMock(Class<?> type) {
        try {
            return mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object defaultPrimitive(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        if (type == char.class) {
            return (char) 0;
        }
        return null;
    }

    private static void injectData(Object target, CodeableConcept component, Coding coding) throws Exception {
        for (Class<?> current = target.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType().isAssignableFrom(component.getClass())) {
                    field.setAccessible(true);
                    field.set(target, component);
                } else if (field.getType().isAssignableFrom(coding.getClass())) {
                    field.setAccessible(true);
                    field.set(target, coding);
                }
            }
        }
    }

    private static String describe(Constructor<?> constructor) {
        StringBuilder sb = new StringBuilder(constructor.getName()).append('(');
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        for (int i = 0; i < parameterTypes.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(parameterTypes[i].getName());
        }
        return sb.append(')').toString();
    }

    private static String rootCause(Throwable t) {
        Throwable current = t;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current.getClass().getName() + ": " + current.getMessage();
    }
}
