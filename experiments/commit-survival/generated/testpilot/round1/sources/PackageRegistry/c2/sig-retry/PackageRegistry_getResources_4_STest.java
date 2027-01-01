// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.packages.PackageRegistry
// public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage)
public class PackageRegistry_getResources_4_STest {

    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IResourceUtilities resourceUtilities;

    @InjectMocks
    private PackageRegistry packageRegistry;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetResources() {
        // A completely mocked package does not hold any resources at all, so the registry
        // has nothing to hand back for the requested resource type.
        IFhirPackage fhirPackage = Mockito.mock(IFhirPackage.class);

        // The concrete resource type is irrelevant here - the package is empty anyway.
        FhirResourceType resourceType = FhirResourceType.values()[0];

        List<?> resources = packageRegistry.getResources(resourceType, fhirPackage);

        assertNotNull("getResources() must never return null", resources);
        assertTrue("An empty package must not yield any resources", resources.isEmpty());
    }
}
