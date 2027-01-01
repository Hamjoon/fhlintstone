// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

    @Test
    public void testToString() throws Exception {
        // Two dummy stringified values whose textual representation is fixed.
        StringifiedValue first = Mockito.mock(StringifiedValue.class);
        Mockito.when(first.toString()).thenReturn("alpha");
        StringifiedValue second = Mockito.mock(StringifiedValue.class);
        Mockito.when(second.toString()).thenReturn("beta");

        // Case 1: a single fixed value is present -> "value=<value>" branch.
        TypeFixedValue withSingleValue = newFixedValue("elem-1", Optional.of(first), Collections.<StringifiedValue>emptyList());
        String singleResult = withSingleValue.toString();

        assertEquals("TypeFixedValue [elementID=elem-1, value=alpha]", singleResult);
        assertThat(singleResult, Matchers.startsWith("TypeFixedValue [elementID="));
        assertThat(singleResult, Matchers.endsWith(", value=alpha]"));
        assertThat(singleResult, Matchers.not(Matchers.containsString("values")));

        // Case 2: no single value but a list of component values -> "values={ ... }" branch.
        List<StringifiedValue> components = Arrays.asList(first, second);
        TypeFixedValue withComponentValues = newFixedValue("elem-2", Optional.<StringifiedValue>empty(), components);
        String listResult = withComponentValues.toString();

        assertEquals("TypeFixedValue [elementID=elem-2, values={ alpha, beta }]", listResult);
        assertThat(listResult, Matchers.startsWith("TypeFixedValue [elementID="));
        assertThat(listResult, Matchers.containsString("values={ "));
        assertThat(listResult, Matchers.endsWith(" }]"));

        // The rendered text must stay stable for repeated calls.
        assertEquals(listResult, withComponentValues.toString());
        assertEquals(singleResult, withSingleValue.toString());
    }

    /**
     * Builds a TypeFixedValue independently of the concrete constructor signature and
     * afterwards installs the state that the rendered string is derived from.
     */
    private static TypeFixedValue newFixedValue(String elementId, Optional<StringifiedValue> value,
            List<StringifiedValue> componentValues) throws Exception {
        TypeFixedValue instance = createInstance();
        setField(instance, "elementId", elementId);
        setField(instance, "value", value);
        setField(instance, "componentValueList", componentValues);
        return instance;
    }

    private static TypeFixedValue createInstance() {
        try {
            return createInstanceViaConstructor();
        } catch (Throwable constructorProblem) {
            return createInstanceWithoutConstructor();
        }
    }

    private static TypeFixedValue createInstanceViaConstructor() throws Exception {
        Constructor<?>[] constructors = TypeFixedValue.class.getDeclaredConstructors();
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : constructors) {
            if (chosen == null || candidate.getParameterCount() > chosen.getParameterCount()) {
                chosen = candidate;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException("TypeFixedValue declares no constructor");
        }
        chosen.setAccessible(true);

        Class<?>[] parameterTypes = chosen.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = dummyValue(parameterTypes[i]);
        }
        return (TypeFixedValue) chosen.newInstance(arguments);
    }

    private static TypeFixedValue createInstanceWithoutConstructor() {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (TypeFixedValue) allocateInstance.invoke(unsafe, TypeFixedValue.class);
        } catch (Throwable allocationProblem) {
            throw new AssertionError("Unable to create an instance of TypeFixedValue", allocationProblem);
        }
    }

    private static Object dummyValue(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (type == short.class) {
                return Short.valueOf((short) 0);
            }
            if (type == int.class) {
                return Integer.valueOf(0);
            }
            if (type == long.class) {
                return Long.valueOf(0L);
            }
            if (type == float.class) {
                return Float.valueOf(0f);
            }
            if (type == double.class) {
                return Double.valueOf(0d);
            }
            if (type == char.class) {
                return Character.valueOf((char) 0);
            }
            return null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable mockingProblem) {
                return null;
            }
        }
        return null;
    }

    private static void setField(Object target, String fieldName, Object fieldValue) throws Exception {
        Class<?> current = target.getClass();
        while (current != null) {
            try {
                Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, fieldValue);
                return;
            } catch (NoSuchFieldException notHere) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found on " + target.getClass().getName());
    }
}
