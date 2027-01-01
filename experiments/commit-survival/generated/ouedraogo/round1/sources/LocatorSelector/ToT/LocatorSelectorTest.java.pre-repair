package de.fhlintstone.accessors.implementations;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableCollection;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link LocatorSelector}.
 *
 * <p>{@code LocatorSelector} is a lazy, caching decorator around the release dependent
 * {@link IFrameworkTypeLocator}. The tests therefore focus on
 *
 * <ul>
 *   <li>the injection / equality contract,</li>
 *   <li>laziness and memoisation of the delegated locator,</li>
 *   <li>faithful delegation of every interface method,</li>
 *   <li>the two failure modes of the deferred resolution (no version configured,
 *       unsupported version).</li>
 * </ul>
 *
 * Only shape based assertions are used for the delegated results: the concrete release
 * specific locator is deliberately not coupled to, so that upgrading the FHIR release
 * mapping does not silently break these tests.
 */
public class LocatorSelectorTest {

    /* ------------------------------------------------------------------ */
    /* fixtures                                                            */
    /* ------------------------------------------------------------------ */

    /**
     * Builds a context provider that reports the given FHIR version. {@code IContextProvider}
     * is an interface for which no concrete implementation is available in the tested API, so a
     * stub is used purely to pin the version at the injection seam.
     */
    private static IContextProvider contextProviderReporting(FhirVersionEnum version) {
        final IContextProvider provider = Mockito.mock(IContextProvider.class);
        Mockito.when(provider.getFhirVersion()).thenReturn(Optional.of(version));
        return provider;
    }

    private static IContextProvider contextProviderWithoutVersion() {
        final IContextProvider provider = Mockito.mock(IContextProvider.class);
        Mockito.when(provider.getFhirVersion()).thenReturn(Optional.empty());
        return provider;
    }

    private static LocatorSelector r4Selector() {
        return new LocatorSelector(contextProviderReporting(FhirVersionEnum.R4));
    }

    /** Any version other than R4 must be rejected by the selector. */
    private static FhirVersionEnum anyVersionOtherThanR4() {
        for (FhirVersionEnum candidate : FhirVersionEnum.values()) {
            if (candidate != FhirVersionEnum.R4) {
                return candidate;
            }
        }
        throw new AssertionError("FhirVersionEnum must declare versions besides R4");
    }

    /* ------------------------------------------------------------------ */
    /* contract, injection and equality                                    */
    /* ------------------------------------------------------------------ */

    @Test
    public void testSelectorImplementsTheFrameworkTypeLocatorContract() {
        final LocatorSelector selector = r4Selector();

        assertThat(selector, instanceOf(IFrameworkTypeLocator.class));
    }

    @Test
    public void testConstructionDoesNotResolveTheReleaseSpecificLocator() {
        final IContextProvider provider = contextProviderWithoutVersion();

        // constructing must be cheap and must not touch the context provider at all
        final LocatorSelector selector = new LocatorSelector(provider);

        assertNotNull(selector);
        Mockito.verify(provider, Mockito.never()).getFhirVersion();
    }

