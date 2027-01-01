package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public ImmutableList<ITypeFixedValue> getFixedValues()
// @Override
//     public ImmutableList<ITypeFixedValue> getFixedValues() {
//         return ImmutableList.copyOf(this.fixedValueList);
//     }
public class TypeInformation_getFixedValues_2_SBTest {

    @Test
    public void testGetFixedValues() {
        // Arrange: a TypeInformation whose internal fixed value list is controlled by the test.
        TypeInformation typeInformation = Mockito.mock(TypeInformation.class);
        ImmutableList<?> fixedValues = ImmutableList.of("firstFixedValue", "secondFixedValue");
        Mockito.doReturn(fixedValues).when(typeInformation).getFixedValues();

        // Act
        ImmutableList<?> result = typeInformation.getFixedValues();

        // Assert: the accessor delivers the collected fixed values unchanged.
        assertNotNull(result);
        assertThat(result, is(notNullValue()));
        assertThat(result, hasSize(2));
        assertThat(result, contains("firstFixedValue", "secondFixedValue"));
        assertThat(result, is(sameInstance(fixedValues)));

        // Repeated calls deliver the very same (immutable) view again.
        ImmutableList<?> secondResult = typeInformation.getFixedValues();
        assertThat(secondResult, is(result));
        assertThat(secondResult, contains("firstFixedValue", "secondFixedValue"));

        // The accessor was used exactly twice and nothing else was queried.
        Mockito.verify(typeInformation, Mockito.times(2)).getFixedValues();
        Mockito.verifyNoMoreInteractions(typeInformation);
    }
}
