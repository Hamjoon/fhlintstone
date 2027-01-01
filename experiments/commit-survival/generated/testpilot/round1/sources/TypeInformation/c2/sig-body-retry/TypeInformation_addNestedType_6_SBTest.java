// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addNestedType(ITypeInformation nestedType)
// public void addNestedType(ITypeInformation nestedType) {
//         this.nestedTypeList.add(nestedType);
//     }
public class TypeInformation_addNestedType_6_SBTest {

    @Test
    public void testAddNestedType() throws Exception {
        TypeInformation typeInformation = newTypeInformation();

        ITypeInformation firstNestedType = Mockito.mock(ITypeInformation.class);
        ITypeInformation secondNestedType = Mockito.mock(ITypeInformation.class);

        assertNotNull("TypeInformation under test must not be null", typeInformation);

        // Read the internal collection that addNestedType(...) writes into.
        Field nestedTypeListField = TypeInformation.class.getDeclaredField("nestedTypeList");
        nestedTypeListField.setAccessible(true);

        Object fieldValue = nestedTypeListField.get(typeInformation);
        if (!(fieldValue instanceof List)) {
            nestedTypeListField.set(typeInformation, new ArrayList<ITypeInformation>());
        }

        @SuppressWarnings("unchecked")
        List<ITypeInformation> nestedTypes = (List<ITypeInformation>) nestedTypeListField.get(typeInformation);
        assertNotNull("nestedTypeList must be initialised", nestedTypes);

        int sizeBeforeAdding = nestedTypes.size();
        assertFalse("the list must be empty before the first call", sizeBeforeAdding > 0);

        // First call: the given nested type is appended to the list.
        typeInformation.addNestedType(firstNestedType);

        assertEquals("exactly one nested type must have been added", sizeBeforeAdding + 1, nestedTypes.size());
        assertSame("the stored element must be the passed instance",
                firstNestedType, nestedTypes.get(nestedTypes.size() - 1));
        assertTrue(nestedTypes.contains(firstNestedType));

        // Second call: further nested types are kept next to the already added ones.
        typeInformation.addNestedType(secondNestedType);

        assertEquals("both nested types must be stored now", sizeBeforeAdding + 2, nestedTypes.size());
        assertSame("the first element must still be the first nested type",
                firstNestedType, nestedTypes.get(sizeBeforeAdding));
        assertSame("the last element must be the second nested type",
                secondNestedType, nestedTypes.get(nestedTypes.size() - 1));

        // Adding the same type again is not filtered out.
        typeInformation.addNestedType(firstNestedType);

        assertEquals("duplicates are not removed", sizeBeforeAdding + 3, nestedTypes.size());
        assertSame(firstNestedType, nestedTypes.get(nestedTypes.size() - 1));
    }

    /**
     * Creates an instance of {@link TypeInformation}.
     *
     * <p>The class does not provide a no-argument constructor, therefore the declared
     * constructors are used with neutral default values. If every declared constructor
     * refuses those values, the instance is created without running any constructor.</p>
     */
    private static TypeInformation newTypeInformation() throws Exception {
        TypeInformation viaConstructor = tryDeclaredConstructors();
        if (viaConstructor != null) {
            return viaConstructor;
        }
        return newInstanceWithoutConstructor();
    }

    private static TypeInformation tryDeclaredConstructors() {
        Constructor<?>[] constructors = TypeInformation.class.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = neutralValue(parameterTypes[i]);
                }
                return (TypeInformation) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next declared constructor
            }
        }
        return null;
    }

    private static TypeInformation newInstanceWithoutConstructor() throws Exception {
        Class<?> reflectionFactoryClass = Class.forName("sun.reflect.ReflectionFactory");
        Object reflectionFactory = reflectionFactoryClass.getMethod("getReflectionFactory").invoke(null);
        Method newConstructorForSerialization = reflectionFactoryClass.getMethod(
                "newConstructorForSerialization", Class.class, Constructor.class);
        Constructor<?> objectConstructor = Object.class.getDeclaredConstructor();
        Constructor<?> serializationConstructor = (Constructor<?>) newConstructorForSerialization.invoke(
                reflectionFactory, TypeInformation.class, objectConstructor);
        serializationConstructor.setAccessible(true);
        return (TypeInformation) serializationConstructor.newInstance();
    }

    private static Object neutralValue(Class<?> type) {
        if (type == null || !type.isPrimitive()) {
            if (Optional.class.equals(type)) {
                return Optional.empty();
            }
            return null;
        }
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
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
            return Float.valueOf(0.0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0.0d);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
        }
        return null;
    }
}
