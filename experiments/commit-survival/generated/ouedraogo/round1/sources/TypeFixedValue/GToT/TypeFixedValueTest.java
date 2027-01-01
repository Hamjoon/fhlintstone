package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.StringifiedValue;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 tests for {@link TypeFixedValue}.
 *
 * <p>All instances under test are created through the Lombok generated builder
 * ({@code TypeFixedValue.builder()...build()}); the class is final and exposes no public constructor.
 * Child / component values are real {@link TypeFixedValue} instances as well - the library interface
 * {@link ITypeFixedValue} is never mocked. Only {@link TypeName} and {@link StringifiedValue}, whose
 * APIs are not part of the class under test and expose no factory method, are stubbed.
 */
public class TypeFixedValueTest {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** External JavaPoet type; only used as an opaque payload. */
    private static TypeName typeName() {
        return Mockito.mock(TypeName.class);
    }

    /** No public constructor / factory is available for this model type. */
    private static StringifiedValue stringifiedValue() {
        return Mockito.mock(StringifiedValue.class);
    }

    private static TypeFixedValue configured(String elementId, String elementPath, String localName, TypeName type) {
        return TypeFixedValue.builder()
                .withElementId(elementId)
                .withElementPath(elementPath)
                .withLocalName(localName)
                .withType(type)
                .build();
    }

    /** A real, non-mocked {@link ITypeFixedValue} used as a component value. */
    private static ITypeFixedValue leaf(String elementId) {
        return TypeFixedValue.builder()
                .withElementId(elementId)
                .withElementPath("Patient." + elementId)
                .withLocalName(elementId)
                .build();
    }

    // ------------------------------------------------------------------
    // builder() / withXxx() / build()
    // ------------------------------------------------------------------

    @Test
    public void builder_configuresEveryAttribute() {
        TypeName type = typeName();
        StringifiedValue value = stringifiedValue();

        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId("Patient.name.family")
                .withElementPath("Patient.name.family")
                .withLocalName("family")
                .withType(type)
                .withValue(Optional.of(value))
                .build();

        assertEquals("Patient.name.family", fixedValue.getElementId());
        assertEquals("Patient.name.family", fixedValue.getElementPath());
        assertEquals("family", fixedValue.getLocalName());
        assertSame(type, fixedValue.getType());
        assertEquals(Optional.of(value), fixedValue.getValue());
        assertFalse(fixedValue.isComplex());
        assertThat(fixedValue.getComponentValues(), Matchers.empty());
    }

    @Test
    public void builder_appliesTheBuilderDefaultForValue() {
        TypeFixedValue fixedValue = TypeFixedValue.builder().withElementId("id").build();

        assertNotNull("@Builder.Default must guarantee a non-null Optional", fixedValue.getValue());
        assertEquals(Optional.empty(), fixedValue.getValue());
        assertFalse(fixedValue.getValue().isPresent());
    }

    @Test
    public void builder_withoutAnyConfiguration_buildsAnEmptyInstance() {
        TypeFixedValue fixedValue = TypeFixedValue.builder().build();

        assertNull(fixedValue.getElementId());
        assertNull(fixedValue.getElementPath());
        assertNull(fixedValue.getLocalName());
        assertNull(fixedValue.getType());
        assertEquals(Optional.empty(), fixedValue.getValue());
        assertFalse(fixedValue.isComplex());
        assertNotNull(fixedValue.getComponentValues());
        assertThat(fixedValue.getComponentValues(), Matchers.empty());
    }

    @Test
    public void builder_producesIndependentInstancesForEachBuild() {
        TypeName type = typeName();
        TypeFixedValue first = configured("id", "path", "local", type);
        TypeFixedValue second = configured("id", "path", "local", type);

        first.addComponentValue(leaf("child"));

        // the component list is initialised per instance, not shared
        assertThat(second.getComponentValues(), Matchers.empty());
        assertFalse(second.isComplex());
        assertNotEquals(first, second);
    }

    // ------------------------------------------------------------------
    // getters
    // ------------------------------------------------------------------

    @Test
    public void getElementId_returnsTheConfiguredElementId() {
        assertEquals("ElementId", configured("ElementId", "path", "local", typeName()).getElementId());
    }

    @Test
    public void getElementPath_returnsTheConfiguredElementPath() {
        assertEquals("Patient.ElementId", configured("id", "Patient.ElementId", "local", typeName()).getElementPath());
    }

    @Test
    public void getLocalName_returnsTheConfiguredLocalName() {
        assertEquals("local", configured("id", "path", "local", typeName()).getLocalName());
    }

