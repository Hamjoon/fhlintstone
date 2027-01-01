// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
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
        resourcesByURIField.set(registry, resourcesByURI);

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

    private static Object newInfo(Class<?> infoClass, Object resourceType, Object resource) throws Exception {
        for (Constructor<?> constructor : infoClass.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(resourceType)) {
                    arguments[i] = resourceType;
                } else if (parameterTypes[i].isInstance(resource)) {
                    arguments[i] = resource;
                } else if (parameterTypes[i].isEnum()) {
                    Object[] constants = parameterTypes[i].getEnumConstants();
                    arguments[i] = constants != null && constants.length > 0 ? constants[0] : null;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = null;
                } else {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                return constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next constructor
            }
        }
        Object info = Mockito.mock(infoClass);
        setFieldValue(infoClass, info, "resourceType", resourceType);
        setFieldValue(infoClass, info, "resource", resource);
        return info;
    }

    private static void setFieldValue(Class<?> owner, Object target, String name, Object value) throws Exception {
        Field field = findField(owner, name);
        field.setAccessible(true);
        field.set(target, value);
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
