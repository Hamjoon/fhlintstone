
package de.fhlintstone.generator.valueset;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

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

/**
 * Test case for {@link ConstantGenerator}.
 */
public class ConstantGeneratorTest {

    private static final String VALUE_SET_URL = "http://example.org/ValueSet/test-value-set";
    private static final String CODE_SYSTEM_URL = "http://example.org/CodeSystem/test-code-system";

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFilterCalculator filterCalculator;
    private ConstantGenerator generator;

    @Before
    public void setUp() {
        this.packageRegistry = mock(IPackageRegistry.class);
        this.accessorProvider = mock(IAccessorProvider.class);
        this.filterCalculator = mock(IFilterCalculator.class);
        this.generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
    }

    // ------------------------------------------------------------------
    // compose handling
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsWithoutCompose() throws Exception {
        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL, null);

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertNotNull(result);
        assertTrue("Expected no constants without a compose section", result.isEmpty());
        verify(this.packageRegistry, never()).getUniqueResource(any(FhirResourceType.class), any(URI.class));
    }

    @Test
    public void testGenerateEnumConstantsWithEmptyComposeSection() throws Exception {
        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertNotNull(result);
        assertTrue("Expected no constants for an empty compose section", result.isEmpty());
    }

    @Test(expected = NoSuchElementException.class)
    public void testGenerateEnumConstantsWithoutUrlThrowsNoSuchElement() throws Exception {
        final IValueSetAccessor valueSet = newValueSet(null, null);

        this.generator.generateEnumConstants(valueSet);
    }

    @Test
    public void testGenerateEnumConstantsWithExcludesThrowsGeneratorException() throws Exception {
        final IConceptSetComponentAccessor exclude =
                newInclude(Optional.of(CODE_SYSTEM_URL), ImmutableList.of(), ImmutableList.of(), ImmutableList.of());
        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(), ImmutableList.of(exclude)));

        try {
            this.generator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException because exclusions are not supported");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains("exclusions"));
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains(VALUE_SET_URL));
        }
        verify(this.packageRegistry, never()).getUniqueResource(any(FhirResourceType.class), any(URI.class));
    }

    // ------------------------------------------------------------------
    // includes referencing a code system
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsFromCompleteCodeSystem() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystem(CODE_SYSTEM_URL,
                newConcept("code-one", "Code One"),
                newConcept("code.two", "Code Two"));
        this.registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
        assertContainsConstant(result, CODE_SYSTEM_URL, "code-one");
        assertContainsConstant(result, CODE_SYSTEM_URL, "code.two");
        verify(this.accessorProvider).provideCodeSystemAccessor(any(IBaseResource.class));
    }

    @Test
    public void testGenerateEnumConstantsFromSelectedValueSetConcepts() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystem(CODE_SYSTEM_URL,
                newConcept("alpha", "Alpha"),
                newConcept("beta", "Beta"),
                newConcept("gamma", "Gamma"));
        this.registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final ImmutableList<IConceptReferenceComponentAccessor> concepts =
                ImmutableList.of(newConceptRef("beta", "Beta selected"), newConceptRef("gamma", null));
        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), concepts)), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
        assertContainsConstant(result, CODE_SYSTEM_URL, "beta");
        assertContainsConstant(result, CODE_SYSTEM_URL, "gamma");
    }

    @Test
    public void testGenerateEnumConstantsFromUnknownValueSetConceptCode() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystem(CODE_SYSTEM_URL, newConcept("known", "Known"));
        this.registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final ImmutableList<IConceptReferenceComponentAccessor> concepts =
                ImmutableList.of(newConceptRef("not-defined-in-code-system", null));
        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), concepts)), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
        assertContainsConstant(result, CODE_SYSTEM_URL, "not-defined-in-code-system");
    }

    @Test(expected = NoSuchElementException.class)
    public void testGenerateEnumConstantsWithValueSetConceptWithoutCodeThrows() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystem(CODE_SYSTEM_URL, newConcept("known", "Known"));
        this.registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final ImmutableList<IConceptReferenceComponentAccessor> concepts =
                ImmutableList.of(newConceptRef(null, "no code"));
        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), concepts)), ImmutableList.of()));

        this.generator.generateEnumConstants(valueSet);
    }

    @Test(expected = NoSuchElementException.class)
    public void testGenerateEnumConstantsWithCodeSystemConceptWithoutCodeThrows() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystem(CODE_SYSTEM_URL, newConcept(null, "no code"));
        this.registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of()));

        this.generator.generateEnumConstants(valueSet);
    }

    @Test
    public void testGenerateEnumConstantsFlattensConceptHierarchy() throws Exception {
        final IConceptDefinitionComponentAccessor child = newConcept("child-code", "Child");
        final IConceptDefinitionComponentAccessor parent = newConcept("parent-code", "Parent", child);
        final ICodeSystemAccessor codeSystem = newCodeSystem(CODE_SYSTEM_URL, parent);
        this.registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertTrue("Expected at least one constant", result.size() >= 1);
        // the nested concept must be reachable although a hierarchical code system
        // only returns the first layer by default
        assertContainsConstant(result, CODE_SYSTEM_URL, "child-code");
    }

    // ------------------------------------------------------------------
    // includes referencing filters
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsWithSingleFilter() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystem(CODE_SYSTEM_URL,
                newConcept("matching", "Matching"), newConcept("other", "Other"));
        this.registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filter = mock(IConceptSetFilterComponentAccessor.class);
        when(this.filterCalculator.getMatchingConcepts(eq(VALUE_SET_URL), eq(filter), any(ICodeSystemAccessor.class)))
                .thenReturn(ImmutableList.of(newConcept("matching", "Matching")));

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(filter), ImmutableList.of())), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
        assertContainsConstant(result, CODE_SYSTEM_URL, "matching");
        verify(this.filterCalculator, times(1))
                .getMatchingConcepts(anyString(), any(IConceptSetFilterComponentAccessor.class), any(ICodeSystemAccessor.class));
    }

    @Test
    public void testGenerateEnumConstantsWithMultipleFiltersCreatesIntersection() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystem(CODE_SYSTEM_URL,
                newConcept("first-only", "First only"),
                newConcept("both", "Both"),
                newConcept("second-only", "Second only"));
        this.registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor firstFilter = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor secondFilter = mock(IConceptSetFilterComponentAccessor.class);
        when(this.filterCalculator.getMatchingConcepts(eq(VALUE_SET_URL), eq(firstFilter), any(ICodeSystemAccessor.class)))
                .thenReturn(ImmutableList.of(newConcept("first-only", "First only"), newConcept("both", "Both")));
        when(this.filterCalculator.getMatchingConcepts(eq(VALUE_SET_URL), eq(secondFilter), any(ICodeSystemAccessor.class)))
                .thenReturn(ImmutableList.of(newConcept("both", "Both"), newConcept("second-only", "Second only")));

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(),
                        ImmutableList.of(firstFilter, secondFilter), ImmutableList.of())), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
        assertContainsConstant(result, CODE_SYSTEM_URL, "both");
    }

    @Test
    public void testGenerateEnumConstantsWithDisjunctFiltersCreatesEmptyResult() throws Exception {
        final ICodeSystemAccessor codeSystem = newCodeSystem(CODE_SYSTEM_URL,
                newConcept("a", "A"), newConcept("b", "B"));
        this.registerCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor firstFilter = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor secondFilter = mock(IConceptSetFilterComponentAccessor.class);
        when(this.filterCalculator.getMatchingConcepts(eq(VALUE_SET_URL), eq(firstFilter), any(ICodeSystemAccessor.class)))
                .thenReturn(ImmutableList.of(newConcept("a", "A")));
        when(this.filterCalculator.getMatchingConcepts(eq(VALUE_SET_URL), eq(secondFilter), any(ICodeSystemAccessor.class)))
                .thenReturn(ImmutableList.of(newConcept("b", "B")));

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(),
                        ImmutableList.of(firstFilter, secondFilter), ImmutableList.of())), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertTrue("Expected an empty result for disjunct filters", result.isEmpty());
    }

    // ------------------------------------------------------------------
    // includes referencing other value sets
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsFromReferencedValueSet() throws Exception {
        final String referencedCodeSystemUrl = "http://example.org/CodeSystem/referenced";
        final String referencedValueSetUrl = "http://example.org/ValueSet/referenced";
        this.registerCodeSystem(referencedCodeSystemUrl,
                newCodeSystem(referencedCodeSystemUrl, newConcept("ref-a", "Ref A"), newConcept("ref-b", "Ref B")));
        this.registerValueSet(referencedValueSetUrl, newValueSet(referencedValueSetUrl,
                newCompose(ImmutableList.of(newInclude(Optional.of(referencedCodeSystemUrl),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of())));

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.<String>empty(),
                        ImmutableList.of(canonical(referencedValueSetUrl)), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
        assertContainsConstant(result, referencedCodeSystemUrl, "ref-a");
        assertContainsConstant(result, referencedCodeSystemUrl, "ref-b");
    }

    @Test
    public void testGenerateEnumConstantsWithMultipleReferencedValueSetsCreatesIntersection() throws Exception {
        final String codeSystemAUrl = "http://example.org/CodeSystem/a";
        final String codeSystemBUrl = "http://example.org/CodeSystem/b";
        final String valueSetAUrl = "http://example.org/ValueSet/a";
        final String valueSetBUrl = "http://example.org/ValueSet/b";

        this.registerCodeSystem(codeSystemAUrl, newCodeSystem(codeSystemAUrl, newConcept("shared", "Shared"), newConcept("only-a", "Only A")));
        this.registerCodeSystem(codeSystemBUrl, newCodeSystem(codeSystemBUrl, newConcept("shared", "Shared"), newConcept("only-b", "Only B")));
        this.registerValueSet(valueSetAUrl, newValueSet(valueSetAUrl,
                newCompose(ImmutableList.of(newInclude(Optional.of(codeSystemAUrl),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of())));
        this.registerValueSet(valueSetBUrl, newValueSet(valueSetBUrl,
                newCompose(ImmutableList.of(newInclude(Optional.of(codeSystemBUrl),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of())));

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.<String>empty(),
                        ImmutableList.of(canonical(valueSetAUrl), canonical(valueSetBUrl)),
                        ImmutableList.of(), ImmutableList.of())), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
        assertContainsConstant(result, codeSystemAUrl, "shared");
    }

    @Test
    public void testGenerateEnumConstantsWithValueSetAndCodeSystemCreatesIntersection() throws Exception {
        final String subCodeSystemUrl = "http://example.org/CodeSystem/sub";
        final String subValueSetUrl = "http://example.org/ValueSet/sub";

        this.registerCodeSystem(subCodeSystemUrl, newCodeSystem(subCodeSystemUrl, newConcept("in-both", "In both"), newConcept("only-sub", "Only sub")));
        this.registerCodeSystem(CODE_SYSTEM_URL, newCodeSystem(CODE_SYSTEM_URL, newConcept("in-both", "In both"), newConcept("only-main", "Only main")));
        this.registerValueSet(subValueSetUrl, newValueSet(subValueSetUrl,
                newCompose(ImmutableList.of(newInclude(Optional.of(subCodeSystemUrl),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of())));

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(canonical(subValueSetUrl)), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
        assertContainsConstant(result, CODE_SYSTEM_URL, "in-both");
    }

    @Test
    public void testGenerateEnumConstantsWithEmptyIncludeProducesNoConstants() throws Exception {
        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.<String>empty(),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertTrue("Expected no constants for an include without system or value set", result.isEmpty());
        verify(this.packageRegistry, never()).getUniqueResource(any(FhirResourceType.class), any(URI.class));
    }

    @Test
    public void testGenerateEnumConstantsWithMultipleIncludesCollectsAllConstants() throws Exception {
        final String codeSystemOneUrl = "http://example.org/CodeSystem/one";
        final String codeSystemTwoUrl = "http://example.org/CodeSystem/two";
        this.registerCodeSystem(codeSystemOneUrl, newCodeSystem(codeSystemOneUrl, newConcept("one-code", "One")));
        this.registerCodeSystem(codeSystemTwoUrl, newCodeSystem(codeSystemTwoUrl, newConcept("two-code", "Two")));

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(
                        newInclude(Optional.of(codeSystemOneUrl), ImmutableList.of(), ImmutableList.of(), ImmutableList.of()),
                        newInclude(Optional.of(codeSystemTwoUrl), ImmutableList.of(), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
        assertContainsConstant(result, codeSystemOneUrl, "one-code");
        assertContainsConstant(result, codeSystemTwoUrl, "two-code");
    }

    // ------------------------------------------------------------------
    // resource loading errors
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsWithMissingCodeSystemThrowsGeneratorException() throws Exception {
        when(this.packageRegistry.getUniqueResource(eq(FhirResourceType.CODE_SYSTEM), any(URI.class)))
                .thenReturn(Optional.empty());

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of()));

        try {
            this.generator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for a missing code system");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains("not available"));
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains(CODE_SYSTEM_URL));
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains(VALUE_SET_URL));
        }
    }

    @Test
    public void testGenerateEnumConstantsWithMissingValueSetThrowsGeneratorException() throws Exception {
        final String missingValueSetUrl = "http://example.org/ValueSet/missing";
        when(this.packageRegistry.getUniqueResource(eq(FhirResourceType.VALUE_SET), any(URI.class)))
                .thenReturn(Optional.empty());

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.<String>empty(),
                        ImmutableList.of(canonical(missingValueSetUrl)), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        try {
            this.generator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for a missing value set");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains("not available"));
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains(missingValueSetUrl));
        }
    }

    @Test
    public void testGenerateEnumConstantsWithAmbiguousCodeSystemThrowsGeneratorException() throws Exception {
        final AmbiguousResourceURIException ambiguous = new AmbiguousResourceURIException(new URI(CODE_SYSTEM_URL));
        when(this.packageRegistry.getUniqueResource(eq(FhirResourceType.CODE_SYSTEM), any(URI.class)))
                .thenThrow(ambiguous);

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of()));

        try {
            this.generator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for an ambiguous code system reference");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains("ambiguous"));
            assertSame(ambiguous, e.getCause());
        }
    }

    @Test
    public void testGenerateEnumConstantsWithInvalidCodeSystemUriThrowsGeneratorException() throws Exception {
        final String invalidUrl = "http://ex ample/CodeSystem/broken";

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(invalidUrl),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of()));

        try {
            this.generator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for an invalid code system reference");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains("invalid"));
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains(invalidUrl));
        }
        verify(this.packageRegistry, never()).getUniqueResource(any(FhirResourceType.class), any(URI.class));
    }

    @Test
    public void testGenerateEnumConstantsWithInvalidValueSetUriThrowsGeneratorException() throws Exception {
        final String invalidUrl = "not a valid uri";

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.<String>empty(),
                        ImmutableList.of(canonical(invalidUrl)), ImmutableList.of(), ImmutableList.of())),
                        ImmutableList.of()));

        try {
            this.generator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for an invalid value set reference");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains("invalid"));
        }
    }

    @Test
    public void testGenerateEnumConstantsReturnsImmutableList() throws Exception {
        this.registerCodeSystem(CODE_SYSTEM_URL, newCodeSystem(CODE_SYSTEM_URL, newConcept("some-code", "Some")));

        final IValueSetAccessor valueSet = newValueSet(VALUE_SET_URL,
                newCompose(ImmutableList.of(newInclude(Optional.of(CODE_SYSTEM_URL),
                        ImmutableList.of(), ImmutableList.of(), ImmutableList.of())), ImmutableList.of()));

        final ImmutableList<EnumConstant> result = this.generator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
        try {
            result.add(EnumConstant.builder().withCode("x").withSystem(CODE_SYSTEM_URL).build());
            fail("Expected an immutable list");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // helper methods
    // ------------------------------------------------------------------

    private ConstantGenerator newGenerator() {
        return new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
    }

    private IValueSetAccessor newValueSet(final String url, final IValueSetComposeComponentAccessor compose) {
        final IValueSetAccessor valueSet = mock(IValueSetAccessor.class);
        when(valueSet.getUrl()).thenReturn(url == null ? Optional.empty() : Optional.of(url));
        when(valueSet.getCompose()).thenReturn(Optional.ofNullable(compose));
        return valueSet;
    }

    private IValueSetComposeComponentAccessor newCompose(
            final ImmutableList<IConceptSetComponentAccessor> includes,
            final ImmutableList<IConceptSetComponentAccessor> excludes) {
        final IValueSetComposeComponentAccessor compose = mock(IValueSetComposeComponentAccessor.class);
        when(compose.getInclude()).thenReturn(includes);
        when(compose.getExclude()).thenReturn(excludes);
        return compose;
    }

    private IConceptSetComponentAccessor newInclude(
            final Optional<String> system,
            final ImmutableList<ICanonicalTypeAccessor> valueSets,
            final ImmutableList<IConceptSetFilterComponentAccessor> filters,
            final ImmutableList<IConceptReferenceComponentAccessor> concepts) {
        final IConceptSetComponentAccessor include = mock(IConceptSetComponentAccessor.class);
        when(include.getSystem()).thenReturn(system);
        when(include.getValueSet()).thenReturn(valueSets);
        when(include.getFilter()).thenReturn(filters);
        when(include.getConcept()).thenReturn(concepts);
        return include;
    }

    private ICanonicalTypeAccessor canonical(final String url) {
        final ICanonicalTypeAccessor canonical = mock(ICanonicalTypeAccessor.class);
        when(canonical.getValue()).thenReturn(Optional.of(url));
        return canonical;
    }

    private IConceptReferenceComponentAccessor newConceptRef(final String code, final String display) {
        final IConceptReferenceComponentAccessor concept = mock(IConceptReferenceComponentAccessor.class);
        when(concept.getCode()).thenReturn(code == null ? Optional.empty() : Optional.of(code));
        when(concept.getDisplay()).thenReturn(display == null ? Optional.empty() : Optional.of(display));
        return concept;
    }

    private IConceptDefinitionComponentAccessor newConcept(final String code, final String display) {
        return newConcept(code, display, new IConceptDefinitionComponentAccessor[0]);
    }

    private IConceptDefinitionComponentAccessor newConcept(
            final String code, final String display, final IConceptDefinitionComponentAccessor... children) {
        final IConceptDefinitionComponentAccessor concept = mock(IConceptDefinitionComponentAccessor.class);
        when(concept.getCode()).thenReturn(code == null ? Optional.empty() : Optional.of(code));
        when(concept.getDisplay()).thenReturn(display == null ? Optional.empty() : Optional.of(display));
        when(concept.getProperty()).thenReturn(ImmutableList.of());
        when(concept.getChildConcept()).thenReturn(children.length == 0
                ? ImmutableList.of()
                : ImmutableList.copyOf(children));
        return concept;
    }

    private ICodeSystemAccessor newCodeSystem(
            final String url, final IConceptDefinitionComponentAccessor... concepts) {
        final ICodeSystemAccessor codeSystem = mock(ICodeSystemAccessor.class);
        when(codeSystem.getUrl()).thenReturn(Optional.of(url));
        when(codeSystem.getConcept()).thenReturn(concepts.length == 0
                ? ImmutableList.of()
                : ImmutableList.copyOf(concepts));
        return codeSystem;
    }

    private void registerCodeSystem(final String url, final ICodeSystemAccessor codeSystem) throws Exception {
        final IBaseResource resource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(url)))
                .thenReturn(Optional.of(resource));
        when(this.accessorProvider.provideCodeSystemAccessor(resource)).thenReturn(codeSystem);
    }

    private void registerValueSet(final String url, final IValueSetAccessor valueSet) throws Exception {
        final IBaseResource resource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, new URI(url)))
                .thenReturn(Optional.of(resource));
        when(this.accessorProvider.provideValueSetAccessor(resource)).thenReturn(valueSet);
    }

    private void assertContainsConstant(final List<EnumConstant> constants, final String system, final String code) {
        final EnumConstant expected = EnumConstant.builder().withCode(code).withSystem(system).build();
        assertTrue("Expected a constant for code '" + code + "' in system '" + system + "', but got " + constants,
                constants.stream().anyMatch(actual -> expected.equalsOnSystemAndCode(actual)));
    }
}
