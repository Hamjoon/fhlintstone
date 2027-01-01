/*
 *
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
 *
 */
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassData;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import java.util.Optional;
import lombok.experimental.SuperBuilder;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ClassData}.
 */
public class ClassDataTest {

    private static final ClassName PATIENT_CLASS_NAME =
            ClassName.get("de.fhlintstone.fhir.model", "Patient");
    private static final ClassName OBSERVATION_CLASS_NAME =
            ClassName.get("de.fhlintstone.fhir.model", "Observation");
    private static final ClassName SUPERCLASS_NAME =
            ClassName.get("de.fhlintstone.fhir.model", "DomainResource");
    private static final String STRUCTURE_DEFINITION_NAME = "Patient";
    private static final String STRUCTURE_DEFINITION_URL =
            "http://hl7.org/fhir/StructureDefinition/Patient";

    /**
     * Concrete implementation of the abstract {@link ClassData} used to exercise the inherited
     * behaviour.
     */
    @SuperBuilder
    static class TestClassData extends ClassData {
    }

    // ------------------------------------------------------------------
    // fixture helpers
    // ------------------------------------------------------------------

    private static TestClassData newData() {
        return newData(PATIENT_CLASS_NAME,
                SUPERCLASS_NAME,
                false,
                STRUCTURE_DEFINITION_NAME,
                STRUCTURE_DEFINITION_URL,
                false,
                Optional.of(ClassAnnotation.RESOURCE));
    }

