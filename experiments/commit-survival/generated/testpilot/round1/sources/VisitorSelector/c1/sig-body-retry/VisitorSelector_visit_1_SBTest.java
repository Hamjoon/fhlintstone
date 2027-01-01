// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import de.fhlintstone.fhir.dependencies.IDependencyCollector;

public class VisitorSelector_visit_1_SBTest {

    /** Pure plumbing of {@code Object}; never part of an assertion. */
    private static final Set<String> IGNORED_METHODS =
            new HashSet<>(Arrays.asList("equals", "hashCode", "toString"));

    @Test
    public void testVisit() throws Exception {
        // The dependency collector has to be passed through unchanged.
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // The selector resolves its visitor lazily through the injected provider.
        // The provider is created dynamically, because only the visitor it hands
        // out is relevant here - not the exact shape of the provider contract.
        Constructor<?> constructor = selectConstructor(VisitorSelector.class);
        constructor.setAccessible(true);

        Stub provider = new Stub();
        Object[] arguments = new Object[constructor.getParameterCount()];
        for (int i = 0; i < arguments.length; i++) {
            arguments[i] = stubOf(constructor.getParameterTypes()[i], provider);
        }

        VisitorSelector visitorSelector =
                (VisitorSelector) constructor.newInstance(arguments);

        // The resource is merely logged and forwarded, so a placeholder is enough here.
        visitorSelector.visit(null, collector);

        // Exactly one visitor must be resolved and both arguments must be handed over verbatim.
        assertEquals("exactly one visitor may be visited", 1, provider.countCalls("visit"));
        assertTrue("resource and collector must be forwarded verbatim",
                provider.hasCall("visit", null, collector));
    }

    // ---------------------------------------------------------------- helpers

    private static Constructor<?> selectConstructor(Class<?> type) {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        assertFalse(type.getName() + " must expose at least one constructor",
                constructors.length > 0);
        for (Constructor<?> candidate : constructors) {
            Class<?>[] parameters = candidate.getParameterTypes();
            boolean stubbable = parameters.length > 0;
            for (Class<?> parameter : parameters) {
                if (!parameter.isInterface()) {
                    stubbable = false;
                    break;
                }
            }
            if (stubbable) {
                return candidate;
            }
        }
        return constructors[0];
    }

    private static Object stubOf(Class<?> type, InvocationHandler handler) {
        if (type.isInterface()) {
            return proxyFor(type, handler);
        }
        if (type == Object.class) {
            return new Object();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }

    private static Object proxyFor(Class<?> type, InvocationHandler handler) {
        ClassLoader loader = type.getClassLoader();
        if (loader == null) {
            loader = VisitorSelector_visit_1_SBTest.class.getClassLoader();
        }
        return Proxy.newProxyInstance(loader, new Class<?>[]{type}, handler);
    }

    /** Resolves the type a method really returns, looking through generics. */
    private static Class<?> erase(Type type) {
        Type current = type;
        for (int i = 0; i < 16 && current != null; i++) {
            if (current instanceof Class) {
                return (Class<?>) current;
            }
            if (current instanceof ParameterizedType) {
                current = ((ParameterizedType) current).getRawType();
            } else if (current instanceof WildcardType) {
                Type[] upper = ((WildcardType) current).getUpperBounds();
                current = upper.length > 0 ? upper[0] : Object.class;
            } else if (current instanceof TypeVariable) {
                Type[] bounds = ((TypeVariable<?>) current).getBounds();
                current = bounds.length > 0 ? bounds[0] : Object.class;
            } else {
                return Object.class;
            }
        }
        return Object.class;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }

    /**
     * Records every interaction and answers interface-typed results with further
     * recording stubs, so the collaborator chain can be inspected afterwards.
     */
    private static final class Stub implements InvocationHandler {

        private final List<Object[]> calls = new ArrayList<>();
        private final List<Stub> children = new ArrayList<>();

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if (!IGNORED_METHODS.contains(name)) {
                calls.add(new Object[]{name, args == null ? new Object[0] : args.clone()});
            }

            Class<?> returned = erase(method.getGenericReturnType());
            if (returned != null && returned.isInterface() && returned != Object.class) {
                Stub child = new Stub();
                children.add(child);
                return proxyFor(returned, child);
            }
            if (returned != null && !returned.isPrimitive()
                    && Modifier.isPublic(returned.getModifiers())
                    && !Modifier.isAbstract(returned.getModifiers())) {
                try {
                    return returned.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException ignored) {
                    // fall through to the default value below
                }
            }
            return defaultValue(method.getReturnType());
        }

        int countCalls(String name) {
            int count = 0;
            for (Object[] call : calls) {
                if (call[0].equals(name)) {
                    count++;
                }
            }
            for (Stub child : children) {
                count += child.countCalls(name);
            }
            return count;
        }

        boolean hasCall(String name, Object... expectedArguments) {
            for (Object[] call : calls) {
                if (call[0].equals(name)
                        && sameArguments((Object[]) call[1], expectedArguments)) {
                    return true;
                }
            }
            for (Stub child : children) {
                if (child.hasCall(name, expectedArguments)) {
                    return true;
                }
            }
            return false;
        }

        private static boolean sameArguments(Object[] actual, Object[] expected) {
            if (actual.length != expected.length) {
                return false;
            }
            for (int i = 0; i < actual.length; i++) {
                Object left = actual[i];
                Object right = expected[i];
                if (left == right) {
                    continue;
                }
                if (left == null || !left.equals(right)) {
                    return false;
                }
            }
            return true;
        }
    }
}
