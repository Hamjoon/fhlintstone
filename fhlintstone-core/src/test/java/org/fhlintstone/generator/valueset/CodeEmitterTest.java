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
package org.fhlintstone.generator.valueset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import java.io.File;
import java.io.IOException;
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
import org.fhlintstone.generator.GeneratorException;
import org.hl7.fhir.r4.model.Coding;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CodeEmitterTest {

    private static final String PACKAGE_NAME = "unit.test.valueset";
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
    void test_Generate_WithDescriptions() throws GeneratorException, IOException {

        final var enumConstant1 = mock(EnumConstant.class);
        when(enumConstant1.getConstantName()).thenReturn("ONE");
        when(enumConstant1.getCode()).thenReturn("1");
        when(enumConstant1.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant1.getDisplay()).thenReturn(Optional.of("The Number One"));

        final var enumConstant2 = mock(EnumConstant.class);
        when(enumConstant2.getConstantName()).thenReturn("TWO");
        when(enumConstant2.getCode()).thenReturn("2");
        when(enumConstant2.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant2.getDisplay()).thenReturn(Optional.of("The Number Two"));

        final var enumConstant3 = mock(EnumConstant.class);
        when(enumConstant3.getConstantName()).thenReturn("THREE");
        when(enumConstant3.getCode()).thenReturn("3");
        when(enumConstant3.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant3.getDisplay()).thenReturn(Optional.of("The Number Three"));

        final var enumData = mock(EnumData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestEnum_WithDescriptions");
        when(enumData.getClassName()).thenReturn(className);
        when(enumData.getValueSetName()).thenReturn("TheValueSet");
        when(enumData.getValueSetURL()).thenReturn("http://the.value.set");
        when(enumData.getDescription()).thenReturn(Optional.of("The Description"));
        when(enumData.getCodingType()).thenReturn(ClassName.get(Coding.class));
        when(enumData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(enumData.getEnumConstants()).thenReturn(ImmutableList.of(enumConstant1, enumConstant2, enumConstant3));

        final var emitter = new CodeEmitter();
        emitter.generate(enumData);

        final var generatedClass = compileSourceFile(className);
        assertTrue(generatedClass.isEnum());
        try {
            generatedClass.getDeclaredField("ONE");
            generatedClass.getDeclaredField("TWO");
            generatedClass.getDeclaredField("THREE");
        } catch (NoSuchFieldException | SecurityException e) {
            fail(e.getMessage(), e);
        }
        try {
            assertEquals(
                    className.canonicalName(),
                    generatedClass
                            .getMethod("fromCode", String.class)
                            .getReturnType()
                            .getCanonicalName());
            assertEquals(
                    String.class.getCanonicalName(),
                    generatedClass.getMethod("toCode").getReturnType().getCanonicalName());
            assertEquals(
                    className.canonicalName(),
                    generatedClass
                            .getMethod("fromCoding", Coding.class)
                            .getReturnType()
                            .getCanonicalName());
            assertEquals(
                    Coding.class.getCanonicalName(),
                    generatedClass.getMethod("toCoding").getReturnType().getCanonicalName());
            assertEquals(
                    String.class.getCanonicalName(),
                    generatedClass.getMethod("getSystem").getReturnType().getCanonicalName());
            assertEquals(
                    String.class.getCanonicalName(),
                    generatedClass.getMethod("getDisplay").getReturnType().getCanonicalName());
        } catch (NoSuchMethodException | SecurityException e) {
            fail(e.getMessage(), e);
        }
    }

    @Test
    void test_Generate_WithoutDescriptions() throws GeneratorException, IOException {

        final var enumConstant1 = mock(EnumConstant.class);
        when(enumConstant1.getConstantName()).thenReturn("ONE");
        when(enumConstant1.getCode()).thenReturn("1");
        when(enumConstant1.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant1.getDisplay()).thenReturn(Optional.empty());

        final var enumConstant2 = mock(EnumConstant.class);
        when(enumConstant2.getConstantName()).thenReturn("TWO");
        when(enumConstant2.getCode()).thenReturn("2");
        when(enumConstant2.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant2.getDisplay()).thenReturn(Optional.empty());

        final var enumConstant3 = mock(EnumConstant.class);
        when(enumConstant3.getConstantName()).thenReturn("THREE");
        when(enumConstant3.getCode()).thenReturn("3");
        when(enumConstant3.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant3.getDisplay()).thenReturn(Optional.empty());

        final var enumData = mock(EnumData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestEnum_WithoutDescriptions");
        when(enumData.getClassName()).thenReturn(className);
        when(enumData.getValueSetName()).thenReturn("TheValueSet");
        when(enumData.getValueSetURL()).thenReturn("http://the.value.set");
        when(enumData.getDescription()).thenReturn(Optional.empty());
        when(enumData.getCodingType()).thenReturn(ClassName.get(Coding.class));
        when(enumData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(enumData.getEnumConstants()).thenReturn(ImmutableList.of(enumConstant1, enumConstant2, enumConstant3));

        final var emitter = new CodeEmitter();
        emitter.generate(enumData);

        final var generatedClass = compileSourceFile(className);
        assertTrue(generatedClass.isEnum());
        try {
            generatedClass.getDeclaredField("ONE");
            generatedClass.getDeclaredField("TWO");
            generatedClass.getDeclaredField("THREE");
        } catch (NoSuchFieldException | SecurityException e) {
            fail(e.getMessage(), e);
        }
        try {
            assertEquals(
                    className.canonicalName(),
                    generatedClass
                            .getMethod("fromCode", String.class)
                            .getReturnType()
                            .getCanonicalName());
            assertEquals(
                    String.class.getCanonicalName(),
                    generatedClass.getMethod("toCode").getReturnType().getCanonicalName());
            assertEquals(
                    className.canonicalName(),
                    generatedClass
                            .getMethod("fromCoding", Coding.class)
                            .getReturnType()
                            .getCanonicalName());
            assertEquals(
                    Coding.class.getCanonicalName(),
                    generatedClass.getMethod("toCoding").getReturnType().getCanonicalName());
            assertEquals(
                    String.class.getCanonicalName(),
                    generatedClass.getMethod("getSystem").getReturnType().getCanonicalName());
            assertEquals(
                    String.class.getCanonicalName(),
                    generatedClass.getMethod("getDisplay").getReturnType().getCanonicalName());
        } catch (NoSuchMethodException | SecurityException e) {
            fail(e.getMessage(), e);
        }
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
        } catch (final MalformedURLException e) {
            fail(e.getMessage(), e);
        } catch (final ClassNotFoundException e) {
            fail(e.getMessage(), e);
        }
        return null;
    }
}
