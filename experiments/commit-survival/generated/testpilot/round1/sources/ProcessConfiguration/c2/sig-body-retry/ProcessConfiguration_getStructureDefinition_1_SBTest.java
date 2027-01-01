package de.fhlintstone.process.config;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.process.config.ProcessConfiguration
// public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI)
public class ProcessConfiguration_getStructureDefinition_1_SBTest {

    private static final String STRUCTURE_DEFINITION_CLASSES_FIELD = "structureDefinitionClasses";

    @Test
    public void testGetStructureDefinition() throws Exception {
        URI matchingUri = URI.create("http://www.example.com/structures/matching.bpmn");
        URI otherUri = URI.create("http://www.example.com/structures/other.bpmn");
        URI unknownUri = URI.create("http://www.example.com/structures/unknown.bpmn");

        StructureDefinitionClassConfiguration matching =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(matching.getStructureDefinition()).thenReturn(matchingUri);

        StructureDefinitionClassConfiguration other =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(other.getStructureDefinition()).thenReturn(otherUri);

        ProcessConfiguration configuration = newConfiguration(matching, other);

        // the configured structure definition must be found by its URI
        Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(matchingUri);

        assertThat(result.isPresent(), Matchers.is(true));
        assertSame(matching, result.get());

        // the second configured structure definition is resolved independently
        Optional<StructureDefinitionClassConfiguration> otherResult =
                configuration.getStructureDefinition(otherUri);

        assertThat(otherResult.isPresent(), Matchers.is(true));
        assertSame(other, otherResult.get());

        // an unknown URI must not be matched
        Optional<StructureDefinitionClassConfiguration> notFound =
                configuration.getStructureDefinition(unknownUri);

        assertNotNull(notFound);
        assertFalse(notFound.isPresent());
    }

    /**
     * Creates a ProcessConfiguration instance. The class does not provide a no-args constructor,
     * therefore the available constructor is used reflectively and all parameters are filled with
     * harmless default values. The structure definitions are handed over via the matching
     * constructor parameter (if it can be detected), otherwise they are injected into the
     * corresponding field afterwards.
     */
    private static ProcessConfiguration newConfiguration(
            StructureDefinitionClassConfiguration... structureDefinitionClasses) throws Exception {

        Constructor<?> constructor = findConstructor();
        constructor.setAccessible(true);

        Type[] genericParameterTypes = constructor.getGenericParameterTypes();
        int structureDefinitionParameter = findStructureDefinitionParameter(constructor);

        Object[] arguments = new Object[genericParameterTypes.length];
        for (int i = 0; i < arguments.length; i++) {
            if (i == structureDefinitionParameter) {
                List<Object> values = new ArrayList<Object>();
                for (StructureDefinitionClassConfiguration each : structureDefinitionClasses) {
                    values.add(each);
                }
                arguments[i] = compatibleCollection(rawType(genericParameterTypes[i]), values);
            } else {
                arguments[i] = emptyValue(genericParameterTypes[i]);
            }
        }

        ProcessConfiguration configuration =
                (ProcessConfiguration) constructor.newInstance(arguments);

        if (structureDefinitionParameter < 0) {
            for (StructureDefinitionClassConfiguration each : structureDefinitionClasses) {
                addStructureDefinitionClass(configuration, each);
            }
        }

        return configuration;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addStructureDefinitionClass(ProcessConfiguration configuration,
            StructureDefinitionClassConfiguration structureDefinitionClass) throws Exception {
        Field field = findField(configuration.getClass(), STRUCTURE_DEFINITION_CLASSES_FIELD);
        field.setAccessible(true);

        Object current = field.get(configuration);
        List<Object> values = new ArrayList<Object>();
        if (current instanceof Collection) {
            values.addAll((Collection<?>) current);
        }
        values.add(structureDefinitionClass);

        field.set(configuration, compatibleCollection(field.getType(), values));
    }

    private static Object compatibleCollection(Class<?> rawType, Collection<?> values) {
        if (rawType != null) {
            if (rawType.isAssignableFrom(ArrayList.class)) {
                return new ArrayList<Object>(values);
            }
            if (rawType.isAssignableFrom(LinkedHashSet.class)) {
                return new LinkedHashSet<Object>(values);
            }
            Class<?> immutableList = guavaImmutableList();
            if (immutableList != null && immutableList.isAssignableFrom(rawType)) {
                try {
                    Method copyOf = immutableList.getMethod("copyOf", Collection.class);
                    return copyOf.invoke(null, new ArrayList<Object>(values));
                } catch (ReflectiveOperationException ignored) {
                    // fall through to the mutable default below
                }
            }
        }
        return new ArrayList<Object>(values);
    }

    private static Class<?> guavaImmutableList() {
        try {
            return Class.forName("com.google.common.collect.ImmutableList");
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private static Object emptyValue(Type type) {
        Class<?> rawType = rawType(type);
        if (rawType == null) {
            return null;
        }
        if (rawType == boolean.class) {
            return Boolean.FALSE;
        }
        if (rawType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (rawType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (rawType == int.class) {
            return Integer.valueOf(0);
        }
        if (rawType == long.class) {
            return Long.valueOf(0L);
        }
        if (rawType == float.class) {
            return Float.valueOf(0f);
        }
        if (rawType == double.class) {
            return Double.valueOf(0d);
        }
        if (rawType == char.class) {
            return Character.valueOf((char) 0);
        }
        if (rawType.isEnum()) {
            Object[] constants = rawType.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (Optional.class.isAssignableFrom(rawType)) {
            return Optional.empty();
        }
        if (rawType.isArray()) {
            return Array.newInstance(rawType.getComponentType(), 0);
        }
        if (Map.class.isAssignableFrom(rawType)) {
            return new HashMap<Object, Object>();
        }
        if (Collection.class.isAssignableFrom(rawType)) {
            return new ArrayList<Object>();
        }
        if (rawType == String.class) {
            return "";
        }
        return null;
    }

    private static Class<?> rawType(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return rawType(((ParameterizedType) type).getRawType());
        }
        if (type instanceof GenericArrayType) {
            Class<?> component = rawType(((GenericArrayType) type).getGenericComponentType());
            return component == null ? null : Array.newInstance(component, 0).getClass();
        }
        return null;
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> constructor : ProcessConfiguration.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                return constructor;
            }
            if (fallback == null
                    || constructor.getParameterCount() > fallback.getParameterCount()) {
                fallback = constructor;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException(
                    "No constructor found for " + ProcessConfiguration.class);
        }
        return fallback;
    }

    private static int findStructureDefinitionParameter(Constructor<?> constructor) {
        Type[] genericParameterTypes = constructor.getGenericParameterTypes();
        for (int i = 0; i < genericParameterTypes.length; i++) {
            Type parameterType = genericParameterTypes[i];
            if (!(parameterType instanceof ParameterizedType)) {
                continue;
            }
            for (Type argument : ((ParameterizedType) parameterType).getActualTypeArguments()) {
                if (StructureDefinitionClassConfiguration.class.equals(argument)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
