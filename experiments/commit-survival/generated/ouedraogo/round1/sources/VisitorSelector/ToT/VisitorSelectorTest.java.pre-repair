package de.fhlintstone.accessors.dependencies;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

/**
 * Tests for {@link VisitorSelector}.
 *
 * <p>The class under test has exactly two responsibilities that are observable from the
 * outside:</p>
 * <ol>
 *   <li><b>deferral</b> – nothing may be resolved before the first {@code visit(...)},</li>
 *   <li><b>release selection</b> – the {@link FhirVersionEnum} supplied by the
 *       {@link IContextProvider} decides whether a release dependent visitor is produced
 *       or an {@link UnsupportedFHIRVersionException} is thrown.</li>
 * </ol>
 *
 * <p>{@code IBaseResource} instances cannot be created from the permitted API surface, so
 * {@code null} is passed as the resource. The tests therefore only assert on the
 * selector's own decisions and tolerate whatever the release dependent visitor decides to
 * do with placeholder input – they never assert on {@code DependencyResourceVisitorR4}
 * internals, which are private to this class.</p>
 */
public class VisitorSelectorTest {

    /** The versions explicitly handled by the production {@code switch}. */
    private static final Set<FhirVersionEnum> SUPPORTED_VERSIONS =
            EnumSet.of(FhirVersionEnum.R4, FhirVersionEnum.R4B, FhirVersionEnum.R5);

    private IContextProvider contextProvider;
    private RecordingDependencyCollector collector;
    private VisitorSelector selector;

    @Before
    public void setUp() {
        // The only unavoidable stub: IContextProvider has no publicly available
        // implementation, and it is the sole collaborator injected by the constructor.
        contextProvider = Mockito.mock(IContextProvider.class);
        collector = new RecordingDependencyCollector();
        selector = new VisitorSelector(contextProvider);
    }

    // ------------------------------------------------------------------
    // Constructor / deferral
    // ------------------------------------------------------------------

    /**
     * Typical use case: injection must be cheap. The memoising supplier is created, but its
     * lambda body (and therefore the context provider lookup) must not run yet.
     */
    @Test
    public void testConstructionIsCheapAndDefersEverything() {
        VisitorSelector fresh = new VisitorSelector(contextProvider);

        assertNotNull(fresh);
        assertTrue("VisitorSelector must fulfil the visitor contract",
                fresh instanceof IDependencyResourceVisitor);
        Mockito.verify(contextProvider, Mockito.never()).getFhirVersion();
    }

    // ------------------------------------------------------------------
    // visit() - supported versions
    // ------------------------------------------------------------------

    /**
     * Typical use case for every supported release: the deferred lookup happens at visit
     * time, exactly once per selector instance, and the version is <em>not</em> rejected.
     */
    @Test
    public void testVisitResolvesVisitorForEverySupportedVersion() {
        for (FhirVersionEnum version : SUPPORTED_VERSIONS) {
            IContextProvider provider = Mockito.mock(IContextProvider.class);
            Mockito.when(provider.getFhirVersion()).thenReturn(Optional.of(version));
            VisitorSelector underTest = new VisitorSelector(provider);

            Throwable thrown = visitAndCapture(underTest, collector);

            if (thrown instanceof UnsupportedFHIRVersionException) {
                org.junit.Assert.fail(version + " must be supported but was rejected: " + thrown);
            }
            // Whatever the release dependent visitor makes of the placeholder resource is
            // irrelevant here - the selector's job (resolve + delegate) is proven by the
            // single lookup below.
            Mockito.verify(provider).getFhirVersion();
        }
    }

    // ------------------------------------------------------------------
    // visit() - error scenarios
    // ------------------------------------------------------------------

    /**
     * Error scenario: the context provider does not know the FHIR version.
     * {@code Optional.orElseThrow()} turns that into a {@link NoSuchElementException},
     * which escapes the selector unchanged.
     */
    @Test
    public void testMissingFhirVersionIsReportedAsNoSuchElement() {
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.<FhirVersionEnum>empty());

        Throwable thrown = visitAndCapture(selector, collector);

