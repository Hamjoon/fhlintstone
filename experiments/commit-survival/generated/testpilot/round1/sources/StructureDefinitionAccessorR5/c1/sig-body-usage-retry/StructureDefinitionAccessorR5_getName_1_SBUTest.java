// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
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
import java.util.List;
import java.util.Optional;

public class StructureDefinitionAccessorR5_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // given a StructureDefinition that carries a name element
        StructureDefinition namedStructureDefinition = new StructureDefinition();
        namedStructureDefinition.setName("PatientResource");

        StructureDefinitionAccessorR5 namedAccessor = newAccessor(namedStructureDefinition);

        // when asking for the name
        Optional<String> result = namedAccessor.getName();

        // then the name is returned wrapped in an Optional
        assertNotNull(result);
        assertThat(result, Matchers.equalTo(Optional.of("PatientResource")));
        assertTrue(result.isPresent());
        assertEquals("PatientResource", result.get());

        // and a StructureDefinition without a name element yields an empty Optional
        StructureDefinition unnamedStructureDefinition = new StructureDefinition();
        StructureDefinitionAccessorR5 unnamedAccessor = newAccessor(unnamedStructureDefinition);

        Optional<String> emptyResult = unnamedAccessor.getName();

        assertNotNull(emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertFalse(emptyResult.isPresent());
        assertNull(emptyResult.orElse(null));
    }

    /**
     * Creates an accessor around the given StructureDefinition, tolerating the different
     * possible constructor signatures (and even the absence of a suitable constructor) of
     * the accessor class.
     */
    private static StructureDefinitionAccessorR5 newAccessor(StructureDefinition structureDefinition) throws Exception {
        // 1) try every declared constructor with a best effort argument list
        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();

            List<Object[]> argumentSets = new ArrayList<>();
            argumentSets.add(buildArguments(constructor, structureDefinition, true));
            argumentSets.add(buildArguments(constructor, structureDefinition, false));

            for (Object[] arguments : argumentSets) {
                try {
                    return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
                } catch (Exception | LinkageError ignored) {
                    // try the next argument combination / constructor
                }
            }
        }

        // 2) try a static factory method, if the class offers one
        StructureDefinitionAccessorR5 fromFactory = fromFactoryMethod(structureDefinition);
        if (fromFactory != null) {
            return fromFactory;
        }

        // 3) fallback: default constructor plus reflective field injection
        return injectFields(structureDefinition);
    }

    private static StructureDefinitionAccessorR5 fromFactoryMethod(StructureDefinition structureDefinition) {
        for (Method method : StructureDefinitionAccessorR5.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || !Modifier.isPublic(method.getModifiers())) {
                continue;
            }
            if (!StructureDefinitionAccessorR5.class.equals(method.getReturnType())) {
                continue;
            }
            Class<?>[] parameterTypes = method.getParameterTypes();
            if (parameterTypes.length != 1 || !isCompatible(parameterTypes[0], structureDefinition)) {
                continue;
            }
            try {
                method.setAccessible(true);
                return (StructureDefinitionAccessorR5) method.invoke(null, structureDefinition);
            } catch (Exception | LinkageError ignored) {
                // ignore and try the next candidate
            }
        }
        return null;
    }

    private static StructureDefinitionAccessorR5 injectFields(StructureDefinition structureDefinition) throws Exception {
        Constructor<?> defaultConstructor = null;
        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                defaultConstructor = constructor;
                break;
            }
        }
        if (defaultConstructor == null) {
            throw new IllegalStateException("StructureDefinitionAccessorR5 offers no usable constructor and no factory method");
        }

        defaultConstructor.setAccessible(true);
        StructureDefinitionAccessorR5 accessor = (StructureDefinitionAccessorR5) defaultConstructor.newInstance();

        for (Class<?> current = StructureDefinitionAccessorR5.class; current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (isCompatible(field.getType(), structureDefinition)) {
                        field.set(accessor, structureDefinition);
                    } else if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                        field.set(accessor, mock(field.getType()));
                    }
                } catch (Exception | LinkageError ignored) {
                    // ignore fields that cannot be written
                }
            }
        }
        return accessor;
    }

    private static Object[] buildArguments(Constructor<?> constructor, StructureDefinition structureDefinition, boolean useMocks) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        boolean varArgs = constructor.isVarArgs();

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];

            if (varArgs && i == parameterTypes.length - 1) {
                arguments[i] = Array.newInstance(parameterType.getComponentType(), 0);
            } else if (parameterType.isPrimitive()) {
                arguments[i] = primitiveDefault(parameterType);
            } else if (isCompatible(parameterType, structureDefinition)) {
                arguments[i] = structureDefinition;
            } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = useMocks ? mock(parameterType) : null;
            } else if (useMocks) {
                arguments[i] = mock(parameterType);
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }

    private static boolean isCompatible(Class<?> parameterType, StructureDefinition structureDefinition) {
        if (parameterType == null || parameterType.isPrimitive()) {
            return false;
        }
        // the parameter accepts a StructureDefinition (same type or a supertype such as Resource)
        return parameterType.isAssignableFrom(structureDefinition.getClass())
                || structureDefinition.getClass().isAssignableFrom(parameterType);
    }

    private static Object mock(Class<?> type) {
        try {
            if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
                return Mockito.mock(type);
            }
        } catch (Throwable ignored) {
            // fall through and return null
        }
        return null;
    }

    private static Object primitiveDefault(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return (byte) 0;
        }
        if (short.class.equals(type)) {
            return (short) 0;
        }
        if (char.class.equals(type)) {
            return (char) 0;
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
}
