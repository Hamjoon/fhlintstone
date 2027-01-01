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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Optional;

// /**
//      * Adds a component of a complex fixed value to the parent value.
//      *
//      * @param value the value to add
//      */
// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public void addComponentValue(ITypeFixedValue value)
// public void addComponentValue(ITypeFixedValue value) {
//         this.componentValueList.add(value);
//     }
public class TypeFixedValue_addComponentValue_3_SBDTest {

    @Test
    public void testAddComponentValue() throws Exception {
        // given
        TypeFixedValue typeFixedValue = createTypeFixedValue();
        ITypeFixedValue firstComponentValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondComponentValue = Mockito.mock(ITypeFixedValue.class);

        // when
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);

        // then
        List<?> componentValueList = readComponentValueList(typeFixedValue);
        assertNotNull("The component value list must exist.", componentValueList);
        assertThat(componentValueList, Matchers.hasSize(2));
        assertThat(componentValueList, Matchers.contains(firstComponentValue, secondComponentValue));
    }

    /**
     * Creates an instance of {@link TypeFixedValue} without knowing the exact signature of its
     * constructor. The most general declared constructor is used and every parameter is filled
     * with a reasonable value (empty strings, empty optionals, mocks or enum constants).
     */
    private static TypeFixedValue createTypeFixedValue() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : TypeFixedValue.class.getDeclaredConstructors()) {
            if (constructor == null
                    || candidate.getParameterCount() > constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        assertNotNull("TypeFixedValue must declare at least one constructor.", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }
        return (TypeFixedValue) constructor.newInstance(arguments);
    }

    private static Object createArgument(Class<?> type) {
        if (type == String.class) {
            return "value";
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == boolean.class || type == Boolean.class) {
            return false;
        }
        if (type.isPrimitive() || type == Character.class || type == char.class) {
            return type.getTypeName().startsWith("char") ? (Object) ' ' : (Object) Integer.valueOf(0);
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable throwable) {
                return null;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static List<?> readComponentValueList(TypeFixedValue typeFixedValue) {
        for (Class<?> currentClass = typeFixedValue.getClass(); currentClass != null; currentClass = currentClass.getSuperclass()) {
            try {
                Field componentValueListField = currentClass.getDeclaredField("componentValueList");
                componentValueListField.setAccessible(true);
                return (List<?>) componentValueListField.get(typeFixedValue);
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Could not read the component value list.", e);
            }
        }
        return null;
    }
}
