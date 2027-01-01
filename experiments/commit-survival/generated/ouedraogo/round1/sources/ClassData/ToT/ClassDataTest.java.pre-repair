package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ClassData}.
 *
 * <p>{@code ClassData} is abstract, so a behaviour free concrete subclass ({@link TestClassData}) is
 * built through the generated {@code @SuperBuilder} – exactly the way {@code TopLevelClass} and
 * {@code NestedClass} are produced in production. The class under test is therefore always a real
 * object; only the collaborator interfaces {@link IClassAttribute} and {@link IFixedValueRule} are
 * represented by lightweight doubles, because neither exposes a public factory.
 */
public class ClassDataTest {

    private static final String PACKAGE_NAME = "de.fhlintstone.fhir";
    private static final String URL_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    /**
     * Concrete stand-in for the production subclasses. It deliberately carries no state and no
     * logic, so every assertion below exercises the real {@code ClassData} implementation.
     */
    @EqualsAndHashCode(callSuper = true)
    @SuperBuilder
    private static final class TestClassData extends ClassData {
        // Intentionally empty: only the inherited state matters.
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ClassData newClassData(final String simpleName,
                                          final Optional<ClassAnnotation> annotation) {
        return TestClassData.builder()
                .withClassName(ClassName.get(PACKAGE_NAME, simpleName))
                .withSuperclassName(TypeName.OBJECT)
                .withAbstractClass(false)
                .withStructureDefinitionName(simpleName)
                .withStructureDefinitionURL(URL_PREFIX + simpleName)
                .withDerivedFromPrimitiveType(false)
                .withClassAnnotation(annotation)
                .build();
    }

    private static IClassAttribute mockAttribute(final String name) {
        final IClassAttribute attribute = Mockito.mock(IClassAttribute.class);
        Mockito.when(attribute.getName()).thenReturn(name);
        return attribute;
    }

    private static IFixedValueRule mockFixedValueRule(final String path, final String propertyName) {
        final IFixedValueRule rule = Mockito.mock(IFixedValueRule.class);
        Mockito.when(rule.getPath()).thenReturn(path);
        Mockito.when(rule.getPropertyName()).thenReturn(propertyName);
        return rule;
    }

    // ------------------------------------------------------------------
    // baseline state
    // ------------------------------------------------------------------

