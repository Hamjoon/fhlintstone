// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TypeInformation_addFixedValue_5_SBDTest {

    /** Name of the internal collection that stores the added fixed values. */
    private static final String FIXED_VALUE_LIST_FIELD = "fixedValueList";

    @Test
    public void testAddFixedValue() throws Exception {
        TypeInformation typeInformation = createTypeInformation();
        assertNotNull("A TypeInformation instance could not be created.", typeInformation);

        ITypeFixedValue firstValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondValue = Mockito.mock(ITypeFixedValue.class);

        typeInformation.addFixedValue(firstValue);
        typeInformation.addFixedValue(secondValue);

        List<?> fixedValues = readFixedValues(typeInformation);

        assertEquals("Both fixed values have to be stored.", 2, fixedValues.size());
        assertThat("The first added fixed value is expected.",
                fixedValues.get(0), Matchers.sameInstance(firstValue));
        assertThat("The second added fixed value is expected.",
                fixedValues.get(1), Matchers.sameInstance(secondValue));
    }

    /**
     * Creates a {@link TypeInformation} instance by using the constructor that fits best,
     * filling every parameter with a mock object (or a default value for primitives).
     */
    private static TypeInformation createTypeInformation() throws Exception {
        Constructor<?>[] constructors = TypeInformation.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> o1, Constructor<?> o2) {
                return Integer.compare(o2.getParameterTypes().length, o1.getParameterTypes().length);
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                return (TypeInformation) constructor.newInstance(argumentsFor(constructor));
            } catch (Exception ignored) {
                // try the next available constructor
            }
        }
        return createTypeInformationByMocking();
    }

    /**
     * Fallback: creates an uninitialized instance and initializes the internal collection manually.
     */
    private static TypeInformation createTypeInformationByMocking() throws Exception {
        TypeInformation typeInformation =
                Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
        Field field = findFixedValueListField(TypeInformation.class);
        if (field != null) {
            field.setAccessible(true);
            field.set(typeInformation, new ArrayList<ITypeFixedValue>());
        }
        return typeInformation;
    }

    private static Object[] argumentsFor(Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object argumentFor(Class<?> parameterType) {
        if (ClassAnnotation.class.equals(parameterType)
                || NestedClassConfiguration.class.equals(parameterType)
                || StructureDefinitionClassConfiguration.class.equals(parameterType)
                || parameterType.isInterface()
                || (!parameterType.isPrimitive() && !Modifier.isFinal(parameterType.getModifiers()))) {
            return Mockito.mock(parameterType);
        }
        if (boolean.class.equals(parameterType)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(parameterType)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(parameterType)) {
            return Short.valueOf((short) 0);
        }
        if (char.class.equals(parameterType)) {
            return Character.valueOf('\0');
        }
        if (int.class.equals(parameterType)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(parameterType)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(parameterType)) {
            return Float.valueOf(0F);
        }
        if (double.class.equals(parameterType)) {
            return Double.valueOf(0D);
        }
        return null;
    }

    /**
     * Reads the collection of fixed values, either from the internal field or from a
     * corresponding accessor method.
     */
    private static List<?> readFixedValues(TypeInformation typeInformation) throws Exception {
        Field field = findFixedValueListField(TypeInformation.class);
        if (field != null) {
            field.setAccessible(true);
            Object value = field.get(typeInformation);
            if (value instanceof List) {
                return (List<?>) value;
            }
        }
        for (Method method : TypeInformation.class.getMethods()) {
            if (method.getParameterTypes().length == 0
                    && List.class.isAssignableFrom(method.getReturnType())) {
                Object value = method.invoke(typeInformation);
                if (value instanceof List) {
                    return (List<?>) value;
                }
            }
        }
        throw new AssertionError("No collection of fixed values could be determined.");
    }

    private static Field findFixedValueListField(Class<?> type) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(FIXED_VALUE_LIST_FIELD);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
