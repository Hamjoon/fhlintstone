package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.StringifiedValue;
import java.lang.reflect.Constructor;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class TypeFixedValueTest {

    private static final String ELEMENT_ID = "elem-1";
    private static final String ELEMENT_PATH = "Patient.id";
    private static final String LOCAL_NAME = "id";
    private static final TypeName TYPE_NAME = TypeName.get(String.class);

    /** Helper that tries to create a {@link StringifiedValue} instance via reflection.
     *  The real library may expose a public constructor; if not, we fall back to a
     *  no‑arg constructor (if present). The created instance is only used for its
     *  {@code toString()} representation in assertions. */
    private static StringifiedValue createStringifiedValue(String payload) {
        try {
            Constructor<StringifiedValue> ctor = StringifiedValue.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(payload);
        } catch (Exception ignored) {
            // try default constructor as a last resort
            try {
                Constructor<StringifiedValue> defCtor = StringifiedValue.class.getDeclaredConstructor();
                defCtor.setAccessible(true);
                return defCtor.newInstance();
            } catch (Exception ex) {
                throw new RuntimeException("Unable to instantiate StringifiedValue", ex);
            }
        }
    }

    /** Builds a minimal {@link TypeFixedValue} without a value (i.e. a complex‑type placeholder). */
    private static TypeFixedValue buildComplexPlaceholder() {
        return TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME)
                .withType(TYPE_NAME)
                .build(); // value defaults to Optional.empty()
    }

    /** Builds a {@link TypeFixedValue} that holds a simple (non‑complex) value. */
    private static TypeFixedValue buildSimpleValue(StringifiedValue sv) {
        return TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME)
                .withType(TYPE_NAME)
                .withValue(Optional.of(sv))
                .build();
    }

    @Test
    public void testIsComplexWhenNoComponents() {
        TypeFixedValue tfv = buildComplexPlaceholder();
        assertFalse("A newly built placeholder without added components must be non‑complex",
                tfv.isComplex());
    }

    @Test
    public void testIsComplexWhenComponentsAdded() {
        TypeFixedValue parent = buildComplexPlaceholder();
        TypeFixedValue child = buildComplexPlaceholder()
                .toBuilder() // use the generated builder to clone and modify
                .withElementId("child-1")
                .build();
        parent.addComponentValue(child);
        assertTrue("After adding a component, isComplex() must return true", parent.isComplex());
    }

    @Test
    public void testAddComponentValueAndRetrieval() {
        TypeFixedValue parent = buildComplexPlaceholder();
        TypeFixedValue child1 = buildComplexPlaceholder()
                .toBuilder()
                .withElementId("child-1")
                .build();
        TypeFixedValue child2 = buildComplexPlaceholder()
                .toBuilder()
                .withElementId("child-2")
                .build();

        parent.addComponentValue(child1);
        parent.addComponentValue(child2);

        ImmutableList<ITypeFixedValue> components = parent.getComponentValues();
        assertEquals("Exactly two components should be present", 2, components.size());
        assertSame("First component must be the first added instance", child1, components.get(0));
        assertSame("Second component must be the second added instance", child2, components.get(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testComponentValuesListIsImmutable() {
        TypeFixedValue parent = buildComplexPlaceholder();
        TypeFixedValue child = buildComplexPlaceholder()
                .toBuilder()
                .withElementId("child")
                .build();
        parent.addComponentValue(child);
        ImmutableList<ITypeFixedValue> retrieved = parent.getComponentValues();
        // The following must throw because ImmutableList does not support mutation
        retrieved.add(child);
    }

    @Test
    public void testToStringWithSimpleValue() {
        StringifiedValue sv = createStringifiedValue("12345");
        TypeFixedValue tfv = buildSimpleValue(sv);

        String result = tfv.toString();

        assertTrue("toString must contain the element ID", result.contains("elementID=" + ELEMENT_ID));
        assertTrue("toString must contain the stringified value", result.contains("value=" + sv.toString()));
        // Ensure the representation does not contain the component‑list marker
        assertFalse("Simple value representation must not contain \"values={\"",
                result.contains("values={"));
    }

    @Test
    public void testToStringWithComponents() {
        TypeFixedValue parent = buildComplexPlaceholder();

        TypeFixedValue childA = buildComplexPlaceholder()
                .toBuilder()
                .withElementId("child-A")
                .build();
        TypeFixedValue childB = buildComplexPlaceholder()
                .toBuilder()
                .withElementId("child-B")
                .build();

        parent.addComponentValue(childA);
        parent.addComponentValue(childB);

        String result = parent.toString();

        assertTrue("toString must contain the parent element ID", result.contains("elementID=" + ELEMENT_ID));
        // The branch for complex values prints "values={ ... }"
        assertTrue("Complex representation must contain \"values={\"",
                result.contains("values={"));
        // Both child IDs must appear inside the braces
        assertTrue("Child A ID must appear in the string", result.contains(childA.getElementId()));
        assertTrue("Child B ID must appear in the string", result.contains(childB.getElementId()));
    }

    @Test(expected = NullPointerException.class)
    public void testAddComponentValueRejectsNull() {
        TypeFixedValue parent = buildComplexPlaceholder();
        // According to the implementation, adding a null will cause a NPE when the list tries to store it.
        parent.addComponentValue(null);
    }

    @Test
    public void testBuilderDefaultValueIsEmptyOptional() {
        TypeFixedValue tfv = buildComplexPlaceholder();
        assertNotNull("getValue() must never return null", tfv.getValue());
        assertFalse("Default builder value must be empty", tfv.getValue().isPresent());
    }
}
