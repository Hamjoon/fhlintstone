// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addNestedType(ITypeInformation nestedType)
// public void addNestedType(ITypeInformation nestedType) {
//         this.nestedTypeList.add(nestedType);
//     }
public class TypeInformation_addNestedType_6_SBTest {

    @Test
    public void testAddNestedType() throws Exception {
        TypeInformation typeInformation = createTypeInformation();

        ITypeInformation firstNestedType = Mockito.mock(ITypeInformation.class);
        ITypeInformation secondNestedType = Mockito.mock(ITypeInformation.class);

        // nothing has been added yet
        List<?> nestedTypesBefore = readNestedTypes(typeInformation);
        assertNotNull("the collection of nested types must exist", nestedTypesBefore);
        assertThat(nestedTypesBefore, Matchers.empty());

        // exercise the method under test
        typeInformation.addNestedType(firstNestedType);
        typeInformation.addNestedType(secondNestedType);

        // both types are stored, in insertion order
        List<?> nestedTypesAfter = readNestedTypes(typeInformation);
        assertNotNull("the collection of nested types must exist", nestedTypesAfter);
        assertEquals(2, nestedTypesAfter.size());
        assertSame(firstNestedType, nestedTypesAfter.get(0));
        assertSame(secondNestedType, nestedTypesAfter.get(1));
    }

    /**
     * Creates a TypeInformation instance without depending on a concrete constructor signature.
     */
    private static TypeInformation createTypeInformation() throws Exception {
        try {
            return TypeInformation.class.getDeclaredConstructor().newInstance();
        } catch (Exception instantiationException) {
            TypeInformation typeInformation =
                    Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
            Field field = findNestedTypeListField();
            field.setAccessible(true);
            field.set(typeInformation, new ArrayList<ITypeInformation>());
            return typeInformation;
        }
    }

    /**
     * Reads the nested types either through a public accessor or through the backing field.
     */
    @SuppressWarnings("unchecked")
    private static List<?> readNestedTypes(TypeInformation typeInformation) throws Exception {
        String[] candidateGetterNames = {"getNestedTypes", "getNestedTypeList", "getNestedType"};
        for (String getterName : candidateGetterNames) {
            try {
                Method getter = TypeInformation.class.getMethod(getterName);
                Object result = getter.invoke(typeInformation);
                if (result instanceof List) {
                    return (List<Object>) result;
                }
            } catch (NoSuchMethodException ignored) {
                // try the next candidate
            }
        }

        Field field = findNestedTypeListField();
        field.setAccessible(true);
        Object value = field.get(typeInformation);
        if (value instanceof List) {
            return (List<Object>) value;
        }
        fail("Could not determine the collection holding the nested types");
        return null;
    }

    private static Field findNestedTypeListField() throws NoSuchFieldException {
        Class<?> currentClass = TypeInformation.class;
        while (currentClass != null) {
            try {
                return currentClass.getDeclaredField("nestedTypeList");
            } catch (NoSuchFieldException ignored) {
                currentClass = currentClass.getSuperclass();
            }
        }
        throw new NoSuchFieldException("nestedTypeList");
    }
}
