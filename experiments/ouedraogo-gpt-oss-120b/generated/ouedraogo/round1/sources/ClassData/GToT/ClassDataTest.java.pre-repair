package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link ClassData}.
 *
 * The suite verifies:
 *   • correct construction and getter values,
 *   • normal add / get behaviour,
 *   • handling of {@code null} arguments,
 *   • immutability and defensive‑copy semantics of the returned {@code ImmutableList}s,
 *   • correct storage of optional {@code ClassAnnotation}.
 */
public class ClassDataTest {

    /** Simple concrete subclass required to instantiate the abstract {@link ClassData}. */
    private static class ConcreteClassData extends ClassData {
        public ConcreteClassData(
                ClassName className,
                TypeName superclassName,
                boolean abstractClass,
                String structureDefinitionName,
                String structureDefinitionURL,
                boolean derivedFromPrimitiveType,
                Optional<ClassAnnotation> classAnnotation) {
            super(className,
                  superclassName,
                  abstractClass,
                  structureDefinitionName,
                  structureDefinitionURL,
                  derivedFromPrimitiveType,
                  classAnnotation);
        }
    }

    /** Helper to create a minimal, fully‑initialised instance of {@link ConcreteClassData}. */
    private static ConcreteClassData createSUT(Optional<ClassAnnotation> annotationOpt) {
        ClassName cn = ClassName.get("com.example", "MyClass");
        TypeName tn = TypeName.get(String.class);
        return new ConcreteClassData(
                cn,
                tn,
                false,
                "MyStructureDef",
                "http://example.org/StructureDefinition/MyStructureDef",
                false,
                annotationOpt);
    }

    /* --------------------------------------------------------------------- */
    /*  Basic getter tests (Lombok‑generated getters)                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void gettersReturnConstructorValues() {
        Optional<ClassAnnotation> ann = Optional.of(ClassAnnotation.RESOURCE);
        ConcreteClassData data = createSUT(ann);

        assertEquals(ClassName.get("com.example", "MyClass"), data.getClassName());
        assertEquals(TypeName.get(String.class), data.getSuperclassName());
        assertFalse(data.isAbstractClass());
        assertEquals("MyStructureDef", data.getStructureDefinitionName());
        assertEquals("http://example.org/StructureDefinition/MyStructureDef",
                     data.getStructureDefinitionURL());
        assertFalse(data.isDerivedFromPrimitiveType());
        assertEquals(ann, data.getClassAnnotation());
    }

    @Test
    public void gettersHandleEmptyOptionalAnnotation() {
        ConcreteClassData data = createSUT(Optional.empty());

        assertTrue(data.getClassAnnotation().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  addAttribute / getAttributes                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void addAttributeIncreasesSizeAndIsReturned() {
        ConcreteClassData data = createSUT(Optional.empty());

        IClassAttribute mockAttr = Mockito.mock(IClassAttribute.class);
        data.addAttribute(mockAttr);

        ImmutableList<IClassAttribute> attrs = data.getAttributes();
        assertThat(attrs, hasSize(1));
        assertThat(attrs, contains(mockAttr));
    }

    @Test
    public void getAttributesReturnsImmutableCopy() {
        ConcreteClassData data = createSUT(Optional.empty());
        IClassAttribute attr = Mockito.mock(IClassAttribute.class);
        data.addAttribute(attr);

        ImmutableList<IClassAttribute> first = data.getAttributes();

        // modify the internal state after the first snapshot
        IClassAttribute attr2 = Mockito.mock(IClassAttribute.class);
        data.addAttribute(attr2);

        // the first snapshot must stay unchanged
        assertThat(first, hasSize(1));
        assertThat(first, contains(attr));

        // the new snapshot reflects the new state
        ImmutableList<IClassAttribute> second = data.getAttributes();
        assertThat(second, hasSize(2));
        assertThat(second, containsInAnyOrder(attr, attr2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void attributesListIsUnmodifiable() {
        ConcreteClassData data = createSUT(Optional.empty());
        data.addAttribute(Mockito.mock(IClassAttribute.class));
        ImmutableList<IClassAttribute> attrs = data.getAttributes();
        attrs.add(Mockito.mock(IClassAttribute.class)); // should throw
    }

    @Test
    public void addAttributeAcceptsNull() {
        ConcreteClassData data = createSUT(Optional.empty());
        data.addAttribute(null);
        ImmutableList<IClassAttribute> attrs = data.getAttributes();
        assertThat(attrs, hasSize(1));
        assertNull(attrs.get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  addFixedValueRule / getFixedValueRules                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void addFixedValueRuleIncreasesSizeAndIsReturned() {
        ConcreteClassData data = createSUT(Optional.empty());

        IFixedValueRule mockRule = Mockito.mock(IFixedValueRule.class);
        data.addFixedValueRule(mockRule);

        ImmutableList<IFixedValueRule> rules = data.getFixedValueRules();
        assertThat(rules, hasSize(1));
        assertThat(rules, contains(mockRule));
    }

    @Test
    public void getFixedValueRulesReturnsImmutableCopy() {
        ConcreteClassData data = createSUT(Optional.empty());
        IFixedValueRule rule1 = Mockito.mock(IFixedValueRule.class);
        data.addFixedValueRule(rule1);

        ImmutableList<IFixedValueRule> first = data.getFixedValueRules();

        // add another rule after first snapshot
        IFixedValueRule rule2 = Mockito.mock(IFixedValueRule.class);
        data.addFixedValueRule(rule2);

        // first snapshot unchanged
        assertThat(first, hasSize(1));
        assertThat(first, contains(rule1));

        // new snapshot reflects both rules
        ImmutableList<IFixedValueRule> second = data.getFixedValueRules();
        assertThat(second, hasSize(2));
        assertThat(second, containsInAnyOrder(rule1, rule2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void fixedValueRulesListIsUnmodifiable() {
        ConcreteClassData data = createSUT(Optional.empty());
        data.addFixedValueRule(Mockito.mock(IFixedValueRule.class));
        ImmutableList<IFixedValueRule> rules = data.getFixedValueRules();
        rules.remove(0); // should throw
    }

    @Test
    public void addFixedValueRuleAcceptsNull() {
        ConcreteClassData data = createSUT(Optional.empty());
        data.addFixedValueRule(null);
        ImmutableList<IFixedValueRule> rules = data.getFixedValueRules();
        assertThat(rules, hasSize(1));
        assertNull(rules.get(0));
    }
}
