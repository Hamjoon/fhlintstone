// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;
import org.mockito.Mockito;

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
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Tests {@code PackageRegistry#getUniqueResource(FhirResourceType, URI)}.
 *
 * <p>The registry state ({@code resourcesByURI}) and the registry instance are prepared
 * reflectively, so that the behaviour of the real implementation can be verified for all
 * three branches: no matching resource, exactly one matching resource and more than one
 * matching resource.</p>
 */
public class PackageRegistry_getUniqueResource_8_SBTest {

    private static final URI MATCH_URI = URI.create("http://example.org/fhir/Patient/match");
    private static final URI FILTER_URI = URI.create("http://example.org/fhir/Patient/filter");
    private static final URI EMPTY_URI = URI.create("http://example.org/fhir/Patient/empty");
    private static final URI DUPLICATE_URI = URI.create("http://example.org/fhir/Patient/duplicate");

    @Test
    public void testGetUniqueResource() throws Throwable {
        PackageRegistry registry = newRegistry();
        Method getUniqueResource = findMethod("getUniqueResource");

        Class<?> resourceTypeClass = getUniqueResource.getParameterTypes()[0];
        Object patientType = enumConstant(resourceTypeClass, "Patient");
        Object otherType = otherEnumConstant(resourceTypeClass, patientType);

        Class<?> infoClass = resourceInfoClass();
        assertNotNull("Could not determine the type stored in resourcesByURI.", infoClass);

        Class<?> resourceClass = fieldType(infoClass, "resource");
        Object patientResource = newSample(resourceClass);
        Object otherResource = newSample(resourceClass);
        assertNotNull("Could not create a sample resource.", patientResource);

        Object patientEntry = newEntry(infoClass, patientType, patientResource);
        Object duplicateEntry = newEntry(infoClass, patientType, otherResource);
        Object otherEntry = otherType == null ? null : newEntry(infoClass, otherType, otherResource);

        Object storedPatientResource = storedValue(patientEntry, "resource", patientResource);
        Object storedOtherResource = otherEntry == null ? otherResource : storedValue(otherEntry, "resource", otherResource);

        Map<URI, List<Object>> resourcesByUri = new LinkedHashMap<>();
        resourcesByUri.put(MATCH_URI, List.of(patientEntry));
        resourcesByUri.put(DUPLICATE_URI, List.of(patientEntry, duplicateEntry));
        List<Object> unmatched = new ArrayList<>();
        if (otherEntry != null) {
            resourcesByUri.put(FILTER_URI, List.of(otherEntry, patientEntry));
            unmatched.add(otherEntry);
        }
        resourcesByUri.put(EMPTY_URI, unmatched);
        injectResourcesByUri(registry, resourcesByUri);

        // exactly one resource of the requested type is registered for the URI
        Optional<?> match = castToOptional(getUniqueResource.invoke(registry, patientType, MATCH_URI));
        assertTrue("Expected the registered resource to be returned.", match.isPresent());
        assertSame(storedPatientResource, match.get());

        // only the resources of the requested type are taken into account
        if (otherEntry != null) {
            Optional<?> filtered = castToOptional(getUniqueResource.invoke(registry, otherType, FILTER_URI));
            assertTrue("Expected the resource of the requested type to be returned.", filtered.isPresent());
            assertSame(storedOtherResource, filtered.get());
        }

        // no resource of the requested type is registered for the URI
        Optional<?> empty = castToOptional(getUniqueResource.invoke(registry, patientType, EMPTY_URI));
        assertEquals(Optional.empty(), empty);

        // more than one resource of the requested type is registered for the URI
        try {
            getUniqueResource.invoke(registry, patientType, DUPLICATE_URI);
            fail("Expected an AmbiguousResourceURIException for an ambiguous resource URI.");
        } catch (InvocationTargetException expected) {
            Throwable cause = expected.getCause();
            assertNotNull("Expected the registry to report the ambiguity.", cause);
            assertEquals("AmbiguousResourceURIException", cause.getClass().getSimpleName());
        }
    }

    // ------------------------------------------------------------------ fixtures

    private static PackageRegistry newRegistry() {
        Constructor<?>[] constructors = PackageRegistry.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount()));
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = newSample(parameterTypes[i]);
                if (arguments[i] == null) {
                    resolvable = false;
                    break;
                }
            }
            if (!resolvable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                PackageRegistry registry = (PackageRegistry) constructor.newInstance(arguments);
                initialize(registry);
                return registry;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next constructor
            }
        }
        try {
            PackageRegistry registry = Mockito.mock(PackageRegistry.class, Mockito.CALLS_REAL_METHODS);
            initialize(registry);
            return registry;
        } catch (Throwable ignored) {
            // fall back to allocating the instance without a constructor
        }
        try {
            PackageRegistry registry = allocateInstance(PackageRegistry.class);
            initialize(registry);
            return registry;
        } catch (Throwable throwable) {
            throw new AssertionError("Could not create a PackageRegistry instance for this test.", throwable);
        }
    }

    private static void initialize(Object registry) {
        for (Class<?> type = registry.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.getName().toLowerCase().contains("logger")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(registry) == null) {
                        Object logger = newSample(field.getType());
                        if (logger != null) {
                            field.set(registry, logger);
                        }
                    }
                } catch (Throwable ignored) {
                    // the registry works without a logger for this test
                }
            }
        }
    }

    /**
     * Injects the fixture data into {@code resourcesByURI}. The field is declared as a
     * (Guava) {@code Multimap}, therefore a matching multimap implementation is created
     * reflectively instead of assigning a plain {@link LinkedHashMap}.
     */
    private static void injectResourcesByUri(PackageRegistry registry, Map<URI, List<Object>> resourcesByUri) throws Exception {
        Field field = requiredField("resourcesByURI");
        Object value = newMultimap(field.getType(), resourcesByUri);
        if (value == null) {
            // last resort: assign the plain map if the field is not a multimap
            value = resourcesByUri;
        }
        field.set(registry, value);
    }

    private static Object newMultimap(Class<?> fieldType, Map<URI, List<Object>> data) {
        String[] implementations = {
                "com.google.common.collect.ArrayListMultimap",
                "com.google.common.collect.HashMultimap",
                "com.google.common.collect.LinkedHashMultimap",
                "com.google.common.collect.TreeMultimap"
        };
        for (String implementation : implementations) {
            try {
                Class<?> type = Class.forName(implementation);
                if (!fieldType.isAssignableFrom(type)) {
                    continue;
                }
                Method create = type.getMethod("create");
                Object multimap = create.invoke(null);
                Method put = type.getMethod("put", Object.class, Object.class);
                for (Map.Entry<URI, List<Object>> entry : data.entrySet()) {
                    for (Object value : entry.getValue()) {
                        put.invoke(multimap, entry.getKey(), value);
                    }
                }
                return multimap;
            } catch (Throwable ignored) {
                // try the next implementation
            }
        }
        return null;
    }

    private static Object newEntry(Class<?> infoClass, Object resourceType, Object resource) throws Exception {
        Object entry = instantiate(infoClass, resourceType, resource);
        setValue(entry, "resourceType", resourceType);
        setValue(entry, "resource", resource);
        return entry;
    }

    private static Object instantiate(Class<?> type, Object... preferred) throws Exception {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount()));
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                Object argument = null;
                for (Object candidate : preferred) {
                    if (candidate != null && parameterTypes[i].isInstance(candidate)) {
                        argument = candidate;
                        break;
                    }
                }
                if (argument == null) {
                    argument = newSample(parameterTypes[i]);
                }
                if (argument == null) {
                    resolvable = false;
                    break;
                }
                arguments[i] = argument;
            }
            if (!resolvable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next constructor
            }
        }
        throw new AssertionError("Could not create an instance of " + type.getName() + ".");
    }

    private static Object newSample(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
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
            return 0F;
        }
        if (type == double.class) {
            return 0D;
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type.isInterface()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable throwable) {
                return null;
            }
        }
        if (!Modifier.isAbstract(type.getModifiers())) {
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // fall through to the mock below
            }
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable throwable) {
            return null;
        }
    }

    // ------------------------------------------------------------- introspection

    private static Class<?> resourceInfoClass() {
        Field field = requiredField("resourcesByURI");
        Type genericType = field.getGenericType();
        if (genericType instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) genericType).getActualTypeArguments();
            if (arguments.length == 2) {
                Type valueType = arguments[1];
                if (valueType instanceof ParameterizedType) {
                    Type[] valueArguments = ((ParameterizedType) valueType).getActualTypeArguments();
                    if (valueArguments.length > 0 && valueArguments[0] instanceof Class) {
                        return (Class<?>) valueArguments[0];
                    }
                } else if (valueType instanceof Class) {
                    Class<?> candidate = (Class<?>) valueType;
                    if (candidate.isArray()) {
                        return candidate.getComponentType();
                    }
                    if (!Collection.class.isAssignableFrom(candidate)) {
                        return candidate;
                    }
                }
            }
        }
        for (Class<?> nested : PackageRegistry.class.getDeclaredClasses()) {
            if (findField(nested, "resourceType") != null && findField(nested, "resource") != null) {
                return nested;
            }
        }
        return null;
    }

    private static Method findMethod(String name) {
        Method method = searchMethod(PackageRegistry.class, name);
        if (method == null) {
            throw new AssertionError("PackageRegistry does not declare " + name + "(FhirResourceType, URI).");
        }
        return method;
    }

    private static Method searchMethod(Class<?> type, String name) {
        if (type == null) {
            return null;
        }
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterCount() == 2
                    && URI.class.equals(method.getParameterTypes()[1])) {
                method.setAccessible(true);
                return method;
            }
        }
        for (Class<?> implemented : type.getInterfaces()) {
            Method method = searchMethod(implemented, name);
            if (method != null) {
                return method;
            }
        }
        return searchMethod(type.getSuperclass(), name);
    }

    private static Field requiredField(String name) {
        Field field = findField(PackageRegistry.class, name);
        if (field == null) {
            throw new AssertionError("PackageRegistry does not declare a field named '" + name + "'.");
        }
        return field;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        return null;
    }

    private static Class<?> fieldType(Class<?> type, String name) {
        Field field = findField(type, name);
        return field == null ? Object.class : field.getType();
    }

    private static Object storedValue(Object entry, String name, Object fallback) {
        try {
            Field field = findField(entry.getClass(), name);
            if (field != null) {
                Object value = field.get(entry);
                if (value != null) {
                    return value;
                }
            }
        } catch (Throwable ignored) {
            // use the fallback below
        }
        return fallback;
    }

    private static void setValue(Object target, String name, Object value) {
        try {
            Field field = findField(target.getClass(), name);
            if (field != null) {
                field.set(target, value);
            }
        } catch (Throwable ignored) {
            // the constructor of the type has already initialized the field
        }
    }

    private static Object enumConstant(Class<?> type, String name) {
        Object[] constants = type.getEnumConstants();
        assertNotNull(type.getName() + " must be an enum.", constants);
        assertTrue(type.getName() + " must declare at least one constant.", constants.length > 0);
        for (Object constant : constants) {
            if (((Enum<?>) constant).name().equalsIgnoreCase(name)) {
                return constant;
            }
        }
        return constants[0];
    }

    private static Object otherEnumConstant(Class<?> type, Object excluded) {
        for (Object constant : type.getEnumConstants()) {
            if (constant != excluded) {
                return constant;
            }
        }
        return null;
    }

    private static Optional<?> castToOptional(Object value) {
        assertTrue("Expected an Optional to be returned, but got: " + value, value instanceof Optional);
        return (Optional<?>) value;
    }

    @SuppressWarnings("unchecked")
    private static <T> T allocateInstance(Class<T> type) throws Exception {
        Field unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Object unsafe = unsafeField.get(null);
        Method allocateInstance = unsafe.getClass().getMethod("allocateInstance", Class.class);
        return (T) allocateInstance.invoke(unsafe, type);
    }
}
