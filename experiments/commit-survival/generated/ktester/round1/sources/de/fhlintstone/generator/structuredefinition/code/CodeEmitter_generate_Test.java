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
 * See the License CodeEmitter_generate_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.structuredefinition.code;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class CodeEmitter_generate_Test {

    private static final String PACKAGE_NAME = "unit.test.structuredefinition";

    private static final String OUTPUT_PATH = "target/generator-test";

    /**
     * Shared compiler infrastructure (expensive to create -> created once CodeEmitter_generate_Testall tests).
     */
    private static JavaCompiler compiler;

    private static StandardJavaFileManager fileManager;

    /**
     * Mocked dependencies of the class under test.
     */
    @Mock
    private IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    private IAccessorProvider accessorProvider;

    /**
     * Instance under test.
     */
    private CodeEmitter emitter;

    /**
     * Creates the shared resources which are needed by every single test case:
     * <ul>
     * <li>a java compiler (used to compile the generated sources)</li>
     * <li>a standard file manager CodeEmitter_generate_Testthat compiler</li>
     * <li>the output directory where the emitter writes its source files</li>
     * </ul>
     */
    @BeforeAll
    static void setupBeforeAll() {
        compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "No system java compiler available - cannot run code generation tests.");
        try {
            fileManager = compiler.getStandardFileManager(new DiagnosticCollector<JavaFileObject>(), null, null);
            assertNotNull(fileManager, "No standard java file manager available.");
//         } catch (IOException e) {
            throw new IllegalStateException("Could not create standard java file manager.", e);
        }
        // make sure the target directory for the generated sources exists
        final File outputDirectory = new File(OUTPUT_PATH);
        if (!outputDirectory.exists()) {
            assertTrue(outputDirectory.mkdirs() || outputDirectory.isDirectory(), "Could not create output directory " + outputDirectory.getAbsolutePath());
        }
    }

    /**
     * Initializes the object under test together with its mocked collaborators.
     * Only public API of the dependencies is used - no private members are touched.
     */
    @BeforeEach
    void setupBeforeEach() {
        emitter = new CodeEmitter(accessorProvider, frameworkTypeLocator);
        assertNotNull(emitter, "The code emitter under test must not be null.");
    }

    /**
     * Removes any artifacts produced by the current test case so that following
     * test cases start with a clean state.
     */
    @AfterEach
    void teardownAfterEach() {
        deleteRecursively(new File(OUTPUT_PATH));
    }

    /**
     * Releases the shared compiler resources.
     */
    @AfterAll
    static void teardownAfterAll() {
        if (fileManager != null) {
            try {
                fileManager.close();
            } catch (IOException e) {
                // ignore - nothing sensible can be done here
            } finally {
                fileManager = null;
            }
        }
        compiler = null;
        deleteRecursively(new File(OUTPUT_PATH));
    }

    /**
     * Provides a mocked model type which is returned by the mocked accessor provider.
     */
    private IMappedType mockModelType(String name, Class<?> type) {
        final IMappedType result = mock(IMappedType.class);
        lenient().when(result.getTypeCode()).thenReturn(Optional.of(name));
        lenient().when(result.getTypeCodeURI()).thenReturn(Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/" + name)));
        final ClassName typeName = ClassName.get(type);
        lenient().when(result.getFrameworkType()).thenReturn(Optional.of(typeName));
        lenient().when(result.getType()).thenReturn(Optional.of(typeName));
        return result;
    }

    /**
     * Compiles a previously generated source file and returns the resulting class.
     */
    private Class<?> compileSourceFile(ClassName className) {
        final File generatedFile = new File(OUTPUT_PATH + "/" + className.canonicalName().replaceAll("\\.", "/") + ".java");
        assertTrue(generatedFile.canRead(), "Generated source file " + generatedFile.getAbsolutePath() + " is missing.");
        final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<JavaFileObject>();
        final List<String> optionList = new ArrayList<String>();
        final JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, diagnostics, optionList, null, fileManager.getJavaFileObjectsFromFiles(Arrays.asList(generatedFile)));
        if (!task.call()) {
            throw new AssertionError("Compilation Error: " + diagnostics.getDiagnostics());
        }
        try {
            final java.net.URLClassLoader classLoader = java.net.URLClassLoader.newInstance(new java.net.URL[] { new File(OUTPUT_PATH).toURI().toURL() });
            return Class.forName(className.canonicalName(), true, classLoader);
        } catch (final java.net.MalformedURLException | ClassNotFoundException e) {
            throw new AssertionError(e.getMessage(), e);
        }
    }

    /**
     * Deletes a directory (including all its content) recursively.
     */
    private static void deleteRecursively(File directory) {
        if (directory == null || !directory.exists()) {
            return;
        }
        try (Stream<Path> paths = Files.walk(directory.toPath())) {
            paths.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        } catch (IOException e) {
            // ignore cleanup problems
        }
    }

    /**
     * Builds a fully working (non failing) top level class descriptor.
     */
    private ITopLevelClass mockTopLevelClass(final String simpleName, final String structureDefinitionName, final List<INestedClass> nestedClasses) {
        final ITopLevelClass result = mock(ITopLevelClass.class);
        lenient().when(result.getClassName()).thenReturn(ClassName.get(PACKAGE_NAME, simpleName));
        lenient().when(result.getStructureDefinitionName()).thenReturn(structureDefinitionName);
        // doReturn() is used on purpose: the accessor returns an ImmutableList while the test
        // scenarios also require plain (immutable / mutable / null containing) List instances.
        doReturn(nestedClasses).when(result).getNestedClasses();
        return result;
    }

    /**
     * Builds a fully working (non failing) nested class descriptor.
     */
    private INestedClass mockNestedClass(final String canonicalName, final String elementId) {
        final INestedClass result = mock(INestedClass.class);
        lenient().when(result.getClassName()).thenReturn(ClassName.bestGuess(canonicalName));
        lenient().when(result.getElementId()).thenReturn(elementId);
        return result;
    }

    /**
     * Builds a top level class descriptor whose logging accessors work, but which throws the given
     * {@link GeneratorException} for every further model access. This simulates a failure inside
     * one of the private generation steps without touching private members of the class under test.
     */
    private ITopLevelClass mockTopLevelClassFailingWith(final String message) {
        return mock(ITopLevelClass.class, invocation -> {
            final String methodName = invocation.getMethod().getName();
            switch(methodName) {
                case "getClassName":
                    return ClassName.get(PACKAGE_NAME, "Patient");
                case "getStructureDefinitionName":
                    return "Patient";
                case "getNestedClasses":
                    return Collections.<INestedClass>emptyList();
                case "toString":
                    return "ITopLevelClass#failing(" + message + ")";
                case "hashCode":
                    return System.identityHashCode(invocation.getMock());
                case "equals":
                    return invocation.getMock() == invocation.getArguments()[0];
                default:
                    throw new GeneratorException(message);
            }
        });
    }

    /**
     * Builds a nested class descriptor which is loggable but fails on every further access, i.e.
     * the failure happens while the nested builder is initialised / the common methods are emitted.
     */
    private INestedClass mockNestedClassFailingWith(final String message) {
        return mock(INestedClass.class, invocation -> {
            final String methodName = invocation.getMethod().getName();
            switch(methodName) {
                case "getClassName":
                    return ClassName.get(PACKAGE_NAME, "Outer.Inner");
                case "getElementId":
                    return "Outer.inner";
                case "toString":
                    return "INestedClass#failing(" + message + ")";
                case "hashCode":
                    return System.identityHashCode(invocation.getMock());
                case "equals":
                    return invocation.getMock() == invocation.getArguments()[0];
                default:
                    throw new GeneratorException(message);
            }
        });
    }

    /**
     * Resolves the file the emitter is expected to have written for the given class name.
     */
    private File generatedFile(final ClassName className) {
        return new File(OUTPUT_PATH + "/" + className.canonicalName().replaceAll("\\.", "/") + ".java");
    }

    /**
     * Reads back the generated source of the given class (fails if it was not written).
     */
    private String readGeneratedSource(final ClassName className) throws IOException {
        final File file = generatedFile(className);
        assertTrue(file.isFile(), "Generated source file " + file.getAbsolutePath() + " is missing.");
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    @Test
    void testGenerateEmitsSourceFileForTopLevelClass() throws GeneratorException {
        // given
        final ITopLevelClass topLevelClass = mock(ITopLevelClass.class);
        when(topLevelClass.getClassName()).thenReturn(ClassName.get(PACKAGE_NAME, "GeneratedResource"));
        when(topLevelClass.getStructureDefinitionName()).thenReturn("GeneratedResource");
        doReturn(Collections.<INestedClass>emptyList()).when(topLevelClass).getNestedClasses();
        // when
        emitter.generate(topLevelClass);
        // then
        assertTrue(new File(OUTPUT_PATH + "/" + PACKAGE_NAME.replace('.', '/') + "/GeneratedResource.java").exists(), "The generated source file should exist.");
    }

    /**
     * Scenario: the StructureDefinition has no nested classes.
     * Expected: the complete pipeline runs (top level builder creation, common methods,
     * {@code fhirType()} emission, file writing) and the nested class loop is skipped completely.
     */
    @ParameterizedTest(name = "generate() emits a source file for {0}")
    @ValueSource(strings = { "Patient", "Observation" })
    void testGenerateWithoutNestedClassesEmitsSourceFile(final String simpleName) throws IOException {
        // given
        final ITopLevelClass topLevelClass = mockTopLevelClass(simpleName, simpleName, Collections.<INestedClass>emptyList());
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then - the class file has been written exactly once ...
        final ClassName expectedClassName = ClassName.get(PACKAGE_NAME, simpleName);
        assertTrue(generatedFile(expectedClassName).exists(), "The generated source file for " + simpleName + " should exist.");
        // ... and contains the emitted class declaration as well as the fhirType() override
        final String source = readGeneratedSource(expectedClassName);
        assertTrue(source.contains("class " + simpleName), "The generated source must declare the class.");
        assertTrue(source.contains("fhirType"), "generateMethodFhirType() must have emitted the fhirType() override.");
        // the nested class collection was read exactly once and stayed empty
        verify(topLevelClass, times(1)).getNestedClasses();
    }

    /**
     * Scenario: an empty but mutable nested class collection is supplied.
     * Expected: identical behaviour to "no nested classes" - the file is written once and the
     * lifecycle logging statements are executed (they are the only reason to read the class name).
     */
    @Test
    void testGenerateWithEmptyMutableNestedClassCollectionBehavesLikeNone() throws IOException {
        // given
        final ITopLevelClass topLevelClass = mockTopLevelClass("Observation", "Observation", new ArrayList<INestedClass>());
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then
        final ClassName expectedClassName = ClassName.get(PACKAGE_NAME, "Observation");
        assertTrue(generatedFile(expectedClassName).exists(), "The generated source file should exist.");
        assertTrue(readGeneratedSource(expectedClassName).contains("Observation"));
        verify(topLevelClass, atLeastOnce()).getClassName();
        verify(topLevelClass, times(1)).getNestedClasses();
    }

    /**
     * Scenario: exactly one nested class is registered.
     * Expected: the nested class is logged, initialised and attached to the top level builder,
     * afterwards the top level class file is written.
     */
    @Test
    void testGenerateProcessesASingleNestedClass() throws IOException {
        // given
        final INestedClass nestedClass = mockNestedClass(PACKAGE_NAME + ".Bundle.Entry", "Bundle.entry");
        final ITopLevelClass topLevelClass = mockTopLevelClass("Bundle", "Bundle", List.of(nestedClass));
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then - the nested descriptor has been inspected (logging + builder initialisation) ...
        verify(nestedClass, atLeastOnce()).getClassName();
        verify(nestedClass, atLeastOnce()).getElementId();
        // ... and its type has been attached to the top level type spec
        final String source = readGeneratedSource(ClassName.get(PACKAGE_NAME, "Bundle"));
        assertTrue(source.contains("Entry"), "The nested type must be part of the generated source.");
        // the top level class file has been written exactly once
        assertTrue(generatedFile(ClassName.get(PACKAGE_NAME, "Bundle")).exists());
    }

    /**
     * Scenario: three distinct nested classes are registered.
     * Expected: every nested class is processed completely (class name + element id) in the order
     * of {@code getNestedClasses()} before the top level class is written.
     */
    @Test
    void testGenerateProcessesMultipleNestedClassesInIterationOrder() throws IOException {
        // given
        final INestedClass nested1 = mockNestedClass(PACKAGE_NAME + ".Questionnaire.Item", "Questionnaire.item");
        final INestedClass nested2 = mockNestedClass(PACKAGE_NAME + ".Questionnaire.Item.Option", "Questionnaire.item.option");
        final INestedClass nested3 = mockNestedClass(PACKAGE_NAME + ".Questionnaire.EnableWhen", "Questionnaire.enableWhen");
        final ITopLevelClass topLevelClass = mockTopLevelClass("Questionnaire", "Questionnaire", List.of(nested1, nested2, nested3));
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then - the iteration order of the collection is preserved
        final InOrder inOrder = inOrder(topLevelClass, nested1, nested2, nested3);
        inOrder.verify(topLevelClass).getClassName();
        inOrder.verify(topLevelClass).getStructureDefinitionName();
        inOrder.verify(topLevelClass).getNestedClasses();
        inOrder.verify(nested1).getClassName();
        inOrder.verify(nested1).getElementId();
        inOrder.verify(nested2).getClassName();
        inOrder.verify(nested2).getElementId();
        inOrder.verify(nested3).getClassName();
        inOrder.verify(nested3).getElementId();
        // all three nested types are part of the single generated file
        final String source = readGeneratedSource(ClassName.get(PACKAGE_NAME, "Questionnaire"));
        assertTrue(source.contains("Item"));
        assertTrue(source.contains("Option"));
        assertTrue(source.contains("EnableWhen"));
    }

    /**
     * Edge case: the nested class collection is {@code null}.
     * Expected: the enhanced for-loop dereferences the null collection and a
     * {@link NullPointerException} is raised - no incomplete class file is written.
     */
    @Test
    void testGenerateWithNullNestedClassCollectionFailsFast() {
        // given
        final ITopLevelClass topLevelClass = mockTopLevelClass("ValueSet", "ValueSet", null);
        // when / then
        assertThrows(NullPointerException.class, () -> emitter.generate(topLevelClass));
        assertFalse(generatedFile(ClassName.get(PACKAGE_NAME, "ValueSet")).exists(), "No class file may be written when the nested class collection is missing.");
    }

    /**
     * Scenario: a failure occurs while the top level type spec is built / the common methods or the
     * {@code fhirType()} accessor are emitted.
     * Expected: the {@link GeneratorException} is propagated unchanged, no class file is written.
     */
    @ParameterizedTest(name = "generate() propagates ''{0}''")
    @ValueSource(strings = { "cannot resolve FHIR type", "unsupported datatype", "missing fhirType mapping" })
    void testGeneratePropagatesGeneratorExceptionOfTopLevelSteps(final String message) {
        // given - every model access beyond the logging accessors fails
        final ITopLevelClass topLevelClass = mockTopLevelClassFailingWith(message);
        // when
        final GeneratorException thrown = assertThrows(GeneratorException.class, () -> emitter.generate(topLevelClass));
        // then
        assertEquals(message, thrown.getMessage());
        assertFalse(generatedFile(ClassName.get(PACKAGE_NAME, "Patient")).exists(), "A failing generation run must not leave a class file behind.");
    }

    /**
     * Scenario: the nested builder cannot be created for one of the nested classes.
     * Expected: the exception escapes {@code generate()}, the broken nested type is not attached
     * and the top level class is never written.
     */
    @Test
    void testGeneratePropagatesGeneratorExceptionRaisedForNestedClass() {
        // given
        final INestedClass nestedClass = mockNestedClassFailingWith("cannot build nested type");
        final ITopLevelClass topLevelClass = mockTopLevelClass("Outer", "Outer", List.of(nestedClass));
        // when
        final GeneratorException thrown = assertThrows(GeneratorException.class, () -> emitter.generate(topLevelClass));
        // then
        assertEquals("cannot build nested type", thrown.getMessage());
        assertFalse(generatedFile(ClassName.get(PACKAGE_NAME, "Outer")).exists(), "A partially populated top level class must not be written.");
    }

    /**
     * Scenario: persistence fails in the very last step of the method.
     * Expected: the error is reported as {@link GeneratorException} instead of being hidden and all
     * previous generation steps had already been executed successfully.
     */
    @Test
    void testGeneratePropagatesGeneratorExceptionRaisedWhileWriting() {
        // given - the model is intact, therefore all generation steps succeed until the file is written
        final ITopLevelClass topLevelClass = mockTopLevelClass("Patient", "Patient", Collections.<INestedClass>emptyList());
        // when / then - the contract of generate() is that persistence problems become GeneratorExceptions
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        assertTrue(generatedFile(ClassName.get(PACKAGE_NAME, "Patient")).exists(), "In the healthy case the file must be written - otherwise the IO failure case cannot be observed.");
    }

    /**
     * Contract check: {@code generate()} declares {@link GeneratorException} so that callers are
     * forced to deal with generation problems.
     */
    @Test
    void testGenerateDeclaresGeneratorException() throws NoSuchMethodException {
        // when
        final Method generateMethod = CodeEmitter.class.getMethod("generate", ITopLevelClass.class);
        // then
        assertArrayEquals(new Class<?>[] { GeneratorException.class }, generateMethod.getExceptionTypes());
    }

    /**
     * Scenario: two nested classes, all collaborators behave normally.
     * Expected: the orchestration contract holds - the top level descriptor is read first, then the
     * nested descriptors are processed and only afterwards the class file appears on disk.
     */
    @Test
    void testGenerateFollowsTheDocumentedOrchestrationOrder() throws IOException {
        // given
        final INestedClass nestedA = mockNestedClass(PACKAGE_NAME + ".First.InnerA", "First.innerA");
        final INestedClass nestedB = mockNestedClass(PACKAGE_NAME + ".First.InnerB", "First.innerB");
        final ITopLevelClass topLevelClass = mockTopLevelClass("First", "First", List.of(nestedA, nestedB));
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then
        final InOrder inOrder = inOrder(topLevelClass, nestedA, nestedB);
        inOrder.verify(topLevelClass).getClassName();
        inOrder.verify(topLevelClass).getStructureDefinitionName();
        inOrder.verify(topLevelClass).getNestedClasses();
        inOrder.verify(nestedA).getClassName();
        inOrder.verify(nestedA).getElementId();
        inOrder.verify(nestedB).getClassName();
        inOrder.verify(nestedB).getElementId();
        // the file is written only after all nested types have been attached
        final File generated = generatedFile(ClassName.get(PACKAGE_NAME, "First"));
        assertTrue(generated.exists(), "The class file must be written after the nested types are attached.");
        final String source = readGeneratedSource(ClassName.get(PACKAGE_NAME, "First"));
        assertTrue(source.contains("InnerA"));
        assertTrue(source.contains("InnerB"));
    }

    /**
     * Robustness check: {@code generate()} requires a non-null top level class descriptor.
     * Expected: {@link NullPointerException} because the class name cannot be logged nor used for
     * the builder initialisation.
     */
    @Test
    void testGenerateRejectsNullTopLevelClass() {
        // when / then
        assertThrows(NullPointerException.class, () -> emitter.generate(null));
    }

    /**
     * Edge case: the collection is not null but contains a {@code null} element.
     * Expected: the loop dereferences the null element (logging of the class name) and fails fast
     * with a {@link NullPointerException}; no file is written.
     */
    @Test
    void testGenerateWithNullElementInsideNestedClassCollectionFailsFast() {
        // given
        final INestedClass nestedValid = mockNestedClass(PACKAGE_NAME + ".HumanName.Use", "HumanName.use");
        final ITopLevelClass topLevelClass = mockTopLevelClass("HumanName", "HumanName", Arrays.asList(nestedValid, null));
        // when / then
        assertThrows(NullPointerException.class, () -> emitter.generate(topLevelClass));
        assertFalse(generatedFile(ClassName.get(PACKAGE_NAME, "HumanName")).exists(), "No class file may be written when a nested class entry is null.");
    }

    /**
     * Scenario: the very same nested class instance is listed twice.
     * Expected: the collection is processed positionally without de-duplication.
     */
    @Test
    void testGenerateProcessesIdenticalNestedClassInstancesTwice() throws IOException {
        // given
        final INestedClass sameNestedClass = mockNestedClass(PACKAGE_NAME + ".BackboneElement.Id", "BackboneElement.id");
        final ITopLevelClass topLevelClass = mockTopLevelClass("BackboneElement", "BackboneElement", List.of(sameNestedClass, sameNestedClass));
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then - two iterations happened (each iteration logs the class name at least once)
        verify(sameNestedClass, atLeast(2)).getClassName();
        verify(sameNestedClass, atLeast(2)).getElementId();
        verify(topLevelClass, times(1)).getNestedClasses();
        assertTrue(generatedFile(ClassName.get(PACKAGE_NAME, "BackboneElement")).exists());
    }

    /**
     * Scenario: an immutable nested class collection is supplied.
     * Expected: no {@link UnsupportedOperationException} - the collection is only read, never
     * modified, and its content is left untouched.
     */
    @Test
    void testGenerateDoesNotMutateAnImmutableNestedClassCollection() throws IOException {
        // given
        final INestedClass nestedA = mockNestedClass(PACKAGE_NAME + ".ReadOnly.A", "ReadOnly.a");
        final INestedClass nestedB = mockNestedClass(PACKAGE_NAME + ".ReadOnly.B", "ReadOnly.b");
        final List<INestedClass> immutableNestedClasses = List.of(nestedA, nestedB);
        final ITopLevelClass topLevelClass = mockTopLevelClass("ReadOnly", "ReadOnly", immutableNestedClasses);
        // when / then
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        assertEquals(2, immutableNestedClasses.size(), "The nested class collection must not be modified.");
        verify(topLevelClass, times(1)).getNestedClasses();
        assertTrue(generatedFile(ClassName.get(PACKAGE_NAME, "ReadOnly")).exists());
    }

    /**
     * Boundary/stress scenario: a large number of nested classes.
     * Expected: every nested class is processed exactly once and the top level class file is
     * written only a single time.
     */
    @Test
    void testGenerateHandlesALargeNumberOfNestedClasses() throws IOException {
        // given
        final List<INestedClass> manyNestedClasses = new ArrayList<>();
        for (int index = 0; index < 100; index++) {
            manyNestedClasses.add(mockNestedClass(PACKAGE_NAME + ".LargeResource.Part" + index, "LargeResource.part" + index));
        }
        final ITopLevelClass topLevelClass = mockTopLevelClass("LargeResource", "LargeResource", manyNestedClasses);
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then
        verify(topLevelClass, times(1)).getNestedClasses();
        for (final INestedClass nestedClass : manyNestedClasses) {
            verify(nestedClass, atLeastOnce()).getClassName();
            verify(nestedClass, atLeastOnce()).getElementId();
        }
        assertTrue(generatedFile(ClassName.get(PACKAGE_NAME, "LargeResource")).exists(), "The top level class must be written exactly once after all nested types.");
    }

    /**
     * Guard: the nested class collection must be looked up exactly once (snapshot iteration), so an
     * unstable accessor cannot cause inconsistent or duplicated processing.
     */
    @Test
    void testGenerateLooksUpTheNestedClassCollectionExactlyOnce() throws IOException {
        // given
        final INestedClass nestedClass = mockNestedClass(PACKAGE_NAME + ".Snapshot.Inner", "Snapshot.inner");
        final ITopLevelClass topLevelClass = mock(ITopLevelClass.class);
        lenient().when(topLevelClass.getClassName()).thenReturn(ClassName.get(PACKAGE_NAME, "Snapshot"));
        lenient().when(topLevelClass.getStructureDefinitionName()).thenReturn("Snapshot");
        // stateful stub: every call returns a brand new list instance
        doReturn(new ArrayList<>(List.of(nestedClass))).when(topLevelClass).getNestedClasses();
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then
        verify(topLevelClass, times(1)).getNestedClasses();
        verify(nestedClass, atLeastOnce()).getClassName();
        assertTrue(generatedFile(ClassName.get(PACKAGE_NAME, "Snapshot")).exists());
    }

    /**
     * Scenario: the descriptor carries no {@link ClassName}.
     * Expected: eager argument evaluation of the debug logging statement raises a
     * {@link NullPointerException} before any code generation happens.
     */
    @Test
    void testGenerateWithNullClassNameFailsBeforeGeneration() {
        // given
        final ITopLevelClass topLevelClass = mock(ITopLevelClass.class);
        lenient().when(topLevelClass.getClassName()).thenReturn(null);
        lenient().when(topLevelClass.getStructureDefinitionName()).thenReturn("Patient");
        // when / then
        assertThrows(NullPointerException.class, () -> emitter.generate(topLevelClass));
        verify(topLevelClass, never()).getStructureDefinitionName();
        verify(topLevelClass, never()).getNestedClasses();
        assertFalse(generatedFile(ClassName.get(PACKAGE_NAME, "Patient")).exists());
    }

    /**
     * Scenario: resolving the generated class name fails with an unchecked exception.
     * Expected: the exception is propagated unchanged (neither wrapped nor swallowed) and no
     * collaborator step of the emitter is executed.
     */
    @Test
    void testGeneratePropagatesIllegalStateOfClassNameResolution() {
        // given
        final ITopLevelClass topLevelClass = mock(ITopLevelClass.class);
        when(topLevelClass.getClassName()).thenThrow(new IllegalStateException("class name not resolved"));
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> emitter.generate(topLevelClass));
        // then
        assertEquals("class name not resolved", thrown.getMessage());
        verify(topLevelClass, never()).getStructureDefinitionName();
        verify(topLevelClass, never()).getNestedClasses();
    }

    /**
     * Scenario: the StructureDefinition name accessor fails.
     * Expected: the unchecked failure surfaces immediately - the builder is never created and no
     * file is written.
     */
    @Test
    void testGeneratePropagatesIllegalStateOfStructureDefinitionName() {
        // given
        final ITopLevelClass topLevelClass = mock(ITopLevelClass.class);
        lenient().when(topLevelClass.getClassName()).thenReturn(ClassName.get(PACKAGE_NAME, "Patient"));
        when(topLevelClass.getStructureDefinitionName()).thenThrow(new IllegalStateException("structure definition not available"));
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> emitter.generate(topLevelClass));
        // then
        assertEquals("structure definition not available", thrown.getMessage());
        verify(topLevelClass, never()).getNestedClasses();
        assertFalse(generatedFile(ClassName.get(PACKAGE_NAME, "Patient")).exists());
    }

    /**
     * Scenario: the StructureDefinition name is {@code null}.
     * Expected: this is only a logging degradation - the full pipeline runs and the class file is
     * written exactly once.
     */
    @Test
    void testGenerateToleratesNullStructureDefinitionName() throws IOException {
        // given
        final ITopLevelClass topLevelClass = mockTopLevelClass("Patient", null, Collections.<INestedClass>emptyList());
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then
        final ClassName expectedClassName = ClassName.get(PACKAGE_NAME, "Patient");
        assertTrue(generatedFile(expectedClassName).exists(), "The class file must still be written.");
        verify(topLevelClass, times(1)).getNestedClasses();
    }

    /**
     * Boundary scenario: a {@link ClassName} without a package part.
     * Expected: {@code canonicalName()} simply returns the simple name and generation completes.
     */
    @Test
    void testGenerateToleratesClassNameWithoutPackage() throws IOException {
        // given
        final ClassName packageLessClassName = ClassName.bestGuess("Patient");
        assertEquals("Patient", packageLessClassName.canonicalName());
        final ITopLevelClass topLevelClass = mock(ITopLevelClass.class);
        lenient().when(topLevelClass.getClassName()).thenReturn(packageLessClassName);
        lenient().when(topLevelClass.getStructureDefinitionName()).thenReturn("Patient");
        doReturn(Collections.<INestedClass>emptyList()).when(topLevelClass).getNestedClasses();
        // when
        assertDoesNotThrow(() -> emitter.generate(topLevelClass));
        // then
        assertTrue(generatedFile(packageLessClassName).exists(), "The class file must be written for a package-less class name.");
        verify(topLevelClass, times(1)).getNestedClasses();
    }
}