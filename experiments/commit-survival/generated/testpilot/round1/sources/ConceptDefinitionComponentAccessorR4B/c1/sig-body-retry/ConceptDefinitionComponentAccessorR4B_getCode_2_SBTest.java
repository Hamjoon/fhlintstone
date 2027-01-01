package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Tests {@code ConceptDefinitionComponentAccessorR4B#getCode()}.
 *
 * The concrete concept model class is not reachable from this test's compile class path
 * (the former import of {@code org.hl7.fhir.r4b.model.ConceptDefinitionComponent} did not
 * compile), therefore the accessor and its concept type are resolved reflectively.
 */
public class ConceptDefinitionComponentAccessorR4B_getCode_2_SBTest {

    private static final String ACCESSOR_FQN =
            "de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B";

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/test-system";
    private static final String CODE = "test-code";
    private static final String DISPLAY = "Test Code";

    @Test
    public void testGetCode() throws Exception {

        // --- case 1: the concept carries a code -> the code is returned ---
        Object concept = newConcept(SYSTEM, CODE, DISPLAY);
        Object accessor = newAccessor(concept);

        Optional<String> code = getCode(accessor);

        assertNotNull("getCode() must never return null", code);
        assertTrue("a concept with a code must return a present Optional", code.isPresent());
        assertEquals("test-code", code.get());
        assertThat(code, Matchers.equalTo(Optional.of("test-code")));

        // --- case 2: the concept has no code -> an empty Optional is returned ---
        Object emptyConcept = newConcept(null, null, "Only Display");
        Object emptyAccessor = newAccessor(emptyConcept);

        Optional<String> emptyCode = getCode(emptyAccessor);

        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("a concept without a code must return an empty Optional", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------ helpers

    private static Object newConcept(String system, String code, String display) throws Exception {
        Object concept = newConceptInstance();
        if (system != null) {
            setStringProperty(concept, "setSystem", system);
        }
        if (code != null) {
            setStringProperty(concept, "setCode", code);
        }
        if (display != null) {
            setStringProperty(concept, "setDisplay", display);
        }
        return concept;
    }

    private static Object newConceptInstance() throws Exception {
        Class<?>[] parameterTypes = accessorConstructor().getParameterTypes();
        for (Class<?> parameterType : parameterTypes) {
            if (!isCacheParameter(parameterType) && canInstantiate(parameterType)) {
                return instantiate(parameterType);
            }
        }
        throw new IllegalStateException("Unable to determine the concept type of " + ACCESSOR_FQN);
    }

    private static Object newAccessor(Object concept) throws Exception {
        Constructor<?> constructor = accessorConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (isCacheParameter(parameterType)) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else if (parameterType.isInstance(concept)) {
                arguments[i] = concept;
            } else if (canInstantiate(parameterType)) {
                arguments[i] = instantiate(parameterType);
            } else {
                arguments[i] = null;
            }
        }
        return constructor.newInstance(arguments);
    }

    private static Constructor<?> accessorConstructor() throws Exception {
        Class<?> accessorClass = Class.forName(ACCESSOR_FQN);
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : accessorClass.getDeclaredConstructors()) {
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (isCacheParameter(parameterType)) {
                    candidate.setAccessible(true);
                    return candidate;
                }
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("No constructor found for " + ACCESSOR_FQN);
        }
        fallback.setAccessible(true);
        return fallback;
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> getCode(Object accessor) throws Exception {
        Method getter = noArgMethod(accessor.getClass(), "getCode");
        Object result = getter.invoke(accessor);
        if (result == null) {
            return null;
        }
        if (result instanceof Optional) {
            return (Optional<String>) result;
        }
        return Optional.of(String.valueOf(result));
    }

    private static Method noArgMethod(Class<?> type, String name) throws NoSuchMethodException {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(type.getName() + "#" + name + "()");
    }

    private static void setStringProperty(Object target, String name, String value) throws Exception {
        Method setter = singleArgMethod(target.getClass(), name, String.class);
        if (setter != null) {
            setter.invoke(target, value);
            return;
        }

        Method anySetter = anySingleArgMethod(target.getClass(), name);
        if (anySetter != null) {
            Class<?> parameterType = anySetter.getParameterTypes()[0];
            if (parameterType.isEnum()) {
                anySetter.invoke(target, enumValue(parameterType, value));
                return;
            }
            if (canInstantiate(parameterType)) {
                Object wrapper = instantiate(parameterType);
                Method valueSetter = firstNonNull(
                        singleArgMethod(wrapper.getClass(), "setValue", String.class),
                        singleArgMethod(wrapper.getClass(), "setUrl", String.class),
                        singleArgMethod(wrapper.getClass(), "setText", String.class),
                        singleArgMethod(wrapper.getClass(), "setCode", String.class),
                        singleArgMethod(wrapper.getClass(), "setSystem", String.class),
                        singleArgMethod(wrapper.getClass(), "setDisplay", String.class));
                if (valueSetter != null) {
                    valueSetter.invoke(wrapper, value);
                    anySetter.invoke(target, wrapper);
                    return;
                }
            }
        }
        throw new NoSuchMethodException(target.getClass().getName() + "#" + name + "(String)");
    }

    private static Method firstNonNull(Method... methods) {
        for (Method method : methods) {
            if (method != null) {
                return method;
            }
        }
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> type, String value) {
        return Enum.valueOf((Class) type, value);
    }

    private static Method singleArgMethod(Class<?> type, String name, Class<?> argumentType) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isAssignableFrom(argumentType)) {
                method.setAccessible(true);
                return method;
            }
        }
        return null;
    }

    private static Method anySingleArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 1) {
                method.setAccessible(true);
                return method;
            }
        }
        return null;
    }

    private static boolean isCacheParameter(Class<?> type) {
        return !Object.class.equals(type) && type.isAssignableFrom(IAccessorCache.class);
    }

    private static boolean canInstantiate(Class<?> type) {
        if (type.isPrimitive() || type.isInterface() || type.isArray()
                || type.isEnum() || Modifier.isAbstract(type.getModifiers())) {
            return false;
        }
        if (String.class.equals(type) || Boolean.class.equals(type) || Character.class.equals(type)
                || Number.class.isAssignableFrom(type)) {
            return false;
        }
        try {
            type.getDeclaredConstructor();
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Object instantiate(Class<?> type) throws Exception {
        Constructor<?> constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }
}
