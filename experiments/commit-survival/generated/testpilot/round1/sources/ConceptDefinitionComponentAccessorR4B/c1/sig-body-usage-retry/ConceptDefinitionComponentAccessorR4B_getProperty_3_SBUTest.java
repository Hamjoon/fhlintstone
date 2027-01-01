// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConceptDefinitionComponentAccessorR4B_getProperty_3_SBUTest {

    @Test
    public void testGetProperty() throws Exception {
        // ---- the cache hands out one (memoised) accessor per requested component type ----
        final Map<Class<?>, Object> accessors = new HashMap<Class<?>, Object>();
        Answer<Object> cacheAnswer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                for (Object argument : invocation.getArguments()) {
                    if (argument instanceof Class) {
                        Class<?> type = (Class<?>) argument;
                        Object accessor = accessors.get(type);
                        if (accessor == null) {
                            accessor = Mockito.mock(type);
                            accessors.put(type, accessor);
                        }
                        return accessor;
                    }
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, cacheAnswer);

        // ---- the wrapped concept supplies two property components ----
        Field conceptField = findField(ConceptDefinitionComponentAccessorR4B.class, "concept");
        assertNotNull("the accessor under test has to hold the wrapped concept", conceptField);
        Object concept = Mockito.mock(conceptField.getType());
        List<Object> components = Arrays.asList(new Object(), new Object());
        Method getProperties = findMethod(conceptField.getType(), "getProperty");
        assertNotNull("the wrapped concept has to expose getProperty()", getProperties);
        Mockito.when(getProperties.invoke(concept)).thenReturn(components);

        // ---- wire everything together, the real getProperty() implementation is executed ----
        ConceptDefinitionComponentAccessorR4B accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        setField(accessor, conceptField, concept);
        Field cacheField = findFieldOfType(ConceptDefinitionComponentAccessorR4B.class, IAccessorCache.class);
        if (cacheField != null) {
            setField(accessor, cacheField, cache);
        } else {
            Method getCache = findMethod(ConceptDefinitionComponentAccessorR4B.class, "getCache");
            if (getCache != null && !Modifier.isFinal(getCache.getModifiers())) {
                Mockito.doReturn(cache).when(accessor);
                getCache.invoke(accessor);
            }
        }

        // ---- exercise ----
        List<?> result = accessor.getProperty();

        // ---- verify ----
        assertNotNull("getProperty() must never return null", result);
        assertEquals("exactly one accessor per concept property component", 2, result.size());
        assertNotNull("every component has to be mapped to an accessor", result.get(0));
        assertNotNull("every component has to be mapped to an accessor", result.get(1));
        assertSame("the very same cache is used for every component", result.get(0), result.get(1));
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next level of the hierarchy
            }
        }
        return null;
    }

    private static Field findFieldOfType(Class<?> type, Class<?> fieldType) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (fieldType.isAssignableFrom(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // continue with the next level of the hierarchy
            }
        }
        return null;
    }

    private static void setField(Object target, Field field, Object value) throws Exception {
        field.setAccessible(true);
        field.set(target, value);
    }
}
