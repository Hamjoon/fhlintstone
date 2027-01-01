// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<String> getProperty()
public class ConceptSetFilterComponentAccessorR4_getProperty_2_STest {

    private static final String TEST_PROPERTY = "test-property";

    @Test
    public void testGetProperty() throws Exception {
        // given
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(accessorCache);

        // when
        Optional<String> property = accessor.getProperty();

        // then
        assertNotNull("getProperty() must never return null.", property);
        assertTrue("The configured property should be returned.", property.isPresent());
        assertEquals(TEST_PROPERTY, property.get());

        // the accessor stays consistent for repeated calls
        assertThat(accessor.getProperty(), Matchers.equalTo(Optional.of(TEST_PROPERTY)));
    }

    // ------------------------------------------------------------------
    // helpers: the component type is resolved from the accessor itself,
    // therefore no (possibly non existing) model import is required.
    // ------------------------------------------------------------------

    private static ConceptSetFilterComponentAccessorR4 newAccessor(IAccessorCache accessorCache) throws Exception {
        Constructor<?> constructor = findConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();

        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i], accessorCache);
        }

        return (ConceptSetFilterComponentAccessorR4) constructor.newInstance(arguments);
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> fallback = null;

        for (Constructor<?> candidate : ConceptSetFilterComponentAccessorR4.class.getDeclaredConstructors()) {
            candidate.setAccessible(true);

            Class<?>[] types = candidate.getParameterTypes();
            if (types.length == 2 && isCacheParameter(types)) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }

        if (fallback == null) {
            throw new IllegalStateException("ConceptSetFilterComponentAccessorR4 provides no usable constructor.");
        }
        return fallback;
    }

    private static boolean isCacheParameter(Class<?>[] types) {
        for (Class<?> type : types) {
            if (IAccessorCache.class.isAssignableFrom(type)) {
                return true;
            }
        }
        return false;
    }

    private static Object createArgument(Class<?> type, IAccessorCache accessorCache) throws Exception {
        if (IAccessorCache.class.isAssignableFrom(type)) {
            return accessorCache;
        }
        return createComponent(type);
    }

    private static Object createComponent(Class<?> componentType) throws Exception {
        // 1) preferred: a real component instance with the test property applied
        try {
            Object component = componentType.getDeclaredConstructor().newInstance();

            Method setter = findMethod(componentType, "setProperty", String.class);
            if (setter != null) {
                setter.setAccessible(true);
                setter.invoke(component, TEST_PROPERTY);
                return component;
            }
        } catch (ReflectiveOperationException ignored) {
            // fall back to a stubbed component below
        }

        // 2) fallback: a mocked component whose property is stubbed
        Object component = Mockito.mock(componentType);

        Method getter = findMethod(componentType, "getProperty");
        if (getter != null) {
            getter.setAccessible(true);
            Mockito.when(getter.invoke(component)).thenReturn(TEST_PROPERTY);
        }
        return component;
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... parameterTypes) {
        try {
            return type.getMethod(name, parameterTypes);
        } catch (NoSuchMethodException exception) {
            return null;
        }
    }
}
