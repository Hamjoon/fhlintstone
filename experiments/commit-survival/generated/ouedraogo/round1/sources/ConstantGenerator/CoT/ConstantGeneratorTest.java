package de.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Test suite for {@link ConstantGenerator}.
 */
public class ConstantGeneratorTest {

    private static final String MAIN_VALUE_SET_URL = "http://example.org/ValueSet/main";
    private static final String REFERENCED_VALUE_SET_URL = "http://example.org/ValueSet/referenced";
    private static final String SECOND_REFERENCED_VALUE_SET_URL = "http://example.org/ValueSet/referenced2";
    private static final String CODE_SYSTEM_URL = "http://example.org/CodeSystem/test";
    private static final String OTHER_CODE_SYSTEM_URL = "http://example.org/CodeSystem/other";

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
    public void testConstructorInitializesInstance() {
        final ConstantGenerator generator =
                new ConstantGenerator(packageRegistry, accessorProvider, filterCalculator);
        assertNotNull(generator);
    }

    // ------------------------------------------------------------------
    // Basic functionality of generateEnumConstants
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsReturnsEmptyListIfValueSetHasNoCompose() throws Exception {
        final IValueSetAccessor valueSet = valueSet(MAIN_VALUE_SET_URL, null);

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGenerateEnumConstantsReturnsEmptyListIfComposeHasNoIncludesAndNoExcludes() throws Exception {
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGenerateEnumConstantsFromCodeSystemConcepts() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("code-a", "Code A"), concept("code.b", "Code B"), concept("1code", "Code C")));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSet = valueSet(MAIN_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetOnlySystem(CODE_SYSTEM_URL)), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(3, result.size());
        Mockito.verify(accessorProvider).provideCodeSystemAccessor(Mockito.any(IBaseResource.class));
        Mockito.verify(filterCalculator, Mockito.never())
                .getMatchingConcepts(Mockito.anyString(), Mockito.any(), Mockito.any());
    }

    @Test
    public void testGenerateEnumConstantsFromEnumeratedValueSetConcepts() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("code-a", "Code A"), concept("code-b", "Code B")));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final ImmutableList<IConceptReferenceComponentAccessor> valueSetConcepts = ImmutableList.of(
                conceptReference("code-a", "Own display"),
                conceptReference("code-b", null),
                conceptReference("code-c", null));

        final IValueSetAccessor valueSet = valueSet(MAIN_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetSystemAndConcepts(CODE_SYSTEM_URL, valueSetConcepts)),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(3, result.size());
    }

    @Test
    public void testGenerateEnumConstantsUsingSingleFilter() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL, ImmutableList.of());
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(filterCalculator.getMatchingConcepts(MAIN_VALUE_SET_URL, filter, codeSystem))
                .thenReturn(ImmutableList.of(concept("filtered-a", "A"), concept("filtered-b", "B")));

        final IConceptSetComponentAccessor include =
                conceptSet(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(), ImmutableList.of(filter),
                        ImmutableList.of());
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(include), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
        Mockito.verify(filterCalculator).getMatchingConcepts(MAIN_VALUE_SET_URL, filter, codeSystem);
    }

    @Test
    public void testGenerateEnumConstantsFromReferencedValueSet() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("ref-a", "A"), concept("ref-b", "B")));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor referencedValueSet = valueSet(REFERENCED_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetOnlySystem(CODE_SYSTEM_URL)), ImmutableList.of()));
        registerValueSet(REFERENCED_VALUE_SET_URL, referencedValueSet);

        final IConceptSetComponentAccessor include =
                conceptSetOnlyValueSets(ImmutableList.of(canonicalValueSet(REFERENCED_VALUE_SET_URL)));
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(include), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
        Mockito.verify(accessorProvider).provideValueSetAccessor(Mockito.any(IBaseResource.class));
    }

    @Test
    public void testGenerateEnumConstantsThrowsIfComposeUsesExcludes() throws Exception {
        final IValueSetAccessor valueSet = valueSet(MAIN_VALUE_SET_URL,
                compose(ImmutableList.of(), ImmutableList.of(Mockito.mock(IConceptSetComponentAccessor.class))));

        try {
            constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException because exclusions are not supported");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("uses exclusions"));
        }
    }

    // ------------------------------------------------------------------
    // Edge cases and exception handling
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsThrowsNoSuchElementIfValueSetHasNoUrl() {
        final IValueSetAccessor valueSet = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(valueSet.getUrl()).thenReturn(Optional.empty());
        Mockito.when(valueSet.getCompose()).thenReturn(Optional.of(
                compose(ImmutableList.of(conceptSetOnlySystem(CODE_SYSTEM_URL)), ImmutableList.of())));

        try {
            constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a NoSuchElementException because the value set has no URL");
        } catch (final NoSuchElementException e) {
            // expected
        } catch (final GeneratorException e) {
            fail("Unexpected GeneratorException: " + e.getMessage());
        }
    }

    @Test
    public void testGenerateEnumConstantsIgnoresIncludeWithoutSystemAndWithoutReferencedValueSets() throws Exception {
        final IValueSetAccessor valueSet = valueSet(MAIN_VALUE_SET_URL,
                compose(ImmutableList.of(emptyConceptSet()), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertTrue(result.isEmpty());
        Mockito.verify(accessorProvider, Mockito.never()).provideCodeSystemAccessor(Mockito.any(IBaseResource.class));
    }

    @Test
    public void testGenerateEnumConstantsThrowsIfReferencedCodeSystemIsNotAvailable() throws Exception {
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(CODE_SYSTEM_URL)))
                .thenReturn(Optional.empty());

        final IValueSetAccessor valueSet = valueSet(MAIN_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetOnlySystem(CODE_SYSTEM_URL)), ImmutableList.of()));

        try {
            constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException because the code system cannot be loaded");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("which is not available"));
        }
    }

    @Test
    public void testGenerateEnumConstantsThrowsIfReferencedValueSetUriIsAmbiguous() throws Exception {
        final URI uri = new URI(REFERENCED_VALUE_SET_URL);
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, uri))
                .thenThrow(new AmbiguousResourceURIException(uri));

        final IConceptSetComponentAccessor include =
                conceptSetOnlyValueSets(ImmutableList.of(canonicalValueSet(REFERENCED_VALUE_SET_URL)));
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(include), ImmutableList.of()));

        try {
            constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException because the referenced value set is ambiguous");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("which is ambiguous"));
            assertTrue(e.getCause() instanceof AmbiguousResourceURIException);
        }
    }

    @Test
    public void testGenerateEnumConstantsThrowsIfResourceReferenceIsNoValidUri() throws Exception {
        final IConceptSetComponentAccessor include =
                conceptSetOnlySystem("http://example.org/CodeSystem/with space");
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(include), ImmutableList.of()));

        try {
            constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException because the reference is no valid URI");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("invalid"));
            assertTrue(e.getCause() instanceof java.net.URISyntaxException);
        }
        Mockito.verify(packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.any(FhirResourceType.class), Mockito.any(URI.class));
    }

    @Test
    public void testGenerateEnumConstantsDeduplicatesConstantsOfIdenticalIncludes() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("dup-a", "A"), concept("dup-b", "B"), concept("dup-c", "C")));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSet = valueSet(MAIN_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetOnlySystem(CODE_SYSTEM_URL), conceptSetOnlySystem(CODE_SYSTEM_URL)),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(3, result.size());
    }

    @Test
    public void testGenerateEnumConstantsCollapsesConceptsWithEqualCodes() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("same-code", "First"), concept("same-code", "Second")));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSet = valueSet(MAIN_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetOnlySystem(CODE_SYSTEM_URL)), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
    }

    @Test
    public void testGenerateEnumConstantsIntersectsMultipleFilters() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL, ImmutableList.of());
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor firstFilter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor secondFilter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(filterCalculator.getMatchingConcepts(MAIN_VALUE_SET_URL, firstFilter, codeSystem))
                .thenReturn(ImmutableList.of(concept("int-a", "A"), concept("int-b", "B")));
        Mockito.when(filterCalculator.getMatchingConcepts(MAIN_VALUE_SET_URL, secondFilter, codeSystem))
                .thenReturn(ImmutableList.of(concept("int-b", "B"), concept("int-c", "C")));

        final IConceptSetComponentAccessor include =
                conceptSet(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(),
                        ImmutableList.of(firstFilter, secondFilter), ImmutableList.of());
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(include), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
    }

    @Test
    public void testGenerateEnumConstantsPrefersFiltersOverEnumeratedConcepts() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL, ImmutableList.of());
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(filterCalculator.getMatchingConcepts(MAIN_VALUE_SET_URL, filter, codeSystem))
                .thenReturn(ImmutableList.of(concept("only-filtered", "Filtered")));

        final IConceptSetComponentAccessor include =
                conceptSet(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(), ImmutableList.of(filter),
                        ImmutableList.of(conceptReference("ignored-1", "one"), conceptReference("ignored-2", "two")));
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(include), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
    }

    @Test
    public void testGenerateEnumConstantsIntersectsMultipleReferencedValueSets() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("multi-p", "P"), concept("multi-q", "Q"), concept("multi-r", "R")));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        registerValueSet(REFERENCED_VALUE_SET_URL, valueSet(REFERENCED_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetOnlySystem(CODE_SYSTEM_URL)), ImmutableList.of())));
        // the second referenced value set selects only "multi-q" and "multi-r"
        final ICodeSystemAccessor restrictedCodeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("multi-q", "Q"), concept("multi-r", "R")));
        registerValueSet(SECOND_REFERENCED_VALUE_SET_URL, valueSet(SECOND_REFERENCED_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetSystemAndConcepts(CODE_SYSTEM_URL,
                        ImmutableList.of(conceptReference("multi-q", null), conceptReference("multi-r", null)))),
                        ImmutableList.of())));
        // reuse the same code system accessor for the second referenced value set
        Mockito.when(accessorProvider.provideCodeSystemAccessor(Mockito.any(IBaseResource.class)))
                .thenReturn(codeSystem, restrictedCodeSystem);

        final IConceptSetComponentAccessor include = conceptSetOnlyValueSets(ImmutableList.of(
                canonicalValueSet(REFERENCED_VALUE_SET_URL), canonicalValueSet(SECOND_REFERENCED_VALUE_SET_URL)));
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(include), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
    }

    @Test
    public void testGenerateEnumConstantsIntersectsReferencedValueSetWithCodeSystem() throws Exception {
        final ICodeSystemAccessor sharedCodeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("both-a", "A"), concept("both-b", "B"), concept("both-c", "C")));
        registerCodeSystem(CODE_SYSTEM_URL, sharedCodeSystem);

        // referenced value set selects both-a and both-b
        final ICodeSystemAccessor referencedCodeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("both-a", "A"), concept("both-b", "B")));
        registerValueSet(REFERENCED_VALUE_SET_URL, valueSet(REFERENCED_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetSystemAndConcepts(CODE_SYSTEM_URL,
                        ImmutableList.of(conceptReference("both-a", null), conceptReference("both-b", null)))),
                        ImmutableList.of())));

        final IConceptSetComponentAccessor include = conceptSetSystemAndValueSet(CODE_SYSTEM_URL,
                ImmutableList.of(canonicalValueSet(REFERENCED_VALUE_SET_URL)));
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(include), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = constantGenerator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
    }

    @Test
    public void testGenerateEnumConstantsProducesEmptyResultIfFiltersMatchNothing() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL, ImmutableList.of());
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(filterCalculator.getMatchingConcepts(MAIN_VALUE_SET_URL, filter, codeSystem))
                .thenReturn(ImmutableList.of());

        final IConceptSetComponentAccessor include =
                conceptSet(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(), ImmutableList.of(filter),
                        ImmutableList.of());
        final IValueSetAccessor valueSet =
                valueSet(MAIN_VALUE_SET_URL, compose(ImmutableList.of(include), ImmutableList.of()));

        assertTrue(constantGenerator.generateEnumConstants(valueSet).isEmpty());
    }

    // ------------------------------------------------------------------
    // Private helpers exercised directly (pure functions)
    // ------------------------------------------------------------------

    @Test
    public void testConvertCodeToConstantNameReplacesSeparatorsAndUpperCases() throws Exception {
        assertEquals("ABC", convertCodeToConstantName("abc"));
        assertEquals("A_B_C", convertCodeToConstantName("a-b.c"));
        assertEquals("ABC_DEF_GHI", convertCodeToConstantName("abc-def.ghi"));
        assertEquals("_X", convertCodeToConstantName("-x"));
        assertEquals("ALREADY_UPPER_1", convertCodeToConstantName("already-upper-1"));
    }

    @Test
    public void testConvertCodeToConstantNamePrefixesUnderscoreForLeadingDigit() throws Exception {
        assertEquals("_123", convertCodeToConstantName("123"));
        assertEquals("_1CODE", convertCodeToConstantName("1code"));
        assertFalse(convertCodeToConstantName("1code").startsWith("1"));
    }

    @Test
    public void testConvertCodeToConstantNameThrowsForEmptyCode() throws Exception {
        final Method method = ConstantGenerator.class
                .getDeclaredMethod("convertCodeToConstantName", String.class);
        method.setAccessible(true);

        try {
            method.invoke(constantGenerator, "");
            fail("Expected a StringIndexOutOfBoundsException for an empty code");
        } catch (final java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof StringIndexOutOfBoundsException);
        }
    }

    @Test
    public void testFindRelatedCodeSystemConceptMatchesByCode() throws Exception {
        final IConceptDefinitionComponentAccessor related = concept("related-code", "Related");
        final List<IConceptDefinitionComponentAccessor> codeSystemConcepts =
                ImmutableList.of(concept("other-code", "Other"), related);

        final Optional<IConceptDefinitionComponentAccessor> result =
                findRelatedCodeSystemConcept(conceptReference("related-code", null), codeSystemConcepts);

        assertTrue(result.isPresent());
        assertSame(related, result.get());
    }

    @Test
    public void testFindRelatedCodeSystemConceptSkipsConceptsWithoutCode() throws Exception {
        final List<IConceptDefinitionComponentAccessor> codeSystemConcepts =
                ImmutableList.of(concept(null, "No code"), concept("wanted", "Wanted"));

        final Optional<IConceptDefinitionComponentAccessor> result =
                findRelatedCodeSystemConcept(conceptReference("wanted", null), codeSystemConcepts);

        assertTrue(result.isPresent());
        assertEquals(Optional.of("Wanted"), result.get().getDisplay());
    }

    @Test
    public void testFindRelatedCodeSystemConceptReturnsEmptyIfNothingMatches() throws Exception {
        final List<IConceptDefinitionComponentAccessor> codeSystemConcepts =
                ImmutableList.of(concept("a", "A"), concept("b", "B"));

        final Optional<IConceptDefinitionComponentAccessor> result =
                findRelatedCodeSystemConcept(conceptReference("unknown", null), codeSystemConcepts);

        assertFalse(result.isPresent());
    }

    @Test
    public void testFindRelatedCodeSystemConceptReturnsEmptyForEmptyConceptList() throws Exception {
        final Optional<IConceptDefinitionComponentAccessor> result =
                findRelatedCodeSystemConcept(conceptReference("a", null), ImmutableList.of());

        assertFalse(result.isPresent());
    }

    @Test
    public void testDisplayForValueSetConceptPrefersOwnDisplay() throws Exception {
        final List<IConceptDefinitionComponentAccessor> codeSystemConcepts =
                ImmutableList.of(concept("code-a", "Code system display"));

        final Optional<String> result =
                displayForValueSetConcept(conceptReference("code-a", "Value set display"), codeSystemConcepts);

        assertEquals(Optional.of("Value set display"), result);
    }

    @Test
    public void testDisplayForValueSetConceptFallsBackToCodeSystemDisplay() throws Exception {
        final List<IConceptDefinitionComponentAccessor> codeSystemConcepts =
                ImmutableList.of(concept("code-a", "Code system display"));

        final Optional<String> result =
                displayForValueSetConcept(conceptReference("code-a", null), codeSystemConcepts);

        assertEquals(Optional.of("Code system display"), result);
    }

    @Test
    public void testDisplayForValueSetConceptIsEmptyIfNoDisplayIsAvailable() throws Exception {
        final List<IConceptDefinitionComponentAccessor> codeSystemConcepts =
                ImmutableList.of(concept("code-a", null));

        final Optional<String> result =
                displayForValueSetConcept(conceptReference("code-a", null), codeSystemConcepts);

        assertFalse(result.isPresent());
    }

    @Test
    public void testDisplayForValueSetConceptIsEmptyIfNoRelatedConceptExists() throws Exception {
        final Optional<String> result =
                displayForValueSetConcept(conceptReference("unknown", null), ImmutableList.of(concept("code-a", "A")));

        assertFalse(result.isPresent());
    }

    @Test
    public void testCalculateConstantIntersectionsKeepsOnlyCommonConstants() throws Exception {
        final ICodeSystemAccessor codeSystem = codeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(concept("i-a", "A"), concept("i-b", "B"), concept("i-c", "C")));
        registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSet = valueSet(MAIN_VALUE_SET_URL,
                compose(ImmutableList.of(conceptSetOnlySystem(CODE_SYSTEM_URL)), ImmutableList.of()));
        final Set<EnumConstant> all = new HashSet<>(constantGenerator.generateEnumConstants(valueSet));

        final Set<EnumConstant> partial = new HashSet<>();
        for (final EnumConstant constant : constantGenerator.generateEnumConstants(valueSet)) {
            if (partial.size() < 2) {
                partial.add(constant);
            }
        }

        assertEquals(all.size(), calculateConstantIntersections(all, all).size());
        assertEquals(partial.size(), calculateConstantIntersections(all, partial).size());
        assertTrue(calculateConstantIntersections(all, new HashSet<EnumConstant>()).isEmpty());
    }

    @Test
    public void testCalculateConstantIntersectionsRequiresIdenticalCodeSystem() throws Exception {
        final ICodeSystemAccessor firstCodeSystem =
                codeSystem(CODE_SYSTEM_URL, ImmutableList.of(concept("same-code", "Same")));
        final ICodeSystemAccessor secondCodeSystem =
                codeSystem(OTHER_CODE_SYSTEM_URL, ImmutableList.of(concept("same-code", "Same")));
        registerCodeSystem(CODE_SYSTEM_URL, firstCodeSystem);
        registerCodeSystem(OTHER_CODE_SYSTEM_URL, secondCodeSystem);

        final Set<EnumConstant> first = new HashSet<>(constantGenerator.generateEnumConstants(
                valueSet(MAIN_VALUE_SET_URL,
                        compose(ImmutableList.of(conceptSetOnlySystem(CODE_SYSTEM_URL)), ImmutableList.of()))));
        final Set<EnumConstant> second = new HashSet<>(constantGenerator.generateEnumConstants(
                valueSet(MAIN_VALUE_SET_URL,
                        compose(ImmutableList.of(conceptSetOnlySystem(OTHER_CODE_SYSTEM_URL)), ImmutableList.of()))));

        assertEquals(1, first.size());
        assertEquals(1, second.size());
        assertTrue(calculateConstantIntersections(first, second).isEmpty());
    }

    // ------------------------------------------------------------------
    // Fixtures / helpers
    // ------------------------------------------------------------------

    private static IValueSetAccessor valueSet(final String url, final IValueSetComposeComponentAccessor compose) {
        final IValueSetAccessor accessor = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(accessor.getCompose()).thenReturn(Optional.ofNullable(compose));
        return accessor;
    }

    private static IValueSetComposeComponentAccessor compose(
            final ImmutableList<IConceptSetComponentAccessor> includes,
            final ImmutableList<IConceptSetComponentAccessor> excludes) {
        final IValueSetComposeComponentAccessor compose = Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(compose.getInclude()).thenReturn(includes);
        Mockito.when(compose.getExclude()).thenReturn(excludes);
        return compose;
    }

    private static IConceptSetComponentAccessor conceptSet(final Optional<String> system,
            final ImmutableList<ICanonicalTypeAccessor> referencedValueSets,
            final ImmutableList<IConceptSetFilterComponentAccessor> filters,
            final ImmutableList<IConceptReferenceComponentAccessor> concepts) {
        final IConceptSetComponentAccessor accessor = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(accessor.getSystem()).thenReturn(system);
        Mockito.when(accessor.getValueSet()).thenReturn(referencedValueSets);
        Mockito.when(accessor.getFilter()).thenReturn(filters);
        Mockito.when(accessor.getConcept()).thenReturn(concepts);
        return accessor;
    }

    private static IConceptSetComponentAccessor conceptSetOnlySystem(final String systemUrl) {
        return conceptSet(Optional.of(systemUrl), ImmutableList.of(), ImmutableList.of(), ImmutableList.of());
    }

    private static IConceptSetComponentAccessor conceptSetOnlyValueSets(
            final ImmutableList<ICanonicalTypeAccessor> referencedValueSets) {
        return conceptSet(Optional.empty(), referencedValueSets, ImmutableList.of(), ImmutableList.of());
    }

    private static IConceptSetComponentAccessor conceptSetSystemAndValueSet(final String systemUrl,
            final ImmutableList<ICanonicalTypeAccessor> referencedValueSets) {
        return conceptSet(Optional.of(systemUrl), referencedValueSets, ImmutableList.of(), ImmutableList.of());
    }

    private static IConceptSetComponentAccessor conceptSetSystemAndConcepts(final String systemUrl,
            final ImmutableList<IConceptReferenceComponentAccessor> concepts) {
        return conceptSet(Optional.of(systemUrl), ImmutableList.of(), ImmutableList.of(), concepts);
    }

    private static IConceptSetComponentAccessor emptyConceptSet() {
        return conceptSet(Optional.empty(), ImmutableList.of(), ImmutableList.of(), ImmutableList.of());
    }

    private static ICanonicalTypeAccessor canonicalValueSet(final String url) {
        final ICanonicalTypeAccessor accessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(url));
        return accessor;
    }

    private static IConceptDefinitionComponentAccessor concept(final String code, final String display) {
        final IConceptDefinitionComponentAccessor accessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(accessor.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.ofNullable(display));
        Mockito.when(accessor.getChildConcept()).thenReturn(ImmutableList.of());
        Mockito.when(accessor.getProperty()).thenReturn(ImmutableList.of());
        return accessor;
    }

    private static IConceptReferenceComponentAccessor conceptReference(final String code, final String display) {
        final IConceptReferenceComponentAccessor accessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(accessor.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.ofNullable(display));
        return accessor;
    }

    private static ICodeSystemAccessor codeSystem(final String url,
            final ImmutableList<IConceptDefinitionComponentAccessor> concepts) {
        final ICodeSystemAccessor accessor = Mockito.mock(ICodeSystemAccessor.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(url));
        Mockito.when(accessor.getConcept()).thenReturn(concepts);
        return accessor;
    }

    private void registerCodeSystem(final String url, final ICodeSystemAccessor codeSystemAccessor) throws Exception {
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

    @SuppressWarnings("unchecked")
    private Optional<IConceptDefinitionComponentAccessor> findRelatedCodeSystemConcept(
            final IConceptReferenceComponentAccessor valueSetConcept,
            final List<IConceptDefinitionComponentAccessor> codeSystemConcepts) throws Exception {
        return (Optional<IConceptDefinitionComponentAccessor>) invokePrivate(
                "findRelatedCodeSystemConceptForValueSetConcept",
                new Class<?>[] { IConceptReferenceComponentAccessor.class, List.class },
                valueSetConcept, codeSystemConcepts);
    }

    @SuppressWarnings("unchecked")
    private Optional<String> displayForValueSetConcept(final IConceptReferenceComponentAccessor valueSetConcept,
            final List<IConceptDefinitionComponentAccessor> codeSystemConcepts) throws Exception {
        return (Optional<String>) invokePrivate("getDisplayForValueSetConcept",
                new Class<?>[] { IConceptReferenceComponentAccessor.class, List.class },
                valueSetConcept, codeSystemConcepts);
    }

    @SuppressWarnings("unchecked")
    private Set<EnumConstant> calculateConstantIntersections(final Set<EnumConstant> set1,
            final Set<EnumConstant> set2) throws Exception {
        return (Set<EnumConstant>) invokePrivate("calculateConstantIntersections",
                new Class<?>[] { Set.class, Set.class }, set1, set2);
    }

    private String convertCodeToConstantName(final String code) throws Exception {
        return (String) invokePrivate("convertCodeToConstantName", new Class<?>[] { String.class }, code);
    }

    private Object invokePrivate(final String methodName, final Class<?>[] parameterTypes,
            final Object... arguments) throws Exception {
        final Method method = ConstantGenerator.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        return method.invoke(constantGenerator, arguments);
    }
}
