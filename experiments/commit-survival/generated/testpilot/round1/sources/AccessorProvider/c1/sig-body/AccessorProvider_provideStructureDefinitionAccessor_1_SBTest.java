// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.utilities.FhirVersionEnum;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.fail;

public class AccessorProvider_provideStructureDefinitionAccessor_1_SBTest {

    private IContextProvider contextProvider;
    private IAccessorCache accessorCache;
    private Supplier<IAccessorCache> cacheSupplier;
    private IPackageRegistry packageRegistry;
    private AccessorProvider provider;

    @Before
    @SuppressWarnings("unchecked")
    public void setUp() {
        this.contextProvider = Mockito.mock(IContextProvider.class);
        this.accessorCache = Mockito.mock(IAccessorCache.class);
        this.cacheSupplier = Mockito.mock(Supplier.class);
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);

        // the context reports FHIR version R4 ...
        Mockito.doReturn(Optional.of(FhirVersionEnum.R4)).when(this.contextProvider).getFhirVersion();
        // ... and the cache supplier hands out the (mocked) accessor cache
        Mockito.doReturn(this.accessorCache).when(this.cacheSupplier).get();

        this.provider = new AccessorProvider(this.contextProvider, this.cacheSupplier, this.packageRegistry);
    }

    @Test
    public void testProvideStructureDefinitionAccessor() {
        final StructureDefinition resource = new StructureDefinition();
        final IStructureDefinitionAccessor expectedAccessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.doReturn(expectedAccessor)
                .when(this.accessorCache)
                .getAccessor(resource, IStructureDefinitionAccessor.class);

        final IStructureDefinitionAccessor result = this.provider.provideStructureDefinitionAccessor(resource);

        // the accessor of the cache is passed through unchanged
        assertThat(result, notNullValue());
        assertThat(result, sameInstance(expectedAccessor));
        Mockito.verify(this.accessorCache).getAccessor(resource, IStructureDefinitionAccessor.class);

        // a resource that is no structure definition is rejected
        try {
            this.provider.provideStructureDefinitionAccessor(new CodeSystem());
            fail("Expected an IllegalArgumentException for a resource that is no structure definition");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
