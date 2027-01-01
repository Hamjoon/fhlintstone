// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public boolean isComplex()
// @Override
//     public boolean isComplex() {
//         return !this.componentValueList.isEmpty();
//     }
public class TypeFixedValue_isComplex_1_SBTest {

    @Test
    public void testIsComplex() {
        // Setup: a fixed value that carries no component values at all
        TypeFixedValue withoutComponents = Mockito.mock(TypeFixedValue.class, Mockito.CALLS_REAL_METHODS);
        injectComponentValueList(withoutComponents, new ArrayList<StringifiedValue>());

        // Act
        boolean resultWithoutComponents = withoutComponents.isComplex();

        // Assert: an empty component value list means the value is not complex
        assertThat(resultWithoutComponents, Matchers.is(false));
        assertFalse("A TypeFixedValue without component values must not be complex", resultWithoutComponents);

        // Setup: a fixed value that carries at least one component value
        List<StringifiedValue> components = new ArrayList<StringifiedValue>();
        components.add(Mockito.mock(StringifiedValue.class));
        TypeFixedValue withComponents = Mockito.mock(TypeFixedValue.class, Mockito.CALLS_REAL_METHODS);
        injectComponentValueList(withComponents, components);

        // Act
        boolean resultWithComponents = withComponents.isComplex();

        // Assert: a non-empty component value list means the value is complex
        assertThat(resultWithComponents, Matchers.is(true));
        assertTrue("A TypeFixedValue with component values must be complex", resultWithComponents);

        // Sanity check: the very same instance switches its answer when the list changes
        injectComponentValueList(withComponents, Collections.<StringifiedValue>emptyList());
        assertFalse(withComponents.isComplex());
    }

    /**
     * Replaces the internal {@code componentValueList} of the given instance so that the
     * real implementation of {@link TypeFixedValue#isComplex()} can be exercised.
     */
    private static void injectComponentValueList(final TypeFixedValue target,
                                                 final List<StringifiedValue> componentValueList) {
        try {
            final Field field = TypeFixedValue.class.getDeclaredField("componentValueList");
            field.setAccessible(true);
            field.set(target, componentValueList);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not initialize 'componentValueList'", e);
        }
    }
}
