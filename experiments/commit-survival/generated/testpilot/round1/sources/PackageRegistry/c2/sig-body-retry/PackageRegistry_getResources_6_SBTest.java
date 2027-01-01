// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PackageRegistry_getResources_6_SBTest {

    private static final URI RESOURCE_URI = URI.create("http://example.org/fhir/Patient/123");

    @Test
    public void testGetResources() throws Exception {

        // ------------------------------------------------------------------
        // arrange - an instance of the class under test plus one indexed entry
        // ------------------------------------------------------------------
        PackageRegistry registry = createRegistry();
        initialiseLogger(registry);

        Field indexField = findField(PackageRegistry.class, "resourcesByURI");
        indexField.setAccessible(true);

        Class<?> infoClass = resolveInfoClass(indexField.getGenericType());
        boolean grouped = isGrouped(indexField.getGenericType());

        Field resourceTypeField = findField(infoClass, "resourceType");
        resourceTypeField.setAccessible(true);
        Field resourceField = findField(infoClass, "resource");
        resourceField.setAccessible(true);

        Object[] resourceTypes = resourceTypeField.getType().getEnumConstants();
        assertNotNull("the resource type must be an enum", resourceTypes);
        assertTrue("the resource type enum must have constants", resourceTypes.length > 0);

        Object requestedType = resourceTypes[0];
        for (Object candidate : resourceTypes) {
            if ("PATIENT".equals(((Enum<?>) candidate).name())) {
                requestedType = candidate;
                break;
            }
        }

        Object resource = newInstance(resourceField.getType());
        Object info = newInstance(infoClass);

        // the fields of the information holder may be declared final - a plain
        // Field.set would be rejected by the JVM, therefore a safe setter is used
        setFieldValue(resourceTypeField, info, requestedType);
        setFieldValue(resourceField, info, resource);

        Object index = createIndex(indexField.getType());
        if (grouped) {
            Collection<Object> group = new ArrayList<>();
            group.add(info);
            addToIndex(index, RESOURCE_URI, group);
        } else {
            addToIndex(index, RESOURCE_URI, info);
        }
        indexField.set(registry, index);

        Method getResources = PackageRegistry.class
                .getMethod("getResources", resourceTypeField.getType(), URI.class);

        // ------------------------------------------------------------------
        // act
        // ------------------------------------------------------------------
        Object result = getResources.invoke(registry, requestedType, RESOURCE_URI);

        // ------------------------------------------------------------------
        // assert - the indexed resource of the requested type is returned
        // ------------------------------------------------------------------
        assertThat(result, Matchers.notNullValue());
        List<Object> resources = castToList(result);
        assertThat(resources, Matchers.hasSize(1));
        assertSame(resource, resources.get(0));

        // ------------------------------------------------------------------
        // assert - resources with a different type are filtered out
        // ------------------------------------------------------------------
        Object otherType = null;
        for (Object candidate : resourceTypes) {
            if (!candidate.equals(requestedType)) {
                otherType = candidate;
                break;
            }
        }
        if (otherType != null) {
            Object filtered = getResources.invoke(registry, otherType, RESOURCE_URI);
            assertThat(filtered, Matchers.notNullValue());
            assertThat(castToList(filtered), Matchers.hasSize(0));
        }
    }

    // ----------------------------------------------------------------------
    // helpers
    // ----------------------------------------------------------------------

    private static PackageRegistry createRegistry() {
        PackageRegistry registry = constructWithMocks(IResourceUtilities.class, IContextProvider.class);
        if (registry != null) {
            return registry;
        }
        registry = constructWithMocks(IContextProvider.class, IResourceUtilities.class);
        if (registry != null) {
            return registry;
        }
        try {
            Constructor<?> constructor = PackageRegistry.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return (PackageRegistry) constructor.newInstance();
        } catch (Throwable ignored) {
            // no default constructor available
        }
        return allocateWithoutConstructor();
    }

    private static PackageRegistry constructWithMocks(Class<?> first, Class<?> second) {
        try {
            Constructor<?> constructor = PackageRegistry.class.getConstructor(first, second);
            constructor.setAccessible(true);
            return (PackageRegistry) constructor.newInstance(Mockito.mock(first), Mockito.mock(second));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static PackageRegistry allocateWithoutConstructor() {
        try {
            return Mockito.mock(PackageRegistry.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable ignored) {
            // fall through to objenesis
        }
        try {
            Class<?> objenesis = Class.forName("org.objenesis.ObjenesisStd");
            Object instancer = objenesis.getDeclaredConstructor().newInstance();
            Method newInstance = objenesis.getMethod("newInstance", Class.class);
            return (PackageRegistry) newInstance.invoke(instancer, PackageRegistry.class);
        } catch (Throwable throwable) {
            throw new IllegalStateException("Unable to create a PackageRegistry instance", throwable);
        }
    }

    private static Object newInstance(Class<?> type) {
        try {
            Class<?> objenesis = Class.forName("org.objenesis.ObjenesisStd");
            Object instancer = objenesis.getDeclaredConstructor().newInstance();
            return objenesis.getMethod("newInstance", Class.class).invoke(instancer, type);
        } catch (Throwable ignored) {
            return Mockito.mock(type);
        }
    }

    /**
     * Sets the value of the given field. If the field is final (and therefore not
     * writable through the regular reflection API) the value is written using
     * {@code sun.misc.Unsafe}, which is able to bypass the final restriction.
     */
    private static void setFieldValue(Field field, Object target, Object value) throws Exception {
        field.setAccessible(true);
        try {
            field.set(target, value);
        } catch (IllegalAccessException | IllegalArgumentException e) {
            setFinalFieldValue(field, target, value);
        }
    }

    private static void setFinalFieldValue(Field field, Object target, Object value) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafeField.setAccessible(true);
        Object unsafe = theUnsafeField.get(null);

        boolean isStatic = Modifier.isStatic(field.getModifiers());
        long offset;
        if (isStatic) {
            Method staticFieldOffset = unsafeClass.getMethod("staticFieldOffset", Field.class);
            offset = (Long) staticFieldOffset.invoke(unsafe, field);
            target = null;
        } else {
            Method objectFieldOffset = unsafeClass.getMethod("objectFieldOffset", Field.class);
            offset = (Long) objectFieldOffset.invoke(unsafe, field);
        }

        Method putObject = unsafeClass.getMethod("putObject", Object.class, long.class, Object.class);
        putObject.invoke(unsafe, target, offset, value);
    }

    private static void initialiseLogger(Object target) {
        try {
            Field loggerField = findField(target.getClass(), "logger");
            boolean isStatic = Modifier.isStatic(loggerField.getModifiers());
            Object current = isStatic ? null : loggerField.get(target);
            if (current == null) {
                Class<?> loggerFactory = Class.forName("org.slf4j.LoggerFactory");
                Object logger = loggerFactory.getMethod("getLogger", Class.class)
                        .invoke(null, PackageRegistry.class);
                loggerField.setAccessible(true);
                if (isStatic) {
                    loggerField.set(null, logger);
                } else {
                    loggerField.set(target, logger);
                }
            }
        } catch (Throwable ignored) {
            // nothing that can be replaced - the implementation logs on its own
        }
    }

    private static Class<?> resolveInfoClass(Type genericType) {
        if (genericType instanceof ParameterizedType) {
            Type valueType = ((ParameterizedType) genericType).getActualTypeArguments()[1];
            if (valueType instanceof ParameterizedType) {
                valueType = ((ParameterizedType) valueType).getActualTypeArguments()[0];
            }
            if (valueType instanceof Class) {
                return (Class<?>) valueType;
            }
        }
        for (Class<?> candidate : PackageRegistry.class.getDeclaredClasses()) {
            if (hasField(candidate, "resourceType") && hasField(candidate, "resource")) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to determine the type stored in resourcesByURI");
    }

    private static boolean isGrouped(Type genericType) {
        if (genericType instanceof ParameterizedType) {
            Type valueType = ((ParameterizedType) genericType).getActualTypeArguments()[1];
            return valueType instanceof ParameterizedType;
        }
        return false;
    }

    private static Object createIndex(Class<?> indexType) throws Exception {
        if (Map.class.isAssignableFrom(indexType)) {
            if (!indexType.isInterface()) {
                try {
                    Constructor<?> constructor = indexType.getDeclaredConstructor();
                    constructor.setAccessible(true);
                    return constructor.newInstance();
                } catch (Throwable ignored) {
                    // fall through
                }
            }
            return new HashMap<>();
        }
        Class<?> arrayListMultimap = Class.forName("com.google.common.collect.ArrayListMultimap");
        return arrayListMultimap.getMethod("create").invoke(null);
    }

    @SuppressWarnings("unchecked")
    private static void addToIndex(Object index, URI uri, Object value) throws Exception {
        if (index instanceof Map) {
            ((Map<URI, Object>) index).put(uri, value);
            return;
        }
        Method put = index.getClass().getMethod("put", Object.class, Object.class);
        put.setAccessible(true);
        put.invoke(index, uri, value);
    }

    @SuppressWarnings("unchecked")
    private static List<Object> castToList(Object value) {
        return (List<Object>) value;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next super type
            }
        }
        throw new NoSuchFieldException(name + " not found in " + type.getName());
    }

    private static boolean hasField(Class<?> type, String name) {
        try {
            findField(type, name);
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}
