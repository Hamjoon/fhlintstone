package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.StringifiedValue;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TypeFixedValueTest {

    /** Helper to create a dummy TypeName (the actual value is irrelevant for the tests). */
    private static TypeName dummyTypeName() {
        // Using a mock because the concrete behaviour of TypeName is not under test.
        return Mockito.mock(TypeName.class);
    }

    /** Helper to create a mock StringifiedValue that returns the supplied string from toString(). */
    private static StringifiedValue mockStringifiedValue(String representation) {
        StringifiedValue mock = Mockito.mock(StringifiedValue.class);
        Mockito.when(mock.toString()).thenReturn(representation);
        return mock;
    }

    @Test
    public void testSimpleValueGettersAndToString() {
        // Arrange
        String elementId = "id123";
        String elementPath = "Patient.name";
        String localName = "name";
        TypeName type = dummyTypeName();
        StringifiedValue sv = mockStringifiedValue("simpleValue");
        Optional<StringifiedValue> optValue = Optional.of(sv);

        TypeFixedValue simple = TypeFixedValue.builder()
                .withElementId(elementId)
                .withElementPath(elementPath)
                .withLocalName(localName)
                .withType(type)
                .withValue(optValue)
                .build();

        // Act & Assert
        assertEquals(elementId, simple.getElementId());
        assertEquals(elementPath, simple.getElementPath());
        assertEquals(localName, simple.getLocalName());
        assertEquals(type, simple.getType());
        assertEquals(optValue, simple.getValue());

        // Simple values are not complex (no component values)
        assertFalse(simple.isComplex());

        // Component list must be empty
        ImmutableList<ITypeFixedValue> components = simple.getComponentValues();
        assertNotNull(components);
        assertTrue(components.isEmpty());

        // toString must contain elementID and the value's string representation
        String expected = "TypeFixedValue [elementID=" + elementId + ", value=" + sv.toString() + "]";
        assertEquals(expected, simple.toString());
    }

    @Test
    public void testComplexValueWithComponents() {
        // Arrange – parent without a direct value
        TypeFixedValue parent = TypeFixedValue.builder()
                .withElementId("parentId")
                .withElementPath("Observation.component")
                .withLocalName("component")
                .withType(dummyTypeName())
                .build();

        // Create two component values (simple ones)
        TypeFixedValue child1 = TypeFixedValue.builder()
                .withElementId("child1")
                .withElementPath("Observation.component.code")
                .withLocalName("code")
                .withType(dummyTypeName())
                .withValue(Optional.of(mockStringifiedValue("codeValue")))
                .build();

        TypeFixedValue child2 = TypeFixedValue.builder()
                .withElementId("child2")
                .withElementPath("Observation.component.value")
                .withLocalName("value")
                .withType(dummyTypeName())
                .withValue(Optional.of(mockStringifiedValue("valueString")))
                .build();

        // Act – add components
        parent.addComponentValue(child1);
        parent.addComponentValue(child2);

        // Assert
        assertTrue(parent.isComplex());

        ImmutableList<ITypeFixedValue> components = parent.getComponentValues();
        assertThat(components, containsInAnyOrder(child1, child2));
        assertEquals(2, components.size());

        // Verify immutability of the returned list
        try {
            components.add(child1);
            fail("Expected UnsupportedOperationException when modifying ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that toString reflects the component list
        String toStringResult = parent.toString();
        assertThat(toStringResult, startsWith("TypeFixedValue [elementID=parentId, values={ "));
        // Both child toString representations must appear, order is not guaranteed because of list ordering
        assertThat(toStringResult, containsString(child1.toString()));
        assertThat(toStringResult, containsString(child2.toString()));
        // Ensure proper separators are present
        assertThat(toStringResult, containsString(", "));
        assertThat(toStringResult, endsWith(" }]"));
    }

    @Test
    public void testComponentListIsSnapshotNotLive() {
        // Arrange
        TypeFixedValue parent = TypeFixedValue.builder()
                .withElementId("p")
                .withElementPath("Path")
                .withLocalName("local")
                .withType(dummyTypeName())
                .build();

        TypeFixedValue child = TypeFixedValue.builder()
                .withElementId("c")
                .withElementPath("Path.c")
                .withLocalName("cLocal")
                .withType(dummyTypeName())
                .withValue(Optional.of(mockStringifiedValue("cValue")))
                .build();

        // Capture the list before adding any component
        ImmutableList<ITypeFixedValue> emptySnapshot = parent.getComponentValues();
        assertTrue(emptySnapshot.isEmpty());

        // Add a component after snapshot
        parent.addComponentValue(child);

        // The previously captured list must remain unchanged
        assertTrue(emptySnapshot.isEmpty());

        // New snapshot reflects the added component
        ImmutableList<ITypeFixedValue> afterAdd = parent.getComponentValues();
        assertEquals(1, afterAdd.size());
        assertEquals(child, afterAdd.get(0));
    }

    @Test
    public void testIsComplexWhenNoComponents() {
        TypeFixedValue value = TypeFixedValue.builder()
                .withElementId("solo")
                .withElementPath("Path.solo")
                .withLocalName("soloLocal")
                .withType(dummyTypeName())
                .build();

        assertFalse(value.isComplex());
        assertTrue(value.getComponentValues().isEmpty());
    }

    @Test
    public void testToStringWhenNoComponentsAndNoValue() {
        TypeFixedValue empty = TypeFixedValue.builder()
                .withElementId("empty")
                .withElementPath("Path.empty")
                .withLocalName("emptyLocal")
                .withType(dummyTypeName())
                .build();

        String expected = "TypeFixedValue [elementID=empty, values={  }]";
        assertEquals(expected, empty.toString());
    }
}
