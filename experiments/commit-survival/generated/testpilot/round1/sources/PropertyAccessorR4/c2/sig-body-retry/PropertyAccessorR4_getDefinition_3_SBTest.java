package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public class PropertyAccessorR4_getDefinition_3_SBTest {

    private static final String DEFINITION = "http://example.org/model#definition";

    @Test
    public void testGetDefinition() throws Exception {
        // the wrapped property supplies the definition
        Class<?> propertyType = findPropertyType();
        assertNotNull("Could not determine the type of the wrapped property", propertyType);

        Object property = Mockito.mock(propertyType);
        Method getDefinition = getDefinitionMethod(propertyType);
        assertNotNull("The wrapped property has no getDefinition() method", getDefinition);
        getDefinition.setAccessible(true);

        Mockito.when(getDefinition.invoke(property)).thenReturn(DEFINITION);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        PropertyAccessorR4 accessor = createAccessor(property, cache);
        assertNotNull(accessor);

        // getDefinition() must simply delegate to the wrapped property
        String result = accessor.getDefinition();

        assertThat(result, Matchers.is(DEFINITION));
        assertThat(result, Matchers.notNullValue());

        Object verified = Mockito.verify(property, Mockito.times(1));
        getDefinition.invoke(verified);
    }

    /**
     * Determines the type of the wrapped property from the constructors of the class
     * under test (the parameter that provides a no-arg {@code getDefinition()} method).
     */
    private static Class<?> findPropertyType() {
        Class<?> fallback = null;
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (!isCandidate(parameterType)) {
                    continue;
                }
                Method method = getDefinitionMethod(parameterType);
                if (method == null) {
                    continue;
                }
                if (String.class.equals(method.getReturnType())) {
                    return parameterType;
                }
                if (fallback == null) {
                    fallback = parameterType;
                }
            }
        }
        return fallback;
    }

    private static boolean isCandidate(Class<?> type) {
        if (type == null || type.isPrimitive() || type.isArray()) {
            return false;
        }
        return !IAccessorCache.class.isAssignableFrom(type);
    }

    private static Method getDefinitionMethod(Class<?> type) {
        try {
            return type.getMethod("getDefinition");
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /**
     * Creates the accessor with the mocked property and the mocked cache, no matter
     * in which order the constructor declares its parameters.
     */
    private static PropertyAccessorR4 createAccessor(Object property, IAccessorCache cache) throws Exception {
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean applicable = true;
            boolean hasProperty = false;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = cache;
                } else if (parameterTypes[i].isInstance(property)) {
                    arguments[i] = property;
                    hasProperty = true;
                } else {
                    applicable = false;
                    break;
                }
            }
            if (applicable && hasProperty) {
                constructor.setAccessible(true);
                return (PropertyAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("PropertyAccessorR4 has no constructor accepting a property and a cache");
    }
}
