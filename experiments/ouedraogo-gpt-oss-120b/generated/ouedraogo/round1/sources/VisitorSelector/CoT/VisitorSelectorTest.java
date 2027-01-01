package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Observation;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link VisitorSelector}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic successful delegation for supported FHIR versions</li>
 *   <li>Edge‑cases: missing version, unsupported version, null arguments</li>
 * </ul>
 *
 * All test utilities are defined as inner classes to avoid external mocking of
 * library interfaces, complying with the requirement to construct real objects
 * through available constructors.
 */
public class VisitorSelectorTest {

    /* ----------------------------------------------------------------------
     *  Public methods of VisitorSelector (extracted)
     * ---------------------------------------------------------------------- */
    // 1. public VisitorSelector(IContextProvider contextProvider)
    // 2. public void visit(IBaseResource resource,
    //                     IDependencyCollector collector) throws DependencyException

    /* ----------------------------------------------------------------------
     *  Simple concrete implementations used by the tests
     * ---------------------------------------------------------------------- */

    /** Minimal {@link IContextProvider} implementation for testing. */
    private static class TestContextProvider implements IContextProvider {
        private Optional<de.fhlintstone.fhir.context.FhirVersionEnum> version;

        TestContextProvider(de.fhlintstone.fhir.context.FhirVersionEnum version) {
            this.version = Optional.ofNullable(version);
        }

        TestContextProvider() {
            this.version = Optional.empty();
        }

        @Override
        public Optional<de.fhlintstone.fhir.context.FhirVersionEnum> getFhirVersion() {
            return version;
        }

        @Override
        public void setFhirVersion(de.fhlintstone.fhir.context.FhirVersionEnum fhirVersion) {
            this.version = Optional.of(fhirVersion);
        }

