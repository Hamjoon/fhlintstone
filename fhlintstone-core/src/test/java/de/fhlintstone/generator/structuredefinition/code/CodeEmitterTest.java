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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.Child;
import ca.uhn.fhir.model.api.annotation.DatatypeDef;
import ca.uhn.fhir.model.api.annotation.ResourceDef;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.GeneratorException;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Configuration;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.EnumFactory;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Quantity.QuantityComparator;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UriType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class CodeEmitterTest {

    private static final String PACKAGE_NAME = "unit.test.structuredefinition";
    private static final String OUTPUT_PATH = "target/generator-test";
    private JavaCompiler compiler;
    private StandardJavaFileManager fileManager;
    private MockitoSession mockito;

    @Mock
    private IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    private IAccessorProvider accessorProvider;

    private CodeEmitter emitter;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.compiler = ToolProvider.getSystemJavaCompiler();
        this.fileManager = this.compiler.getStandardFileManager(null, null, null);
        when(this.frameworkTypeLocator.getConfigurationType()).thenReturn(ClassName.get(Configuration.class));
        when(this.frameworkTypeLocator.getGenericType()).thenReturn(ClassName.get(Type.class));
        when(this.frameworkTypeLocator.getBaseType()).thenReturn(ClassName.get(Base.class));
        when(this.frameworkTypeLocator.getPropertyType()).thenReturn(ClassName.get(Property.class));
        when(this.frameworkTypeLocator.getExtensionType()).thenReturn(ClassName.get(Extension.class));
        this.emitter = new CodeEmitter(this.accessorProvider, this.frameworkTypeLocator);
    }

    @AfterEach
    void tearDown() throws IOException {
        this.fileManager.close();
        this.mockito.finishMocking();
    }

    // ======================================================================================================
    // ==
    // == class header and class-level annotations
    // ==
    // ======================================================================================================

    @Test
    void test_ClassGeneration_Baseline() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ClassGeneration_Baseline");
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertThat(generatedClass.getCanonicalName()).isEqualTo(className.canonicalName());
        assertThat(generatedClass.getSuperclass().getCanonicalName()).isEqualTo("org.hl7.fhir.r4.model.Extension");
        assertThat(Modifier.isAbstract(generatedClass.getModifiers())).isFalse();
    }

    @Test
    void test_ClassGeneration_Abstract() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ClassGeneration_Abstract");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(true);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertThat(generatedClass.getCanonicalName()).isEqualTo(className.canonicalName());
        assertThat(generatedClass.getSuperclass().getCanonicalName()).isEqualTo("org.hl7.fhir.r4.model.Extension");
        assertThat(Modifier.isAbstract(generatedClass.getModifiers())).isTrue();
    }

    @Test
    void test_ClassGeneration_ConcreteWithDescription() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ClassGeneration_WithDescription");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.of("The Description Of The StructureDefinition"));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        compileSourceFile(className);
        // only check for successful compilation because the description only influences
        // the comments
    }

    @Test
    void test_ClassGeneration_WithAnnotationResource() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ClassGeneration_WithAnnotationResource");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        final var annotation = generatedClass.getAnnotation(ResourceDef.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.name()).isEmpty();
        assertThat(annotation.id()).isEmpty();
        assertThat(annotation.profile()).isEqualTo("http://the.structure.definition");
    }

    @Test
    void test_ClassGeneration_WithAnnotationDatatype() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClassGeneration_WithAnnotationDatatype");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        final var annotation = generatedClass.getAnnotation(DatatypeDef.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.name()).isEqualTo("TheStructureDefinition");
        // TODO #4 determine whether and how to set isSpecialization and profileOf
    }

    @Test
    void test_ClassGeneration_WithAnnotationBlock() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClassGeneration_WithAnnotationBlock");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "BackboneElement"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        final var annotation = generatedClass.getAnnotation(Block.class);
        assertThat(annotation).isNotNull();
    }

    // ======================================================================================================
    // ==
    // == attributes and attribute accessors
    // ==
    // ======================================================================================================

    // we need to consider the following test cases:
    //  - single typed non repeating primitive (StringType, IntegerType, ...)
    //  - single typed non repeating element   (Address, CodeableConcept, ...)
    //  - single typed repeating primitive     (List<StringType>, ...)
    //  - single typed repeating element       (List<Address>, ...)
    //  - multi typed non-repeating            (Type)
    //  - multi typed repeating                (List<Type>)

    @Test
    void test_AttributeGeneration_SingleTypeNonRepeatingPrimitive()
            throws GeneratorException, NoSuchFieldException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeNonRepeatingPrimitive");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute1 = mock(IClassAttribute.class);
        when(inputAttribute1.getName()).thenReturn("name1");
        when(inputAttribute1.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute1.getFhirName()).thenReturn("Name1");
        when(inputAttribute1.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute1.getAttributeType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute1.getActualType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute1.getCreationType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute1.getPrimitiveType()).thenReturn(Optional.of(TypeName.BOOLEAN));
        final var modelTypes1 = ImmutableList.of(mockBooleanModelType());
        when(inputAttribute1.getMappedTypes()).thenReturn(modelTypes1);
        when(inputAttribute1.getPropertyTypes()).thenReturn(ImmutableList.of("boolean"));
        when(inputAttribute1.getBaseCastingMethod()).thenReturn(Optional.of("castToBoolean"));
        when(inputAttribute1.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute1.isRepeating()).thenReturn(false);
        when(inputAttribute1.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);

        final var inputAttribute2 = mock(IClassAttribute.class);
        when(inputAttribute2.getName()).thenReturn("name2");
        when(inputAttribute2.getElementId()).thenReturn("TheStructureDefinition.Name2");
        when(inputAttribute2.getFhirName()).thenReturn("Name2");
        when(inputAttribute2.getDescription()).thenReturn(Optional.of("description 2"));
        when(inputAttribute2.getAttributeType()).thenReturn(ClassName.get(StringType.class));
        when(inputAttribute2.getActualType()).thenReturn(ClassName.get(StringType.class));
        when(inputAttribute2.getCreationType()).thenReturn(ClassName.get(StringType.class));
        when(inputAttribute2.getPrimitiveType()).thenReturn(Optional.of(ClassName.get(String.class)));
        final var modelTypes2 = ImmutableList.of(mockStringModelType());
        when(inputAttribute2.getMappedTypes()).thenReturn(modelTypes2);
        when(inputAttribute2.getPropertyTypes()).thenReturn(ImmutableList.of("string"));
        when(inputAttribute2.getBaseCastingMethod()).thenReturn(Optional.of("castToString"));
        when(inputAttribute2.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute2.isRepeating()).thenReturn(false);
        when(inputAttribute2.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute1, inputAttribute2));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        assertThat(generatedClass.getDeclaredField("name1").getType()).isEqualTo(BooleanType.class);
        assertThat(generatedClass.getDeclaredMethod("getName1").getReturnType()).isEqualTo(boolean.class);
        assertThat(generatedClass.getDeclaredMethod("getName1Element").getReturnType())
                .isEqualTo(BooleanType.class);
        assertThat(generatedClass.getDeclaredMethod("hasName1").getReturnType()).isEqualTo(boolean.class);
        assertThat(generatedClass.getDeclaredMethod("hasName1Element").getReturnType())
                .isEqualTo(boolean.class);
        assertThat(generatedClass
                        .getDeclaredMethod("setName1", boolean.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
        assertThat(generatedClass
                        .getDeclaredMethod("setName1Element", BooleanType.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());

        assertThat(generatedClass.getDeclaredField("name2").getType()).isEqualTo(StringType.class);
        assertThat(generatedClass.getDeclaredMethod("getName2").getReturnType()).isEqualTo(String.class);
        assertThat(generatedClass.getDeclaredMethod("getName2Element").getReturnType())
                .isEqualTo(StringType.class);
        assertThat(generatedClass.getDeclaredMethod("hasName2").getReturnType()).isEqualTo(boolean.class);
        assertThat(generatedClass.getDeclaredMethod("hasName2Element").getReturnType())
                .isEqualTo(boolean.class);
        assertThat(generatedClass
                        .getDeclaredMethod("setName2", String.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
        assertThat(generatedClass
                        .getDeclaredMethod("setName2Element", StringType.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
    }

    @Test
    void test_AttributeGeneration_SingleTypeNonRepeatingPrimitive_WithAnnotations()
            throws GeneratorException, NoSuchFieldException, SecurityException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className =
                ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeNonRepeatingPrimitive_WithAnnotations");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAnnotation = mock(IClassAttributeAnnotation.class);
        when(inputAnnotation.getAnnotation()).thenReturn(ClassName.get(Child.class));
        when(inputAnnotation.getParameters()).thenReturn(ImmutableMap.of("name", "foobar", "max", 42));

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getActualType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getCreationType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getPrimitiveType()).thenReturn(Optional.of(TypeName.BOOLEAN));
        final var modelTypes = ImmutableList.of(mockBooleanModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("boolean"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToBoolean"));
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of(inputAnnotation));
        when(inputAttribute.isRepeating()).thenReturn(false);
        when(inputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        final var outputAttribute = generatedClass.getDeclaredField("name1");
        assertThat(outputAttribute.getAnnotations()).singleElement().satisfies(annotation -> {
            assertThat(annotation.annotationType()).isEqualTo(Child.class);
        });
        final var childAnnotation = outputAttribute.getAnnotation(Child.class);
        assertThat(childAnnotation).isNotNull();
        assertThat(childAnnotation.name()).isEqualTo("foobar");
        assertThat(childAnnotation.max()).isEqualTo(42);
        assertThat(childAnnotation.type()).isEmpty();
    }

    @Test
    void test_AttributeGeneration_SingleTypeNonRepeatingElement()
            throws GeneratorException, NoSuchFieldException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeNonRepeatingElement");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute1 = mock(IClassAttribute.class);
        when(inputAttribute1.getName()).thenReturn("name1");
        when(inputAttribute1.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute1.getFhirName()).thenReturn("Name1");
        when(inputAttribute1.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute1.getAttributeType()).thenReturn(ClassName.get(Address.class));
        when(inputAttribute1.getActualType()).thenReturn(ClassName.get(Address.class));
        when(inputAttribute1.getCreationType()).thenReturn(ClassName.get(Address.class));
        final var modelTypes1 = ImmutableList.of(mockAddressModelType());
        when(inputAttribute1.getMappedTypes()).thenReturn(modelTypes1);
        when(inputAttribute1.getPropertyTypes()).thenReturn(ImmutableList.of("Address"));
        when(inputAttribute1.getBaseCastingMethod()).thenReturn(Optional.of("castToAddress"));
        when(inputAttribute1.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute1.isRepeating()).thenReturn(false);
        when(inputAttribute1.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);

        final var inputAttribute2 = mock(IClassAttribute.class);
        when(inputAttribute2.getName()).thenReturn("name2");
        when(inputAttribute2.getElementId()).thenReturn("TheStructureDefinition.Name2");
        when(inputAttribute2.getFhirName()).thenReturn("Name2");
        when(inputAttribute2.getDescription()).thenReturn(Optional.of("description 2"));
        when(inputAttribute2.getAttributeType()).thenReturn(ClassName.get(CodeableConcept.class));
        when(inputAttribute2.getActualType()).thenReturn(ClassName.get(CodeableConcept.class));
        when(inputAttribute2.getCreationType()).thenReturn(ClassName.get(CodeableConcept.class));
        final var modelTypes2 = ImmutableList.of(mockCodeableConceptModelType());
        when(inputAttribute2.getMappedTypes()).thenReturn(modelTypes2);
        when(inputAttribute2.getPropertyTypes()).thenReturn(ImmutableList.of("CodeableConcept"));
        when(inputAttribute2.getBaseCastingMethod()).thenReturn(Optional.of("castToCodeableConcept"));
        when(inputAttribute2.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute2.isRepeating()).thenReturn(false);
        when(inputAttribute2.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute1, inputAttribute2));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        assertThat(generatedClass.getDeclaredField("name1").getType()).isEqualTo(Address.class);
        assertThat(generatedClass.getDeclaredMethod("getName1").getReturnType()).isEqualTo(Address.class);
        assertThat(generatedClass.getDeclaredMethod("hasName1").getReturnType()).isEqualTo(boolean.class);
        assertThat(generatedClass
                        .getDeclaredMethod("setName1", Address.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());

        assertThat(generatedClass.getDeclaredField("name2").getType()).isEqualTo(CodeableConcept.class);
        assertThat(generatedClass.getDeclaredMethod("getName2").getReturnType()).isEqualTo(CodeableConcept.class);
        assertThat(generatedClass.getDeclaredMethod("hasName2").getReturnType()).isEqualTo(boolean.class);
        assertThat(generatedClass
                        .getDeclaredMethod("setName2", CodeableConcept.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
    }

    @Test
    void test_AttributeGeneration_SingleTypeRepeatingPrimitive()
            throws GeneratorException, NoSuchFieldException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeRepeatingPrimitive");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(StringType.class));
        when(inputAttribute.getActualType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(StringType.class)));
        when(inputAttribute.getCreationType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(ArrayList.class), ClassName.get(StringType.class)));
        when(inputAttribute.getPrimitiveType()).thenReturn(Optional.of(ClassName.get(String.class)));
        final var modelTypes = ImmutableList.of(mockStringModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("string"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToString"));
        when(inputAttribute.isRepeating()).thenReturn(true);
        when(inputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        assertThat(generatedClass.getDeclaredField("name1").getType()).isEqualTo(List.class);
        assertThat(generatedClass.getDeclaredMethod("addName1Element").getReturnType())
                .isEqualTo(StringType.class);
        assertThat(generatedClass
                        .getDeclaredMethod("addName1", String.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
        assertThat(generatedClass.getDeclaredMethod("getName1").getReturnType()).isEqualTo(List.class);
        assertThat(generatedClass.getDeclaredMethod("getName1FirstRep").getReturnType())
                .isEqualTo(StringType.class);
        assertThat(generatedClass.getDeclaredMethod("hasName1").getReturnType()).isEqualTo(boolean.class);
        assertThat(generatedClass
                        .getDeclaredMethod("setName1", List.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
    }

    @Test
    void test_AttributeGeneration_SingleTypeRepeatingElement()
            throws GeneratorException, NoSuchFieldException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeRepeatingElement");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(Address.class));
        when(inputAttribute.getActualType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(Address.class)));
        when(inputAttribute.getCreationType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(ArrayList.class), ClassName.get(Address.class)));
        final var modelTypes = ImmutableList.of(mockAddressModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("Address"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToAddress"));
        when(inputAttribute.isRepeating()).thenReturn(true);
        when(inputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        assertThat(generatedClass.getDeclaredField("name1").getType()).isEqualTo(List.class);
        assertThat(generatedClass.getDeclaredMethod("addName1").getReturnType()).isEqualTo(Address.class);
        assertThat(generatedClass
                        .getDeclaredMethod("addName1", Address.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
        assertThat(generatedClass.getDeclaredMethod("getName1").getReturnType()).isEqualTo(List.class);
        assertThat(generatedClass.getDeclaredMethod("getName1FirstRep").getReturnType())
                .isEqualTo(Address.class);
        assertThat(generatedClass.getDeclaredMethod("hasName1").getReturnType()).isEqualTo(boolean.class);
        assertThat(generatedClass
                        .getDeclaredMethod("setName1", List.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
    }

    @Test
    void test_AttributeGeneration_MultiTypeNonRepeating()
            throws GeneratorException, NoSuchFieldException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_MultiTypeNonRepeating");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAnnotation = mock(IClassAttributeAnnotation.class);
        when(inputAnnotation.getAnnotation()).thenReturn(ClassName.get(Child.class));
        when(inputAnnotation.getParameters()).thenReturn(ImmutableMap.of("name", "foobar", "type", new TypeName[] {
            ClassName.get(StringType.class), ClassName.get(IntegerType.class)
        }));

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(Type.class));
        when(inputAttribute.getActualType()).thenReturn(ClassName.get(Type.class));
        when(inputAttribute.getCreationType()).thenReturn(ClassName.get(Type.class));
        final var modelTypes = ImmutableList.of(mockStringModelType(), mockIntegerModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("string", "integer"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToType"));
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of(inputAnnotation));
        when(inputAttribute.isRepeating()).thenReturn(false);
        when(inputAttribute.isMultiType()).thenReturn(true);
        when(inputAttribute.getAccessorGenerationMode()).thenReturn(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING);

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        final var outputAttribute = generatedClass.getDeclaredField("name1");
        assertThat(outputAttribute.getType()).isEqualTo(Type.class);

        assertThat(outputAttribute.getAnnotations()).singleElement().satisfies(annotation -> {
            assertThat(annotation.annotationType()).isEqualTo(Child.class);
        });
        final var childAnnotation = outputAttribute.getAnnotation(Child.class);
        assertThat(childAnnotation).isNotNull();
        assertThat(childAnnotation.name()).isEqualTo("foobar");
        assertThat(childAnnotation.type()).containsOnly(StringType.class, IntegerType.class);

        assertThat(generatedClass.getDeclaredMethod("getName1").getReturnType()).isEqualTo(Type.class);
        assertThat(generatedClass.getDeclaredMethod("getName1StringType").getReturnType())
                .isEqualTo(StringType.class);
        assertThat(generatedClass.getDeclaredMethod("getName1IntegerType").getReturnType())
                .isEqualTo(IntegerType.class);
        assertThat(generatedClass.getDeclaredMethod("hasName1").getReturnType()).isEqualTo(boolean.class);
        assertThat(generatedClass.getDeclaredMethod("hasName1StringType").getReturnType())
                .isEqualTo(boolean.class);
        assertThat(generatedClass.getDeclaredMethod("hasName1IntegerType").getReturnType())
                .isEqualTo(boolean.class);
        assertThat(generatedClass
                        .getDeclaredMethod("setName1", Type.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
        assertThat(generatedClass
                        .getDeclaredMethod("setName1", StringType.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
        assertThat(generatedClass
                        .getDeclaredMethod("setName1", IntegerType.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
    }

    @Test
    void test_AttributeGeneration_MultiTypeRepeating()
            throws GeneratorException, NoSuchFieldException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_MultiTypeRepeating");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAnnotation = mock(IClassAttributeAnnotation.class);
        when(inputAnnotation.getAnnotation()).thenReturn(ClassName.get(Child.class));
        when(inputAnnotation.getParameters()).thenReturn(ImmutableMap.of("name", "foobar", "type", new TypeName[] {
            ClassName.get(StringType.class), ClassName.get(IntegerType.class)
        }));

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(Type.class));
        when(inputAttribute.getActualType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(Type.class)));
        when(inputAttribute.getCreationType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(ArrayList.class), ClassName.get(Type.class)));
        final var modelTypes = ImmutableList.of(mockStringModelType(), mockIntegerModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("string", "integer"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToType"));
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of(inputAnnotation));
        when(inputAttribute.isRepeating()).thenReturn(true);
        when(inputAttribute.isMultiType()).thenReturn(true);
        when(inputAttribute.getAccessorGenerationMode()).thenReturn(AccessorGenerationMode.MULTI_TYPE_REPEATING);

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        final var outputAttribute = generatedClass.getDeclaredField("name1");
        assertThat(outputAttribute.getType()).isEqualTo(List.class);

        assertThat(outputAttribute.getAnnotations()).singleElement().satisfies(annotation -> {
            assertThat(annotation.annotationType()).isEqualTo(Child.class);
        });
        final var childAnnotation = outputAttribute.getAnnotation(Child.class);
        assertThat(childAnnotation).isNotNull();
        assertThat(childAnnotation.name()).isEqualTo("foobar");
        assertThat(childAnnotation.type()).containsOnly(StringType.class, IntegerType.class);

        assertThat(generatedClass
                        .getDeclaredMethod("addName1", StringType.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
        assertThat(generatedClass
                        .getDeclaredMethod("addName1", IntegerType.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
        assertThat(generatedClass.getDeclaredMethod("getName1").getReturnType()).isEqualTo(List.class);
        assertThat(generatedClass.getDeclaredMethod("hasName1").getReturnType()).isEqualTo(boolean.class);
        assertThat(generatedClass
                        .getDeclaredMethod("setName1", List.class)
                        .getReturnType()
                        .getCanonicalName())
                .isEqualTo(className.canonicalName());
    }

    // ======================================================================================================
    // ==
    // == extension and modifier extension attributes
    // ==
    // ======================================================================================================

    @Test
    void test_MethodGeneration_ExtensionAttribute_Single()
            throws GeneratorException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "MethodGeneration_ExtensionAttribute_Single");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Flag"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getActualType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getCreationType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getPrimitiveType()).thenReturn(Optional.of(TypeName.BOOLEAN));
        final var modelTypes = ImmutableList.of(mockBooleanModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("boolean"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToBoolean"));
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute.isRepeating()).thenReturn(false);
        when(inputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);
        when(inputAttribute.isExtension()).thenReturn(true);
        when(inputAttribute.getExtensionUrl()).thenReturn(Optional.of("http://the.extension.definition"));

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        // Flag is not a PrimitiveType, so the methods should not be overridden
        assertThat(generatedClass.getMethod("hasExtension").getDeclaringClass()).isNotEqualTo(generatedClass);
        assertThat(generatedClass.getMethod("getExtension").getDeclaringClass()).isNotEqualTo(generatedClass);
    }

    @Test
    void test_MethodGeneration_ExtensionAttribute_Repeating()
            throws GeneratorException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "MethodGeneration_ExtensionAttribute_Repeating");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Flag"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(Address.class));
        when(inputAttribute.getActualType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(Address.class)));
        when(inputAttribute.getCreationType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(ArrayList.class), ClassName.get(Address.class)));
        final var modelTypes = ImmutableList.of(mockAddressModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("Address"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToAddress"));
        when(inputAttribute.isRepeating()).thenReturn(true);
        when(inputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute.isExtension()).thenReturn(true);
        when(inputAttribute.getExtensionUrl()).thenReturn(Optional.of("http://the.extension.definition"));

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        // Flag is not a PrimitiveType, so the methods should not be overridden
        assertThat(generatedClass.getMethod("hasExtension").getDeclaringClass()).isNotEqualTo(generatedClass);
        assertThat(generatedClass.getMethod("getExtension").getDeclaringClass()).isNotEqualTo(generatedClass);
    }

    @Test
    void test_MethodGeneration_ModiferExtensionAttribute()
            throws GeneratorException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className =
                ClassName.get(PACKAGE_NAME, "MethodGeneration_ModifierExtensionAttribute_Repeating");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Flag"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getActualType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getCreationType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getPrimitiveType()).thenReturn(Optional.of(TypeName.BOOLEAN));
        final var modelTypes = ImmutableList.of(mockBooleanModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("boolean"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToBoolean"));
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute.isRepeating()).thenReturn(false);
        when(inputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);
        when(inputAttribute.isModifierExtension()).thenReturn(true);
        when(inputAttribute.getExtensionUrl()).thenReturn(Optional.of("http://the.extension.definition"));

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        // Flag is not a PrimitiveType, so the methods should not be overridden
        assertThat(generatedClass.getMethod("hasModifierExtension").getDeclaringClass())
                .isNotEqualTo(generatedClass);
        assertThat(generatedClass.getMethod("getModifierExtension").getDeclaringClass())
                .isNotEqualTo(generatedClass);
    }

    @Test
    void test_MethodGeneration_ModiferExtensionAttribute_Repeating()
            throws GeneratorException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className =
                ClassName.get(PACKAGE_NAME, "MethodGeneration_ModifierExtensionAttribute_Repeating");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Flag"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(Address.class));
        when(inputAttribute.getActualType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(Address.class)));
        when(inputAttribute.getCreationType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(ArrayList.class), ClassName.get(Address.class)));
        final var modelTypes = ImmutableList.of(mockAddressModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("Address"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToAddress"));
        when(inputAttribute.isRepeating()).thenReturn(true);
        when(inputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute.isModifierExtension()).thenReturn(true);
        when(inputAttribute.getExtensionUrl()).thenReturn(Optional.of("http://the.extension.definition"));

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        // Flag is not a PrimitiveType, so the methods should not be overridden
        assertThat(generatedClass.getMethod("hasModifierExtension").getDeclaringClass())
                .isNotEqualTo(generatedClass);
        assertThat(generatedClass.getMethod("getModifierExtension").getDeclaringClass())
                .isNotEqualTo(generatedClass);
    }

    // ======================================================================================================
    // ==
    // == constructors
    // ==
    // ======================================================================================================

    @Test
    void test_ConstructorGeneration_TopLevelClass_NoParams() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ConstructorGeneration_TopLevelClass_NoParams");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Address"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var constructor1 = mock(IClassConstructor.class);
        when(constructor1.isDeprecated()).thenReturn(false);
        when(constructor1.getParameters()).thenReturn(ImmutableList.of());

        when(classData.getConstructors()).thenReturn(ImmutableList.of(constructor1));
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertThat(generatedClass.getConstructors())
                .as("constructors")
                .singleElement()
                .satisfies(actualConstructor -> {
                    assertThat(actualConstructor.getParameters())
                            .as("constructor parameters")
                            .isEmpty();
                    assertThat(actualConstructor.getAnnotations()).isEmpty();
                });
    }

    @Test
    void test_ConstructorGeneration_TopLevelClass_NoParams_Deprecated() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className =
                ClassName.get(PACKAGE_NAME, "ConstructorGeneration_TopLevelClass_NoParams_Deprecated");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Address"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var constructor1 = mock(IClassConstructor.class);
        when(constructor1.isDeprecated()).thenReturn(true);
        when(constructor1.getParameters()).thenReturn(ImmutableList.of());

        when(classData.getConstructors()).thenReturn(ImmutableList.of(constructor1));
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertThat(generatedClass.getConstructors())
                .as("constructors")
                .singleElement()
                .satisfies(actualConstructor -> {
                    assertThat(actualConstructor.getParameters())
                            .as("constructor parameters")
                            .isEmpty();
                    assertThat(actualConstructor.getAnnotations())
                            .singleElement()
                            .isInstanceOf(Deprecated.class);
                });
    }

    @Test
    void test_ConstructorGeneration_TopLevelClass_SingleParameter() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ConstructorGeneration_TopLevelClass_SingleParameter");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Quantity"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        // a parameterless constructor must be present for the copy() method to work
        final var constructor1 = mock(IClassConstructor.class);
        when(constructor1.isDeprecated()).thenReturn(false);
        when(constructor1.getParameters()).thenReturn(ImmutableList.of());

        final var constructor2 = mock(IClassConstructor.class);
        when(constructor2.isDeprecated()).thenReturn(false);
        when(constructor2.getParameters())
                .thenReturn(ImmutableList.of(new IClassConstructor.ConstructorParameter(TypeName.DOUBLE, "theValue")));

        when(classData.getConstructors()).thenReturn(ImmutableList.of(constructor1, constructor2));
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertThat(generatedClass.getConstructors())
                .as("constructors")
                .hasSize(2)
                .anySatisfy(actualConstructor -> {
                    assertThat(actualConstructor.getParameters())
                            .as("constructor parameters")
                            .singleElement()
                            .satisfies(actualParameter -> {
                                assertThat(actualParameter.getType()).isEqualTo(Double.TYPE);
                            });
                    assertThat(actualConstructor.getAnnotations()).isEmpty();
                });
    }

    @Test
    void test_ConstructorGeneration_TopLevelClass_MultipleParameters() throws GeneratorException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className =
                ClassName.get(PACKAGE_NAME, "ConstructorGeneration_TopLevelClass_MultipleParameters");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Quantity"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        // a parameterless constructor must be present for the copy() method to work
        final var constructor1 = mock(IClassConstructor.class);
        when(constructor1.isDeprecated()).thenReturn(false);
        when(constructor1.getParameters()).thenReturn(ImmutableList.of());

        final var constructor2 = mock(IClassConstructor.class);
        when(constructor2.isDeprecated()).thenReturn(false);
        when(constructor2.getParameters())
                .thenReturn(ImmutableList.of(
                        new IClassConstructor.ConstructorParameter(
                                ClassName.get(QuantityComparator.class), "theComparator"),
                        new IClassConstructor.ConstructorParameter(TypeName.DOUBLE, "theValue"),
                        new IClassConstructor.ConstructorParameter(ClassName.get(String.class), "theSystem"),
                        new IClassConstructor.ConstructorParameter(ClassName.get(String.class), "theCode"),
                        new IClassConstructor.ConstructorParameter(ClassName.get(String.class), "theUnit")));
        when(classData.getConstructors()).thenReturn(ImmutableList.of(constructor1, constructor2));
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertThat(generatedClass.getConstructors())
                .as("constructors")
                .hasSize(2)
                .anySatisfy(actualConstructor -> {
                    assertThat(actualConstructor.getParameters())
                            .as("constructor parameters")
                            .hasSize(5);
                    assertThat(actualConstructor.getAnnotations()).isEmpty();
                });
    }

    @Test
    void test_ConstructorGeneration_NestedClass_ForEnum() throws GeneratorException {
        final ITopLevelClass topLevelClass = mock(ITopLevelClass.class);
        final ClassName topLevelClassName = ClassName.get(PACKAGE_NAME, "ConstructorGeneration_NestedClass_ForEnum");
        when(topLevelClass.getClassName()).thenReturn(topLevelClassName);
        when(topLevelClass.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(topLevelClass.isAbstractClass()).thenReturn(false);
        when(topLevelClass.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(topLevelClass.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(topLevelClass.getDescription()).thenReturn(Optional.empty());
        when(topLevelClass.getOutputPath()).thenReturn(OUTPUT_PATH);

        final INestedClass nestedClass = mock(INestedClass.class);
        final ClassName nestedClassName = topLevelClassName.nestedClass("MyNestedClass");
        when(nestedClass.getClassName()).thenReturn(nestedClassName);
        when(nestedClass.getSuperclassName())
                .thenReturn(ParameterizedTypeName.get(Enumeration.class, Enumerations.AdministrativeGender.class));
        when(nestedClass.getElementId()).thenReturn("My.Element.id");
        when(nestedClass.isAbstractClass()).thenReturn(false);

        // a parameterless constructor must be present for the copy() method to work
        final var nestedConstructor1 = mock(IClassConstructor.class);
        when(nestedConstructor1.isDeprecated()).thenReturn(true);
        when(nestedConstructor1.getParameters()).thenReturn(ImmutableList.of());

        final var nestedConstructor2 = mock(IClassConstructor.class);
        when(nestedConstructor2.isDeprecated()).thenReturn(false);
        when(nestedConstructor2.getParameters())
                .thenReturn(ImmutableList.of(
                        new IClassConstructor.ConstructorParameter(
                                ParameterizedTypeName.get(EnumFactory.class, AdministrativeGender.class),
                                "theEnumFactory"),
                        new IClassConstructor.ConstructorParameter(
                                ClassName.get(AdministrativeGender.class), "theValue"),
                        new IClassConstructor.ConstructorParameter(ClassName.get(Element.class), "source")));

        final var nestedConstructor3 = mock(IClassConstructor.class);
        when(nestedConstructor3.isDeprecated()).thenReturn(false);
        when(nestedConstructor3.getParameters())
                .thenReturn(ImmutableList.of(
                        new IClassConstructor.ConstructorParameter(
                                ParameterizedTypeName.get(EnumFactory.class, AdministrativeGender.class),
                                "theEnumFactory"),
                        new IClassConstructor.ConstructorParameter(
                                ClassName.get(AdministrativeGender.class), "theValue")));

        final var nestedConstructor4 = mock(IClassConstructor.class);
        when(nestedConstructor4.isDeprecated()).thenReturn(false);
        when(nestedConstructor4.getParameters())
                .thenReturn(ImmutableList.of(
                        new IClassConstructor.ConstructorParameter(
                                ParameterizedTypeName.get(EnumFactory.class, AdministrativeGender.class),
                                "theEnumFactory"),
                        new IClassConstructor.ConstructorParameter(ClassName.get(String.class), "theValue")));

        final var nestedConstructor5 = mock(IClassConstructor.class);
        when(nestedConstructor5.isDeprecated()).thenReturn(false);
        when(nestedConstructor5.getParameters())
                .thenReturn(ImmutableList.of(new IClassConstructor.ConstructorParameter(
                        ParameterizedTypeName.get(EnumFactory.class, AdministrativeGender.class), "theEnumFactory")));

        when(nestedClass.getConstructors())
                .thenReturn(ImmutableList.of(
                        nestedConstructor1,
                        nestedConstructor2,
                        nestedConstructor3,
                        nestedConstructor4,
                        nestedConstructor5));
        when(nestedClass.getAttributes()).thenReturn(ImmutableList.of());
        when(nestedClass.getFixedValueRules()).thenReturn(ImmutableList.of());

        // a parameterless constructor must be present for the copy() method to work
        final var topLevelConstructor1 = mock(IClassConstructor.class);
        when(topLevelConstructor1.isDeprecated()).thenReturn(false);
        when(topLevelConstructor1.getParameters()).thenReturn(ImmutableList.of());

        when(topLevelClass.getConstructors()).thenReturn(ImmutableList.of(topLevelConstructor1));
        when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of());
        when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(nestedClass));
        when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(topLevelClass);
        final var generatedTopLevelClass = compileSourceFile(topLevelClassName);
        assertThat(generatedTopLevelClass.getConstructors())
                .as("top-level constructors")
                .hasSize(1);
        assertThat(generatedTopLevelClass.getDeclaredClasses()).singleElement().satisfies(generatedNestedClass -> {
            assertThat(generatedNestedClass.getConstructors())
                    .as("nested constructors")
                    .hasSize(5);
        });
    }

    // ======================================================================================================
    // ==
    // == attribute-independent methods
    // ==
    // ======================================================================================================

    @Test
    void test_MethodGeneration_CommonMethodsAreOverridden()
            throws GeneratorException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "MethodGeneration_IsEmptyOverridden");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("TheStructureDefinition.Name1");
        when(inputAttribute.getFhirName()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getActualType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getCreationType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getPrimitiveType()).thenReturn(Optional.of(TypeName.BOOLEAN));
        final var modelTypes1 = ImmutableList.of(mockBooleanModelType());
        when(inputAttribute.getMappedTypes()).thenReturn(modelTypes1);
        when(inputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("boolean"));
        when(inputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToBoolean"));
        when(inputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        // can't really check the implementations here, at least not without parsing the source code
        assertThat(generatedClass.getMethod("addChild", String.class).getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass.getMethod("equalsDeep", Base.class).getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass.getMethod("equalsShallow", Base.class).getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass.getMethod("fhirType").getDeclaringClass()).isEqualTo(generatedClass);
        assertThat(generatedClass.getMethod("isEmpty").getDeclaringClass()).isEqualTo(generatedClass);
        assertThat(generatedClass
                        .getMethod("getNamedProperty", int.class, String.class, boolean.class)
                        .getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass
                        .getMethod("getProperty", int.class, String.class, boolean.class)
                        .getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass
                        .getMethod("getTypesForProperty", int.class, String.class)
                        .getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass
                        .getDeclaredMethod(
                                "listChildren", List.class) // protected method, so we have to use getDeclaredMethod
                        .getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass
                        .getMethod("makeProperty", int.class, String.class)
                        .getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass
                        .getMethod("removeChild", String.class, Base.class)
                        .getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass
                        .getMethod("setProperty", int.class, String.class, Base.class)
                        .getDeclaringClass())
                .isEqualTo(generatedClass);
        assertThat(generatedClass
                        .getMethod("setProperty", String.class, Base.class)
                        .getDeclaringClass())
                .isEqualTo(generatedClass);
    }

    // ======================================================================================================
    // ==
    // == nested classes
    // ==
    // ======================================================================================================

    @Test
    void test_NestedClass_ClassGeneration_AttributeUsage()
            throws GeneratorException, NoSuchFieldException, SecurityException {

        final ITopLevelClass topLevelClass = mock(ITopLevelClass.class);
        final ClassName topLevelClassName = ClassName.get(PACKAGE_NAME, "NestedClass_ClassGeneration");
        when(topLevelClass.getClassName()).thenReturn(topLevelClassName);
        when(topLevelClass.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(topLevelClass.isAbstractClass()).thenReturn(false);
        when(topLevelClass.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(topLevelClass.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(topLevelClass.getDescription()).thenReturn(Optional.empty());
        when(topLevelClass.getOutputPath()).thenReturn(OUTPUT_PATH);

        final INestedClass nestedClass = mock(INestedClass.class);
        final ClassName nestedClassName = topLevelClassName.nestedClass("MyNestedClass");
        when(nestedClass.getClassName()).thenReturn(nestedClassName);
        when(nestedClass.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "BackboneElement"));
        when(nestedClass.getElementId()).thenReturn("My.Element.id");
        when(nestedClass.isAbstractClass()).thenReturn(false);

        final var nestedInputAttribute = mock(IClassAttribute.class);
        when(nestedInputAttribute.getName()).thenReturn("name1");
        when(nestedInputAttribute.getElementId()).thenReturn("MyNestedClass.Name1");
        when(nestedInputAttribute.getFhirName()).thenReturn("Name1");
        when(nestedInputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(nestedInputAttribute.getAttributeType()).thenReturn(ClassName.get(Address.class));
        when(nestedInputAttribute.getActualType()).thenReturn(ClassName.get(Address.class));
        when(nestedInputAttribute.getCreationType()).thenReturn(ClassName.get(Address.class));
        final var modelTypes1 = ImmutableList.of(mockAddressModelType());
        when(nestedInputAttribute.getMappedTypes()).thenReturn(modelTypes1);
        when(nestedInputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("Address"));
        when(nestedInputAttribute.getBaseCastingMethod()).thenReturn(Optional.of("castToAddress"));
        when(nestedInputAttribute.getAnnotations()).thenReturn(ImmutableList.of());
        when(nestedInputAttribute.isRepeating()).thenReturn(false);
        when(nestedInputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);

        final var topLevelinputAttribute = mock(IClassAttribute.class);
        when(topLevelinputAttribute.getName()).thenReturn("name2");
        when(topLevelinputAttribute.getElementId()).thenReturn("MyNestedClass.Name2");
        when(topLevelinputAttribute.getFhirName()).thenReturn("Name2");
        when(topLevelinputAttribute.getDescription()).thenReturn(Optional.of("description 2"));
        when(topLevelinputAttribute.getAttributeType()).thenReturn(nestedClassName);
        when(topLevelinputAttribute.getActualType()).thenReturn(nestedClassName);
        when(topLevelinputAttribute.getCreationType()).thenReturn(nestedClassName);
        final var modelTypes2 = ImmutableList.of(mockCodeableConceptModelType());
        when(topLevelinputAttribute.getMappedTypes()).thenReturn(modelTypes2);
        when(topLevelinputAttribute.getPropertyTypes()).thenReturn(ImmutableList.of("BackboneElement"));
        when(topLevelinputAttribute.getBaseCastingMethod()).thenReturn(Optional.empty());
        when(topLevelinputAttribute.getAnnotations()).thenReturn(ImmutableList.of());
        when(topLevelinputAttribute.isRepeating()).thenReturn(false);
        when(topLevelinputAttribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);

        when(nestedClass.getConstructors()).thenReturn(ImmutableList.of());
        when(nestedClass.getAttributes()).thenReturn(ImmutableList.of(nestedInputAttribute));
        when(nestedClass.getFixedValueRules()).thenReturn(ImmutableList.of());

        when(topLevelClass.getConstructors()).thenReturn(ImmutableList.of());
        when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(topLevelinputAttribute));
        when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(nestedClass));
        when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of());

        this.emitter.generate(topLevelClass);
        final var generatedTopLevelClass = compileSourceFile(topLevelClassName);
        assertThat(generatedTopLevelClass.getDeclaredClasses()).singleElement().satisfies(generatedNestedClass -> {
            assertThat(generatedNestedClass.getCanonicalName()).isEqualTo(nestedClassName.canonicalName());
            assertThat(generatedNestedClass.getSuperclass().getCanonicalName())
                    .isEqualTo("org.hl7.fhir.r4.model.BackboneElement");
            assertThat(Modifier.isAbstract(generatedNestedClass.getModifiers())).isFalse();
            assertThat(generatedNestedClass.getDeclaredField("name1").getType()).isEqualTo(Address.class);
        });
        assertThat(generatedTopLevelClass.getDeclaredField("name2").getType().getCanonicalName())
                .isEqualTo(nestedClassName.canonicalName());
    }

    // ======================================================================================================
    // ==
    // == fixed / pattern values
    // ==
    // ======================================================================================================

    @Test
    void test_FixedValueRules_SimpleType_String() throws GeneratorException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "FixedValueRules_SimpleType_String");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Identifier"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var rule = mock(IFixedValueRule.class);
        when(rule.getPropertyName()).thenReturn("value");
        when(rule.getPath()).thenReturn("Identifier.value");
        when(rule.getPrefix()).thenReturn(Optional.empty());
        when(rule.getPropertyType()).thenReturn(ClassName.get(StringType.class));
        when(rule.getValue()).thenReturn(Optional.of("some value"));
        when(rule.isLiteral()).thenReturn(false);
        when(rule.getProperties()).thenReturn(ImmutableList.of());

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of(rule));

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        // can't really check the implementations here, at least not without parsing the source code
        assertThat(generatedClass.getMethod("create").getDeclaringClass()).isEqualTo(generatedClass);
    }

    @Test
    void test_FixedValueRules_SimpleType_Integer() throws GeneratorException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "FixedValueRules_SimpleType_Integer");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "ContactPoint"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var rule = mock(IFixedValueRule.class);
        when(rule.getPropertyName()).thenReturn("rank");
        when(rule.getPath()).thenReturn("ContactPoint.rank");
        when(rule.getPrefix()).thenReturn(Optional.empty());
        when(rule.getPropertyType()).thenReturn(ClassName.get(PositiveIntType.class));
        when(rule.getValue()).thenReturn(Optional.of("42"));
        when(rule.isLiteral()).thenReturn(true);
        when(rule.getProperties()).thenReturn(ImmutableList.of());

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of(rule));

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        // can't really check the implementations here, at least not without parsing the source code
        assertThat(generatedClass.getMethod("create").getDeclaringClass()).isEqualTo(generatedClass);
    }

    @Test
    void test_FixedValueRules_SimpleType_Boolean() throws GeneratorException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "FixedValueRules_SimpleType_Coding");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Coding"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var rule = mock(IFixedValueRule.class);
        when(rule.getPropertyName()).thenReturn("userSelected");
        when(rule.getPath()).thenReturn("Coding.userSelected");
        when(rule.getPrefix()).thenReturn(Optional.empty());
        when(rule.getPropertyType()).thenReturn(ClassName.get(BooleanType.class));
        when(rule.getValue()).thenReturn(Optional.of("true"));
        when(rule.isLiteral()).thenReturn(true);
        when(rule.getProperties()).thenReturn(ImmutableList.of());

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of(rule));

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        // can't really check the implementations here, at least not without parsing the source code
        assertThat(generatedClass.getMethod("create").getDeclaringClass()).isEqualTo(generatedClass);
    }

    @Test
    void test_FixedValueRules_ComplexType() throws GeneratorException, SecurityException, NoSuchMethodException {
        final ITopLevelClass classData = mock(ITopLevelClass.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "FixedValueRules_ComplexType");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "CodeableConcept"));
        when(classData.isAbstractClass()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var ruleSystem = mock(IFixedValueRule.class);
        when(ruleSystem.getPropertyName()).thenReturn("system");
        when(ruleSystem.getPath()).thenReturn("CodeableConcept.coding.system");
        when(ruleSystem.getPrefix()).thenReturn(Optional.of("coding"));
        when(ruleSystem.getPropertyType()).thenReturn(ClassName.get(UriType.class));
        when(ruleSystem.getValue()).thenReturn(Optional.of("http://some.wehere"));
        when(ruleSystem.isLiteral()).thenReturn(false);
        when(ruleSystem.getProperties()).thenReturn(ImmutableList.of());

        final var ruleCode = mock(IFixedValueRule.class);
        when(ruleCode.getPropertyName()).thenReturn("code");
        when(ruleCode.getPath()).thenReturn("CodeableConcept.coding.code");
        when(ruleCode.getPrefix()).thenReturn(Optional.of("coding"));
        when(ruleCode.getPropertyType()).thenReturn(ClassName.get(CodeType.class));
        when(ruleCode.getValue()).thenReturn(Optional.of("some code"));
        when(ruleCode.isLiteral()).thenReturn(false);
        when(ruleCode.getProperties()).thenReturn(ImmutableList.of());

        final var ruleUserSelected = mock(IFixedValueRule.class);
        when(ruleUserSelected.getPropertyName()).thenReturn("userSelected");
        when(ruleUserSelected.getPath()).thenReturn("CodeableConcept.coding.userSelected");
        when(ruleUserSelected.getPrefix()).thenReturn(Optional.of("coding"));
        when(ruleUserSelected.getPropertyType()).thenReturn(ClassName.get(BooleanType.class));
        when(ruleUserSelected.getValue()).thenReturn(Optional.of("false"));
        when(ruleUserSelected.isLiteral()).thenReturn(true);
        when(ruleUserSelected.getProperties()).thenReturn(ImmutableList.of());

        final var rule = mock(IFixedValueRule.class);
        when(rule.getPropertyName()).thenReturn("coding");
        when(rule.getPath()).thenReturn("CodeableConcept.coding");
        when(rule.getPrefix()).thenReturn(Optional.empty());
        when(rule.getPropertyType()).thenReturn(ClassName.get(Coding.class));
        when(rule.getValue()).thenReturn(Optional.empty());
        when(rule.getProperties()).thenReturn(ImmutableList.of(ruleSystem, ruleCode, ruleUserSelected));

        when(classData.getConstructors()).thenReturn(ImmutableList.of());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());
        when(classData.getNestedClasses()).thenReturn(ImmutableList.of());
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of(rule));

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        // can't really check the implementations here, at least not without parsing the source code
        assertThat(generatedClass.getMethod("create").getDeclaringClass()).isEqualTo(generatedClass);
    }

    // ======================================================================================================
    // ==
    // == auxiliary stuff
    // ==
    // ======================================================================================================

    private IMappedType mockBooleanModelType() {
        return mockModelType("boolean", BooleanType.class);
    }

    private IMappedType mockStringModelType() {
        return mockModelType("string", StringType.class);
    }

    private IMappedType mockIntegerModelType() {
        return mockModelType("integer", IntegerType.class);
    }

    private IMappedType mockAddressModelType() {
        return mockModelType("Address", Address.class);
    }

    private IMappedType mockCodeableConceptModelType() {
        return mockModelType("CodeableConcept", CodeableConcept.class);
    }

    private IMappedType mockModelType(String name, Class<?> type) {
        final var result = mock(IMappedType.class);
        when(result.getTypeCode()).thenReturn(name);
        when(result.getTypeCodeURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/" + name));
        final var typeName = ClassName.get(type);
        when(result.getType()).thenReturn(typeName);
        return result;
    }

    private Class<?> compileSourceFile(ClassName className) {
        final var generatedFile =
                new File(OUTPUT_PATH + "/" + className.canonicalName().replaceAll("\\.", "/") + ".java");
        assertThat(generatedFile).canRead();
        final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<JavaFileObject>();
        final List<String> optionList = new ArrayList<String>();
        final JavaCompiler.CompilationTask task = this.compiler.getTask(
                null,
                this.fileManager,
                diagnostics,
                optionList,
                null,
                this.fileManager.getJavaFileObjectsFromFiles(Arrays.asList(generatedFile)));
        if (!task.call()) {
            fail("Compilation Error: " + diagnostics.getDiagnostics());
        }
        try {
            Class<?> generatedClass;
            final URLClassLoader classLoader = URLClassLoader.newInstance(
                    new URL[] {new File(OUTPUT_PATH).toURI().toURL()});
            generatedClass = Class.forName(className.canonicalName(), true, classLoader);
            return generatedClass;
        } catch (MalformedURLException | ClassNotFoundException e) {
            fail(e.getMessage(), e);
        }
        return null;
    }
}