    @Test
    public void getType_returnsTheConfiguredType() {
        TypeName type = typeName();
        assertSame(type, configured("id", "path", "local", type).getType());
    }

    @Test
    public void getValue_returnsTheConfiguredStringifiedValue() {
        StringifiedValue value = stringifiedValue();
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId("id")
                .withValue(Optional.of(value))
                .build();

        assertTrue(fixedValue.getValue().isPresent());
        assertSame(value, fixedValue.getValue().get());
    }

    // ------------------------------------------------------------------
    // isComplex()
    // ------------------------------------------------------------------

    @Test
    public void isComplex_isFalseWhenNoComponentValueWasAdded() {
        assertFalse(configured("id", "path", "local", typeName()).isComplex());
    }

    @Test
    public void isComplex_isFalseEvenWhenAPlainValueIsSetButNoComponentWasAdded() {
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId("id")
                .withValue(Optional.of(stringifiedValue()))
                .build();

        assertTrue(fixedValue.getValue().isPresent());
        assertFalse(fixedValue.isComplex());
    }

    @Test
    public void isComplex_isTrueAfterAddingAComponentValue() {
        TypeFixedValue parent = configured("id", "path", "local", typeName());

        parent.addComponentValue(leaf("child"));

        assertTrue(parent.isComplex());
    }

    // ------------------------------------------------------------------
    // getComponentValues()
    // ------------------------------------------------------------------

