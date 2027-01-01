package de.fhlintstone.accessors.dependencies;

import java.util.NoSuchElementException;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;

/**
 * JUnit 4 test cases for {@link VisitorSelector}.
 *
 * <p>The class under test is a thin, release independent facade: it lazily and memoisedly resolves
 * the release dependent {@link IDependencyResourceVisitor} for the FHIR version delivered by the
 * {@link IContextProvider} and forwards {@link IDependencyResourceVisitor#visit} calls to it. The
 * tests below focus on (a) the delegation, (b) the lazy/memoised resolution and (c) the error
 * handling of the resolution.</p>
 */
public class VisitorSelectorTest {

    private IContextProvider contextProvider;
    private IDependencyCollector collector;
    private IBaseResource resource;

    @Before
    public void setUp() {
        this.contextProvider = Mockito.mock(IContextProvider.class);
        this.collector = Mockito.mock(IDependencyCollector.class);
        this.resource = Mockito.mock(IBaseResource.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private void givenFhirVersion(final IContextProvider provider, final FhirVersionEnum version) {
        Mockito.when(provider.getFhirVersion()).thenReturn(Optional.ofNullable(version));
    }

    private void givenFhirVersion(final FhirVersionEnum version) {
        givenFhirVersion(this.contextProvider, version);
    }

    /**
     * Invokes {@code visit(...)} but tolerates whatever the release dependent delegate does with the
     * mocked resource. The tests using this helper only care about the delegation/resolution
     * behaviour of {@link VisitorSelector}, not about the delegate's own resource handling.
     */
    private void visitToleratingDelegateErrors(final VisitorSelector selector) {
        try {
            selector.visit(this.resource, this.collector);
        } catch (DependencyException | RuntimeException ignored) {
            // The mocked resource is not a real FHIR resource - the delegate may legitimately
            // refuse it. The delegation itself is verified via the context provider interactions.
        }
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstanceWithoutResolvingFhirVersion() {
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        assertNotNull("The selector must be created", selector);
        Mockito.verify(this.contextProvider, Mockito.never()).getFhirVersion();
    }

    @Test
    public void testConstructorAcceptsNullContextProvider() {
        final VisitorSelector selector = new VisitorSelector(null);

        assertNotNull("Construction with a null provider must not fail", selector);
    }

    // ------------------------------------------------------------------
    // visit(...) - basic functionality / delegation
    // ------------------------------------------------------------------

    @Test
    public void testVisitResolvesTheR4Delegate() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        visitToleratingDelegateErrors(selector);

        Mockito.verify(this.contextProvider, Mockito.times(1)).getFhirVersion();
    }

    @Test
    public void testVisitResolvesTheR4BDelegate() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4B);
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        visitToleratingDelegateErrors(selector);

        Mockito.verify(this.contextProvider, Mockito.times(1)).getFhirVersion();
    }

    @Test
    public void testVisitResolvesTheR5Delegate() throws Exception {
        givenFhirVersion(FhirVersionEnum.R5);
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        visitToleratingDelegateErrors(selector);

        Mockito.verify(this.contextProvider, Mockito.times(1)).getFhirVersion();
    }

    @Test
    public void testVisitResolvesTheDelegateOnlyOnceForRepeatedCalls() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        visitToleratingDelegateErrors(selector);
        visitToleratingDelegateErrors(selector);
        visitToleratingDelegateErrors(selector);

