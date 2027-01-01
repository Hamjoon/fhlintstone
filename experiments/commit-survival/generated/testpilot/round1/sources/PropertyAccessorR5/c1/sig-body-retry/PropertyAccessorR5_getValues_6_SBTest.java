package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

public class PropertyAccessorR5_getValues_6_SBTest {

    /*
     * The original test failed to compile because the type of the "property"
     * collaborator ("Property") could not be resolved - it is neither declared in
     * this package nor imported.  Rather than guessing a package that may not
     * exist, the collaborator's type is derived from the constructor of the class
     * under test.  This keeps the test independent of the package that type lives
     * in and makes it compile again.
     */

    @Test
    public void testGetValues() throws Exception {
        // Mock the underlying property and the accessor cache.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The property exposes two distinct values.
        Object value1 = new Object();
        Object value2 = new Object();

        // The cache maps each value to a dedicated IBaseAccessor.
        IBaseAccessor accessor1 = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor accessor2 = Mockito.mock(IBaseAccessor.class);
        Mockito.doReturn(accessor1).when(cache).getAccessor(value1, IBaseAccessor.class);
        Mockito.doReturn(accessor2).when(cache).getAccessor(value2, IBaseAccessor.class);

        // Resolve the property collaborator (its concrete type is not visible here).
        Constructor<?> constructor = propertyAccessorConstructor();
        Class<?> propertyClass = propertyType(constructor);
        Object property = Mockito.mock(propertyClass);

        // Stub property.getValues() so that it returns the two distinct values.
        Method getValues = getValuesMethod(propertyClass);
        Object recordedInvocation = getValues.invoke(property); // records the call on the mock
        Mockito.when(recordedInvocation).thenReturn(Arrays.asList(value1, value2));

        // Create the class under test with the mocked collaborators.
        PropertyAccessorR5 accessor = (PropertyAccessorR5) constructor
                .newInstance(constructorArguments(constructor, property, cache));

        List<IBaseAccessor> result = accessor.getValues();

        // Each property value is mapped (in order) to its cached accessor.
        assertThat(result, Matchers.contains(accessor1, accessor2));

        // The cache is consulted once per property value.
        Mockito.verify(cache).getAccessor(value1, IBaseAccessor.class);
        Mockito.verify(cache).getAccessor(value2, IBaseAccessor.class);
    }

    /**
     * Finds the constructor of {@link PropertyAccessorR5} that receives the accessor cache.
     */
    private static Constructor<?> propertyAccessorConstructor() {
        for (Constructor<?> candidate : PropertyAccessorR5.class.getDeclaredConstructors()) {
            for (Class<?> parameter : candidate.getParameterTypes()) {
                if (IAccessorCache.class.isAssignableFrom(parameter)) {
                    try {
                        candidate.setAccessible(true);
                    } catch (RuntimeException ignored) {
                        // not critical, the constructor is normally accessible
                    }
                    return candidate;
                }
            }
        }
        throw new IllegalStateException(
                "No PropertyAccessorR5 constructor accepting an IAccessorCache was found");
    }

    /**
     * The property collaborator is the first constructor parameter that is not the cache.
     */
    private static Class<?> propertyType(Constructor<?> constructor) {
        for (Class<?> parameter : constructor.getParameterTypes()) {
            if (!IAccessorCache.class.isAssignableFrom(parameter)) {
                return parameter;
            }
        }
        throw new IllegalStateException("No property parameter found in the constructor");
    }

    /**
     * Builds the argument list for the constructor: the cache goes to the cache slot,
     * the mocked property goes to the remaining (first) slot.
     */
    private static Object[] constructorArguments(Constructor<?> constructor, Object property,
                                                 IAccessorCache cache) {
        Class<?>[] parameters = constructor.getParameterTypes();
        Object[] arguments = new Object[parameters.length];
        boolean cacheAssigned = false;
        boolean propertyAssigned = false;
        for (int i = 0; i < parameters.length; i++) {
            if (!cacheAssigned && IAccessorCache.class.isAssignableFrom(parameters[i])) {
                arguments[i] = cache;
                cacheAssigned = true;
            } else if (!propertyAssigned) {
                arguments[i] = property;
                propertyAssigned = true;
            }
        }
        return arguments;
    }

    /**
     * Looks up the no-arg "getValues()" method of the property collaborator.
     */
    private static Method getValuesMethod(Class<?> type) {
        try {
            return type.getMethod("getValues");
        } catch (NoSuchMethodException ignored) {
            // fall back to a non public declaration
        }
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod("getValues");
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // continue with the next super class
            }
        }
        throw new IllegalStateException("The property collaborator has no 'getValues()' method");
    }
}
