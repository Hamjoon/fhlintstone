/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.fhir.ClassAnnotation;
import java.util.List;
import java.util.Optional;
import lombok.experimental.SuperBuilder;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ClassData}.
 *
 * <p>{@code ClassData} is abstract, so the tests obtain real instances through a trivial concrete
 * subclass ({@link TestClassData}) that is built with the very same Lombok {@code @SuperBuilder}
 * machinery the production code uses. Nothing of the class under test is mocked; the collaborator
 * interfaces are represented by small hand rolled stubs.
 */
public class ClassDataTest {

    private static final String MODEL_PACKAGE = "de.fhlintstone.fhir.model";
    private static final String BASE_STRUCTURE_DEFINITION_URL = "https://hl7.org/fhir/StructureDefinition/";

    // ---------------------------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------------------------

    /**
     * Behaviour free concrete subclass of the abstract class under test. It only exists so that a
     * real {@code ClassData} instance can be constructed; it adds no logic of its own.
     */
    @SuperBuilder(setterPrefix = "with")
    static class TestClassData extends ClassData {
    }

    /** Fully configured instance with conventional, human readable values. */
    private static ClassData createClassData(final String simpleName) {
        return createClassData(
                ClassName.get(MODEL_PACKAGE, simpleName),
                ClassName.get("java.lang", "Object"),
                false,
                simpleName + "StructureDefinition",
                BASE_STRUCTURE_DEFINITION_URL + simpleName,
                false,
                Optional.of(ClassAnnotation.RESOURCE));
    }

    /** Every property individually controllable, used by the equality tests. */
    private static ClassData createClassData(
            final ClassName className,
            final TypeName superclassName,
            final boolean abstractClass,
            final String structureDefinitionName,
            final String structureDefinitionURL,
            final boolean derivedFromPrimitiveType,
            final Optional<ClassAnnotation> classAnnotation) {
        return TestClassData.builder()
                .withClassName(className)
                .withSuperclassName(superclassName)
                .withAbstractClass(abstractClass)
                .withStructureDefinitionName(structureDefinitionName)
                .withStructureDefinitionURL(structureDefinitionURL)
                .withDerivedFromPrimitiveType(derivedFromPrimitiveType)
                .withClassAnnotation(classAnnotation)
                .build();
    }

    private static IClassAttribute attribute(final String name) {
        return new StubAttribute(name);
    }

    private static IFixedValueRule fixedValueRule(final String path) {
        return new StubFixedValueRule(path);
    }

    private static void assertUnsupportedOperation(final Runnable runnable) {
        try {
            runnable.run();
            fail("Expected an UnsupportedOperationException");
        } catch (final UnsupportedOperationException expected) {
            // the only acceptable outcome
        }
    }

    // ---------------------------------------------------------------------------------------
    // 1..7 - property getters
    // ---------------------------------------------------------------------------------------

    @Test
    public void gettersReturnEverythingConfiguredThroughTheBuilder() {
        final ClassData data = createClassData(
                ClassName.get(MODEL_PACKAGE, "Patient"),
                ClassName.get(MODEL_PACKAGE, "DomainResource"),
                true,
                "PatientStructureDefinition",
                BASE_STRUCTURE_DEFINITION_URL + "Patient",
                true,
                Optional.of(ClassAnnotation.DATATYPE));

        assertThat(data.getClassName(), equalTo(ClassName.get(MODEL_PACKAGE, "Patient")));
        assertThat(data.getSuperclassName(), equalTo(ClassName.get(MODEL_PACKAGE, "DomainResource")));
        assertTrue(data.isAbstractClass());
        assertEquals("PatientStructureDefinition", data.getStructureDefinitionName());
        assertEquals(BASE_STRUCTURE_DEFINITION_URL + "Patient", data.getStructureDefinitionURL());
        assertTrue(data.isDerivedFromPrimitiveType());
        assertThat(data.getClassAnnotation(), equalTo(Optional.of(ClassAnnotation.DATATYPE)));
    }

    @Test
    public void flagsAndCollectionsHaveSensibleDefaultsWhenAlmostNothingIsConfigured() {
        final ClassData data = TestClassData.builder()
                .withClassName(ClassName.get(MODEL_PACKAGE, "Unconfigured"))
                .build();

        assertFalse(data.isAbstractClass());
        assertFalse(data.isDerivedFromPrimitiveType());

        assertNotNull(data.getAttributes());
        assertTrue(data.getAttributes().isEmpty());
        assertNotNull(data.getFixedValueRules());
        assertTrue(data.getFixedValueRules().isEmpty());
    }

