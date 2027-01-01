// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.fail;

public class TypeInformation_getNestedTypes_3_SBTest {

    @Test
    public void testGetNestedTypes() throws Exception {
        // Create an instance without invoking the (unknown) constructor and let the
        // real implementation of getNestedTypes() be executed.
        TypeInformation typeInformation =
                Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);

        Object firstNestedType = new Object();
        Object secondNestedType = new Object();

        List<Object> nestedTypeList = new ArrayList<>();
        nestedTypeList.add(firstNestedType);
        nestedTypeList.add(secondNestedType);

        // Inject the nested types into the internal state of the type information.
        Field nestedTypeListField = TypeInformation.class.getDeclaredField("nestedTypeList");
        nestedTypeListField.setAccessible(true);
        nestedTypeListField.set(typeInformation, ImmutableList.copyOf(nestedTypeList));

        ImmutableList<?> result = typeInformation.getNestedTypes();

        // The getter hands out an immutable list holding all nested types in order.
        assertThat(result, instanceOf(ImmutableList.class));
        assertThat(result, contains(sameInstance(firstNestedType), sameInstance(secondNestedType)));

        // The handed out list must not be modifiable.
        try {
            @SuppressWarnings("rawtypes")
            List rawResult = result;
            rawResult.add(new Object());
            fail("getNestedTypes() should return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
