
package de.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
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
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConstantGenerator}.
 */
public class ConstantGeneratorTest {

    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/test-codes";
    private static final String CODE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/test-codes";
    private static final String REFERENCED_VALUE_SET_URL_1 = "http://hl7.org/fhir/ValueSet/referenced-one";
    private static final String REFERENCED_VALUE_SET_URL_2 = "http://hl7.org/fhir/ValueSet/referenced-two";
    private static final String MISSING_RESOURCE_URL = "http://hl7.org/fhir/ValueSet/not-existing";

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFilterCalculator filterCalculator;
    private ConstantGenerator constantGenerator;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.filterCalculator = Mockito.mock(IFilterCalculator.class);
        this.constantGenerator = new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
    }

    // ------------------------------------------------------------------
    // compose handling
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsWithoutComposeReturnsEmptyList() throws Exception {
        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL, null);

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        Mockito.verify(this.packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.any(FhirResourceType.class), Mockito.any(URI.class));
    }

    @Test
    public void testGenerateEnumConstantsWithEmptyComposeReturnsEmptyList() throws Exception {
        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(Collections.<IConceptSetComponentAccessor>emptyList(),
                        Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        Mockito.verify(this.packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.any(FhirResourceType.class), Mockito.any(URI.class));
    }

    @Test
    public void testGenerateEnumConstantsWithExclusionsThrowsGeneratorException() throws Exception {
        final IConceptSetComponentAccessor exclude = mockInclude(
                Optional.<String>empty(),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(Collections.<IConceptSetComponentAccessor>emptyList(), ImmutableList.of(exclude)));

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for unsupported exclusions");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URL));
            assertThat(e.getMessage(), Matchers.containsString("exclusions"));
        }

        Mockito.verify(this.packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.any(FhirResourceType.class), Mockito.any(URI.class));
    }

    @Test
    public void testGenerateEnumConstantsWithIncludesAndExclusionsThrowsGeneratorException() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());
        final IConceptSetComponentAccessor exclude = mockInclude(
                Optional.<String>empty(),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), ImmutableList.of(exclude)));

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for unsupported exclusions");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("exclusions"));
        }
    }

    @Test
    public void testGenerateEnumConstantsWithoutUrlThrowsNoSuchElementException() throws Exception {
        final IValueSetAccessor valueSet = mockValueSet(null, null);

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a NoSuchElementException for a value set without URL");
        } catch (final NoSuchElementException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // complete code system
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsFromCompleteCodeSystem() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A"),
                        mockConceptDefinition("code-b", "Display B")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
        Mockito.verify(this.packageRegistry).getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(CODE_SYSTEM_URL));
        Mockito.verify(this.accessorProvider)
                .provideCodeSystemAccessor(Mockito.any(org.hl7.fhir.instance.model.api.IBaseResource.class));
    }

    @Test
    public void testGenerateEnumConstantsFromCodeSystemConceptsWithoutDisplay() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", null)));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
    }

    @Test
    public void testGenerateEnumConstantsFlattensConceptHierarchy() throws Exception {
        final IConceptDefinitionComponentAccessor child = mockConceptDefinition("child-code", "Child display");
        final IConceptDefinitionComponentAccessor parent = mockConceptDefinition("parent-code", "Parent display");
        Mockito.when(parent.getChildConcept()).thenReturn(ImmutableList.of(child));

        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL, ImmutableList.of(parent));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertThat(result.size(), Matchers.greaterThanOrEqualTo(1));
    }

    @Test
    public void testGenerateEnumConstantsConvertsCodesToConstantNames() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("2024-01-01", "Date"),
                        mockConceptDefinition("some.code", "Dotted"),
                        mockConceptDefinition("PLAIN", "Plain"),
                        mockConceptDefinition("mixed-case-Code", "Mixed")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertEquals(4, result.size());
    }

    // ------------------------------------------------------------------
    // selected concepts
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsFromSelectedConcepts() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A"),
                        mockConceptDefinition("code-b", "Display B"),
                        mockConceptDefinition("code-c", "Display C")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                ImmutableList.of(mockConceptReference("code-a", "Own display"),
                        mockConceptReference("code-b", null),
                        mockConceptReference("unknown-code", null)));

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertEquals(3, result.size());
        Mockito.verify(this.accessorProvider, Mockito.never())
                .provideValueSetAccessor(Mockito.any(org.hl7.fhir.instance.model.api.IBaseResource.class));
    }

    @Test
    public void testGenerateEnumConstantsWithConceptWithoutCodeThrowsNoSuchElementException() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                ImmutableList.of(mockConceptReference(null, "No code")));

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a NoSuchElementException for a concept without code");
        } catch (final NoSuchElementException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // filters
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsWithSingleFilterUsesFilterCalculator() throws Exception {
        final IConceptDefinitionComponentAccessor matchingConcept = mockConceptDefinition("filtered-code", "Filtered");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A"), matchingConcept));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filter = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                ImmutableList.of(filter),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        Mockito.when(this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem))
                .thenReturn(ImmutableList.of(matchingConcept));

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
        Mockito.verify(this.filterCalculator).getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
    }

    @Test
    public void testGenerateEnumConstantsWithMultipleFiltersCreatesIntersection() throws Exception {
        final IConceptDefinitionComponentAccessor conceptA = mockConceptDefinition("code-a", "Display A");
        final IConceptDefinitionComponentAccessor conceptB = mockConceptDefinition("code-b", "Display B");
        final IConceptDefinitionComponentAccessor conceptC = mockConceptDefinition("code-c", "Display C");

        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(conceptA, conceptB, conceptC));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filterOne = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor filterTwo = Mockito.mock(IConceptSetFilterComponentAccessor.class);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                ImmutableList.of(filterOne, filterTwo),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        Mockito.when(this.filterCalculator.getMatchingConcepts(Mockito.eq(VALUE_SET_URL),
                Mockito.any(IConceptSetFilterComponentAccessor.class), Mockito.any(ICodeSystemAccessor.class)))
                .thenReturn(ImmutableList.of(conceptA, conceptB))
                .thenReturn(ImmutableList.of(conceptB, conceptC));

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
        Mockito.verify(this.filterCalculator, Mockito.times(2))
                .getMatchingConcepts(Mockito.eq(VALUE_SET_URL),
                        Mockito.any(IConceptSetFilterComponentAccessor.class), Mockito.any(ICodeSystemAccessor.class));
    }

    @Test
    public void testGenerateEnumConstantsWithEmptyFilterResultReturnsEmptyList() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filter = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                ImmutableList.of(filter),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        Mockito.when(this.filterCalculator.getMatchingConcepts(Mockito.eq(VALUE_SET_URL),
                Mockito.any(IConceptSetFilterComponentAccessor.class), Mockito.any(ICodeSystemAccessor.class)))
                .thenReturn(ImmutableList.<IConceptDefinitionComponentAccessor>of());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testGenerateEnumConstantsPropagatesFilterCalculatorException() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetFilterComponentAccessor filter = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                ImmutableList.of(filter),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final GeneratorException expected = new GeneratorException("filter calculation failed");
        Mockito.when(this.filterCalculator.getMatchingConcepts(Mockito.eq(VALUE_SET_URL),
                Mockito.any(IConceptSetFilterComponentAccessor.class), Mockito.any(ICodeSystemAccessor.class)))
                .thenThrow(expected);

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected the GeneratorException of the filter calculator to be propagated");
        } catch (final GeneratorException e) {
            assertSame(expected, e);
        }
    }

    // ------------------------------------------------------------------
    // referenced value sets
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsWithMultipleReferencedValueSetsCreatesIntersection() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A"),
                        mockConceptDefinition("code-b", "Display B"),
                        mockConceptDefinition("code-c", "Display C")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor referencedValueSetOne = mockValueSet(REFERENCED_VALUE_SET_URL_1,
                mockCompose(ImmutableList.of(mockInclude(Optional.of(CODE_SYSTEM_URL),
                        Collections.<ICanonicalTypeAccessor>emptyList(),
                        Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                        ImmutableList.of(mockConceptReference("code-a", null), mockConceptReference("code-b", null)))),
                        Collections.<IConceptSetComponentAccessor>emptyList()));

        final IValueSetAccessor referencedValueSetTwo = mockValueSet(REFERENCED_VALUE_SET_URL_2,
                mockCompose(ImmutableList.of(mockInclude(Optional.of(CODE_SYSTEM_URL),
                        Collections.<ICanonicalTypeAccessor>emptyList(),
                        Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                        ImmutableList.of(mockConceptReference("code-b", null), mockConceptReference("code-c", null)))),
                        Collections.<IConceptSetComponentAccessor>emptyList()));

        stubValueSet(REFERENCED_VALUE_SET_URL_1, referencedValueSetOne);
        stubValueSet(REFERENCED_VALUE_SET_URL_2, referencedValueSetTwo);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.<String>empty(),
                ImmutableList.of(mockCanonical(REFERENCED_VALUE_SET_URL_1), mockCanonical(REFERENCED_VALUE_SET_URL_2)),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertEquals(1, result.size());
        Mockito.verify(this.packageRegistry).getUniqueResource(FhirResourceType.VALUE_SET,
                new URI(REFERENCED_VALUE_SET_URL_1));
        Mockito.verify(this.packageRegistry).getUniqueResource(FhirResourceType.VALUE_SET,
                new URI(REFERENCED_VALUE_SET_URL_2));
    }

    @Test
    public void testGenerateEnumConstantsWithReferencedValueSetAndCodeSystemCreatesIntersection() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A"),
                        mockConceptDefinition("code-b", "Display B"),
                        mockConceptDefinition("code-c", "Display C")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IValueSetAccessor referencedValueSet = mockValueSet(REFERENCED_VALUE_SET_URL_1,
                mockCompose(ImmutableList.of(mockInclude(Optional.of(CODE_SYSTEM_URL),
                        Collections.<ICanonicalTypeAccessor>emptyList(),
                        Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                        ImmutableList.of(mockConceptReference("code-a", null), mockConceptReference("code-b", null)))),
                        Collections.<IConceptSetComponentAccessor>emptyList()));
        stubValueSet(REFERENCED_VALUE_SET_URL_1, referencedValueSet);

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                ImmutableList.of(mockCanonical(REFERENCED_VALUE_SET_URL_1)),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
    }

    @Test
    public void testGenerateEnumConstantsWithMultipleIncludesCollectsAllConstants() throws Exception {
        final ICodeSystemAccessor codeSystem = mockCodeSystem(CODE_SYSTEM_URL,
                ImmutableList.of(mockConceptDefinition("code-a", "Display A"),
                        mockConceptDefinition("code-b", "Display B"),
                        mockConceptDefinition("code-c", "Display C")));
        stubCodeSystem(CODE_SYSTEM_URL, codeSystem);

        final IConceptSetComponentAccessor firstInclude = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                ImmutableList.of(mockConceptReference("code-a", null)));
        final IConceptSetComponentAccessor secondInclude = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                ImmutableList.of(mockConceptReference("code-c", null)));

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(firstInclude, secondInclude),
                        Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertEquals(2, result.size());
    }

    @Test
    public void testGenerateEnumConstantsWithEmptyIncludeReturnsEmptyList() throws Exception {
        final IConceptSetComponentAccessor include = mockInclude(
                Optional.<String>empty(),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        final ImmutableList<EnumConstant> result = this.constantGenerator.generateEnumConstants(valueSet);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        Mockito.verify(this.packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.any(FhirResourceType.class), Mockito.any(URI.class));
    }

    // ------------------------------------------------------------------
    // resource loading errors
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstantsWithMissingCodeSystemThrowsGeneratorException() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM,
                new URI(MISSING_RESOURCE_URL))).thenReturn(Optional.<org.hl7.fhir.instance.model.api.IBaseResource>empty());

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(MISSING_RESOURCE_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for a missing code system");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URL));
            assertThat(e.getMessage(), Matchers.containsString("not available"));
        }
    }

    @Test
    public void testGenerateEnumConstantsWithMissingReferencedValueSetThrowsGeneratorException() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET,
                new URI(MISSING_RESOURCE_URL))).thenReturn(Optional.<org.hl7.fhir.instance.model.api.IBaseResource>empty());

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.<String>empty(),
                ImmutableList.of(mockCanonical(MISSING_RESOURCE_URL)),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for a missing referenced value set");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URL));
            assertThat(e.getMessage(), Matchers.containsString("not available"));
        }
    }

    @Test
    public void testGenerateEnumConstantsWithAmbiguousCodeSystemThrowsGeneratorException() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(CODE_SYSTEM_URL)))
                .thenThrow(new AmbiguousResourceURIException(URI.create(CODE_SYSTEM_URL)));

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of(CODE_SYSTEM_URL),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for an ambiguous resource URI");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("ambiguous"));
            assertThat(e.getCause(), Matchers.instanceOf(AmbiguousResourceURIException.class));
        }
    }

    @Test
    public void testGenerateEnumConstantsWithInvalidCodeSystemReferenceThrowsGeneratorException() throws Exception {
        final IConceptSetComponentAccessor include = mockInclude(
                Optional.of("this is not a valid uri"),
                Collections.<ICanonicalTypeAccessor>emptyList(),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for an invalid resource reference");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URL));
            assertThat(e.getMessage(), Matchers.containsString("invalid"));
            assertThat(e.getCause(), Matchers.instanceOf(java.net.URISyntaxException.class));
        }
    }

    @Test
    public void testGenerateEnumConstantsWithInvalidReferencedValueSetThrowsGeneratorException() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET,
                new URI("also not valid"))).thenThrow(new java.net.URISyntaxException("invalid"));

        final IConceptSetComponentAccessor include = mockInclude(
                Optional.<String>empty(),
                ImmutableList.of(mockCanonical("also not valid")),
                Collections.<IConceptSetFilterComponentAccessor>emptyList(),
                Collections.<IConceptReferenceComponentAccessor>emptyList());

        final IValueSetAccessor valueSet = mockValueSet(VALUE_SET_URL,
                mockCompose(ImmutableList.of(include), Collections.<IConceptSetComponentAccessor>emptyList()));

        try {
            this.constantGenerator.generateEnumConstants(valueSet);
            fail("Expected a GeneratorException for an invalid resource reference");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URL));
            assertThat(e.getMessage(), Matchers.containsString("invalid"));
        }
    }

    // ------------------------------------------------------------------
    // helper methods
    // ------------------------------------------------------------------

    private IValueSetAccessor mockValueSet(final String url, final IValueSetComposeComponentAccessor compose) {
        final IValueSetAccessor valueSet = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(valueSet.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(valueSet.getCompose()).thenReturn(Optional.ofNullable(compose));
        return valueSet;
    }

    private IValueSetComposeComponentAccessor mockCompose(
            final List<IConceptSetComponentAccessor> includes, final List<IConceptSetComponentAccessor> excludes) {
        final IValueSetComposeComponentAccessor compose = Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(compose.getInclude()).thenReturn(ImmutableList.copyOf(includes));
        Mockito.when(compose.getExclude()).thenReturn(ImmutableList.copyOf(excludes));
        return compose;
    }

    private IConceptSetComponentAccessor mockInclude(
            final Optional<String> system,
            final List<ICanonicalTypeAccessor> valueSets,
            final List<IConceptSetFilterComponentAccessor> filters,
            final List<IConceptReferenceComponentAccessor> concepts) {
        final IConceptSetComponentAccessor include = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(include.getSystem()).thenReturn(system);
        Mockito.when(include.getValueSet()).thenReturn(ImmutableList.copyOf(valueSets));
        Mockito.when(include.getFilter()).thenReturn(ImmutableList.copyOf(filters));
        Mockito.when(include.getConcept()).thenReturn(ImmutableList.copyOf(concepts));
        return include;
    }

    private ICanonicalTypeAccessor mockCanonical(final String url) {
        final ICanonicalTypeAccessor canonical = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(canonical.getValue()).thenReturn(Optional.ofNullable(url));
        return canonical;
    }

    private IConceptReferenceComponentAccessor mockConceptReference(final String code, final String display) {
        final IConceptReferenceComponentAccessor concept = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getDisplay()).thenReturn(Optional.ofNullable(display));
        return concept;
    }

    private IConceptDefinitionComponentAccessor mockConceptDefinition(final String code, final String display) {
        final IConceptDefinitionComponentAccessor concept = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getDisplay()).thenReturn(Optional.ofNullable(display));
        Mockito.when(concept.getProperty()).thenReturn(ImmutableList.<IConceptPropertyComponentAccessorPlaceholder>of());
        Mockito.when(concept.getChildConcept())
                .thenReturn(ImmutableList.<IConceptDefinitionComponentAccessor>of());
        return concept;
    }

    private ICodeSystemAccessor mockCodeSystem(
            final String url, final List<IConceptDefinitionComponentAccessor> concepts) {
        final ICodeSystemAccessor codeSystem = Mockito.mock(ICodeSystemAccessor.class);
        Mockito.when(codeSystem.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(codeSystem.getConcept()).thenReturn(ImmutableList.copyOf(concepts));
        return codeSystem;
    }

    private void stubCodeSystem(final String url, final ICodeSystemAccessor codeSystem) throws Exception {
        final org.hl7.fhir.instance.model.api.IBaseResource resource = mockResource();
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(url)))
                .thenReturn(Optional.of(resource));
        Mockito.when(this.accessorProvider.provideCodeSystemAccessor(resource)).thenReturn(codeSystem);
    }

    private void stubValueSet(final String url, final IValueSetAccessor valueSet) throws Exception {
        final org.hl7.fhir.instance.model.api.IBaseResource resource = mockResource();
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, new URI(url)))
                .thenReturn(Optional.of(resource));
        Mockito.when(this.accessorProvider.provideValueSetAccessor(resource)).thenReturn(valueSet);
    }

    private org.hl7.fhir.instance.model.api.IBaseResource mockResource() {
        return Mockito.mock(org.hl7.fhir.instance.model.api.IBaseResource.class);
    }
}
