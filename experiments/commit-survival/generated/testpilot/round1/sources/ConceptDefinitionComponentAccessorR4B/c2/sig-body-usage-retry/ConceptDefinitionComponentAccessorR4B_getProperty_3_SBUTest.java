package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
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
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ConceptDefinitionComponentAccessorR4B_getProperty_3_SBUTest {

    private static final int PROPERTY_COMPONENT_COUNT = 2;

    @Test
    public void testGetProperty() throws Exception {
        // Arrange: the accessor cache resolves every property component of the wrapped concept.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.any()))
                .thenAnswer(invocation -> Mockito.mock((Class<?>) invocation.getArgument(1)));

        ConceptDefinitionComponentAccessorR4B accessor = newAccessor(cache);

        // Act
        List<?> propertyAccessors = accessor.getProperty();

        // Assert: one accessor per property component of the wrapped concept.
        assertThat(propertyAccessors.size(), Matchers.equalTo(PROPERTY_COMPONENT_COUNT));
        assertNotNull(propertyAccessors.get(0));
        assertNotNull(propertyAccessors.get(1));
    }

    /**
     * Creates the accessor under test, preferring its cache aware constructor and falling back to a
     * partially mocked instance whose state (wrapped concept + accessor cache) is injected.
     */
    private static ConceptDefinitionComponentAccessorR4B newAccessor(IAccessorCache cache) throws Exception {
        ConceptDefinitionComponentAccessorR4B accessor = newAccessorWithConstructor(cache);
        return accessor != null ? accessor : newAccessorWithInjectedState(cache);
    }

    private static ConceptDefinitionComponentAccessorR4B newAccessorWithConstructor(IAccessorCache cache) throws Exception {
        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            boolean cacheFirst = IAccessorCache.class.isAssignableFrom(parameterTypes[0]);
            boolean cacheLast = IAccessorCache.class.isAssignableFrom(parameterTypes[1]);
            if (cacheFirst == cacheLast) {
                continue;
            }
            Class<?> conceptType = cacheFirst ? parameterTypes[1] : parameterTypes[0];
            Object concept = Mockito.mock(conceptType, new PropertyComponentsAnswer());
            constructor.setAccessible(true);
            return cacheFirst
                    ? (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(cache, concept)
                    : (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(concept, cache);
        }
        return null;
    }

    private static ConceptDefinitionComponentAccessorR4B newAccessorWithInjectedState(IAccessorCache cache) throws Exception {
        ConceptDefinitionComponentAccessorR4B accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        Field conceptField = findField(ConceptDefinitionComponentAccessorR4B.class, "concept");
        assertNotNull("the accessor is expected to hold the wrapped concept", conceptField);
        writeField(conceptField, accessor, Mockito.mock(conceptField.getType(), new PropertyComponentsAnswer()));

        Field cacheField = findFieldByType(ConceptDefinitionComponentAccessorR4B.class, IAccessorCache.class);
        if (cacheField != null) {
            writeField(cacheField, accessor, cache);
        }
        return accessor;
    }

    private static void writeField(Field field, Object target, Object value) throws Exception {
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next super class
            }
        }
        return null;
    }

    private static Field findFieldByType(Class<?> type, Class<?> fieldType) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (fieldType.isAssignableFrom(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }

    /**
     * Answers {@code getProperty()} on the wrapped concept with a fixed list of property components,
     * so that the accessor under test has to map every one of them through the accessor cache.
     */
    private static final class PropertyComponentsAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method method = invocation.getMethod();
            if ("getProperty".equals(method.getName())) {
                return propertyComponents(method);
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }

        private List<Object> propertyComponents(Method getProperty) {
            Class<?> componentType = Object.class;
            Type returnType = getProperty.getGenericReturnType();
            if (returnType instanceof ParameterizedType) {
                Type component = ((ParameterizedType) returnType).getActualTypeArguments()[0];
                if (component instanceof Class) {
                    componentType = (Class<?>) component;
                }
            }
            List<Object> components = new ArrayList<>();
            for (int i = 0; i < PROPERTY_COMPONENT_COUNT; i++) {
                components.add(Mockito.mock(componentType));
            }
            return components;
        }
    }
}
