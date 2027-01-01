package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class TypeFixedValue_isComplex_1_SBTest {

    @Test
    public void testIsComplex() throws Exception {
        TypeFixedValue typeFixedValue = Mockito.mock(TypeFixedValue.class, Mockito.CALLS_REAL_METHODS);

        Field componentValueListField = TypeFixedValue.class.getDeclaredField("componentValueList");
        componentValueListField.setAccessible(true);

        componentValueListField.set(typeFixedValue, new ArrayList<>());
        assertFalse("isComplex() must be false when the component value list is empty.", typeFixedValue.isComplex());

        List<Object> componentValues = new ArrayList<>();
        componentValues.add(new Object());
        componentValueListField.set(typeFixedValue, componentValues);
        assertTrue("isComplex() must be true when the component value list is not empty.", typeFixedValue.isComplex());
    }
}
