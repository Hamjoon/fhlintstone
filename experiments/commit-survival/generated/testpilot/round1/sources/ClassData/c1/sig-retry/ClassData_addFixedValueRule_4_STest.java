// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addFixedValueRule(IFixedValueRule rule)
public class ClassData_addFixedValueRule_4_STest {

    @Test
    public void testAddFixedValueRule() {
        // arrange
        // ClassData is abstract, therefore it cannot be instantiated directly.
        // A partially mocked instance is created instead: it is built through the real
        // (empty) constructor - so all field initialisations are executed - and every
        // unstubbed call is delegated to the real implementation.
        ClassData classData = Mockito.mock(
                ClassData.class,
                Mockito.withSettings()
                        .useConstructor()
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS));

        IFixedValueRule rule = Mockito.mock(IFixedValueRule.class);

        // act
        classData.addFixedValueRule(rule);

        // assert - the handed over rule is stored exactly once and unchanged
        assertThat(classData.getFixedValueRules(), Matchers.hasItem(rule));
        assertThat(classData.getFixedValueRules(), Matchers.hasSize(1));
        assertSame(rule, classData.getFixedValueRules().iterator().next());

        // verify that the rule itself was not touched by the call
        Mockito.verifyNoMoreInteractions(rule);
    }
}
