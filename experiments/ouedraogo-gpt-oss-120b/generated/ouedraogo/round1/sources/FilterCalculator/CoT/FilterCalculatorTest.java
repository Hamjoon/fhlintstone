package de.fhlintstone.generator.valueset;

import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.fhir.FhirUtilities;
import com.google.common.collect.ImmutableList;
import org.junit.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class FilterCalculatorTest {

    private FilterCalculator calculator;
    private MockedStatic<FhirUtilities> fhirUtilitiesMock;

    @Before
    public void setUp() {
        calculator = new FilterCalculator();
        // flattenConceptHierarchy is used in every public call – make it a pass‑through.
        fhirUtilitiesMock = Mockito.mockStatic(FhirUtilities.class);
        fhirUtilitiesMock.when(() -> FhirUtilities.flattenConceptHierarchy(anyList()))
                .thenAnswer(invocation -> ImmutableList.copyOf((List<?>) invocation.getArgument(0)));
    }

    @After
    public void tearDown() {
        fhirUtilitiesMock.close();
    }

    /* ----------------------------------------------------------------------
     * Helper methods to build minimal mock objects
     * ---------------------------------------------------------------------- */

    private IConceptPropertyComponentAccessor mockProperty(String code, String value, PrimitiveDatatype type) {
        IConceptPropertyComponentAccessor property = mock(IConceptPropertyComponentAccessor.class);
        when(property.getCode()).thenReturn(Optional.ofNullable(code));

        IPrimitiveTypeAccessor primitive = mock(IPrimitiveTypeAccessor.class);
        when(primitive.isType(type)).thenReturn(true);
        when(primitive.isType(argThat(t -> t != type))).thenReturn(false);

        StringifiedValue stringified = mock(StringifiedValue.class);
        when(stringified.getValue()).thenReturn(value);
        try {
            when(primitive.getStringifiedValue()).thenReturn(Optional.of(stringified));
        } catch (Exception e) {
            // never happens in the mock
        }

        when(property.getValue()).thenReturn(Optional.of(primitive));
        return property;
    }

    private IConceptDefinitionComponentAccessor mockConcept(String code,
                                                            List<IConceptPropertyComponentAccessor> properties,
                                                            List<IConceptDefinitionComponentAccessor> children) {
        IConceptDefinitionComponentAccessor concept = mock(IConceptDefinitionComponentAccessor.class);
        when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        when(concept.getProperty()).thenReturn(ImmutableList.copyOf(properties));
        when(concept.getChildConcept()).thenReturn(ImmutableList.copyOf(children));
        return concept;
    }

    private IConceptSetFilterComponentAccessor mockFilter(FilterOperator op,
                                                          String property,
                                                          String value) {
        IConceptSetFilterComponentAccessor filter = mock(IConceptSetFilterComponentAccessor.class);
        when(filter.getOp()).thenReturn(Optional.ofNullable(op));
        when(filter.getProperty()).thenReturn(Optional.ofNullable(property));
        when(filter.getValue()).thenReturn(Optional.ofNullable(value));
        return filter;
    }

    private ICodeSystemAccessor mockCodeSystem(List<IConceptDefinitionComponentAccessor> concepts) {
        ICodeSystemAccessor cs = mock(ICodeSystemAccessor.class);
        when(cs.getConcept()).thenReturn(ImmutableList.copyOf(concepts));
        return cs;
    }

    /* ----------------------------------------------------------------------
     * 1.  Basic validation – missing data → GeneratorException
     * ---------------------------------------------------------------------- */

    @Test(expected = GeneratorException.class)
    public void getMatchingConcepts_missingOpThrows() throws Exception {
        IConceptSetFilterComponentAccessor filter = mock(IConceptSetFilterComponentAccessor.class);
        when(filter.getOp()).thenReturn(Optional.empty());
        when(filter.getProperty()).thenReturn(Optional.of("any"));
        when(filter.getValue()).thenReturn(Optional.of("val"));
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }

    @Test(expected = GeneratorException.class)
    public void getMatchingConcepts_missingPropertyThrows() throws Exception {
        IConceptSetFilterComponentAccessor filter = mock(IConceptSetFilterComponentAccessor.class);
        when(filter.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));
        when(filter.getProperty()).thenReturn(Optional.empty());
        when(filter.getValue()).thenReturn(Optional.of("val"));
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }

    @Test(expected = GeneratorException.class)
    public void getMatchingConcepts_missingValueThrows() throws Exception {
        IConceptSetFilterComponentAccessor filter = mock(IConceptSetFilterComponentAccessor.class);
        when(filter.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));
        when(filter.getProperty()).thenReturn(Optional.of("code"));
        when(filter.getValue()).thenReturn(Optional.empty());
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }

    /* ----------------------------------------------------------------------
     * 2.  = (EQUAL) filter – normal path
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateEqualFilter_matchesProperty() throws Exception {
        // property "color" = "red"
        IConceptPropertyComponentAccessor prop = mockProperty("color", "red", PrimitiveDatatype.STRING);
        IConceptDefinitionComponentAccessor concept = mockConcept("c1", List.of(prop), Collections.emptyList());

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.EQUAL, "color", "red");
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(concept)));

        assertThat(result, contains(concept));
    }

    @Test(expected = GeneratorException.class)
    public void calculateEqualFilter_designationNotSupported() throws Exception {
        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.EQUAL, "designation", "any");
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }

    @Test(expected = GeneratorException.class)
    public void calculateEqualFilter_unsupportedDatatype() throws Exception {
        // integer type but filter property starts with a search‑semantics prefix (e.g. "eq")
        IConceptPropertyComponentAccessor prop = mockProperty("eq", "123", PrimitiveDatatype.INTEGER);
        IConceptDefinitionComponentAccessor concept = mockConcept("c1", List.of(prop), Collections.emptyList());

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.EQUAL, "eq", "123");
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(concept)));
    }

    /* ----------------------------------------------------------------------
     * 3.  ISA filter – concept hierarchy
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateIsAFilter_returnsConceptAndChildren() throws Exception {
        IConceptDefinitionComponentAccessor child = mockConcept("child", Collections.emptyList(), Collections.emptyList());
        IConceptDefinitionComponentAccessor parent = mockConcept("parent", Collections.emptyList(),
                List.of(child));

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.ISA, "concept", "parent");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(parent, child)));

        assertThat(res, containsInAnyOrder(parent, child));
    }

    @Test(expected = GeneratorException.class)
    public void calculateIsAFilter_invalidPropertyThrows() throws Exception {
        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.ISA, "code", "any");
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }

    /* ----------------------------------------------------------------------
     * 4.  DESCENDENTOF filter
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateDescendentOfFilter_returnsOnlyChildren() throws Exception {
        IConceptDefinitionComponentAccessor leaf = mockConcept("leaf", Collections.emptyList(), Collections.emptyList());
        IConceptDefinitionComponentAccessor child = mockConcept("child", Collections.emptyList(),
                List.of(leaf));
        IConceptDefinitionComponentAccessor parent = mockConcept("parent", Collections.emptyList(),
                List.of(child));

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.DESCENDENTOF, "concept", "parent");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(parent, child, leaf)));

        assertThat(res, containsInAnyOrder(child, leaf));
    }

    /* ----------------------------------------------------------------------
     * 5.  ISNOTA filter
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateIsNotAFilter_excludesConceptAndChildren() throws Exception {
        IConceptDefinitionComponentAccessor leaf = mockConcept("leaf", Collections.emptyList(), Collections.emptyList());
        IConceptDefinitionComponentAccessor child = mockConcept("child", Collections.emptyList(),
                List.of(leaf));
        IConceptDefinitionComponentAccessor parent = mockConcept("parent", Collections.emptyList(),
                List.of(child));
        IConceptDefinitionComponentAccessor other = mockConcept("other", Collections.emptyList(), Collections.emptyList());

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.ISNOTA, "concept", "parent");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(parent, child, leaf, other)));

        assertThat(res, contains(other));
    }

    /* ----------------------------------------------------------------------
     * 6.  REGEX filter – valid regex
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateRegexFilter_matchesCode() throws Exception {
        IConceptDefinitionComponentAccessor c1 = mockConcept("ABC123", Collections.emptyList(), Collections.emptyList());
        IConceptDefinitionComponentAccessor c2 = mockConcept("XYZ", Collections.emptyList(), Collections.emptyList());

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.REGEX, "code", "^ABC.*");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(c1, c2)));

        assertThat(res, contains(c1));
    }

    @Test(expected = GeneratorException.class)
    public void calculateRegexFilter_invalidPatternThrows() throws Exception {
        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.REGEX, "code", "[unclosed");
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }

    @Test(expected = GeneratorException.class)
    public void calculateRegexFilter_designationNotSupported() throws Exception {
        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.REGEX, "designation", ".*");
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }

    /* ----------------------------------------------------------------------
     * 7.  IN filter – comma separated list
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateInFilter_matchesValues() throws Exception {
        IConceptPropertyComponentAccessor p1 = mockProperty("color", "red", PrimitiveDatatype.STRING);
        IConceptPropertyComponentAccessor p2 = mockProperty("color", "blue", PrimitiveDatatype.STRING);
        IConceptDefinitionComponentAccessor c1 = mockConcept("c1", List.of(p1), Collections.emptyList());
        IConceptDefinitionComponentAccessor c2 = mockConcept("c2", List.of(p2), Collections.emptyList());

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.IN, "color", "red, green");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(c1, c2)));

        assertThat(res, contains(c1));
    }

    @Test
    public void calculateNotInFilter_excludesListedValues() throws Exception {
        IConceptPropertyComponentAccessor p1 = mockProperty("size", "S", PrimitiveDatatype.STRING);
        IConceptPropertyComponentAccessor p2 = mockProperty("size", "M", PrimitiveDatatype.STRING);
        IConceptDefinitionComponentAccessor c1 = mockConcept("c1", List.of(p1), Collections.emptyList());
        IConceptDefinitionComponentAccessor c2 = mockConcept("c2", List.of(p2), Collections.emptyList());

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.NOTIN, "size", "S");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(c1, c2)));

        assertThat(res, contains(c2));
    }

    /* ----------------------------------------------------------------------
     * 8.  GENERALIZES filter – upward hierarchy
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateGeneralizesFilter_returnsConceptAndParents() throws Exception {
        IConceptDefinitionComponentAccessor leaf = mockConcept("leaf", Collections.emptyList(), Collections.emptyList());
        IConceptDefinitionComponentAccessor parent = mockConcept("parent", Collections.emptyList(),
                List.of(leaf));
        IConceptDefinitionComponentAccessor grandParent = mockConcept("grand", Collections.emptyList(),
                List.of(parent));

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.GENERALIZES, "concept", "leaf");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter,
                        mockCodeSystem(List.of(leaf, parent, grandParent)));

        assertThat(res, containsInAnyOrder(leaf, parent, grandParent));
    }

    @Test(expected = GeneratorException.class)
    public void calculateGeneralizesFilter_invalidPropertyThrows() throws Exception {
        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.GENERALIZES, "code", "any");
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }

    /* ----------------------------------------------------------------------
     * 9.  CHILDOF filter – direct children only
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateChildOfFilter_returnsDirectChildren() throws Exception {
        IConceptDefinitionComponentAccessor child1 = mockConcept("c1", Collections.emptyList(), Collections.emptyList());
        IConceptDefinitionComponentAccessor child2 = mockConcept("c2", Collections.emptyList(), Collections.emptyList());
        IConceptDefinitionComponentAccessor parent = mockConcept("parent", Collections.emptyList(),
                List.of(child1, child2));

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.CHILDOF, "concept", "parent");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter,
                        mockCodeSystem(List.of(parent, child1, child2)));

        assertThat(res, containsInAnyOrder(child1, child2));
    }

    /* ----------------------------------------------------------------------
     * 10.  DESCENDENTLEAF filter – leaf descendants only
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateDescendentLeafFilter_returnsOnlyLeafChildren() throws Exception {
        IConceptDefinitionComponentAccessor leafA = mockConcept("leafA", Collections.emptyList(), Collections.emptyList());
        IConceptDefinitionComponentAccessor leafB = mockConcept("leafB", Collections.emptyList(), Collections.emptyList());
        IConceptDefinitionComponentAccessor mid = mockConcept("mid", Collections.emptyList(),
                List.of(leafA));
        IConceptDefinitionComponentAccessor parent = mockConcept("parent", Collections.emptyList(),
                List.of(mid, leafB));

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.DESCENDENTLEAF, "concept", "parent");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter,
                        mockCodeSystem(List.of(parent, mid, leafA, leafB)));

        assertThat(res, containsInAnyOrder(leafA, leafB));
    }

    /* ----------------------------------------------------------------------
     * 11.  EXISTS filter – true / false handling
     * ---------------------------------------------------------------------- */

    @Test
    public void calculateExistsFilter_trueMatchesWhenPropertyPresent() throws Exception {
        IConceptPropertyComponentAccessor prop = mockProperty("active", "true", PrimitiveDatatype.STRING);
        IConceptDefinitionComponentAccessor concept = mockConcept("c1", List.of(prop), Collections.emptyList());

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.EXISTS, "active", "true");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(concept)));

        assertThat(res, contains(concept));
    }

    @Test
    public void calculateExistsFilter_falseMatchesWhenPropertyAbsent() throws Exception {
        IConceptDefinitionComponentAccessor concept = mockConcept("c1", Collections.emptyList(), Collections.emptyList());

        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.EXISTS, "active", "false");
        ImmutableList<IConceptDefinitionComponentAccessor> res =
                calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(List.of(concept)));

        assertThat(res, contains(concept));
    }

    @Test(expected = GeneratorException.class)
    public void calculateExistsFilter_invalidValueThrows() throws Exception {
        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.EXISTS, "active", "maybe");
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }

    /* ----------------------------------------------------------------------
     * 12.  Edge case – filter property not 'concept' for a concept‑only operator
     * ---------------------------------------------------------------------- */

    @Test(expected = GeneratorException.class)
    public void getMatchingConcepts_childOf_invalidPropertyThrows() throws Exception {
        IConceptSetFilterComponentAccessor filter = mockFilter(FilterOperator.CHILDOF, "code", "any");
        calculator.getMatchingConcepts("vsUrl", filter, mockCodeSystem(Collections.emptyList()));
    }
}
