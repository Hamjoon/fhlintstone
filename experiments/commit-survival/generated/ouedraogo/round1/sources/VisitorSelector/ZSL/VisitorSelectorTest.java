
package de.fhlintstone.accessors.dependencies;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link VisitorSelector}.
 *
 * <p>The class under test is a release independent facade which lazily and
 * memoized resolves the release dependent {@link IDependencyResourceVisitor}.
 * The tests therefore focus on</p>
 * <ul>
 *   <li>lazy resolution of the FHIR version (nothing is resolved in the constructor)</li>
 *   <li>error handling for an empty {@link Optional} and for unsupported FHIR versions</li>
 *   <li>delegation to the release dependent visitor for R4, R4B and R5</li>
 *   <li>memoization of the resolved visitor</li>
 *   <li>the generated {@code equals}/{@code hashCode} contract</li>
 * </ul>
 */
public class VisitorSelectorTest {

    /**
     * Creates a stubbed context provider which always reports the given FHIR version.
     *
     * @param fhirVersion the FHIR version to report, may be {@code null} for an empty {@link Optional}
     * @return a new context provider
     */
    private static IContextProvider createContextProvider(final FhirVersionEnum fhirVersion) {
        final IContextProvider result = Mockito.mock(IContextProvider.class);
        if (fhirVersion == null) {
            when(result.getFhirVersion()).thenReturn(Optional.empty());
        } else {
            when(result.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
        }
        return result;
    }

    /**
     * @return the first FHIR version which is not supported by {@link VisitorSelector}
     */
    private static FhirVersionEnum firstUnsupportedFhirVersion() {
        for (final FhirVersionEnum candidate : FhirVersionEnum.values()) {
            if (candidate != FhirVersionEnum.R4
                    && candidate != FhirVersionEnum.R4B
                    && candidate != FhirVersionEnum.R5) {
                return candidate;
            }
        }
        throw new AssertionError("FhirVersionEnum does not contain an unsupported version");
    }

    /**
     * Invokes {@link VisitorSelector#visit(IBaseResource, IDependencyCollector)} and reports
     * whether the release independent selector was able to resolve a release dependent visitor.
     *
     * <p>The behaviour of the release dependent visitor for {@code null} arguments is out of scope
     * here, therefore any exception which is not an {@link UnsupportedFHIRVersionException} proves
     * that the delegation happened.</p>
     *
     * @param selector the selector to use
     */
    private static void invokeVisit(final VisitorSelector selector) {
        try {
            selector.visit(null, null);
        } catch (final UnsupportedFHIRVersionException e) {
            throw e;
        } catch (final DependencyException e) {
            // the release dependent visitor has been reached and rejected the arguments
        } catch (final RuntimeException e) {
            // the release dependent visitor has been reached and rejected the arguments
        }
    }

    @Test
    public void testSelectorIsADependencyResourceVisitor() {
        final VisitorSelector selector = new VisitorSelector(createContextProvider(FhirVersionEnum.R4));

        assertNotNull(selector);
        assertTrue("VisitorSelector must implement IDependencyResourceVisitor",
                selector instanceof IDependencyResourceVisitor);
    }

    @Test
    public void testConstructorDoesNotResolveFhirVersion() {
        final IContextProvider contextProvider = createContextProvider(FhirVersionEnum.R4);

        final VisitorSelector selector = new VisitorSelector(contextProvider);

        assertNotNull(selector);
        verify(contextProvider, never()).getFhirVersion();
    }

    @Test
    public void testVisitWithEmptyOptionalThrowsNoSuchElementException() {
        final IContextProvider contextProvider = createContextProvider(null);
        final VisitorSelector selector = new VisitorSelector(contextProvider);

        try {
            selector.visit(null, null);
            fail("Expected a NoSuchElementException when no FHIR version is available");
        } catch (final NoSuchElementException e) {
            verify(contextProvider, times(1)).getFhirVersion();
        } catch (final DependencyException e) {
            fail("Did not expect a " + DependencyException.class.getSimpleName());
        }
    }

    @Test
    public void testVisitWithUnsupportedFhirVersionThrowsUnsupportedFhirVersionException() {
        final FhirVersionEnum unsupported = firstUnsupportedFhirVersion();
        final IContextProvider contextProvider = createContextProvider(unsupported);
        final VisitorSelector selector = new VisitorSelector(contextProvider);

        try {
            selector.visit(null, null);
            fail("Expected an " + UnsupportedFHIRVersionException.class.getSimpleName()
                    + " for " + unsupported);
        } catch (final UnsupportedFHIRVersionException e) {
            verify(contextProvider, times(1)).getFhirVersion();
        } catch (final DependencyException e) {
            fail("Did not expect a " + DependencyException.class.getSimpleName());
        }
    }

    @Test
    public void testUnsupportedFhirVersionIsReEvaluatedOnEveryCall() {
        final FhirVersionEnum unsupported = firstUnsupportedFhirVersion();
        final IContextProvider contextProvider = createContextProvider(unsupported);
        final VisitorSelector selector = new VisitorSelector(contextProvider);

        for (int i = 0; i < 2; i++) {
            try {
                selector.visit(null, null);
                fail("Expected an " + UnsupportedFHIRVersionException.class.getSimpleName()
                        + " for " + unsupported);
            } catch (final UnsupportedFHIRVersionException e) {
                // expected
            } catch (final DependencyException e) {
                fail("Did not expect a " + DependencyException.class.getSimpleName());
            }
        }

        // a failed resolution is not memoized
        verify(contextProvider, times(2)).getFhirVersion();
    }

    @Test
    public void testVisitDelegatesForR4() {
        final IContextProvider contextProvider = createContextProvider(FhirVersionEnum.R4);
        final VisitorSelector selector = new VisitorSelector(contextProvider);

        invokeVisit(selector);

        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    public void testVisitDelegatesForR4B() {
        final IContextProvider contextProvider = createContextProvider(FhirVersionEnum.R4B);
        final VisitorSelector selector = new VisitorSelector(contextProvider);

        invokeVisit(selector);

        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    public void testVisitDelegatesForR5() {
        final IContextProvider contextProvider = createContextProvider(FhirVersionEnum.R5);
        final VisitorSelector selector = new VisitorSelector(contextProvider);

        invokeVisit(selector);

        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    public void testResolvedVisitorIsMemoized() {
        final IContextProvider contextProvider = createContextProvider(FhirVersionEnum.R4);
        final VisitorSelector selector = new VisitorSelector(contextProvider);

        invokeVisit(selector);
        invokeVisit(selector);
        invokeVisit(selector);

        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    public void testResolvedVisitorIsNotAffectedByLaterVersionChanges() {
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        when(contextProvider.getFhirVersion())
                .thenReturn(Optional.of(FhirVersionEnum.R4))
                .thenReturn(Optional.of(FhirVersionEnum.R5));
        final VisitorSelector selector = new VisitorSelector(contextProvider);

        invokeVisit(selector);
        invokeVisit(selector);

        // the first resolution is cached, therefore the second value is never read
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    public void testEqualsAndHashCode() {
        final IContextProvider contextProvider = createContextProvider(FhirVersionEnum.R4);
        final VisitorSelector selector = new VisitorSelector(contextProvider);

        assertEquals(selector, selector);
        assertEquals(selector.hashCode(), selector.hashCode());

        assertNotEquals(selector, null);
        assertNotEquals(selector, new Object());
        assertFalse(selector.equals("not a selector"));

        final VisitorSelector other = new VisitorSelector(createContextProvider(FhirVersionEnum.R5));
        assertNotEquals(selector, other);
    }
}
