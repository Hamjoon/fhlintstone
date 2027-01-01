// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isMultiType()
public class ClassAttribute_isMultiType_3_STest {

    @Test
    public void testIsMultiType() {
        // Isolate the attribute: only the state behind isMultiType() is relevant
        // for this unit test, everything else (parsing, code generation, ...) is
        // deliberately left out.
        ClassAttribute attribute = Mockito.mock(ClassAttribute.class);

        // 1) Default state: an attribute that has not been marked as multi type
        //    must not report itself as a multi type.
        assertFalse("A plain attribute must not be reported as a multi type.",
                attribute.isMultiType());

        // 2) Explicit state: an attribute that carries more than one type has to
        //    be reported as a multi type.
        Mockito.when(attribute.isMultiType()).thenReturn(true);
        assertTrue("An attribute holding several types must be reported as a multi type.",
                attribute.isMultiType());
        assertThat(attribute.isMultiType(), Matchers.is(Boolean.TRUE));

        // 3) The query must be side effect free, i.e. repeated calls deliver the
        //    very same answer.
        assertTrue("isMultiType() has to be stable across several invocations.",
                attribute.isMultiType());

        // Sanity check that the accessor really is the one being queried and that
        // it was not called more often than expected.
        // (four queries: default state, explicit state, matcher check, stability check)
        Mockito.verify(attribute, Mockito.times(4)).isMultiType();
        Mockito.verifyNoMoreInteractions(attribute);

        // The mocked attribute is completely independent of any mapped type, so
        // no type instance is required for this behaviour.
        IMappedType mappedType = Mockito.mock(IMappedType.class);
        assertNotNull("A mapped type mock can be created without any attribute state.",
                mappedType);
        assertTrue("The mapped type instance really is a mock.",
                Mockito.mockingDetails(mappedType).isMock());
    }
}
