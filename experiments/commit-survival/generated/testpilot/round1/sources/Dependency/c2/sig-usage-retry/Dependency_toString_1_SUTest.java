// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import de.fhlintstone.fhir.dependencies.Dependency;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@code Dependency#toString()}.
 *
 * <p>{@code toString()} walks the nodes of the dependency ({@code dependent.getResourceURI()} and
 * friends), therefore the object under test must not be a bare instance with all node references
 * still set to {@code null} - that would end in a {@code NullPointerException} instead of a
 * textual representation.</p>
 */
public class Dependency_toString_1_SUTest {

    private static final String PLACEHOLDER_TEXT = "fhlintstone-test";
    private static final String RESOURCE_URI = "https://fhlintstone.de/fhir/Dependency/test";

    @Test
    public void testToString() throws Exception {
        final Dependency dependency = newDependency();

        // toString() must be callable without throwing and must deliver a textual representation.
        final String result = dependency.toString();

        assertThat("toString() must never return null", result, Matchers.notNullValue());
        assertThat("toString() must be repeatable/stable", dependency.toString(), Matchers.equalTo(result));
        assertThat("toString() must render the resources the dependency points to",
                result, Matchers.containsString(RESOURCE_URI));
    }

    /**
     * Creates a Dependency instance in a way that works for the different possible shapes of the
     * type (enum constant, class with a no-arg constructor or a type that has to be stubbed) and
     * afterwards fills in the missing node references so that toString() can traverse them.
     */
    private static Dependency newDependency() throws Exception {
        final Dependency dependency = createDependency();
        prepare(dependency, 0);
        return dependency;
    }

    private static Dependency createDependency() throws Exception {
        if (Dependency.class.isEnum()) {
            final Object[] constants = Dependency.class.getEnumConstants();
            assertNotNull("Dependency must declare at least one constant", constants);
            assertTrue("Dependency must declare at least one constant", constants.length > 0);
            return (Dependency) constants[0];
        }

        try {
            final Constructor<Dependency> constructor = Dependency.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException reflectiveProblem) {
            final Dependency stub = Mockito.mock(Dependency.class);
            Mockito.doCallRealMethod().when(stub).toString();
            return stub;
        }
    }

    /** Replaces every still unset field of the object under test by a usable stand-in. */
    private static void prepare(final Object target, final int depth) {
        if (target == null || depth > 2) {
            return;
        }

        for (Class<?> type = Dependency.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                fill(field, target, depth);
            }
        }
    }

    private static void fill(final Field field, final Object target, final int depth) {
        try {
            field.setAccessible(true);

            if (field.get(target) != null) {
                return;
            }

            final Object replacement = replacementFor(field.getType());

            if (replacement != null) {
                field.set(target, replacement);
                prepare(replacement, depth + 1);
            }
        } catch (final ReflectiveOperationException | RuntimeException problem) {
            // A field that cannot be prepared is simply left untouched.
        }
    }

    private static Object replacementFor(final Class<?> fieldType) {
        if (fieldType.isPrimitive() || fieldType == Void.class) {
            return null;
        }

        if (fieldType == String.class || fieldType == CharSequence.class) {
            return PLACEHOLDER_TEXT;
        }

        if (fieldType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (fieldType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (fieldType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (fieldType == Character.class) {
            return Character.valueOf(' ');
        }
        if (fieldType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (fieldType == Long.class) {
            return Long.valueOf(0L);
        }
        if (fieldType == Float.class) {
            return Float.valueOf(0.0F);
        }
        if (fieldType == Double.class) {
            return Double.valueOf(0.0D);
        }

        if (fieldType.isArray()) {
            return Array.newInstance(fieldType.getComponentType(), 0);
        }

        if (Map.class.isAssignableFrom(fieldType)) {
            return new HashMap<Object, Object>();
        }

        if (Collection.class.isAssignableFrom(fieldType)) {
            return new ArrayList<Object>();
        }

        if (fieldType.isEnum()) {
            final Object[] constants = fieldType.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }

        // Anything that behaves like a dependency node (IDependencyNode & friends) gets a stub
        // that answers with a meaningful resource URI.
        if (declaresResourceUri(fieldType)) {
            return node(fieldType);
        }

        if (fieldType.isInterface()) {
            return mock(fieldType);
        }

        try {
            final Constructor<?> constructor = fieldType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException problem) {
            return mock(fieldType);
        }
    }

    private static Object node(final Class<?> nodeType) {
        final Object node = mock(nodeType);

        for (final Method method : nodeType.getMethods()) {
            if (!"getResourceURI".equals(method.getName()) || method.getParameterCount() != 0) {
                continue;
            }

            final Class<?> returnType = method.getReturnType();

            if (returnType == String.class || returnType == CharSequence.class) {
                stub(node, method, RESOURCE_URI);
            } else if (returnType == URI.class) {
                stub(node, method, URI.create(RESOURCE_URI));
            }
        }

        return node;
    }

    private static Object mock(final Class<?> type) {
        try {
            return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
        } catch (final RuntimeException problem) {
            return null;
        }
    }

    private static void stub(final Object node, final Method method, final Object value) {
        try {
            Mockito.doReturn(value).when(node);
            method.invoke(node);
        } catch (final ReflectiveOperationException | RuntimeException problem) {
            // The stub stays usable even when the convenience stubbing cannot be applied.
        }
    }

    private static boolean declaresResourceUri(final Class<?> type) {
        for (final Method method : type.getMethods()) {
            if ("getResourceURI".equals(method.getName()) && method.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }
}
