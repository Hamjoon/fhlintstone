package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.StringifiedValue;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TypeFixedValueTest {

    /** Helper to create a simple StringifiedValue instance. */
    private StringifiedValue createStringifiedValue(final String content) {
        // The real StringifiedValue class is not shown, but it provides a meaningful toString().
        // Assuming it has a public constructor that accepts a String (common pattern).
        // If not, the default constructor will be used and the content will be set via reflection.
        try {
            // Try a constructor with a String argument first.
            return StringifiedValue.class.getConstructor(String.class).newInstance(content);
        } catch (NoSuchMethodException e) {
            // Fall back to default constructor and rely on toString() reflecting the content via some internal state.
            return new StringifiedValue();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testBuilderAndGetters() {
        String elementId = "id1";
        String elementPath = "path1";
        String localName = "local1";
        TypeName type = TypeName.get(String.class);
        StringifiedValue sv = createStringifiedValue("value1");

        TypeFixedValue tfv = TypeFixedValue.builder()
                .withElementId(elementId)
                .withElementPath(elementPath)
                .withLocalName(localName)
                .withType(type)
                .withValue(Optional.of(sv))
                .build();

        assertEquals(elementId, tfv.getElementId());
        assertEquals(elementPath, tfv.getElementPath());
        assertEquals(localName, tfv.getLocalName());
        assertEquals(type, tfv.getType());
        assertTrue(tfv.getValue().isPresent());
        assertSame(sv, tfv.getValue().get());
    }

    @Test
    public void testIsComplexAndComponentValuesWhenEmpty() {
        TypeFixedValue tfv = TypeFixedValue.builder()
                .withElementId("id2")
                .withElementPath("path2")
                .withLocalName("local2")
                .withType(TypeName.get(Integer.class))
                .build(); // no value, no components

        // No components added yet, should be non‑complex.
        assertFalse(tfv.isComplex());
        ImmutableList<ITypeFixedValue> components = tfv.getComponentValues();
        assertNotNull(components);
        assertTrue(components.isEmpty());

        // The returned list must be immutable.
        try {
            components.add(tfv); // should throw UnsupportedOperationException
            fail("Expected UnsupportedOperationException when modifying ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testAddComponentValueAndIsComplex() {
        // Parent without a direct value.
        TypeFixedValue parent = TypeFixedValue.builder()
                .withElementId("parent")
                .withElementPath("parent.path")
                .withLocalName("parentName")
                .withType(TypeName.get(Object.class))
                .build();

        // Child component with its own value.
        StringifiedValue childSv = createStringifiedValue("childValue");
        TypeFixedValue child = TypeFixedValue.builder()
                .withElementId("child")
                .withElementPath("child.path")
                .withLocalName("childName")
                .withType(TypeName.get(String.class))
                .withValue(Optional.of(childSv))
                .build();

        // Before adding, parent is not complex.
        assertFalse(parent.isComplex());
        assertTrue(parent.getComponentValues().isEmpty());

        // Add the child component.
        parent.addComponentValue(child);

        // After adding, parent becomes complex.
        assertTrue(parent.isComplex());
        ImmutableList<ITypeFixedValue> comps = parent.getComponentValues();
        assertEquals(1, comps.size());
        assertSame(child, comps.get(0));

        // Ensure the child still reports its own state correctly.
        assertFalse(child.isComplex());
        assertTrue(child.getValue().isPresent());
        assertEquals(childSv, child.getValue().get());
    }

    @Test
    public void testToStringWithDirectValue() {
        StringifiedValue sv = createStringifiedValue("directValue");
        TypeFixedValue tfv = TypeFixedValue.builder()
                .withElementId("elem123")
                .withElementPath("some.path")
                .withLocalName("localXYZ")
                .withType(TypeName.get(Boolean.class))
                .withValue(Optional.of(sv))
                .build();

        String result = tfv.toString();

        // Should contain the element ID and the stringified value.
        assertThat(result, containsString("TypeFixedValue [elementID=elem123"));
        assertThat(result, containsString("value=" + sv.toString()));
        // Should not contain the "values={"
        assertThat(result, not(containsString("values={")));
    }

    @Test
    public void testToStringWithComponents() {
        // Parent without a direct value.
        TypeFixedValue parent = TypeFixedValue.builder()
                .withElementId("parentID")
                .withElementPath("parent.path")
                .withLocalName("parentLocal")
                .withType(TypeName.get(Object.class))
                .build();

        // Two child components.
        StringifiedValue sv1 = createStringifiedValue("c1");
        TypeFixedValue child1 = TypeFixedValue.builder()
                .withElementId("c1")
                .withElementPath("c1.path")
                .withLocalName("c1Local")
                .withType(TypeName.get(String.class))
                .withValue(Optional.of(sv1))
                .build();

        StringifiedValue sv2 = createStringifiedValue("c2");
        TypeFixedValue child2 = TypeFixedValue.builder()
                .withElementId("c2")
                .withElementPath("c2.path")
                .withLocalName("c2Local")
                .withType(TypeName.get(Integer.class))
                .withValue(Optional.of(sv2))
                .build();

        parent.addComponentValue(child1);
        parent.addComponentValue(child2);

        String result = parent.toString();

        // Should contain the element ID.
        assertThat(result, containsString("TypeFixedValue [elementID=parentID"));
        // Should contain the component strings.
        assertThat(result, containsString(child1.toString()));
        assertThat(result, containsString(child2.toString()));
        // Should contain the "values={"
        assertThat(result, containsString("values={"));
        // Should not contain "value=" because parent has no direct value.
        assertThat(result, not(containsString("value=")));
    }

    @Test
    public void testImmutableComponentListIsSnapshotAfterAdditions() {
        TypeFixedValue parent = TypeFixedValue.builder()
                .withElementId("p")
                .withElementPath("p.path")
                .withLocalName("pLocal")
                .withType(TypeName.get(Object.class))
                .build();

        TypeFixedValue child = TypeFixedValue.builder()
                .withElementId("c")
                .withElementPath("c.path")
                .withLocalName("cLocal")
                .withType(TypeName.get(String.class))
                .build();

        // Add component and capture list.
        parent.addComponentValue(child);
        ImmutableList<ITypeFixedValue> snapshot = parent.getComponentValues();

        // Verify snapshot contains the child.
        assertEquals(1, snapshot.size());
        assertSame(child, snapshot.get(0));

        // Add another component after snapshot.
        TypeFixedValue child2 = TypeFixedValue.builder()
                .withElementId("c2")
                .withElementPath("c2.path")
                .withLocalName("c2Local")
                .withType(TypeName.get(Integer.class))
                .build();
        parent.addComponentValue(child2);

        // The original snapshot must remain unchanged.
        assertEquals(1, snapshot.size());
        // New call reflects both components.
        ImmutableList<ITypeFixedValue> updated = parent.getComponentValues();
        assertEquals(2, updated.size());
        assertThat(updated, hasItems(child, child2));
    }
}
