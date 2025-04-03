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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import org.fhlintstone.fhir.ClassAnnotation;
import org.fhlintstone.generator.GeneratorException;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CodeEmitterTest {

    private static final String PACKAGE_NAME = "unit.test.structuredefinition";
    private static final String OUTPUT_PATH = "target/generator-test";
    private JavaCompiler compiler;
    private StandardJavaFileManager fileManager;

    @BeforeEach
    public void setup() {
        this.compiler = ToolProvider.getSystemJavaCompiler();
        this.fileManager = this.compiler.getStandardFileManager(null, null, null);
    }

    @AfterEach
    public void tearDown() throws IOException {
        this.fileManager.close();
    }

    @Test
    void test_Generate_Baseline() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_Baseline");
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertEquals(className.canonicalName(), generatedClass.getCanonicalName());
        assertEquals(
                "org.hl7.fhir.r4.model.Extension",
                generatedClass.getSuperclass().getCanonicalName());
        assertFalse(Modifier.isAbstract(generatedClass.getModifiers()));
    }

    @Test
    void test_Generate_Abstract() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_Abstract");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(true);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        assertEquals(className.canonicalName(), generatedClass.getCanonicalName());
        assertEquals(
                "org.hl7.fhir.r4.model.Extension",
                generatedClass.getSuperclass().getCanonicalName());
        assertTrue(Modifier.isAbstract(generatedClass.getModifiers()));
    }

    @Test
    void test_Generate_ConcreteWithDescription() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_WithDescription");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.of("The Description Of The StructureDefinition"));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        compileSourceFile(className);
        // only check for successful compilation because the description only influences
        // the comments
    }

    @Test
    void test_Generate_WithAnnotationResource() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_WithAnnotationResource");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        final var annotation = generatedClass.getAnnotation(ResourceDef.class);
        assertNotNull(annotation);
        assertEquals("", annotation.name());
        assertEquals("", annotation.id());
        assertEquals("http://the.structure.definition", annotation.profile());
    }

    @Test
    void test_Generate_WithAnnotationDatatype() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_WithAnnotationDatatype");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        final var annotation = generatedClass.getAnnotation(DatatypeDef.class);
        assertNotNull(annotation);
        assertEquals("TheStructureDefinition", annotation.name());
        // TODO #4 determine whether and how to set isSpecialization and profileOf
    }

    @Test
    void test_Generate_WithAnnotationBlock() throws GeneratorException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_WithAnnotationBlock");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(classData.getAttributes()).thenReturn(ImmutableList.of());

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        final var annotation = generatedClass.getAnnotation(Block.class);
        assertNotNull(annotation);
    }

    @Test
    void test_Generate_WithSimpleAttributes() throws GeneratorException, NoSuchFieldException, SecurityException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_WithSimpleAttributes");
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
        when(inputAttribute1.getAttributeType()).thenReturn(TypeName.BOOLEAN);
        when(inputAttribute1.getAnnotations()).thenReturn(ImmutableList.of());

        final var inputAttribute2 = mock(IClassAttribute.class);
        when(inputAttribute2.getName()).thenReturn("name2");
        when(inputAttribute1.getDescription()).thenReturn(Optional.of("description 2"));
        when(inputAttribute2.getAttributeType()).thenReturn(ClassName.get(StringType.class));
        when(inputAttribute2.getAnnotations()).thenReturn(ImmutableList.of());

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute1, inputAttribute2));

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        final var outputAttribute1 = generatedClass.getDeclaredField("name1");
        assertEquals(Boolean.TYPE, outputAttribute1.getType());

        final var outputAttribute2 = generatedClass.getDeclaredField("name2");
        assertEquals(StringType.class, outputAttribute2.getType());
    }

    @Test
    void test_Generate_WithAnnotatedAttributes() throws GeneratorException, NoSuchFieldException, SecurityException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_WithAnnotatedAttributes");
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
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(TypeName.BOOLEAN);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of(inputAnnotation));

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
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
    void test_Generate_WithMultiTypedAttribute() throws GeneratorException, NoSuchFieldException, SecurityException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_WithMultipleAttributes");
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
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(TypeName.BOOLEAN);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of(inputAnnotation));

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        final var outputAttribute = generatedClass.getDeclaredField("name1");
        assertThat(outputAttribute.getAnnotations()).singleElement().satisfies(annotation -> {
            assertThat(annotation.annotationType()).isEqualTo(Child.class);
        });
        final var childAnnotation = outputAttribute.getAnnotation(Child.class);
        assertThat(childAnnotation).isNotNull();
        assertThat(childAnnotation.name()).isEqualTo("foobar");
        assertThat(childAnnotation.type()).containsOnly(StringType.class, IntegerType.class);
    }

    @Test
    void test_Generate_IsEmptyOverridden()
            throws GeneratorException, NoSuchFieldException, SecurityException, NoSuchMethodException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_ForIsEmptyOverride");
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
        when(inputAttribute1.getAnnotations()).thenReturn(ImmutableList.of());

        final var inputAttribute2 = mock(IClassAttribute.class);
        when(inputAttribute2.getName()).thenReturn("name2");
        when(inputAttribute1.getDescription()).thenReturn(Optional.of("description 2"));
        when(inputAttribute2.getAttributeType()).thenReturn(ClassName.get(StringType.class));
        when(inputAttribute2.getAnnotations()).thenReturn(ImmutableList.of());

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute1, inputAttribute2));

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);
        final var declaringClass = generatedClass.getMethod("isEmpty").getDeclaringClass();
        assertThat(declaringClass).isEqualTo(generatedClass);
        // can't really check the implementation here, at least not without parsing the source code
    }

    @Test
    void test_Generate_WithMultipleAttribute() throws GeneratorException, NoSuchFieldException, SecurityException {
        final IClassData classData = mock(IClassData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestClass_WithMultipleAttribute");
        when(classData.getClassName()).thenReturn(className);
        when(classData.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Extension"));
        when(classData.isAbstractClasss()).thenReturn(false);
        when(classData.getStructureDefinitionName()).thenReturn("TheStructureDefinition");
        when(classData.getStructureDefinitionURL()).thenReturn("http://the.structure.definition");
        when(classData.getDescription()).thenReturn(Optional.empty());
        when(classData.getOutputPath()).thenReturn(OUTPUT_PATH);

        final var inputAttribute = mock(IClassAttribute.class);
        when(inputAttribute.getName()).thenReturn("name1");
        when(inputAttribute.getDescription()).thenReturn(Optional.of("description 1"));
        when(inputAttribute.getAttributeType()).thenReturn(TypeName.BOOLEAN);
        when(inputAttribute.isMultiple()).thenReturn(true);
        when(inputAttribute.getAnnotations()).thenReturn(ImmutableList.of());

        when(classData.getAttributes()).thenReturn(ImmutableList.of(inputAttribute));

        final var emitter = new CodeEmitter();
        emitter.generate(classData);
        final var generatedClass = compileSourceFile(className);

        final var outputAttribute = generatedClass.getDeclaredField("name1");
        assertEquals(List.class, outputAttribute.getType());
    }

    private Class<?> compileSourceFile(ClassName className) {
        final var generatedFile =
                new File(OUTPUT_PATH + "/" + className.canonicalName().replaceAll("\\.", "/") + ".java");
        assertTrue(generatedFile.canRead());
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