        assertThat(thrown, instanceOf(NoSuchElementException.class));
        assertThat("Nothing may be collected when resolution failed", collector.dependencies, empty());
        Mockito.verify(contextProvider, Mockito.atLeastOnce()).getFhirVersion();
    }

    /**
     * Error scenario: a FHIR version outside R4/R4B/R5 hits the {@code default} branch and
     * is reported as an {@link UnsupportedFHIRVersionException} (an unchecked exception).
     *
     * <p>The offending constant is discovered at runtime so that the test neither breaks nor
     * silently stops covering the branch when the HAPI enum changes; if the runtime offers no
     * unsupported version at all, the test is skipped.</p>
     */
    @Test
    public void testUnsupportedFhirVersionIsRejected() {
        FhirVersionEnum unsupported = firstUnsupportedVersionOrNull();
        assumeTrue("This HAPI version declares no FHIR version outside R4/R4B/R5",
                unsupported != null);
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupported));

        Throwable thrown = visitAndCapture(selector, collector);

        assertThat(thrown, instanceOf(UnsupportedFHIRVersionException.class));
        UnsupportedFHIRVersionException rejection = (UnsupportedFHIRVersionException) thrown;
        assertNull("The rejection is raised by the selector itself", rejection.getCause());

        // Stable behaviour: repeating the call fails in exactly the same way ...
        assertThat(visitAndCapture(selector, collector), instanceOf(UnsupportedFHIRVersionException.class));
        // ... and it always happens before the visitor receives any work.
        assertThat(collector.dependencies, empty());
        Mockito.verify(contextProvider, Mockito.atLeast(1)).getFhirVersion();
    }

    /**
     * Edge case: each selector owns its own memoising supplier, so a selector that can never
     * resolve a version must not contaminate a healthy one.
     */
    @Test
    public void testEachSelectorKeepsItsOwnDeferredResolution() {
        IContextProvider brokenProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(brokenProvider.getFhirVersion()).thenReturn(Optional.<FhirVersionEnum>empty());
        VisitorSelector broken = new VisitorSelector(brokenProvider);

        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));

        assertThat(visitAndCapture(broken, collector), instanceOf(NoSuchElementException.class));

        Throwable healthy = visitAndCapture(selector, collector);
        assertThat(healthy, not(instanceOf(UnsupportedFHIRVersionException.class)));

        Mockito.verify(brokenProvider).getFhirVersion();
        Mockito.verify(contextProvider).getFhirVersion();
    }

    /**
     * Concurrency smoke test: the supplier is shared mutable state, so all threads racing on
     * the same selector must observe one and the same resolution outcome.
     */
    @Test
    public void testConcurrentVisitsAllObserveTheSameResolutionOutcome() throws Exception {
        FhirVersionEnum unsupported = firstUnsupportedVersionOrNull();
        assumeTrue("This HAPI version declares no FHIR version outside R4/R4B/R5",
                unsupported != null);
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupported));

        int threadCount = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        List<Future<Throwable>> results = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                results.add(pool.submit((Callable<Throwable>) () -> visitAndCapture(selector, collector)));
            }
            for (Future<Throwable> result : results) {
                assertThat(result.get(), instanceOf(UnsupportedFHIRVersionException.class));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    // ------------------------------------------------------------------
    // Generated Object contract (@EqualsAndHashCode over the private provider)
    // ------------------------------------------------------------------

    /**
     * The private context provider is the only state of the class, so it defines equality and
     * the hash code. Two selectors wired with the same provider are interchangeable.
     */
    @Test
    public void testEqualityIsDerivedFromTheContextProvider() {
        IContextProvider otherProvider = Mockito.mock(IContextProvider.class);
        VisitorSelector twin = new VisitorSelector(contextProvider);
        VisitorSelector foreign = new VisitorSelector(otherProvider);

        assertEquals(selector, selector);                                  // reflexive
        assertEquals(selector, twin);                                      // same provider
        assertEquals(twin, selector);                                      // symmetric
        assertEquals(selector, new VisitorSelector(contextProvider));      // transitive
        assertEquals(selector.hashCode(), twin.hashCode());                // consistent hash

        assertNotEquals(selector, foreign);
        assertNotEquals(foreign, selector);
        assertNotEquals(selector, null);
        assertNotEquals(selector, "a string is not a selector");
        assertFalse(selector.equals(new Object()));
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * Invokes {@code visit} with a placeholder resource and returns the throwable raised by
     * the selector (or {@code null} if the call completed). Assertions about the selector's
     * own behaviour are made by the caller, never inside the release dependent visitor.
     */
    private static Throwable visitAndCapture(VisitorSelector underTest, IDependencyCollector target) {
        try {
            underTest.visit(null, target);
            return null;
        } catch (DependencyException e) {
            return e;
        } catch (RuntimeException e) {
            return e;
        }
    }

    /** Returns the first declared {@link FhirVersionEnum} outside R4/R4B/R5, or {@code null}. */
    private static FhirVersionEnum firstUnsupportedVersionOrNull() {
        for (FhirVersionEnum candidate : FhirVersionEnum.values()) {
            if (!SUPPORTED_VERSIONS.contains(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * A real (non-mock) dependency collector that simply records everything it is handed, so
     * the tests can prove that a failed version resolution never reaches a visitor.
     */
    private static final class RecordingDependencyCollector implements IDependencyCollector {

        private final List<String> dependencies = new ArrayList<>();

        @Override
        public void collect(String dependency, IDependency.Origin origin) {
            dependencies.add(origin + ":" + dependency);
        }

        @Override
        public void collect(String dependency, IDependency.Origin origin, String fallback) {
            dependencies.add(origin + ":" + dependency + "|" + fallback);
        }
    }
}
