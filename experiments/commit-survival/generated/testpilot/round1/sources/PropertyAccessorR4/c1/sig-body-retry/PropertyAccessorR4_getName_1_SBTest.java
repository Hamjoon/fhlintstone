package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collection;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getName()
// @Override
//     public String getName() {
//         return this.property.getName();
//     }
public class PropertyAccessorR4_getName_1_SBTest {

    /**
     * The concrete type of the wrapped property is not visible to this test class,
     * therefore it is resolved from the constructor of the class under test.
     */
    private static Constructor<?> accessorConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : PropertyAccessorR4.class.getDeclaredConstructors()) {
            if (candidate.getParameterCount() == 1) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("PropertyAccessorR4 declares no constructor");
        }
        return fallback;
    }

    private static Method getNameMethod(Class<?> type) throws NoSuchMethodException {
        try {
            return type.getMethod("getName");
        } catch (NoSuchMethodException ignored) {
            // keep looking through the hierarchy for a non public declaration
        }
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod("getName");
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // keep searching
            }
        }
        throw new NoSuchMethodException("getName");
    }

    private static Object[] argumentsFor(Constructor<?> constructor, Object property) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        arguments[0] = property;
        for (int i = 1; i < parameterTypes.length; i++) {
            arguments[i] = null;
        }
        return arguments;
    }

    private static boolean wasGetNameCalled(Object mock) {
        Collection<Invocation> invocations = Mockito.mockingDetails(mock).getInvocations();
        for (Invocation invocation : invocations) {
            if ("getName".equals(invocation.getMethod().getName())) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void testGetName() throws Exception {
        // Given: a property whose name is known
        Constructor<?> constructor = accessorConstructor();
        constructor.setAccessible(true);

        Class<?> propertyType = constructor.getParameterTypes()[0];
        Object property = Mockito.mock(propertyType);
        Method getName = getNameMethod(propertyType);

        Mockito.when(getName.invoke(property)).thenReturn("samplePropertyName");

        // When: the accessor is created with that property
        PropertyAccessorR4 accessor =
                (PropertyAccessorR4) constructor.newInstance(argumentsFor(constructor, property));

        // Then: getName() delegates to the wrapped property
        assertNotNull(accessor);
        assertEquals("samplePropertyName", accessor.getName());
        assertThat(accessor.getName(), Matchers.is("samplePropertyName"));

        // And: the result reflects changes of the underlying property
        Mockito.when(getName.invoke(property)).thenReturn("anotherPropertyName");
        assertEquals("anotherPropertyName", accessor.getName());

        assertTrue("getName() should have been delegated to the wrapped property",
                wasGetNameCalled(property));
    }
}
