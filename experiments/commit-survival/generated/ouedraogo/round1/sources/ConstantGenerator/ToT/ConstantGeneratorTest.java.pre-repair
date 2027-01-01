package de.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.valueset.ConstantGenerator;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.IFilterCalculator;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConstantGenerator}.
 */
public class ConstantGeneratorTest {

    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/test";
    private static final String REFERENCED_VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/referenced";
    private static final String SECOND_REFERENCED_VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/referenced-second";
    private static final String CODE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/test";
    private static final String OTHER_CODE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/other";

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFilterCalculator filterCalculator;
    private ConstantGenerator constantGenerator;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.filterCalculator = Mockito.mock(IFilterCalculator.class);
        this.constantGenerator =
                new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
    }

    // ------------------------------------------------------------------
    // generateEnumConstants
    // ------------------------------------------------------------------

    @Test
    public void generateEnumConstantsWithoutUrlThrowsNoSuchElementException() throws Exception {
        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(null, null);

        try {
            this.constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a NoSuchElementException because the value set has no URL");
        } catch (final NoSuchElementException e) {
            assertThat(e, Matchers.notNullValue());
        }
    }

    @Test
    public void generateEnumConstantsWithoutComposeReturnsEmptyList() throws Exception {
        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, null);

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(0));
    }

    @Test
    public void generateEnumConstantsWithEmptyComposeReturnsEmptyList() throws Exception {
        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(null, null));

        assertThat(this.constantGenerator.generateEnumConstants(valueSetAccessor), Matchers.hasSize(0));
    }

    @Test
    public void generateEnumConstantsWithExclusionsThrowsGeneratorException() throws Exception {
        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL,
                newCompose(null, newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null, null))));

        try {
            this.constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException because exclusions are not supported");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("exclusions"));
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URL));
        }
    }

    @Test
    public void generateEnumConstantsFromEntireCodeSystemFlattensNestedConcepts() throws Exception {
        final IConceptDefinitionComponentAccessor child = newConceptDefinition("child-1", "Child One", null);
        final IConceptDefinitionComponentAccessor parent = newConceptDefinition("parent-1", "Parent One",
                newConceptDefinitions(child));
        final ICodeSystemAccessor codeSystem =
                newCodeSystemAccessor(CODE_SYSTEM_URL, newConceptDefinitions(parent, newConceptDefinition("top-2", "Top Two", null)));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL,
                newCompose(newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null, null)), null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(3));
        assertContainsConstant(result, CODE_SYSTEM_URL, "parent-1");
        assertContainsConstant(result, CODE_SYSTEM_URL, "child-1");
        assertContainsConstant(result, CODE_SYSTEM_URL, "top-2");
    }

    @Test
    public void generateEnumConstantsFromEnumeratedConceptsUsesOnlySelectedCodes() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystemAccessor(CODE_SYSTEM_URL,
                newConceptDefinitions(
                        newConceptDefinition("alpha", "Alpha in code system", null),
                        newConceptDefinition("beta", null, null),
                        newConceptDefinition("gamma", "Gamma in code system", null)));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null,
                        newConceptReferences(
                                newConceptReference("alpha", Optional.of("Alpha in value set")),
                                newConceptReference("beta", Optional.empty()),
                                newConceptReference("delta", Optional.empty())))),
                null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(3));
        assertContainsConstant(result, CODE_SYSTEM_URL, "alpha");
        assertContainsConstant(result, CODE_SYSTEM_URL, "beta");
        assertContainsConstant(result, CODE_SYSTEM_URL, "delta");
        assertDoesNotContainConstant(result, CODE_SYSTEM_URL, "gamma");
    }

    @Test
    public void generateEnumConstantsForConceptWithoutDescriptionStillCreatesConstant() throws Exception {
        final ICodeSystemAccessor codeSystem =
                newCodeSystemAccessor(CODE_SYSTEM_URL, newConceptDefinitions(newConceptDefinition("alpha", "Alpha", null)));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null,
                        newConceptReferences(newConceptReference("unknown", Optional.empty())))),
                null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(1));
        assertContainsConstant(result, CODE_SYSTEM_URL, "unknown");
    }

    @Test
    public void generateEnumConstantsThrowsIfConceptHasNoCode() throws Exception {
        final ICodeSystemAccessor codeSystem =
                newCodeSystemAccessor(CODE_SYSTEM_URL, newConceptDefinitions(newConceptDefinition("alpha", "Alpha", null)));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null,
                        newConceptReferences(newConceptReference(null, Optional.empty())))),
                null));

        try {
            this.constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a NoSuchElementException because a concept has no code");
        } catch (final NoSuchElementException e) {
            assertThat(e, Matchers.notNullValue());
        }
    }

    // ------------------------------------------------------------------
    // filters
    // ------------------------------------------------------------------

    @Test
    public void generateEnumConstantsFromSingleFilterDelegatesToFilterCalculator() throws Exception {
        final ICodeSystemAccessor codeSystem =
                newCodeSystemAccessor(CODE_SYSTEM_URL, newConceptDefinitions(newConceptDefinition("ignored", "Ignored", null)));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filter = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem)).thenReturn(
                newConceptDefinitions(newConceptDefinition("x", "X", null), newConceptDefinition("y", "Y", null)));

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, newFilters(filter), null)), null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(2));
        assertContainsConstant(result, CODE_SYSTEM_URL, "x");
        assertContainsConstant(result, CODE_SYSTEM_URL, "y");
        Mockito.verify(this.filterCalculator).getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
    }

    @Test
    public void generateEnumConstantsIntersectsResultsOfMultipleFilters() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystemAccessor(CODE_SYSTEM_URL, ImmutableList.of());
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor firstFilter = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor secondFilter = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, firstFilter, codeSystem)).thenReturn(
                newConceptDefinitions(newConceptDefinition("x", "X", null), newConceptDefinition("y", "Y", null)));
        Mockito.when(this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, secondFilter, codeSystem)).thenReturn(
                newConceptDefinitions(newConceptDefinition("y", "Y", null), newConceptDefinition("z", "Z", null)));

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null,
                        newFilters(firstFilter, secondFilter), null)),
                null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(1));
        assertContainsConstant(result, CODE_SYSTEM_URL, "y");
        assertDoesNotContainConstant(result, CODE_SYSTEM_URL, "x");
        assertDoesNotContainConstant(result, CODE_SYSTEM_URL, "z");
    }

    @Test
    public void generateEnumConstantsIgnoresConceptsWhenFiltersArePresent() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystemAccessor(CODE_SYSTEM_URL, ImmutableList.of());
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filter = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem)).thenReturn(
                newConceptDefinitions(newConceptDefinition("from-filter", "From filter", null)));

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, newFilters(filter),
                        newConceptReferences(newConceptReference("from-concept", Optional.empty())))),
                null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(1));
        assertContainsConstant(result, CODE_SYSTEM_URL, "from-filter");
        assertDoesNotContainConstant(result, CODE_SYSTEM_URL, "from-concept");
    }

    // ------------------------------------------------------------------
    // referenced value sets / intersections / unions
    // ------------------------------------------------------------------

    @Test
    public void generateEnumConstantsFromSingleReferencedValueSet() throws Exception {
        registerCodeSystem(CODE_SYSTEM_URL, newCodeSystemAccessor(CODE_SYSTEM_URL,
                newConceptDefinitions(newConceptDefinition("a", "A", null), newConceptDefinition("b", "B", null))));
        registerValueSet(REFERENCED_VALUE_SET_URL,
                newValueSetReferencingCodeSystem(REFERENCED_VALUE_SET_URL, CODE_SYSTEM_URL));

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.empty(), newCanonicalTypes(canonicalType(REFERENCED_VALUE_SET_URL)), null, null)),
                null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(2));
        assertContainsConstant(result, CODE_SYSTEM_URL, "a");
        assertContainsConstant(result, CODE_SYSTEM_URL, "b");
    }

    @Test
    public void generateEnumConstantsIntersectsMultipleReferencedValueSets() throws Exception {
        registerCodeSystem(CODE_SYSTEM_URL, newCodeSystemAccessor(CODE_SYSTEM_URL,
                newConceptDefinitions(newConceptDefinition("a", "A", null), newConceptDefinition("b", "B", null))));
        registerCodeSystem(OTHER_CODE_SYSTEM_URL, newCodeSystemAccessor(OTHER_CODE_SYSTEM_URL,
                newConceptDefinitions(newConceptDefinition("b", "B", null), newConceptDefinition("c", "C", null))));
        registerValueSet(REFERENCED_VALUE_SET_URL,
                newValueSetReferencingCodeSystem(REFERENCED_VALUE_SET_URL, CODE_SYSTEM_URL));
        registerValueSet(SECOND_REFERENCED_VALUE_SET_URL,
                newValueSetReferencingCodeSystem(SECOND_REFERENCED_VALUE_SET_URL, OTHER_CODE_SYSTEM_URL));

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.empty(),
                        newCanonicalTypes(canonicalType(REFERENCED_VALUE_SET_URL), canonicalType(SECOND_REFERENCED_VALUE_SET_URL)),
                        null, null)),
                null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(1));
        assertContainsConstant(result, CODE_SYSTEM_URL, "b");
    }

    @Test
    public void generateEnumConstantsUnionsMultipleIncludes() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystemAccessor(CODE_SYSTEM_URL,
                newConceptDefinitions(newConceptDefinition("a", "A", null), newConceptDefinition("b", "B", null),
                        newConceptDefinition("c", "C", null)));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(
                        newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null,
                                newConceptReferences(newConceptReference("a", Optional.empty()), newConceptReference("b", Optional.empty()))),
                        newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null,
                                newConceptReferences(newConceptReference("b", Optional.empty()), newConceptReference("c", Optional.empty())))),
                null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(3));
        assertContainsConstant(result, CODE_SYSTEM_URL, "a");
        assertContainsConstant(result, CODE_SYSTEM_URL, "b");
        assertContainsConstant(result, CODE_SYSTEM_URL, "c");
    }

    @Test
    public void generateEnumConstantsIntersectsValueSetAndCodeSystemOfSameInclude() throws Exception {
        registerCodeSystem(CODE_SYSTEM_URL, newCodeSystemAccessor(CODE_SYSTEM_URL,
                newConceptDefinitions(newConceptDefinition("a", "A", null), newConceptDefinition("b", "B", null))));
        registerCodeSystem(OTHER_CODE_SYSTEM_URL, newCodeSystemAccessor(OTHER_CODE_SYSTEM_URL,
                newConceptDefinitions(newConceptDefinition("b", "B", null), newConceptDefinition("c", "C", null))));
        registerValueSet(REFERENCED_VALUE_SET_URL,
                newValueSetReferencingCodeSystem(REFERENCED_VALUE_SET_URL, CODE_SYSTEM_URL));

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(OTHER_CODE_SYSTEM_URL),
                        newCanonicalTypes(canonicalType(REFERENCED_VALUE_SET_URL)), null, null)),
                null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(1));
        assertContainsConstant(result, OTHER_CODE_SYSTEM_URL, "b");
        assertDoesNotContainConstant(result, OTHER_CODE_SYSTEM_URL, "a");
        assertDoesNotContainConstant(result, OTHER_CODE_SYSTEM_URL, "c");
    }

    // ------------------------------------------------------------------
    // error scenarios while loading resources
    // ------------------------------------------------------------------

    @Test
    public void generateEnumConstantsThrowsIfCodeSystemIsNotAvailable() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(CODE_SYSTEM_URL)))
                .thenReturn(Optional.empty());

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null, null)), null));

        try {
            this.constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException because the code system is not available");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("not available"));
            assertThat(e.getMessage(), Matchers.containsString(CODE_SYSTEM_URL));
        }
    }

    @Test
    public void generateEnumConstantsThrowsIfReferencedValueSetIsNotAvailable() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, new URI(REFERENCED_VALUE_SET_URL)))
                .thenReturn(Optional.empty());

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.empty(), newCanonicalTypes(canonicalType(REFERENCED_VALUE_SET_URL)), null, null)),
                null));

        try {
            this.constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException because the referenced value set is not available");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("not available"));
            assertThat(e.getMessage(), Matchers.containsString(REFERENCED_VALUE_SET_URL));
        }
    }

    @Test
    public void generateEnumConstantsThrowsIfResourceReferenceIsAmbiguous() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource(Mockito.eq(FhirResourceType.CODE_SYSTEM), Mockito.any(URI.class)))
                .thenThrow(new AmbiguousResourceURIException(new URI(CODE_SYSTEM_URL)));

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null, null)), null));

        try {
            this.constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException because the reference is ambiguous");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("ambiguous"));
            assertThat(e.getCause(), Matchers.instanceOf(AmbiguousResourceURIException.class));
        }
    }

    @Test
    public void generateEnumConstantsThrowsIfResourceReferenceIsInvalid() throws Exception {
        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of("this is not a valid uri"), null, null, null)), null));

        try {
            this.constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException because the reference is invalid");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("invalid"));
            assertThat(e.getCause(), Matchers.instanceOf(java.net.URISyntaxException.class));
        }
    }

    @Test
    public void generateEnumConstantsPropagatesExceptionsFromReferencedValueSets() throws Exception {
        registerValueSet(REFERENCED_VALUE_SET_URL, newValueSetAccessor(REFERENCED_VALUE_SET_URL,
                newCompose(null, newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null, null)))));

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.empty(), newCanonicalTypes(canonicalType(REFERENCED_VALUE_SET_URL)), null, null)),
                null));

        try {
            this.constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException from the referenced value set");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("exclusions"));
            assertThat(e.getMessage(), Matchers.containsString(REFERENCED_VALUE_SET_URL));
        }
    }

    // ------------------------------------------------------------------
    // convertCodeToConstantName (name generation is executed, but not exposed)
    // ------------------------------------------------------------------

    @Test
    public void generateEnumConstantsHandlesSpecialCharactersAndLeadingDigits() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystemAccessor(CODE_SYSTEM_URL,
                newConceptDefinitions(
                        newConceptDefinition("1", "One", null),
                        newConceptDefinition("9-A.b", "Nine dash A dot B", null),
                        newConceptDefinition("-c", "Dash C", null)));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSetAccessor = newValueSetAccessor(VALUE_SET_URL, newCompose(
                newConceptSets(newConceptSet(Optional.of(CODE_SYSTEM_URL), null, null, null)), null));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.hasSize(3));
        assertContainsConstant(result, CODE_SYSTEM_URL, "1");
        assertContainsConstant(result, CODE_SYSTEM_URL, "9-A.b");
        assertContainsConstant(result, CODE_SYSTEM_URL, "-c");
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IValueSetAccessor newValueSetAccessor(final String url, final IValueSetComposeComponentAccessor compose) {
        final IValueSetAccessor accessor = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(accessor.getCompose()).thenReturn(Optional.ofNullable(compose));
        return accessor;
    }

    private static IValueSetAccessor newValueSetReferencingCodeSystem(final String url, final String codeSystemUrl) {
        return newValueSetAccessor(url,
                newCompose(newConceptSets(newConceptSet(Optional.of(codeSystemUrl), null, null, null)), null));
    }

    private static IValueSetComposeComponentAccessor newCompose(final ImmutableList<IConceptSetComponentAccessor> includes,
            final ImmutableList<IConceptSetComponentAccessor> excludes) {
        final IValueSetComposeComponentAccessor compose = Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(compose.getInclude()).thenReturn(includes == null ? ImmutableList.of() : includes);
        Mockito.when(compose.getExclude()).thenReturn(excludes == null ? ImmutableList.of() : excludes);
        return compose;
    }

    private static IConceptSetComponentAccessor newConceptSet(final Optional<String> system,
            final ImmutableList<ICanonicalTypeAccessor> referencedValueSets,
            final ImmutableList<IConceptSetFilterComponentAccessor> filters,
            final ImmutableList<IConceptReferenceComponentAccessor> concepts) {
        final IConceptSetComponentAccessor conceptSet = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(conceptSet.getSystem()).thenReturn(system);
        Mockito.when(conceptSet.getValueSet()).thenReturn(referencedValueSets == null ? ImmutableList.of() : referencedValueSets);
        Mockito.when(conceptSet.getFilter()).thenReturn(filters == null ? ImmutableList.of() : filters);
        Mockito.when(conceptSet.getConcept()).thenReturn(concepts == null ? ImmutableList.of() : concepts);
        return conceptSet;
    }

    private static ICodeSystemAccessor newCodeSystemAccessor(final String url,
            final ImmutableList<IConceptDefinitionComponentAccessor> concepts) {
        final ICodeSystemAccessor accessor = Mockito.mock(ICodeSystemAccessor.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(url));
        Mockito.when(accessor.getConcept()).thenReturn(concepts == null ? ImmutableList.of() : concepts);
        return accessor;
    }

    private static IConceptDefinitionComponentAccessor newConceptDefinition(final String code, final String display,
            final ImmutableList<IConceptDefinitionComponentAccessor> childConcepts) {
        final IConceptDefinitionComponentAccessor concept = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getDisplay()).thenReturn(Optional.ofNullable(display));
        Mockito.when(concept.getChildConcept()).thenReturn(childConcepts == null ? ImmutableList.of() : childConcepts);
        return concept;
    }

    private static IConceptReferenceComponentAccessor newConceptReference(final String code, final Optional<String> display) {
        final IConceptReferenceComponentAccessor concept = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getDisplay()).thenReturn(display);
        return concept;
    }

    private static ICanonicalTypeAccessor canonicalType(final String url) {
        final ICanonicalTypeAccessor accessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(url));
        return accessor;
    }

    private void registerCodeSystem(final String url, final ICodeSystemAccessor codeSystem) throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(url)))
                .thenReturn(Optional.of(resource));
        Mockito.when(this.accessorProvider.provideCodeSystemAccessor(resource)).thenReturn(codeSystem);
    }

    private void registerValueSet(final String url, final IValueSetAccessor valueSet) throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, new URI(url)))
                .thenReturn(Optional.of(resource));
        Mockito.when(this.accessorProvider.provideValueSetAccessor(resource)).thenReturn(valueSet);
    }

    private static EnumConstant probe(final String system, final String code) {
        return EnumConstant.builder()
                .withConstantName(code)
                .withCode(code)
                .withDisplay(Optional.of(""))
                .withSystem(system)
                .build();
    }

    private static void assertContainsConstant(final List<EnumConstant> constants, final String system, final String code) {
        assertThat("Expected a constant for code '" + code + "' in system '" + system + "'",
                constants.stream().anyMatch(constant -> constant.equalsOnSystemAndCode(probe(system, code))),
                Matchers.is(true));
    }

    private static void assertDoesNotContainConstant(final List<EnumConstant> constants, final String system,
            final String code) {
        assertThat("Unexpected constant for code '" + code + "' in system '" + system + "'",
                constants.stream().noneMatch(constant -> constant.equalsOnSystemAndCode(probe(system, code))),
                Matchers.is(true));
    }

    private static ImmutableList<IConceptSetComponentAccessor> newConceptSets(final IConceptSetComponentAccessor... items) {
        return items == null ? ImmutableList.of() : ImmutableList.copyOf(Arrays.asList(items));
    }

    private static ImmutableList<ICanonicalTypeAccessor> newCanonicalTypes(final ICanonicalTypeAccessor... items) {
        return items == null ? ImmutableList.of() : ImmutableList.copyOf(Arrays.asList(items));
    }

    private static ImmutableList<IConceptSetFilterComponentAccessor> newFilters(final IConceptSetFilterComponentAccessor... items) {
        return items == null ? ImmutableList.of() : ImmutableList.copyOf(Arrays.asList(items));
    }

    private static ImmutableList<IConceptReferenceComponentAccessor> newConceptReferences(
            final IConceptReferenceComponentAccessor... items) {
        return items == null ? ImmutableList.of() : ImmutableList.copyOf(Arrays.asList(items));
    }

    private static ImmutableList<IConceptDefinitionComponentAccessor> newConceptDefinitions(
            final IConceptDefinitionComponentAccessor... items) {
        return items == null ? ImmutableList.of() : ImmutableList.copyOf(Arrays.asList(items));
    }
}
