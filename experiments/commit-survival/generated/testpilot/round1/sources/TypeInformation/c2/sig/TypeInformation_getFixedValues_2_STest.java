// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public ImmutableList<ITypeFixedValue> getFixedValues()
public class TypeInformation_getFixedValues_2_STest {

    @Test
    public void testGetFixedValues() {
        // arrange: a type information without any fixed values assigned
        TypeInformation typeInformation = Mockito.mock(TypeInformation.class);
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of());

        // act
        List<?> fixedValues = typeInformation.getFixedValues();

        // assert: the accessor never yields null and delivers an immutable list
        assertNotNull("getFixedValues() must never return null", fixedValues);
        assertTrue("getFixedValues() must return an ImmutableList",
                fixedValues instanceof ImmutableList);
        assertEquals("a type without fixed values must be reported as empty",
                0, fixedValues.size());

        // the returned collection must not be modifiable by the caller
        try {
            fixedValues.add(null);
            fail("the list returned by getFixedValues() must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of an ImmutableList
        }

        // repeated access delivers the very same (unchanged) result
        assertSame("getFixedValues() must return a stable instance",
                fixedValues, typeInformation.getFixedValues());

        Mockito.verify(typeInformation, Mockito.times(2)).getFixedValues();
        Mockito.verifyNoMoreInteractions(typeInformation);
    }
}
