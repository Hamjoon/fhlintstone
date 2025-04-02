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
package org.fhlintstone.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.MalformedURLException;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine;

class GeneratorIT {

    private JavaCompiler compiler;
    private StandardJavaFileManager fileManager;

    @BeforeEach
    public void setUp() {
        this.compiler = ToolProvider.getSystemJavaCompiler();
        this.fileManager = this.compiler.getStandardFileManager(null, null, null);
    }

    @AfterEach
    protected void tearDown() throws Exception {
        this.fileManager.close();
    }

    @ParameterizedTest
    @CsvSource({"ValueSets01, foo.bar.LettersInDefaultNamespace", "ValueSets02, boo.far.LettersInDifferentNamespace"})
    void test_GenerateCode_ValueSet(String configName, String className) throws IOException {
        final var app = new CommandLineProcessor();
        final var cmd = new CommandLine(app, new CommandLineFactory());

        final StringWriter sw = new StringWriter();
        cmd.setOut(new PrintWriter(sw));

        final int exitCode = cmd.execute("generate-code", "src/test/resources/Integration/" + configName + ".xml");
        assertEquals(0, exitCode);

        compileSourceFile("target/src-gen/" + configName, className);
    }

    @ParameterizedTest
    @CsvSource({
        // TODO #46 custom structure classes are still incomplete
        //			"StructureDefinition01, foo.bar.TheFirstClass",
        //			"StructureDefinition02, boo.far.TheSecondClass",
        //			"StructureDefinition03, bar.baz.ThirdClass",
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
        "StructureDefinition10, foo.bar.TestPatientWithBuilder"
    })
    void test_GenerateCode_StructureDefinition(String configName, String className) throws IOException {
        final var app = new CommandLineProcessor();
        final var cmd = new CommandLine(app, new CommandLineFactory());

        final StringWriter sw = new StringWriter();
        cmd.setOut(new PrintWriter(sw));

        final int exitCode = cmd.execute("generate-code", "src/test/resources/Integration/" + configName + ".xml");
        assertEquals(0, exitCode);

        compileSourceFile("target/src-gen/" + configName, className);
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
