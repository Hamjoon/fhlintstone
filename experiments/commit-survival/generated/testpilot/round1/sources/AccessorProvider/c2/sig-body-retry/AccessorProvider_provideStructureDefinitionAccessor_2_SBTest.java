package de.fhlintstone.accessors;

import java.lang.reflect.Method;
import java.net.URI;

import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class AccessorProvider_provideStructureDefinitionAccessor_2_SBTest {

    @Test
    public void testProvideStructureDefinitionAccessor() throws Exception {
        // given
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/patient");

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("patient");

        // The collaborators are mocked with a default answer that hands out the fixture
        // resource for every lookup returning a resource, therefore the test does not
        // depend on the concrete lookup method used internally for resource resolution.
        final IPackageRegistry packageRegistry =
                Mockito.mock(IPackageRegistry.class, resourceAnswer(structureDefinition));
        final IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, resourceAnswer(structureDefinition));

        // the context provider is the first, the package registry the second constructor argument
        final AccessorProvider accessorProvider = new AccessorProvider(contextProvider, packageRegistry);

        // when
        final IStructureDefinitionAccessor accessor =
                accessorProvider.provideStructureDefinitionAccessor(uri);

        // then
        assertNotNull("provideStructureDefinitionAccessor must return an accessor for a resolvable URI",
                accessor);
        assertThat(accessor, Matchers.instanceOf(IStructureDefinitionAccessor.class));
    }

    /**
     * Returns the given resource for every invocation whose return type may hold a resource,
     * default values (null / primitive defaults) are returned for everything else.
     */
    private static Answer<Object> resourceAnswer(final StructureDefinition resource) {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                final Method method = invocation.getMethod();

                if (method.getDeclaringClass() == Object.class) {
                    final String name = method.getName();
                    if ("toString".equals(name)) {
                        return "";
                    }
                    if ("hashCode".equals(name)) {
                        return System.identityHashCode(invocation.getMock());
                    }
                    if ("equals".equals(name)) {
                        final Object[] args = invocation.getArguments();
                        return args.length == 1 && args[0] == invocation.getMock();
                    }
                    return null;
                }

                final Class<?> returnType = method.getReturnType();
                if (!returnType.isPrimitive() && returnType != void.class
                        && (returnType.isAssignableFrom(resource.getClass()) || returnType == Object.class)) {
                    return resource;
                }

                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
    }
}