    @Test
    public void freshlyBuiltClassDataHasNoAttributesAndNoFixedValueRules() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));

        assertThat(classData.getAttributes(), not(nullValue()));
        assertThat(classData.getAttributes(), empty());
        assertThat(classData.getFixedValueRules(), not(nullValue()));
        assertThat(classData.getFixedValueRules(), empty());
    }

    @Test
    public void classDataIsAnAbstractImplementationOfIClassData() {
        assertTrue("ClassData must stay abstract.", Modifier.isAbstract(ClassData.class.getModifiers()));
        assertTrue("ClassData must implement IClassData.", IClassData.class.isAssignableFrom(ClassData.class));

        final IClassData view = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        assertEquals(ClassName.get(PACKAGE_NAME, "Patient"), view.getClassName());
        assertThat(view.getAttributes(), empty());
        assertThat(view.getFixedValueRules(), empty());
    }

    // ------------------------------------------------------------------
    // addAttribute / getAttributes
    // ------------------------------------------------------------------

    @Test
    public void addAttributeStoresTheGivenInstance() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        final IClassAttribute attribute = mockAttribute("birthdate");

        classData.addAttribute(attribute);

        final ImmutableList<IClassAttribute> attributes = classData.getAttributes();
        assertEquals(1, attributes.size());
        assertThat(attributes.get(0), sameInstance(attribute));
        assertEquals("birthdate", attributes.get(0).getName());
    }

    @Test
    public void addAttributePreservesInsertionOrder() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        final IClassAttribute first = mockAttribute("name");
        final IClassAttribute second = mockAttribute("gender");
        final IClassAttribute third = mockAttribute("birthDate");

        classData.addAttribute(first);
        classData.addAttribute(second);
        classData.addAttribute(third);

        final ImmutableList<IClassAttribute> attributes = classData.getAttributes();
        assertEquals(Arrays.asList(first, second, third), attributes);
        assertEquals("name", attributes.get(0).getName());
        assertEquals("gender", attributes.get(1).getName());
        assertEquals("birthDate", attributes.get(2).getName());
    }

    @Test
    public void addAttributeAllowsTheSameInstanceTwice() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        final IClassAttribute duplicated = mockAttribute("telecom");

        classData.addAttribute(duplicated);
        classData.addAttribute(duplicated);

        final ImmutableList<IClassAttribute> attributes = classData.getAttributes();
        assertEquals(2, attributes.size());
        assertThat(attributes.get(0), sameInstance(duplicated));
        assertThat(attributes.get(1), sameInstance(duplicated));
    }

    @Test
    public void getAttributesReturnsAnImmutableList() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        classData.addAttribute(mockAttribute("name"));

        final ImmutableList<IClassAttribute> attributes = classData.getAttributes();
        assertTrue("getAttributes() must hand out an ImmutableList.", attributes instanceof ImmutableList);

        try {
            attributes.add(mockAttribute("gender"));
            fail("Expected an UnsupportedOperationException when mutating the returned attribute list.");
        } catch (final UnsupportedOperationException expected) {
            // expected – the caller must not be able to touch the internal state
        }

        assertEquals(1, classData.getAttributes().size());
    }

    @Test
    public void getAttributesReturnsADefensiveSnapshot() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        final IClassAttribute name = mockAttribute("name");
        classData.addAttribute(name);

        final ImmutableList<IClassAttribute> snapshot = classData.getAttributes();
        classData.addAttribute(mockAttribute("gender"));

        assertThat(snapshot.size(), equalTo(1));
        assertThat(snapshot.get(0), sameInstance(name));
        assertThat(classData.getAttributes().size(), equalTo(2));
    }

    @Test
    public void repeatedGetterCallsReturnEquivalentCopies() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        classData.addAttribute(mockAttribute("name"));
        classData.addFixedValueRule(mockFixedValueRule("Patient.telecom", "value"));

        final ImmutableList<IClassAttribute> firstAttributes = classData.getAttributes();
        final ImmutableList<IFixedValueRule> firstRules = classData.getFixedValueRules();
        final ImmutableList<IClassAttribute> secondAttributes = classData.getAttributes();
        final ImmutableList<IFixedValueRule> secondRules = classData.getFixedValueRules();

        assertEquals(firstAttributes, secondAttributes);
        assertEquals(firstRules, secondRules);
        assertNotSame(firstAttributes, secondAttributes);
        assertNotSame(firstRules, secondRules);
    }

    @Test
    public void addingANullAttributeFailsWhenTheListIsRead() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));

        classData.addAttribute(null); // accepted by the backing ArrayList ...

        try {
            classData.getAttributes();
            fail("Expected a NullPointerException, because ImmutableList.copyOf rejects null elements.");
        } catch (final NullPointerException expected) {
            // ... but the immutable projection rejects nulls
        }
    }

    @Test
    public void handlesManyAttributesWithoutLosingOrder() {
        final ClassData classData = newClassData("Questionnaire", Optional.of(ClassAnnotation.DATATYPE));
        final List<IClassAttribute> expected = new ArrayList<>();
        for (int index = 0; index < 100; index++) {
            final IClassAttribute attribute = mockAttribute("item" + index);
            expected.add(attribute);
            classData.addAttribute(attribute);
        }

        assertEquals(expected, classData.getAttributes());
        assertEquals(100, classData.getAttributes().size());
    }

    // ------------------------------------------------------------------
    // addFixedValueRule / getFixedValueRules
    // ------------------------------------------------------------------

    @Test
    public void addFixedValueRuleStoresTheGivenInstance() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        final IFixedValueRule rule = mockFixedValueRule("Patient.telecom", "value");

        classData.addFixedValueRule(rule);

        final ImmutableList<IFixedValueRule> rules = classData.getFixedValueRules();
        assertEquals(1, rules.size());
        assertThat(rules.get(0), sameInstance(rule));
        assertEquals("Patient.telecom", rules.get(0).getPath());
    }

    @Test
    public void addFixedValueRulePreservesInsertionOrder() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        final IFixedValueRule first = mockFixedValueRule("Patient.active", "valueBoolean");
        final IFixedValueRule second = mockFixedValueRule("Patient.gender", "valueCode");

        classData.addFixedValueRule(first);
        classData.addFixedValueRule(second);

        assertEquals(Arrays.asList(first, second), classData.getFixedValueRules());
    }

    @Test
    public void getFixedValueRulesReturnsAnImmutableList() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        classData.addFixedValueRule(mockFixedValueRule("Patient.active", "valueBoolean"));

        final ImmutableList<IFixedValueRule> rules = classData.getFixedValueRules();
        assertTrue("getFixedValueRules() must hand out an ImmutableList.", rules instanceof ImmutableList);

        try {
            rules.add(mockFixedValueRule("Patient.deceased", "valueBoolean"));
            fail("Expected an UnsupportedOperationException when mutating the returned rule list.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        assertEquals(1, classData.getFixedValueRules().size());
    }

    @Test
    public void addingANullFixedValueRuleFailsWhenTheListIsRead() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));

        classData.addFixedValueRule(null);

        try {
            classData.getFixedValueRules();
            fail("Expected a NullPointerException, because ImmutableList.copyOf rejects null elements.");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void attributesAndFixedValueRulesAreIndependentCollections() {
        final ClassData classData = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));

        classData.addAttribute(mockAttribute("name"));
        classData.addFixedValueRule(mockFixedValueRule("Patient.active", "valueBoolean"));

        assertThat(classData.getAttributes().size(), equalTo(1));
        assertThat(classData.getFixedValueRules().size(), equalTo(1));

        classData.addAttribute(mockAttribute("gender"));

        assertThat(classData.getAttributes().size(), equalTo(2));
        assertThat(classData.getFixedValueRules().size(), equalTo(1));

        classData.addFixedValueRule(mockFixedValueRule("Patient.deceased", "valueBoolean"));

        assertThat(classData.getAttributes().size(), equalTo(2));
        assertThat(classData.getFixedValueRules().size(), equalTo(2));
    }

    @Test
    public void handlesManyFixedValueRulesWithoutLosingOrder() {
        final ClassData classData = newClassData("Observation", Optional.of(ClassAnnotation.DATATYPE));
        final List<IFixedValueRule> expected = new ArrayList<>();
        for (int index = 0; index < 50; index++) {
            final IFixedValueRule rule = mockFixedValueRule("Observation.component[" + index + "].code", "valueCoding");
            expected.add(rule);
            classData.addFixedValueRule(rule);
        }

        assertEquals(expected, classData.getFixedValueRules());
    }

    // ------------------------------------------------------------------
    // generated accessors, builder and value semantics
    // ------------------------------------------------------------------

    @Test
    public void gettersExposeTheValuesProvidedToTheBuilder() {
        final ClassData classData = newClassData("Observation", Optional.of(ClassAnnotation.DATATYPE));

        assertEquals(ClassName.get(PACKAGE_NAME, "Observation"), classData.getClassName());
        assertEquals(TypeName.OBJECT, classData.getSuperclassName());
        assertFalse(classData.isAbstractClass());
        assertEquals("Observation", classData.getStructureDefinitionName());
        assertEquals(URL_PREFIX + "Observation", classData.getStructureDefinitionURL());
        assertFalse(classData.isDerivedFromPrimitiveType());
        assertEquals(Optional.of(ClassAnnotation.DATATYPE), classData.getClassAnnotation());
    }

    @Test
    public void abstractClassAndDerivedFromPrimitiveTypeFlagsAreExposed() {
        final ClassData classData = TestClassData.builder()
                .withClassName(ClassName.get(PACKAGE_NAME, "BackboneElement"))
                .withSuperclassName(TypeName.OBJECT)
                .withAbstractClass(true)
                .withStructureDefinitionName("BackboneElement")
                .withStructureDefinitionURL(URL_PREFIX + "BackboneElement")
                .withDerivedFromPrimitiveType(true)
                .withClassAnnotation(Optional.of(ClassAnnotation.BLOCK))
                .build();

        assertTrue(classData.isAbstractClass());
        assertTrue(classData.isDerivedFromPrimitiveType());
        assertEquals(Optional.of(ClassAnnotation.BLOCK), classData.getClassAnnotation());
    }

    @Test
    public void classAnnotationIsEmptyWhenNoAnnotationWasProvided() {
        final ClassData classData = newClassData("Patient", Optional.empty());

        assertThat(classData.getClassAnnotation(), equalTo(Optional.<ClassAnnotation>empty()));
        assertFalse(classData.getClassAnnotation().isPresent());
    }

    @Test
    public void builderDoesNotValidateMissingValues() {
        final ClassData classData = TestClassData.builder().build();

        assertNull(classData.getClassName());
        assertNull(classData.getSuperclassName());
        assertFalse(classData.isAbstractClass());
        assertNull(classData.getStructureDefinitionName());
        assertNull(classData.getStructureDefinitionURL());
        assertFalse(classData.isDerivedFromPrimitiveType());
        assertThat(classData.getAttributes(), empty());
        assertThat(classData.getFixedValueRules(), empty());
    }

    @Test
    public void equalsAndHashCodeCoverTheValueFields() {
        final ClassData first = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        final ClassData sameValues = newClassData("Patient", Optional.of(ClassAnnotation.RESOURCE));
        final ClassData otherName = newClassData("Observation", Optional.of(ClassAnnotation.RESOURCE));
        final ClassData otherAnnotation = newClassData("Patient", Optional.of(ClassAnnotation.DATATYPE));

        assertEquals(first, first);
        assertEquals(first, sameValues);
        assertEquals(first.hashCode(), sameValues.hashCode());
        assertNotEquals(first, otherName);
        assertNotEquals(first, otherAnnotation);
        assertNotEquals(first, null);
        assertNotEquals(first, "Patient");
    }
}
