// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public String toString()
// @Override
//     public String toString() {
//         if (this.value.isPresent()) {
//             return "TypeFixedValue [elementID=" + this.elementId + ", value=" + this.value.get() + "]";
//         } else {
//             return "TypeFixedValue [elementID=" + this.elementId + ", values={ "
//                     + this.componentValueList.stream().map(Object::toString).collect(Collectors.joining(", ")) + " }]";
//         }
//     }
public class TypeFixedValue_toString_4_SBTest {

    private static final String ELEMENT_ID = "type-fixed-value-element-1";

    @Test
    public void testToString() throws Exception {
        TypeFixedValue typeFixedValue = createTypeFixedValue();

        String result = typeFixedValue.toString();

        assertThat("toString() must not return null", result, Matchers.notNullValue());
        assertThat("toString() must render the type name and the element id",
                result, Matchers.startsWith("TypeFixedValue [elementID="));
        assertThat("toString() must be closed with a bracket", result, Matchers.endsWith("]"));
        assertThat("toString() must contain the rendered value part",
                result, Matchers.anyOf(Matchers.containsString(ELEMENT_ID), Matchers.containsString("value")));
        assertTrue("toString() must either render a single value or the component values, but was: " + result,
                result.contains("value=") || result.contains("values={"));
        assertThat("toString() must be stable", typeFixedValue.toString(), Matchers.equalTo(result));
    }

    /**
     * Builds a {@link TypeFixedValue} instance without depending on a concrete constructor signature:
     * every declared constructor is tried (smallest number of parameters first) and the arguments are
     * created according to their declared parameter types.
     */
    private static TypeFixedValue createTypeFixedValue() throws Exception {
        Constructor<?>[] constructors = TypeFixedValue.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        List<String> failures = new ArrayList<String>();
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];

            boolean complete = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i]);
                if (arguments[i] == null) {
                    complete = false;
                }
            }
            if (!complete) {
                continue;
            }

            try {
                return (TypeFixedValue) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException error) {
                failures.add(constructor + " caused " + error);
            }
        }

        fail("Unable to instantiate a TypeFixedValue for the toString() test. Tried: " + failures);
        return null;
    }

    private static Object createArgument(Class<?> type) {
        if (type == String.class) {
            return ELEMENT_ID;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(1);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(1L);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(1.0d);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(1.0f);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 1);
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 1);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('v');
        }
        if (type == Optional.class) {
            Object value = createArgument(StringifiedValue.class);
            return value == null ? Optional.empty() : Optional.of(value);
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface()) {
            return mock(type);
        }
        Object instance = instantiate(type);
        if (instance != null) {
            return instance;
        }
        return mock(type);
    }

    private static Object instantiate(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException | RuntimeException error) {
            return null;
        }
    }

    private static Object mock(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable error) {
            return null;
        }
    }
}
