package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

@RunWith(MockitoJUnitRunner.class)
public class AccessorProvider_provideCodeSystemAccessor_5_STest {

    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IPackageRegistry packageRegistry;

    @InjectMocks
    private AccessorProvider accessorProvider;

    @Test
    public void testProvideCodeSystemAccessor() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.org/fhir/CodeSystem/test-code-system");
        codeSystem.setName("TestCodeSystem");

        ICodeSystemAccessor accessor = accessorProvider.provideCodeSystemAccessor(codeSystem);

        assertThat("provideCodeSystemAccessor(...) must return an accessor for the given resource.",
                accessor, Matchers.notNullValue());
        assertThat(accessor, Matchers.instanceOf(ICodeSystemAccessor.class));
    }
}
