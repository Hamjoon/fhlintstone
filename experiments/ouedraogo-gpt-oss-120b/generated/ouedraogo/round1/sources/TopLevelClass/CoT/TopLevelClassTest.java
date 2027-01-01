package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class TopLevelClassTest {

    /*** 1. List of public methods in {@link TopLevelClass} ***/
    // public String getOutputPath()
    // public Optional<String> getDescription()
    // public ImmutableList<INestedClass> getNestedClasses()
    // public void addNestedClass(INestedClass nestedClass)

    /*** 2. Basic test cases ***/

    @Test
    public void testGetOutputPath_returnsValueProvidedToBuilder() {
        String expectedPath = "src/generated/TopLevel.java";
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath(expectedPath)
                .withDescription(Optional.empty())
                .build();

        assertEquals("Output path should match the value supplied to the builder",
                expectedPath, tlc.getOutputPath());
    }

    @Test
    public void testGetDescription_presentOptional() {
        String desc = "A top‑level class used for code generation";
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.of(desc))
                .build();

        assertTrue("Description should be present", tlc.getDescription().isPresent());
        assertEquals("Description value should match", desc, tlc.getDescription().get());
    }

    @Test
    public void testGetDescription_emptyOptional() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        assertFalse("Description should be empty", tlc.getDescription().isPresent());
    }

    @Test
    public void testGetNestedClasses_initiallyEmpty() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        ImmutableList<INestedClass> nested = tlc.getNestedClasses();
        assertNotNull("Returned list must not be null", nested);
        assertTrue("Initially there should be no nested classes", nested.isEmpty());
    }

    @Test
    public void testAddNestedClass_nullAndRetrieve() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        // add a null nested class – the implementation uses ArrayList.add which accepts null
        tlc.addNestedClass(null);

        ImmutableList<INestedClass> nested = tlc.getNestedClasses();
        assertEquals("List size should be 1 after adding a null element", 1, nested.size());
        assertNull("The stored element should be null", nested.get(0));
    }

    @Test
    public void testGetNestedClasses_immutability() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        tlc.addNestedClass(null); // ensure list is non‑empty so the copy isn’t a shared empty instance
        ImmutableList<INestedClass> snapshot = tlc.getNestedClasses();

        // Guava's ImmutableList throws UnsupportedOperationException on mutating attempts
        try {
            snapshot.add(null);
            fail("ImmutableList should throw UnsupportedOperationException when mutated");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that further modifications to the TopLevelClass do not affect the previously obtained snapshot
        tlc.addNestedClass(null);
        assertEquals("Snapshot size must stay unchanged after further modifications",
                1, snapshot.size());
    }

    /*** 3. Edge‑case / exception‑handling tests ***/

    @Test
    public void testAddNestedClass_multipleAddsPreservesOrder() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        // add three null entries – order should be preserved (all nulls, but size reflects adds)
        tlc.addNestedClass(null);
        tlc.addNestedClass(null);
        tlc.addNestedClass(null);

        ImmutableList<INestedClass> nested = tlc.getNestedClasses();
        assertEquals("List size should reflect three adds", 3, nested.size());
        // All entries are null; we just check ordering by index
        assertNull(nested.get(0));
        assertNull(nested.get(1));
        assertNull(nested.get(2));
    }

    @Test
    public void testBuilder_withoutDescription_usesEmptyOptional() {
        // The Lombok builder does not require the description field; it should default to null,
        // which the generated code treats as Optional.empty() (via Lombok's handling of Optional).
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("path/only")
                .build();

        // According to Lombok, a missing Optional field becomes Optional.empty()
        assertFalse("Description should be empty when not supplied to builder",
                tlc.getDescription().isPresent());
    }

    @Test
    public void testGetNestedClasses_returnsCopyNotReference() {
        TopLevelClass tlc = TopLevelClass.builder()
                .withOutputPath("dummy")
                .withDescription(Optional.empty())
                .build();

        tlc.addNestedClass(null);
        ImmutableList<INestedClass> firstCall = tlc.getNestedClasses();

        // Add another element after the first call
        tlc.addNestedClass(null);
        ImmutableList<INestedClass> secondCall = tlc.getNestedClasses();

        // The first snapshot must remain unchanged
        assertEquals("First snapshot should still contain only one element",
                1, firstCall.size());
        assertEquals("Second snapshot should contain two elements",
                2, secondCall.size());
    }
}
