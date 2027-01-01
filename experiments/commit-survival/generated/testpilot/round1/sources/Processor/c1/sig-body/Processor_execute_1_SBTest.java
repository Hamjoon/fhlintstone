package de.fhlintstone.process;

import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.fail;

import org.mockito.Mockito;

/**
 * Tests for {@link Processor#execute(ProcessConfiguration)}.
 */
public class Processor_execute_1_SBTest {

    /**
     * Verifies the contract of {@link Processor#execute(ProcessConfiguration)}:
     * the processing pipeline (configure FHIR version -> register packages -> generate type names
     * -> check dependencies -> generate enums -> generate classes) is driven exclusively by the
     * handed over {@link ProcessConfiguration}. If the configuration is unusable - as it is here,
     * where not even a resolvable FHIR version can be determined - the pipeline has to abort with a
     * {@link ProcessException} instead of silently continuing with package registration, dependency
     * resolution or code generation.
     */
    @Test
    public void testExecute() throws Exception {
        final Processor processor = new Processor();

        // A completely unconfigured configuration: no FHIR version, no packages,
        // no type name registry and no dependency information can be derived from it.
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        Exception failure = null;
        try {
            processor.execute(configuration);
            fail("execute() must abort when the configuration does not provide a usable FHIR version");
        } catch (Exception caught) {
            failure = caught;
        }

        // The failure has to be reported as a checked ProcessException ...
        assertThat(failure, notNullValue());
        assertThat(failure, instanceOf(ProcessException.class));
    }
}
