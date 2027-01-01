// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.VisitorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class VisitorSelector_visit_1_SBTest {

    @Test
    public void testVisit() throws Exception {
        // VisitorSelector is constructed from an IContextProvider.
        // IContextProvider declares several abstract methods, hence it is NOT a
        // functional interface and cannot be provided with a lambda expression.
        // Deep stubs guarantee that every visitor retrieved through the context
        // provider is a usable (non null) mock.
        IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, Mockito.RETURNS_DEEP_STUBS);

        VisitorSelector selector = new VisitorSelector(contextProvider);
        assertNotNull("the visitor selector must be instantiated", selector);

        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // The resource is only passed through by the selector, therefore a plain
        // null is sufficient here - the interesting part is the delegation.
        // (Passing null keeps the test independent of the concrete FHIR resource
        //  type, so no IBaseResource import is needed.)

        // when
        selector.visit(null, collector);

        // then the selector must not modify the collector on its own - all work
        // is delegated to the selected visitor
        Mockito.verifyNoMoreInteractions(collector);
    }
}