    @Test
    public void everyClassAnnotationConstantSurvivesTheRoundTrip() {
        for (final ClassAnnotation annotation : ClassAnnotation.values()) {
            final ClassData data = createClassData(
                    ClassName.get(MODEL_PACKAGE, "Whatever"),
                    ClassName.get("java.lang", "Object"),
                    false,
                    "Whatever",
                    BASE_STRUCTURE_DEFINITION_URL + "Whatever",
                    false,
                    Optional.of(annotation));

            assertThat(data.getClassAnnotation(), equalTo(Optional.of(annotation)));
            assertTrue(data.getClassAnnotation().isPresent());
            assertEquals(annotation, data.getClassAnnotation().get());
        }
    }

    @Test
    public void classAnnotationCanBeConfiguredAsAnEmptyOptional() {
        final ClassData data = createClassData(
                ClassName.get(MODEL_PACKAGE, "Unannotated"),
                ClassName.get("java.lang", "Object"),
                false,
                "Unannotated",
                BASE_STRUCTURE_DEFINITION_URL + "Unannotated",
                false,
                Optional.empty());

        assertThat(data.getClassAnnotation(), equalTo(Optional.empty()));
        assertFalse(data.getClassAnnotation().isPresent());
    }

    @Test
    public void classAnnotationIsNullWhenItWasNeverConfiguredAtAll() {
        final ClassData data = TestClassData.builder()
                .withClassName(ClassName.get(MODEL_PACKAGE, "NoAnnotation"))
                .build();

        // The builder assigns the raw field value: "never configured" is not the same as an
        // explicitly configured Optional.empty(). Consumers have to cope with both shapes.
        final Optional<ClassAnnotation> annotation = data.getClassAnnotation();
        assertTrue(annotation == null || !annotation.isPresent());
    }

    // ---------------------------------------------------------------------------------------
    // 8..9 - attributes
    // ---------------------------------------------------------------------------------------

    @Test
    public void aSingleAddedAttributeIsReturnedAgain() {
        final ClassData data = createClassData("Human");
        final IClassAttribute attribute = attribute("value");

        data.addAttribute(attribute);

        assertEquals(1, data.getAttributes().size());
        assertThat(data.getAttributes(), equalTo(ImmutableList.of(attribute)));
    }

    @Test
    public void attributesKeepTheirInsertionOrder() {
        final ClassData data = createClassData("Human");
        final IClassAttribute first = attribute("first");
        final IClassAttribute second = attribute("second");
        final IClassAttribute third = attribute("third");

        data.addAttribute(first);
        data.addAttribute(third);
        data.addAttribute(second);

        assertThat(data.getAttributes(), equalTo(ImmutableList.of(first, third, second)));
    }

    @Test
    public void addingTheSameAttributeTwiceKeepsBothEntries() {
        final ClassData data = createClassData("Human");
        final IClassAttribute attribute = attribute("duplicate");

        data.addAttribute(attribute);
        data.addAttribute(attribute);

        assertEquals(2, data.getAttributes().size());
        assertThat(data.getAttributes(), equalTo(ImmutableList.of(attribute, attribute)));
    }

