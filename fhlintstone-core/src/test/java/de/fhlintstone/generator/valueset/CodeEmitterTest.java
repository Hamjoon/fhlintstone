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
package de.fhlintstone.generator.valueset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.GeneratorException;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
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
import org.hl7.fhir.r4.model.Coding;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class CodeEmitterTest {

    private static final String PACKAGE_NAME = "unit.test.valueset";
    private static final String OUTPUT_PATH = "target/generator-test";
    private JavaCompiler compiler;
    private StandardJavaFileManager fileManager;

    @BeforeEach
    void setup() {
        this.compiler = ToolProvider.getSystemJavaCompiler();
        this.fileManager = this.compiler.getStandardFileManager(null, null, null);
    }

    @AfterEach
    void tearDown() throws IOException {
        this.fileManager.close();
    }

    @Test
    void test_Generate_WithDescriptions() throws GeneratorException {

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
        assertThat(generatedClass.isEnum()).isTrue();
        try {
            generatedClass.getDeclaredField("ONE");
            generatedClass.getDeclaredField("TWO");
            generatedClass.getDeclaredField("THREE");
        } catch (NoSuchFieldException | SecurityException e) {
            fail(e.getMessage(), e);
        }
        try {
            assertThat(generatedClass
                            .getMethod("fromCode", String.class)
                            .getReturnType()
                            .getCanonicalName())
                    .isEqualTo(className.canonicalName());
            assertThat(generatedClass.getMethod("toCode").getReturnType().getCanonicalName())
                    .isEqualTo(String.class.getCanonicalName());
            assertThat(generatedClass
                            .getMethod("fromCoding", Coding.class)
                            .getReturnType()
                            .getCanonicalName())
                    .isEqualTo(className.canonicalName());
            assertThat(generatedClass.getMethod("toCoding").getReturnType().getCanonicalName())
                    .isEqualTo(Coding.class.getCanonicalName());
            assertThat(generatedClass.getMethod("getSystem").getReturnType().getCanonicalName())
                    .isEqualTo(String.class.getCanonicalName());
            assertThat(generatedClass.getMethod("getDisplay").getReturnType().getCanonicalName())
                    .isEqualTo(String.class.getCanonicalName());
        } catch (NoSuchMethodException | SecurityException e) {
            fail(e.getMessage(), e);
        }
    }

    @Test
    void test_Generate_WithoutDescriptions() throws GeneratorException {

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
        assertThat(generatedClass.isEnum()).isTrue();
        try {
            generatedClass.getDeclaredField("ONE");
            generatedClass.getDeclaredField("TWO");
            generatedClass.getDeclaredField("THREE");
        } catch (NoSuchFieldException | SecurityException e) {
            fail(e.getMessage(), e);
        }
        try {
            assertThat(generatedClass
                            .getMethod("fromCode", String.class)
                            .getReturnType()
                            .getCanonicalName())
                    .isEqualTo(className.canonicalName());
            assertThat(generatedClass.getMethod("toCode").getReturnType().getCanonicalName())
                    .isEqualTo(String.class.getCanonicalName());
            assertThat(generatedClass
                            .getMethod("fromCoding", Coding.class)
                            .getReturnType()
                            .getCanonicalName())
                    .isEqualTo(className.canonicalName());
            assertThat(generatedClass.getMethod("toCoding").getReturnType().getCanonicalName())
                    .isEqualTo(Coding.class.getCanonicalName());
            assertThat(generatedClass.getMethod("getSystem").getReturnType().getCanonicalName())
                    .isEqualTo(String.class.getCanonicalName());
            assertThat(generatedClass.getMethod("getDisplay").getReturnType().getCanonicalName())
                    .isEqualTo(String.class.getCanonicalName());
        } catch (NoSuchMethodException | SecurityException e) {
            fail(e.getMessage(), e);
        }
    }

    @Test
    void test_Generate_ToCoding_WithVersion() throws GeneratorException {

        final var enumConstant1 = mock(EnumConstant.class);
        when(enumConstant1.getConstantName()).thenReturn("ONE");
        when(enumConstant1.getCode()).thenReturn("1");
        when(enumConstant1.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant1.getDisplay()).thenReturn(Optional.of("The Number One"));
        when(enumConstant1.getVersion()).thenReturn(Optional.of("1.0.0"));

        final var enumConstant2 = mock(EnumConstant.class);
        when(enumConstant2.getConstantName()).thenReturn("TWO");
        when(enumConstant2.getCode()).thenReturn("2");
        when(enumConstant2.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant2.getDisplay()).thenReturn(Optional.of("The Number Two"));
        when(enumConstant2.getVersion()).thenReturn(Optional.of("2.0.0"));

        final var enumData = mock(EnumData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestEnum_ToCoding_WithVersion");
        when(enumData.getClassName()).thenReturn(className);
        when(enumData.getValueSetName()).thenReturn("TheValueSet");
        when(enumData.getValueSetURL()).thenReturn("http://the.value.set");
        when(enumData.getDescription()).thenReturn(Optional.empty());
        when(enumData.getCodingType()).thenReturn(ClassName.get(Coding.class));
        when(enumData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(enumData.getEnumConstants()).thenReturn(ImmutableList.of(enumConstant1, enumConstant2));

        final var emitter = new CodeEmitter();
        emitter.generate(enumData);

        final var generatedClass = compileSourceFile(className);
        try {
            final var toCodingMethod = generatedClass.getMethod("toCoding");
            final var codingOne = (Coding) toCodingMethod.invoke(findEnumConstant(generatedClass, "ONE"));
            assertThat(codingOne.getVersion()).isEqualTo("1.0.0");
            final var codingTwo = (Coding) toCodingMethod.invoke(findEnumConstant(generatedClass, "TWO"));
            assertThat(codingTwo.getVersion()).isEqualTo("2.0.0");
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            fail(e.getMessage(), e);
        }
    }

    @Test
    void test_Generate_ToCoding_WithoutVersion() throws GeneratorException {

        final var enumConstant1 = mock(EnumConstant.class);
        when(enumConstant1.getConstantName()).thenReturn("ONE");
        when(enumConstant1.getCode()).thenReturn("1");
        when(enumConstant1.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant1.getDisplay()).thenReturn(Optional.of("The Number One"));
        when(enumConstant1.getVersion()).thenReturn(Optional.empty());

        final var enumConstant2 = mock(EnumConstant.class);
        when(enumConstant2.getConstantName()).thenReturn("TWO");
        when(enumConstant2.getCode()).thenReturn("2");
        when(enumConstant2.getSystem()).thenReturn("http://all.the.numbers");
        when(enumConstant2.getDisplay()).thenReturn(Optional.of("The Number Two"));
        when(enumConstant2.getVersion()).thenReturn(Optional.empty());

        final var enumData = mock(EnumData.class);
        final ClassName className = ClassName.get(PACKAGE_NAME, "TestEnum_ToCoding_WithoutVersion");
        when(enumData.getClassName()).thenReturn(className);
        when(enumData.getValueSetName()).thenReturn("TheValueSet");
        when(enumData.getValueSetURL()).thenReturn("http://the.value.set");
        when(enumData.getDescription()).thenReturn(Optional.empty());
        when(enumData.getCodingType()).thenReturn(ClassName.get(Coding.class));
        when(enumData.getOutputPath()).thenReturn(OUTPUT_PATH);
        when(enumData.getEnumConstants()).thenReturn(ImmutableList.of(enumConstant1, enumConstant2));

        final var emitter = new CodeEmitter();
        emitter.generate(enumData);

        final var generatedClass = compileSourceFile(className);
        try {
            final var toCodingMethod = generatedClass.getMethod("toCoding");
            final var codingOne = (Coding) toCodingMethod.invoke(findEnumConstant(generatedClass, "ONE"));
            assertThat(codingOne.hasVersion()).isFalse();
            final var codingTwo = (Coding) toCodingMethod.invoke(findEnumConstant(generatedClass, "TWO"));
            assertThat(codingTwo.hasVersion()).isFalse();
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            fail(e.getMessage(), e);
        }
    }

    private Class<?> compileSourceFile(ClassName className) {
        final var generatedFile =
                new File(OUTPUT_PATH + "/" + className.canonicalName().replaceAll("\\.", "/") + ".java");
        assertThat(generatedFile.canRead()).isTrue();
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
        } catch (final MalformedURLException | ClassNotFoundException e) {
            fail(e.getMessage(), e);
        }
        return null;
    }

    private Object findEnumConstant(Class<?> generatedClass, String constantName) {
        for (final var constant : generatedClass.getEnumConstants()) {
            if (constant.toString().equals(constantName)) {
                return constant;
            }
        }
        fail("Enum constant " + constantName + " not found in " + generatedClass);
        return null;
    }
}
