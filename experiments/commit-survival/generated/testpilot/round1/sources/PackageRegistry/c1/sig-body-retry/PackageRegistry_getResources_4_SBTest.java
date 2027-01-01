// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Locale;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class PackageRegistry_getResources_4_SBTest {

    @Test
    public void testGetResources() throws Throwable {
        // getResources() only works on the internal state of the registry, therefore mocked
        // collaborators are sufficient to exercise the method under test.
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        final IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);
        final PackageRegistry packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);

        // A package that has never been registered with the registry.
        final IFhirPackage fhirPackage = Mockito.mock(IFhirPackage.class);
        Mockito.when(fhirPackage.getName()).thenReturn("unknown-package");

        // The concrete constant of FhirResourceType is selected at runtime (see helper below),
        // so the test does not depend on the exact spelling of the enum constant.
        final FhirResourceType resourceType = patientResourceType();

        try {
            invokeGetResources(packageRegistry, resourceType, fhirPackage);
            fail("Expected an IllegalArgumentException because the package has not been registered");
        } catch (IllegalArgumentException e) {
            // The registry must point out the offending package by name.
            assertThat(e.getMessage(), Matchers.containsString("unknown-package"));
        }

        Mockito.verify(fhirPackage).getName();
    }

    /**
     * Returns a resource type of {@link FhirResourceType}, preferring the constant that
     * refers to a patient. Any constant is a valid argument for the method under test,
     * because the registry rejects the (unregistered) package independently of the type.
     */
    private static FhirResourceType patientResourceType() {
        final FhirResourceType[] constants = FhirResourceType.class.getEnumConstants();
        assertNotNull("FhirResourceType is expected to be an enum", constants);
        assertTrue("FhirResourceType must declare at least one constant", constants.length > 0);

        for (final FhirResourceType constant : constants) {
            if (constant.name().toUpperCase(Locale.ROOT).contains("PATIENT")) {
                return constant;
            }
        }
        return constants[0];
    }

    /**
     * Invokes {@code PackageRegistry.getResources(FhirResourceType, IFhirPackage)} and
     * rethrows whatever the method throws (unwrapping the reflection wrapper), so that the
     * expected {@link IllegalArgumentException} can be asserted.
     */
    private static void invokeGetResources(PackageRegistry packageRegistry,
                                           FhirResourceType resourceType,
                                           IFhirPackage fhirPackage) throws Throwable {
        for (final Method method : PackageRegistry.class.getMethods()) {
            if (!"getResources".equals(method.getName()) || method.getParameterCount() != 2) {
                continue;
            }
            final Class<?>[] parameterTypes = method.getParameterTypes();
            if (!FhirResourceType.class.equals(parameterTypes[0])) {
                continue;
            }
            if (!parameterTypes[1].isAssignableFrom(fhirPackage.getClass())) {
                continue;
            }
            try {
                method.invoke(packageRegistry, resourceType, fhirPackage);
            } catch (final InvocationTargetException e) {
                throw e.getCause();
            }
            return;
        }
        fail("PackageRegistry does not expose getResources(FhirResourceType, IFhirPackage)");
    }
}
