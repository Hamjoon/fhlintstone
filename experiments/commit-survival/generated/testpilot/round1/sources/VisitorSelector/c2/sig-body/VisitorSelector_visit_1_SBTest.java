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

// de.fhlintstone.accessors.dependencies.VisitorSelector
// public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
// @Override
//     public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException {
//         logger.entry(resource);
//         this.visitorSupplier.get().visit(resource, collector);
//         logger.exit();
//     }
public class VisitorSelector_visit_1_SBTest {

    @Test
    public void testVisit() throws DependencyException {
        // the visitor the selector is supposed to hand out / delegate to
        IVisitor delegate = Mockito.mock(IVisitor.class);

        // the selector receives a supplier which always delivers the mocked visitor
        VisitorSelector selector = new VisitorSelector(() -> delegate);
        assertNotNull("the visitor selector must be instantiated", selector);

        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // the resource itself is only passed through by the selector, therefore a
        // placeholder is sufficient here - the interesting part is the delegation
        IBaseResourcePlaceholder resource = null;

        // when
        selector.visit(resource, collector);

        // then the selected visitor is asked to handle exactly the given arguments
        Mockito.verify(delegate).visit(resource, collector);
        Mockito.verifyNoMoreInteractions(delegate);
        Mockito.verifyNoMoreInteractions(collector);
    }

    /**
     * Helper alias so that the test does not depend on the concrete FHIR resource
     * type while still documenting that {@code visit} expects a base resource.
     */
    private interface IBaseResourcePlaceholder {
    }
}
