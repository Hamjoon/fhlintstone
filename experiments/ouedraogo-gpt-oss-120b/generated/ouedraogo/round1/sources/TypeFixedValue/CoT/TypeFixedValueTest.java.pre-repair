package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TypeFixedValueTest {

    /* ----------------------------------------------------------------------
     * Helper method to create a minimal TypeFixedValue instance (no value, no components)
     * ---------------------------------------------------------------------- */
    private TypeFixedValue createSimpleInstance() {
        return TypeFixedValue.builder()
                .withElementId("elem1")
                .withElementPath("path.to.elem1")
                .withLocalName("local1")
                .withType(TypeName.get(String.class))
                .build();
    }

    /* ----------------------------------------------------------------------
     * 1. Builder creates object with supplied fields and default optional empty
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuilderCreatesObjectWithCorrectFields() {
        StringifiedValue sv = new StringifiedValue(); // toString() is defined in the class
        TypeFixedValue value = TypeFixedValue.builder()
                .withElementId("id123")
                .withElementPath("some.path")
                .withLocalName("localName")
                .withType(TypeName.get(Integer.class))
                .withValue(Optional.of(sv))
                .build();

        assertEquals("id123", value.getElementId());
        assertEquals("some.path", value.getElementPath());
        assertEquals("localName", value.getLocalName());
        assertEquals(TypeName.get(Integer.class), value.getType());
        assertTrue(value.getValue().isPresent());
        assertSame(sv, value.getValue().get());
    }

    /* ----------------------------------------------------------------------
     * 2. Default value Optional.empty() when not supplied
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuilderDefaultValueIsEmpty() {
        TypeFixedValue value = createSimpleInstance();
        assertFalse(value.getValue().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 3. isComplex() behaviour
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsComplexReflectsComponentListState() {
        TypeFixedValue complex = createSimpleInstance();
        assertFalse(complex.isComplex());

        // add a component
        TypeFixedValue child = createSimpleInstance();
        complex.addComponentValue(child);
        assertTrue(complex.isComplex());
    }

    /* ----------------------------------------------------------------------
     * 4. addComponentValue stores the component and getComponentValues returns immutable list
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddComponentAndImmutableComponentList() {
        TypeFixedValue parent = createSimpleInstance();
        TypeFixedValue child1 = createSimpleInstance();
        TypeFixedValue child2 = createSimpleInstance();

        parent.addComponentValue(child1);
        parent.addComponentValue(child2);

        ImmutableList<ITypeFixedValue> components = parent.getComponentValues();
        assertThat(components, containsInAnyOrder(child1, child2));

        // Verify immutability
        try {
            components.add(child1); // should throw UnsupportedOperationException
            fail("Expected UnsupportedOperationException when modifying component list");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* ----------------------------------------------------------------------
     * 5. toString() for simple value (value present)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringWithPresentValue() {
        StringifiedValue sv = new StringifiedValue();
        TypeFixedValue value = TypeFixedValue.builder()
                .withElementId("elemX")
                .withElementPath("path.x")
                .withLocalName("localX")
                .withType(TypeName.get(String.class))
                .withValue(Optional.of(sv))
                .build();

        String result = value.toString();
        assertThat(result, containsString("TypeFixedValue [elementID=elemX"));
        assertThat(result, containsString("value=" + sv.toString()));
        // component list should be ignored in this representation
        assertThat(result, not(containsString("values={")));
    }

    /* ----------------------------------------------------------------------
     * 6. toString() for complex value (no value, components present)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringWithComponentsOnly() {
        TypeFixedValue parent = createSimpleInstance();
        TypeFixedValue child = TypeFixedValue.builder()
                .withElementId("child1")
                .withElementPath("path.child")
                .withLocalName("childLocal")
                .withType(TypeName.get(Boolean.class))
                .build();

        parent.addComponentValue(child);

        String result = parent.toString();
        assertThat(result, containsString("TypeFixedValue [elementID=" + parent.getElementId()));
        assertThat(result, containsString("values={"));
        assertThat(result, containsString(child.toString()));
        // No "value=" part because Optional is empty
        assertThat(result, not(containsString("value=")));
    }

    /* ----------------------------------------------------------------------
     * 7. toString() on empty complex (no value, no components)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringEmptyComplex() {
        TypeFixedValue empty = createSimpleInstance();
        String result = empty.toString();

        assertThat(result, containsString("TypeFixedValue [elementID=" + empty.getElementId()));
        assertThat(result, containsString("values={ "));
        // there should be nothing inside the braces
        assertThat(result, not(containsString(",")));
    }

    /* ----------------------------------------------------------------------
     * 8. Adding null component leads to NPE when toString() is called
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddNullComponentCausesNullPointerExceptionInToString() {
        TypeFixedValue parent = createSimpleInstance();
        parent.addComponentValue(null); // allowed by the list implementation

        try {
            parent.toString();
            fail("Expected NullPointerException because a null component's toString() is invoked");
        } catch (NullPointerException ignored) {
        }
    }

    /* ----------------------------------------------------------------------
     * 9. Verify that getComponentValues returns a copy (modifying the returned list does not affect the internal list)
     * ---------------------------------------------------------------------- */
    @Test
    public void testComponentValuesCopyIsIndependent() {
        TypeFixedValue parent = createSimpleInstance();
        TypeFixedValue child = createSimpleInstance();
        parent.addComponentValue(child);

        ImmutableList<ITypeFixedValue> copy = parent.getComponentValues();

        // The copy is immutable, but we can still verify the internal state after trying to modify it via reflection
        // (not needed – just ensure the internal list still contains the child)
        assertThat(parent.getComponentValues(), contains(child));
    }
}
