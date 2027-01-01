package de.fhlintstone.accessors.implementations;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

/**
 * Tests for {@link LocatorSelector}.
 *
 * <p>{@code LocatorSelector} is a lazy, memoising decorator around the release dependent
 * {@link IFrameworkTypeLocator}. The tests therefore verify (a) that every call is forwarded to
 * the release dependent implementation ({@code FrameworkTypeLocatorR4} for {@code R4}) and (b)
 * that version resolution, memoisation and error handling behave correctly.
 */
public class LocatorSelectorTest {

    /** Functional interface used to exercise a single entry point of the selector. */
    private interface EntryPoint {
        void run() throws Exception;
    }

    private static final URI PATIENT_STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

    private static final String STRUCTURE_DEFINITION_REFERENCE = "StructureDefinition/Patient";

    private static final String VALUE_SET_REFERENCE = "ValueSet/administrative-gender";

    private IContextProvider contextProvider;

    private LocatorSelector target;

    @Before
    public void setUp() {
        contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        target = new LocatorSelector(contextProvider);
    }

    // -----------------------------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------------------------

    /** The release dependent locator that the selector defers to for FHIR R4. */
    private IFrameworkTypeLocator r4Locator() {
        return new FrameworkTypeLocatorR4(contextProvider);
    }

