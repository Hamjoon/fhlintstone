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
package org.fhlintstone.generator.structuredefinition.code;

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
import com.palantir.javapoet.TypeName;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.MalformedURLException;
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
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import org.fhlintstone.fhir.ClassAnnotation;
import org.fhlintstone.generator.GeneratorException;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Configuration;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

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
    public void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.compiler = ToolProvider.getSystemJavaCompiler();
        this.fileManager = this.compiler.getStandardFileManager(null, null, null);
        when(this.frameworkTypeLocator.getConfigurationType()).thenReturn(ClassName.get(Configuration.class));
        when(this.frameworkTypeLocator.getGenericType()).thenReturn(ClassName.get(Type.class));
        when(this.accessorProvider.provideFrameworkTypeLocator()).thenReturn(this.frameworkTypeLocator);
        this.emitter = new CodeEmitter(this.accessorProvider);
    }

    @AfterEach
    public void tearDown() throws IOException {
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
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ClassGeneration_Baseline");
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertThat(generatedClass.getCanonicalName()).isEqualTo(className.canonicalName());
        assertThat(generatedClass.getSuperclass().getCanonicalName()).isEqualTo("org.hl7.fhir.r4.model.Extension");
        assertThat(Modifier.isAbstract(generatedClass.getModifiers())).isFalse();
    }

    @Test
    void test_ClassGeneration_Abstract() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ClassGeneration_Abstract");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(true);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertThat(generatedClass.getCanonicalName()).isEqualTo(className.canonicalName());
        assertThat(generatedClass.getSuperclass().getCanonicalName()).isEqualTo("org.hl7.fhir.r4.model.Extension");
        assertThat(Modifier.isAbstract(generatedClass.getModifiers())).isTrue();
    }

    @Test
    void test_ClassGeneration_ConcreteWithDescription() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ClassGeneration_WithDescription");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.of("The Description Of The StructureDefinition"));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        compileSourceFile(className);
        // only check for successful compilation because the description only influences
        // the comments
    }

    @Test
    void test_ClassGeneration_WithAnnotationResource() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "ClassGeneration_WithAnnotationResource");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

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
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClassGeneration_WithAnnotationDatatype");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        final var annotation = generatedClass.getAnnotation(DatatypeDef.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.name()).isEqualTo("TheStructureDefinition");
        // TODO #4 determine whether and how to set isSpecialization and profileOf
    }

    @Test
    void test_ClassGeneration_WithAnnotationBlock() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClassGeneration_WithAnnotationBlock");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "BackboneElement"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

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
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeNonRepeatingPrimitive");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute1 = mock(IClassAttribute.class);
        when(inputAttribute1.getName()).thenReturn("name1");
        when(inputAttribute1.getElementId()).thenReturn("Name1");
        when(inputAttribute1.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute1.getAttributeType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute1.getPrimitiveType()).thenReturn(Optional.of(TypeName.BOOLEAN));
        when(inputAttribute1.getModelTypes()).thenReturn(ImmutableList.of(ClassName.get(BooleanType.class)));
        when(inputAttribute1.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute1.isMultiple()).thenReturn(false);

        final var inputAttribute2 = mock(IClassAttribute.class);
        when(inputAttribute2.getName()).thenReturn("name2");
        when(inputAttribute2.getElementId()).thenReturn("Name2");
        when(inputAttribute2.getDescription()).thenReturn(Optional.of("description 2"));
        when(inputAttribute2.getAttributeType()).thenReturn(ClassName.get(StringType.class));
        when(inputAttribute2.getPrimitiveType()).thenReturn(Optional.of(ClassName.get(String.class)));
        when(inputAttribute2.getModelTypes()).thenReturn(ImmutableList.of(ClassName.get(StringType.class)));
        when(inputAttribute2.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute2.isMultiple()).thenReturn(false);

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute1, inputAttribute2));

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
        final IClassData classData = mock(IClassData.class);
        final ClassName className =
                ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeNonRepeatingPrimitive_WithAnnotations");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAnnotation = mock(IClassAttributeAnnotation.class);
        when(inputAnnotation.getAnnotation()).thenReturn(ClassName.get(Child.class));
        when(inputAnnotation.getParameters()).thenReturn(ImmutableMap.of("name", "foobar", "max", 42));

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute.getPrimitiveType()).thenReturn(Optional.of(TypeName.BOOLEAN));
        when(inputAttribute.getModelTypes()).thenReturn(ImmutableList.of(ClassName.get(BooleanType.class)));
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of(inputAnnotation));
        when(inputAttribute.isMultiple()).thenReturn(false);

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));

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
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeNonRepeatingElement");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute1 = mock(IClassAttribute.class);
        when(inputAttribute1.getName()).thenReturn("name1");
        when(inputAttribute1.getElementId()).thenReturn("Name1");
        when(inputAttribute1.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute1.getAttributeType()).thenReturn(ClassName.get(Address.class));
        when(inputAttribute1.getModelTypes()).thenReturn(ImmutableList.of(ClassName.get(Address.class)));
        when(inputAttribute1.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute1.isMultiple()).thenReturn(false);

        final var inputAttribute2 = mock(IClassAttribute.class);
        when(inputAttribute2.getName()).thenReturn("name2");
        when(inputAttribute2.getElementId()).thenReturn("Name2");
        when(inputAttribute2.getDescription()).thenReturn(Optional.of("description 2"));
        when(inputAttribute2.getAttributeType()).thenReturn(ClassName.get(CodeableConcept.class));
        when(inputAttribute2.getModelTypes()).thenReturn(ImmutableList.of(ClassName.get(CodeableConcept.class)));
        when(inputAttribute2.getAnnotations()).thenReturn(ImmutableList.of());
        when(inputAttribute2.isMultiple()).thenReturn(false);

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute1, inputAttribute2));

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
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeRepeatingPrimitive");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(StringType.class));
        when(inputAttribute.getPrimitiveType()).thenReturn(Optional.of(ClassName.get(String.class)));
        when(inputAttribute.getModelTypes()).thenReturn(ImmutableList.of(ClassName.get(StringType.class)));
        when(inputAttribute.isMultiple()).thenReturn(true);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));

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
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_SingleTypeRepeatingElement");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getElementId()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(Address.class));
        when(inputAttribute.getModelTypes()).thenReturn(ImmutableList.of(ClassName.get(Address.class)));
        when(inputAttribute.isMultiple()).thenReturn(true);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));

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
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_MultiTypeNonRepeating");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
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
        when(inputAttribute.getElementId()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(Type.class));
        when(inputAttribute.getModelTypes())
                .thenReturn(ImmutableList.of(ClassName.get(StringType.class), ClassName.get(IntegerType.class)));
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of(inputAnnotation));
        when(inputAttribute.isMultiple()).thenReturn(false);

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));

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
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "AttributeGeneration_MultiTypeRepeating");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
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
        when(inputAttribute.getElementId()).thenReturn("Name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(ClassName.get(Type.class));
        when(inputAttribute.getModelTypes())
                .thenReturn(ImmutableList.of(ClassName.get(StringType.class), ClassName.get(IntegerType.class)));
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of(inputAnnotation));
        when(inputAttribute.isMultiple()).thenReturn(true);

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));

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
    // == attribute-independent methods
    // ==
    // ======================================================================================================

    @Test
    void test_MethodGeneration_IsEmptyOverridden() throws GeneratorException, SecurityException, NoSuchMethodException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "MethodGeneration_IsEmptyOverridden");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute1 = mock(IClassAttribute.class);
        when(inputAttribute1.getName()).thenReturn("name1");
        when(inputAttribute1.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute1.getAttributeType()).thenReturn(ClassName.get(BooleanType.class));
        when(inputAttribute1.getPrimitiveType()).thenReturn(Optional.of(TypeName.BOOLEAN));
        when(inputAttribute1.getModelTypes()).thenReturn(ImmutableList.of(ClassName.get(BooleanType.class)));
        when(inputAttribute1.getAnnotations()).thenReturn(ImmutableList.of());

        final var inputAttribute2 = mock(IClassAttribute.class);
        when(inputAttribute2.getName()).thenReturn("name2");
        when(inputAttribute2.getDescription()).thenReturn(Optional.of("description 2"));
        when(inputAttribute2.getAttributeType()).thenReturn(ClassName.get(StringType.class));
        when(inputAttribute2.getPrimitiveType()).thenReturn(Optional.of(ClassName.get(String.class)));
        when(inputAttribute2.getModelTypes()).thenReturn(ImmutableList.of(ClassName.get(StringType.class)));
        when(inputAttribute2.getAnnotations()).thenReturn(ImmutableList.of());

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute1, inputAttribute2));

        this.emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        final var declaringClass = generatedClass.getMethod("isEmpty").getDeclaringClass();
        assertThat(declaringClass).isEqualTo(generatedClass);
        // can't really check the implementation here, at least not without parsing the source code
    }

    // ======================================================================================================
    // ==
    // == auxiliary stuff
    // ==
    // ======================================================================================================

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
