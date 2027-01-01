// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<BindingStrength> getStrength()
public class ElementDefinitionBindingComponentAccessorR4B_getStrength_2_SBTest {

    private static final String[] EXPECTED_STRENGTHS = { "EXAMPLE", "EXTENSIBLE", "PREFERRED", "REQUIRED" };

    @Test
    public void testGetStrength() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Class<?> accessorClass = ElementDefinitionBindingComponentAccessorR4B.class;

        Constructor<?> constructor = findConstructor(accessorClass);
        assertNotNull("the accessor must provide a usable constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        Object component = null;
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cache;
            } else {
                component = newInstance(parameterTypes[i]);
                arguments[i] = component;
            }
        }
        assertNotNull("the accessor must wrap a component instance", component);

        Object accessor = constructor.newInstance(arguments);

        Method getStrength = findMethod(accessorClass, "getStrength", 0);
        assertNotNull("getStrength() must exist on the accessor", getStrength);

        // --- case 1: no strength element at all -> Optional.empty() ---
        Object emptyResult = getStrength.invoke(accessor);
        assertTrue("getStrength() must never return null and must return an Optional",
                emptyResult instanceof Optional);
        assertFalse("a missing strength must be reported as Optional.empty()",
                ((Optional<?>) emptyResult).isPresent());

        // --- case 2: every supported strength value is mapped 1:1 ---
        Method setStrength = findMethod(component.getClass(), "setStrength", 1);
        assertNotNull("the wrapped component must provide a setStrength(..) method", setStrength);
        setStrength.setAccessible(true);

        Class<?> strengthType = setStrength.getParameterTypes()[0];
        Map<String, Object> candidates = candidates(strengthType);
        assertFalse("the component must support strength values", candidates.isEmpty());

        for (String name : EXPECTED_STRENGTHS) {
            Object expected = candidates.get(name);
            assertNotNull("unsupported strength value: " + name, expected);

            setStrength.invoke(component, new Object[] { expected });

            Object result = getStrength.invoke(accessor);
            assertTrue("getStrength() must return an Optional", result instanceof Optional);
            Optional<?> optional = (Optional<?>) result;
            assertTrue("strength " + name + " must be reported", optional.isPresent());
            assertEquals("strength " + name + " must be mapped 1:1",
                    label(expected), label(optional.get()));
        }

        // --- case 3: removing the strength again falls back to Optional.empty() ---
        setStrength.invoke(component, new Object[] { null });

        Object clearedResult = getStrength.invoke(accessor);
        assertTrue("getStrength() must return an Optional", clearedResult instanceof Optional);
        assertFalse("after clearing the strength Optional.empty() must be returned",
                ((Optional<?>) clearedResult).isPresent());
    }

    private static Constructor<?> findConstructor(Class<?> type) {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : type.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 0) {
                continue;
            }
            for (Class<?> parameterType : parameterTypes) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    return candidate;
                }
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    private static Object newInstance(Class<?> type) throws Exception {
        if (type == null || type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        Constructor<?> constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        if (type == null) {
            return null;
        }
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == parameterCount) {
                return method;
            }
        }
        return null;
    }

    private static Map<String, Object> candidates(Class<?> strengthType) {
        Map<String, Object> candidates = new LinkedHashMap<String, Object>();
        if (strengthType == null) {
            return candidates;
        }
        if (strengthType.isEnum()) {
            for (Object constant : strengthType.getEnumConstants()) {
                candidates.put(((Enum<?>) constant).name().toUpperCase(Locale.ROOT), constant);
            }
        } else if (String.class.equals(strengthType)) {
            candidates.put("EXAMPLE", "example");
            candidates.put("EXTENSIBLE", "extensible");
            candidates.put("PREFERRED", "preferred");
            candidates.put("REQUIRED", "required");
        }
        return candidates;
    }

    private static String label(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Enum) {
            return ((Enum<?>) value).name();
        }
        return String.valueOf(value);
    }
}
