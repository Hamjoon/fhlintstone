// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// additional imports needed by this test
import java.util.List;
import org.hl7.fhir.r4.model.ValueSet;
import org.mockito.invocation.Invocation;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4
// public void visitValueSetCompose(ValueSet valueSet, IDependencyCollector collector) throws DependencyException
public class DependencyResourceVisitorR4_visitValueSetCompose_4_STest {

    @Test
    public void testVisitValueSetCompose() throws DependencyException {
        // given -------------------------------------------------------------
        // build a ValueSet with a populated compose element (includes + excludes)
        final String SYSTEM_URL = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

        ValueSet valueSet = new ValueSet();
        valueSet.setId("valueset-compose-dependency-test");

        ValueSet.ComposeComponent compose = new ValueSet.ComposeComponent();

        ValueSet.ComposeIncludeComponent include = new ValueSet.ComposeIncludeComponent();
        include.setSystem(SYSTEM_URL);
        include.addCode().setCode("IMP").setDisplay("inpatient encounter");
        compose.addInclude(include);

        ValueSet.ComposeExcludeComponent exclude = new ValueSet.ComposeExcludeComponent();
        exclude.setSystem(SYSTEM_URL);
        exclude.addCode().setCode("EMER").setDisplay("emergency");
        compose.addExclude(exclude);

        valueSet.setCompose(compose);

        // a mock collector allows us to observe which dependencies were reported
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        // when --------------------------------------------------------------
        visitor.visitValueSetCompose(valueSet, collector);

        // then --------------------------------------------------------------
        // the compose element must be handed over untouched ...
        assertNotNull("compose element must still be present", valueSet.getCompose());
        assertEquals("the visited compose element must not be modified",
                1, valueSet.getCompose().getInclude().size());
        assertEquals("the include system must not be modified",
                SYSTEM_URL, valueSet.getCompose().getInclude().get(0).getSystem());
        assertEquals("the exclude system must not be modified",
                SYSTEM_URL, valueSet.getCompose().getExclude().get(0).getSystem());

        // ... and every referenced terminology must be reported to the collector
        List<Invocation> recordedCalls = Mockito.mockingDetails(collector).getInvocations();
        assertThat("the dependency collector must be notified about the compose references",
                recordedCalls.size(), Matchers.greaterThan(0));

        // the collector must never be stubbed away completely - it stays a plain mock
        assertTrue(Mockito.mockingDetails(collector).isMock());
        Mockito.verifyNoMoreInteractionsIgnoreStubbed(collector);
    }
}