    @Test
    public void getComponentValues_isEmptyAndImmutableByDefault() {
        ImmutableList<ITypeFixedValue> components =
                configured("id", "path", "local", typeName()).getComponentValues();

        assertNotNull(components);
        assertThat(components, Matchers.empty());

        try {
            components.add(leaf("child"));
            fail("getComponentValues() must hand out an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected - ImmutableList.copyOf
        }
    }

    @Test
    public void getComponentValues_returnsAnImmutableSnapshotInInsertionOrder() {
        TypeFixedValue parent = configured("id", "path", "local", typeName());
        ITypeFixedValue first = leaf("first");
        ITypeFixedValue second = leaf("second");

        parent.addComponentValue(first);
        parent.addComponentValue(second);

        ImmutableList<ITypeFixedValue> components = parent.getComponentValues();
        assertEquals(2, components.size());
        assertSame(first, components.get(0));
        assertSame(second, components.get(1));

        try {
            components.set(0, leaf("replaced"));
            fail("getComponentValues() must hand out an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected - ImmutableList.copyOf
        }

        assertThat(parent.getComponentValues(), Matchers.contains(first, second));
    }

    @Test
    public void getComponentValues_snapshotIsNotAffectedByLaterAdditions() {
        TypeFixedValue parent = configured("id", "path", "local", typeName());

        ImmutableList<ITypeFixedValue> before = parent.getComponentValues();
        parent.addComponentValue(leaf("child"));

        assertThat(before, Matchers.empty());
        assertEquals(1, parent.getComponentValues().size());
    }

    // ------------------------------------------------------------------
    // addComponentValue()
    // ------------------------------------------------------------------

    @Test
    public void addComponentValue_appendsTheComponentAndTurnsTheParentIntoAComplexValue() {
        TypeFixedValue parent = configured("id", "path", "local", typeName());
        ITypeFixedValue child = leaf("child");

        parent.addComponentValue(child);

        assertTrue(parent.isComplex());
        assertThat(parent.getComponentValues(), Matchers.contains(child));
    }

    @Test
    public void addComponentValue_keepsDuplicatesAndTheirOrder() {
        TypeFixedValue parent = configured("id", "path", "local", typeName());
        ITypeFixedValue child = leaf("child");
        ITypeFixedValue other = leaf("other");

        parent.addComponentValue(child);
        parent.addComponentValue(other);
        parent.addComponentValue(child);

        assertEquals(3, parent.getComponentValues().size());
        assertThat(parent.getComponentValues(), Matchers.contains(child, other, child));
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void toString_printsElementIdAndSingleValueWhenAPresentValueExists() {
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId("Patient.active")
                .withValue(Optional.of(stringifiedValue()))
                .build();

        String printed = fixedValue.toString();

        assertThat(printed, Matchers.startsWith("TypeFixedValue [elementID=Patient.active, value="));
        assertThat(printed, Matchers.endsWith("]"));
        assertThat(printed, Matchers.not(Matchers.containsString("values={")));
    }

    @Test
    public void toString_printsTheComponentValuesWhenNoValueIsPresent() {
        TypeFixedValue parent = configured("complex", "path", "local", typeName());
        parent.addComponentValue(leaf("child"));

        assertEquals("TypeFixedValue [elementID=complex, values={ TypeFixedValue [elementID=child, values={  }] }]",
                parent.toString());
    }

    @Test
    public void toString_joinsSeveralComponentValuesWithCommas() {
        TypeFixedValue parent = configured("complex", "path", "local", typeName());
        parent.addComponentValue(leaf("a"));
        parent.addComponentValue(leaf("b"));

        String printed = parent.toString();

        assertThat(printed, Matchers.startsWith("TypeFixedValue [elementID=complex, values={ "));
        assertThat(printed, Matchers.endsWith(" }]"));
        assertThat(printed, Matchers.containsString("], TypeFixedValue [elementID=b,"));
        assertThat(printed.indexOf("TypeFixedValue [elementID=a,"),
                Matchers.lessThan(printed.indexOf("TypeFixedValue [elementID=b,")));
    }

    @Test
    public void toString_rendersAnEmptyComponentListAsTwoBlankBraces() {
        assertEquals("TypeFixedValue [elementID=null, values={  }]",
                TypeFixedValue.builder().build().toString());
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void equals_twoIdenticallyConfiguredInstancesAreEqual() {
        TypeName type = typeName();
        TypeFixedValue left = configured("id", "path", "local", type);
        TypeFixedValue right = configured("id", "path", "local", type);

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void hashCode_isStableForEqualInstances() {
        TypeName type = typeName();

        assertEquals(configured("id", "path", "local", type).hashCode(),
                configured("id", "path", "local", type).hashCode());
    }

    @Test
    public void equals_detectsDifferencesInEveryAttribute() {
        TypeName type = typeName();
        TypeFixedValue base = configured("id", "path", "local", type);

        assertNotEquals(base, configured("other", "path", "local", type));
        assertNotEquals(base, configured("id", "otherPath", "local", type));
        assertNotEquals(base, configured("id", "path", "otherLocal", type));
        assertNotEquals(base, configured("id", "path", "local", typeName()));
    }

    @Test
    public void equals_includesTheFixedValueItself() {
        TypeName type = typeName();
        TypeFixedValue withoutValue = configured("id", "path", "local", type);
        TypeFixedValue withValue = TypeFixedValue.builder()
                .withElementId("id")
                .withElementPath("path")
                .withLocalName("local")
                .withType(type)
                .withValue(Optional.of(stringifiedValue()))
                .build();

        assertNotEquals(withoutValue, withValue);
        assertNotEquals(withValue, withoutValue);
    }

    @Test
    public void equals_includesComponentValues() {
        TypeName type = typeName();
        TypeFixedValue left = configured("id", "path", "local", type);
        TypeFixedValue right = configured("id", "path", "local", type);
        assertEquals(left, right);

        right.addComponentValue(leaf("child"));

        assertNotEquals(left, right);
        assertFalse(left.equals(right));
    }

    @Test
    public void equals_againstNullAndForeignTypes_isFalse() {
        TypeFixedValue fixedValue = configured("id", "path", "local", typeName());

        assertFalse(fixedValue.equals(null));
        assertFalse(fixedValue.equals("TypeFixedValue"));
        assertFalse(fixedValue.equals(new Object()));
    }

    // ------------------------------------------------------------------
    // edge cases / error scenarios
    // ------------------------------------------------------------------

    @Test
    public void addComponentValue_acceptsNull_butRenderingFailsWithNullPointerException() {
        TypeFixedValue parent = configured("complex", "path", "local", typeName());

        parent.addComponentValue(null);

        assertTrue(parent.isComplex());
        assertEquals(1, parent.getComponentValues().size());
        assertNull(parent.getComponentValues().get(0));

        try {
            parent.toString();
            fail("rendering a null component must fail");
        } catch (NullPointerException expected) {
            // Stream.map(Object::toString) dereferences the null component
        }
    }

    @Test
    public void builder_doesNotValidateNullAttributes() {
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId(null)
                .withElementPath(null)
                .withLocalName(null)
                .withType(null)
                .build();

        assertNull(fixedValue.getElementId());
        assertNull(fixedValue.getElementPath());
        assertNull(fixedValue.getLocalName());
        assertNull(fixedValue.getType());
        assertEquals("TypeFixedValue [elementID=null, values={  }]", fixedValue.toString());
    }

    @Test
    public void builder_acceptsANullOptional_andRenderingFailsWithNullPointerException() {
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId("id")
                .withValue(null)
                .build();

        assertNull(fixedValue.getValue());

        try {
            fixedValue.toString();
            fail("toString() dereferences a null Optional");
        } catch (NullPointerException expected) {
            // this.value.isPresent() on a null Optional
        }
    }
}
