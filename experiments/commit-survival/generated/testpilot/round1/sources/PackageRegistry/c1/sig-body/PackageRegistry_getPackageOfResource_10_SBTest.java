// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PackageRegistry_getPackageOfResource_10_SBTest {

    @Test
    public void testGetPackageOfResource() throws Exception {
        final URI resourceURI = URI.create("http://example.org/fhir/StructureDefinition/example");

        PackageRegistry registry = createRegistry();
        Object fhirPackage = Mockito.mock(fhirPackageType());

        Field resourcesByURIField = findField(PackageRegistry.class, "resourcesByURI");
        resourcesByURIField.setAccessible(true);

        Object resourcesByURI = resourcesByURIField.get(registry);
        if (!(resourcesByURI instanceof Map)) {
            resourcesByURI = new HashMap<URI, List<Object>>();
            resourcesByURIField.set(registry, resourcesByURI);
        }

        Class<?> entryType = componentType(valueType(resourcesByURIField.getGenericType()));
        assertNotNull("Unable to determine the type of the resources stored in the registry.", entryType);

        List<Object> entries = new ArrayList<>();
        entries.add(createEntry(entryType, fhirPackage));

        Map<Object, Object> resourcesByURIMap = cast(resourcesByURI);
        try {
            resourcesByURIMap.put(resourceURI, entries);
        } catch (UnsupportedOperationException e) {
            resourcesByURIMap = new HashMap<>();
            resourcesByURIMap.put(resourceURI, entries);
            resourcesByURIField.set(registry, resourcesByURIMap);
        }

        Optional<?> result = registry.getPackageOfResource(resourceURI);

        assertTrue("The package owning the requested resource should be returned.", result.isPresent());
        Object actual = result.get();
        assertThat(actual, Matchers.sameInstance(fhirPackage));
    }

    private static PackageRegistry createRegistry() throws Exception {
        for (Constructor<?> constructor : constructorsSortedByArity(PackageRegistry.class)) {
            constructor.setAccessible(true);
            try {
                return (PackageRegistry) constructor.newInstance(resolveArguments(constructor));
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next available constructor
            }
        }
        return Mockito.mock(PackageRegistry.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object createEntry(Class<?> entryType, Object fhirPackage) throws Exception {
        Object entry = newInstance(entryType, fhirPackage);
        try {
            Field field = findField(entryType, "fhirPackage");
            field.setAccessible(true);
            field.set(entry, fhirPackage);
        } catch (NoSuchFieldException ignored) {
            // the constructor is expected to have assigned the package already
        }
        return entry;
    }

    private static Object newInstance(Class<?> type, Object... preferred) throws Exception {
        if (type == null) {
            throw new IllegalArgumentException("The type to instantiate is unknown.");
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        ReflectiveOperationException failure = null;
        for (Constructor<?> constructor : constructorsSortedByArity(type)) {
            constructor.setAccessible(true);
            try {
                return constructor.newInstance(resolveArguments(constructor, preferred));
            } catch (ReflectiveOperationException | RuntimeException e) {
                if (failure == null) {
                    failure = e;
                }
            }
        }
        if (failure == null) {
            throw new InstantiationException("Cannot instantiate " + type.getName() + ".");
        }
        throw failure;
    }

    private static List<Constructor<?>> constructorsSortedByArity(Class<?> type) {
        List<Constructor<?>> result = new ArrayList<>(Arrays.asList(type.getDeclaredConstructors()));
        for (int i = 1; i < result.size(); i++) {
            Constructor<?> candidate = result.get(i);
            int j = i - 1;
            while (j >= 0 && result.get(j).getParameterCount() > candidate.getParameterCount()) {
                result.set(j + 1, result.get(j));
                j--;
            }
            result.set(j + 1, candidate);
        }
        return result;
    }

    private static Object[] resolveArguments(Constructor<?> constructor, Object... preferred) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = resolveArgument(parameterTypes[i], preferred);
        }
        return arguments;
    }

    private static Object resolveArgument(Class<?> parameterType, Object... preferred) {
        for (Object candidate : preferred) {
            if (candidate != null && parameterType.isInstance(candidate)) {
                return candidate;
            }
        }
        if (parameterType.isPrimitive()) {
            return defaultValue(parameterType);
        }
        if (parameterType.isInterface()) {
            return Mockito.mock(parameterType);
        }
        return null;
    }

    private static Object defaultValue(Class<?> type) {
        if (boolean.class.equals(type)) return Boolean.FALSE;
        if (byte.class.equals(type)) return Byte.valueOf((byte) 0);
        if (short.class.equals(type)) return Short.valueOf((short) 0);
        if (char.class.equals(type)) return Character.valueOf('\u0000');
        if (int.class.equals(type)) return Integer.valueOf(0);
        if (long.class.equals(type)) return Long.valueOf(0L);
        if (float.class.equals(type)) return Float.valueOf(0f);
        if (double.class.equals(type)) return Double.valueOf(0d);
        return null;
    }

    private static Class<?> fhirPackageType() throws Exception {
        Method method = PackageRegistry.class.getMethod("getPackageOfResource", URI.class);
        Type returnType = method.getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) returnType).getActualTypeArguments();
            if (arguments.length > 0) {
                Class<?> type = rawType(arguments[0]);
                if (type != null) {
                    return type;
                }
            }
        }
        throw new IllegalStateException("Unable to determine the type of the returned package.");
    }

    private static Type valueType(Type mapType) {
        if (mapType instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) mapType).getActualTypeArguments();
            if (arguments.length > 1) {
                return arguments[1];
            }
        }
        return mapType;
    }

    private static Class<?> componentType(Type type) {
        if (type instanceof ParameterizedType) {
            for (Type argument : ((ParameterizedType) type).getActualTypeArguments()) {
                Class<?> candidate = rawType(argument);
                if (candidate != null) {
                    return candidate;
                }
            }
            return null;
        }
        return rawType(type);
    }

    private static Class<?> rawType(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return rawType(((ParameterizedType) type).getRawType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? rawType(upperBounds[0]) : Object.class;
        }
        if (type instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            return bounds.length > 0 ? rawType(bounds[0]) : Object.class;
        }
        return null;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        throw new NoSuchFieldException(name);
    }

    @SuppressWarnings("unchecked")
    private static Map<Object, Object> cast(Object object) {
        return (Map<Object, Object>) object;
    }
}
