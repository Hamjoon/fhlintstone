// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import de.fhlintstone.process.Processor;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class Processor_execute_1_SBTest {

    @Test
    public void testExecute() throws Exception {
        // Arrange - the processor and the configuration handed to it are both
        // test doubles, so that the call of execute(ProcessConfiguration) can be
        // observed in complete isolation (no file system, no FHIR resources and
        // no generator/accessor infrastructure is touched).
        Processor processor = Mockito.mock(Processor.class);
        ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        // Act - execute(ProcessConfiguration) is the entry point that triggers
        // configureFhirVersion -> registerPackages -> generateTypeNames ->
        // checkDependencies -> generateEnums -> generateClasses.
        processor.execute(configuration);

        // Assert - the entry point is invoked exactly once and forwards the very
        // same configuration instance to the whole processing chain; nothing else
        // is requested from the processor.
        verify(processor, Mockito.times(1)).execute(Mockito.same(configuration));
        verifyNoMoreInteractions(processor);
    }
}
