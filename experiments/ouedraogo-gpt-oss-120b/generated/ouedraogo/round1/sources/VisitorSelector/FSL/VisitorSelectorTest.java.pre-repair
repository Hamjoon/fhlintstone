package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.base.Supplier;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.Assert.*;

public class VisitorSelectorTest {

    /** Simple {@link IContextProvider} that returns a predefined {@link FhirVersionEnum}. */
    private static class SimpleContextProvider implements IContextProvider {
        private final Optional<FhirVersionEnum> version;

        SimpleContextProvider(FhirVersionEnum version) {
            this.version = Optional.ofNullable(version);
        }

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            return version;
        }

        // The remaining methods are not needed for the tests – they deliberately throw
        // to surface accidental usage.
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) {
            throw new UnsupportedOperationException();
        }
        @Override public org.hl7.fhir.instance.model.api.IParser newJsonParser() {
            throw new UnsupportedOperationException();
        }
        @Override public Optional<?> getElementDefinition(String theElementName) {
            throw new UnsupportedOperationException();
        }
        @Override public Optional<?> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) {
            throw new UnsupportedOperationException();
        }
        @Override public Optional<?> getResourceDefinition(String theResourceName) {
            throw new UnsupportedOperationException();
        }
        @Override public Optional<?> getResourceDefinition(org.hl7.fhir.instance.model.api.IBaseResource theResource) {
            throw new UnsupportedOperationException();
        }
    }

    /** Minimal {@link IDependencyCollector} that records whether it was called. */
    private static class RecordingCollector implements IDependencyCollector {
        boolean called = false;
        String lastDependency = null;
        @Override public void collect(String dependency, org.de.fhlintstone.fhir.dependencies.IDependency.Origin origin) {
            called = true;
            lastDependency = dependency;
        }
        @Override public void collect(String dependency, org.de.fhlintstone.fhir.dependencies.IDependency.Origin origin, String fallback) {
            called = true;
            lastDependency = dependency;
        }
    }

    /**
     * Helper to fetch the private {@code visitorSupplier} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private Supplier<IDependencyResourceVisitor> getSupplier(VisitorSelector selector) throws Exception {
        Field f = VisitorSelector.class.getDeclaredField("visitorSupplier");
        f.setAccessible(true);
        return (Supplier<IDependencyResourceVisitor>) f.get(selector);
    }

    @Test
    public void supplierCreatesR4Visitor() throws Exception {
        VisitorSelector selector = new VisitorSelector(new SimpleContextProvider(FhirVersionEnum.R4));
        Supplier<IDependencyResourceVisitor> supplier = getSupplier(selector);
        IDependencyResourceVisitor visitor = supplier.get();
        assertNotNull("Visitor must not be null for R4", visitor);
        assertTrue("Visitor for R4 must be instance of DependencyResourceVisitorR4",
                visitor.getClass().getSimpleName().equals("DependencyResourceVisitorR4"));
    }

    @Test
    public void supplierCreatesR4BVisitor() throws Exception {
        VisitorSelector selector = new VisitorSelector(new SimpleContextProvider(FhirVersionEnum.R4B));
        Supplier<IDependencyResourceVisitor> supplier = getSupplier(selector);
        IDependencyResourceVisitor visitor = supplier.get();
        assertNotNull("Visitor must not be null for R4B", visitor);
        assertTrue("Visitor for R4B must be instance of DependencyResourceVisitorR4B",
                visitor.getClass().getSimpleName().equals("DependencyResourceVisitorR4B"));
    }

    @Test
    public void supplierCreatesR5Visitor() throws Exception {
        VisitorSelector selector = new VisitorSelector(new SimpleContextProvider(FhirVersionEnum.R5));
        Supplier<IDependencyResourceVisitor> supplier = getSupplier(selector);
        IDependencyResourceVisitor visitor = supplier.get();
        assertNotNull("Visitor must not be null for R5", visitor);
        assertTrue("Visitor for R5 must be instance of DependencyResourceVisitorR5",
                visitor.getClass().getSimpleName().equals("DependencyResourceVisitorR5"));
    }

    @Test
    public void supplierMemoizesInstance() throws Exception {
        VisitorSelector selector = new VisitorSelector(new SimpleContextProvider(FhirVersionEnum.R4));
        Supplier<IDependencyResourceVisitor> supplier = getSupplier(selector);
        IDependencyResourceVisitor first = supplier.get();
        IDependencyResourceVisitor second = supplier.get();
        assertSame("Memoized supplier must return the same instance on subsequent calls", first, second);
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void supplierThrowsOnUnsupportedVersion() throws Exception {
        // DSTU3 is not handled in the switch‑case of VisitorSelector
        VisitorSelector selector = new VisitorSelector(new SimpleContextProvider(FhirVersionEnum.DSTU3));
        Supplier<IDependencyResourceVisitor> supplier = getSupplier(selector);
        supplier.get(); // should throw UnsupportedFHIRVersionException
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void supplierThrowsWhenVersionIsAbsent() throws Exception {
        VisitorSelector selector = new VisitorSelector(new SimpleContextProvider(null));
        Supplier<IDependencyResourceVisitor> supplier = getSupplier(selector);
        supplier.get(); // should throw NoSuchElementException because Optional is empty
    }

    @Test
    public void visitDelegatesToSelectedVisitor() throws Exception {
        // Use R4 to obtain a concrete visitor; we do not need to inspect its behaviour,
        // only that no exception propagates from the delegation.
        VisitorSelector selector = new VisitorSelector(new SimpleContextProvider(FhirVersionEnum.R4));
        RecordingCollector collector = new RecordingCollector();

        // The underlying visitor may or may not call the collector – we simply ensure that
        // the call chain completes without throwing.
        selector.visit(null, collector);
    }
}
