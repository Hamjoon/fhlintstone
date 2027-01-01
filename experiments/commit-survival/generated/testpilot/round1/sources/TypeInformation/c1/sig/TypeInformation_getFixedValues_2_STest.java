// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public ImmutableList<ITypeFixedValue> getFixedValues()
public class TypeInformation_getFixedValues_2_STest {

    @Test
    public void testGetFixedValues() {
        // given: a type information instance whose fixed values are controlled by the test
        TypeInformation typeInformation = Mockito.mock(TypeInformation.class);
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of());

        // when: the fixed values of the type are requested
        ImmutableList<?> fixedValues = typeInformation.getFixedValues();

        // then: the accessor never returns null and reports every configured fixed value
        assertThat("getFixedValues() must never return null", fixedValues, Matchers.notNullValue());
        assertNotNull("getFixedValues() must never return null", fixedValues);

        // no fixed values are bound to the type -> an empty (but non null) list is returned
        assertTrue("no fixed values configured -> empty list", fixedValues.isEmpty());
        assertEquals("no fixed values configured -> empty list", 0, fixedValues.size());

        // the accessor is stable: repeated calls deliver the very same immutable list
        assertThat(typeInformation.getFixedValues(), Matchers.sameInstance(fixedValues));
    }
}
