// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.net.URI;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;

public class AccessorProvider_provideCodeSystemAccessor_6_SBTest {

    @Test
    public void testProvideCodeSystemAccessor() throws Exception {
        // A package registry that knows nothing about any resource and a dummy context provider.
        final var packageRegistry = mock(IPackageRegistry.class);
        final var contextProvider = mock(IContextProvider.class);

        // Build the provider under test with the available collaborators.
        AccessorProvider provider = null;
        for (final Constructor<?> constructor : AccessorProvider.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length && usable; i++) {
                final Class<?> parameterType = parameterTypes[i];
                if (parameterType.isPrimitive()) {
                    usable = false;
                } else if (IPackageRegistry.class.isAssignableFrom(parameterType)) {
                    arguments[i] = packageRegistry;
                } else if (IContextProvider.class.isAssignableFrom(parameterType)) {
                    arguments[i] = contextProvider;
                } else {
                    try {
                        arguments[i] = mock(parameterType);
                    } catch (final RuntimeException ignored) {
                        usable = false;
                    }
                }
            }
            if (!usable) {
                continue;
            }
            try {
                provider = (AccessorProvider) constructor.newInstance(arguments);
                break;
            } catch (final ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }

        assertNotNull("AccessorProvider could not be instantiated", provider);

        // The registry cannot deliver any resource for this URI, so resolving it must fail.
        final URI uri = URI.create("http://example.org/CodeSystem/test-code-system");
        try {
            final ICodeSystemAccessor accessor = provider.provideCodeSystemAccessor(uri);
            fail("provideCodeSystemAccessor(" + uri
                    + ") must not return an accessor while the URI cannot be resolved, but returned " + accessor);
        } catch (final UnresolvableURIException expected) {
            // expected: the unresolvable URI is reported to the caller
        }
    }
}
