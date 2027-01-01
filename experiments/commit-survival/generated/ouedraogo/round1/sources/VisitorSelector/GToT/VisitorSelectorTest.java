/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * JUnit 4 tests for {@link VisitorSelector}.
 *
 * <p>The class under test is always a real {@code VisitorSelector} instance. Only the collaborators
 * that cannot be instantiated from the available API surface ({@link IContextProvider},
 * {@link IDependencyCollector}) and the HAPI {@link IBaseResource} placeholder are supplied by
 * Mockito; they act purely as inert data source / data sink.</p>
 */
public class VisitorSelectorTest {

    /** The FHIR versions handled by the explicit branches of the memoizing supplier. */
    private static final FhirVersionEnum R4 = FhirVersionEnum.R4;
    private static final FhirVersionEnum R4B = FhirVersionEnum.R4B;
    private static final FhirVersionEnum R5 = FhirVersionEnum.R5;

    /** A version that exists in {@link FhirVersionEnum} but is not supported by the switch. */
    private static final FhirVersionEnum UNSUPPORTED = FhirVersionEnum.DSTU2;

    // ------------------------------------------------------------------
    // Fixtures / helpers
    // ------------------------------------------------------------------

    private static IContextProvider contextProviderReturning(Optional<FhirVersionEnum> version) {
        final IContextProvider provider = Mockito.mock(IContextProvider.class);
        Mockito.when(provider.getFhirVersion()).thenReturn(version);
        return provider;
    }

    private static IContextProvider contextProviderReturning(FhirVersionEnum version) {
        return contextProviderReturning(Optional.of(version));
    }

    private static IBaseResource anyResource() {
        return Mockito.mock(IBaseResource.class);
    }

    private static IDependencyCollector anyCollector() {
        return Mockito.mock(IDependencyCollector.class);
    }

    /**
     * Invokes {@link VisitorSelector#visit(IBaseResource, IDependencyCollector)} while tolerating a
     * {@link DependencyException} raised by the release dependent delegate. Such an exception says
     * nothing about the selector: the delegate is fed a placeholder resource here. The selector's own
     * failure signals ({@link UnsupportedFHIRVersionException}, {@link NoSuchElementException}) are
     * deliberately <b>not</b> swallowed, they propagate out of this helper.
     */
    private static void visitToleratingDelegateReactions(final VisitorSelector selector,
                                                         final IBaseResource resource,
                                                         final IDependencyCollector collector)
            throws DependencyException {
        try {
            selector.visit(resource, collector);
        } catch (DependencyException ignored) {
            // Intentionally ignored - see javadoc.
        }
    }

    /** Asserts that the given supported version is resolved and used exactly once. */
    private static void assertVisitorIsSelectedFor(final FhirVersionEnum version) throws DependencyException {
        final IContextProvider provider = contextProviderReturning(version);
        final VisitorSelector selector = new VisitorSelector(provider);

        visitToleratingDelegateReactions(selector, anyResource(), anyCollector());

        Mockito.verify(provider).getFhirVersion();
        Mockito.verifyNoMoreInteractions(provider);
    }

    // ------------------------------------------------------------------
    // VisitorSelector(IContextProvider) - construction and laziness (E6)
    // ------------------------------------------------------------------

    @Test
    public void testConstructorDefersVersionLookup() {
        final IContextProvider provider = contextProviderReturning(R4);

        final VisitorSelector selector = new VisitorSelector(provider);

        assertThat(selector, Matchers.notNullValue());
        assertNotNull(selector);
        // The release dependent implementation is created at the latest possible point in time.
        Mockito.verify(provider, Mockito.never()).getFhirVersion();
    }

    // ------------------------------------------------------------------
    // visit(...) - supported versions (basic functionality, one test per branch)
    // ------------------------------------------------------------------

    @Test
    public void testVisitSelectsTheR4Visitor() throws DependencyException {
        assertVisitorIsSelectedFor(R4);
    }

    @Test
    public void testVisitSelectsTheR4BVisitor() throws DependencyException {
        assertVisitorIsSelectedFor(R4B);
    }

    @Test
    public void testVisitSelectsTheR5Visitor() throws DependencyException {
        assertVisitorIsSelectedFor(R5);
    }

    // ------------------------------------------------------------------
    // visit(...) - error scenario: no FHIR version available (E1)
    // ------------------------------------------------------------------

    @Test
    public void testVisitFailsWhenFhirVersionIsUnknown() throws DependencyException {
        final IContextProvider provider = contextProviderReturning(Optional.<FhirVersionEnum>empty());
        final VisitorSelector selector = new VisitorSelector(provider);

        try {
            selector.visit(anyResource(), anyCollector());
            fail("Expected a NoSuchElementException because Supplier.orElseThrow() found no FHIR version");
        } catch (NoSuchElementException expected) {
            // Optional.orElseThrow() without arguments - NOT an UnsupportedFHIRVersionException.
            assertThat(expected, Matchers.notNullValue());
        }

        Mockito.verify(provider).getFhirVersion();
        Mockito.verifyNoMoreInteractions(provider);
    }

