package de.fhlintstone.accessors;

import java.lang.reflect.Method;
import java.net.URI;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class AccessorProvider_provideStructureDefinitionAccessor_2_SBTest {

    private static final String PATIENT_CANONICAL_URL =
            "http://hl7.org/fhir/StructureDefinition/patient";

    @Test
    public void testProvideStructureDefinitionAccessor() throws Exception {
        // given: a canonical URI that can be resolved to a StructureDefinition resource
        final URI uri = URI.create(PATIENT_CANONICAL_URL);

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("patient");
        structureDefinition.setName("Patient");
        structureDefinition.setUrl(PATIENT_CANONICAL_URL);

        // the registry answers every lookup that yields a resource with the resource above
        final IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class,
                new Answer<Object>() {
                    @Override
                    public Object answer(InvocationOnMock invocation) throws Throwable {
                        final Method method = invocation.getMethod();
                        if (method.getDeclaringClass() != Object.class
                                && method.getReturnType().isInstance(structureDefinition)) {
                            return structureDefinition;
                        }
                        return Mockito.RETURNS_DEFAULTS.answer(invocation);
                    }
                });

        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        final AccessorProvider provider = new AccessorProvider(contextProvider, packageRegistry);

        // when: the accessor for the given URI is requested
        final IStructureDefinitionAccessor accessor = provider.provideStructureDefinitionAccessor(uri);

        // then: a non-null accessor is returned that describes the resolved resource
        assertThat(accessor, is(notNullValue()));
        assertNotNull(accessor);
        assertEquals("patient", accessor.getId());
        assertEquals(PATIENT_CANONICAL_URL, accessor.getUrl());
    }
}
