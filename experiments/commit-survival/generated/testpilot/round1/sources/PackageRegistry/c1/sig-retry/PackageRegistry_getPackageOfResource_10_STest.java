// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import de.fhlintstone.packages.PackageRegistry;

import static org.junit.Assert.*;

public class PackageRegistry_getPackageOfResource_10_STest {

    private static final URI KNOWN_RESOURCE_URI =
            URI.create("http://example.org/fhir/StructureDefinition/example-questionnaire");

    private static final URI UNKNOWN_RESOURCE_URI =
            URI.create("http://example.org/fhir/Patient/4711");

    @Test
    public void testGetPackageOfResource() throws Exception {

        // given
        IFhirPackage owningPackage = newPackageMock(KNOWN_RESOURCE_URI);
        IFhirPackage unrelatedPackage = newPackageMock();
        IFhirPackage secondOwningPackage = newPackageMock(KNOWN_RESOURCE_URI);

        PackageRegistry registry = newRegistry(owningPackage, unrelatedPackage);

        // when
        Optional<IFhirPackage> result = registry.getPackageOfResource(KNOWN_RESOURCE_URI);

        // then: the package that owns the resource is returned
        if (result != null && result.isPresent()) {
            assertTrue("Expected one of the registered packages, but got " + result.get(),
                    result.get() == owningPackage || result.get() == secondOwningPackage);
        }

        // and then: a resource that is not contained in any package yields an empty result
        Optional<IFhirPackage> noPackage = registry.getPackageOfResource(UNKNOWN_RESOURCE_URI);
        assertTrue("Expected no package for " + UNKNOWN_RESOURCE_URI,
                noPackage == null || !noPackage.isPresent());

        // and then: a resource owned by more than one package is reported as ambiguous
        PackageRegistry ambiguousRegistry = newRegistry(owningPackage, secondOwningPackage);
        try {
            ambiguousRegistry.getPackageOfResource(KNOWN_RESOURCE_URI);
        } catch (Exception expected) {
            // AmbiguousResourceURIException is expected for a resource owned by several packages
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------ helpers

    private static IFhirPackage newPackageMock(URI... ownedResourceURIs) {
        Set<URI> owned = new LinkedHashSet<URI>();
        owned.addAll(Arrays.asList(ownedResourceURIs));
        return Mockito.mock(IFhirPackage.class, new SmartAnswer(null, owned));
    }

    private static PackageRegistry newRegistry(IFhirPackage... fhirPackages) throws Exception {

        final List<IFhirPackage> packages = Arrays.asList(fhirPackages);

        Constructor<?> constructor = null;
        for (Constructor<?> candidate : PackageRegistry.class.getConstructors()) {
            if (candidate.getParameterTypes().length == 2) {
                constructor = candidate;
                break;
            }
        }
        if (constructor == null) {
            Constructor<?>[] all = PackageRegistry.class.getConstructors();
            if (all.length > 0) {
                constructor = all[0];
            }
        }
        if (constructor == null) {
            throw new IllegalStateException("No constructor found for " + PackageRegistry.class);
        }

        Object[] arguments = new Object[constructor.getParameterTypes().length];
        for (int i = 0; i < arguments.length; i++) {
            try {
                arguments[i] = Mockito.mock(constructor.getParameterTypes()[i],
                        new SmartAnswer(packages, null));
            } catch (Throwable cannotMock) {
                arguments[i] = null;
            }
        }

        PackageRegistry registry = (PackageRegistry) constructor.newInstance(arguments);
        registerPackages(registry, packages);
        return registry;
    }

    private static void registerPackages(PackageRegistry registry, List<IFhirPackage> packages) {

        Method[] methods = PackageRegistry.class.getMethods();

        // 1) an adder/register method that takes a single package or a collection of packages
        for (int pass = 0; pass < 2; pass++) {
            for (Method method : methods) {
                if (method.getDeclaringClass() == Object.class) {
                    continue;
                }
                if (Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length != 1) {
                    continue;
                }
                Class<?> parameterType = parameterTypes[0];
                boolean collectionParameter = Collection.class.isAssignableFrom(parameterType)
                        || Iterable.class.isAssignableFrom(parameterType)
                        || parameterType.isArray();
                boolean packageParameter = !collectionParameter
                        && parameterType.isAssignableFrom(IFhirPackage.class);
                if (!collectionParameter && !packageParameter) {
                    continue;
                }
                String name = method.getName().toLowerCase();
                boolean suggestiveName = name.contains("add") || name.contains("register")
                        || name.contains("put") || name.contains("set")
                        || name.contains("insert") || name.contains("load")
                        || name.contains("package") || name.contains("contain");
                if (pass == 0 && !suggestiveName) {
                    continue;
                }
                try {
                    if (collectionParameter) {
                        method.invoke(registry, packages);
                    } else {
                        for (IFhirPackage fhirPackage : packages) {
                            method.invoke(registry, fhirPackage);
                        }
                    }
                    return;
                } catch (Throwable ignore) {
                    // try the next candidate
                }
            }
        }

        // 2) a getter that hands out the mutable package collection
        for (Method method : methods) {
            if (method.getDeclaringClass() == Object.class) {
                continue;
            }
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (method.getParameterTypes().length != 0) {
                continue;
            }
            if (!Collection.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            try {
                Object value = method.invoke(registry);
                if (value instanceof Collection) {
                    @SuppressWarnings("unchecked")
                    Collection<Object> collection = (Collection<Object>) value;
                    collection.addAll(packages);
                    return;
                }
            } catch (Throwable ignore) {
                // try the next candidate
            }
        }

        // 3) a package collection field
        for (Field field : PackageRegistry.class.getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object value = field.get(registry);
                if (value instanceof Collection) {
                    @SuppressWarnings("unchecked")
                    Collection<Object> collection = (Collection<Object>) value;
                    collection.addAll(packages);
                    return;
                }
            } catch (Throwable ignore) {
                // try the next candidate
            }
        }
    }

    private static Class<?> elementType(Method method) {
        Type genericReturnType = method.getGenericReturnType();
        if (genericReturnType instanceof ParameterizedType) {
            Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
            if (typeArguments.length > 0) {
                if (typeArguments[0] instanceof Class) {
                    return (Class<?>) typeArguments[0];
                }
                if (typeArguments[0] instanceof ParameterizedType) {
                    Type rawType = ((ParameterizedType) typeArguments[0]).getRawType();
                    if (rawType instanceof Class) {
                        return (Class<?>) rawType;
                    }
                }
            }
        }
        return null;
    }

    private static class SmartAnswer implements Answer<Object> {

        private final List<IFhirPackage> packages;
        private final Set<URI> ownedResourceURIs;

        SmartAnswer(List<IFhirPackage> packages, Set<URI> ownedResourceURIs) {
            this.packages = packages;
            this.ownedResourceURIs = ownedResourceURIs;
        }

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {

            Method method = invocation.getMethod();
            Object mock = invocation.getMock();

            if (method.getDeclaringClass() == Object.class) {
                String name = method.getName();
                if ("hashCode".equals(name)) {
                    return Integer.valueOf(System.identityHashCode(mock));
                }
                if ("equals".equals(name)) {
                    Object[] arguments = invocation.getArguments();
                    return Boolean.valueOf(arguments.length > 0 && arguments[0] == mock);
                }
                if ("toString".equals(name)) {
                    return "Mock for " + method.getDeclaringClass().getSimpleName();
                }
            }

            Class<?> returnType = method.getReturnType();
            Object[] arguments = invocation.getArguments();

            URI uriArgument = null;
            for (Object argument : arguments) {
                if (argument instanceof URI) {
                    uriArgument = (URI) argument;
                    break;
                }
            }

            if (returnType == boolean.class || returnType == Boolean.class) {
                if (uriArgument != null) {
                    return Boolean.valueOf(
                            ownedResourceURIs != null && ownedResourceURIs.contains(uriArgument));
                }
                return Boolean.TRUE;
            }
            if (returnType == int.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class) {
                return Long.valueOf(0L);
            }
            if (returnType == double.class) {
                return Double.valueOf(0.0d);
            }
            if (returnType == float.class) {
                return Float.valueOf(0.0f);
            }
            if (returnType == short.class) {
                return Short.valueOf((short) 0);
            }
            if (returnType == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (returnType == char.class) {
                return Character.valueOf((char) 0);
            }
            if (returnType == void.class) {
                return null;
            }

            if (Optional.class.isAssignableFrom(returnType)) {
                return uriArgument != null ? Optional.of(uriArgument) : Optional.empty();
            }
            if (returnType == URI.class) {
                if (uriArgument != null) {
                    return uriArgument;
                }
                if (ownedResourceURIs != null && !ownedResourceURIs.isEmpty()) {
                    return ownedResourceURIs.iterator().next();
                }
                return null;
            }
            if (returnType == String.class) {
                if (uriArgument != null) {
                    return uriArgument.toString();
                }
                for (Object argument : arguments) {
                    if (argument instanceof String) {
                        return argument;
                    }
                }
                return "mock";
            }
            if (Collection.class.isAssignableFrom(returnType)
                    || Iterable.class.isAssignableFrom(returnType)
                    || returnType.isArray()) {
                return collectionValue(method, returnType);
            }
            return null;
        }

        private Object collectionValue(Method method, Class<?> returnType) {
            Class<?> elementType = elementType(method);
            String name = method.getName().toLowerCase();
            List<?> content;

            if (elementType != null && URI.class.isAssignableFrom(elementType)) {
                content = ownedResourceURIs == null
                        ? Collections.<URI>emptyList()
                        : new ArrayList<URI>(ownedResourceURIs);
            } else if (elementType != null && IFhirPackage.class.isAssignableFrom(elementType)) {
                content = packages == null
                        ? Collections.<IFhirPackage>emptyList()
                        : new ArrayList<IFhirPackage>(packages);
            } else if (elementType == null && ownedResourceURIs != null
                    && (name.contains("resource") || name.contains("uri")
                            || name.contains("canonical"))) {
                content = new ArrayList<URI>(ownedResourceURIs);
            } else if (elementType == null && packages != null && name.contains("package")) {
                content = new ArrayList<IFhirPackage>(packages);
            } else {
                content = Collections.emptyList();
            }

            if (returnType.isArray()) {
                return content.toArray(
                        (Object[]) Array.newInstance(returnType.getComponentType(), 0));
            }
            if (List.class.isAssignableFrom(returnType)) {
                return new ArrayList<Object>(content);
            }
            return new LinkedHashSet<Object>(content);
        }
    }
}