    @Test
    public void addAttributeCurrentlyAcceptsNullWithoutAnyValidation() {
        final ClassData data = createClassData("Human");

        data.addAttribute(null);

        // Documents today's behaviour: ClassData neither validates nor filters its input.
        assertEquals(1, data.getAttributes().size());
        assertTrue(data.getAttributes().contains(null));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void getAttributesHandsOutAnImmutableCopy() {
        final ClassData data = createClassData("Human");
        data.addAttribute(attribute("value"));

        final ImmutableList<IClassAttribute> attributes = data.getAttributes();
        assertThat(attributes, instanceOf(ImmutableList.class));

        assertUnsupportedOperation(() -> ((List<IClassAttribute>) attributes).add(attribute("intruder")));

        // the rejection must not have corrupted the internal state
        assertEquals(1, data.getAttributes().size());
    }

    @Test
    public void aPreviouslyHandedOutAttributeListIsNotAffectedByLaterAdditions() {
        final ClassData data = createClassData("Human");
        final IClassAttribute first = attribute("first");
        data.addAttribute(first);

        final ImmutableList<IClassAttribute> snapshot = data.getAttributes();

        data.addAttribute(attribute("second"));

        assertThat(snapshot, equalTo(ImmutableList.of(first)));
        assertEquals(2, data.getAttributes().size());
    }

    @Test
    public void getAttributesBuildsAFreshListOnEveryCall() {
        final ClassData data = createClassData("Human");
        data.addAttribute(attribute("value"));

        final ImmutableList<IClassAttribute> firstCall = data.getAttributes();
        final ImmutableList<IClassAttribute> secondCall = data.getAttributes();

        assertNotSame(firstCall, secondCall);
        assertThat(secondCall, equalTo(firstCall));
    }

    // ---------------------------------------------------------------------------------------
    // 10..11 - fixed value rules
    // ---------------------------------------------------------------------------------------

    @Test
    public void fixedValueRulesAreEmptyByDefault() {
        final ClassData data = createClassData("Human");

        assertNotNull(data.getFixedValueRules());
        assertTrue(data.getFixedValueRules().isEmpty());
    }

    @Test
    public void aSingleAddedFixedValueRuleIsReturnedAgain() {
        final ClassData data = createClassData("Human");
        final IFixedValueRule rule = fixedValueRule("Human.value");

        data.addFixedValueRule(rule);

        assertEquals(1, data.getFixedValueRules().size());
        assertThat(data.getFixedValueRules(), equalTo(ImmutableList.of(rule)));
    }

    @Test
    public void fixedValueRulesKeepTheirInsertionOrder() {
        final ClassData data = createClassData("Human");
        final IFixedValueRule first = fixedValueRule("Human.first");
        final IFixedValueRule second = fixedValueRule("Human.second");

        data.addFixedValueRule(second);
        data.addFixedValueRule(first);

        assertThat(data.getFixedValueRules(), equalTo(ImmutableList.of(second, first)));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void getFixedValueRulesHandsOutAnImmutableCopy() {
        final ClassData data = createClassData("Human");
        data.addFixedValueRule(fixedValueRule("Human.value"));

        final ImmutableList<IFixedValueRule> rules = data.getFixedValueRules();
        assertThat(rules, instanceOf(ImmutableList.class));

        assertUnsupportedOperation(() -> ((List<IFixedValueRule>) rules).add(fixedValueRule("intruder")));

        assertEquals(1, data.getFixedValueRules().size());
    }

    @Test
    public void aPreviouslyHandedOutRuleListIsNotAffectedByLaterAdditions() {
        final ClassData data = createClassData("Human");
        final IFixedValueRule first = fixedValueRule("Human.first");
        data.addFixedValueRule(first);

        final ImmutableList<IFixedValueRule> snapshot = data.getFixedValueRules();

        data.addFixedValueRule(fixedValueRule("Human.second"));

        assertThat(snapshot, equalTo(ImmutableList.of(first)));
        assertEquals(2, data.getFixedValueRules().size());
    }

    @Test
    public void addFixedValueRuleCurrentlyAcceptsNullWithoutAnyValidation() {
        final ClassData data = createClassData("Human");

        data.addFixedValueRule(null);

        assertEquals(1, data.getFixedValueRules().size());
        assertTrue(data.getFixedValueRules().contains(null));
    }

    @Test
    public void attributesAndFixedValueRulesAreManagedIndependently() {
        final ClassData data = createClassData("Human");
        final IClassAttribute first = attribute("first");
        final IClassAttribute second = attribute("second");
        final IFixedValueRule rule = fixedValueRule("Human.first");

        data.addAttribute(first);
        data.addFixedValueRule(rule);
        data.addAttribute(second);

        assertThat(data.getAttributes(), equalTo(ImmutableList.of(first, second)));
        assertThat(data.getFixedValueRules(), equalTo(ImmutableList.of(rule)));
        assertFalse(data.getAttributes().contains(rule));
        assertFalse(data.getFixedValueRules().contains(first));
    }

    // ---------------------------------------------------------------------------------------
    // equals / hashCode (@EqualsAndHashCode)
    // ---------------------------------------------------------------------------------------

    @Test
    public void identicallyConfiguredDataObjectsAreEqualAndShareTheirHashCode() {
        final ClassData left = createClassData("Human");
        final ClassData right = createClassData("Human");

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void aDifferenceInASinglePropertyBreaksEquality() {
        final ClassData base = createClassData("Human");
        final ClassName className = base.getClassName();
        final TypeName superclassName = base.getSuperclassName();
        final String name = base.getStructureDefinitionName();
        final String url = base.getStructureDefinitionURL();
        final Optional<ClassAnnotation> annotation = base.getClassAnnotation();

        assertFalse(base.equals(createClassData(
                ClassName.get(MODEL_PACKAGE, "Person"), superclassName, false, name, url, false, annotation)));
        assertFalse(base.equals(createClassData(
                className, ClassName.get(MODEL_PACKAGE, "Element"), false, name, url, false, annotation)));
        assertFalse(base.equals(createClassData(
                className, superclassName, true, name, url, false, annotation)));
        assertFalse(base.equals(createClassData(
                className, superclassName, false, name + "Extended", url, false, annotation)));
        assertFalse(base.equals(createClassData(
                className, superclassName, false, name, url + "?version=4.0.0", false, annotation)));
        assertFalse(base.equals(createClassData(
                className, superclassName, false, name, url, true, annotation)));
        assertFalse(base.equals(createClassData(
                className, superclassName, false, name, url, false, Optional.of(ClassAnnotation.BLOCK))));
    }

    @Test
    public void attributesAndFixedValueRulesTakePartInEquality() {
        final ClassData left = createClassData("Human");
        final ClassData right = createClassData("Human");
        assertEquals(left, right);

        final IClassAttribute sharedAttribute = attribute("shared");
        final IFixedValueRule sharedRule = fixedValueRule("Human.shared");
        left.addAttribute(sharedAttribute);
        right.addAttribute(sharedAttribute);
        left.addFixedValueRule(sharedRule);
        right.addFixedValueRule(sharedRule);

        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());

        right.addAttribute(attribute("only-on-the-right"));
        assertFalse(left.equals(right));
        assertFalse(right.equals(left));
    }

    @Test
    public void equalsFollowsItsContractForNullForeignObjectsAndRepeatedCalls() {
        final ClassData data = createClassData("Human");
        final ClassData twin = createClassData("Human");

        assertEquals(data, data);                       // reflexive
        assertEquals(data, twin);                       // symmetric
        assertEquals(twin, data);
        assertFalse(data.equals(null));                 // consistent with null
        assertFalse(data.equals("Human"));              // no ClassCastException for foreign types
        assertFalse(data.equals(new Object()));
        assertEquals(data.hashCode(), data.hashCode()); // stable across calls
        assertEquals(data.hashCode(), twin.hashCode());
    }

    // ---------------------------------------------------------------------------------------
    // Collaborator stubs - ClassData only stores and hands these objects back out.
    // ---------------------------------------------------------------------------------------

    /** Minimal stand-in for {@link IClassAttribute}; only {@link #getName()} is ever observed. */
    private static final class StubAttribute implements IClassAttribute {

        private final String name;

        private StubAttribute(final String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public String toString() {
            return "StubAttribute[" + this.name + "]";
        }

        @Override
        public String getFhirName() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public String getElementId() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public Optional<String> getExtensionUrl() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public boolean isExtension() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public boolean isModifierExtension() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public Optional<String> getDescription() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public TypeName getAttributeType() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public TypeName getActualType() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public TypeName getCreationType() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public Optional<TypeName> getPrimitiveType() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public ImmutableCollection<IMappedType> getModelTypes() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public ImmutableCollection<String> getPropertyTypes() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public Optional<String> getBaseCastingMethod() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public boolean isMultiType() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public boolean isRepeating() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public AccessorGenerationMode getAccessorGenerationMode() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public int getMin() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public int getMax() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public boolean isDerivedFromPrimitiveType() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public Optional<String> getDefinition() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public ImmutableList<IClassAttributeAnnotation> getAnnotations() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }
    }

    /** Minimal stand-in for {@link IFixedValueRule}; only {@link #getPath()} is ever observed. */
    private static final class StubFixedValueRule implements IFixedValueRule {

        private final String path;

        private StubFixedValueRule(final String path) {
            this.path = path;
        }

        @Override
        public String getPath() {
            return this.path;
        }

        @Override
        public String toString() {
            return "StubFixedValueRule[" + this.path + "]";
        }

        @Override
        public String getPropertyName() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public Optional<String> getPrefix() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public TypeName getPropertyType() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public Optional<String> getValue() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public boolean isLiteral() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }

        @Override
        public ImmutableList<IFixedValueRule> getProperties() {
            throw new UnsupportedOperationException("not needed by ClassData");
        }
    }
}
