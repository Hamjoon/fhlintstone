package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.jupiter.api.ClassOrderer.ClassName;


import com.google.common.collect.ImmutableList;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TopLevelClassTest {

    /**
     * Simple concrete implementation of {@link INestedClass} to be used in tests.
     * It extends {@link ClassData} so that the attribute / rule handling provided by
     * the abstract superclass is available, and implements the required methods
     * with dummy values.
     */
    @EqualsAndHashCode(callSuper = true)
    @SuperBuilder(setterPrefix = "with")
    private static final class SimpleNestedClass extends ClassData implements INestedClass {

        private final String elementId;

        @Override
        public String getElementId() {
            return elementId;
        }

        // -----------------------------------------------------------------
        // The following methods belong to IClassData. For the purpose of the
        // tests they can return null / simple constants because the tests never
        // invoke them. They are required only to satisfy the compiler.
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
    }

    /** -----------------------------------------------------------------
     *  Verify that the builder creates an instance with the expected values
     *  and that the getter methods return those values.
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuilderAndGetters() {
        String expectedPath = "src/main/java/com/example";
        Optional<String> expectedDesc = Optional.of("Test description");

        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath(expectedPath)
                .withDescription(expectedDesc)
                .build();

        assertEquals(expectedPath, tlc.getOutputPath());
        assertTrue(tlc.getDescription().isPresent());
        assertEquals(expectedDesc.get(), tlc.getDescription().get());
    }

    /** -----------------------------------------------------------------
     *  Description is optional – when it is empty the getter must
     *  return an empty Optional.
     *  ----------------------------------------------------------------- */
    @Test
    public void testDescriptionAbsent() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("any/path")
                .withDescription(Optional.empty())
                .build();

        assertFalse(tlc.getDescription().isPresent());
    }

    /** -----------------------------------------------------------------
     *  A freshly created TopLevelClass must contain no nested classes.
     *  ----------------------------------------------------------------- */
    @Test
    public void testNestedClassesInitiallyEmpty() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("p")
                .withDescription(Optional.empty())
                .build();

        ImmutableList<INestedClass> nested = tlc.getNestedClasses();
        assertNotNull(nested);
        assertTrue(nested.isEmpty());
    }

    /** -----------------------------------------------------------------
     *  Adding a single nested class must make it appear in the returned list.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddSingleNestedClass() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("p")
                .withDescription(Optional.empty())
                .build();

        SimpleNestedClass nested = SimpleNestedClass.builder()
                .withElementId("element-1")
                .build();

        tlc.addNestedClass(nested);
        ImmutableList<INestedClass> retrieved = tlc.getNestedClasses();

        assertThat(retrieved, hasSize(1));
        assertThat(retrieved.get(0), sameInstance(nested));
    }

    /** -----------------------------------------------------------------
     *  Adding several nested classes preserves insertion order.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddMultipleNestedClasses() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("p")
                .withDescription(Optional.empty())
                .build();

        SimpleNestedClass n1 = SimpleNestedClass.builder()
                .withElementId("e1")
                .build();
        SimpleNestedClass n2 = SimpleNestedClass.builder()
                .withElementId("e2")
                .build();

        tlc.addNestedClass(n1);
        tlc.addNestedClass(n2);

        ImmutableList<INestedClass> list = tlc.getNestedClasses();
        assertThat(list, contains(n1, n2));
    }

    /** -----------------------------------------------------------------
     *  Equality of two TopLevelClass instances is based on the fields defined
     *  in this class and the fields of the superclass (attributes, fixed rules,
     *  etc.).  Because we do not add any attributes or rules, two objects with
     *  identical builder values must be equal, even if one of them later receives
     *  a nested class (nested classes are *not* part of equals/hashCode).
     *  ----------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        TopLevelClass a = TopLevelClass.builder()
                .withOutputPath("path")
                .withDescription(Optional.of("desc"))
                .build();

        TopLevelClass b = TopLevelClass.builder()
                .withOutputPath("path")
                .withDescription(Optional.of("desc"))
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Adding a nested class to 'a' must NOT affect equality
        SimpleNestedClass nested = SimpleNestedClass.builder()
                .withElementId("elem")
                .build();
        a.addNestedClass(nested);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
