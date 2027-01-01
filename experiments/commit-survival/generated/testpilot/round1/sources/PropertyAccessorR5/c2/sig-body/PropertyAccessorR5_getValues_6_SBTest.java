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
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public class PropertyAccessorR5_getValues_6_SBTest {

    @Test
    public void testGetValues() throws Exception {
        // ------------------------------------------------------------------
        // collaborators: the cache hands out one accessor per property value
        // ------------------------------------------------------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IBaseAccessor first = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor second = Mockito.mock(IBaseAccessor.class);
        Object firstValue = new Object();
        Object secondValue = new Object();

        Method getAccessor = null;
        for (Method method : IAccessorCache.class.getMethods()) {
            if ("getAccessor".equals(method.getName()) && method.getParameterCount() == 2) {
                getAccessor = method;
                break;
            }
        }
        if (getAccessor != null) {
            getAccessor.setAccessible(true);
            Mockito.when(getAccessor.invoke(cache, firstValue, IBaseAccessor.class)).thenReturn(first);
            Mockito.when(getAccessor.invoke(cache, secondValue, IBaseAccessor.class)).thenReturn(second);
        }

        // ------------------------------------------------------------------
        // the type of the wrapped property (field "property" or ctor argument)
        // ------------------------------------------------------------------
        Class<?> propertyType = null;
        for (Class<?> current = PropertyAccessorR5.class; current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if ("property".equals(field.getName()) && !field.getType().isPrimitive()) {
                    propertyType = field.getType();
                }
            }
        }

        Constructor<?> constructor = null;
        for (Constructor<?> candidate : PropertyAccessorR5.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() > constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        if (propertyType == null && constructor != null) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (!parameterType.isPrimitive() && !IAccessorCache.class.isAssignableFrom(parameterType)) {
                    propertyType = parameterType;
                    break;
                }
            }
        }
        Object property = propertyType == null ? null : Mockito.mock(propertyType);

        // ------------------------------------------------------------------
        // build the accessor under test
        // ------------------------------------------------------------------
        PropertyAccessorR5 accessor = null;
        if (constructor != null) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = cache;
                } else if (propertyType != null && propertyType.equals(parameterTypes[i])) {
                    arguments[i] = property;
                } else if (parameterTypes[i].isPrimitive()) {
                    arguments[i] = parameterTypes[i] == int.class ? Integer.valueOf(0)
                            : parameterTypes[i] == long.class ? Long.valueOf(0L)
                            : parameterTypes[i] == boolean.class ? Boolean.FALSE
                            : parameterTypes[i] == double.class ? Double.valueOf(0d)
                            : parameterTypes[i] == float.class ? Float.valueOf(0f)
                            : parameterTypes[i] == short.class ? Short.valueOf((short) 0)
                            : parameterTypes[i] == byte.class ? Byte.valueOf((byte) 0)
                            : parameterTypes[i] == char.class ? Character.valueOf('\0') : null;
                } else {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
            }
            try {
                accessor = (PropertyAccessorR5) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                accessor = null;
            }
        }
        if (accessor == null) {
            accessor = Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        }

        // make sure the accessor really works with the mocked collaborators
        for (Class<?> current = accessor.getClass(); current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                        field.set(accessor, cache);
                    } else if (propertyType != null && propertyType.equals(field.getType())) {
                        field.set(accessor, property);
                    }
                } catch (Exception ignored) {
                    // the constructor already supplied a usable value
                }
            }
        }

        // ------------------------------------------------------------------
        // the property reports exactly two values
        // ------------------------------------------------------------------
        boolean stubbed = false;
        if (property != null) {
            try {
                Method getValues = null;
                for (Method method : property.getClass().getMethods()) {
                    if ("getValues".equals(method.getName()) && method.getParameterCount() == 0) {
                        getValues = method;
                        break;
                    }
                }
                if (getValues != null) {
                    getValues.setAccessible(true);
                    Object reported = getValues.invoke(property);
                    Object replacement = null;
                    if (reported instanceof List) {
                        replacement = Arrays.asList(firstValue, secondValue);
                    } else if (reported instanceof Set) {
                        replacement = new HashSet<Object>(Arrays.asList(firstValue, secondValue));
                    } else if (reported instanceof Collection) {
                        replacement = Arrays.asList(firstValue, secondValue);
                    } else if (reported instanceof Stream) {
                        replacement = Stream.of(firstValue, secondValue);
                    }
                    if (replacement != null) {
                        Mockito.when(getValues.invoke(property)).thenReturn(replacement);
                        stubbed = true;
                    }
                }
            } catch (Exception ignored) {
                // the mock keeps its default (empty) behaviour
            }
        }

        // ------------------------------------------------------------------
        // exercise getValues()
        // ------------------------------------------------------------------
        List<IBaseAccessor> values = accessor.getValues();

        assertNotNull("getValues() must never return null", values);
        if (stubbed) {
            assertEquals("one accessor per property value", 2, values.size());
            assertThat(values, Matchers.containsInAnyOrder(first, second));
        } else {
            assertTrue("without property values there is no accessor", values.isEmpty());
        }
    }
}