    // ------------------------------------------------------------------
    // visit(...) - error scenario: version not handled by the switch (E2)
    // ------------------------------------------------------------------

    @Test
    public void testVisitRejectsUnsupportedFhirVersion() throws DependencyException {
        final IContextProvider provider = contextProviderReturning(UNSUPPORTED);
        final VisitorSelector selector = new VisitorSelector(provider);

        try {
            selector.visit(anyResource(), anyCollector());
            fail("Expected an UnsupportedFHIRVersionException for " + UNSUPPORTED);
        } catch (UnsupportedFHIRVersionException expected) {
            // Unchecked, therefore it escapes visit(...) although only DependencyException is declared.
            // The exact message text is an implementation detail of the exception and is not asserted.
            assertThat(expected, Matchers.instanceOf(UnsupportedFHIRVersionException.class));
        }

        Mockito.verify(provider).getFhirVersion();
        Mockito.verifyNoMoreInteractions(provider);
    }

    // ------------------------------------------------------------------
    // visit(...) - error scenario: no argument validation (E3)
    // ------------------------------------------------------------------

    @Test
    public void testVisitWithoutContextProviderFails() throws DependencyException {
        final VisitorSelector selector = new VisitorSelector(null);
        assertThat(selector, Matchers.notNullValue());

        try {
            selector.visit(anyResource(), anyCollector());
            fail("Expected a NullPointerException because the selector performs no argument validation");
        } catch (NullPointerException expected) {
            // getContextProvider() returns null -> dereferencing fails inside the supplier.
        }
    }

    // ------------------------------------------------------------------
    // visit(...) - memoization of a successful resolution (E4)
    // ------------------------------------------------------------------

    @Test
    public void testSuccessfulResolutionIsMemoized() throws DependencyException {
        final IContextProvider provider = contextProviderReturning(R4);
        final VisitorSelector selector = new VisitorSelector(provider);
        final IBaseResource resource = anyResource();
        final IDependencyCollector collector = anyCollector();

        visitToleratingDelegateReactions(selector, resource, collector);
        visitToleratingDelegateReactions(selector, resource, collector);

        // The supplier is memoized: the version is looked up exactly once.
        Mockito.verify(provider, Mockito.times(1)).getFhirVersion();

        // Even a changed environment must not re-trigger the release dependent lookup.
        Mockito.when(provider.getFhirVersion()).thenReturn(Optional.of(UNSUPPORTED));
        visitToleratingDelegateReactions(selector, resource, collector);

        Mockito.verify(provider, Mockito.times(1)).getFhirVersion();
    }

    // ------------------------------------------------------------------
    // visit(...) - failed resolutions are not cached, the selector recovers (E5)
    // ------------------------------------------------------------------

    @Test
    public void testFailedResolutionIsNotMemoized() throws DependencyException {
        final IContextProvider provider = Mockito.mock(IContextProvider.class);
        Mockito.when(provider.getFhirVersion()).thenReturn(Optional.of(UNSUPPORTED));
        final VisitorSelector selector = new VisitorSelector(provider);
        final IBaseResource resource = anyResource();
        final IDependencyCollector collector = anyCollector();

        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                selector.visit(resource, collector);
                fail("Expected an UnsupportedFHIRVersionException on attempt " + attempt);
            } catch (UnsupportedFHIRVersionException expected) {
                // expected on every attempt
            }
        }

        // Suppliers.memoize() caches values only, so the lookup is repeated after a failure.
        Mockito.verify(provider, Mockito.times(2)).getFhirVersion();

        // As soon as a supported version is reported the selector recovers without recreation.
        Mockito.when(provider.getFhirVersion()).thenReturn(Optional.of(R5));
        visitToleratingDelegateReactions(selector, resource, collector);

        Mockito.verify(provider, Mockito.times(3)).getFhirVersion();
    }

    // ------------------------------------------------------------------
    // equals(Object) / hashCode() / toString() - generated by @EqualsAndHashCode (E7)
    // ------------------------------------------------------------------

    @Test
    public void testEqualityIsBasedOnContextProvider() {
        final IContextProvider shared = contextProviderReturning(R4);
        final VisitorSelector left = new VisitorSelector(shared);
        final VisitorSelector rightSameProvider = new VisitorSelector(shared);
        final VisitorSelector rightOtherProvider =
                new VisitorSelector(contextProviderReturning(R5));

        assertEquals(left, left);
        assertEquals(left, rightSameProvider);
        assertEquals(rightSameProvider, left);
        assertEquals(left.hashCode(), rightSameProvider.hashCode());

        assertNotEquals(left, rightOtherProvider);
        assertNotEquals(left, null);
        assertFalse(left.equals(new Object()));

        assertThat(left.toString(), Matchers.containsString("VisitorSelector"));
    }
}
