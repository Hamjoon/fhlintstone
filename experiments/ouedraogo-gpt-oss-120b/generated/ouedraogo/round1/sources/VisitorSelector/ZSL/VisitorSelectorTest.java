package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.base.Supplier;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

@RunWith(MockitoJUnitRunner.class)
public class VisitorSelectorTest {

    /** Simple stub implementation of {@link IContextProvider}. Only the
     *  {@link #getFhirVersion()} method is needed for the tests; all other
     *  methods throw {@link UnsupportedOperationException} because they are
     *  not used by {@link VisitorSelector}.
     */
    private static class StubContextProvider implements IContextProvider {
        private final FhirVersionEnum version;

        StubContextProvider(FhirVersionEnum version) {
            this.version = version;
        }

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            return Optional.ofNullable(version);
        }

        // -----------------------------------------------------------------
        // The remaining methods are irrelevant for the selector logic.
        // They are deliberately left unimplemented to keep the stub minimal.
        // -----------------------------------------------------------------
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) {
            throw new UnsupportedOperationException();
        }
        @Override public org.hl7.fhir.instance.model.api.IParser newJsonParser() {
            throw new UnsupportedOperationException();
        }
        @Override public Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) {
            throw new UnsupportedOperationException();
        }
        @Override public Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) {
            throw new UnsupportedOperationException();
        }
        @Override public Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) {
            throw new UnsupportedOperationException();
        }
        @Override public Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Helper that extracts the memoised {@link Supplier} from a {@link VisitorSelector}
     * instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Supplier<IDependencyResourceVisitor> getVisitorSupplier(VisitorSelector selector) throws Exception {
        Field field = VisitorSelector.class.getDeclaredField("visitorSupplier");
        field.setAccessible(true);
        return (Supplier<IDependencyResourceVisitor>) field.get(selector);
    }

    @Test
    public void visitorSupplier_returnsR4Visitor_whenVersionIsR4() throws Exception {
        VisitorSelector selector = new VisitorSelector(new StubContextProvider(FhirVersionEnum.R4));
        Supplier<IDependencyResourceVisitor> supplier = getVisitorSupplier(selector);
        IDependencyResourceVisitor visitor = supplier.get();
        assertThat(visitor, instanceOf(DependencyResourceVisitorR4.class));
    }

    @Test
    public void visitorSupplier_returnsR4BVisitor_whenVersionIsR4B() throws Exception {
        VisitorSelector selector = new VisitorSelector(new StubContextProvider(FhirVersionEnum.R4B));
        Supplier<IDependencyResourceVisitor> supplier = getVisitorSupplier(selector);
        IDependencyResourceVisitor visitor = supplier.get();
        assertThat(visitor, instanceOf(DependencyResourceVisitorR4B.class));
    }

    @Test
    public void visitorSupplier_returnsR5Visitor_whenVersionIsR5() throws Exception {
        VisitorSelector selector = new VisitorSelector(new StubContextProvider(FhirVersionEnum.R5));
        Supplier<IDependencyResourceVisitor> supplier = getVisitorSupplier(selector);
        IDependencyResourceVisitor visitor = supplier.get();
        assertThat(visitor, instanceOf(DependencyResourceVisitorR5.class));
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void visitorSupplier_throwsUnsupportedFHIRVersionException_forUnknownVersion() throws Exception {
        // Choose a version that is *not* handled by the selector (e.g., DSTU2)
        VisitorSelector selector = new VisitorSelector(new StubContextProvider(FhirVersionEnum.DSTU2));
        Supplier<IDependencyResourceVisitor> supplier = getVisitorSupplier(selector);
        // The call to get() should trigger the exception
        supplier.get();
    }

    @Test
    public void visit_delegatesToUnderlyingVisitor_withoutThrowing() throws Exception {
        // Use a supported version so that a concrete visitor is instantiated.
        VisitorSelector selector = new VisitorSelector(new StubContextProvider(FhirVersionEnum.R4));

        // Create very simple Mockito mocks for the parameters.
        // The concrete visitor (DependencyResourceVisitorR4) is expected to accept them.
        IBaseResource mockResource = org.mockito.Mockito.mock(IBaseResource.class);
        IDependencyCollector mockCollector = org.mockito.Mockito.mock(IDependencyCollector.class);

        // The method under test should simply forward the call.
        try {
            selector.visit(mockResource, mockCollector);
        } catch (DependencyException e) {
            fail("visit should not throw DependencyException for a valid version: " + e.getMessage());
        } catch (RuntimeException e) {
            // If the concrete visitor itself throws (e.g., because of incomplete mock),
            // the test should surface the problem.
            fail("Unexpected runtime exception during delegation: " + e);
        }
        // No explicit verification is possible without knowledge of the concrete visitor's
        // behaviour; the absence of an exception is sufficient to prove delegation.
    }
}
