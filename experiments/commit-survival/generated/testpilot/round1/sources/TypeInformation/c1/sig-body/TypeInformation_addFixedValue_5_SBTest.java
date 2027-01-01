// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addFixedValue(ITypeFixedValue value)
// public void addFixedValue(ITypeFixedValue value) {
//         this.fixedValueList.add(value);
//     }
public class TypeInformation_addFixedValue_5_SBTest {

    @Test
    public void testAddFixedValue() throws Exception {
        TypeInformation typeInformation = newTypeInformation();

        ITypeFixedValue firstValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondValue = Mockito.mock(ITypeFixedValue.class);

        // precondition: no fixed value has been registered yet
        assertTrue("fixed value list must be empty initially",
                readFixedValueList(typeInformation).isEmpty());

        // exercise
        typeInformation.addFixedValue(firstValue);
        typeInformation.addFixedValue(secondValue);

        // both values have been appended, in insertion order
        List<?> fixedValues = readFixedValueList(typeInformation);
        assertEquals("both fixed values must be stored", 2, fixedValues.size());
        assertSame("first added value must be kept", firstValue, fixedValues.get(0));
        assertSame("second added value must be kept", secondValue, fixedValues.get(1));
    }

    /**
     * Reads the internal {@code fixedValueList} of the given instance without relying on a
     * specific accessor name.
     */
    @SuppressWarnings("unchecked")
    private static List<?> readFixedValueList(TypeInformation typeInformation) throws Exception {
        for (Class<?> current = typeInformation.getClass(); current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField("fixedValueList");
                field.setAccessible(true);
                Object value = field.get(typeInformation);
                if (value == null) {
                    return Collections.emptyList();
                }
                return (List<Object>) value;
            } catch (NoSuchFieldException ignored) {
                // try the next entry of the class hierarchy
            }
        }
        fail("no field 'fixedValueList' found on " + typeInformation.getClass().getName());
        return Collections.emptyList();
    }

    /**
     * Creates a {@link TypeInformation} instance, preferring the no argument constructor.
     */
    private static TypeInformation newTypeInformation() throws Exception {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : TypeInformation.class.getDeclaredConstructors()) {
            if (candidate.getParameterTypes().length == 0) {
                chosen = candidate;
                break;
            }
            if (chosen == null || candidate.getParameterTypes().length < chosen.getParameterTypes().length) {
                chosen = candidate;
            }
        }
        assertNotNull("TypeInformation must provide a usable constructor", chosen);
        chosen.setAccessible(true);

        Class<?>[] parameterTypes = chosen.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return (TypeInformation) chosen.newInstance(arguments);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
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
            return Float.valueOf(0F);
        }
        return Double.valueOf(0D);
    }
}
