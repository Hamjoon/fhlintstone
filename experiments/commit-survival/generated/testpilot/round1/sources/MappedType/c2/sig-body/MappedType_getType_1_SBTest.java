package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.MappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

public class MappedType_getType_1_SBTest {

    @Test
    public void testGetType() throws Exception {
        Field frameworkTypeField = field("frameworkType");
        Field preferredTypeField = field("preferredType");
        Class<?> typeNameClass = typeNameClass(preferredTypeField);

        Object frameworkType = typeName(typeNameClass, 0);
        Object preferredType = typeName(typeNameClass, 1);

        // A present preferred type takes precedence over the framework type.
        MappedType withPreferredType = mappedType(frameworkTypeField, frameworkType, preferredTypeField, preferredType);
        Optional<?> result = withPreferredType.getType();
        assertTrue("the preferred type must be returned", result.isPresent());
        assertSame(preferredType, result.get());

        // Without a preferred type the framework type is used.
        MappedType withoutPreferredType = mappedType(frameworkTypeField, frameworkType, preferredTypeField, null);
        result = withoutPreferredType.getType();
        assertTrue("the framework type must be returned", result.isPresent());
        assertSame(frameworkType, result.get());

        // Without any type at all an empty Optional is returned.
        MappedType withoutType = mappedType(frameworkTypeField, null, preferredTypeField, null);
        assertEquals(Optional.empty(), withoutType.getType());
        assertFalse(withoutType.getType().isPresent());
    }

    /**
     * Creates a {@link MappedType} whose two type options are set to the given values, so that the
     * test does not depend on the concrete way a MappedType is built.
     */
    private static MappedType mappedType(Field frameworkTypeField, Object frameworkType,
                                         Field preferredTypeField, Object preferredType) throws Exception {
        MappedType mappedType = newMappedType();
        frameworkTypeField.set(mappedType, Optional.ofNullable(frameworkType));
        preferredTypeField.set(mappedType, Optional.ofNullable(preferredType));
        return mappedType;
    }

    private static MappedType newMappedType() {
        for (Constructor<?> constructor : MappedType.class.getDeclaredConstructors()) {
            if (constructor.isSynthetic()) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (MappedType) constructor.newInstance(argumentsFor(constructor.getParameterTypes()));
            } catch (Exception ignored) {
                // try the next constructor
            }
        }
        MappedType mappedType = Mockito.mock(MappedType.class);
        Mockito.when(mappedType.getType()).thenCallRealMethod();
        return mappedType;
    }

    private static Field field(String name) throws NoSuchFieldException {
        for (Class<?> owner = MappedType.class; owner != null; owner = owner.getSuperclass()) {
            try {
                Field field = owner.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Class<?> typeNameClass(Field typeField) {
        Type genericType = typeField.getGenericType();
        if (genericType instanceof ParameterizedType) {
            Type[] typeArguments = ((ParameterizedType) genericType).getActualTypeArguments();
            if (typeArguments.length == 1 && typeArguments[0] instanceof Class) {
                return (Class<?>) typeArguments[0];
            }
        }
        throw new IllegalStateException("Cannot determine the type of the field " + typeField);
    }

    private static Object typeName(Class<?> typeNameClass, int index) {
        if (typeNameClass.isEnum()) {
            Object[] constants = typeNameClass.getEnumConstants();
            if (constants.length == 0) {
                throw new IllegalStateException("Cannot create an instance of " + typeNameClass);
            }
            return constants[Math.min(index, constants.length - 1)];
        }
        try {
            return Mockito.mock(typeNameClass);
        } catch (RuntimeException ignored) {
            // fall back to instantiating the type through one of its constructors
        }
        for (Constructor<?> constructor : typeNameClass.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(argumentsFor(constructor.getParameterTypes()));
            } catch (Exception ignored) {
                // try the next constructor
            }
        }
        throw new IllegalStateException("Cannot create an instance of " + typeNameClass);
    }

    private static Object[] argumentsFor(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object argumentFor(Class<?> parameterType) {
        if (parameterType.isPrimitive()) {
            if (parameterType == boolean.class) return Boolean.FALSE;
            if (parameterType == char.class) return (char) 0;
            if (parameterType == byte.class) return (byte) 0;
            if (parameterType == short.class) return (short) 0;
            if (parameterType == int.class) return 0;
            if (parameterType == long.class) return 0L;
            if (parameterType == float.class) return 0.0f;
            return 0.0d;
        }
        if (parameterType == String.class) return "";
        if (parameterType == Optional.class) return Optional.empty();
        if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        try {
            return Mockito.mock(parameterType);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
