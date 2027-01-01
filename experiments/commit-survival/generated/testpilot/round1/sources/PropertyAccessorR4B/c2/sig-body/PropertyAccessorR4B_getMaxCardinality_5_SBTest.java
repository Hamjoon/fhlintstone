// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public int getMaxCardinality()
// @Override
//     public int getMaxCardinality() {
//         return this.property.getMaxCardinality();
//     }
public class PropertyAccessorR4B_getMaxCardinality_5_SBTest {

    /** Value the stubbed property reports for its maximum cardinality. */
    private static final int EXPECTED_MAX_CARDINALITY = 7;

    @Test
    public void testGetMaxCardinality() throws Exception {
        // A stub of the wrapped property that reports a known maximum cardinality.
        Object property = createPropertyStub();

        // Build the accessor under test and make sure it wraps the stub.
        PropertyAccessorR4B accessor = createAccessor(property);
        setPropertyField(accessor, property);

        // When the maximum cardinality is requested ...
        int maxCardinality = accessor.getMaxCardinality();

        // ... then the value of the wrapped property is returned unchanged.
        assertEquals(EXPECTED_MAX_CARDINALITY, maxCardinality);
        assertThat(maxCardinality, Matchers.equalTo(EXPECTED_MAX_CARDINALITY));
    }

    /**
     * Creates a stub of the property type wrapped by {@link PropertyAccessorR4B} whose
     * {@code getMaxCardinality()} returns {@link #EXPECTED_MAX_CARDINALITY}.
     */
    private static Object createPropertyStub() throws Exception {
        final Class<?> propertyType = findPropertyField(PropertyAccessorR4B.class).getType();
        org.mockito.stubbing.Answer<Object> answer = new org.mockito.stubbing.Answer<Object>() {
            @Override
            public Object answer(org.mockito.invocation.InvocationOnMock invocation) throws Throwable {
                if ("getMaxCardinality".equals(invocation.getMethod().getName())) {
                    return Integer.valueOf(EXPECTED_MAX_CARDINALITY);
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        return Mockito.mock(propertyType, answer);
    }

    /**
     * Instantiates the accessor, preferring a constructor that accepts the wrapped property.
     */
    private static PropertyAccessorR4B createAccessor(Object property) {
        Constructor<?>[] constructors = PropertyAccessorR4B.class.getDeclaredConstructors();

        // First pass: constructors that can take the property itself.
        for (Constructor<?> constructor : constructors) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (parameterType.isAssignableFrom(property.getClass())) {
                    PropertyAccessorR4B accessor = tryInstantiate(constructor, property);
                    if (accessor != null) {
                        return accessor;
                    }
                    break;
                }
            }
        }

        // Second pass: any constructor whose parameters can be filled with stubs.
        for (Constructor<?> constructor : constructors) {
            PropertyAccessorR4B accessor = tryInstantiate(constructor, property);
            if (accessor != null) {
                return accessor;
            }
        }

        // Last resort: an instance without running any constructor.
        return Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
    }

    private static PropertyAccessorR4B tryInstantiate(Constructor<?> constructor, Object property) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isAssignableFrom(property.getClass())) {
                arguments[i] = property;
            } else if (parameterType.isPrimitive() || Modifier.isFinal(parameterType.getModifiers())) {
                return null;
            } else {
                arguments[i] = Mockito.mock(parameterType);
            }
        }
        try {
            constructor.setAccessible(true);
            return (PropertyAccessorR4B) constructor.newInstance(arguments);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void setPropertyField(PropertyAccessorR4B accessor, Object property) throws Exception {
        Field field = findPropertyField(PropertyAccessorR4B.class);
        field.setAccessible(true);
        field.set(accessor, property);
    }

    private static Field findPropertyField(Class<?> type) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField("property");
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("property");
    }
}