    private static TestClassData newData(final ClassName className,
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

    // ------------------------------------------------------------------
    // getters
    // ------------------------------------------------------------------

    @Test
    public void gettersReturnValuesProvidedAtConstructionTime() {
        final TestClassData data = newData();

        assertNotNull(data.getClassName());
        assertEquals(PATIENT_CLASS_NAME, data.getClassName());
        assertSame(PATIENT_CLASS_NAME, data.getClassName());

        assertNotNull(data.getSuperclassName());
        assertEquals(SUPERCLASS_NAME, data.getSuperclassName());

        assertEquals(STRUCTURE_DEFINITION_NAME, data.getStructureDefinitionName());
        assertEquals(STRUCTURE_DEFINITION_URL, data.getStructureDefinitionURL());
    }

    @Test
    public void gettersAreStableAcrossInvocations() {
        final TestClassData data = newData();

        assertSame(data.getClassName(), data.getClassName());
        assertSame(data.getSuperclassName(), data.getSuperclassName());
        assertSame(data.getStructureDefinitionName(), data.getStructureDefinitionName());
        assertSame(data.getStructureDefinitionURL(), data.getStructureDefinitionURL());
        assertSame(data.getClassAnnotation(), data.getClassAnnotation());
    }

    @Test
    public void isAbstractClassReflectsProvidedFlag() {
        assertTrue(newData(PATIENT_CLASS_NAME, SUPERCLASS_NAME, true, STRUCTURE_DEFINITION_NAME,
                STRUCTURE_DEFINITION_URL, false, Optional.of(ClassAnnotation.RESOURCE))
                .isAbstractClass());

        assertFalse(newData(PATIENT_CLASS_NAME, SUPERCLASS_NAME, false, STRUCTURE_DEFINITION_NAME,
                STRUCTURE_DEFINITION_URL, false, Optional.of(ClassAnnotation.RESOURCE))
                .isAbstractClass());
    }

    @Test
    public void isDerivedFromPrimitiveTypeReflectsProvidedFlag() {
        assertTrue(newData(PATIENT_CLASS_NAME, SUPERCLASS_NAME, false, STRUCTURE_DEFINITION_NAME,
                STRUCTURE_DEFINITION_URL, true, Optional.of(ClassAnnotation.DATATYPE))
                .isDerivedFromPrimitiveType());

        assertFalse(newData().isDerivedFromPrimitiveType());
    }

    @Test
    public void classAnnotationResourceIsExposed() {
        final TestClassData data = newData(PATIENT_CLASS_NAME, SUPERCLASS_NAME, false,
                STRUCTURE_DEFINITION_NAME, STRUCTURE_DEFINITION_URL, false,
                Optional.of(ClassAnnotation.RESOURCE));

        assertTrue(data.getClassAnnotation().isPresent());
        assertEquals(ClassAnnotation.RESOURCE, data.getClassAnnotation().get());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), data.getClassAnnotation());
    }

    @Test
    public void classAnnotationDatatypeIsExposed() {
        final TestClassData data = newData(OBSERVATION_CLASS_NAME, SUPERCLASS_NAME, false,
                "Observation", "http://hl7.org/fhir/StructureDefinition/Observation", true,
                Optional.of(ClassAnnotation.DATATYPE));

        assertEquals(Optional.of(ClassAnnotation.DATATYPE), data.getClassAnnotation());
        assertTrue(data.isDerivedFromPrimitiveType());
    }

    @Test
    public void classAnnotationBlockIsExposed() {
        final TestClassData data = newData(OBSERVATION_CLASS_NAME, SUPERCLASS_NAME, true,
                "Observation", "http://hl7.org/fhir/StructureDefinition/Observation", false,
                Optional.of(ClassAnnotation.BLOCK));

        assertEquals(Optional.of(ClassAnnotation.BLOCK), data.getClassAnnotation());
        assertTrue(data.isAbstractClass());
    }

    // ------------------------------------------------------------------
    // attributes
    // ------------------------------------------------------------------

    @Test
    public void attributesAreEmptyForFreshlyCreatedClassData() {
        final TestClassData data = newData();

        assertNotNull(data.getAttributes());
        assertThat(data.getAttributes(), is(empty()));
        assertThat(data.getAttributes(), hasSize(0));
    }

    @Test
    public void addAttributeMakesAttributeAvailable() {
        final TestClassData data = newData();
        final IClassAttribute attribute = StubClassAttribute.of("birthDate");

        data.addAttribute(attribute);

        assertThat(data.getAttributes(), hasSize(1));
        assertSame(attribute, data.getAttributes().get(0));
        assertEquals("birthDate", data.getAttributes().get(0).getName());
    }

    @Test
    public void addAttributeKeepsInsertionOrder() {
        final TestClassData data = newData();
        final IClassAttribute first = StubClassAttribute.of("active");
        final IClassAttribute second = StubClassAttribute.of("birthDate");
        final IClassAttribute third = StubClassAttribute.of("gender");

        data.addAttribute(first);
        data.addAttribute(second);
        data.addAttribute(third);

        assertThat(data.getAttributes(), hasSize(3));
        assertThat(data.getAttributes(),
                contains(equalTo(first), equalTo(second), equalTo(third)));
        assertThat(data.getAttributes().stream()
                .map(IClassAttribute::getName)
                .collect(java.util.stream.Collectors.toList()),
                contains("active", "birthDate", "gender"));
    }

    @Test
    public void addSameAttributeTwiceResultsInTwoEntries() {
        final TestClassData data = newData();
        final IClassAttribute attribute = StubClassAttribute.of("active");

        data.addAttribute(attribute);
        data.addAttribute(attribute);

        assertThat(data.getAttributes(), hasSize(2));
        assertThat(data.getAttributes(), contains(sameInstance(attribute), sameInstance(attribute)));
    }

    @Test
    public void getAttributesReturnsImmutableView() {
        final TestClassData data = newData();
        data.addAttribute(StubClassAttribute.of("active"));

        final ImmutableList<IClassAttribute> attributes = data.getAttributes();

        try {
            attributes.add(StubClassAttribute.of("gender"));
            fail("Expected the returned attribute list to be immutable.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getAttributesReturnsDefensiveSnapshot() {
        final TestClassData data = newData();
        final IClassAttribute first = StubClassAttribute.of("active");
        data.addAttribute(first);

        final ImmutableList<IClassAttribute> snapshot = data.getAttributes();
        data.addAttribute(StubClassAttribute.of("birthDate"));

        assertThat(snapshot, hasSize(1));
        assertThat(snapshot, contains(sameInstance(first)));
        assertThat(data.getAttributes(), hasSize(2));
        assertNotSame(snapshot, data.getAttributes());
    }

    // ------------------------------------------------------------------
    // fixed value rules
    // ------------------------------------------------------------------

    @Test
    public void fixedValueRulesAreEmptyForFreshlyCreatedClassData() {
        final TestClassData data = newData();

        assertNotNull(data.getFixedValueRules());
        assertThat(data.getFixedValueRules(), is(empty()));
        assertThat(data.getFixedValueRules(), hasSize(0));
    }

    @Test
    public void addFixedValueRuleMakesRuleAvailable() {
        final TestClassData data = newData();
        final IFixedValueRule rule = StubFixedValueRule.of("resourceType", "Patient");

        data.addFixedValueRule(rule);

        assertThat(data.getFixedValueRules(), hasSize(1));
        assertSame(rule, data.getFixedValueRules().get(0));
        assertEquals("resourceType", data.getFixedValueRules().get(0).getPath());
        assertEquals(Optional.of("Patient"), data.getFixedValueRules().get(0).getValue());
    }

    @Test
    public void addFixedValueRuleKeepsInsertionOrder() {
        final TestClassData data = newData();
        final IFixedValueRule first = StubFixedValueRule.of("resourceType", "Patient");
        final IFixedValueRule second = StubFixedValueRule.of("text.status", "generated");

        data.addFixedValueRule(first);
        data.addFixedValueRule(second);

        assertThat(data.getFixedValueRules(), hasSize(2));
        assertThat(data.getFixedValueRules(),
                contains(equalTo(first), equalTo(second)));
    }

    @Test
    public void getFixedValueRulesReturnsImmutableView() {
        final TestClassData data = newData();
        data.addFixedValueRule(StubFixedValueRule.of("resourceType", "Patient"));

        final ImmutableList<IFixedValueRule> rules = data.getFixedValueRules();

        try {
            rules.add(StubFixedValueRule.of("text.status", "generated"));
            fail("Expected the returned fixed value rule list to be immutable.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getFixedValueRulesReturnsDefensiveSnapshot() {
        final TestClassData data = newData();
        final IFixedValueRule first = StubFixedValueRule.of("resourceType", "Patient");
        data.addFixedValueRule(first);

        final ImmutableList<IFixedValueRule> snapshot = data.getFixedValueRules();
        data.addFixedValueRule(StubFixedValueRule.of("text.status", "generated"));

        assertThat(snapshot, hasSize(1));
        assertThat(snapshot, contains(sameInstance(first)));
        assertThat(data.getFixedValueRules(), hasSize(2));
        assertNotSame(snapshot, data.getFixedValueRules());
    }

    @Test
    public void attributesAndFixedValueRulesAreIndependentCollections() {
        final TestClassData data = newData();

        data.addAttribute(StubClassAttribute.of("active"));
        data.addFixedValueRule(StubFixedValueRule.of("resourceType", "Patient"));

        assertThat(data.getAttributes(), hasSize(1));
        assertThat(data.getFixedValueRules(), hasSize(1));

        data.addAttribute(StubClassAttribute.of("birthDate"));

        assertThat(data.getAttributes(), hasSize(2));
        assertThat(data.getFixedValueRules(), hasSize(1));
    }

    // ------------------------------------------------------------------
    // equals / hashCode (provided by @EqualsAndHashCode)
    // ------------------------------------------------------------------

    @Test
    public void instancesWithEqualStateAreEqual() {
        final TestClassData first = newData();
        final TestClassData second = newData();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
        assertThat(first, equalTo(second));
        assertThat(first, is(not(sameInstance(second))));
    }

    @Test
    public void instancesSharingAttributesRemainEqual() {
        final TestClassData first = newData();
        final TestClassData second = newData();
        final IClassAttribute shared = StubClassAttribute.of("active");

        first.addAttribute(shared);
        second.addAttribute(shared);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void instancesWithDifferentClassNameAreNotEqual() {
        final TestClassData first = newData();
        final TestClassData second = newData(OBSERVATION_CLASS_NAME, SUPERCLASS_NAME, false,
                STRUCTURE_DEFINITION_NAME, STRUCTURE_DEFINITION_URL, false,
                Optional.of(ClassAnnotation.RESOURCE));

        assertNotEquals(first, second);
        assertThat(first, not(equalTo(second)));
    }

    @Test
    public void instancesWithDifferentStructureDefinitionAreNotEqual() {
        final TestClassData first = newData();
        final TestClassData otherName = newData(PATIENT_CLASS_NAME, SUPERCLASS_NAME, false,
                "Other", STRUCTURE_DEFINITION_URL, false,
                Optional.of(ClassAnnotation.RESOURCE));
        final TestClassData otherUrl = newData(PATIENT_CLASS_NAME, SUPERCLASS_NAME, false,
                STRUCTURE_DEFINITION_NAME, "http://hl7.org/fhir/StructureDefinition/Other", false,
                Optional.of(ClassAnnotation.RESOURCE));

        assertNotEquals(first, otherName);
        assertNotEquals(first, otherUrl);
    }

    @Test
    public void instancesWithDifferentFlagsOrAnnotationsAreNotEqual() {
        final TestClassData first = newData();
        final TestClassData abstractVariant = newData(PATIENT_CLASS_NAME, SUPERCLASS_NAME, true,
                STRUCTURE_DEFINITION_NAME, STRUCTURE_DEFINITION_URL, false,
                Optional.of(ClassAnnotation.RESOURCE));
        final TestClassData primitiveVariant = newData(PATIENT_CLASS_NAME, SUPERCLASS_NAME, false,
                STRUCTURE_DEFINITION_NAME, STRUCTURE_DEFINITION_URL, true,
                Optional.of(ClassAnnotation.RESOURCE));
        final TestClassData annotationVariant = newData(PATIENT_CLASS_NAME, SUPERCLASS_NAME, false,
                STRUCTURE_DEFINITION_NAME, STRUCTURE_DEFINITION_URL, false,
                Optional.of(ClassAnnotation.DATATYPE));

        assertNotEquals(first, abstractVariant);
        assertNotEquals(first, primitiveVariant);
        assertNotEquals(first, annotationVariant);
    }

    @Test
    public void instancesWithDifferentAttributesAreNotEqual() {
        final TestClassData first = newData();
        final TestClassData second = newData();

        first.addAttribute(StubClassAttribute.of("active"));
        second.addAttribute(StubClassAttribute.of("birthDate"));

        assertNotEquals(first, second);
    }

    @Test
    public void instancesWithDifferentFixedValueRulesAreNotEqual() {
        final TestClassData first = newData();
        final TestClassData second = newData();

        first.addFixedValueRule(StubFixedValueRule.of("resourceType", "Patient"));
        second.addFixedValueRule(StubFixedValueRule.of("text.status", "generated"));

        assertNotEquals(first, second);
    }

    @Test
    public void instanceIsNotEqualToNullOrForeignObject() {
        final TestClassData data = newData();

        assertNotEquals(data, null);
        assertFalse(data.equals(null));
        assertFalse(data.equals("Patient"));
        assertFalse(data.equals(new Object()));
    }

    @Test
    public void hashCodeIsConsistentForEqualInstances() {
        final TestClassData first = newData();
        final TestClassData second = newData();

        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first.hashCode(), first.hashCode());
    }

    // ------------------------------------------------------------------
    // interface contract
    // ------------------------------------------------------------------

    @Test
    public void classDataIsAccessibleThroughItsInterface() {
        final IClassData data = newData();
        final IClassAttribute attribute = StubClassAttribute.of("active");
        final IFixedValueRule rule = StubFixedValueRule.of("resourceType", "Patient");

        data.addAttribute(attribute);
        data.addFixedValueRule(rule);

        assertEquals(PATIENT_CLASS_NAME, data.getClassName());
        assertEquals(SUPERCLASS_NAME, data.getSuperclassName());
        assertFalse(data.isAbstractClass());
        assertEquals(STRUCTURE_DEFINITION_NAME, data.getStructureDefinitionName());
        assertEquals(STRUCTURE_DEFINITION_URL, data.getStructureDefinitionURL());
        assertFalse(data.isDerivedFromPrimitiveType());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), data.getClassAnnotation());
        assertThat(data.getAttributes(), contains(sameInstance(attribute)));
        assertThat(data.getFixedValueRules(), contains(sameInstance(rule)));
    }

    // ------------------------------------------------------------------
    // test doubles for the collaborator interfaces
    // ------------------------------------------------------------------

    /**
     * Minimal hand written implementation of {@link IClassAttribute}.
     */
    private static final class StubClassAttribute implements IClassAttribute {

        private final String name;

        private StubClassAttribute(final String name) {
            this.name = name;
        }

        private static StubClassAttribute of(final String name) {
            return new StubClassAttribute(name);
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public String getFhirName() {
            return this.name;
        }

        @Override
        public String getElementId() {
            return this.name;
        }

        @Override
        public Optional<String> getExtensionUrl() {
            return Optional.empty();
        }

        @Override
        public boolean isExtension() {
            return false;
        }

        @Override
        public boolean isModifierExtension() {
            return false;
        }

        @Override
        public Optional<String> getDescription() {
            return Optional.of(this.name);
        }

        @Override
        public TypeName getAttributeType() {
            return null;
        }

        @Override
        public TypeName getActualType() {
            return null;
        }

        @Override
        public TypeName getCreationType() {
            return null;
        }

        @Override
        public Optional<TypeName> getPrimitiveType() {
            return Optional.empty();
        }

        @Override
        public ImmutableCollection<IMappedType> getModelTypes() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableCollection<String> getPropertyTypes() {
            return ImmutableList.of();
        }

        @Override
        public Optional<String> getBaseCastingMethod() {
            return Optional.empty();
        }

        @Override
        public boolean isMultiType() {
            return false;
        }

        @Override
        public boolean isRepeating() {
            return false;
        }

        @Override
        public AccessorGenerationMode getAccessorGenerationMode() {
            return null;
        }

        @Override
        public int getMin() {
            return 0;
        }

        @Override
        public int getMax() {
            return 1;
        }

        @Override
        public boolean isDerivedFromPrimitiveType() {
            return false;
        }

        @Override
        public Optional<String> getDefinition() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IClassAttributeAnnotation> getAnnotations() {
            return ImmutableList.of();
        }
    }

    /**
     * Minimal hand written implementation of {@link IFixedValueRule}.
     */
    private static final class StubFixedValueRule implements IFixedValueRule {

        private final String path;
        private final String value;

        private StubFixedValueRule(final String path, final String value) {
            this.path = path;
            this.value = value;
        }

        private static StubFixedValueRule of(final String path, final String value) {
            return new StubFixedValueRule(path, value);
        }

        @Override
        public String getPath() {
            return this.path;
        }

        @Override
        public String getPropertyName() {
            return this.path;
        }

        @Override
        public Optional<String> getPrefix() {
            return Optional.empty();
        }

        @Override
        public TypeName getPropertyType() {
            return null;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(this.value);
        }

        @Override
        public boolean isLiteral() {
            return true;
        }

        @Override
        public ImmutableList<IFixedValueRule> getProperties() {
            return ImmutableList.of();
        }
    }
}