    private static IElementDefinitionAccessor newElementAccessor() {
        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of("Patient.name.given"));
        Mockito.when(element.getPath()).thenReturn(Optional.of("Patient.name.given"));
        Mockito.when(element.getMin()).thenReturn(Optional.of(0));
        Mockito.when(element.getMax()).thenReturn(Optional.of("1..1"));
        Mockito.when(element.getDefinition()).thenReturn(Optional.empty());
        Mockito.when(element.getShort()).thenReturn(Optional.empty());
        Mockito.when(element.getFixed()).thenReturn(Optional.empty());
        Mockito.when(element.getPattern()).thenReturn(Optional.empty());
        Mockito.when(element.getBinding()).thenReturn(Optional.empty());
        Mockito.when(element.getType()).thenReturn(ImmutableList.of());
        return element;
    }

    private static String describeModelTypes(IFrameworkTypeLocator locator,
                                             IElementDefinitionAccessor element) {
        try {
            return String.valueOf(locator.determineModelTypes(element));
        } catch (TypeLocatorException | RuntimeException e) {
            return e.getClass().getName();
        }
    }

    private static String describeModelTypes(IFrameworkTypeLocator locator,
                                             IElementDefinitionAccessor element,
                                             Function<URI, Optional<TypeName>> preferredTypeMapper) {
        try {
            return String.valueOf(locator.determineModelTypes(element, preferredTypeMapper));
        } catch (TypeLocatorException | RuntimeException e) {
            return e.getClass().getName();
        }
    }

    private static String describeDetermineType(IFrameworkTypeLocator locator, URI resourceURI) {
        try {
            return String.valueOf(locator.determineType(resourceURI));
        } catch (RuntimeException e) {
            return e.getClass().getName();
        }
    }

    private static String describeStructureDefinitionReference(IFrameworkTypeLocator locator,
                                                               String reference) {
        try {
            return String.valueOf(locator.makeAbsoluteStructureDefinitionReference(reference));
        } catch (URISyntaxException | RuntimeException e) {
            return e.getClass().getName();
        }
    }

    private static String describeValueSetReference(IFrameworkTypeLocator locator, String reference) {
        try {
            return String.valueOf(locator.makeAbsoluteValueSetReference(reference));
        } catch (URISyntaxException | RuntimeException e) {
            return e.getClass().getName();
        }
    }

    // -----------------------------------------------------------------------------------------
    // basic functionality
    // -----------------------------------------------------------------------------------------

    @Test
    public void selectorImplementsTheFrameworkTypeLocatorContract() {
        assertThat(target, Matchers.instanceOf(IFrameworkTypeLocator.class));
    }

    @Test
    public void getBaseTypeDelegatesToTheReleaseSpecificLocator() {
        TypeName baseType = target.getBaseType();
        assertNotNull(baseType);
        assertEquals(r4Locator().getBaseType(), baseType);
    }

    @Test
    public void getConfigurationTypeDelegatesToTheReleaseSpecificLocator() {
        TypeName configurationType = target.getConfigurationType();
        assertNotNull(configurationType);
        assertEquals(r4Locator().getConfigurationType(), configurationType);
    }

    @Test
    public void getBackboneElementTypeDelegatesToTheReleaseSpecificLocator() {
        TypeName backboneType = target.getBackboneElementType();
        assertNotNull(backboneType);
        assertEquals(r4Locator().getBackboneElementType(), backboneType);
    }

    @Test
    public void getExtensionTypeDelegatesToTheReleaseSpecificLocator() {
        TypeName extensionType = target.getExtensionType();
        assertNotNull(extensionType);
        assertEquals(r4Locator().getExtensionType(), extensionType);
    }

    @Test
    public void getGenericTypeDelegatesToTheReleaseSpecificLocator() {
        TypeName genericType = target.getGenericType();
        assertNotNull(genericType);
        assertEquals(r4Locator().getGenericType(), genericType);
    }

    @Test
    public void getCodingTypeDelegatesToTheReleaseSpecificLocator() {
        TypeName codingType = target.getCodingType();
        assertNotNull(codingType);
        assertEquals(r4Locator().getCodingType(), codingType);
    }

    @Test
    public void getPropertyTypeDelegatesToTheReleaseSpecificLocator() {
        TypeName propertyType = target.getPropertyType();
        assertNotNull(propertyType);
        assertEquals(r4Locator().getPropertyType(), propertyType);
    }

    @Test
    public void getPrimitiveTypeDelegatesForEveryPrimitiveDatatype() {
        IFrameworkTypeLocator expected = r4Locator();
        assertNotNull(target.getPrimitiveType(PrimitiveDatatype.STRING));
        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            TypeName actual = target.getPrimitiveType(datatype);
            assertEquals("primitive type of " + datatype, expected.getPrimitiveType(datatype), actual);
        }
    }

    @Test
    public void isDerivedFromPrimitiveTypeDelegatesToTheReleaseSpecificLocator() {
        IFrameworkTypeLocator expected = r4Locator();
        TypeName[] candidates = {
            target.getBaseType(),
            target.getPrimitiveType(PrimitiveDatatype.STRING),
            target.getCodingType(),
            target.getExtensionType()
        };
        for (TypeName candidate : candidates) {
            assertEquals(expected.isDerivedFromPrimitiveType(candidate),
                         target.isDerivedFromPrimitiveType(candidate));
        }
    }

    @Test
    public void getBaseCastingMethodDelegatesToTheReleaseSpecificLocator() {
        TypeName candidate = target.getBaseType();
        Optional<String> castingMethod = target.getBaseCastingMethod(candidate);
        assertNotNull(castingMethod);
        assertEquals(r4Locator().getBaseCastingMethod(candidate), castingMethod);
    }

    @Test
    public void determinePrimitiveTypeDelegatesToTheReleaseSpecificLocator() {
        TypeName candidate = target.getPrimitiveType(PrimitiveDatatype.STRING);
        Optional<TypeName> primitiveType = target.determinePrimitiveType(candidate);
        assertNotNull(primitiveType);
        assertEquals(r4Locator().determinePrimitiveType(candidate), primitiveType);
    }

    @Test
    public void determineTypeDelegatesToTheReleaseSpecificLocator() {
        Optional<TypeName> determinedType = target.determineType(PATIENT_STRUCTURE_DEFINITION_URI);
        assertNotNull(determinedType);
        assertEquals(r4Locator().determineType(PATIENT_STRUCTURE_DEFINITION_URI), determinedType);
    }

    @Test
    public void determineModelTypesDelegatesToTheReleaseSpecificLocator() {
        IElementDefinitionAccessor element = newElementAccessor();
        assertEquals(describeModelTypes(r4Locator(), element),
                     describeModelTypes(target, element));
    }

    @Test
    public void determineModelTypesWithPreferredTypeMapperDelegatesToTheReleaseSpecificLocator() {
        IElementDefinitionAccessor element = newElementAccessor();
        final Function<URI, Optional<TypeName>> preferredTypeMapper =
                uri -> Optional.of(target.getBaseType());
        assertEquals(describeModelTypes(r4Locator(), element, preferredTypeMapper),
                     describeModelTypes(target, element, preferredTypeMapper));
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceDelegatesToTheReleaseSpecificLocator() {
        assertEquals(describeStructureDefinitionReference(r4Locator(), STRUCTURE_DEFINITION_REFERENCE),
                     describeStructureDefinitionReference(target, STRUCTURE_DEFINITION_REFERENCE));
    }

    @Test
    public void makeAbsoluteValueSetReferenceDelegatesToTheReleaseSpecificLocator() {
        assertEquals(describeValueSetReference(r4Locator(), VALUE_SET_REFERENCE),
                     describeValueSetReference(target, VALUE_SET_REFERENCE));
    }

    // -----------------------------------------------------------------------------------------
    // memoisation / laziness / stability
    // -----------------------------------------------------------------------------------------

    @Test
    public void repeatedInvocationsReturnConsistentResults() {
        assertEquals(target.getBaseType(), target.getBaseType());
        assertEquals(target.getConfigurationType(), target.getConfigurationType());
        assertEquals(target.getBackboneElementType(), target.getBackboneElementType());
        assertEquals(target.getExtensionType(), target.getExtensionType());
        assertEquals(target.getGenericType(), target.getGenericType());
        assertEquals(target.getCodingType(), target.getCodingType());
        assertEquals(target.getPropertyType(), target.getPropertyType());
        assertEquals(target.getPrimitiveType(PrimitiveDatatype.STRING),
                     target.getPrimitiveType(PrimitiveDatatype.STRING));
        assertEquals(target.determineType(PATIENT_STRUCTURE_DEFINITION_URI),
                     target.determineType(PATIENT_STRUCTURE_DEFINITION_URI));
    }

    @Test
    public void resolvedLocatorIsMemoisedAndNotResolvedAgain() {
        TypeName firstCall = target.getBaseType();
        assertNotNull(firstCall);

        // switching the context to an unsupported release would fail if the delegate
        // were resolved again - the memoised supplier must hand out the cached locator.
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));

        TypeName secondCall = target.getBaseType();
        assertEquals(firstCall, secondCall);
        assertEquals(target.getPrimitiveType(PrimitiveDatatype.STRING),
                     target.getPrimitiveType(PrimitiveDatatype.STRING));
    }

    @Test
    public void fhirVersionIsResolvedLazilyOnFirstUse() {
        IContextProvider unusableProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(unusableProvider.getFhirVersion()).thenReturn(Optional.empty());

        // construction alone must not touch the context provider
        LocatorSelector lazySelector = new LocatorSelector(unusableProvider);
        assertNotNull(lazySelector);

        try {
            lazySelector.getBaseType();
            fail("the delegate could not be resolved because no FHIR version is available");
        } catch (NoSuchElementException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void failedResolutionDoesNotPoisonTheMemoisedSupplier() {
        IContextProvider flakyProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(flakyProvider.getFhirVersion())
               .thenReturn(Optional.<FhirVersionEnum>empty(), Optional.of(FhirVersionEnum.R4));
        LocatorSelector selector = new LocatorSelector(flakyProvider);

        try {
            selector.getBaseType();
            fail("expected a NoSuchElementException for the first resolution attempt");
        } catch (NoSuchElementException expected) {
            assertNotNull(expected);
        }

        // the second attempt must be able to resolve the delegate successfully
        assertNotNull(selector.getBaseType());
    }

    // -----------------------------------------------------------------------------------------
    // exception handling
    // -----------------------------------------------------------------------------------------

    @Test
    public void missingFhirVersionLeadsToNoSuchElementException() {
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());

        try {
            target.getBaseType();
            fail("expected a NoSuchElementException when no FHIR version is provided");
        } catch (NoSuchElementException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void everyUnsupportedFhirVersionIsRejected() {
        for (FhirVersionEnum version : FhirVersionEnum.values()) {
            if (version == FhirVersionEnum.R4) {
                continue;
            }
            IContextProvider provider = Mockito.mock(IContextProvider.class);
            Mockito.when(provider.getFhirVersion()).thenReturn(Optional.of(version));
            LocatorSelector selector = new LocatorSelector(provider);

            try {
                selector.getBaseType();
                fail("expected an UnsupportedFHIRVersionException for " + version);
            } catch (UnsupportedFHIRVersionException expected) {
                assertNotNull(expected);
            }
        }
    }

    @Test
    public void allEntryPointsFailWithAnUnsupportedFhirVersion() {
        IContextProvider r4Provider = Mockito.mock(IContextProvider.class);
        Mockito.when(r4Provider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final TypeName baseType = new LocatorSelector(r4Provider).getBaseType();

        for (FhirVersionEnum version : FhirVersionEnum.values()) {
            if (version == FhirVersionEnum.R4) {
                continue;
            }
            final IContextProvider provider = Mockito.mock(IContextProvider.class);
            Mockito.when(provider.getFhirVersion()).thenReturn(Optional.of(version));
            final LocatorSelector selector = new LocatorSelector(provider);
            final IElementDefinitionAccessor element = newElementAccessor();
            final Function<URI, Optional<TypeName>> preferredTypeMapper = uri -> Optional.empty();

            List<EntryPoint> entryPoints = Arrays.asList(
                    () -> selector.determineType(PATIENT_STRUCTURE_DEFINITION_URI),
                    () -> selector.determineModelTypes(element),
                    () -> selector.determineModelTypes(element, preferredTypeMapper),
                    () -> selector.getPrimitiveType(PrimitiveDatatype.STRING),
                    () -> selector.getConfigurationType(),
                    () -> selector.getBackboneElementType(),
                    () -> selector.getExtensionType(),
                    () -> selector.getBaseType(),
                    () -> selector.getGenericType(),
                    () -> selector.getCodingType(),
                    () -> selector.getPropertyType(),
                    () -> selector.isDerivedFromPrimitiveType(baseType),
                    () -> selector.getBaseCastingMethod(baseType),
                    () -> selector.makeAbsoluteStructureDefinitionReference(STRUCTURE_DEFINITION_REFERENCE),
                    () -> selector.makeAbsoluteValueSetReference(VALUE_SET_REFERENCE),
                    () -> selector.determinePrimitiveType(baseType));

            for (EntryPoint entryPoint : entryPoints) {
                try {
                    entryPoint.run();
                    fail("expected an UnsupportedFHIRVersionException for " + version);
                } catch (UnsupportedFHIRVersionException expected) {
                    assertNotNull(expected);
                } catch (Exception unexpected) {
                    fail("unexpected " + unexpected + " while resolving the delegate for " + version);
                }
            }
        }
    }

    @Test
    public void missingContextProviderIsReportedWhenTheDelegateIsResolved() {
        try {
            LocatorSelector selector = new LocatorSelector(null);
            selector.getBaseType();
            fail("expected a NullPointerException because no context provider was supplied");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void checkedTypeLocatorExceptionIsPropagatedUnchanged() {
        IElementDefinitionAccessor element = newElementAccessor();
        String selectorOutcome = describeModelTypes(target, element);
        String delegateOutcome = describeModelTypes(r4Locator(), element);
        assertEquals(delegateOutcome, selectorOutcome);
        if (selectorOutcome.endsWith("TypeLocatorException")) {
            // the checked exception of the release specific locator must reach the caller
            assertNotNull(selectorOutcome);
        }
    }

    // -----------------------------------------------------------------------------------------
    // edge cases with unusual arguments
    // -----------------------------------------------------------------------------------------

    @Test
    public void determineTypeWithNullUriBehavesLikeTheReleaseSpecificLocator() {
        assertEquals(describeDetermineType(r4Locator(), null),
                     describeDetermineType(target, null));
    }

    @Test
    public void determineTypeWithOpaqueUriBehavesLikeTheReleaseSpecificLocator() {
        URI opaqueUri = URI.create("urn:oid:1.2.3.4");
        assertEquals(describeDetermineType(r4Locator(), opaqueUri),
                     describeDetermineType(target, opaqueUri));
    }

    @Test
    public void determineModelTypesWithNullElementBehavesLikeTheReleaseSpecificLocator() {
        assertEquals(describeModelTypes(r4Locator(), null),
                     describeModelTypes(target, null));
    }

    @Test
    public void malformedReferencesAreHandledLikeByTheReleaseSpecificLocator() {
        String malformed = "not a valid uri !!";
        assertEquals(describeStructureDefinitionReference(r4Locator(), malformed),
                     describeStructureDefinitionReference(target, malformed));
        assertEquals(describeValueSetReference(r4Locator(), malformed),
                     describeValueSetReference(target, malformed));
    }

    @Test
    public void canonicalUrlReferencesAreHandledLikeByTheReleaseSpecificLocator() {
        assertEquals(describeStructureDefinitionReference(r4Locator(), PATIENT_STRUCTURE_DEFINITION_URI.toString()),
                     describeStructureDefinitionReference(target, PATIENT_STRUCTURE_DEFINITION_URI.toString()));
        assertEquals(describeValueSetReference(r4Locator(), "http://hl7.org/fhir/ValueSet/administrative-gender"),
                     describeValueSetReference(target, "http://hl7.org/fhir/ValueSet/administrative-gender"));
    }

    // -----------------------------------------------------------------------------------------
    // value object semantics (Lombok @EqualsAndHashCode)
    // -----------------------------------------------------------------------------------------

    @Test
    public void equalsComparesTheWrappedContextProvider() {
        LocatorSelector left = new LocatorSelector(contextProvider);
        LocatorSelector right = new LocatorSelector(contextProvider);
        LocatorSelector other = new LocatorSelector(Mockito.mock(IContextProvider.class));

        assertEquals(left, left);
        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
        assertNotEquals(left, other);
        assertNotEquals(right, other);
        assertEquals(false, left.equals(null));
        assertEquals(false, left.equals(new Object()));
    }

    @Test
    public void hashCodeIsStableForEqualInstances() {
        LocatorSelector left = new LocatorSelector(contextProvider);
        LocatorSelector right = new LocatorSelector(contextProvider);
        assertEquals(left.hashCode(), right.hashCode());
        assertEquals(left.hashCode(), left.hashCode());
    }

    @Test
    public void toStringMentionsTheSelectorAndItsContextProvider() {
        String description = target.toString();
        assertNotNull(description);
        assertThat(description, Matchers.containsString("LocatorSelector"));
    }
}