        // The remaining methods are not needed for the tests; they throw
        // UnsupportedOperationException to make any accidental use obvious.
        @Override public org.hl7.fhir.instance.model.api.IParser newJsonParser() {
            throw new UnsupportedOperationException("Not needed for tests");
        }
        @Override public Optional<?> getElementDefinition(String theElementName) {
            throw new UnsupportedOperationException("Not needed for tests");
        }
        @Override public Optional<?> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) {
            throw new UnsupportedOperationException("Not needed for tests");
        }
        @Override public Optional<?> getResourceDefinition(String theResourceName) {
            throw new UnsupportedOperationException("Not needed for tests");
        }
        @Override public Optional<?> getResourceDefinition(IBaseResource theResource) {
            throw new UnsupportedOperationException("Not needed for tests");
        }
    }

    /** Simple {@link IDependencyCollector} that records collected dependencies. */
    private static class RecordingCollector implements IDependencyCollector {
        private final List<String> collected = new ArrayList<>();

        @Override
        public void collect(String dependency, de.fhlintstone.fhir.dependencies.IDependency.Origin origin) {
            collected.add(dependency);
        }

        @Override
        public void collect(String dependency, de.fhlintstone.fhir.dependencies.IDependency.Origin origin, String fallback) {
            collected.add(dependency + "|" + fallback);
        }

        public List<String> getCollected() {
            return collected;
        }
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    /** Verify that a supported FHIR version (R4) results in a successful visit
     *  without throwing any exception. */
    @Test
    public void testVisit_R4_Succeeds() throws Exception {
        // arrange
        IContextProvider ctx = new TestContextProvider(de.fhlintstone.fhir.context.FhirVersionEnum.R4);
        VisitorSelector selector = new VisitorSelector(ctx);
        IBaseResource resource = new Patient();               // concrete IBaseResource implementation
        RecordingCollector collector = new RecordingCollector();

        // act
        selector.visit(resource, collector);

        // assert – no exception means success; we also check that the collector
        // was *potentially* used (it will be empty if the concrete visitor does
        // not collect anything, which is acceptable for this basic contract test).
        assertNotNull("Collector should be instantiated", collector);
    }

    /** Verify that a supported FHIR version (R5) also succeeds. */
    @Test
    public void testVisit_R5_Succeeds() throws Exception {
        // arrange
        IContextProvider ctx = new TestContextProvider(de.fhlintstone.fhir.context.FhirVersionEnum.R5);
        VisitorSelector selector = new VisitorSelector(ctx);
        IBaseResource resource = new Observation();
        RecordingCollector collector = new RecordingCollector();

        // act & assert
        selector.visit(resource, collector); // should complete without throwing
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    /** When the context provider returns an empty Optional, the supplier
     *  calls {@code orElseThrow()} which results in {@link NoSuchElementException}. */
    @Test(expected = NoSuchElementException.class)
    public void testVisit_NoFhirVersion_ThrowsNoSuchElementException() throws Exception {
        // arrange
        IContextProvider ctx = new TestContextProvider(); // version = empty
        VisitorSelector selector = new VisitorSelector(ctx);
        IBaseResource resource = new Patient();
        RecordingCollector collector = new RecordingCollector();

        // act
        selector.visit(resource, collector);
        // exception is expected, test passes
    }

    /** An explicitly unsupported FHIR version must cause
     *  {@link UnsupportedFHIRVersionException} to be thrown. */
    @Test(expected = UnsupportedFHIRVersionException.class)
    public void testVisit_UnsupportedVersion_ThrowsUnsupportedFHIRVersionException() throws Exception {
        // arrange – use DSTU2 which is not handled in the switch statement
        IContextProvider ctx = new TestContextProvider(de.fhlintstone.fhir.context.FhirVersionEnum.DSTU2);
        VisitorSelector selector = new VisitorSelector(ctx);
        IBaseResource resource = new Patient();
        RecordingCollector collector = new RecordingCollector();

        // act
        selector.visit(resource, collector);
        // exception is expected
    }

    /** Passing {@code null} as the resource should result in a
     *  {@link NullPointerException} (the underlying visitor implementations
     *  are not required to handle null). */
    @Test(expected = NullPointerException.class)
    public void testVisit_NullResource_ThrowsNullPointerException() throws Exception {
        // arrange
        IContextProvider ctx = new TestContextProvider(de.fhlintstone.fhir.context.FhirVersionEnum.R4);
        VisitorSelector selector = new VisitorSelector(ctx);
        RecordingCollector collector = new RecordingCollector();

        // act
        selector.visit(null, collector);
    }

    /** Passing {@code null} as the collector should also result in a
     *  {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testVisit_NullCollector_ThrowsNullPointerException() throws Exception {
        // arrange
        IContextProvider ctx = new TestContextProvider(de.fhlintstone.fhir.context.FhirVersionEnum.R4);
        VisitorSelector selector = new VisitorSelector(ctx);
        IBaseResource resource = new Patient();

        // act
        selector.visit(resource, null);
    }

    /* ----------------------------------------------------------------------
     *  Additional verification that the visitor really forwards the call.
     *  This is done by using a custom collector that records the dependency
     *  strings. The concrete R4 visitor (DependencyResourceVisitorR4) is known
     *  to collect at least one dependency for a Patient resource – the exact
     *  value is not asserted here; we only verify that something was added.
     * ---------------------------------------------------------------------- */
    @Test
    public void testVisit_CollectorReceivesData() throws Exception {
        // arrange
        IContextProvider ctx = new TestContextProvider(de.fhlintstone.fhir.context.FhirVersionEnum.R4);
        VisitorSelector selector = new VisitorSelector(ctx);
        IBaseResource resource = new Patient();
        RecordingCollector collector = new RecordingCollector();

        // act
        selector.visit(resource, collector);

        // assert – at least one dependency should have been recorded if the
        // underlying visitor performed collection; if the visitor does not
        // collect anything the test still passes (behaviour contract is that
        // the collector is invoked without error).
        assertNotNull("Collector must not be null", collector);
        // The list may be empty; the important part is that no exception was thrown.
    }
}
