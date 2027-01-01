package de.fhlintstone.generator.structuredefinition.code;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

public class TopLevelClassTest {

    private static INestedClass createNestedClass(final String elementId) {
        final INestedClass nestedClass = Mockito.mock(INestedClass.class);
        Mockito.when(nestedClass.getElementId()).thenReturn(elementId);
        return nestedClass;
    }

    @Test
    public void testGetOutputPath() {
        final TopLevelClass underTest = TopLevelClass.builder()
                .withOutputPath("src/main/java/de/fhlintstone/generated")
                .build();

        assertEquals("src/main/java/de/fhlintstone/generated", underTest.getOutputPath());
    }

    @Test
    public void testGetOutputPathNullIfNotSet() {
        final TopLevelClass underTest = TopLevelClass.builder().build();

        assertNull(underTest.getOutputPath());
    }

    @Test
    public void testGetOutputPathNullIfExplicitlySetToNull() {
        final TopLevelClass underTest = TopLevelClass.builder()
                .withOutputPath(null)
                .build();

        assertNull(underTest.getOutputPath());
    }

    @Test
    public void testGetDescription() {
        final TopLevelClass underTest = TopLevelClass.builder()
                .withDescription(Optional.of("The top level class description"))
                .build();

        assertEquals(Optional.of("The top level class description"), underTest.getDescription());
    }

    @Test
    public void testGetDescriptionEmpty() {
        final TopLevelClass underTest = TopLevelClass.builder()
                .withDescription(Optional.empty())
                .build();

        assertEquals(Optional.empty(), underTest.getDescription());
    }

    @Test
    public void testGetDescriptionEmptyString() {
        final TopLevelClass underTest = TopLevelClass.builder()
                .withDescription(Optional.of(""))
                .build();

        assertEquals(Optional.of(""), underTest.getDescription());
    }

    @Test
    public void testGetNestedClassesEmptyByDefault() {
        final TopLevelClass underTest = TopLevelClass.builder().build();

        assertNotNull(underTest.getNestedClasses());
        assertTrue(underTest.getNestedClasses().isEmpty());
        assertEquals(0, underTest.getNestedClasses().size());
    }

    @Test
    public void testAddNestedClass() {
        final TopLevelClass underTest = TopLevelClass.builder().build();
        final INestedClass nestedClass = createNestedClass("nested");

        underTest.addNestedClass(nestedClass);

        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();
        assertEquals(1, nestedClasses.size());
        assertSame(nestedClass, nestedClasses.get(0));
    }

    @Test
    public void testAddNestedClassKeepsInsertionOrder() {
        final TopLevelClass underTest = TopLevelClass.builder().build();
        final INestedClass first = createNestedClass("first");
        final INestedClass second = createNestedClass("second");
        final INestedClass third = createNestedClass("third");

        underTest.addNestedClass(first);
        underTest.addNestedClass(second);
        underTest.addNestedClass(third);

        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();
        assertEquals(3, nestedClasses.size());
        assertSame(first, nestedClasses.get(0));
        assertSame(second, nestedClasses.get(1));
        assertSame(third, nestedClasses.get(2));
    }

    @Test
    public void testAddSameNestedClassTwice() {
        final TopLevelClass underTest = TopLevelClass.builder().build();
        final INestedClass nestedClass = createNestedClass("nested");

        underTest.addNestedClass(nestedClass);
        underTest.addNestedClass(nestedClass);

        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();
        assertEquals(2, nestedClasses.size());
        assertSame(nestedClass, nestedClasses.get(0));
        assertSame(nestedClass, nestedClasses.get(1));
    }

    @Test
    public void testGetNestedClassesReturnsImmutableList() {
        final TopLevelClass underTest = TopLevelClass.builder().build();
        underTest.addNestedClass(createNestedClass("nested"));

        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();
        try {
            nestedClasses.add(createNestedClass("another"));
            fail("Expected an UnsupportedOperationException for the immutable list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        assertEquals(1, underTest.getNestedClasses().size());
    }

    @Test
    public void testGetNestedClassesReturnsCopy() {
        final TopLevelClass underTest = TopLevelClass.builder().build();
        final INestedClass first = createNestedClass("first");

        final ImmutableList<INestedClass> beforeAdd = underTest.getNestedClasses();
        underTest.addNestedClass(first);

        assertTrue(beforeAdd.isEmpty());
        assertEquals(1, underTest.getNestedClasses().size());
        assertSame(first, underTest.getNestedClasses().get(0));
    }

    @Test
    public void testGetNestedClassesIsStableBetweenCalls() {
        final TopLevelClass underTest = TopLevelClass.builder().build();
        final INestedClass nestedClass = createNestedClass("nested");
        underTest.addNestedClass(nestedClass);

        assertEquals(underTest.getNestedClasses(), underTest.getNestedClasses());
        assertEquals(1, underTest.getNestedClasses().size());
    }

    @Test
    public void testNestedClassesAreIndependentPerInstance() {
        final TopLevelClass firstUnderTest = TopLevelClass.builder()
                .withOutputPath("first/path")
                .withDescription(Optional.of("first"))
                .build();
        final TopLevelClass secondUnderTest = TopLevelClass.builder()
                .withOutputPath("second/path")
                .build();

        firstUnderTest.addNestedClass(createNestedClass("nested"));

        assertEquals(1, firstUnderTest.getNestedClasses().size());
        assertTrue(secondUnderTest.getNestedClasses().isEmpty());
        assertEquals("second/path", secondUnderTest.getOutputPath());
    }

    @Test
    public void testTopLevelClassIsAClassDataAndITopLevelClass() {
        final TopLevelClass underTest = TopLevelClass.builder().build();

        assertTrue(underTest instanceof ClassData);
        assertTrue(underTest instanceof ITopLevelClass);
        assertTrue(underTest instanceof IClassData);
    }

    @Test
    public void testInheritedClassDataCollectionsAreInitiallyEmpty() {
        final TopLevelClass underTest = TopLevelClass.builder().build();

        assertNotNull(underTest.getAttributes());
        assertTrue(underTest.getAttributes().isEmpty());
        assertNotNull(underTest.getFixedValueRules());
        assertTrue(underTest.getFixedValueRules().isEmpty());
    }
}
