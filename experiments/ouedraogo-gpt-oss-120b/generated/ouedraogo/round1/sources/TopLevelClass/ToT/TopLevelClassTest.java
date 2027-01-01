package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.jupiter.api.ClassOrderer.ClassName;


import com.google.common.collect.ImmutableList;
import java.util.Optional;
import lombok.experimental.SuperBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TopLevelClassTest {

    /**
     * Simple concrete implementation of {@link INestedClass} used only for testing.
     * All methods return harmless dummy values because the test focuses on the
     * {@link TopLevelClass} container behaviour, not on the nested‑class contract.
     */
    private static final class DummyNestedClass implements INestedClass {

        private final String elementId;

        DummyNestedClass(String elementId) {
            this.elementId = elementId;
        }

        // ----------------------------------------------------------------------
        // INestedClass
        // ----------------------------------------------------------------------
        @Override
        public String getElementId() {
            return elementId;
        }

        // ----------------------------------------------------------------------
        // IClassData (required by INestedClass)
        // ----------------------------------------------------------------------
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
        public ImmutableList<IFixedValueRule> getFixedValueRules() {
            return ImmutableList.of();
        }
    }

    // ----------------------------------------------------------------------
    // Builder / Getter basic behaviour
    // ----------------------------------------------------------------------
    @Test
    public void builderCreatesObjectWithGivenValues() {
        String path = "src/main/java/com/example/Foo.java";
        Optional<String> description = Optional.of("A top‑level generated class");

        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath(path)
                .withDescription(description)
                .build();

        assertEquals(path, tlc.getOutputPath());
        assertEquals(description, tlc.getDescription());
        // freshly built instance must contain no nested classes
        assertThat(tlc.getNestedClasses(), is(empty()));
    }

    @Test
    public void descriptionCanBeEmpty() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("some/path")
                .withDescription(Optional.empty())
                .build();

        assertTrue(tlc.getDescription().isEmpty());
    }

    // ----------------------------------------------------------------------
    // Nested‑class handling
    // ----------------------------------------------------------------------
    @Test
    public void addNestedClassMakesItVisibleThroughGetter() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        DummyNestedClass nested = new DummyNestedClass("element-1");
        tlc.addNestedClass(nested);

        ImmutableList<INestedClass> list = tlc.getNestedClasses();
        assertThat(list, hasSize(1));
        assertSame(nested, list.get(0));
        assertEquals("element-1", list.get(0).getElementId());
    }

    @Test
    public void getNestedClassesReturnsImmutableList() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        tlc.addNestedClass(new DummyNestedClass("id"));
        ImmutableList<INestedClass> list = tlc.getNestedClasses();

        try {
            list.add(new DummyNestedClass("should‑fail"));
            fail("Expected UnsupportedOperationException when mutating the returned ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    @Test
    public void addingNullNestedClassIsAllowedAndPreserved() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        tlc.addNestedClass(null);
        ImmutableList<INestedClass> list = tlc.getNestedClasses();
        assertThat(list, hasSize(1));
        assertNull(list.get(0));
    }

    // ----------------------------------------------------------------------
    // Interaction with the inherited ClassData behaviour (sanity check)
    // ----------------------------------------------------------------------
    @Test
    public void inheritedAttributeListIsInitiallyEmpty() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        assertThat(tlc.getAttributes(), is(empty()));
        assertThat(tlc.getFixedValueRules(), is(empty()));
    }
}
