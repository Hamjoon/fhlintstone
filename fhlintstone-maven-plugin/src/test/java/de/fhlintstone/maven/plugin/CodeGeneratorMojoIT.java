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
package de.fhlintstone.maven.plugin;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.apache.maven.plugin.testing.AbstractMojoTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("IntegrationTest")
class CodeGeneratorMojoIT extends AbstractMojoTestCase {

    private JavaCompiler compiler;
    private StandardJavaFileManager fileManager;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();
        this.compiler = ToolProvider.getSystemJavaCompiler();
        this.fileManager = this.compiler.getStandardFileManager(null, null, null);
    }

    @Override
    @AfterEach
    protected void tearDown() throws Exception {
        this.fileManager.close();
        super.tearDown();
    }

    @ParameterizedTest
    @CsvSource({
        "ValueSets01,           R4",
        "ValueSets02,           R4",
        "ValueSets03,           R4",
        "StructureDefinition01, R4",
        "StructureDefinition02, R4",
        "StructureDefinition03, R4",
        "StructureDefinition04, R4",
        "StructureDefinition05, R4",
        "StructureDefinition06, R4",
        "StructureDefinition07, R4",
        "StructureDefinition08, R4",
        "StructureDefinition09, R4",
        "StructureDefinition09, R4",
        "StructureDefinition09, R4",
        "StructureDefinition10, R4",
        "StructureDefinition10, R4",
        "StructureDefinition10, R4",
        "StructureDefinition11, R4",
    })
    void test_ConvertConfiguration_FhirVersion(String folderName, String expectedFhirVersion) throws Exception {
        final File pom = new File("src/test/resources/" + folderName + "/pom.xml");
        assertThat(pom).isNotNull().exists();
        final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
        assertThat(generatorMojo).isNotNull();
        final var config = generatorMojo.convertToCoreConfiguration();
        assertThat(config.getFhirVersion()).hasToString(expectedFhirVersion);
    }

    @ParameterizedTest
    @CsvSource({
        "ValueSets01,           target/src-gen/ValueSets01          ",
        "ValueSets02,           target/src-gen/ValueSets02          ",
        "ValueSets03,           target/src-gen/ValueSets03          ",
        "StructureDefinition01, target/src-gen/StructureDefinition01",
        "StructureDefinition02, target/src-gen/StructureDefinition02",
        "StructureDefinition03, target/src-gen/StructureDefinition03",
        "StructureDefinition04, target/src-gen/StructureDefinition04",
        "StructureDefinition05, target/src-gen/StructureDefinition05",
        "StructureDefinition06, target/src-gen/StructureDefinition06",
        "StructureDefinition07, target/src-gen/StructureDefinition07",
        "StructureDefinition08, target/src-gen/StructureDefinition08",
        "StructureDefinition09, target/src-gen/StructureDefinition09",
        "StructureDefinition09, target/src-gen/StructureDefinition09",
        "StructureDefinition09, target/src-gen/StructureDefinition09",
        "StructureDefinition10, target/src-gen/StructureDefinition10",
        "StructureDefinition10, target/src-gen/StructureDefinition10",
        "StructureDefinition10, target/src-gen/StructureDefinition10",
        "StructureDefinition11, target/src-gen/StructureDefinition11",
    })
    void test_ConvertConfiguration_OutputPath(String folderName, String expectedOutputPath) throws Exception {
        final File pom = new File("src/test/resources/" + folderName + "/pom.xml");
        assertThat(pom).isNotNull().exists();
        final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
        assertThat(generatorMojo).isNotNull();
        final var config = generatorMojo.convertToCoreConfiguration();
        assertThat(config.getOutputPath()).isEqualTo(expectedOutputPath);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "ValueSets01,           foo.bar",
                "ValueSets02,           foo.bar",
                "ValueSets03,           (none)",
                "StructureDefinition01, foo.bar",
                "StructureDefinition02, foo.bar",
                "StructureDefinition03, foo.bar",
                "StructureDefinition04, foo.bar",
                "StructureDefinition05, foo.bar",
                "StructureDefinition06, foo.bar",
                "StructureDefinition07, foo.bar",
                "StructureDefinition08, foo.bar",
                "StructureDefinition09, foo.bar",
                "StructureDefinition09, foo.bar",
                "StructureDefinition09, foo.bar",
                "StructureDefinition10, foo.bar",
                "StructureDefinition10, foo.bar",
                "StructureDefinition10, foo.bar",
                "StructureDefinition11, foo.bar",
            },
            nullValues = {"(none)"})
    void test_ConvertConfiguration_DefaultNamespace(String folderName, String expectedDefaultNamespace)
            throws Exception {
        final File pom = new File("src/test/resources/" + folderName + "/pom.xml");
        assertThat(pom).isNotNull().exists();
        final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
        assertThat(generatorMojo).isNotNull();
        final var config = generatorMojo.convertToCoreConfiguration();
        if (expectedDefaultNamespace == null) {
            assertThat(config.getDefaultNamespace()).isEmpty();
        } else {
            assertThat(config.getDefaultNamespace()).contains(expectedDefaultNamespace);
        }
    }

    @ParameterizedTest
    @CsvSource({
        "ValueSets01,           2, hl7.fhir.r4.core-4.0.1.tgz",
        "ValueSets01,           2, test-data-pkg0003.tgz",
        "ValueSets02,           2, hl7.fhir.r4.core-4.0.1.tgz",
        "ValueSets02,           2, test-data-pkg0003.tgz",
        "ValueSets03,           2, hl7.fhir.r4.core-4.0.1.tgz",
        "ValueSets03,           2, test-data-pkg0003.tgz",
        "StructureDefinition01, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition01, 2, test-data-pkg0008.tgz",
        "StructureDefinition02, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition02, 2, test-data-pkg0008.tgz",
        "StructureDefinition03, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition03, 2, test-data-pkg0008.tgz",
        "StructureDefinition04, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition04, 2, test-data-pkg0009.tgz",
        "StructureDefinition05, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition05, 2, test-data-pkg0009.tgz",
        "StructureDefinition06, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition06, 2, test-data-pkg0009.tgz",
        "StructureDefinition07, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition07, 2, test-data-pkg0010.tgz",
        "StructureDefinition08, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition08, 2, test-data-pkg0010.tgz",
        "StructureDefinition09, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition09, 2, test-data-pkg0011.tgz",
        "StructureDefinition10, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition10, 2, test-data-pkg0011.tgz",
        "StructureDefinition11, 2, hl7.fhir.r4.core-4.0.1.tgz",
        "StructureDefinition11, 2, test-data-pkg0020.tgz",
    })
    void test_ConvertConfiguration_PackageSources(String folderName, int expectedNumber, String expectedName)
            throws Exception {
        final File pom = new File("src/test/resources/" + folderName + "/pom.xml");
        assertThat(pom).isNotNull().exists();
        final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
        assertThat(generatorMojo).isNotNull();
        final var config = generatorMojo.convertToCoreConfiguration();
        assertThat(config.getPackageSources()).size().isEqualTo(expectedNumber);
        assertThat(config.getPackageSources()).anySatisfy(psc -> {
            assertThat(psc.getSourceFile()).get().hasFieldOrPropertyWithValue("name", expectedName);
        });
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "ValueSets01,           1, http://fhlintstone.de/test/pkg0003/letters, (none),  LettersInDefaultNamespace",
                "ValueSets02,           1, http://fhlintstone.de/test/pkg0003/letters, boo.far, LettersInDifferentNamespace",
                "ValueSets03,           1, http://fhlintstone.de/test/pkg0003/letters, boo.far, LettersWithoutDefaultNamespace",
                "StructureDefinition01, 0, (none), (none), (none)",
                "StructureDefinition02, 0, (none), (none), (none)",
                "StructureDefinition03, 0, (none), (none), (none)",
                "StructureDefinition04, 0, (none), (none), (none)",
                "StructureDefinition05, 0, (none), (none), (none)",
                "StructureDefinition06, 0, (none), (none), (none)",
                "StructureDefinition07, 0, (none), (none), (none)",
                "StructureDefinition08, 0, (none), (none), (none)",
                "StructureDefinition09, 0, (none), (none), (none)",
                "StructureDefinition10, 0, (none), (none), (none)",
                "StructureDefinition11, 0, (none), (none), (none)",
            },
            nullValues = {"(none)"})
    void test_ConvertConfiguration_ValueSets(
            String folderName,
            int expectedNumber,
            String expectedValueSet,
            String expectedNamespace,
            String expectedName)
            throws Exception {
        final File pom = new File("src/test/resources/" + folderName + "/pom.xml");
        assertThat(pom).isNotNull().exists();
        final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
        assertThat(generatorMojo).isNotNull();
        final var config = generatorMojo.convertToCoreConfiguration();
        assertThat(config.getValueSetEnums()).size().isEqualTo(expectedNumber);
        if (expectedNumber > 0) {
            assertThat(config.getValueSetEnums()).anySatisfy(vse -> {
                assertThat(vse.getValueSet()).isEqualTo(URI.create(expectedValueSet));
                if (expectedNamespace == null) {
                    assertThat(vse.getTargetNamespace()).isEmpty();
                } else {
                    assertThat(vse.getTargetNamespace()).contains(expectedNamespace);
                }
                assertThat(vse.getEnumName()).isEqualTo(expectedName);
            });
        }
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "ValueSets01,           0, (none), (none), (none), (none), (none)",
                "ValueSets02,           0, (none), (none), (none), (none), (none)",
                "ValueSets03,           0, (none), (none), (none), (none), (none)",
                "StructureDefinition01, 2, http://fhlintstone.de/test/pkg0008/test-model,              (none),  TheFirstClass,                ABSTRACT, false",
                "StructureDefinition01, 2, http://fhlintstone.de/test/pkg0008/test-submodel,           (none),  TheSecondClass,               DEFAULT,  true",
                "StructureDefinition02, 2, http://fhlintstone.de/test/pkg0008/test-model,              boo.far, TheFirstClass,                DEFAULT,  false",
                "StructureDefinition02, 2, http://fhlintstone.de/test/pkg0008/test-submodel,           (none),  TheSecondClass,               DEFAULT,  false",
                "StructureDefinition03, 2, http://fhlintstone.de/test/pkg0008/test-model,              bar.baz, ThirdClass,                   BUILDER,  false",
                "StructureDefinition03, 2, http://fhlintstone.de/test/pkg0008/test-submodel,           (none),  TheSecondClass,               DEFAULT,  false",
                "StructureDefinition04, 1, http://fhlintstone.de/test/pkg0009/test-patient,            (none),  TheFirstClass,                ABSTRACT, true",
                "StructureDefinition05, 1, http://fhlintstone.de/test/pkg0009/test-patient,            boo.far, TheSecondClass,               DEFAULT,  false",
                "StructureDefinition06, 1, http://fhlintstone.de/test/pkg0009/test-patient,            bar.baz, ThirdClass,                   BUILDER,  false",
                "StructureDefinition07, 1, http://fhlintstone.de/test/pkg0010/test-patient,            (none),  TestPatient,                  DEFAULT,  false", // default not configured
                "StructureDefinition08, 1, http://fhlintstone.de/test/pkg0010/test-patient,            (none),  TestPatientWithBuilder,       BUILDER,  false",
                "StructureDefinition09, 3, http://fhlintstone.de/test/pkg0011/test-extension-single,   (none),  SingleExtension,              BUILDER,  false",
                "StructureDefinition09, 3, http://fhlintstone.de/test/pkg0011/test-extension-multiple, (none),  MultipleExtension,            BUILDER,  false",
                "StructureDefinition09, 3, http://fhlintstone.de/test/pkg0011/test-patient,            (none),  TestPatient,                  DEFAULT,  false",
                "StructureDefinition10, 3, http://fhlintstone.de/test/pkg0011/test-extension-single,   (none),  SingleExtension,              BUILDER,  false",
                "StructureDefinition10, 3, http://fhlintstone.de/test/pkg0011/test-extension-multiple, (none),  MultipleExtension,            BUILDER,  false",
                "StructureDefinition10, 3, http://fhlintstone.de/test/pkg0011/test-patient,            (none),  TestPatientWithBuilder,       BUILDER,  true",
                "StructureDefinition11, 1, http://fhlintstone.de/test/pkg0020/test-patient,            (none),  TestPatientWithNestedClasses, BUILDER,  true",
            },
            nullValues = {"(none)"})
    void test_ConvertConfiguration_StructureDefinitions(
            String folderName,
            int expectedNumber,
            String expectedStructureDefinition,
            String expectedNamespace,
            String expectedName,
            String expectedInstantiation,
            Boolean expectedUseVersion)
            throws Exception {
        final File pom = new File("src/test/resources/" + folderName + "/pom.xml");
        assertThat(pom).isNotNull().exists();
        final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
        assertThat(generatorMojo).isNotNull();
        final var config = generatorMojo.convertToCoreConfiguration();
        assertThat(config.getStructureDefinitionClasses()).size().isEqualTo(expectedNumber);
        if (expectedNumber > 0) {
            assertThat(config.getStructureDefinitionClasses()).anySatisfy(sdc -> {
                assertThat(sdc.getStructureDefinition()).isEqualTo(URI.create(expectedStructureDefinition));
                if (expectedNamespace == null) {
                    assertThat(sdc.getTargetNamespace()).isEmpty();
                } else {
                    assertThat(sdc.getTargetNamespace()).contains(expectedNamespace);
                }
                assertThat(sdc.getClassName()).isEqualTo(expectedName);
                assertThat(sdc.getInstantiation()).hasToString(expectedInstantiation);
                assertThat(sdc.useVersion()).isEqualTo(expectedUseVersion);
            });
        }
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "StructureDefinition01, TheFirstClass,                1, test-model.FieldFive, FieldFiveType, org.hl7.fhir.r4.model.BackboneElement, DEFAULT",
                "StructureDefinition01, TheSecondClass,               0, (none), (none), (none), (none)",
                "StructureDefinition02, TheFirstClass,                1, test-model.FieldFive, FieldFiveType, org.hl7.fhir.r4.model.BackboneElement, DEFAULT",
                "StructureDefinition02, TheSecondClass,               0, (none), (none), (none), (none)",
                "StructureDefinition03, ThirdClass,                   1, test-model.FieldFive, FieldFiveType, org.hl7.fhir.r4.model.BackboneElement, DEFAULT",
                "StructureDefinition03, TheSecondClass,               0, (none), (none), (none), (none)",
                "StructureDefinition04, TheFirstClass,                0, (none), (none), (none), (none)",
                "StructureDefinition05, TheSecondClass,               0, (none), (none), (none), (none)",
                "StructureDefinition06, ThirdClass,                   0, (none), (none), (none), (none)",
                "StructureDefinition07, TestPatient,                  0, (none), (none), (none), (none)",
                "StructureDefinition08, TestPatientWithBuilder,       0, (none), (none), (none), (none)",
                "StructureDefinition09, SingleExtension,              0, (none), (none), (none), (none)",
                "StructureDefinition09, MultipleExtension,            0, (none), (none), (none), (none)",
                "StructureDefinition09, TestPatient,                  0, (none), (none), (none), (none)",
                "StructureDefinition10, SingleExtension,              0, (none), (none), (none), (none)",
                "StructureDefinition10, MultipleExtension,            0, (none), (none), (none), (none)",
                "StructureDefinition10, TestPatientWithBuilder,       0, (none), (none), (none), (none)",
                "StructureDefinition11, TestPatientWithNestedClasses, 2, Patient.name,    ExtendedName,    org.hl7.fhir.r4.model.HumanName,       BUILDER",
                "StructureDefinition11, TestPatientWithNestedClasses, 2, Patient.contact, ExtendedContact, org.hl7.fhir.r4.model.BackboneElement, DEFAULT",
            },
            nullValues = {"(none)"})
    void test_ConvertConfiguration_NestedClasses(
            String folderName,
            String topLevelClassName,
            int expectedNumber,
            String expectedElementId,
            String expectedClassName,
            String expectedSuperClass,
            String expectedInstantiation)
            throws Exception {
        final File pom = new File("src/test/resources/" + folderName + "/pom.xml");
        assertThat(pom).isNotNull().exists();
        final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
        assertThat(generatorMojo).isNotNull();
        final var config = generatorMojo.convertToCoreConfiguration();
        final var topLevelClass = config.getStructureDefinitionClasses().stream()
                .filter(sdc -> sdc.getClassName().equals(topLevelClassName))
                .findFirst()
                .orElseThrow();
        assertThat(topLevelClass.getNestedClasses()).size().isEqualTo(expectedNumber);
        if (expectedNumber > 0) {
            assertThat(topLevelClass.getNestedClasses()).anySatisfy(nc -> {
                assertThat(nc.getElementId()).isEqualTo(expectedElementId);
                assertThat(nc.getClassName()).isEqualTo(expectedClassName);
                assertThat(nc.getSuperClass()).isEqualTo(expectedSuperClass);
                assertThat(nc.getInstantiation()).hasToString(expectedInstantiation);
            });
        }
    }

    @ParameterizedTest
    @CsvSource({
        "ValueSets01,           foo.bar.LettersInDefaultNamespace",
        "ValueSets02,           boo.far.LettersInDifferentNamespace",
        "ValueSets03,           boo.far.LettersWithoutDefaultNamespace",
        "StructureDefinition01, foo.bar.TheFirstClass",
        "StructureDefinition02, boo.far.TheFirstClass",
        "StructureDefinition02, foo.bar.TheSecondClass",
        "StructureDefinition03, bar.baz.ThirdClass",
        "StructureDefinition04, foo.bar.TheFirstClass",
        "StructureDefinition05, boo.far.TheSecondClass",
        "StructureDefinition06, bar.baz.ThirdClass",
        "StructureDefinition07, foo.bar.TestPatient",
        "StructureDefinition08, foo.bar.TestPatientWithBuilder",
        "StructureDefinition09, foo.bar.SingleExtension",
        "StructureDefinition09, foo.bar.MultipleExtension",
        "StructureDefinition09, foo.bar.TestPatient",
        "StructureDefinition10, foo.bar.SingleExtension",
        "StructureDefinition10, foo.bar.MultipleExtension",
        "StructureDefinition10, foo.bar.TestPatientWithBuilder",
        "StructureDefinition11, foo.bar.TestPatientWithNestedClasses"
    })
    void test_GenerateCode(String folderName, String className) throws Exception {
        final File pom = new File("src/test/resources/" + folderName + "/pom.xml");
        assertThat(pom).isNotNull().exists();
        final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
        assertThat(generatorMojo).isNotNull();
        generatorMojo.execute();
        compileSourceFile("target/src-gen/" + folderName, className);
    }

    private Class<?> compileSourceFile(String outputPath, String className) throws IOException {
        final var maxDepth = 100;
        final var searchPath = Paths.get(outputPath);
        final var generatedFiles = Files.find(searchPath, maxDepth, (path, attrib) -> (attrib.isRegularFile()))
                .map(Path::toFile)
                .filter(file -> file.getName().endsWith("java"))
                .toList();
        final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<JavaFileObject>();
        final List<String> optionList = new ArrayList<String>();
        final JavaCompiler.CompilationTask task = this.compiler.getTask(
                null,
                this.fileManager,
                diagnostics,
                optionList,
                null,
                this.fileManager.getJavaFileObjectsFromFiles(generatedFiles));
        if (!task.call()) {
            fail("Compilation Error: " + diagnostics.getDiagnostics());
        }
        try {
            Class<?> generatedClass;
            final URLClassLoader classLoader = URLClassLoader.newInstance(
                    new URL[] {new File(outputPath).toURI().toURL()});
            generatedClass = Class.forName(className, true, classLoader);
            return generatedClass;
        } catch (MalformedURLException | ClassNotFoundException e) {
            Assertions.fail(e.getMessage(), e);
        }
        return null;
    }
}
