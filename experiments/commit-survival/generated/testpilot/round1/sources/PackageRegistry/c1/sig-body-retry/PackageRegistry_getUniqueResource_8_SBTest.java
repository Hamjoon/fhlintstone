// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Tests PackageRegistry#getUniqueResource(FhirResourceType, URI).
 *
 * The registry keeps its resources in the private field {@code resourcesByURI}, therefore the
 * fixtures for the three relevant branches of the implementation (no candidate, exactly one
 * candidate, several candidates) are prepared reflectively and the behaviour of the public
 * lookup method is verified afterwards.
 */
public class PackageRegistry_getUniqueResource_8_SBTest {

    private static final URI UNIQUE_URI = URI.create("http://example.org/fhir/Patient/unique");
    private static final URI AMBIGUOUS_URI = URI.create("http://example.org/fhir/Patient/ambiguous");
    private static final URI OTHER_TYPE_URI = URI.create("http://example.org/fhir/Observation/foreign");

    private static Object unsafeInstance;
    private static boolean unsafeResolved;

    @Test
    public void testGetUniqueResource() throws Exception {
        PackageRegistry registry = newRegistry();

        Field resourcesByURIField = findField(PackageRegistry.class, "resourcesByURI");
        resourcesByURIField.setAccessible(true);

        Class<?> infoClass = infoClassOf(resourcesByURIField);
        Class<?> resourceTypeClass = findField(infoClass, "resourceType").getType();
        Class<?> resourceClass = findField(infoClass, "resource").getType();

        Object[] resourceTypes = enumConstants(resourceTypeClass);
        Object wantedType = resourceTypes[0];
        Object foreignType = resourceTypes[1];

        Object wantedResource = newResource(resourceClass);
        Object additionalResource = newResource(resourceClass);

        Map<URI, List<Object>> resourcesByURI = new HashMap<>();
        resourcesByURI.put(UNIQUE_URI, List.of(newInfo(infoClass, wantedType, wantedResource)));
        resourcesByURI.put(AMBIGUOUS_URI, List.of(
                newInfo(infoClass, wantedType, wantedResource),
                newInfo(infoClass, wantedType, additionalResource)));
        resourcesByURI.put(OTHER_TYPE_URI, List.of(newInfo(infoClass, foreignType, wantedResource)));

        // the backing map may be declared final as well - write it in a way that always works
        writeField(resourcesByURIField, registry, resourcesByURI);

        Method getUniqueResource = findMethod(PackageRegistry.class, "getUniqueResource");
        getUniqueResource.setAccessible(true);

        // exactly one resource of the requested type is registered under that URI
        Optional<?> uniqueResult = (Optional<?>) getUniqueResource.invoke(registry, wantedType, UNIQUE_URI);
        assertTrue("the uniquely registered resource is expected", uniqueResult.isPresent());
        assertSame(wantedResource, uniqueResult.get());

        // the URI is known, but none of the registered resources has the requested type
        Optional<?> noMatchResult = (Optional<?>) getUniqueResource.invoke(registry, wantedType, OTHER_TYPE_URI);
        assertEquals(Optional.empty(), noMatchResult);

        // more than one resource of the requested type is registered under that URI
        try {
            getUniqueResource.invoke(registry, wantedType, AMBIGUOUS_URI);
            fail("an AmbiguousResourceURIException is expected for duplicated resource URIs");
        } catch (InvocationTargetException e) {
            assertThat(e.getCause().getClass().getSimpleName(), Matchers.equalTo("AmbiguousResourceURIException"));
        }
    }

