package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link TypeInformation#addNestedType(ITypeInformation)}.
 */
public class TypeInformation_addNestedType_6_SBDTest {

    @Test
    public void testAddNestedType() throws Exception {
        // Create a real (non constructed) instance so that the behaviour under test
        // is executed without depending on a specific constructor signature.
        TypeInformation typeInformation =
                Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);

        // Make sure the internal list holding the nested types is available.
        Field nestedTypeListField = TypeInformation.class.getDeclaredField("nestedTypeList");
        nestedTypeListField.setAccessible(true);

        Object existingValue = nestedTypeListField.get(typeInformation);
        List<ITypeInformation> nestedTypeList;
        if (existingValue instanceof List) {
            @SuppressWarnings("unchecked")
            List<ITypeInformation> casted = (List<ITypeInformation>) existingValue;
            nestedTypeList = casted;
        } else {
            nestedTypeList = new ArrayList<ITypeInformation>();
            nestedTypeListField.set(typeInformation, nestedTypeList);
        }

        // Nothing is added before the first call.
        assertTrue("nested type list should be empty initially", nestedTypeList.isEmpty());

        ITypeInformation firstNestedType = Mockito.mock(ITypeInformation.class);
        ITypeInformation secondNestedType = Mockito.mock(ITypeInformation.class);

        // Act
        typeInformation.addNestedType(firstNestedType);
        typeInformation.addNestedType(secondNestedType);

        // Assert: the nested types are stored in insertion order.
        List<?> storedNestedTypes = (List<?>) nestedTypeListField.get(typeInformation);
        assertNotNull("nested type list must not be null", storedNestedTypes);
        assertEquals("both nested types must have been added", 2, storedNestedTypes.size());
        assertThat(storedNestedTypes, Matchers.contains(firstNestedType, secondNestedType));
        assertTrue(storedNestedTypes.contains(firstNestedType));
        assertTrue(storedNestedTypes.contains(secondNestedType));
        assertEquals(Arrays.asList(firstNestedType, secondNestedType), nestedTypeList);
    }
}
