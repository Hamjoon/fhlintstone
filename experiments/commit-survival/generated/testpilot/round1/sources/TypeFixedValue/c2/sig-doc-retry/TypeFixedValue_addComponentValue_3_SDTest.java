// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TypeFixedValue#addComponentValue(ITypeFixedValue)}.
 */
public class TypeFixedValue_addComponentValue_3_SDTest {

    /**
     * Creates a fixed value using the only available constructor of
     * {@link TypeFixedValue}.
     */
    private static TypeFixedValue createFixedValue() {
        return new TypeFixedValue("fixedValue", "a fixed value", "1", null, Optional.empty());
    }

    @Test
    public void testAddComponentValue() {
        // given: a complex fixed value without any components yet
        TypeFixedValue parent = createFixedValue();
        assertThat(parent.getComponentValues(), Matchers.empty());

        // and: the component value which should be added to the parent value
        TypeFixedValue component = createFixedValue();

        // when: the component value is added to the parent value
        parent.addComponentValue(component);

        // then: the component value belongs to the parent value
        assertThat(parent.getComponentValues(), Matchers.hasSize(1));
        assertThat(parent.getComponentValues(), Matchers.<ITypeFixedValue>hasItem(component));

        // when: a further component value is added afterwards
        TypeFixedValue secondComponent = createFixedValue();
        parent.addComponentValue(secondComponent);

        // then: both component values are kept in insertion order
        assertThat(parent.getComponentValues(), Matchers.hasSize(2));
        assertThat(parent.getComponentValues(),
                Matchers.contains(component, secondComponent));
        assertThat(parent.getComponentValues(),
                Matchers.<ITypeFixedValue>hasItem(secondComponent));
    }
}
