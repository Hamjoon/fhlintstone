// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

/**
 * Tests {@link ElementTypeRefComponentAccessorR4B#getCode()}.
 *
 * <p>The accessor simply delegates to the wrapped type ref component:
 * <pre>
 * if (this.typeRefComponent.hasCode()) return Optional.of(this.typeRefComponent.getCode());
 * else return Optional.empty();
 * </pre>
 * Both branches are covered by stubbing the wrapped component with Mockito.</p>
 */
public class ElementTypeRefComponentAccessorR4B_getCode_1_SBTest {

    private static final String CODE = "urn:fhlintstone:test:code";

    @Test
    public void testGetCode() throws Exception {
        // given a wrapped component that does carry a code ...
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(true, CODE);

        // when getCode() is called ...
        Optional<String> code = accessor.getCode();

        // then the code of the wrapped component is returned
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present if the component has a code", code.isPresent());
        assertEquals(CODE, code.get());

        // and given a wrapped component that does NOT carry a code ...
        ElementTypeRefComponentAccessorR4B emptyAccessor = newAccessor(false, CODE);

        // when getCode() is called ...
        Optional<String> emptyCode = emptyAccessor.getCode();

        // ... then an empty Optional is returned
        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("getCode() must be empty if the component has no code", emptyCode.isPresent());
        assertEquals(Optional.empty(), emptyCode);
    }

    /**
     * Builds an accessor around a stubbed type ref component.
     */
    private static ElementTypeRefComponentAccessorR4B newAccessor(final boolean hasCode, final String code) throws Exception {
        Field componentField = findComponentField();
        final Class<?> componentType = componentField.getType();

        Object component = Mockito.mock(componentType, new Answer<Object>() {
            private static final long serialVersionUID = 1L;

            @Override
            public Object answer(InvocationOnMock invocation) {
                return answerFor(invocation, hasCode, code);
            }
        });

        return ElementTypeRefComponentAccessorR4B.class.cast(instantiate(componentType, component));
    }

    /**
     * Stubs hasCode()/getCode() of the wrapped component, everything else gets a neutral default.
     */
    private static Object answerFor(InvocationOnMock invocation, boolean hasCode, String code) {
        Method method = invocation.getMethod();
        String name = method.getName();

        if (Object.class.equals(method.getDeclaringClass())) {
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(invocation.getMock()));
            }
            if ("equals".equals(name)) {
                return Boolean.valueOf(invocation.getMock() == invocation.getArguments()[0]);
            }
            if ("toString".equals(name)) {
                return "ElementTypeRefComponentStub";
            }
        }
        if (method.getParameterCount() == 0) {
            if ("hasCode".equals(name)) {
                return Boolean.valueOf(hasCode);
            }
            if ("getCode".equals(name)) {
                return code;
            }
        }
        return defaultValue(method.getReturnType());
    }

    /**
     * Locates the field that holds the wrapped type ref component.
     */
    private static Field findComponentField() {
        Class<?> type = ElementTypeRefComponentAccessorR4B.class;
        while (type != null && !Object.class.equals(type)) {
            Field fallback = null;
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive() || fieldType.isArray() || fieldType.isEnum()) {
                    continue;
                }
                String fieldName = field.getName().toLowerCase();
                String typeName = fieldType.getSimpleName().toLowerCase();
                if (fieldName.contains("typeref") || typeName.contains("typeref")
                        || fieldName.contains("component") || typeName.contains("component")) {
                    return field;
                }
                if (fallback == null && !fieldType.getName().startsWith("de.fhlintstone")) {
                    fallback = field;
                }
            }
            if (fallback != null) {
                return fallback;
            }
            type = type.getSuperclass();
        }
        throw new IllegalStateException("Could not determine the wrapped component of "
                + ElementTypeRefComponentAccessorR4B.class.getName());
    }

    /**
     * Creates the accessor, preferring a constructor that takes the (stubbed) component.
     */
    private static Object instantiate(Class<?> componentType, Object component) throws Exception {
        Constructor<?>[] constructors = ElementTypeRefComponentAccessorR4B.class.getDeclaredConstructors();
        Exception lastError = null;

        for (Constructor<?> constructor : constructors) {
            if (!accepts(constructor, componentType)) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(argumentsFor(constructor, componentType, component));
            } catch (Exception e) {
                lastError = e;
            }
        }

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Object instance = constructor.newInstance(argumentsFor(constructor, componentType, component));
                Field field = findComponentField();
                field.setAccessible(true);
                field.set(instance, component);
                return instance;
            } catch (Exception e) {
                lastError = e;
            }
        }

        if (lastError != null) {
            throw lastError;
        }
        throw new IllegalStateException("Could not instantiate " + ElementTypeRefComponentAccessorR4B.class.getName());
    }

    private static boolean accepts(Constructor<?> constructor, Class<?> componentType) {
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isAssignableFrom(componentType)) {
                return true;
            }
        }
        return false;
    }

    private static Object[] argumentsFor(Constructor<?> constructor, Class<?> componentType, Object component) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i].isAssignableFrom(componentType)) {
                arguments[i] = component;
            } else if (parameterTypes[i].isInterface()) {
                arguments[i] = Mockito.mock(parameterTypes[i]);
            } else {
                arguments[i] = defaultValue(parameterTypes[i]);
            }
        }
        return arguments;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\u0000');
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        return null;
    }
}
