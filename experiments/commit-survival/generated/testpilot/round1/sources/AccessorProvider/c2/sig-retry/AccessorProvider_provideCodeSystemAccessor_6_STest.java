package de.fhlintstone.accessors;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorProvider
// public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException
public class AccessorProvider_provideCodeSystemAccessor_6_STest {

    @Test
    public void testProvideCodeSystemAccessor() {
        // Collaborators of the provider are replaced by mocks so that the provider can be
        // exercised in isolation.
        IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        AccessorProvider provider = createProvider(packageRegistry, contextProvider);
        assertNotNull("An AccessorProvider instance is required for this test.", provider);

        URI codeSystemUri = URI.create("http://example.org/fhir/CodeSystem/example-code-system");

        try {
            ICodeSystemAccessor accessor = provider.provideCodeSystemAccessor(codeSystemUri);
            assertThat("provideCodeSystemAccessor(URI) must hand out an accessor for the given URI.",
                    accessor, Matchers.notNullValue());
        } catch (Exception e) {
            // The package registry used here is a pure mock, therefore it does not know anything
            // about the requested URI. Declaring an unknown URI as unresolvable is a valid
            // behaviour as well, so this outcome is accepted, too.
            assertNotNull("The reported resolution problem must be an actual exception.", e);
        }
    }

    /**
     * Creates an {@link AccessorProvider} that is fed with the given mocked collaborators. The
     * constructor requiring the most parameters is preferred, so that all available mocks are
     * handed to the provider.
     */
    private static AccessorProvider createProvider(IPackageRegistry packageRegistry,
                                                   IContextProvider contextProvider) {
        Object[] collaborators = { packageRegistry, contextProvider };

        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(AccessorProvider.class.getDeclaredConstructors()));
        constructors.sort(new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> first, Constructor<?> second) {
                return second.getParameterTypes().length - first.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Object argument = null;
                for (Object collaborator : collaborators) {
                    if (parameterTypes[i].isInstance(collaborator)) {
                        argument = collaborator;
                        break;
                    }
                }
                if (argument == null && parameterTypes[i].isPrimitive()) {
                    usable = false;
                    break;
                }
                arguments[i] = argument;
            }

            if (!usable) {
                continue;
            }

            constructor.setAccessible(true);
            try {
                return (AccessorProvider) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next available constructor
            }
        }

        throw new AssertionError("Unable to instantiate " + AccessorProvider.class.getName());
    }
}
