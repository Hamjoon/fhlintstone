// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

public class TypeInformation_addAttribute_4_SBDTest {

    @Test
    public void testAddAttribute() throws Exception {
        TypeInformation typeInformation = createTypeInformation();

        // locate the internal attribute storage (declared somewhere in the type hierarchy)
        Field attributeListField = null;
        for (Class<?> current = TypeInformation.class;
             current != null && attributeListField == null;
             current = current.getSuperclass()) {
            try {
                attributeListField = current.getDeclaredField("attributeList");
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super class
            }
        }
        assertNotNull("TypeInformation must keep an attribute list", attributeListField);
        attributeListField.setAccessible(true);

        Object stored = attributeListField.get(typeInformation);
        if (!(stored instanceof Collection)) {
            stored = new ArrayList<Object>();
            attributeListField.set(typeInformation, stored);
        }

        @SuppressWarnings("unchecked")
        Collection<Object> attributeList = (Collection<Object>) stored;
        int sizeBeforeAdding = attributeList.size();

        ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);
        assertNotNull("the attribute used in this test must not be null", attribute);

        // when
        typeInformation.addAttribute(attribute);

        // then
        assertTrue("addAttribute must store the given attribute", attributeList.contains(attribute));

        boolean sameInstanceAdded = false;
        for (Object entry : attributeList) {
            if (entry == attribute) {
                sameInstanceAdded = true;
                break;
            }
        }
        assertTrue("addAttribute must add the very same instance", sameInstanceAdded);

        assertThat("exactly one attribute must have been added",
                attributeList.size(), is(sizeBeforeAdding + 1));
        assertEquals("the attribute list must grow by exactly one element",
                sizeBeforeAdding + 1, attributeList.size());
    }

    /**
     * Creates a usable {@link TypeInformation} instance, independent of the concrete
     * constructor signature of the class under test.
     */
    private static TypeInformation createTypeInformation() throws Exception {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : TypeInformation.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        constructors.sort(Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount()));

        for (boolean useMocks : new boolean[]{Boolean.TRUE, Boolean.FALSE}) {
            for (Constructor<?> constructor : constructors) {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = defaultValue(parameterTypes[i], useMocks);
                }
                try {
                    return (TypeInformation) constructor.newInstance(arguments);
                } catch (Throwable ignored) {
                    // try the next candidate constructor
                }
            }
        }

        // last resort: a partially mocked instance whose state is filled by this test
        TypeInformation typeInformation =
                Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
        Field attributeListField = TypeInformation.class.getDeclaredField("attributeList");
        attributeListField.setAccessible(true);
        attributeListField.set(typeInformation, new ArrayList<Object>());
        return typeInformation;
    }

    private static Object defaultValue(Class<?> type, boolean useMock) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        if (type == String.class) {
            return "TestType";
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (useMock) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
