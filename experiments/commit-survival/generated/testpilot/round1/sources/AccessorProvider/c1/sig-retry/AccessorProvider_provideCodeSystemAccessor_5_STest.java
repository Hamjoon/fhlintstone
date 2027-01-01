// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorProvider
// public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource)
public class AccessorProvider_provideCodeSystemAccessor_5_STest {

    @Test
    public void testProvideCodeSystemAccessor() {
        // Collaborators of the provider are not needed for wrapping an already
        // available resource, therefore plain mocks are sufficient here.
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        final IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);

        final AccessorProvider provider = new AccessorProvider(contextProvider, packageRegistry);

        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("test-code-system");

        final ICodeSystemAccessor accessor = provider.provideCodeSystemAccessor(codeSystem);

        assertNotNull("provideCodeSystemAccessor must not return null", accessor);
        assertThat(accessor, notNullValue());
        assertThat(accessor, instanceOf(ICodeSystemAccessor.class));
    }
}