    private static PackageRegistry newRegistry() throws Exception {
        Constructor<?>[] constructors = PackageRegistry.class.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() == 0) {
                constructor.setAccessible(true);
                return (PackageRegistry) constructor.newInstance();
            }
        }
        Exception lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = dummyArgument(parameterTypes[i]);
            }
            try {
                return (PackageRegistry) constructor.newInstance(arguments);
            } catch (Exception e) {
                lastFailure = e;
            }
        }
        throw new AssertionError("Unable to instantiate " + PackageRegistry.class.getName(), lastFailure);
    }

    private static Object dummyArgument(Class<?> type) {
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        if (type == boolean.class) return Boolean.FALSE;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == char.class) return (char) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        return null;
    }

    private static Class<?> infoClassOf(Field mapField) {
        Type valueType = mapField.getGenericType();
        if (valueType instanceof ParameterizedType) {
            Type elementType = ((ParameterizedType) valueType).getActualTypeArguments()[1];
            if (elementType instanceof ParameterizedType) {
                elementType = ((ParameterizedType) elementType).getActualTypeArguments()[0];
            }
            if (elementType instanceof Class) {
                return (Class<?>) elementType;
            }
        }
        throw new AssertionError("Unable to determine the element type of " + mapField);
    }

    private static Object[] enumConstants(Class<?> type) {
        Object[] constants = type.getEnumConstants();
        if (constants == null || constants.length < 2) {
            throw new AssertionError("At least two constants of " + type.getName() + " are required");
        }
        return constants;
    }

    private static Object newResource(Class<?> resourceClass) {
        if (!Modifier.isFinal(resourceClass.getModifiers())) {
            try {
                return Mockito.mock(resourceClass);
            } catch (RuntimeException | Error ignored) {
                // fall back to the no-args constructor below
            }
        }
        try {
            Constructor<?> constructor = resourceClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception e) {
            throw new AssertionError("Unable to create an instance of " + resourceClass.getName(), e);
        }
    }

    /**
     * Creates an information object holding the given resource type and resource. Every declared
     * constructor is tried (best fitting one first) and, if none of them can be used, the object is
     * created without running any constructor and populated field by field.
     */
    private static Object newInfo(Class<?> infoClass, Object resourceType, Object resource) throws Exception {
        Constructor<?>[] constructors = infoClass.getDeclaredConstructors();
        Arrays.sort(constructors, (first, second) -> {
            int difference = Integer.compare(score(second, resourceType, resource), score(first, resourceType, resource));
            if (difference != 0) {
                return difference;
            }
            return Integer.compare(first.getParameterCount(), second.getParameterCount());
        });

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Object[] arguments = argumentsFor(constructor.getParameterTypes(), resourceType, resource);
            try {
                Object info = constructor.newInstance(arguments);
                if (holdsExpectedValues(info, infoClass, resourceType, resource)) {
                    return info;
                }
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }

        return newInfoWithoutConstructor(infoClass, resourceType, resource);
    }

    private static int score(Constructor<?> constructor, Object resourceType, Object resource) {
        int score = 0;
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isInstance(resourceType) || parameterType.isInstance(resource)) {
                score++;
            }
        }
        return score;
    }

    private static Object[] argumentsFor(Class<?>[] parameterTypes, Object resourceType, Object resource) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i], resourceType, resource);
        }
        return arguments;
    }

    private static Object argumentFor(Class<?> type, Object resourceType, Object resource) {
        if (type.isInstance(resourceType)) {
            return resourceType;
        }
        if (type.isInstance(resource)) {
            return resource;
        }
        if (type == String.class) {
            return "";
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (type == boolean.class || type == Boolean.class) return Boolean.FALSE;
        if (type == byte.class || type == Byte.class) return (byte) 0;
        if (type == short.class || type == Short.class) return (short) 0;
        if (type == char.class || type == Character.class) return (char) 0;
        if (type == int.class || type == Integer.class) return 0;
        if (type == long.class || type == Long.class) return 0L;
        if (type == float.class || type == Float.class) return 0f;
        if (type == double.class || type == Double.class) return 0d;
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<>();
        }
        if (type.isInterface()) {
            return null;
        }
        if (!type.isPrimitive()) {
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static boolean holdsExpectedValues(Object info, Class<?> infoClass, Object resourceType, Object resource) {
        try {
            Field resourceTypeField = findField(infoClass, "resourceType");
            resourceTypeField.setAccessible(true);
            if (!resourceTypeField.get(info).equals(resourceType)) {
                return false;
            }
            Field resourceField = findField(infoClass, "resource");
            resourceField.setAccessible(true);
            return resourceField.get(info) == resource;
        } catch (Throwable ignored) {
            // the values cannot be inspected - trust the constructor
            return true;
        }
    }

    private static Object newInfoWithoutConstructor(Class<?> infoClass, Object resourceType, Object resource) throws Exception {
        Object info = allocateInstance(infoClass);
        if (info == null) {
            info = Mockito.mock(infoClass);
        }
        setFieldValue(infoClass, info, "resourceType", resourceType);
        setFieldValue(infoClass, info, "resource", resource);
        return info;
    }

    private static Object allocateInstance(Class<?> type) {
        Object unsafe = unsafe();
        if (unsafe == null) {
            return null;
        }
        try {
            Method method = unsafe.getClass().getMethod("allocateInstance", Class.class);
            return method.invoke(unsafe, type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object unsafe() {
        if (!unsafeResolved) {
            unsafeResolved = true;
            try {
                Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
                theUnsafe.setAccessible(true);
                unsafeInstance = theUnsafe.get(null);
            } catch (Throwable ignored) {
                unsafeInstance = null;
            }
        }
        return unsafeInstance;
    }

    private static void setFieldValue(Class<?> owner, Object target, String name, Object value) throws Exception {
        Field field = findField(owner, name);
        field.setAccessible(true);
        writeField(field, target, value);
    }

    /**
     * Writes a value to a field even if the field is declared {@code final}. Plain reflective access
     * is preferred, the unsafe based write is only used as a fallback.
     */
    private static void writeField(Field field, Object target, Object value) throws Exception {
        try {
            field.set(target, value);
        } catch (IllegalAccessException | UnsupportedOperationException e) {
            writeViaUnsafe(field, target, value, e);
        }
    }

    private static void writeViaUnsafe(Field field, Object target, Object value, Exception cause) throws Exception {
        Object unsafe = unsafe();
        if (unsafe == null) {
            throw new AssertionError("Unable to set the field " + field, cause);
        }
        try {
            Method offsetMethod = unsafe.getClass().getMethod("objectFieldOffset", Field.class);
            long offset = (Long) offsetMethod.invoke(unsafe, field);
            Method putObject = unsafe.getClass().getMethod("putObject", Object.class, Long.TYPE, Object.class);
            putObject.invoke(unsafe, target, offset, value);
        } catch (Exception e) {
            throw new AssertionError("Unable to set the field " + field, cause);
        }
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next super class
            }
        }
        throw new AssertionError("Field '" + name + "' not found on " + type.getName());
    }

    private static Method findMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 2) {
                return method;
            }
        }
        throw new AssertionError("Method " + name + " not found on " + type.getName());
    }
}
