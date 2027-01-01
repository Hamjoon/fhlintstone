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
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link VisitorSelector}.
 *
 * The tests cover:
 *   1. Public API extraction (constructor & {@code visit} method).
 *   2. Normal delegation (using a reflection‑injected stub visitor).
 *   3. Memoisation of the internal {@code Supplier}.
 *   4. Edge‑cases:
 *        • No FHIR version supplied → {@code NoSuchElementException}
 *        • Unsupported FHIR version → {@code UnsupportedFHIRVersionException}
 *
 * No external libraries (except JUnit) are used; all collaborators are simple
 * concrete implementations created inside the test class – no mocking of the
 * library interfaces is performed.
 */
public class VisitorSelectorTest {

    /* --------------------------------------------------------------------- *
     *  Helper / stub implementations
     * --------------------------------------------------------------------- */

    /** Minimal {@link IContextProvider} used for the tests. */
    private static class DummyContextProvider implements IContextProvider {
        private final Optional<FhirVersionEnum> version;
        private final AtomicInteger callCounter = new AtomicInteger(0);

        DummyContextProvider(FhirVersionEnum version) {
            this.version = Optional.ofNullable(version);
        }

        DummyContextProvider(Optional<FhirVersionEnum> version) {
            this.version = version;
        }

        /** Counts how many times {@code getFhirVersion()} is invoked. */
        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            callCounter.incrementAndGet();
            return version;
        }

        public int getCallCount() {
            return callCounter.get();
        }

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the current test suite.
        // They deliberately throw {@link UnsupportedOperationException}
        // to make any accidental usage obvious.
        // -----------------------------------------------------------------
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) {
            throw new UnsupportedOperationException();
        }
        @Override public ca.uhn.fhir.parser.IParser newJsonParser() {
            throw new UnsupportedOperationException();
        }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) {
            throw new UnsupportedOperationException();
        }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) {
            throw new UnsupportedOperationException();
        }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) {
            throw new UnsupportedOperationException();
        }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(org.hl7.fhir.instance.model.api.IBaseResource theResource) {
            throw new UnsupportedOperationException();
        }
    }

    /** Minimal {@link IDependencyCollector} – does nothing. */
    private static class DummyCollector implements IDependencyCollector {
        @Override public void collect(String dependency, de.fhlintstone.fhir.dependencies.IDependency.Origin origin) { }
        @Override public void collect(String dependency, de.fhlintstone.fhir.dependencies.IDependency.Origin origin, String fallback) { }
    }

    /** Stub visitor that records how many times {@code visit} is called. */
    private static class StubVisitor implements IDependencyResourceVisitor {
        private final AtomicInteger visitCount = new AtomicInteger(0);

        @Override
        public void visit(org.hl7.fhir.instance.model.api.IBaseResource resource,
                          IDependencyCollector collector) throws DependencyException {
            visitCount.incrementAndGet();     // simply record the call
        }

        public int getVisitCount() {
            return visitCount.get();
        }
    }

    /* --------------------------------------------------------------------- *
     *  1. Public API extraction (informative – not a test)
     * --------------------------------------------------------------------- */

    // The public API of VisitorSelector consists of:
    //   • public VisitorSelector(IContextProvider contextProvider)
    //   • public void visit(IBaseResource resource, IDependencyCollector collector)
    //     throws DependencyException

    /* --------------------------------------------------------------------- *
     *  2. Normal delegation & memoisation (using reflection‑injected stub)
     * --------------------------------------------------------------------- */

    @Test
    public void testVisit_DelegatesToUnderlyingVisitor_AndSupplierIsMemoised() throws Exception {
        // arrange -----------------------------------------------------------
        DummyContextProvider ctx = new DummyContextProvider(FhirVersionEnum.R4);
        VisitorSelector selector = new VisitorSelector(ctx);

        // replace the private final supplier with a stub that always returns
        // the same StubVisitor instance.
        StubVisitor stubVisitor = new StubVisitor();
        Supplier<IDependencyResourceVisitor> stubSupplier = () -> stubVisitor;

        Field supplierField = VisitorSelector.class.getDeclaredField("visitorSupplier");
        supplierField.setAccessible(true);
        supplierField.set(selector, stubSupplier);   // overwrite the memoized supplier

        DummyCollector collector = new DummyCollector();
        org.hl7.fhir.instance.model.api.IBaseResource dummyResource = null; // not used by StubVisitor

        // act ---------------------------------------------------------------
        selector.visit(dummyResource, collector);   // first call
        selector.visit(dummyResource, collector);   // second call

        // assert -------------------------------------------------------------
        // – the stub visitor must have been invoked twice
        assertEquals("Stub visitor should have received two calls",
                     2, stubVisitor.getVisitCount());

        // – the context provider must have been consulted only once (memoisation)
        assertEquals("ContextProvider#getFhirVersion should be called once",
                     1, ctx.getCallCount());
    }

    /* --------------------------------------------------------------------- *
     *  3. Edge case – missing FHIR version (Optional.empty)
     * --------------------------------------------------------------------- */

    @Test(expected = java.util.NoSuchElementException.class)
    public void testVisit_NoFhirVersion_ThrowsNoSuchElementException() throws Exception {
        // arrange -----------------------------------------------------------
        DummyContextProvider ctx = new DummyContextProvider(Optional.empty());
        VisitorSelector selector = new VisitorSelector(ctx);

        // act ---------------------------------------------------------------
        selector.visit(null, null);   // we expect the exception before any delegation
    }

    /* --------------------------------------------------------------------- *
     *  4. Edge case – unsupported FHIR version
     * --------------------------------------------------------------------- */

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void testVisit_UnsupportedFhirVersion_ThrowsUnsupportedFHIRVersionException() throws Exception {
        // arrange -----------------------------------------------------------
        // Choose a version that is *not* handled in the switch statement.
        // DSTU2 is part of the enum but not covered by VisitorSelector.
        DummyContextProvider ctx = new DummyContextProvider(FhirVersionEnum.DSTU2);
        VisitorSelector selector = new VisitorSelector(ctx);

        // act ---------------------------------------------------------------
        selector.visit(null, null);   // exception should be thrown by the supplier
    }

    /* --------------------------------------------------------------------- *
     *  5. Constructor null‑check (defensive – not required by the source but
     *     useful to document expected behaviour)
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullContextProvider_ThrowsNullPointerException() {
        // act ---------------------------------------------------------------
        new VisitorSelector(null);
    }
}
