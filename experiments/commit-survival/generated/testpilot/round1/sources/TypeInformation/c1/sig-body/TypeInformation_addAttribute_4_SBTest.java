// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;

import org.junit.Test;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addAttribute(ITypeAttribute attribute)
// public void addAttribute(ITypeAttribute attribute) {
//         this.attributeList.add(attribute);
//     }
public class TypeInformation_addAttribute_4_SBTest {

    @Test
    public void testAddAttribute() throws Exception {
        TypeInformation typeInformation = createTypeInformation();

        // the collection the implementation writes into
        Collection<Object> attributeList = attributeListOf(typeInformation);

        ITypeAttribute firstAttribute = Mockito.mock(ITypeAttribute.class);
        ITypeAttribute secondAttribute = Mockito.mock(ITypeAttribute.class);

        // precondition: nothing has been added so far
        assertNotNull("TypeInformation has to hold an attribute list", attributeList);
        assertEquals("the attribute list must be empty initially", 0, attributeList.size());
        assertFalse(attributeList.contains(firstAttribute));

        // exercise
        typeInformation.addAttribute(firstAttribute);

        // verify
        assertEquals("the added attribute has to be stored", 1, attributeList.size());
        assertTrue("the added attribute has to be part of the attribute list",
                attributeList.contains(firstAttribute));

        // a second attribute is appended behind the first one
        typeInformation.addAttribute(secondAttribute);

        assertEquals("both attributes have to be stored", 2, attributeList.size());
        assertTrue(attributeList.contains(firstAttribute));
        assertTrue(attributeList.contains(secondAttribute));

        Iterator<Object> iterator = attributeList.iterator();
        assertSame("attributes are kept in insertion order", firstAttribute, iterator.next());
        assertSame("attributes are kept in insertion order", secondAttribute, iterator.next());
        assertFalse("no further attribute may be stored", iterator.hasNext());
    }

    /**
     * Creates a TypeInformation instance without relying on one special constructor
     * signature: every declared constructor is tried with harmless arguments.
     */
    private static TypeInformation createTypeInformation() {
        Constructor<?>[] constructors = TypeInformation.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        Exception lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            for (boolean withMocks : new boolean[] { false, true }) {
                try {
                    return (TypeInformation) constructor
                            .newInstance(argumentsOf(constructor.getParameterTypes(), withMocks));
                } catch (Exception exception) {
                    lastFailure = exception;
                }
            }
        }
        fail("No usable constructor found to create a TypeInformation instance: " + lastFailure);
        return null;
    }

    private static Object[] argumentsOf(final Class<?>[] parameterTypes, final boolean withMocks) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentOf(parameterTypes[i], withMocks);
        }
        return arguments;
    }

    private static Object argumentOf(final Class<?> parameterType, final boolean withMocks) {
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType == boolean.class || parameterType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class || parameterType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class || parameterType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == char.class || parameterType == Character.class) {
            return Character.valueOf('\0');
        }
        if (parameterType == int.class || parameterType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class || parameterType == Long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class || parameterType == Float.class) {
            return Float.valueOf(0F);
        }
        if (parameterType == double.class || parameterType == Double.class) {
            return Double.valueOf(0D);
        }
        if (parameterType.isEnum()) {
            return parameterType.getEnumConstants()[0];
        }
        if (withMocks && !parameterType.isPrimitive()) {
            try {
                return Mockito.mock(parameterType);
            } catch (Throwable throwable) {
                return null;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static Collection<Object> attributeListOf(final TypeInformation typeInformation) throws Exception {
        Field attributeListField = findAttributeListField();
        attributeListField.setAccessible(true);

        Collection<Object> attributeList = (Collection<Object>) attributeListField.get(typeInformation);
        if (attributeList == null) {
            attributeList = new ArrayList<Object>();
            attributeListField.set(typeInformation, attributeList);
        }
        return attributeList;
    }

    private static Field findAttributeListField() throws NoSuchFieldException {
        for (Class<?> current = TypeInformation.class; current != null && current != Object.class; current = current
                .getSuperclass()) {
            try {
                return current.getDeclaredField("attributeList");
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException("attributeList");
    }
}
