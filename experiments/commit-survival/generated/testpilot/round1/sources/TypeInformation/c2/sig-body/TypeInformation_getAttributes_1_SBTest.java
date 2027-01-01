// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

public class TypeInformation_getAttributes_1_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetAttributes() throws Exception {
        // Stand-in entries for the attributes; getAttributes() only copies the internal
        // list, therefore plain objects are sufficient as list content.
        Object firstAttribute = new Object();
        Object secondAttribute = new Object();

        // Create the object under test without invoking its constructor and make sure
        // that the real implementation of getAttributes() is executed.
        TypeInformation typeInformation =
                Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);

        // Provide the internal state that getAttributes() reads from.
        List<Object> attributeList =
                new ArrayList<Object>(Arrays.asList(firstAttribute, secondAttribute));

        Field attributeListField = null;
        for (Class<?> current = TypeInformation.class; current != null;
             current = current.getSuperclass()) {
            try {
                attributeListField = current.getDeclaredField("attributeList");
                break;
            } catch (NoSuchFieldException ignored) {
                // continue the search in the super class hierarchy
            }
        }
        assertNotNull("TypeInformation is expected to provide an 'attributeList' field",
                attributeListField);
        attributeListField.setAccessible(true);
        attributeListField.set(typeInformation, attributeList);

        // When invoked
        List<Object> attributes = (List<Object>) (List<?>) typeInformation.getAttributes();

        // Then all registered attributes are returned in their original order
        assertThat(attributes, Matchers.contains(firstAttribute, secondAttribute));

        // And the result is a defensive copy: modifying the internal list afterwards
        // does not change an already returned list
        attributeList.clear();
        assertThat(attributes, Matchers.hasSize(2));

        // And the returned list cannot be modified
        try {
            attributes.add(firstAttribute);
            fail("getAttributes() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of an ImmutableList
        }
    }
}
