package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests the "getDisplay()" support of ConceptDefinitionComponentAccessorR4B.
 *
 * <p>The wrapped element type is determined reflectively, so this test does not depend on the
 * concrete model class that happens to live in a certain FHIR version package.</p>
 */
public class ConceptDefinitionComponentAccessorR4B_getDisplay_1_SBTest {

    private static final String DISPLAY = "Example Display";

    @Test
    public void testGetDisplay() throws Exception {
        // Case 1: the underlying element carries a display -> Optional contains it.
        ConceptDefinitionComponentAccessorR4B accessor = newAccessor(true);
        assertNotNull("the accessor could not be created", accessor);

        Object value = accessor.getDisplay();
        assertNotNull("getDisplay() must never return null", value);
        assertTrue("getDisplay() must return an Optional but returned "
                + value.getClass().getName(), value instanceof Optional<?>);

        Optional<?> result = (Optional<?>) value;
        assertTrue("expected the display value to be present", result.isPresent());
        assertEquals(DISPLAY, result.get());

        // Case 2: the underlying element has no display -> empty Optional.
        ConceptDefinitionComponentAccessorR4B accessorEmpty = newAccessor(false);
        assertNotNull("the accessor could not be created", accessorEmpty);

        Object emptyValue = accessorEmpty.getDisplay();
        assertNotNull("getDisplay() must never return null", emptyValue);
        assertTrue("getDisplay() must return an Optional but returned "
                + emptyValue.getClass().getName(), emptyValue instanceof Optional<?>);
        assertFalse("expected an empty Optional", ((Optional<?>) emptyValue).isPresent());
    }

    // ------------------------------------------------------------------ helpers

    private static ConceptDefinitionComponentAccessorR4B newAccessor(final boolean withDisplay)
            throws Exception {
        List<Constructor<?>> constructors = new ArrayList<>(
                Arrays.asList(ConceptDefinitionComponentAccessorR4B.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterTypes().length,
                        right.getParameterTypes().length);
            }
        });

        Exception lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i], withDisplay);
            }
            try {
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(arguments);
            } catch (Exception e) {
                lastFailure = e;
            }
        }
        if (lastFailure != null) {
            throw lastFailure;
        }
        throw new IllegalStateException("No usable constructor found for "
                + ConceptDefinitionComponentAccessorR4B.class.getName());
    }

    private static Object createArgument(Class<?> type, boolean withDisplay) {
        if (type.isPrimitive()) {
            return primitiveDefault(type);
        }
        if (type == String.class) {
            return withDisplay ? DISPLAY : "";
        }

        Object instance = instantiate(type);
        if (instance != null) {
            if (!withDisplay) {
                return instance;
            }
            if (populate(instance)) {
                return instance;
            }
        }
        if (isMockable(type)) {
            return createMock(type, withDisplay);
        }
        return instance;
    }

    private static Object instantiate(Class<?> type) {
        if (type.isInterface() || type.isPrimitive() || type.isArray()
                || Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean populate(Object instance) {
        boolean populated = false;
        for (Method method : instance.getClass().getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length != 1 || parameters[0] != String.class) {
                continue;
            }
            String name = method.getName();
            if ("setDisplay".equals(name) || "setCode".equals(name) || "setText".equals(name)
                    || "setValue".equals(name) || "setName".equals(name)) {
                try {
                    method.invoke(instance, DISPLAY);
                    populated = true;
                } catch (Exception ignored) {
                    // keep going with the remaining setters
                }
            }
        }
        return populated;
    }

    @SuppressWarnings("unchecked")
    private static Object createMock(final Class<?> type, final boolean withDisplay) {
        Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Method method = invocation.getMethod();
                Class<?> returnType = method.getReturnType();
                if (withDisplay && method.getName().toLowerCase().contains("display")) {
                    if (returnType == boolean.class || returnType == Boolean.class) {
                        return Boolean.TRUE;
                    }
                    if (returnType == String.class) {
                        return DISPLAY;
                    }
                    if (!returnType.isPrimitive() && returnType != void.class) {
                        Object typed = buildTypedValue(returnType);
                        if (typed != null) {
                            return typed;
                        }
                    }
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        return Mockito.mock((Class<Object>) type, answer);
    }

    private static Object buildTypedValue(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object instance = constructor.newInstance();
            try {
                Method setter = type.getMethod("setValue", String.class);
                setter.invoke(instance, DISPLAY);
            } catch (ReflectiveOperationException ignored) {
                // no suitable setter available
            }
            return instance;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static boolean isMockable(Class<?> type) {
        return !Modifier.isFinal(type.getModifiers()) && !type.isEnum() && !type.isArray();
    }

    private static Object primitiveDefault(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }
}
