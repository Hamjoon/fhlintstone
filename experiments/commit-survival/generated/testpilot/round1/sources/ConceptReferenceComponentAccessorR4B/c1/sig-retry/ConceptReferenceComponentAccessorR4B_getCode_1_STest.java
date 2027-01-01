package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeableConcept;
import org.hl7.fhir.r4b.model.Coding;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getCode()
public class ConceptReferenceComponentAccessorR4B_getCode_1_STest {

    private static final String CODE = "12345678";
    private static final String SYSTEM = "http://snomed.info/sct";
    private static final String CODING_DISPLAY = "Beispielcode";
    private static final String DISPLAY = "Beispiel";

    @Test
    public void testGetCode() throws Exception {
        // mock the cache, the accessor must not rely on cached values for a fresh element
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // build a realistic R4B coded value (a coding inside a codeable concept)
        Coding coding = new Coding();
        coding.setSystem(SYSTEM);
        coding.setCode(CODE);
        coding.setDisplay(CODING_DISPLAY);

        CodeableConcept codeableConcept = new CodeableConcept();
        codeableConcept.addCoding(coding);
        codeableConcept.setText(CODE);

        // the element handed to the accessor is created from the accessor's own
        // constructor signature, so the test stays valid for the real parameter type
        ConceptReferenceComponentAccessorR4B accessor =
                newAccessor(codeableConcept, coding, cache);

        Optional<String> actual = accessor.getCode();

        assertNotNull("getCode() must never return null", actual);
        assertTrue("a populated ConceptReference must deliver a code", actual.isPresent());
        assertThat(actual, Matchers.equalTo(Optional.of(CODE)));
    }

    private static ConceptReferenceComponentAccessorR4B newAccessor(CodeableConcept codeableConcept,
                                                                    Coding coding,
                                                                    IAccessorCache cache) throws Exception {
        Constructor<?>[] constructors = ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors();

        Constructor<?> selected = null;
        for (Constructor<?> candidate : constructors) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length != 2) {
                continue;
            }
            boolean firstIsCache = IAccessorCache.class.isAssignableFrom(parameters[0]);
            boolean secondIsCache = IAccessorCache.class.isAssignableFrom(parameters[1]);
            if (firstIsCache != secondIsCache) {
                selected = candidate;
                break;
            }
        }
        if (selected == null && constructors.length > 0) {
            selected = constructors[0];
        }
        assertNotNull("the accessor must provide a constructor", selected);
        selected.setAccessible(true);

        Object[] arguments = new Object[selected.getParameterCount()];
        for (int i = 0; i < arguments.length; i++) {
            arguments[i] = createArgument(selected.getParameterTypes()[i], codeableConcept, coding, cache);
        }

        return (ConceptReferenceComponentAccessorR4B) selected.newInstance(arguments);
    }

    private static Object createArgument(Class<?> type,
                                         CodeableConcept codeableConcept,
                                         Coding coding,
                                         IAccessorCache cache) throws Exception {
        if (IAccessorCache.class.isAssignableFrom(type)) {
            return cache;
        }
        if (type.isInstance(codeableConcept)) {
            return codeableConcept;
        }
        if (type.isInstance(coding)) {
            return coding;
        }
        if (type == String.class) {
            return CODE;
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type.isPrimitive()) {
            return primitiveDefault(type);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<>();
        }

        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object instance = constructor.newInstance();
            populate(instance, codeableConcept, coding);
            return instance;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return Mockito.mock(type);
        }
    }

    private static void populate(Object target, CodeableConcept codeableConcept, Coding coding) {
        for (Method method : target.getClass().getMethods()) {
            if (method.getParameterCount() != 1) {
                continue;
            }
            String name = method.getName().toLowerCase(Locale.ROOT);
            if (!name.startsWith("set") && !name.startsWith("with") && !name.startsWith("add")) {
                continue;
            }
            Class<?> parameterType = method.getParameterTypes()[0];
            try {
                method.setAccessible(true);
                if (parameterType.isAssignableFrom(CodeableConcept.class)) {
                    method.invoke(target, codeableConcept);
                } else if (parameterType.isAssignableFrom(Coding.class)) {
                    method.invoke(target, coding);
                } else if (parameterType == String.class) {
                    if (name.contains("code") || name.contains("text")) {
                        method.invoke(target, CODE);
                    } else if (name.contains("display")) {
                        method.invoke(target, DISPLAY);
                    } else if (name.contains("system")) {
                        method.invoke(target, SYSTEM);
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // ignore every setter that cannot be applied to this element
            }
        }
    }

    private static Object primitiveDefault(Class<?> type) {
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
}
