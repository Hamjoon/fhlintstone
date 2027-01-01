package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class AccessorProvider_provideValueSetAccessor_3_STest {

    @Mock
    private IPackageRegistry packageRegistry;

    @Mock
    private IContextProvider contextProvider;

    @InjectMocks
    private AccessorProvider accessorProvider;

    @Test
    public void testProvideValueSetAccessor() {
        MockitoAnnotations.initMocks(this);

        // a value set resource that is handed over to the provider
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.fhirType()).thenReturn("ValueSet");

        IValueSetAccessor accessor = accessorProvider.provideValueSetAccessor(resource);

        assertNotNull("AccessorProvider must provide an accessor for a value set resource.", accessor);
        assertThat(accessor, instanceOf(IValueSetAccessor.class));
    }
}
