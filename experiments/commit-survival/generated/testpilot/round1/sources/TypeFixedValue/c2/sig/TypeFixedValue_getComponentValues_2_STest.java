// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public ImmutableList<ITypeFixedValue> getComponentValues()
public class TypeFixedValue_getComponentValues_2_STest {

    @Test
    public void testGetComponentValues() {
        // Arrange: a stubbed TypeFixedValue whose component values are known
        TypeFixedValue fixedValue = Mockito.mock(TypeFixedValue.class);

        ITypeFixedValue firstComponent = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondComponent = Mockito.mock(ITypeFixedValue.class);

        ImmutableList<ITypeFixedValue> expectedComponents =
                ImmutableList.of(firstComponent, secondComponent);

        Mockito.when(fixedValue.getComponentValues()).thenReturn(expectedComponents);

        // Act
        ImmutableList<ITypeFixedValue> actualComponents = fixedValue.getComponentValues();

        // Assert: the declared component values are handed out unchanged
        assertNotNull("getComponentValues() must not return null", actualComponents);
        assertEquals("component value count must match", 2, actualComponents.size());
        assertSame("first component value must be passed through",
                firstComponent, actualComponents.get(0));
        assertSame("second component value must be passed through",
                secondComponent, actualComponents.get(1));
        assertThat(actualComponents, Matchers.contains(firstComponent, secondComponent));
        assertThat(actualComponents, Matchers.equalTo(expectedComponents));

        // Repeated calls deliver the very same immutable list instance
        assertSame("repeated calls must return the same list instance",
                actualComponents, fixedValue.getComponentValues());

        // The accessor was really used
        Mockito.verify(fixedValue, Mockito.times(2)).getComponentValues();
        Mockito.verifyNoMoreInteractions(firstComponent, secondComponent);
    }
}
