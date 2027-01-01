// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addFixedValue(ITypeFixedValue value)
// public void addFixedValue(ITypeFixedValue value) {
//         this.fixedValueList.add(value);
//     }
public class TypeInformation_addFixedValue_5_SBTest {

    @Test
    public void testAddFixedValue() throws Exception {
        TypeInformation typeInformation = newTypeInformation();

        List<ITypeFixedValue> fixedValueList = readFixedValueList(typeInformation);
        int sizeBefore = fixedValueList.size();

        ITypeFixedValue firstValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondValue = Mockito.mock(ITypeFixedValue.class);

        typeInformation.addFixedValue(firstValue);
        typeInformation.addFixedValue(secondValue);

        // both values have been appended, in the given order
        assertThat(fixedValueList, Matchers.hasSize(sizeBefore + 2));
        assertSame(firstValue, fixedValueList.get(sizeBefore));
        assertSame(secondValue, fixedValueList.get(sizeBefore + 1));
        assertThat(fixedValueList, Matchers.hasItems(firstValue, secondValue));
    }

    /**
     * Creates a TypeInformation instance without knowing the exact constructor signature.
     * Falls back to a Mockito instance (which still executes the real method bodies)
     * if no constructor can be invoked.
     */
    private static TypeInformation newTypeInformation() {
        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(TypeInformation.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = defaultValue(parameterTypes[i]);
                }
                return (TypeInformation) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next constructor
            } catch (Error ignored) {
                // try the next constructor
            }
        }

        return Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf((char) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        return null;
    }

    /**
     * Returns the list the fixed values are stored in, making sure it is not null.
     */
    @SuppressWarnings("unchecked")
    private static List<ITypeFixedValue> readFixedValueList(TypeInformation typeInformation) throws Exception {
        for (Class<?> type = typeInformation.getClass(); type != null; type = type.getSuperclass()) {
            Field field;
            try {
                field = type.getDeclaredField("fixedValueList");
            } catch (NoSuchFieldException ignored) {
                continue;
            }
            field.setAccessible(true);
            Object current = field.get(typeInformation);
            if (current instanceof List) {
                return (List<ITypeFixedValue>) current;
            }
            if (List.class.isAssignableFrom(field.getType())) {
                List<ITypeFixedValue> fixedValueList = new ArrayList<ITypeFixedValue>();
                field.set(typeInformation, fixedValueList);
                return fixedValueList;
            }
            throw new IllegalStateException("Unexpected type of field 'fixedValueList': " + field.getType());
        }
        throw new IllegalStateException("TypeInformation has no field 'fixedValueList'");
    }
}
