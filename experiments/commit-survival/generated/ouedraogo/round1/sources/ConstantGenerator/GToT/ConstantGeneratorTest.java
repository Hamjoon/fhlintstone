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
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConstantGenerator}.
 *
 * <p>The class under test is instantiated through its public {@code @Inject} constructor. Its two
 * collaborators ({@link IPackageRegistry} / {@link IAccessorProvider}) and the
 * {@link IFilterCalculator} port are supplied as test doubles, because the library exposes no
 * public implementation of those interfaces.</p>
 */
public class ConstantGeneratorTest {

    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/my-value-set";
    private static final String CODE_SYSTEM_URL = "http://example.org/fhir/CodeSystem/my-code-system";
    private static final String REFERENCED_VALUE_SET_URL =
            "http://example.org/fhir/ValueSet/referenced-value-set";
    private static final String OTHER_REFERENCED_VALUE_SET_URL =
            "http://example.org/fhir/ValueSet/other-referenced-value-set";
    private static final String REFERENCED_CODE_SYSTEM_URL =
            "http://example.org/fhir/CodeSystem/referenced-code-system";

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFilterCalculator filterCalculator;
    private ConstantGenerator constantGenerator;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.filterCalculator = Mockito.mock(IFilterCalculator.class);
        this.constantGenerator = new ConstantGenerator(packageRegistry, accessorProvider, filterCalculator);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesUsableGenerator() throws Exception {
        assertNotNull(constantGenerator);
        // the generator must be able to work with the injected collaborators
        assertTrue(constantGenerator.generateEnumConstants(valueSet(VALUE_SET_URL, null)).isEmpty());
    }

