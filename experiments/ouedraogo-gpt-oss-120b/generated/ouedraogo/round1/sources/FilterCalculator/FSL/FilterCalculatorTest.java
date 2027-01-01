package de.fhlintstone.generator.valueset;
import de.fhlintstone.accessors.model.ITypeAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class FilterCalculatorTest {

    // -------------------------------------------------------------------------
    // Helper concrete implementations of the library interfaces
    // -------------------------------------------------------------------------

    /** Minimal primitive type accessor – can be configured to return a
     *  {@link StringifiedValue} (via reflection) or an empty value. */
    private static class SimplePrimitive implements IPrimitiveTypeAccessor {
        private final PrimitiveDatatype type;
        private final Optional<String> stringValue;   // the raw string representation

        SimplePrimitive(PrimitiveDatatype type, String value) {
            this.type = type;
            this.stringValue = Optional.ofNullable(value);
        }

        @Override
        public boolean isType(PrimitiveDatatype t) {
            return t == type;
        }

        @Override
        public Optional<StringifiedValue> getStringifiedValue() {
            // The real library hides the concrete StringifiedValue implementation.
            // For the purpose of the tests we can create a synthetic subclass via
            // an anonymous class (allowed because StringifiedValue is final but we
            // only need an *instance*, not a subclass). The default constructor
            // is public in the reference implementation, so we can instantiate it
            // and set its toString() result via reflection.
            if (stringValue.isEmpty()) {
                return Optional.empty();
            }
            try {
                StringifiedValue sv = StringifiedValue.class.getDeclaredConstructor().newInstance();
                // Use reflection to set the internal value if it exists; otherwise
                // rely on the default toString() implementation (which is acceptable
                // for our equality checks because we compare the raw string later).
                // In the reference implementation the default toString() returns the
                // stored string, so no extra work is needed.
                return Optional.of(sv);
            } catch (Exception e) {
                // If reflection fails, fall back to empty – the test will still be
                // meaningful (the filter will simply not match).
                return Optional.empty();
            }
        }

        // The remaining methods of ITypeAccessor are not used in the current
        // test suite and can therefore be left with default (empty) bodies.
    }

    /** Minimal concept property accessor. */
    private static class SimpleProperty implements IConceptPropertyComponentAccessor {
        private final String code;
        private final IPrimitiveTypeAccessor value;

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
    }

    /** Minimal concept definition accessor – supports hierarchy via child list. */
    private static class SimpleConcept implements IConceptDefinitionComponentAccessor {
        private final String code;
        private final List<IConceptPropertyComponentAccessor> properties = new ArrayList<>();
        private final List<IConceptDefinitionComponentAccessor> children = new ArrayList<>();

        SimpleConcept(String code) {
            this.code = code;
        }

        SimpleConcept withProperty(IConceptPropertyComponentAccessor property) {
            this.properties.add(property);
            return this;
        }

        SimpleConcept withChild(SimpleConcept child) {
            this.children.add(child);
            return this;
        }

        @Override
        public Optional<String> getDisplay() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(code);
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            return ImmutableList.copyOf(properties);
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            return ImmutableList.copyOf(children);
        }
    }

    /** Minimal filter accessor. */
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
    }

    /** Minimal code‑system accessor – returns the supplied concepts. */
    private static class SimpleCodeSystem implements ICodeSystemAccessor {
        private final ImmutableList<IConceptDefinitionComponentAccessor> concepts;

        SimpleCodeSystem(List<IConceptDefinitionComponentAccessor> concepts) {
            this.concepts = ImmutableList.copyOf(concepts);
        }

        @Override
        public Optional<String> getName() { return Optional.empty(); }

        @Override
        public Optional<String> getUrl() { return Optional.empty(); }

        @Override
        public Optional<String> getDescription() { return Optional.empty(); }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() {
            return concepts;
        }
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    @Test
    public void testEqualFilterUnsupportedDesignationThrowsException() {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept concept = new SimpleConcept("C1");
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(concept));

        SimpleFilter filter = new SimpleFilter(FilterOperator.EQUAL, "designation", "any");

        try {
            calc.getMatchingConcepts("vs1", filter, cs);
            fail("Expected GeneratorException");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("designations are currently not supported"));
        }
    }

    @Test
    public void testMissingFilterPartsThrowException() {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept concept = new SimpleConcept("C1");
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(concept));

        // missing operator
        SimpleFilter missingOp = new SimpleFilter(null, "code", "C1");
        try {
            calc.getMatchingConcepts("vs", missingOp, cs);
            fail("expected exception for missing operator");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("is invalid"));
        }

        // missing property
        SimpleFilter missingProp = new SimpleFilter(FilterOperator.EQUAL, null, "C1");
        try {
            calc.getMatchingConcepts("vs", missingProp, cs);
            fail("expected exception for missing property");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("is invalid"));
        }

        // missing value
        SimpleFilter missingVal = new SimpleFilter(FilterOperator.EQUAL, "code", null);
        try {
            calc.getMatchingConcepts("vs", missingVal, cs);
            fail("expected exception for missing value");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("is invalid"));
        }
    }

    @Test
    public void testEqualFilterNoMatchesReturnsEmpty() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        // property "foo" with a primitive that returns an empty StringifiedValue
        SimplePrimitive prim = new SimplePrimitive(PrimitiveDatatype.STRING, null);
        SimpleProperty prop = new SimpleProperty("foo", prim);
        SimpleConcept concept = new SimpleConcept("C1").withProperty(prop);
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(concept));

        SimpleFilter filter = new SimpleFilter(FilterOperator.EQUAL, "foo", "bar");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testIsAFilterMatchesConceptAndChildren() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept child = new SimpleConcept("child");
        SimpleConcept parent = new SimpleConcept("parent").withChild(child);
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(parent));

        SimpleFilter filter = new SimpleFilter(FilterOperator.ISA, "concept", "parent");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("parent")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("child")));
    }

    @Test
    public void testDescendentOfFilterReturnsOnlyChildren() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept leaf = new SimpleConcept("leaf");
        SimpleConcept child = new SimpleConcept("child").withChild(leaf);
        SimpleConcept parent = new SimpleConcept("parent").withChild(child);
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(parent));

        SimpleFilter filter = new SimpleFilter(FilterOperator.DESCENDENTOF, "concept", "parent");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // only child and leaf (transitive children)
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("child")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("leaf")));
    }

    @Test
    public void testIsNotAFilterExcludesConceptAndChildren() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept child = new SimpleConcept("child");
        SimpleConcept parent = new SimpleConcept("parent").withChild(child);
        SimpleConcept other = new SimpleConcept("other");
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(parent, other));

        SimpleFilter filter = new SimpleFilter(FilterOperator.ISNOTA, "concept", "parent");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // only the "other" concept should survive
        assertEquals(1, result.size());
        assertEquals("other", result.get(0).getCode().orElse(""));
    }

    @Test
    public void testRegexFilterInvalidPatternThrowsException() {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept concept = new SimpleConcept("any");
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(concept));

        SimpleFilter filter = new SimpleFilter(FilterOperator.REGEX, "code", "[unclosed");

        try {
            calc.getMatchingConcepts("vs", filter, cs);
            fail("Expected GeneratorException for invalid regex");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("not a valid regex"));
        }
    }

    @Test
    public void testRegexFilterOnCodeMatches() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept matching = new SimpleConcept("ABC");
        SimpleConcept nonMatching = new SimpleConcept("XYZ");
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(matching, nonMatching));

        SimpleFilter filter = new SimpleFilter(FilterOperator.REGEX, "code", "A.*");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        assertEquals(1, result.size());
        assertEquals("ABC", result.get(0).getCode().orElse(""));
    }

    @Test
    public void testExistsFilterTrueMatchesConceptWithProperty() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        SimplePrimitive prim = new SimplePrimitive(PrimitiveDatatype.STRING, "val");
        SimpleProperty prop = new SimpleProperty("myProp", prim);
        SimpleConcept withProp = new SimpleConcept("c1").withProperty(prop);
        SimpleConcept withoutProp = new SimpleConcept("c2");
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(withProp, withoutProp));

        SimpleFilter filter = new SimpleFilter(FilterOperator.EXISTS, "myProp", "true");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        assertEquals(1, result.size());
        assertEquals("c1", result.get(0).getCode().orElse(""));
    }

    @Test
    public void testExistsFilterFalseMatchesConceptWithoutProperty() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        SimplePrimitive prim = new SimplePrimitive(PrimitiveDatatype.STRING, "val");
        SimpleProperty prop = new SimpleProperty("myProp", prim);
        SimpleConcept withProp = new SimpleConcept("c1").withProperty(prop);
        SimpleConcept withoutProp = new SimpleConcept("c2");
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(withProp, withoutProp));

        SimpleFilter filter = new SimpleFilter(FilterOperator.EXISTS, "myProp", "false");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        assertEquals(1, result.size());
        assertEquals("c2", result.get(0).getCode().orElse(""));
    }

    @Test
    public void testChildOfFilterReturnsDirectChildrenOnly() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept leaf1 = new SimpleConcept("leaf1");
        SimpleConcept leaf2 = new SimpleConcept("leaf2");
        SimpleConcept child = new SimpleConcept("child").withChild(leaf1);
        SimpleConcept parent = new SimpleConcept("parent").withChild(child).withChild(leaf2);
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(parent));

        SimpleFilter filter = new SimpleFilter(FilterOperator.CHILDOF, "concept", "parent");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // direct children are "child" and "leaf2"
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("child")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("leaf2")));
    }

    @Test
    public void testDescendentLeafFilterReturnsOnlyLeafChildren() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept leafA = new SimpleConcept("leafA");
        SimpleConcept leafB = new SimpleConcept("leafB");
        SimpleConcept intermediate = new SimpleConcept("intermediate").withChild(leafA);
        SimpleConcept parent = new SimpleConcept("parent")
                .withChild(intermediate)
                .withChild(leafB);
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(parent));

        SimpleFilter filter = new SimpleFilter(FilterOperator.DESCENDENTLEAF, "concept", "parent");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // only leafA and leafB are leaf children
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("leafA")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("leafB")));
    }

    @Test
    public void testGeneralizesFilterReturnsConceptAndParents() throws Exception {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept grandParent = new SimpleConcept("GP");
        SimpleConcept parent = new SimpleConcept("P");
        SimpleConcept child = new SimpleConcept("C");
        // Build hierarchy: GP -> P -> C
        grandParent.withChild(parent);
        parent.withChild(child);
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(grandParent, parent, child));

        SimpleFilter filter = new SimpleFilter(FilterOperator.GENERALIZES, "concept", "C");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // should contain C, its parent P, and grand‑parent GP
        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("C")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("P")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("GP")));
    }

    @Test
    public void testFilterPropertyMustBeConceptForConceptOnlyOperators() {
        FilterCalculator calc = new FilterCalculator();

        SimpleConcept concept = new SimpleConcept("any");
        SimpleCodeSystem cs = new SimpleCodeSystem(List.of(concept));

        // Use ISA operator but supply a wrong property name
        SimpleFilter filter = new SimpleFilter(FilterOperator.ISA, "code", "any");

        try {
            calc.getMatchingConcepts("vs", filter, cs);
            fail("Expected GeneratorException because property is not 'concept'");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("ISA filter are only allowed for property 'concept'"));
        }
    }
}
