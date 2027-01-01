// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.VisitorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;

import org.hl7.fhir.instance.model.api.IBaseResource;

import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.dependencies.VisitorSelector
// public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
public class VisitorSelector_visit_1_STest {

    /**
     * Tests {@link VisitorSelector#visit(IBaseResource, IDependencyCollector)}.
     *
     * <p>A {@code VisitorSelector} has to decide which visitor is responsible for a given
     * resource, therefore it derives the FHIR version from the handed in resource before it
     * hands the resource (together with the dependency collector) over to the selected
     * visitor. The test supplies a resource reporting a supported FHIR version (STU3) and a
     * mocked dependency collector and verifies that:</p>
     * <ul>
     *   <li>the visit call completes without signalling a {@link DependencyException},</li>
     *   <li>the FHIR version of the resource really is evaluated while selecting the visitor.</li>
     * </ul>
     */
    @Test
    public void testVisit() throws Exception {
        // given - a resource that reports a supported FHIR version (STU3)
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.fhirVersion()).thenReturn("3.0.2");

        // given - a collector that records the visited dependencies
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // given - the object under test
        VisitorSelector selector = new VisitorSelector();

        // when - visiting the resource with the selector
        try {
            selector.visit(resource, collector);
        } catch (UnsupportedFHIRVersionException e) {
            fail("visit(...) must accept a resource of a supported FHIR version, but reported: "
                    + e.getMessage());
        } catch (DependencyException e) {
            fail("visit(...) must not fail for a well formed resource, but threw: " + e.getMessage());
        }

        // then - the selector determined the FHIR version of the resource in order to
        //       select the visitor that is able to collect the dependencies
        Mockito.verify(resource, Mockito.atLeastOnce()).fhirVersion();

        // then - the collector handed in by the caller is still intact / usable
        assertThat(collector, Matchers.notNullValue());
    }
}
