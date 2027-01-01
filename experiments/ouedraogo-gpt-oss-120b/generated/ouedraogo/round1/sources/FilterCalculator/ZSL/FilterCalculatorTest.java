package de.fhlintstone.generator.valueset;

import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FilterCalculatorTest {

    private static final String VALUESET_URL = "http://example.org/ValueSet/test";

    /* -------------------------------------------------------------
     * Simple concrete test doubles for the accessor interfaces
     * ------------------------------------------------------------- */

    private static class SimplePrimitive implements IPrimitiveTypeAccessor {
        private final PrimitiveDatatype type;
        private final String value;
        private final StringifiedValue stringifiedValue;

        SimplePrimitive(PrimitiveDatatype type, String value) {
            this.type = type;
            this.value = value;
            this.stringifiedValue = Mockito.mock(StringifiedValue.class);
            Mockito.when(stringifiedValue.getValue()).thenReturn(value);
        }

        @Override
        public boolean isType(PrimitiveDatatype type) {
            return this.type == type;
        }

        @Override
        public Optional<StringifiedValue> getStringifiedValue() {
            return Optional.of(stringifiedValue);
        }

        // ---- methods from ITypeAccessor (no‑op stubs) ----
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
    }

    private static class SimpleProperty implements IConceptPropertyComponentAccessor {
        private final String code;
        private final IPrimitiveTypeAccessor value; // only primitive values are used in the tests

        SimpleProperty(String code, IPrimitiveTypeAccessor value) {
            this.code = code;
            this.value = value;
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(code);
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            return Optional.ofNullable(value);
        }

        // ---- methods from IBackboneElementAccessor (no‑op stubs) ----
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
    }

    private static class SimpleConcept implements IConceptDefinitionComponentAccessor {
        private final String code;
        private final List<IConceptPropertyComponentAccessor> properties = new ArrayList<>();
        private final List<IConceptDefinitionComponentAccessor> children = new ArrayList<>();

        SimpleConcept(String code) {
            this.code = code;
        }

        SimpleConcept addProperty(IConceptPropertyComponentAccessor property) {
            properties.add(property);
            return this;
        }

        SimpleConcept addChild(SimpleConcept child) {
            children.add(child);
            return this;
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(code);
        }

        @Override
        public Optional<String> getDisplay() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            return ImmutableList.copyOf(properties);
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            return ImmutableList.copyOf(children);
        }

        // ---- methods from IBackboneElementAccessor (no‑op stubs) ----
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
    }

    private static class SimpleCodeSystem implements ICodeSystemAccessor {
        private final List<IConceptDefinitionComponentAccessor> concepts;

        SimpleCodeSystem(List<IConceptDefinitionComponentAccessor> concepts) {
            this.concepts = concepts;
        }

        @Override
        public Optional<String> getName() { return Optional.empty(); }

        @Override
        public Optional<String> getUrl() { return Optional.of(VALUESET_URL); }

        @Override
        public Optional<String> getDescription() { return Optional.empty(); }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() {
            return ImmutableList.copyOf(concepts);
        }

        // ---- methods from IMetadataResourceAccessor (no‑op stubs) ----
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public Optional<String> getContact() { return Optional.empty(); }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public Optional<String> getCaseSensitive() { return Optional.empty(); }
        @Override public Optional<String> getCompositional() { return Optional.empty(); }
        @Override public Optional<String> getVersionNeeded() { return Optional.empty(); }
        @Override public Optional<String> getContent() { return Optional.empty(); }
        @Override public Optional<String> getCount() { return Optional.empty(); }
        @Override public Optional<String> getFilter() { return Optional.empty(); }
        @Override public Optional<String> getProperty() { return Optional.empty(); }
    }

    private static class SimpleFilter implements IConceptSetFilterComponentAccessor {
        private final FilterOperator op;
        private final String property;
        private final String value;

        SimpleFilter(FilterOperator op, String property, String value) {
            this.op = op;
            this.property = property;
            this.value = value;
        }

        @Override
        public Optional<FilterOperator> getOp() {
            return Optional.ofNullable(op);
        }

        @Override
        public Optional<String> getProperty() {
            return Optional.ofNullable(property);
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(value);
        }

        // ---- methods from IBackboneElementAccessor (no‑op stubs) ----
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
    }

    /* -------------------------------------------------------------
     * Helper to build a small hierarchy used by many tests
     * ------------------------------------------------------------- */
    private static ImmutableList<IConceptDefinitionComponentAccessor> buildHierarchy() {
        // root A
        SimpleConcept conceptA = new SimpleConcept("A");
        // child B of A
        SimpleConcept conceptB = new SimpleConcept("B");
        // leaf C of B
        SimpleConcept conceptC = new SimpleConcept("C");

        conceptB.addChild(conceptC);
        conceptA.addChild(conceptB);

        // unrelated concept D
        SimpleConcept conceptD = new SimpleConcept("D");

        return ImmutableList.of(conceptA, conceptB, conceptC, conceptD);
    }

    /* -------------------------------------------------------------
     * 1. Equal filter – happy path
     * ------------------------------------------------------------- */
    @Test
    public void testCalculateEqualFilterMatchesProperty() throws Exception {
        SimplePrimitive colour = new SimplePrimitive(PrimitiveDatatype.STRING, "red");
        SimpleProperty colourProp = new SimpleProperty("color", colour);
        SimpleConcept concept = new SimpleConcept("X").addProperty(colourProp);

        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.singletonList(concept));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.EQUAL, "color", "red");

        FilterCalculator calc = new FilterCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result = calc.getMatchingConcepts(VALUESET_URL, filter, cs);

        assertThat(result, hasSize(1));
        assertThat(result.get(0).getCode().orElse(""), is("X"));
    }

    @Test(expected = GeneratorException.class)
    public void testCalculateEqualFilterOnDesignationThrows() throws Exception {
        SimpleConcept concept = new SimpleConcept("X");
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.singletonList(concept));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.EQUAL, "designation", "any");

        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testCalculateEqualFilterUnsupportedDatatypeThrows() throws Exception {
        // Boolean is not supported according to the implementation
        SimplePrimitive boolPrim = new SimplePrimitive(PrimitiveDatatype.BOOLEAN, "true");
        SimpleProperty boolProp = new SimpleProperty("active", boolPrim);
        SimpleConcept concept = new SimpleConcept("X").addProperty(boolProp);

        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.singletonList(concept));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.EQUAL, "active", "true");

        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testCalculateEqualFilterIntegerWithSearchSemanticsThrows() throws Exception {
        // property code starts with "eq" which matches the SEARCH_SEMANTICS_PREFIX
        SimplePrimitive intPrim = new SimplePrimitive(PrimitiveDatatype.INTEGER, "5");
        SimpleProperty intProp = new SimpleProperty("eqAge", intPrim);
        SimpleConcept concept = new SimpleConcept("X").addProperty(intProp);

        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.singletonList(concept));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.EQUAL, "eqAge", "5");

        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    /* -------------------------------------------------------------
     * 2. is-a filter
     * ------------------------------------------------------------- */
    @Test
    public void testIsAFilterReturnsConceptAndAllChildren() throws Exception {
        ImmutableList<IConceptDefinitionComponentAccessor> hierarchy = buildHierarchy();
        ICodeSystemAccessor cs = new SimpleCodeSystem(hierarchy);
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.ISA, "concept", "A");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        // Expect A, B, C (the transitive children)
        assertThat(result, containsInAnyOrder(
                hasProperty("code", is(Optional.of("A"))),
                hasProperty("code", is(Optional.of("B"))),
                hasProperty("code", is(Optional.of("C")))
        ));
        assertThat(result, not(hasItem(hasProperty("code", is(Optional.of("D"))))));
    }

    @Test(expected = GeneratorException.class)
    public void testIsAFilterInvalidPropertyThrows() throws Exception {
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.emptyList());
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.ISA, "code", "A");
        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    /* -------------------------------------------------------------
     * 3. descendent‑of filter
     * ------------------------------------------------------------- */
    @Test
    public void testDescendentOfFilterReturnsOnlyChildren() throws Exception {
        ImmutableList<IConceptDefinitionComponentAccessor> hierarchy = buildHierarchy();
        ICodeSystemAccessor cs = new SimpleCodeSystem(hierarchy);
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.DESCENDENTOF, "concept", "A");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        assertThat(result, containsInAnyOrder(
                hasProperty("code", is(Optional.of("B"))),
                hasProperty("code", is(Optional.of("C")))
        ));
        assertThat(result, not(hasItem(hasProperty("code", is(Optional.of("A"))))));
    }

    /* -------------------------------------------------------------
     * 4. is‑not‑a filter
     * ------------------------------------------------------------- */
    @Test
    public void testIsNotAFilterExcludesConceptAndChildren() throws Exception {
        ImmutableList<IConceptDefinitionComponentAccessor> hierarchy = buildHierarchy();
        ICodeSystemAccessor cs = new SimpleCodeSystem(hierarchy);
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.ISNOTA, "concept", "A");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        // Only D should remain
        assertThat(result, hasSize(1));
        assertThat(result.get(0).getCode().orElse(""), is("D"));
    }

    /* -------------------------------------------------------------
     * 5. regex filter – code and property
     * ------------------------------------------------------------- */
    @Test
    public void testRegexFilterOnCodeMatches() throws Exception {
        SimpleConcept c1 = new SimpleConcept("abc123");
        SimpleConcept c2 = new SimpleConcept("def456");
        ICodeSystemAccessor cs = new SimpleCodeSystem(List.of(c1, c2));

        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.REGEX, "code", "abc\\d+");
        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        assertThat(result, hasSize(1));
        assertThat(result.get(0).getCode().orElse(""), is("abc123"));
    }

    @Test
    public void testRegexFilterOnPropertyMatches() throws Exception {
        SimplePrimitive prim = new SimplePrimitive(PrimitiveDatatype.STRING, "HelloWorld");
        SimpleProperty prop = new SimpleProperty("title", prim);
        SimpleConcept concept = new SimpleConcept("X").addProperty(prop);

        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.singletonList(concept));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.REGEX, "title", "Hello.*");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        assertThat(result, hasSize(1));
        assertThat(result.get(0).getCode().orElse(""), is("X"));
    }

    @Test(expected = GeneratorException.class)
    public void testRegexFilterInvalidPatternThrows() throws Exception {
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.emptyList());
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.REGEX, "code", "[unclosed");
        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testRegexFilterOnDesignationNotSupported() throws Exception {
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.emptyList());
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.REGEX, "designation", ".*");
        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    /* -------------------------------------------------------------
     * 6. in / not‑in filters
     * ------------------------------------------------------------- */
    @Test
    public void testInFilterSelectsMatchingValues() throws Exception {
        SimplePrimitive p1 = new SimplePrimitive(PrimitiveDatatype.STRING, "active");
        SimpleProperty prop1 = new SimpleProperty("status", p1);
        SimpleConcept c1 = new SimpleConcept("C1").addProperty(prop1);

        SimplePrimitive p2 = new SimplePrimitive(PrimitiveDatatype.STRING, "inactive");
        SimpleProperty prop2 = new SimpleProperty("status", p2);
        SimpleConcept c2 = new SimpleConcept("C2").addProperty(prop2);

        ICodeSystemAccessor cs = new SimpleCodeSystem(List.of(c1, c2));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.IN, "status", "active, pending");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        assertThat(result, hasSize(1));
        assertThat(result.get(0).getCode().orElse(""), is("C1"));
    }

    @Test
    public void testNotInFilterExcludesMatchingValues() throws Exception {
        SimplePrimitive p1 = new SimplePrimitive(PrimitiveDatatype.STRING, "active");
        SimpleProperty prop1 = new SimpleProperty("status", p1);
        SimpleConcept c1 = new SimpleConcept("C1").addProperty(prop1);

        SimplePrimitive p2 = new SimplePrimitive(PrimitiveDatatype.STRING, "inactive");
        SimpleProperty prop2 = new SimpleProperty("status", p2);
        SimpleConcept c2 = new SimpleConcept("C2").addProperty(prop2);

        ICodeSystemAccessor cs = new SimpleCodeSystem(List.of(c1, c2));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.NOTIN, "status", "active, pending");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        assertThat(result, hasSize(1));
        assertThat(result.get(0).getCode().orElse(""), is("C2"));
    }

    /* -------------------------------------------------------------
     * 7. generalizes filter
     * ------------------------------------------------------------- */
    @Test
    public void testGeneralizesFilterReturnsConceptAndParents() throws Exception {
        // Build parent P -> child C
        SimpleConcept parent = new SimpleConcept("P");
        SimpleConcept child = new SimpleConcept("C");
        parent.addChild(child);

        ICodeSystemAccessor cs = new SimpleCodeSystem(List.of(parent, child));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.GENERALIZES, "concept", "C");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        // Expect both C and its parent P
        assertThat(result, containsInAnyOrder(
                hasProperty("code", is(Optional.of("C"))),
                hasProperty("code", is(Optional.of("P")))
        ));
    }

    @Test(expected = GeneratorException.class)
    public void testGeneralizesFilterInvalidPropertyThrows() throws Exception {
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.emptyList());
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.GENERALIZES, "code", "X");
        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    /* -------------------------------------------------------------
     * 8. child‑of filter
     * ------------------------------------------------------------- */
    @Test
    public void testChildOfFilterReturnsDirectChildrenOnly() throws Exception {
        SimpleConcept parent = new SimpleConcept("P");
        SimpleConcept child1 = new SimpleConcept("C1");
        SimpleConcept child2 = new SimpleConcept("C2");
        SimpleConcept grandChild = new SimpleConcept("GC");
        child1.addChild(grandChild);
        parent.addChild(child1).addChild(child2);

        ICodeSystemAccessor cs = new SimpleCodeSystem(List.of(parent, child1, child2, grandChild));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.CHILDOF, "concept", "P");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        // Should contain C1 and C2 but not GC
        assertThat(result, hasSize(2));
        assertThat(result, containsInAnyOrder(
                hasProperty("code", is(Optional.of("C1"))),
                hasProperty("code", is(Optional.of("C2")))
        ));
    }

    /* -------------------------------------------------------------
     * 9. descendent‑leaf filter
     * ------------------------------------------------------------- */
    @Test
    public void testDescendentLeafFilterReturnsOnlyLeafChildren() throws Exception {
        SimpleConcept parent = new SimpleConcept("P");
        SimpleConcept child = new SimpleConcept("C");
        SimpleConcept leaf1 = new SimpleConcept("L1");
        SimpleConcept leaf2 = new SimpleConcept("L2");
        child.addChild(leaf1).addChild(leaf2);
        parent.addChild(child);

        ICodeSystemAccessor cs = new SimpleCodeSystem(List.of(parent, child, leaf1, leaf2));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.DESCENDENTLEAF, "concept", "P");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        // Only leaf nodes L1 and L2 should be returned
        assertThat(result, hasSize(2));
        assertThat(result, containsInAnyOrder(
                hasProperty("code", is(Optional.of("L1"))),
                hasProperty("code", is(Optional.of("L2")))
        ));
    }

    /* -------------------------------------------------------------
     * 10. exists filter
     * ------------------------------------------------------------- */
    @Test
    public void testExistsFilterTrueMatchesWhenPropertyPresent() throws Exception {
        SimplePrimitive prim = new SimplePrimitive(PrimitiveDatatype.STRING, "note");
        SimpleProperty prop = new SimpleProperty("note", prim);
        SimpleConcept concept = new SimpleConcept("X").addProperty(prop);

        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.singletonList(concept));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.EXISTS, "note", "true");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        assertThat(result, hasSize(1));
        assertThat(result.get(0).getCode().orElse(""), is("X"));
    }

    @Test
    public void testExistsFilterFalseMatchesWhenPropertyAbsent() throws Exception {
        SimpleConcept concept = new SimpleConcept("X"); // no properties
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.singletonList(concept));
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.EXISTS, "note", "false");

        ImmutableList<IConceptDefinitionComponentAccessor> result = new FilterCalculator()
                .getMatchingConcepts(VALUESET_URL, filter, cs);

        assertThat(result, hasSize(1));
        assertThat(result.get(0).getCode().orElse(""), is("X"));
    }

    @Test(expected = GeneratorException.class)
    public void testExistsFilterInvalidBooleanValueThrows() throws Exception {
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.emptyList());
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.EXISTS, "note", "maybe");
        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    /* -------------------------------------------------------------
     * 11. Validation of missing filter parts
     * ------------------------------------------------------------- */
    @Test(expected = GeneratorException.class)
    public void testMissingOpThrows() throws Exception {
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.emptyList());
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(null, "code", "123");
        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testMissingPropertyThrows() throws Exception {
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.emptyList());
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.EQUAL, null, "123");
        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testMissingValueThrows() throws Exception {
        ICodeSystemAccessor cs = new SimpleCodeSystem(Collections.emptyList());
        IConceptSetFilterComponentAccessor filter = new SimpleFilter(FilterOperator.EQUAL, "code", null);
        new FilterCalculator().getMatchingConcepts(VALUESET_URL, filter, cs);
    }

    /* -------------------------------------------------------------
     * Utility matcher for optional code property
     * ------------------------------------------------------------- */
    private static org.hamcrest.Matcher<IConceptDefinitionComponentAccessor> hasProperty(
            String propertyName, org.hamcrest.Matcher<?> matcher) {
        return new org.hamcrest.TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(IConceptDefinitionComponentAccessor item) {
                return switch (propertyName) {
                    case "code" -> matcher.matches(item.getCode());
                    default -> false;
                };
            }

            @Override
            public void describeTo(org.hamcrest.Description description) {
                description.appendText("concept with ").appendText(propertyName).appendText(" ").appendDescriptionOf(matcher);
            }
        };
    }
}