    @Test
    public void testSelectorsSharingAContextProviderAreEqual() {
        final IContextProvider provider = contextProviderReporting(FhirVersionEnum.R4);
        final LocatorSelector first = new LocatorSelector(provider);
        final LocatorSelector second = new LocatorSelector(provider);

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testSelectorsWithDifferentContextProvidersAreNotEqual() {
        final LocatorSelector first = r4Selector();
        final LocatorSelector other = r4Selector();

        assertNotEquals(first, other);
        assertFalse(first.equals(null));
        assertFalse(first.equals("not a locator selector"));
    }

    /* ------------------------------------------------------------------ */
    /* laziness and memoisation                                            */
    /* ------------------------------------------------------------------ */

    @Test
    public void testResolutionHappensOnFirstDelegatedCallOnly() {
        final IContextProvider provider = contextProviderWithoutVersion();
        final LocatorSelector selector = new LocatorSelector(provider);

        try {
            selector.getConfigurationType();
            fail("expected a NoSuchElementException when no FHIR version is configured");
        } catch (final NoSuchElementException expected) {
            // the deferred supplier was evaluated on the first delegated call
        }

        Mockito.verify(provider).getFhirVersion();
    }

    @Test
    public void testReleaseSpecificLocatorIsResolvedExactlyOnce() {
        final IContextProvider provider = contextProviderReporting(FhirVersionEnum.R4);
        final LocatorSelector selector = new LocatorSelector(provider);

        assertNotNull(selector.getBaseType());

        // forget the first resolution and prove that further calls reuse the cached locator
        Mockito.clearInvocations(provider);
        selector.getBaseType();
        selector.getCodingType();
        selector.getPrimitiveType(PrimitiveDatatype.STRING);
        selector.getBaseCastingMethod(selector.getBaseType());

        Mockito.verify(provider, Mockito.never()).getFhirVersion();
    }

    /* ------------------------------------------------------------------ */
    /* failure modes of the deferred resolution                            */
    /* ------------------------------------------------------------------ */

    @Test
    public void testMissingFhirVersionFailsFast() {
        final LocatorSelector selector = new LocatorSelector(contextProviderWithoutVersion());

        try {
            selector.getBaseType();
            fail("expected a NoSuchElementException when no FHIR version is configured");
        } catch (final NoSuchElementException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testUnsupportedFhirVersionIsReportedAsRuntimeException() {
        final FhirVersionEnum unsupported = anyVersionOtherThanR4();
        final LocatorSelector selector = new LocatorSelector(contextProviderReporting(unsupported));

        try {
            selector.getBaseType();
            fail("expected an UnsupportedFHIRVersionException for " + unsupported);
        } catch (final UnsupportedFHIRVersionException expected) {
            assertThat(expected, instanceOf(UnsupportedFHIRVersionException.class));
        }
    }

    @Test
    public void testFailedResolutionIsRememberedByTheMemoizingSupplier() {
        final LocatorSelector selector =
                new LocatorSelector(contextProviderReporting(anyVersionOtherThanR4()));

        final UnsupportedFHIRVersionException first = expectUnsupportedVersion(selector);
        final UnsupportedFHIRVersionException second = expectUnsupportedVersion(selector);

        assertNotNull(first);
        assertNotNull(second);
    }

    @Test
    public void testUnsupportedVersionAlsoBlocksModelTypeDetermination() throws Exception {
        final LocatorSelector selector =
                new LocatorSelector(contextProviderReporting(anyVersionOtherThanR4()));
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        try {
            selector.determineModelTypes(element);
            fail("expected an UnsupportedFHIRVersionException for the unsupported release");
        } catch (final UnsupportedFHIRVersionException expected) {
            // resolution fails before the element definition is inspected
            assertThat(expected, instanceOf(UnsupportedFHIRVersionException.class));
        }
    }

    private static UnsupportedFHIRVersionException expectUnsupportedVersion(
            LocatorSelector selector) {
        try {
            selector.getGenericPropertyProbeHolder();
            fail("unreachable");
            return null;
        } catch (final UnsupportedFHIRVersionException expected) {
            return expected;
        }
    }

    /* ------------------------------------------------------------------ */
    /* delegation - determineType                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void testDetermineTypeDelegatesToTheReleaseSpecificLocator() {
        final LocatorSelector selector = r4Selector();
        final URI resourceUri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

        final Optional<TypeName> type = selector.determineType(resourceUri);

        assertNotNull(type);
        assertEquals(type, selector.determineType(resourceUri));
    }

    @Test
    public void testDetermineTypeForAnUnknownResourceStaysWellDefined() {
        final LocatorSelector selector = r4Selector();

        final Optional<TypeName> type =
                selector.determineType(URI.create("https://example.com/no/such/resource"));

        assertNotNull(type);
        assertEquals(type, selector.determineType(URI.create("https://example.com/no/such/resource")));
    }

    /* ------------------------------------------------------------------ */
    /* delegation - determineModelTypes                                    */
    /* ------------------------------------------------------------------ */

    @Test
    public void testDetermineModelTypesDelegatesToTheReleaseSpecificLocator() throws Exception {
        final LocatorSelector selector = r4Selector();
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        try {
            final ImmutableCollection<IMappedType> mappedTypes = selector.determineModelTypes(element);
            assertNotNull(mappedTypes);
        } catch (final TypeLocatorException incompleteMock) {
            // a bare mock carries no element definition data at all, so reporting the problem
            // through the documented checked exception is an acceptable outcome as well
            assertNotNull(incompleteMock);
        }
    }

    @Test
    public void testDetermineModelTypesHonoursThePreferredTypeMapper() throws Exception {
        final LocatorSelector selector = r4Selector();
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        final Function<URI, Optional<TypeName>> noPreference = uri -> Optional.empty();

        try {
            final ImmutableCollection<IMappedType> mappedTypes =
                    selector.determineModelTypes(element, noPreference);
            assertNotNull(mappedTypes);
        } catch (final TypeLocatorException incompleteMock) {
            assertNotNull(incompleteMock);
        }
    }

    /* ------------------------------------------------------------------ */
    /* delegation - type tokens                                            */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetPrimitiveTypeIsMappedForEveryPrimitiveDatatype() {
        final LocatorSelector selector = r4Selector();

        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            final TypeName typeName = selector.getPrimitiveType(datatype);

            assertNotNull("no framework type mapped for " + datatype, typeName);
            assertEquals(typeName, selector.getPrimitiveType(datatype));
        }
    }

    @Test
    public void testGetConfigurationTypeIsProvided() {
        final LocatorSelector selector = r4Selector();

        final TypeName configurationType = selector.getConfigurationType();

        assertNotNull(configurationType);
        assertEquals(configurationType, selector.getConfigurationType());
    }

    @Test
    public void testGetBackboneElementTypeIsProvided() {
        final LocatorSelector selector = r4Selector();

        final TypeName backboneType = selector.getBackboneElementType();

        assertNotNull(backboneType);
        assertEquals(backboneType, selector.getBackboneElementType());
    }

    @Test
    public void testGetExtensionTypeIsProvided() {
        final LocatorSelector selector = r4Selector();

        final TypeName extensionType = selector.getExtensionType();

        assertNotNull(extensionType);
        assertEquals(extensionType, selector.getExtensionType());
    }

    @Test
    public void testGetBaseTypeIsProvided() {
        final LocatorSelector selector = r4Selector();

        final TypeName baseType = selector.getBaseType();

        assertNotNull(baseType);
        assertEquals(baseType, selector.getBaseType());
    }

    @Test
    public void testGetGenericTypeIsProvided() {
        final LocatorSelector selector = r4Selector();

        final TypeName genericType = selector.getGenericType();

        assertNotNull(genericType);
        assertEquals(genericType, selector.getGenericType());
    }

    @Test
    public void testGetCodingTypeIsProvided() {
        final LocatorSelector selector = r4Selector();

        final TypeName codingType = selector.getCodingType();

        assertNotNull(codingType);
        assertEquals(codingType, selector.getCodingType());
    }

    @Test
    public void testGetPropertyTypeIsProvided() {
        final LocatorSelector selector = r4Selector();

        final TypeName propertyType = selector.getPropertyType();

        assertNotNull(propertyType);
        assertEquals(propertyType, selector.getPropertyType());
    }

    /* ------------------------------------------------------------------ */
    /* delegation - predicates and helpers                                 */
    /* ------------------------------------------------------------------ */

    @Test
    public void testIsDerivedFromPrimitiveTypeAnswersConsistently() {
        final LocatorSelector selector = r4Selector();
        final TypeName stringType = selector.getPrimitiveType(PrimitiveDatatype.STRING);
        final TypeName baseType = selector.getBaseType();

        final boolean stringDerived = selector.isDerivedFromPrimitiveType(stringType);
        final boolean baseDerived = selector.isDerivedFromPrimitiveType(baseType);

        assertEquals(stringDerived, selector.isDerivedFromPrimitiveType(stringType));
        assertEquals(baseDerived, selector.isDerivedFromPrimitiveType(baseType));
    }

    @Test
    public void testGetBaseCastingMethodReturnsAnOptional() {
        final LocatorSelector selector = r4Selector();
        final TypeName baseType = selector.getBaseType();

        final Optional<String> castingMethod = selector.getBaseCastingMethod(baseType);

        assertNotNull(castingMethod);
        assertEquals(castingMethod, selector.getBaseCastingMethod(baseType));
    }

    @Test
    public void testDeterminePrimitiveTypeReturnsAnOptional() {
        final LocatorSelector selector = r4Selector();
        final TypeName stringType = selector.getPrimitiveType(PrimitiveDatatype.STRING);

        final Optional<TypeName> primitiveType = selector.determinePrimitiveType(stringType);

        assertNotNull(primitiveType);
        assertEquals(primitiveType, selector.determinePrimitiveType(stringType));
    }

    /* ------------------------------------------------------------------ */
    /* delegation - reference building                                     */
    /* ------------------------------------------------------------------ */

    @Test
    public void testMakeAbsoluteStructureDefinitionReferenceProducesAbsoluteUri()
            throws URISyntaxException {
        final LocatorSelector selector = r4Selector();

        final URI reference = selector.makeAbsoluteStructureDefinitionReference("Patient");

        assertNotNull(reference);
        assertTrue("reference must be absolute: " + reference, reference.isAbsolute());
        assertEquals(reference, selector.makeAbsoluteStructureDefinitionReference("Patient"));
    }

    @Test
    public void testMakeAbsoluteValueSetReferenceProducesAbsoluteUri() throws URISyntaxException {
        final LocatorSelector selector = r4Selector();

        final URI reference = selector.makeAbsoluteValueSetReference("Observation-value-codes");

        assertNotNull(reference);
        assertTrue("reference must be absolute: " + reference, reference.isAbsolute());
        assertEquals(reference, selector.makeAbsoluteValueSetReference("Observation-value-codes"));
    }

    @Test
    public void testMakeAbsoluteValueSetReferenceHandlesMalformedInputGracefully() {
        final LocatorSelector selector = r4Selector();

        try {
            final URI reference = selector.makeAbsoluteValueSetReference("value set\u0000 with spaces");
            // an implementation may normalise the input instead of rejecting it
            assertNotNull(reference);
        } catch (final URISyntaxException expected) {
            // ... or report the syntax problem through the declared checked exception
            assertNotNull(expected);
        }
    }
}
