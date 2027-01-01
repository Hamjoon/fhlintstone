package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.jupiter.api.ClassOrderer.ClassName;


import com.google.common.collect.ImmutableList;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link TopLevelClass}.
 *
 * <p>These tests cover:
 * <ul>
 *   <li>Builder creation and getters for {@code outputPath} and {@code description}.</li>
 *   <li>Behaviour of {@code getNestedClasses()} – immutability and ordering.</li>
 *   <li>Interaction of {@code addNestedClass(..)} with the internal list.</li>
 *   <li>Inheritance from {@link ClassData} – verification that the attribute list is initially empty.</li>
 * </ul>
 */
public class TopLevelClassTest {

    /** Simple concrete implementation of {@link INestedClass} used for testing. */
    private static class DummyNestedClass implements INestedClass {

        private final String elementId;

        DummyNestedClass(String elementId) {
            this.elementId = elementId;
        }

        @Override
        public String getElementId() {
            return elementId;
        }

        // -----------------------------------------------------------------
        // Methods required by IClassData – they are not exercised by the
        // TopLevelClass tests, so they return simple stub values.
        // -----------------------------------------------------------------
        @Override
        public ClassName getClassName() {
            return null;
        }

        @Override
        public TypeName getSuperclassName() {
            return null;
        }

        @Override
        public boolean isAbstractClass() {
            return false;
        }

        @Override
        public String getStructureDefinitionName() {
            return null;
        }

        @Override
        public String getStructureDefinitionURL() {
            return null;
        }

        @Override
        public boolean isDerivedFromPrimitiveType() {
            return false;
        }

        @Override
        public Optional<ClassAnnotation> getClassAnnotation() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IClassAttribute> getAttributes() {
            return ImmutableList.of();
        }

        @Override
        public void addAttribute(IClassAttribute attribute) {
            // no‑op for the dummy implementation
        }

        @Override
        public ImmutableList<IFixedValueRule> getFixedValueRules() {
            return ImmutableList.of();
        }

        @Override
        public void addFixedValueRule(IFixedValueRule rule) {
            // no‑op for the dummy implementation
        }
    }

    /** Verifies that the Lombok {@code @SuperBuilder} correctly populates the getters. */
    @Test
    public void testBuilderCreatesObjectWithCorrectProperties() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("src/generated/java")
                .withDescription(Optional.of("Generated top‑level class"))
                .build();

        assertEquals("src/generated/java", tlc.getOutputPath());
        assertTrue(tlc.getDescription().isPresent());
        assertEquals("Generated top‑level class", tlc.getDescription().get());
    }

    /** The description may legitimately be empty – the getter must reflect that. */
    @Test
    public void testBuilderWithEmptyDescription() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("out")
                .withDescription(Optional.empty())
                .build();

        assertEquals("out", tlc.getOutputPath());
        assertFalse(tlc.getDescription().isPresent());
    }

    /** {@code getNestedClasses()} must return an immutable empty list when no nested classes have been added. */
    @Test
    public void testGetNestedClassesInitiallyEmptyAndImmutable() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("path")
                .withDescription(Optional.empty())
                .build();

        ImmutableList<INestedClass> nested = tlc.getNestedClasses();
        assertTrue("Expected no nested classes", nested.isEmpty());

        // The returned list must be immutable – attempting to modify it should throw
        assertThrows(UnsupportedOperationException.class, () -> nested.add(new DummyNestedClass("id")));
    }

    /** Adding nested classes must be reflected in the order of {@code getNestedClasses()}. */
    @Test
    public void testAddNestedClassPreservesOrder() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("p")
                .withDescription(Optional.empty())
                .build();

        DummyNestedClass first = new DummyNestedClass("first");
        DummyNestedClass second = new DummyNestedClass("second");

        tlc.addNestedClass(first);
        tlc.addNestedClass(second);

        ImmutableList<INestedClass> nested = tlc.getNestedClasses();
        assertThat(nested, Matchers.contains(first, second));
        assertEquals(2, nested.size());
        assertEquals("first", nested.get(0).getElementId());
        assertEquals("second", nested.get(1).getElementId());
    }

    /** The attribute list inherited from {@link ClassData} starts empty. */
    @Test
    public void testInheritedAttributesListStartsEmpty() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("x")
                .withDescription(Optional.empty())
                .build();

        ImmutableList<IClassAttribute> attrs = tlc.getAttributes();
        assertNotNull(attrs);
        assertTrue("Attributes list should be empty initially", attrs.isEmpty());
    }
}
