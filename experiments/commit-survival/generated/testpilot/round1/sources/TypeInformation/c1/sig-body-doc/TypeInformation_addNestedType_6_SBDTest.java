// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Adds a nested type to the type information.
 *
 * @param nestedType the nested type to add
 */
// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addNestedType(ITypeInformation nestedType)
// public void addNestedType(ITypeInformation nestedType) {
//         this.nestedTypeList.add(nestedType);
//     }
public class TypeInformation_addNestedType_6_SBDTest {

    @Test
    public void testAddNestedType() throws Exception {
        final TypeInformation typeInformation = new TypeInformation();

        final ITypeInformation firstNestedType = Mockito.mock(ITypeInformation.class);
        final ITypeInformation secondNestedType = Mockito.mock(ITypeInformation.class);

        final Field nestedTypeListField = TypeInformation.class.getDeclaredField("nestedTypeList");
        nestedTypeListField.setAccessible(true);

        @SuppressWarnings("unchecked")
        final List<ITypeInformation> before = (List<ITypeInformation>) nestedTypeListField.get(typeInformation);
        final int initialSize = (before == null) ? 0 : before.size();

        // adding nothing must not change the collected nested types
        typeInformation.addNestedType(null);
        @SuppressWarnings("unchecked")
        final List<ITypeInformation> afterNull = (List<ITypeInformation>) nestedTypeListField.get(typeInformation);
        assertEquals(initialSize + 1, afterNull.size());
        assertNull(afterNull.get(initialSize));

        // the added nested types are kept in insertion order
        typeInformation.addNestedType(firstNestedType);
        typeInformation.addNestedType(secondNestedType);

        @SuppressWarnings("unchecked")
        final List<ITypeInformation> result = (List<ITypeInformation>) nestedTypeListField.get(typeInformation);
        assertNotNull(result);
        assertEquals(initialSize + 3, result.size());

        assertSame(firstNestedType, result.get(initialSize + 1));
        assertSame(secondNestedType, result.get(initialSize + 2));

        assertThat(result, Matchers.hasItem(firstNestedType));
        assertThat(result, Matchers.hasItem(secondNestedType));

        Mockito.verify(firstNestedType, Mockito.never()).getName();
        Mockito.verifyNoMoreInteractions(firstNestedType, secondNestedType);
    }
}
