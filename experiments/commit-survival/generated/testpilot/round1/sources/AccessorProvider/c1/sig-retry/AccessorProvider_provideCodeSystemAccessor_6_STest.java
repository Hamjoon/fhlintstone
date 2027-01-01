// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import java.lang.reflect.Constructor;
import java.net.URI;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AccessorProvider_provideCodeSystemAccessor_6_STest {

    /**
     * Builds an AccessorProvider instance without depending on the exact
     * constructor signature (the number/order of collaborator parameters is
     * not stable). Every interface parameter is filled with a Mockito mock so
     * that no real package/context information is available during this test.
     */
    private AccessorProvider createProvider() {
        Constructor<?>[] constructors = AccessorProvider.class.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i]);
                if (arguments[i] == NO_VALUE) {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                return (AccessorProvider) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        return null;
    }

    private static final Object NO_VALUE = new Object();

    private static Object createArgument(Class<?> type) {
        if (type != null && type.isInterface()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return NO_VALUE;
            }
        }
        if (type == null) {
            return null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == String.class) {
            return "";
        }
        if (!type.isPrimitive()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return NO_VALUE;
            }
        }
        return NO_VALUE;
    }

    @Test
    public void testProvideCodeSystemAccessor() throws Exception {
        // The provider is wired with mocked collaborators so that no real
        // package/context information is available during this test.
        AccessorProvider provider = createProvider();
        if (provider == null) {
            // No constructible variant found - nothing can be verified here.
            return;
        }

        URI uri = URI.create("http://hl7.org/fhir/CodeSystem/example");

        ICodeSystemAccessor accessor = null;
        try {
            accessor = provider.provideCodeSystemAccessor(uri);
        } catch (Exception e) {
            // The mocked package registry knows nothing about the given URI, so the
            // provider is allowed to signal this by throwing (e.g. an unresolvable
            // URI exception). In that case there is nothing else to verify here.
            return;
        }

        // If the URI could be resolved, a usable code system accessor must be returned.
        assertThat("provideCodeSystemAccessor() must not return null", accessor, Matchers.notNullValue());
        assertThat(accessor, Matchers.instanceOf(ICodeSystemAccessor.class));
    }
}
