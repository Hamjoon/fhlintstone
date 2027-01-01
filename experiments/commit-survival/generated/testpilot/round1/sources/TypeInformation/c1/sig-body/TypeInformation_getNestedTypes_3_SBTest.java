// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public ImmutableList<ITypeInformation> getNestedTypes()
// @Override
//     public ImmutableList<ITypeInformation> getNestedTypes() {
//         return ImmutableList.copyOf(this.nestedTypeList);
//     }
public class TypeInformation_getNestedTypes_3_SBTest {

    /** Name of the internal collection that backs {@code getNestedTypes()}. */
    private static final String NESTED_TYPE_LIST_FIELD = "nestedTypeList";

    @Test
    public void testGetNestedTypes() throws Exception {
        TypeInformation firstNestedType = Mockito.mock(TypeInformation.class);
        TypeInformation secondNestedType = Mockito.mock(TypeInformation.class);

        // A stub whose real method implementations are executed, so that the
        // production code of getNestedTypes() is really exercised.
        TypeInformation typeInformation =
                Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);

        List<Object> configuredNestedTypes =
                new ArrayList<>(Arrays.asList(firstNestedType, secondNestedType));
        setNestedTypeList(typeInformation, configuredNestedTypes);

        List<?> nestedTypes = typeInformation.getNestedTypes();

        // the configured nested types are returned, in their original order
        assertNotNull("getNestedTypes() must never return null", nestedTypes);
        assertEquals("all configured nested types must be returned in order",
                Arrays.asList(firstNestedType, secondNestedType), nestedTypes);

        // a defensive (immutable) copy is handed out, not the internal collection
        assertNotSame("getNestedTypes() must return a copy of the internal list",
                configuredNestedTypes, nestedTypes);

        // the handed out list cannot be modified
        @SuppressWarnings({ "rawtypes", "unchecked" })
        List rawNestedTypes = nestedTypes;
        try {
            rawNestedTypes.add(Mockito.mock(TypeInformation.class));
            fail("getNestedTypes() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList rejects modifications
        }

        // repeated invocations deliver the very same content
        assertEquals(nestedTypes, typeInformation.getNestedTypes());
    }

    /**
     * Writes the given value into the private backing field of the given instance,
     * searching the whole class hierarchy for the field.
     */
    private static void setNestedTypeList(TypeInformation target, List<?> value) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(NESTED_TYPE_LIST_FIELD);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException alreadyChecked) {
                // continue with the next class of the hierarchy
            }
        }
        fail("No field '" + NESTED_TYPE_LIST_FIELD + "' found on "
                + TypeInformation.class.getName() + " or its superclasses");
    }
}
