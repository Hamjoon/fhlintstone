package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassData;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ClassData}.
 *
 * <p>{@code ClassData} is abstract and its Lombok {@code @SuperBuilder} builder is abstract as well,
 * therefore no {@code builder().build()} call is possible. The fixtures below create the object through
 * the generated (protected) constructor and hand it a stand-in for the builder argument, so that the
 * real field initialisation and the real method bodies of {@code ClassData} are executed.</p>
 */
public class ClassDataTest {

    private static final ClassName TEST_CLASS_NAME = ClassName.get("de.fhlintstone.fhir", "TestResource");
    private static final TypeName TEST_SUPER_TYPE_NAME = ClassName.get("de.fhlintstone.fhir", "DomainResource");
    private static final String TEST_STRUCTURE_DEFINITION_NAME = "StructureDefinition/TestResource";
    private static final String TEST_STRUCTURE_DEFINITION_URL = "http://hl7.org/fhir/StructureDefinition/test-resource";

    // ---------------------------------------------------------------------------------------------
    // Fixtures / helpers
    // ---------------------------------------------------------------------------------------------

    /**
     * Creates a real {@link ClassData} instance through the generated constructor.
     */
    private static ClassData newClassData() throws Exception {
        Constructor<?>[] constructors = ClassData.class.getDeclaredConstructors();
        assertEquals("ClassData must expose exactly one (builder) constructor", 1, constructors.length);

        Constructor<?> constructor = constructors[0];
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock(parameterTypes[i]);
        }
        return (ClassData) constructor.newInstance(arguments);
    }

    private static void setProperty(ClassData target, String fieldName, Object value) throws Exception {
        Field field = ClassData.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static IClassAttribute newAttributeStub() {
        return Mockito.mock(IClassAttribute.class);
    }

    private static IFixedValueRule newRuleStub() {
        return Mockito.mock(IFixedValueRule.class);
    }

    // ---------------------------------------------------------------------------------------------
    // Structural / contract tests
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testClassDataIsAnAbstractImplementationOfIClassData() {
        assertTrue("ClassData must be abstract", Modifier.isAbstract(ClassData.class.getModifiers()));
        assertTrue("ClassData must implement IClassData", IClassData.class.isAssignableFrom(ClassData.class));
    }

    @Test
    public void testClassDataDoesNotExposeAPublicConstructor() {
        assertEquals("No public constructor may be exposed", 0, ClassData.class.getConstructors().length);
        for (Constructor<?> constructor : ClassData.class.getDeclaredConstructors()) {
            assertFalse("Constructor must not be public", Modifier.isPublic(constructor.getModifiers()));
        }
    }

    @Test
    public void testGetAttributesHasExpectedSignature() throws Exception {
        Method method = ClassData.class.getMethod("getAttributes");

        assertTrue(Modifier.isPublic(method.getModifiers()));
        assertFalse("getAttributes() must be concretely implemented", Modifier.isAbstract(method.getModifiers()));
        assertEquals(0, method.getParameterCount());
        assertEquals(ImmutableList.class, method.getReturnType());

        Type genericReturnType = method.getGenericReturnType();
        assertTrue(genericReturnType instanceof ParameterizedType);
        assertEquals(IClassAttribute.class, ((ParameterizedType) genericReturnType).getActualTypeArguments()[0]);
    }

    @Test
    public void testGetFixedValueRulesHasExpectedSignature() throws Exception {
        Method method = ClassData.class.getMethod("getFixedValueRules");

        assertTrue(Modifier.isPublic(method.getModifiers()));
        assertFalse("getFixedValueRules() must be concretely implemented", Modifier.isAbstract(method.getModifiers()));
        assertEquals(0, method.getParameterCount());
        assertEquals(ImmutableList.class, method.getReturnType());

        Type genericReturnType = method.getGenericReturnType();
        assertTrue(genericReturnType instanceof ParameterizedType);
        assertEquals(IFixedValueRule.class, ((ParameterizedType) genericReturnType).getActualTypeArguments()[0]);
    }

    @Test
    public void testAddAttributeHasExpectedSignature() throws Exception {
        Method method = ClassData.class.getMethod("addAttribute", IClassAttribute.class);

        assertTrue(Modifier.isPublic(method.getModifiers()));
        assertFalse(Modifier.isAbstract(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
        assertEquals(1, method.getParameterCount());
    }

    @Test
    public void testAddFixedValueRuleHasExpectedSignature() throws Exception {
        Method method = ClassData.class.getMethod("addFixedValueRule", IFixedValueRule.class);

        assertTrue(Modifier.isPublic(method.getModifiers()));
        assertFalse(Modifier.isAbstract(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
        assertEquals(1, method.getParameterCount());
    }

    @Test
    public void testGeneratedGettersHaveExpectedSignatures() throws Exception {
        assertEquals(ClassName.class, ClassData.class.getMethod("getClassName").getReturnType());
        assertEquals(TypeName.class, ClassData.class.getMethod("getSuperclassName").getReturnType());
        assertEquals(boolean.class, ClassData.class.getMethod("isAbstractClass").getReturnType());
        assertEquals(String.class, ClassData.class.getMethod("getStructureDefinitionName").getReturnType());
        assertEquals(String.class, ClassData.class.getMethod("getStructureDefinitionURL").getReturnType());
        assertEquals(boolean.class, ClassData.class.getMethod("isDerivedFromPrimitiveType").getReturnType());

        Method classAnnotationGetter = ClassData.class.getMethod("getClassAnnotation");
        assertEquals(Optional.class, classAnnotationGetter.getReturnType());
        assertEquals(
                ClassAnnotation.class,
                ((ParameterizedType) classAnnotationGetter.getGenericReturnType()).getActualTypeArguments()[0]);
    }

    @Test
    public void testEveryIClassDataContractMethodIsPubliclyImplemented() throws Exception {
        for (Method interfaceMethod : IClassData.class.getMethods()) {
            Method implemented =
                    ClassData.class.getMethod(interfaceMethod.getName(), interfaceMethod.getParameterTypes());

            assertTrue(
                    interfaceMethod.getName() + "() must be public",
                    Modifier.isPublic(implemented.getModifiers()));
            assertEquals(interfaceMethod.getReturnType(), implemented.getReturnType());
        }
    }

    @Test
    public void testAllBackingFieldsArePrivateFinalInstanceFields() throws Exception {
        String[] expectedFields = {
                "className",
                "superclassName",
                "abstractClass",
                "structureDefinitionName",
                "structureDefinitionURL",
                "derivedFromPrimitiveType",
                "classAnnotation",
                "attributeList",
                "fixedValueRuleList"
        };

        for (String fieldName : expectedFields) {
            Field field = ClassData.class.getDeclaredField(fieldName);
            assertTrue(fieldName + " must be private", Modifier.isPrivate(field.getModifiers()));
            assertTrue(fieldName + " must be final", Modifier.isFinal(field.getModifiers()));
            assertFalse(fieldName + " must be an instance field", Modifier.isStatic(field.getModifiers()));
        }
    }

    // ---------------------------------------------------------------------------------------------
    // getAttributes() / addAttribute()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testAttributesAreEmptyByDefault() throws Exception {
        ClassData classData = newClassData();

        ImmutableList<IClassAttribute> attributes = classData.getAttributes();

        assertNotNull("getAttributes() must never return null", attributes);
        assertTrue(attributes.isEmpty());
    }

    @Test
    public void testAddAttributeStoresTheGivenAttribute() throws Exception {
        ClassData classData = newClassData();
        IClassAttribute attribute = newAttributeStub();

        classData.addAttribute(attribute);

        assertThat(classData.getAttributes(), Matchers.contains(attribute));
        assertThat(classData.getAttributes(), Matchers.hasSize(1));
    }

    @Test
    public void testAddAttributesKeepsInsertionOrder() throws Exception {
        ClassData classData = newClassData();
        IClassAttribute first = newAttributeStub();
        IClassAttribute second = newAttributeStub();
        IClassAttribute third = newAttributeStub();

        classData.addAttribute(first);
        classData.addAttribute(second);
        classData.addAttribute(third);

        assertThat(classData.getAttributes(), Matchers.contains(first, second, third));
    }

    @Test
    public void testAddingTheSameAttributeTwiceKeepsBothEntries() throws Exception {
        ClassData classData = newClassData();
        IClassAttribute attribute = newAttributeStub();

        classData.addAttribute(attribute);
        classData.addAttribute(attribute);

        assertEquals(2, classData.getAttributes().size());
        assertThat(classData.getAttributes(), Matchers.contains(attribute, attribute));
    }

    @Test
    public void testAddAttributeAcceptsNullWithoutValidation() throws Exception {
        ClassData classData = newClassData();

        classData.addAttribute(null);

        assertEquals(1, classData.getAttributes().size());
        assertNull(classData.getAttributes().get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedAttributeListRejectsAdd() throws Exception {
        ClassData classData = newClassData();
        classData.addAttribute(newAttributeStub());

        classData.getAttributes().add(newAttributeStub());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedAttributeListRejectsRemove() throws Exception {
        ClassData classData = newClassData();
        IClassAttribute attribute = newAttributeStub();
        classData.addAttribute(attribute);

        classData.getAttributes().remove(attribute);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedAttributeListRejectsClear() throws Exception {
        ClassData classData = newClassData();
        classData.addAttribute(newAttributeStub());

        classData.getAttributes().clear();
    }

    @Test
    public void testReturnedAttributeListIsASnapshotOfTheCurrentState() throws Exception {
        ClassData classData = newClassData();
        IClassAttribute first = newAttributeStub();
        IClassAttribute second = newAttributeStub();

        classData.addAttribute(first);
        ImmutableList<IClassAttribute> snapshot = classData.getAttributes();
        classData.addAttribute(second);

        assertThat(snapshot, Matchers.contains(first));
        assertThat(classData.getAttributes(), Matchers.contains(first, second));
    }

    @Test
    public void testGetAttributesReturnsANewListInstanceOnEveryCall() throws Exception {
        ClassData classData = newClassData();
        classData.addAttribute(newAttributeStub());

        ImmutableList<IClassAttribute> firstCall = classData.getAttributes();
        ImmutableList<IClassAttribute> secondCall = classData.getAttributes();

        assertNotSame("A defensive copy must be handed out", firstCall, secondCall);
        assertEquals(firstCall, secondCall);
    }

    @Test
    public void testManyAttributesAreRetainedInInsertionOrder() throws Exception {
        ClassData classData = newClassData();
        int numberOfAttributes = 50;
        List<IClassAttribute> expected = new ArrayList<>(numberOfAttributes);

        for (int index = 0; index < numberOfAttributes; index++) {
            IClassAttribute attribute = newAttributeStub();
            expected.add(attribute);
            classData.addAttribute(attribute);
        }

        assertEquals(numberOfAttributes, classData.getAttributes().size());
        assertEquals(expected, new ArrayList<>(classData.getAttributes()));
    }

    // ---------------------------------------------------------------------------------------------
    // getFixedValueRules() / addFixedValueRule()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testFixedValueRulesAreEmptyByDefault() throws Exception {
        ClassData classData = newClassData();

        ImmutableList<IFixedValueRule> rules = classData.getFixedValueRules();

        assertNotNull("getFixedValueRules() must never return null", rules);
        assertTrue(rules.isEmpty());
    }

    @Test
    public void testAddFixedValueRuleStoresTheGivenRule() throws Exception {
        ClassData classData = newClassData();
        IFixedValueRule rule = newRuleStub();

        classData.addFixedValueRule(rule);

        assertThat(classData.getFixedValueRules(), Matchers.contains(rule));
        assertThat(classData.getFixedValueRules(), Matchers.hasSize(1));
    }

    @Test
    public void testAddFixedValueRulesKeepsInsertionOrder() throws Exception {
        ClassData classData = newClassData();
        IFixedValueRule first = newRuleStub();
        IFixedValueRule second = newRuleStub();

        classData.addFixedValueRule(first);
        classData.addFixedValueRule(second);

        assertThat(classData.getFixedValueRules(), Matchers.contains(first, second));
    }

    @Test
    public void testAddingTheSameFixedValueRuleTwiceKeepsBothEntries() throws Exception {
        ClassData classData = newClassData();
        IFixedValueRule rule = newRuleStub();

        classData.addFixedValueRule(rule);
        classData.addFixedValueRule(rule);

        assertEquals(2, classData.getFixedValueRules().size());
    }

    @Test
    public void testAddFixedValueRuleAcceptsNullWithoutValidation() throws Exception {
        ClassData classData = newClassData();

        classData.addFixedValueRule(null);

        assertEquals(1, classData.getFixedValueRules().size());
        assertNull(classData.getFixedValueRules().get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedFixedValueRuleListRejectsAdd() throws Exception {
        ClassData classData = newClassData();
        classData.addFixedValueRule(newRuleStub());

        classData.getFixedValueRules().add(newRuleStub());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedFixedValueRuleListRejectsSet() throws Exception {
        ClassData classData = newClassData();
        IFixedValueRule rule = newRuleStub();
        classData.addFixedValueRule(rule);

        classData.getFixedValueRules().set(0, newRuleStub());
    }

    @Test
    public void testReturnedFixedValueRuleListIsASnapshotOfTheCurrentState() throws Exception {
        ClassData classData = newClassData();
        IFixedValueRule first = newRuleStub();
        IFixedValueRule second = newRuleStub();

        classData.addFixedValueRule(first);
        ImmutableList<IFixedValueRule> snapshot = classData.getFixedValueRules();
        classData.addFixedValueRule(second);

        assertThat(snapshot, Matchers.contains(first));
        assertThat(classData.getFixedValueRules(), Matchers.contains(first, second));
    }

    // ---------------------------------------------------------------------------------------------
    // Interaction between the two collections
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testAttributesAndFixedValueRulesAreIndependentCollections() throws Exception {
        ClassData classData = newClassData();

        classData.addAttribute(newAttributeStub());

        assertThat(classData.getAttributes(), Matchers.hasSize(1));
        assertTrue("Adding an attribute must not add a rule", classData.getFixedValueRules().isEmpty());

        classData.addFixedValueRule(newRuleStub());

        assertThat(classData.getFixedValueRules(), Matchers.hasSize(1));
        assertThat(classData.getAttributes(), Matchers.hasSize(1));
    }

    // ---------------------------------------------------------------------------------------------
    // Generated getters
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetClassNameReturnsTheConfiguredClassName() throws Exception {
        ClassData classData = newClassData();
        setProperty(classData, "className", TEST_CLASS_NAME);

        assertSame(TEST_CLASS_NAME, classData.getClassName());
        assertTrue(classData.getClassName() instanceof TypeName);
    }

    @Test
    public void testGetSuperclassNameReturnsTheConfiguredSuperclassName() throws Exception {
        ClassData classData = newClassData();
        setProperty(classData, "superclassName", TEST_SUPER_TYPE_NAME);

        assertSame(TEST_SUPER_TYPE_NAME, classData.getSuperclassName());
    }

    @Test
    public void testIsAbstractClassReflectsTheConfiguredFlag() throws Exception {
        ClassData abstractClassData = newClassData();
        setProperty(abstractClassData, "abstractClass", Boolean.TRUE);
        assertTrue(abstractClassData.isAbstractClass());

        ClassData concreteClassData = newClassData();
        setProperty(concreteClassData, "abstractClass", Boolean.FALSE);
        assertFalse(concreteClassData.isAbstractClass());
    }

    @Test
    public void testGetStructureDefinitionNameReturnsTheConfiguredName() throws Exception {
        ClassData classData = newClassData();
        setProperty(classData, "structureDefinitionName", TEST_STRUCTURE_DEFINITION_NAME);

        assertEquals(TEST_STRUCTURE_DEFINITION_NAME, classData.getStructureDefinitionName());
    }

    @Test
    public void testGetStructureDefinitionURLReturnsTheConfiguredUrl() throws Exception {
        ClassData classData = newClassData();
        setProperty(classData, "structureDefinitionURL", TEST_STRUCTURE_DEFINITION_URL);

        assertEquals(TEST_STRUCTURE_DEFINITION_URL, classData.getStructureDefinitionURL());
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeReflectsTheConfiguredFlag() throws Exception {
        ClassData primitiveClassData = newClassData();
        setProperty(primitiveClassData, "derivedFromPrimitiveType", Boolean.TRUE);
        assertTrue(primitiveClassData.isDerivedFromPrimitiveType());

        ClassData nonPrimitiveClassData = newClassData();
        setProperty(nonPrimitiveClassData, "derivedFromPrimitiveType", Boolean.FALSE);
        assertFalse(nonPrimitiveClassData.isDerivedFromPrimitiveType());
    }

    @Test
    public void testGetClassAnnotationReturnsTheConfiguredAnnotation() throws Exception {
        ClassData annotatedClassData = newClassData();
        setProperty(annotatedClassData, "classAnnotation", Optional.of(ClassAnnotation.RESOURCE));
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), annotatedClassData.getClassAnnotation());
        assertTrue(annotatedClassData.getClassAnnotation().isPresent());

        ClassData unannotatedClassData = newClassData();
        setProperty(unannotatedClassData, "classAnnotation", Optional.<ClassAnnotation>empty());
        assertEquals(Optional.empty(), unannotatedClassData.getClassAnnotation());
        assertFalse(unannotatedClassData.getClassAnnotation().isPresent());
    }

    @Test
    public void testBooleanPropertiesDefaultToFalse() throws Exception {
        ClassData classData = newClassData();

        assertFalse(classData.isAbstractClass());
        assertFalse(classData.isDerivedFromPrimitiveType());
    }

    // ---------------------------------------------------------------------------------------------
    // equals()/hashCode() generated by @EqualsAndHashCode
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeAreGeneratedAndCoverAllProperties() throws Exception {
        ClassData first = newClassData();
        ClassData second = newClassData();

        assertEquals("Equally initialised instances must be equal", first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("equals must be reflexive", first, first);

        setProperty(first, "structureDefinitionName", TEST_STRUCTURE_DEFINITION_NAME);
        assertNotEquals("A changed property must break equality", first, second);

        assertNotEquals(first, null);
        assertNotEquals(first, new Object());
    }

    @Test
    public void testEqualityTakesTheAttributeAndRuleListsIntoAccount() throws Exception {
        ClassData first = newClassData();
        ClassData second = newClassData();

        assertEquals(first, second);

        first.addAttribute(newAttributeStub());
        assertNotEquals("An added attribute must break equality", first, second);

        ClassData third = newClassData();
        third.addFixedValueRule(newRuleStub());
        assertNotEquals("An added fixed value rule must break equality", third, second);
    }

    @Test
    public void testHashCodeIsStableForUnchangedState() throws Exception {
        ClassData classData = newClassData();
        int firstHash = classData.hashCode();

        classData.addAttribute(newAttributeStub());
        int secondHash = classData.hashCode();

        assertNotEquals("Adding an attribute must change the hash code", firstHash, secondHash);
        assertEquals(secondHash, classData.hashCode());
    }
}
