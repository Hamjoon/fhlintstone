// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TypeFixedValue#addComponentValue(ITypeFixedValue)}.
 */
public class TypeFixedValue_addComponentValue_3_SDTest {

    @Test
    public void testAddComponentValue() {
        // given: a complex fixed value without any components yet
        TypeFixedValue parent = new TypeFixedValue();
        assertThat(parent.getComponentValues(), Matchers.empty());

        // and: the component value which should be added to the parent value
        TypeFixedValue component = new TypeFixedValue();

        // when: the component value is added to the parent value
        parent.addComponentValue(component);

        // then: the component value belongs to the parent value
        assertThat(parent.getComponentValues(), Matchers.hasSize(1));
        assertThat(parent.getComponentValues(), Matchers.<ITypeFixedValue>hasItem(component));
        assertThat(component.getParent(), Matchers.sameInstance(parent));

        // when: a further component value is added afterwards
        TypeFixedValue secondComponent = new TypeFixedValue();
        parent.addComponentValue(secondComponent);

        // then: both component values are kept in insertion order
        assertThat(parent.getComponentValues(), Matchers.hasSize(2));
        assertThat(parent.getComponentValues(),
                Matchers.contains(component, secondComponent));
        assertThat(secondComponent.getParent(), Matchers.sameInstance(parent));
    }
}
