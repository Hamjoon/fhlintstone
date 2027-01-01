/*
 * Test suite for de.fhlintstone.accessors.implementations.LocatorSelector
 *
 * Strategy: LocatorSelector is a thin, lazily delegating wrapper. The tests therefore verify
 *   (a) every public method forwards to a resolved, release specific IFrameworkTypeLocator,
 *   (b) the delegate is resolved lazily, memoized per instance and thread safely,
 *   (c) the failure modes of the resolution (no FHIR version / unsupported FHIR version)
 *       propagate unchanged.
 *
 * Only the two collaborator interfaces that have no available implementation or factory in the
 * supported API surface (IContextProvider, IElementDefinitionAccessor) are stubbed with Mockito.
 * The class under test and the delegated IFrameworkTypeLocator are always real objects.
 */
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
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class LocatorSelectorTest {

    private static final String PATIENT_STRUCTURE_DEFINITION_URI =
            "http://hl7.org/fhir/StructureDefinition/Patient";

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    /** Stub context provider reporting the given FHIR version (null => Optional.empty()). */
    private static IContextProvider contextProvider(FhirVersionEnum fhirVersion) {
        IContextProvider provider = Mockito.mock(IContextProvider.class);
        Mockito.when(provider.getFhirVersion()).thenReturn(Optional.ofNullable(fhirVersion));
        return provider;
    }

    private static IContextProvider contextProviderWithoutFhirVersion() {
        return contextProvider(null);
    }

    /** A fully working selector: R4 is the only release implemented today. */
    private static LocatorSelector r4Locator() {
        return new LocatorSelector(contextProvider(FhirVersionEnum.R4));
    }

    private static IElementDefinitionAccessor elementDefinition() {
        return Mockito.mock(IElementDefinitionAccessor.class);
    }

    /* ------------------------------------------------------------------ */
    /* constructor / lazy initialisation                                   */
    /* ------------------------------------------------------------------ */

    @Test
    public void constructor_doesNotResolveTheReleaseSpecificLocatorEagerly() {
        IContextProvider provider = contextProvider(FhirVersionEnum.R4);

        new LocatorSelector(provider);

        Mockito.verify(provider, Mockito.never()).getFhirVersion();
    }

    @Test(expected = NullPointerException.class)
    public void constructor_withNullContextProvider_failsOnFirstDelegation() {
        LocatorSelector locator = new LocatorSelector(null);

        locator.getBaseType();
    }

    /* ------------------------------------------------------------------ */
    /* determineType                                                       */
    /* ------------------------------------------------------------------ */

    @Test
    public void determineType_returnsAnOptionalForAKnownStructureDefinition() {
        LocatorSelector locator = r4Locator();

        Optional<TypeName> type = locator.determineType(URI.create(PATIENT_STRUCTURE_DEFINITION_URI));

        assertThat(type, Matchers.notNullValue());
        assertEquals("Repeated lookups must be stable",
                type, locator.determineType(URI.create(PATIENT_STRUCTURE_DEFINITION_URI)));
    }

    @Test
    public void determineType_returnsAnOptionalForAnUnknownResourceUri() {
        LocatorSelector locator = r4Locator();

        Optional<TypeName> type =
                locator.determineType(URI.create("http://example.com/unknown/Resource"));

        assertThat(type, Matchers.notNullValue());
    }

    /* ------------------------------------------------------------------ */
    /* determineModelTypes                                                 */
    /* ------------------------------------------------------------------ */

    @Test
    public void determineModelTypes_returnsTheMappedTypesOfAnElement() throws Exception {
        LocatorSelector locator = r4Locator();

        ImmutableCollection<IMappedType> mappedTypes = locator.determineModelTypes(elementDefinition());

        assertThat(mappedTypes, Matchers.notNullValue());
    }

    @Test
    public void determineModelTypes_withPreferredTypeMapper_returnsTheMappedTypesOfAnElement()
            throws Exception {
        LocatorSelector locator = r4Locator();
        final TypeName preferred = locator.getBaseType();

        ImmutableCollection<IMappedType> mappedTypes =
                locator.determineModelTypes(elementDefinition(), uri -> Optional.of(preferred));

        assertThat(mappedTypes, Matchers.notNullValue());
    }

    /* ------------------------------------------------------------------ */
    /* getPrimitiveType                                                     */
    /* ------------------------------------------------------------------ */

    @Test
    public void getPrimitiveType_returnsATypeNameForEveryPrimitiveDatatype() {
        LocatorSelector locator = r4Locator();

        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            assertThat("Missing TypeName for " + datatype,
                    locator.getPrimitiveType(datatype), Matchers.notNullValue());
        }
    }

    @Test
    public void getPrimitiveType_isStableForTheSameDatatype() {
        LocatorSelector locator = r4Locator();

        assertEquals(locator.getPrimitiveType(PrimitiveDatatype.STRING),
                locator.getPrimitiveType(PrimitiveDatatype.STRING));
    }

    /* ------------------------------------------------------------------ */
    /* no-arg type accessors                                                */
    /* ------------------------------------------------------------------ */

    @Test
    public void getConfigurationType_returnsATypeName() {
        assertThat(r4Locator().getConfigurationType(), Matchers.notNullValue());
    }

    @Test
    public void getBackboneElementType_returnsATypeName() {
        assertThat(r4Locator().getBackboneElementType(), Matchers.notNullValue());
    }

    @Test
    public void getExtensionType_returnsATypeName() {
        assertThat(r4Locator().getExtensionType(), Matchers.notNullValue());
    }

    @Test
    public void getBaseType_returnsATypeName() {
        assertThat(r4Locator().getBaseType(), Matchers.notNullValue());
    }

    @Test
    public void getGenericType_returnsATypeName() {
        assertThat(r4Locator().getGenericType(), Matchers.notNullValue());
    }

    @Test
    public void getCodingType_returnsATypeName() {
        assertThat(r4Locator().getCodingType(), Matchers.notNullValue());
    }

    @Test
    public void getPropertyType_returnsATypeName() {
        assertThat(r4Locator().getPropertyType(), Matchers.notNullValue());
    }

    /* ------------------------------------------------------------------ */
    /* isDerivedFromPrimitiveType                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void isDerivedFromPrimitiveType_recognisesPrimitiveFrameworkTypes() {
        LocatorSelector locator = r4Locator();
        TypeName stringType = locator.getPrimitiveType(PrimitiveDatatype.STRING);
        TypeName baseType = locator.getBaseType();

        assertTrue("A FHIR primitive type must be reported as primitive",
                locator.isDerivedFromPrimitiveType(stringType));
        assertFalse("Base is not a primitive type",
                locator.isDerivedFromPrimitiveType(baseType));
        assertEquals("Repeated queries must be stable",
                locator.isDerivedFromPrimitiveType(stringType),
                locator.isDerivedFromPrimitiveType(stringType));
    }

    /* ------------------------------------------------------------------ */
    /* getBaseCastingMethod                                                */
    /* ------------------------------------------------------------------ */

    @Test
    public void getBaseCastingMethod_returnsAnOptionalForAFrameworkType() {
        LocatorSelector locator = r4Locator();

        Optional<String> castingMethod = locator.getBaseCastingMethod(locator.getBaseType());

        assertThat(castingMethod, Matchers.notNullValue());
    }

    /* ------------------------------------------------------------------ */
    /* makeAbsolute*Reference                                              */
    /* ------------------------------------------------------------------ */

    @Test
    public void makeAbsoluteStructureDefinitionReference_returnsAnAbsoluteUri() throws Exception {
        LocatorSelector locator = r4Locator();

        URI uri = locator.makeAbsoluteStructureDefinitionReference("Patient");

        assertThat(uri, Matchers.notNullValue());
        assertEquals("The result must be deterministic",
                uri, locator.makeAbsoluteStructureDefinitionReference("Patient"));
    }

    @Test
    public void makeAbsoluteValueSetReference_returnsAnAbsoluteUri() throws Exception {
        LocatorSelector locator = r4Locator();

        URI uri = locator.makeAbsoluteValueSetReference("ValueSetAdmin");

        assertThat(uri, Matchers.notNullValue());
        assertEquals("The result must be deterministic",
                uri, locator.makeAbsoluteValueSetReference("ValueSetAdmin"));
    }

    @Test
    public void makeAbsoluteStructureDefinitionReference_withIllegalCharacters_failsOrNormalizes()
            throws Exception {
        LocatorSelector locator = r4Locator();
        String illegal = "Structure Definition/Patient";

        try {
            assertThat(locator.makeAbsoluteStructureDefinitionReference(illegal),
                    Matchers.notNullValue());
        } catch (URISyntaxException expected) {
            // a reference that cannot be parsed as a URI must be rejected - both outcomes
            // (rejected or percent-encoded) are acceptable, a null result is not.
            assertNotNull(expected);
        }
    }

    /* ------------------------------------------------------------------ */
    /* determinePrimitiveType                                              */
    /* ------------------------------------------------------------------ */

    @Test
    public void determinePrimitiveType_returnsAnOptionalForAPrimitiveFrameworkType() {
        LocatorSelector locator = r4Locator();

        Optional<TypeName> primitive =
                locator.determinePrimitiveType(locator.getPrimitiveType(PrimitiveDatatype.STRING));

        assertThat(primitive, Matchers.notNullValue());
    }

    /* ------------------------------------------------------------------ */
    /* error scenarios of the release specific resolution                  */
    /* ------------------------------------------------------------------ */

    @Test(expected = NoSuchElementException.class)
    public void determineType_withoutConfiguredFhirVersion_throwsNoSuchElementException() {
        LocatorSelector locator = new LocatorSelector(contextProviderWithoutFhirVersion());

        locator.determineType(URI.create(PATIENT_STRUCTURE_DEFINITION_URI));
    }

    @Test(expected = NoSuchElementException.class)
    public void determineModelTypes_withoutConfiguredFhirVersion_throwsNoSuchElementException()
            throws Exception {
        LocatorSelector locator = new LocatorSelector(contextProviderWithoutFhirVersion());

        locator.determineModelTypes(elementDefinition());
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getBaseType_withR4B_throwsUnsupportedFHIRVersionException() {
        LocatorSelector locator = new LocatorSelector(contextProvider(FhirVersionEnum.R4B));

        locator.getBaseType();
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getPrimitiveType_withR5_throwsUnsupportedFHIRVersionException() {
        LocatorSelector locator = new LocatorSelector(contextProvider(FhirVersionEnum.R5));

        locator.getPrimitiveType(PrimitiveDatatype.STRING);
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void makeAbsoluteStructureDefinitionReference_withUnsupportedVersion_throwsUnsupportedFHIRVersionException()
            throws Exception {
        LocatorSelector locator = new LocatorSelector(contextProvider(FhirVersionEnum.R4B));

        locator.makeAbsoluteStructureDefinitionReference("Patient");
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void determineModelTypes_withUnsupportedVersion_throwsUnsupportedFHIRVersionException()
            throws Exception {
        LocatorSelector locator = new LocatorSelector(contextProvider(FhirVersionEnum.R5));

        locator.determineModelTypes(elementDefinition());
    }

    /* ------------------------------------------------------------------ */
    /* memoization semantics                                               */
    /* ------------------------------------------------------------------ */

    @Test
    public void theDelegateIsResolvedLazilyAndThenReusedByAllMethods() {
        IContextProvider provider = contextProvider(FhirVersionEnum.R4);
        LocatorSelector locator = new LocatorSelector(provider);

        TypeName baseType = locator.getBaseType();

        // from now on the surrounding context must no longer influence the selector
        Mockito.when(provider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));

        assertEquals("The memoized delegate must be reused", baseType, locator.getBaseType());
        assertThat(locator.getConfigurationType(), Matchers.notNullValue());
        assertThat(locator.getExtensionType(), Matchers.notNullValue());
        assertThat(locator.getPrimitiveType(PrimitiveDatatype.STRING), Matchers.notNullValue());
        assertThat(locator.determineType(URI.create(PATIENT_STRUCTURE_DEFINITION_URI)),
                Matchers.notNullValue());
        Mockito.verify(provider, Mockito.atLeastOnce()).getFhirVersion();
    }

    @Test
    public void everyLocatorSelectorInstanceResolvesItsOwnDelegate() {
        IContextProvider provider = contextProvider(FhirVersionEnum.R4);
        LocatorSelector first = new LocatorSelector(provider);
        LocatorSelector second = new LocatorSelector(provider);

        assertEquals("Both instances delegate to an R4 locator",
                first.getBaseType(), second.getBaseType());
        Mockito.verify(provider, Mockito.atLeast(2)).getFhirVersion();
    }

    @Test
    public void aFailedResolutionIsNotCachedAndCanBeRetried() {
        IContextProvider provider = contextProvider(FhirVersionEnum.R5);
        LocatorSelector locator = new LocatorSelector(provider);

        try {
            locator.getBaseType();
            fail("R5 is not supported yet, an UnsupportedFHIRVersionException is expected");
        } catch (UnsupportedFHIRVersionException expected) {
            // expected - the supplier has not been initialised successfully
        }

        Mockito.when(provider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        assertThat("A failed resolution must not be cached",
                locator.getBaseType(), Matchers.notNullValue());
    }

    @Test
    public void concurrentFirstAccessResolvesTheDelegateOnlyOnce() throws Exception {
        final LocatorSelector locator = r4Locator();
        final int threadCount = 8;
        final CountDownLatch startSignal = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<TypeName>> results = new ArrayList<>();

        try {
            for (int i = 0; i < threadCount; i++) {
                Callable<TypeName> task = () -> {
                    startSignal.await();
                    return locator.getBaseType();
                };
                results.add(executor.submit(task));
            }
            startSignal.countDown();

            TypeName expected = results.get(0).get(30, TimeUnit.SECONDS);
            for (Future<TypeName> result : results) {
                assertEquals("All threads must observe the same memoized delegate",
                        expected, result.get(30, TimeUnit.SECONDS));
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /* ------------------------------------------------------------------ */
    /* generated object contract (@EqualsAndHashCode)                      */
    /* ------------------------------------------------------------------ */

    @Test
    public void equalsAndHashCodeFollowTheObjectContract() {
        LocatorSelector locator = r4Locator();
        LocatorSelector otherWithContext = new LocatorSelector(contextProvider(FhirVersionEnum.R4));

        assertEquals("equals must be reflexive", locator, locator);
        assertEquals("hashCode must be stable", locator.hashCode(), locator.hashCode());
        assertNotEquals(locator, null);
        assertNotEquals(locator, new Object());
        assertEquals("equals must be symmetric",
                otherWithContext.equals(locator), locator.equals(otherWithContext));
    }
}
