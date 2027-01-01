// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public ImmutableList<ITypeAttribute> getAttributes()
// @Override
//     public ImmutableList<ITypeAttribute> getAttributes() {
//         return ImmutableList.copyOf(this.attributeList);
//     }
public class TypeInformation_getAttributes_1_SBTest {

    private static final String FIRST_ATTRIBUTE = "familyName";
    private static final String SECOND_ATTRIBUTE = "givenName";

    @Test
    public void testGetAttributes() throws Exception {
        List<Object> attributeList = new ArrayList<Object>();
        attributeList.add(FIRST_ATTRIBUTE);
        attributeList.add(SECOND_ATTRIBUTE);

        TypeInformation typeInformation = createTypeInformation(attributeList);
        assertNotNull("the tested TypeInformation must be created", typeInformation);

        ImmutableList<?> attributes = typeInformation.getAttributes();

        assertNotNull("getAttributes() must not return null", attributes);
        assertEquals("all stored attributes have to be returned", 2, attributes.size());
        assertThat(attributes, Matchers.<Object>contains(FIRST_ATTRIBUTE, SECOND_ATTRIBUTE));

        // the returned list is a defensive, immutable copy
        try {
            @SuppressWarnings("unchecked")
            List<Object> mutableView = (List<Object>) attributes;
            mutableView.add("additionalAttribute");
            fail("getAttributes() has to return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // the returned list cannot be modified
        }

        assertEquals("the rejected modification must not change the result", 2, attributes.size());
    }

    /**
     * Creates a {@link TypeInformation} instance which holds the given attributes.
     */
    private static TypeInformation createTypeInformation(List<Object> attributes) throws Exception {
        TypeInformation typeInformation = instantiate();
        setAttributeList(typeInformation, ImmutableList.copyOf(attributes));
        return typeInformation;
    }

    /**
     * Creates an instance without depending on a concrete constructor signature.
     */
    private static TypeInformation instantiate() {
        for (Constructor<?> constructor : TypeInformation.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[][] candidates = new Object[][]{defaultValues(parameterTypes), nullValues(parameterTypes)};
            for (Object[] arguments : candidates) {
                try {
                    return (TypeInformation) constructor.newInstance(arguments);
                } catch (Throwable ignored) {
                    // try the next constructor / argument combination
                }
            }
        }

        // no constructor could be used -> create the instance without executing a constructor
        return Mockito.mock(TypeInformation.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
    }

    private static void setAttributeList(TypeInformation typeInformation, List<?> attributes) throws Exception {
        for (Class<?> current = typeInformation.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField("attributeList");
                field.setAccessible(true);
                field.set(typeInformation, attributes);
                return;
            } catch (NoSuchFieldException ignored) {
                // look in the next class of the hierarchy
            }
        }
        throw new IllegalStateException("No attribute list found in " + TypeInformation.class.getName());
    }

    private static Object[] defaultValues(Class<?>[] parameterTypes) {
        Object[] values = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            values[i] = defaultValue(parameterTypes[i]);
        }
        return values;
    }

    private static Object[] nullValues(Class<?>[] parameterTypes) {
        Object[] values = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            values[i] = parameterTypes[i].isPrimitive() ? defaultValue(parameterTypes[i]) : null;
        }
        return values;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            if (type == String.class) {
                return "";
            }
            if (type == Class.class) {
                return Object.class;
            }
            if (List.class.isAssignableFrom(type)) {
                return new ArrayList<Object>();
            }
            if (Map.class.isAssignableFrom(type)) {
                return new HashMap<String, String>();
            }
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return 'x';
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        return null;
    }
}
