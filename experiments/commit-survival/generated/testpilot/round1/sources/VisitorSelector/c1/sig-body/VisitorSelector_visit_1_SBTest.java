// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.VisitorSelector;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;
import static org.junit.Assert.*;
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
        // The visitor that the selector hands out; it is the only collaborator
        // the method under test is allowed to talk to.
        IVisitor selectedVisitor = Mockito.mock(IVisitor.class);

        // The dependency collector has to be passed through unchanged.
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // The selector resolves its visitor lazily through the injected supplier.
        VisitorSelector visitorSelector = new VisitorSelector(() -> selectedVisitor);

        // The resource is merely logged and forwarded, so a placeholder is enough here.
        visitorSelector.visit(null, collector);

        // Exactly one visitor must be resolved and both arguments must be handed over verbatim.
        Mockito.verify(selectedVisitor).visit(null, collector);
        Mockito.verifyNoMoreInteractions(selectedVisitor);
    }
}
