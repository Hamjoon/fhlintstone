package de.fhlintstone.accessors;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

public class AccessorProvider_provideStructureDefinitionAccessor_1_SBTest {

    /**
     * Builds the cut.
     * <p>
     * The second constructor argument is a plain (non functional) interface, therefore it cannot be
     * provided with a lambda expression. It is created as a Mockito mock instead; its type is taken
     * from the constructor signature so that no explicit dependency on that type is required here.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static AccessorProvider createCut(IContextProvider contextProvider) throws Exception {
        Constructor<?> candidate = null;

        // prefer the two argument constructor (context provider + registry)
        for (Constructor<?> c : AccessorProvider.class.getConstructors()) {
            Class<?>[] parameterTypes = c.getParameterTypes();
            if (parameterTypes.length == 2 && IContextProvider.class.isAssignableFrom(parameterTypes[0])) {
                candidate = c;
                break;
            }
        }

        // fall back to a single argument constructor, if there is one
        if (candidate == null) {
            for (Constructor<?> c : AccessorProvider.class.getConstructors()) {
                if (c.getParameterCount() == 1
                        && IContextProvider.class.isAssignableFrom(c.getParameterTypes()[0])) {
                    candidate = c;
                    break;
                }
            }
        }

        if (candidate == null) {
            throw new IllegalStateException("No suitable constructor of "
                    + AccessorProvider.class.getName() + " found");
        }

        candidate.setAccessible(true);

        Class<?>[] parameterTypes = candidate.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        arguments[0] = contextProvider;
        for (int i = 1; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock((Class) parameterTypes[i]);
        }

        return (AccessorProvider) candidate.newInstance(arguments);
    }

    @Test
    public void testProvideStructureDefinitionAccessor() throws Exception {
        // given: the context reports FHIR R4
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));

        // The cache is deliberately empty: the supplied resource is rejected by the
        // type check before any accessor lookup happens, therefore the cache is
        // never consulted.
        AccessorProvider cut = createCut(contextProvider);

        // given: a resource that is no org.hl7.fhir.r4.model.StructureDefinition
        IBaseResource resource = new CodeSystem();

        // when / then: the provider refuses the resource and reports the mismatch
        try {
            IStructureDefinitionAccessor accessor = cut.provideStructureDefinitionAccessor(resource);
            fail("Expected an IllegalArgumentException, but an accessor was returned: " + accessor);
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    is("Expected type org.hl7.fhir.r4.model.StructureDefinition, "
                            + "actual type org.hl7.fhir.r4.model.CodeSystem"));
        }

        // the FHIR version of the context is evaluated exactly once
        Mockito.verify(contextProvider).getFhirVersion();
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