    // ------------------------------------------------------------------
    // Typical use cases of generateEnumConstants
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsForCodeSystemOnlyInclude() throws Exception {
        registerCodeSystem(CODE_SYSTEM_URL,
                codeSystem(ImmutableList.of(
                        codeSystemConcept("alpha-beta", "Alpha Beta"),
                        codeSystemConcept("gamma.delta", "Gamma Delta"))));

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(
                                Optional.of(CODE_SYSTEM_URL), ImmutableList.of(), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> constants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertEquals(2, constants.size());
        assertContainsConstant(constants, CODE_SYSTEM_URL, "alpha-beta");
        assertContainsConstant(constants, CODE_SYSTEM_URL, "gamma.delta");
    }

    @Test
    public void testGenerateEnumConstantsForReferencedValueSet() throws Exception {
        registerCodeSystem(REFERENCED_CODE_SYSTEM_URL,
                codeSystem(ImmutableList.of(codeSystemConcept("only-one", "Only One"))));

        final IValueSetAccessor referencedValueSet = valueSet(REFERENCED_VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(
                                Optional.of(REFERENCED_CODE_SYSTEM_URL),
                                ImmutableList.of(), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));
        registerValueSet(REFERENCED_VALUE_SET_URL, referencedValueSet);

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(
                                Optional.empty(),
                                ImmutableList.of(canonical(REFERENCED_VALUE_SET_URL)),
                                ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> constants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertEquals(1, constants.size());
        assertContainsConstant(constants, REFERENCED_CODE_SYSTEM_URL, "only-one");
    }

    @Test
    public void testMultipleReferencedValueSetsAreIntersected() throws Exception {
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem(ImmutableList.of(
                codeSystemConcept("shared-a", "Shared A"),
                codeSystemConcept("shared-b", "Shared B"),
                codeSystemConcept("shared-c", "Shared C"))));

        registerValueSet(REFERENCED_VALUE_SET_URL, valueSet(REFERENCED_VALUE_SET_URL, compose(
                ImmutableList.of(conceptSet(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(), ImmutableList.of(),
                        ImmutableList.of(valueSetConcept("shared-a", null), valueSetConcept("shared-b", null)))),
                ImmutableList.of())));

        registerValueSet(OTHER_REFERENCED_VALUE_SET_URL, valueSet(OTHER_REFERENCED_VALUE_SET_URL, compose(
                ImmutableList.of(conceptSet(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(), ImmutableList.of(),
                        ImmutableList.of(valueSetConcept("shared-b", null), valueSetConcept("shared-c", null)))),
                ImmutableList.of())));

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.empty(),
                                ImmutableList.of(canonical(REFERENCED_VALUE_SET_URL),
                                        canonical(OTHER_REFERENCED_VALUE_SET_URL)),
                                ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> constants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertEquals(1, constants.size());
        assertContainsConstant(constants, CODE_SYSTEM_URL, "shared-b");
        assertDoesNotContainConstant(constants, CODE_SYSTEM_URL, "shared-a");
        assertDoesNotContainConstant(constants, CODE_SYSTEM_URL, "shared-c");
    }

    @Test
    public void testReferencedValueSetIsIntersectedWithCodeSystem() throws Exception {
        registerCodeSystem(REFERENCED_CODE_SYSTEM_URL, codeSystem(ImmutableList.of(
                codeSystemConcept("in-value-set", "Only in value set"),
                codeSystemConcept("in-both", "In value set and code system"))));
        registerValueSet(REFERENCED_VALUE_SET_URL, valueSet(REFERENCED_VALUE_SET_URL, compose(
                ImmutableList.of(conceptSet(Optional.of(REFERENCED_CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())),
                ImmutableList.of())));

        registerCodeSystem(CODE_SYSTEM_URL, codeSystem(ImmutableList.of(
                codeSystemConcept("in-code-system", "Only in code system"),
                codeSystemConcept("in-both", "In value set and code system"))));

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.of(CODE_SYSTEM_URL),
                                ImmutableList.of(canonical(REFERENCED_VALUE_SET_URL)),
                                ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> constants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertEquals(1, constants.size());
        assertContainsConstant(constants, CODE_SYSTEM_URL, "in-both");
        assertDoesNotContainConstant(constants, CODE_SYSTEM_URL, "in-code-system");
        assertDoesNotContainConstant(constants, REFERENCED_CODE_SYSTEM_URL, "in-value-set");
    }

    @Test
    public void testSingleFilterDeterminesConstants() throws Exception {
        final IConceptSetFilterComponentAccessor filter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final ICodeSystemAccessor codeSystemAccessor = codeSystem(ImmutableList.of());
        registerCodeSystem(CODE_SYSTEM_URL, codeSystemAccessor);
        Mockito.when(filterCalculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystemAccessor))
                .thenReturn(ImmutableList.of(codeSystemConcept("filtered-one", "Filtered One")));

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(),
                                ImmutableList.of(filter), ImmutableList.of())),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> constants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertEquals(1, constants.size());
        assertContainsConstant(constants, CODE_SYSTEM_URL, "filtered-one");
    }

    @Test
    public void testMultipleFiltersAreIntersected() throws Exception {
        final IConceptSetFilterComponentAccessor firstFilter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor secondFilter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final ICodeSystemAccessor codeSystemAccessor = codeSystem(ImmutableList.of());
        registerCodeSystem(CODE_SYSTEM_URL, codeSystemAccessor);

        Mockito.when(filterCalculator.getMatchingConcepts(VALUE_SET_URL, firstFilter, codeSystemAccessor))
                .thenReturn(ImmutableList.of(codeSystemConcept("common-code", "Common"),
                        codeSystemConcept("first-only", "First only")));
        Mockito.when(filterCalculator.getMatchingConcepts(VALUE_SET_URL, secondFilter, codeSystemAccessor))
                .thenReturn(ImmutableList.of(codeSystemConcept("common-code", "Common"),
                        codeSystemConcept("second-only", "Second only")));

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(),
                                ImmutableList.of(firstFilter, secondFilter), ImmutableList.of())),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> constants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertEquals(1, constants.size());
        assertContainsConstant(constants, CODE_SYSTEM_URL, "common-code");
        assertDoesNotContainConstant(constants, CODE_SYSTEM_URL, "first-only");
        assertDoesNotContainConstant(constants, CODE_SYSTEM_URL, "second-only");
    }

    @Test
    public void testValueSetConceptsAreUsedAndDisplayFallsBackToCodeSystem() throws Exception {
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem(ImmutableList.of(
                codeSystemConcept("listed-in-code-system", "Description from code system"),
                codeSystemConcept("not-selected", "Must not be selected"))));

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(),
                                ImmutableList.of(),
                                ImmutableList.of(valueSetConcept("listed-in-code-system", "Description from value set"),
                                        valueSetConcept("only-in-value-set", null),
                                        valueSetConcept("2020-01", null)))),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> constants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertEquals(3, constants.size());
        assertContainsConstant(constants, CODE_SYSTEM_URL, "listed-in-code-system");
        assertContainsConstant(constants, CODE_SYSTEM_URL, "only-in-value-set");
        // codes starting with a digit are supported as well (leading underscore is prepended internally)
        assertContainsConstant(constants, CODE_SYSTEM_URL, "2020-01");
        assertDoesNotContainConstant(constants, CODE_SYSTEM_URL, "not-selected");
    }

    // ------------------------------------------------------------------
    // Edge cases: nothing to compose / nothing selected
    // ------------------------------------------------------------------

    @Test
    public void testValueSetWithoutComposeYieldsNoConstants() throws Exception {
        assertTrue(constantGenerator.generateEnumConstants(valueSet(VALUE_SET_URL, null)).isEmpty());
    }

    @Test
    public void testComposeWithoutIncludesYieldsNoConstants() throws Exception {
        final IValueSetAccessor valueSetAccessor =
                valueSet(VALUE_SET_URL, compose(ImmutableList.of(), ImmutableList.of()));

        assertTrue(constantGenerator.generateEnumConstants(valueSetAccessor).isEmpty());
    }

    @Test
    public void testIncludeWithoutSystemAndValueSetReferenceYieldsNoConstants() throws Exception {
        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.empty(), ImmutableList.of(), ImmutableList.of(),
                                ImmutableList.of())),
                        ImmutableList.of()));

        assertTrue(constantGenerator.generateEnumConstants(valueSetAccessor).isEmpty());
    }

    @Test
    public void testCodeSystemWithoutConceptsYieldsNoConstants() throws Exception {
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem(ImmutableList.of()));

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.of(CODE_SYSTEM_URL),
                                ImmutableList.of(), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        assertTrue(constantGenerator.generateEnumConstants(valueSetAccessor).isEmpty());
    }

    // ------------------------------------------------------------------
    // Error scenarios
    // ------------------------------------------------------------------

    @Test(expected = NoSuchElementException.class)
    public void testValueSetWithoutUrlThrowsNoSuchElementException() throws GeneratorException {
        constantGenerator.generateEnumConstants(valueSet(null, null));
    }

    @Test
    public void testExcludesAreNotSupported() throws Exception {
        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(ImmutableList.of(),
                        ImmutableList.of(Mockito.mock(IConceptSetComponentAccessor.class))));

        try {
            constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException for unsupported exclusions");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("exclusions"));
        }
    }

    @Test
    public void testMissingReferencedCodeSystemThrowsGeneratorException() throws Exception {
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(CODE_SYSTEM_URL)))
                .thenReturn(Optional.empty());

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.of(CODE_SYSTEM_URL),
                                ImmutableList.of(), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        try {
            constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException for a missing code system");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("is not available"));
        }
    }

    @Test
    public void testMissingReferencedValueSetThrowsGeneratorException() throws Exception {
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, new URI(REFERENCED_VALUE_SET_URL)))
                .thenReturn(Optional.empty());

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.empty(),
                                ImmutableList.of(canonical(REFERENCED_VALUE_SET_URL)),
                                ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        try {
            constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException for a missing value set");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("is not available"));
        }
    }

    @Test
    public void testAmbiguousResourceThrowsGeneratorException() throws Exception {
        final URI codeSystemUri = new URI(CODE_SYSTEM_URL);
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemUri))
                .thenThrow(new AmbiguousResourceURIException(codeSystemUri));

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.of(CODE_SYSTEM_URL),
                                ImmutableList.of(), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        try {
            constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException for an ambiguous resource reference");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("ambiguous"));
            assertTrue("Cause must be preserved", e.getCause() instanceof AmbiguousResourceURIException);
        }
    }

    @Test
    public void testInvalidResourceReferenceThrowsGeneratorException() throws Exception {
        final String invalidReference = "http://example.org/fhir/ValueSet/value set with spaces";

        final IValueSetAccessor valueSetAccessor = valueSet(VALUE_SET_URL,
                compose(
                        ImmutableList.of(conceptSet(Optional.empty(), ImmutableList.of(canonical(invalidReference)),
                                ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        try {
            constantGenerator.generateEnumConstants(valueSetAccessor);
            fail("Expected a GeneratorException for an invalid resource reference");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("invalid"));
            assertTrue("Cause must be preserved", e.getCause() instanceof URISyntaxException);
        }
    }

    // ------------------------------------------------------------------
    // Fixtures
    // ------------------------------------------------------------------

    private IValueSetAccessor valueSet(final String url, final IValueSetComposeComponentAccessor composeAccessor) {
        final IValueSetAccessor valueSetAccessor = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(valueSetAccessor.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(valueSetAccessor.getCompose()).thenReturn(Optional.ofNullable(composeAccessor));
        return valueSetAccessor;
    }

    private IValueSetComposeComponentAccessor compose(
            final ImmutableList<IConceptSetComponentAccessor> includes,
            final ImmutableList<IConceptSetComponentAccessor> excludes) {
        final IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(composeAccessor.getInclude()).thenReturn(includes);
        Mockito.when(composeAccessor.getExclude()).thenReturn(excludes);
        return composeAccessor;
    }

    private IConceptSetComponentAccessor conceptSet(
            final Optional<String> system,
            final ImmutableList<ICanonicalTypeAccessor> referencedValueSets,
            final ImmutableList<IConceptSetFilterComponentAccessor> filters,
            final ImmutableList<IConceptReferenceComponentAccessor> concepts) {
        final IConceptSetComponentAccessor conceptSetAccessor =
                Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(conceptSetAccessor.getSystem()).thenReturn(system);
        Mockito.when(conceptSetAccessor.getValueSet()).thenReturn(referencedValueSets);
        Mockito.when(conceptSetAccessor.getFilter()).thenReturn(filters);
        Mockito.when(conceptSetAccessor.getConcept()).thenReturn(concepts);
        return conceptSetAccessor;
    }

    private ICanonicalTypeAccessor canonical(final String url) {
        final ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(canonicalAccessor.getValue()).thenReturn(Optional.of(url));
        return canonicalAccessor;
    }

    private IConceptDefinitionComponentAccessor codeSystemConcept(final String code, final String display) {
        final IConceptDefinitionComponentAccessor concept =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getDisplay()).thenReturn(Optional.ofNullable(display));
        Mockito.when(concept.getChildConcept()).thenReturn(ImmutableList.of());
        Mockito.when(concept.getProperty()).thenReturn(ImmutableList.of());
        return concept;
    }

    private IConceptReferenceComponentAccessor valueSetConcept(final String code, final String display) {
        final IConceptReferenceComponentAccessor concept =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getDisplay()).thenReturn(Optional.ofNullable(display));
        return concept;
    }

    private ICodeSystemAccessor codeSystem(final ImmutableList<IConceptDefinitionComponentAccessor> concepts) {
        final ICodeSystemAccessor codeSystemAccessor = Mockito.mock(ICodeSystemAccessor.class);
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(concepts);
        return codeSystemAccessor;
    }

    private void registerCodeSystem(final String url, final ICodeSystemAccessor codeSystemAccessor)
            throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(url)))
                .thenReturn(Optional.of(resource));
        Mockito.when(accessorProvider.provideCodeSystemAccessor(resource)).thenReturn(codeSystemAccessor);
    }

    private void registerValueSet(final String url, final IValueSetAccessor valueSetAccessor) throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, new URI(url)))
                .thenReturn(Optional.of(resource));
        Mockito.when(accessorProvider.provideValueSetAccessor(resource)).thenReturn(valueSetAccessor);
    }

    private EnumConstant expectedConstant(final String system, final String code) {
        return EnumConstant.builder()
                .withConstantName(expectedConstantName(code))
                .withCode(code)
                .withDisplay(Optional.of("(no description available)"))
                .withSystem(system)
                .build();
    }

    /** Mirrors the naming rule implemented by the private convertCodeToConstantName(...) method. */
    private String expectedConstantName(final String code) {
        final String name = code.replace('-', '_').replace('.', '_').toUpperCase();
        return Character.isDigit(name.charAt(0)) ? "_" + name : name;
    }

    private void assertContainsConstant(
            final ImmutableList<EnumConstant> constants, final String system, final String code) {
        assertTrue("Expected a constant for code '" + code + "' among " + constants.size() + " constants",
                constants.stream().anyMatch(expectedConstant(system, code)::equalsOnSystemAndCode));
    }

    private void assertDoesNotContainConstant(
            final ImmutableList<EnumConstant> constants, final String system, final String code) {
        assertFalse("Unexpectedly found a constant for code '" + code + "'",
                constants.stream().anyMatch(expectedConstant(system, code)::equalsOnSystemAndCode));
    }
}