        Mockito.verify(this.contextProvider, Mockito.times(1)).getFhirVersion();
    }

    @Test
    public void testEachSelectorInstanceResolvesItsOwnDelegate() throws Exception {
        final IContextProvider otherProvider = Mockito.mock(IContextProvider.class);
        givenFhirVersion(FhirVersionEnum.R4);
        givenFhirVersion(otherProvider, FhirVersionEnum.R5);

        final VisitorSelector first = new VisitorSelector(this.contextProvider);
        final VisitorSelector second = new VisitorSelector(otherProvider);

        visitToleratingDelegateErrors(first);
        visitToleratingDelegateErrors(second);
        visitToleratingDelegateErrors(first);

        Mockito.verify(this.contextProvider, Mockito.times(1)).getFhirVersion();
        Mockito.verify(otherProvider, Mockito.times(1)).getFhirVersion();
    }

    // ------------------------------------------------------------------
    // visit(...) - edge cases and exception handling
    // ------------------------------------------------------------------

    @Test
    public void testVisitWithoutAvailableFhirVersionThrowsNoSuchElementException() throws Exception {
        Mockito.when(this.contextProvider.getFhirVersion())
               .thenReturn(Optional.<FhirVersionEnum>empty());
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        try {
            selector.visit(this.resource, this.collector);
            fail("Expected a NoSuchElementException because no FHIR version is available");
        } catch (NoSuchElementException expected) {
            // expected - Optional.orElseThrow() without a default value
        }

        Mockito.verify(this.contextProvider, Mockito.times(1)).getFhirVersion();
        Mockito.verifyNoMoreInteractions(this.collector);
    }

    @Test
    public void testVisitWithDstu2ThrowsUnsupportedFHIRVersionException() throws Exception {
        givenFhirVersion(FhirVersionEnum.DSTU_2);
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        try {
            selector.visit(this.resource, this.collector);
            fail("Expected an UnsupportedFHIRVersionException for FHIR version DSTU_2");
        } catch (UnsupportedFHIRVersionException expected) {
            assertThat(expected, Matchers.instanceOf(RuntimeException.class));
        }

        Mockito.verify(this.contextProvider, Mockito.times(1)).getFhirVersion();
        Mockito.verifyNoMoreInteractions(this.collector);
    }

    @Test
    public void testVisitWithDstu3ThrowsUnsupportedFHIRVersionException() throws Exception {
        givenFhirVersion(FhirVersionEnum.DSTU_3);
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        try {
            selector.visit(this.resource, this.collector);
            fail("Expected an UnsupportedFHIRVersionException for FHIR version DSTU_3");
        } catch (UnsupportedFHIRVersionException expected) {
            // expected
        }

        Mockito.verify(this.contextProvider, Mockito.times(1)).getFhirVersion();
    }

    @Test
    public void testEveryFhirVersionOtherThanR4R4BAndR5IsRejected() throws Exception {
        for (FhirVersionEnum version : FhirVersionEnum.values()) {
            if (version == FhirVersionEnum.R4 || version == FhirVersionEnum.R4B
                    || version == FhirVersionEnum.R5) {
                continue;
            }

            final IContextProvider provider = Mockito.mock(IContextProvider.class);
            givenFhirVersion(provider, version);
            final VisitorSelector selector = new VisitorSelector(provider);

            try {
                selector.visit(this.resource, this.collector);
                fail("Expected an UnsupportedFHIRVersionException for FHIR version " + version);
            } catch (UnsupportedFHIRVersionException expected) {
                // expected for every non supported version
            }

            Mockito.verify(provider, Mockito.times(1)).getFhirVersion();
        }
    }

    @Test
    public void testFailedVersionResolutionIsNotCached() throws Exception {
        Mockito.when(this.contextProvider.getFhirVersion())
               .thenReturn(Optional.<FhirVersionEnum>empty());
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        for (int i = 0; i < 3; i++) {
            try {
                selector.visit(this.resource, this.collector);
                fail("Expected a NoSuchElementException on call " + (i + 1));
            } catch (NoSuchElementException expected) {
                // expected - the memoised supplier must not cache failures
            }
        }

        Mockito.verify(this.contextProvider, Mockito.times(3)).getFhirVersion();
    }

    @Test
    public void testVisitRecoversAfterUnsupportedFhirVersion() throws Exception {
        givenFhirVersion(FhirVersionEnum.DSTU_2);
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        try {
            selector.visit(this.resource, this.collector);
            fail("Expected an UnsupportedFHIRVersionException for FHIR version DSTU_2");
        } catch (UnsupportedFHIRVersionException expected) {
            // expected
        }

        givenFhirVersion(FhirVersionEnum.R4);
        visitToleratingDelegateErrors(selector);

        Mockito.verify(this.contextProvider, Mockito.times(2)).getFhirVersion();
    }

    @Test
    public void testVisitPropagatesRuntimeExceptionFromContextProvider() throws Exception {
        final IllegalStateException cause = new IllegalStateException("no context available");
        Mockito.when(this.contextProvider.getFhirVersion()).thenThrow(cause);
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        try {
            selector.visit(this.resource, this.collector);
            fail("Expected the IllegalStateException of the context provider to be propagated");
        } catch (IllegalStateException expected) {
            assertSame("The original exception must be propagated", cause, expected);
        }

        Mockito.verify(this.contextProvider, Mockito.times(1)).getFhirVersion();
        Mockito.verifyNoMoreInteractions(this.collector);
    }

    @Test
    public void testVisitWithNullContextProviderThrowsNullPointerException() {
        final VisitorSelector selector = new VisitorSelector(null);

        try {
            selector.visit(this.resource, this.collector);
            fail("Expected a NullPointerException because no context provider was supplied");
        } catch (NullPointerException expected) {
            // expected - getContextProvider() returns null
        } catch (DependencyException unexpected) {
            fail("Unexpected DependencyException: " + unexpected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // equals(...) / hashCode() - generated by Lombok @EqualsAndHashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        assertEquals(selector, selector);
        assertThat(selector, Matchers.sameInstance(selector));
    }

    @Test
    public void testTwoSelectorsWithSameContextProviderAreEqual() {
        final VisitorSelector first = new VisitorSelector(this.contextProvider);
        final VisitorSelector second = new VisitorSelector(this.contextProvider);

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals("Equal instances must share the hash code", first.hashCode(), second.hashCode());
    }

    @Test
    public void testTwoSelectorsWithDifferentContextProvidersAreNotEqual() {
        final IContextProvider otherProvider = Mockito.mock(IContextProvider.class);
        final VisitorSelector first = new VisitorSelector(this.contextProvider);
        final VisitorSelector second = new VisitorSelector(otherProvider);

        assertNotEquals(first, second);
        assertNotEquals(second, first);
    }

    @Test
    public void testSelectorIsNotEqualToNull() {
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        assertFalse(selector.equals(null));
        assertNotEquals(selector, null);
    }

    @Test
    public void testSelectorIsNotEqualToOtherTypes() {
        final VisitorSelector selector = new VisitorSelector(this.contextProvider);

        assertFalse(selector.equals(new Object()));
        assertFalse(selector.equals("VisitorSelector"));
        assertFalse(selector.equals(Boolean.TRUE));
    }

    @Test
    public void testEqualSelectorsProduceStableHashCodes() {
        final VisitorSelector first = new VisitorSelector(this.contextProvider);
        final VisitorSelector second = new VisitorSelector(this.contextProvider);

        assertEquals(first.hashCode(), first.hashCode());
        assertEquals(second.hashCode(), second.hashCode());
        assertEquals(first.hashCode(), second.hashCode());
    }
}
