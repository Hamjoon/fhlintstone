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

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// /**
//      * Adds an attribute to the type information.
//      *
//      * @param attribute the attribute to add
//      */
// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addAttribute(ITypeAttribute attribute)
public class TypeInformation_addAttribute_4_SDTest {

    @Test
    public void testAddAttribute() throws Exception {
        ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);

        TypeInformation typeInformation = newTypeInformation();
        ensureMutableContainers(typeInformation);

        typeInformation.addAttribute(attribute);

        List<Object> storedAttributes = readStoredAttributes(typeInformation);

        assertThat("the added attribute has to be kept by the type information",
                storedAttributes, Matchers.hasItem(attribute));
        assertFalse("the type information must not stay empty after adding an attribute",
                storedAttributes.isEmpty());
    }

    /**
     * Creates a {@link TypeInformation} instance without knowing the concrete constructor signature.
     */
    private static TypeInformation newTypeInformation() throws Exception {
        Constructor<?>[] constructors = TypeInformation.class.getDeclaredConstructors();
        Constructor<?> chosen = null;

        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() == 0) {
                chosen = constructor;
                break;
            }
        }

        if (chosen == null) {
            int smallest = Integer.MAX_VALUE;
            for (Constructor<?> constructor : constructors) {
                if (constructor.getParameterCount() < smallest) {
                    smallest = constructor.getParameterCount();
                    chosen = constructor;
                }
            }
        }

        assertNotNull("TypeInformation must provide at least one constructor", chosen);
        chosen.setAccessible(true);

        Object[] arguments = new Object[chosen.getParameterCount()];
        for (int i = 0; i < arguments.length; i++) {
            arguments[i] = argumentValue(chosen.getParameterTypes()[i]);
        }

        return (TypeInformation) chosen.newInstance(arguments);
    }

    private static Object argumentValue(Class<?> parameterType) {
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (!parameterType.isPrimitive()) {
            try {
                return Mockito.mock(parameterType);
            } catch (Throwable throwable) {
                return null;
            }
        }
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return (byte) 0;
        }
        if (parameterType == short.class) {
            return (short) 0;
        }
        if (parameterType == char.class) {
            return (char) 0;
        }
        if (parameterType == int.class) {
            return 0;
        }
        if (parameterType == long.class) {
            return 0L;
        }
        if (parameterType == float.class) {
            return 0f;
        }
        return 0d;
    }

    /**
     * Makes sure that container fields are usable even if they were not initialised by the constructor.
     */
    private static void ensureMutableContainers(Object target) throws Exception {
        for (Class<?> current = target.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                if (field.get(target) != null) {
                    continue;
                }
                Class<?> type = field.getType();
                if (List.class.equals(type) || Collection.class.equals(type)) {
                    field.set(target, new ArrayList<Object>());
                } else if (HashSet.class.equals(type) || Set.class.equals(type)) {
                    field.set(target, new HashSet<Object>());
                } else if (Map.class.equals(type) || HashMap.class.equals(type)) {
                    field.set(target, new HashMap<Object, Object>());
                }
            }
        }
    }

    /**
     * Reads the attributes that are currently held by the given type information.
     */
    private static List<Object> readStoredAttributes(TypeInformation typeInformation) throws Exception {
        for (String candidate : new String[] {"getAttributes", "getAttributeList", "getProperties", "getFields"}) {
            Method method = findMethod(TypeInformation.class, candidate);
            if (method == null) {
                continue;
            }
            Object result = method.invoke(typeInformation);
            if (result instanceof Collection) {
                return new ArrayList<Object>((Collection<?>) result);
            }
        }
        return collectFromFields(typeInformation);
    }

    private static Method findMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // try the next class in the hierarchy
            }
        }
        return null;
    }

    private static List<Object> collectFromFields(Object target) throws Exception {
        List<Object> values = new ArrayList<Object>();
        for (Class<?> current = target.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                Object value = field.get(target);
                if (value instanceof Collection) {
                    values.addAll((Collection<?>) value);
                } else if (value instanceof Map) {
                    values.addAll(((Map<?, ?>) value).values());
                } else if (value != null && value.getClass().isArray()) {
                    int length = Array.getLength(value);
                    for (int i = 0; i < length; i++) {
                        values.add(Array.get(value, i));
                    }
                }
            }
        }
        return values;
    }
}
