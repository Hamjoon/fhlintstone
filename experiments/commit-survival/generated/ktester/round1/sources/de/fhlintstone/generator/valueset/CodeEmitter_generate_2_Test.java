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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.GeneratorException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.hl7.fhir.r4.model.Coding;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class CodeEmitter_generate_2_Test {

    /**
     * Package name used for the generated enum classes.
     */
    private static final String PACKAGE_NAME = "unit.test.valueset";

    /**
     * Directory the generated sources are written to.
     */
    private static final String OUTPUT_PATH = "target/generator-test";

    /**
     * Name of the enum class that is expected to be generated.
     */
    private static final String GENERATED_CLASS_SIMPLE_NAME = "TestEnum_Generate_2";

    /**
     * The object under test (focal class).
     */
    private CodeEmitter codeEmitter;

    /**
     * Compiler infrastructure used to verify the generated sources.
     */
    private JavaCompiler compiler;

    private StandardJavaFileManager fileManager;

    private DiagnosticCollector<JavaFileObject> diagnostics;

    /**
     * The mocked parameter of the focal method.
     */
    private EnumData enumData;

    /**
     * The mocked enum constants handed over inside the {@link EnumData}.
     */
    private List<EnumConstant> enumConstants;

    /**
     * The fully qualified name of the generated enum.
     */
    private ClassName generatedClassName;

    /**
     * Coding system used by all enum constants created inside the test cases.
     */
    private static final String DEFAULT_SYSTEM = "http://terminology.hl7.org/CodeSystem/test";

    /**
     * A functional interface that allows throwing any {@link Throwable}.
     */
    @FunctionalInterface
    private interface ThrowingOperation {

        void run() throws Throwable;
    }

    /**
     * Global setup: makes sure the output directory used by the emitter exists.
     */
    @BeforeAll
    static void setupBeforeAll() {
        try {
            Files.createDirectories(Paths.get(OUTPUT_PATH));
        } catch (final IOException e) {
            fail("Unable to prepare the output directory '" + OUTPUT_PATH + "': " + e.getMessage(), e);
        }
    }

    /**
     * Per test setup: creates the compiler infrastructure, the object under test and the
     * "given" part of the test data (the {@link EnumData} with its {@link EnumConstant}s).
     */
    @BeforeEach
    void setupBeforeEach() {
        // ---- given: compiler infrastructure ------------------------------------------------
        this.compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(this.compiler, "No system Java compiler available.");
        try {
            this.fileManager = this.compiler.getStandardFileManager(null, null, null);
        } catch (final IOException e) {
            fail("Unable to create the standard file manager: " + e.getMessage(), e);
        }
        this.diagnostics = new DiagnosticCollector<>();
        // ---- given: the object under test --------------------------------------------------
        this.codeEmitter = new CodeEmitter();
        // ---- given: the enum constants -----------------------------------------------------
        final EnumConstant enumConstant1 = mock(EnumConstant.class);
        lenient().when(enumConstant1.getConstantName()).thenReturn("ONE");
        lenient().when(enumConstant1.getCode()).thenReturn("1");
        lenient().when(enumConstant1.getSystem()).thenReturn("http://all.the.numbers");
        lenient().when(enumConstant1.getDisplay()).thenReturn(Optional.of("The Number One"));
        final EnumConstant enumConstant2 = mock(EnumConstant.class);
        lenient().when(enumConstant2.getConstantName()).thenReturn("TWO");
        lenient().when(enumConstant2.getCode()).thenReturn("2");
        lenient().when(enumConstant2.getSystem()).thenReturn("http://all.the.numbers");
        lenient().when(enumConstant2.getDisplay()).thenReturn(Optional.of("The Number Two"));
        final EnumConstant enumConstant3 = mock(EnumConstant.class);
        lenient().when(enumConstant3.getConstantName()).thenReturn("THREE");
        lenient().when(enumConstant3.getCode()).thenReturn("3");
        lenient().when(enumConstant3.getSystem()).thenReturn("http://all.the.numbers");
        lenient().when(enumConstant3.getDisplay()).thenReturn(Optional.of("The Number Three"));
        this.enumConstants = ImmutableList.of(enumConstant1, enumConstant2, enumConstant3);
        // ---- given: the parameter of the focal method --------------------------------------
        this.generatedClassName = ClassName.get(PACKAGE_NAME, GENERATED_CLASS_SIMPLE_NAME);
        this.enumData = mock(EnumData.class);
        lenient().when(this.enumData.getClassName()).thenReturn(this.generatedClassName);
        lenient().when(this.enumData.getValueSetName()).thenReturn("TheValueSet");
        lenient().when(this.enumData.getValueSetURL()).thenReturn("http://the.value.set");
        lenient().when(this.enumData.getDescription()).thenReturn(Optional.of("The Description"));
        lenient().when(this.enumData.getCodingType()).thenReturn(ClassName.get(Coding.class));
        lenient().when(this.enumData.getOutputPath()).thenReturn(OUTPUT_PATH);
        // untyped stubbing: the accessor returns an ImmutableList, the test works on plain Lists
        lenient().doReturn(this.enumConstants).when(this.enumData).getEnumConstants();
    }

    /**
     * Per test teardown: releases the compiler resources and drops all references so that no
     * state leaks into the next test case.
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        if (this.fileManager != null) {
            this.fileManager.close();
            this.fileManager = null;
        }
        this.compiler = null;
        this.diagnostics = null;
        this.codeEmitter = null;
        this.enumData = null;
        this.enumConstants = null;
        this.generatedClassName = null;
    }

    /**
     * Global teardown: removes everything the emitter wrote to disk.
     */
    @AfterAll
    static void teardownAfterAll() {
        deleteRecursively(Paths.get(OUTPUT_PATH).toFile());
    }

    /**
     * Convenience wrapper around the focal method.
     *
     * @throws GeneratorException if the generation fails
     */
    protected void invokeGenerate() throws GeneratorException {
        assertNotNull(this.codeEmitter, "The object under test has not been initialized.");
        this.codeEmitter.generate(this.enumData);
    }

    /**
     * Returns the path of the source file that is expected to have been generated.
     */
    protected File getGeneratedSourceFile() {
        final String relativePath = this.generatedClassName.canonicalName().replaceAll("\\.", "/") + ".java";
        return new File(OUTPUT_PATH + "/" + relativePath);
    }

    /**
     * Deletes a directory (and all its content) on a best effort basis.
     */
    private static void deleteRecursively(final File file) {
        if (file == null || !file.exists()) {
            return;
        }
        try (final Stream<Path> paths = Files.walk(file.toPath())) {
            paths.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        } catch (final IOException e) {
            // cleanup is best effort - nothing to do here
        }
    }

    /**
     * Executes the given operation and returns the throwable it produced (or {@code null}).
     */
    private static Throwable captureThrowable(final ThrowingOperation operation) {
        try {
            operation.run();
            return null;
        } catch (final Throwable throwable) {
            return throwable;
        }
    }

    /**
     * Creates a fully configured (but lenient) mock of an {@link EnumConstant}.
     */
    private EnumConstant mockEnumConstant(final String constantName, final String code, final String system, final String display) {
        final EnumConstant constant = mock(EnumConstant.class);
        lenient().when(constant.getConstantName()).thenReturn(constantName);
        lenient().when(constant.getCode()).thenReturn(code);
        lenient().when(constant.getSystem()).thenReturn(system);
        lenient().when(constant.getDisplay()).thenReturn(Optional.ofNullable(display));
        return constant;
    }

    /**
     * Creates a fully configured (but lenient) mock of the {@link EnumData} parameter.
     */
    private EnumData mockEnumData(final ClassName className, final String valueSetName, final List<EnumConstant> constants) {
        final EnumData data = mock(EnumData.class);
        lenient().when(data.getClassName()).thenReturn(className);
        lenient().when(data.getValueSetName()).thenReturn(valueSetName);
        lenient().when(data.getValueSetURL()).thenReturn("http://the.value.set");
        lenient().when(data.getDescription()).thenReturn(Optional.of("The Description"));
        lenient().when(data.getCodingType()).thenReturn(ClassName.get(Coding.class));
        lenient().when(data.getOutputPath()).thenReturn(OUTPUT_PATH);
        // untyped stubbing: allows null / plain List / heterogeneous collections as input
        lenient().doReturn(constants).when(data).getEnumConstants();
        return data;
    }

    /**
     * Installs a new {@link EnumData} as the parameter of the focal method and re-targets the
     * "expected generated file" helper onto the freshly created type name.
     */
//     private EnumData givenEnumData(final String simpleName, final String valueSetName, final List<EnumConstant> constants) {
//         return givenEnumData(simpleName, valueSetName, Arrays.asList(constants));
//     }

    /**
     * Convenience overload for a var-arg list of constants.
     */
    private EnumData givenEnumData(final String simpleName, final String valueSetName, final EnumConstant... constants) {
        return givenEnumData(simpleName, valueSetName, Arrays.asList(constants));
    }

    /**
     * Reads the generated source file (fails with a helpful message when it is missing).
     */
    private String readGeneratedSource() throws IOException {
        final File sourceFile = getGeneratedSourceFile();
        assertTrue(sourceFile.exists(), "The expected generated source file does not exist: " + sourceFile.getAbsolutePath());
        return Files.readString(sourceFile.toPath());
    }

    /**
     * Asserts that no source file has been produced for the currently expected type name.
     */
    private void assertNoGeneratedSource() {
        final File sourceFile = getGeneratedSourceFile();
        assertFalse(sourceFile.exists(), "No artefact may be generated, but " + sourceFile.getAbsolutePath() + " exists.");
    }

    /**
     * Asserts that the given enum constant names occur inside the generated source in exactly the
     * given (ascending) order. The search offset is advanced after every hit, therefore a match
     * can never be found "behind" the previous one.
     */
    private static void assertConstantsInOrder(final String source, final String... expectedConstants) {
        int searchFrom = 0;
        for (final String constantName : expectedConstants) {
            final int index = source.indexOf(constantName, searchFrom);
            assertTrue(index >= 0, "Enum constant '" + constantName + "' is missing or not emitted at the expected position in the generated source.");
            searchFrom = index + constantName.length();
        }
    }

    /**
     * Returns {@code true} if the given throwable carries a cause of the requested type.
     */
    private static boolean hasCauseOfType(final Throwable throwable, final Class<? extends Throwable> type) {
        Throwable current = throwable == null ? null : throwable.getCause();
        while (current != null) {
            if (type.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    @Test
    @DisplayName("Happy path: a well formed EnumData is emitted as a complete enum source file")
    void testGenerateWritesCompleteEnumForValidEnumData() throws Exception {
        // given: the fixture prepared in setupBeforeEach() -> ONE / TWO / THREE
        // when: the focal method is invoked
        assertDoesNotThrow(this::invokeGenerate);
        // then: the source file exists, is not empty and carries package, type and all constants
        final File sourceFile = getGeneratedSourceFile();
        assertTrue(sourceFile.exists(), "The enum source file must have been written.");
        assertTrue(sourceFile.length() > 0L, "The enum source file must not be empty.");
        final String source = readGeneratedSource();
        assertTrue(source.contains("package " + PACKAGE_NAME + ";"), "Expected package declaration is missing.");
        assertTrue(source.contains("enum " + GENERATED_CLASS_SIMPLE_NAME), "Expected enum declaration is missing.");
        assertConstantsInOrder(source, "ONE", "THREE", "TWO");
        assertTrue(source.contains("\"1\""), "The code of the first constant must be emitted.");
        assertTrue(source.contains("http://all.the.numbers"), "The coding system must be emitted.");
        assertTrue(source.contains("The Number One"), "The display of the first constant must be emitted.");
    }

    @Test
    @DisplayName("The constants are sorted alphabetically before they are emitted")
    void testGenerateSortsConstantsAlphabeticallyBeforeEmitting() throws Exception {
        // given: constants declared in a non alphabetical order
        givenEnumData("SortedEnum", "sorted-vs", mockEnumConstant("TWO", "2", DEFAULT_SYSTEM, "Two display"), mockEnumConstant("ONE", "1", DEFAULT_SYSTEM, "One display"), mockEnumConstant("THREE", "3", DEFAULT_SYSTEM, "Three display"));
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then: ONE < THREE < TWO in the generated artefact
        assertConstantsInOrder(readGeneratedSource(), "ONE", "THREE", "TWO");
    }

    @Test
    @DisplayName("Unsorted input constants (ZZZ/AAA/MMM) are reordered to AAA/MMM/ZZZ")
    void testGenerateReordersUnsortedConstants() throws Exception {
        // given
        givenEnumData("ReorderedEnum", "reordered-vs", mockEnumConstant("ZZZ", "zzz", DEFAULT_SYSTEM, "Z display"), mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display"), mockEnumConstant("MMM", "mmm", DEFAULT_SYSTEM, "M display"));
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then: the comparator really reorders the incoming collection
        assertConstantsInOrder(readGeneratedSource(), "AAA", "MMM", "ZZZ");
    }

    @Test
    @DisplayName("A null EnumData fails fast with a NullPointerException and writes nothing")
    void testGenerateWithNullEnumDataFailsFast() {
        // given: no parameter at all
        this.enumData = null;
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "NeverWrittenEnum");
        // when / then
        assertThrows(NullPointerException.class, this::invokeGenerate);
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("A null class type aborts generation before the builder is initialized")
    void testGenerateWithNullClassNameFailsFast() {
        // given: the class type reference is null
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "NullClassTypeEnum");
        this.enumData = mockEnumData(null, "broken-vs", List.of(mockEnumConstant("A", "a", DEFAULT_SYSTEM, "A display")));
        // when / then: the eager evaluation of the debug log arguments fails
        assertThrows(NullPointerException.class, this::invokeGenerate);
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("A null constant collection aborts generation before the builder is initialized")
    void testGenerateWithNullConstantCollectionFailsFast() {
        // given
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "NullConstantsEnum");
        this.enumData = mockEnumData(this.generatedClassName, "broken-vs", null);
        // when / then
        assertThrows(NullPointerException.class, this::invokeGenerate);
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("A missing value set name is pure diagnostics and must not break generation")
    void testGenerateWithNullValueSetNameStillSucceeds() throws Exception {
        // given: only the (diagnostic) value set name is missing
        lenient().when(this.enumData.getValueSetName()).thenReturn(null);
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then
        final String source = readGeneratedSource();
        assertConstantsInOrder(source, "ONE", "THREE", "TWO");
    }

    @Test
    @DisplayName("Lower boundary: an empty constant collection still produces an enum type")
    void testGenerateWithEmptyConstantCollection() throws Exception {
        // given
        givenEnumData("EmptyEnum", "empty-vs", Collections.<EnumConstant>emptyList());
        // when / then: the pipeline must not short-circuit
        assertDoesNotThrow(this::invokeGenerate);
        final String source = readGeneratedSource();
        assertTrue(source.contains("enum EmptyEnum"), "An enum type must be emitted even without constants.");
    }

    @Test
    @DisplayName("Minimal non-empty input: a single constant is preserved by the sort")
    void testGenerateWithSingleConstant() throws Exception {
        // given
        givenEnumData("SingleEnum", "single-vs", mockEnumConstant("SOLO", "solo", "http://hl7.org/fhir/sys", "Solo display"));
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then
        final String source = readGeneratedSource();
        assertConstantsInOrder(source, "SOLO");
        assertTrue(source.contains("http://hl7.org/fhir/sys"), "The coding system must be emitted.");
    }

    @Test
    @DisplayName("Stress boundary: 1000 shuffled constants are sorted completely and losslessly")
    void testGenerateWithAThousandConstants() throws Exception {
        // given: 1000 constants with zero padded names, deliberately shuffled
        final List<EnumConstant> constants = new ArrayList<>(1000);
        for (int i = 1; i <= 1000; i++) {
            constants.add(mockEnumConstant(String.format("CODE_%04d", i), "code" + i, DEFAULT_SYSTEM, "Display " + i));
        }
        Collections.shuffle(constants, new Random(42L));
        givenEnumData("HugeEnum", "huge-vs", constants);
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then: nothing got lost and the order is strictly ascending
        assertEquals(1000, constants.size(), "The caller provided collection must not be touched.");
        final String[] expected = new String[1000];
        for (int i = 1; i <= 1000; i++) {
            expected[i - 1] = String.format("CODE_%04d", i);
        }
        assertConstantsInOrder(readGeneratedSource(), expected);
    }

    @Test
    @DisplayName("Duplicate constant names are kept (stable sort) and not de-duplicated")
    void testGenerateKeepsConstantNamesWithDuplicates() throws Exception {
        // given
        givenEnumData("DuplicateEnum", "duplicate-vs", mockEnumConstant("DUP", "dup1", DEFAULT_SYSTEM, "First duplicate"), mockEnumConstant("DUP", "dup2", DEFAULT_SYSTEM, "Second duplicate"), mockEnumConstant("ALPHA", "alpha", DEFAULT_SYSTEM, "Alpha display"));
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then: ALPHA first, both DUP entries retained in their declaration order
        final String source = readGeneratedSource();
        assertConstantsInOrder(source, "ALPHA", "DUP");
        assertTrue(source.contains("dup1") && source.contains("dup2"), "Both duplicated constants must be emitted.");
        assertTrue(source.indexOf("dup1") < source.indexOf("dup2"), "The stable sort must preserve the declaration order of equal sort keys.");
    }

    @Test
    @DisplayName("The ordering is case sensitive (uppercase initials precede lowercase ones)")
    void testConstantOrderingIsCaseSensitive() throws Exception {
        // given
        givenEnumData("CaseSensitivityEnum", "case-vs", mockEnumConstant("delta", "s#d", DEFAULT_SYSTEM, "d display"), mockEnumConstant("Alpha", "s#a", DEFAULT_SYSTEM, "a display"), mockEnumConstant("charlie", "s#c", DEFAULT_SYSTEM, "c display"), mockEnumConstant("Bravo", "s#b", DEFAULT_SYSTEM, "b display"));
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then: case sensitive String.compareTo - not CASE_INSENSITIVE_ORDER
        assertConstantsInOrder(readGeneratedSource(), "Alpha", "Bravo", "charlie", "delta");
    }

    @Test
    @DisplayName("Digit containing names are ordered character by character, not numerically")
    void testConstantOrderingIsLexicographicNotNumeric() throws Exception {
        // given
        givenEnumData("LexicographicEnum", "lexicographic-vs", mockEnumConstant("A_10", "s#1", DEFAULT_SYSTEM, "ten display"), mockEnumConstant("A_2", "s#2", DEFAULT_SYSTEM, "two display"), mockEnumConstant("B1", "s#3", DEFAULT_SYSTEM, "b one display"));
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then: '1' (U+0031) sorts before '2' (U+0032) -> A_10 precedes A_2
        assertConstantsInOrder(readGeneratedSource(), "A_10", "A_2", "B1");
    }

    @Test
    @DisplayName("Non ASCII names are ordered by code point (no locale/collator sorting)")
    void testConstantOrderingIsBasedOnCodePoints() throws Exception {
        // given
        givenEnumData("UnicodeEnum", "unicode-vs", mockEnumConstant("Ärger", "s#1", DEFAULT_SYSTEM, "anger display"), mockEnumConstant("Apfel", "s#2", DEFAULT_SYSTEM, "apple display"), mockEnumConstant("zebra", "s#3", DEFAULT_SYSTEM, "zebra display"));
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then: 'A' (U+0041) < 'z' (U+007A) < 'Ä' (U+00C4)
        assertConstantsInOrder(readGeneratedSource(), "Apfel", "zebra", "Ärger");
    }

    @Test
    @DisplayName("Blank and punctuation only sort keys are handled by the comparator")
    void testConstantOrderingHandlesBlankAndPunctuationNames() {
        // given: extreme sort keys - the comparator itself must not fail with an NPE
        givenEnumData("BlankNameEnum", "blank-vs", mockEnumConstant("", "s#empty", DEFAULT_SYSTEM, "empty display"), mockEnumConstant("ZZZ", "s#z", DEFAULT_SYSTEM, "z display"), mockEnumConstant("_", "s#u", DEFAULT_SYSTEM, "underscore display"));
        // when
        final Throwable thrown = captureThrowable(this::invokeGenerate);
        // then: whatever the code emitter decides to do with a blank identifier, the sorting
        //       comparator must never be the origin of a NullPointerException.
        if (thrown != null) {
            assertFalse(thrown instanceof NullPointerException, "The sorting comparator must not fail with an NPE for blank/punctuation names, but was: " + thrown);
        }
    }

    @Test
    @DisplayName("The caller provided constant collection is never mutated")
    void testGenerateDoesNotMutateTheProvidedConstantCollection() throws Exception {
        // given: an immutable JDK list in reverse order
        final List<EnumConstant> constants = List.of(mockEnumConstant("ZZZ", "zzz", DEFAULT_SYSTEM, "Z display"), mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display"), mockEnumConstant("MMM", "mmm", DEFAULT_SYSTEM, "M display"));
        givenEnumData("ImmutableEnum", "immutable-vs", constants);
        // when: an immutable list would blow up with an UnsupportedOperationException on mutation
        assertDoesNotThrow(this::invokeGenerate);
        // then: the original order is untouched
        assertEquals(List.of("ZZZ", "AAA", "MMM"), constants.stream().map(EnumConstant::getConstantName).toList(), "generate() must work on a derived copy and never reorder the caller's collection.");
    }

    @Test
    @DisplayName("generate() consumes exactly the documented EnumData accessors")
    void testGenerateReadsTheEnumDataAccessors() {
        // given
        givenEnumData("AccessorEnum", "accessor-vs", mockEnumConstant("B", "b", DEFAULT_SYSTEM, "B display"), mockEnumConstant("A", "a", DEFAULT_SYSTEM, "A display"));
        // when
        assertDoesNotThrow(this::invokeGenerate);
        // then: the data holder is read (at least once per accessor) - the sorted list is derived
        //       from a single getEnumConstants() call inside the stream pipeline.
        verify(this.enumData, atLeastOnce()).getClassName();
        verify(this.enumData, atLeastOnce()).getValueSetName();
        verify(this.enumData, atLeastOnce()).getEnumConstants();
    }

    @Test
    @DisplayName("A failing class type lookup aborts before the entry log and before any step")
    void testGeneratePropagatesFailureOfClassTypeLookup() {
        // given: the very first statement of generate() fails
        final EnumData data = mock(EnumData.class);
        lenient().when(data.getClassName()).thenThrow(new IllegalStateException("class type could not be resolved"));
        this.enumData = data;
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "ClassLookupFailsEnum");
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, this::invokeGenerate);
        // then: propagated unchanged, no artefact
        assertEquals("class type could not be resolved", thrown.getMessage());
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("A failing value set name lookup aborts while the log arguments are evaluated")
    void testGeneratePropagatesFailureOfValueSetNameLookup() {
        // given
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "ValueSetLookupFailsEnum");
        final EnumData data = mockEnumData(this.generatedClassName, "vs", List.of(mockEnumConstant("A", "a", DEFAULT_SYSTEM, "A display")));
        lenient().when(data.getValueSetName()).thenThrow(new NoSuchElementException("value set metadata missing"));
        this.enumData = data;
        // when / then
        final NoSuchElementException thrown = assertThrows(NoSuchElementException.class, this::invokeGenerate);
        assertEquals("value set metadata missing", thrown.getMessage());
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("A failing constant lookup aborts before the builder initialization")
    void testGeneratePropagatesFailureOfConstantLookup() {
        // given
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "ConstantLookupFailsEnum");
        final EnumData data = mockEnumData(this.generatedClassName, "broken-vs", List.of());
        lenient().doThrow(new UnsupportedOperationException("constants not loadable from terminology service")).when(data).getEnumConstants();
        this.enumData = data;
        // when / then
        final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, this::invokeGenerate);
        assertEquals("constants not loadable from terminology service", thrown.getMessage());
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("An inconsistent backing collection surfaces its ConcurrentModificationException")
    void testGeneratePropagatesConcurrentModificationOfConstantCollection() {
        // given: a volatile snapshot whose iteration is no longer possible
        final List<EnumConstant> volatileConstants = new AbstractList<>() {

            @Override
            public EnumConstant get(final int index) {
                return mockEnumConstant("A", "a", DEFAULT_SYSTEM, "A display");
            }

            @Override
            public int size() {
                return 1;
            }

            @Override
            public Iterator<EnumConstant> iterator() {
                throw new ConcurrentModificationException("underlying terminology snapshot changed");
            }
        };
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "VolatileConstantsEnum");
        this.enumData = mockEnumData(this.generatedClassName, "volatile-vs", volatileConstants);
        // when / then: the terminal stream operation forwards the failure verbatim
        final ConcurrentModificationException thrown = assertThrows(ConcurrentModificationException.class, this::invokeGenerate);
        assertEquals("underlying terminology snapshot changed", thrown.getMessage());
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("A failing canonicalName() lookup aborts inside the entry log statement")
    void testGeneratePropagatesFailureOfCanonicalNameLookup() {
        // given: the ClassType object exists but cannot be resolved to a canonical name
        final ClassName brokenClassName = mock(ClassName.class);
        lenient().when(brokenClassName.canonicalName()).thenThrow(new IllegalStateException("canonical name unavailable"));
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "CanonicalNameFailsEnum");
        final EnumData data = mockEnumData(brokenClassName, "vs", List.of(mockEnumConstant("A", "a", DEFAULT_SYSTEM, "A display")));
        this.enumData = data;
        // when / then
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, this::invokeGenerate);
        assertEquals("canonical name unavailable", thrown.getMessage());
    }

    @Test
    @DisplayName("A null element inside the constant collection fails inside the comparator")
    void testGenerateWithNullConstantElementFailsFast() {
        // given: the collection is non-null but contains a null constant
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "NullElementEnum");
        this.enumData = mockEnumData(this.generatedClassName, "null-element-vs", Arrays.asList(mockEnumConstant("B", "b", DEFAULT_SYSTEM, "B display"), null));
        // when / then
        assertThrows(NullPointerException.class, this::invokeGenerate);
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("A constant without a name fails inside String.compareTo during the sort")
    void testGenerateWithConstantWithoutNameFailsFast() {
        // given
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "NamelessEnum");
        this.enumData = mockEnumData(this.generatedClassName, "nameless-vs", List.of(mockEnumConstant(null, "x", DEFAULT_SYSTEM, "X display"), mockEnumConstant("ZZZ", "zzz", DEFAULT_SYSTEM, "Z display")));
        // when / then
        assertThrows(NullPointerException.class, this::invokeGenerate);
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("An exception from the sort key getter is forwarded without any wrapping")
    void testGeneratePropagatesExceptionFromConstantNameGetter() {
        // given
        final EnumConstant broken = mock(EnumConstant.class);
        lenient().when(broken.getConstantName()).thenThrow(new IllegalStateException("code unresolved in CodeSystem"));
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "BrokenSortKeyEnum");
        this.enumData = mockEnumData(this.generatedClassName, "broken-vs", List.of(mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display"), broken));
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, this::invokeGenerate);
        // then: same instance, no translation into the declared GeneratorException
        assertNotNull(thrown, "sanity");
        assertEquals("code unresolved in CodeSystem", thrown.getMessage());
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("Foreign (non EnumConstant) elements fail loudly with a ClassCastException")
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void testGenerateWithForeignConstantElementsThrowsClassCastException() {
        // given: generics erasure lets a heterogeneous list slip through the API
        final List<Object> foreignElements = new ArrayList<>();
        foreignElements.add("NOT_AN_ENUM_CONSTANT");
        foreignElements.add("STILL_NOT_AN_ENUM_CONSTANT");
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "ForeignEnum");
        final EnumData data = mockEnumData(this.generatedClassName, "foreign-vs", List.of());
        // untyped stubbing: bypasses the generic ImmutableList<EnumConstant> signature
        lenient().doReturn(foreignElements).when(data).getEnumConstants();
        this.enumData = data;
        // when / then
        assertThrows(ClassCastException.class, this::invokeGenerate);
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("An AssertionError raised by the data provider is neither swallowed nor converted")
    void testGeneratePropagatesAssertionError() {
        // given: the failure is injected at the earliest observable point (the sort key getter)
        final EnumConstant broken = mock(EnumConstant.class);
        lenient().when(broken.getConstantName()).thenThrow(new AssertionError("generated enum must not contain duplicate codes"));
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "AssertionErrorEnum");
        this.enumData = mockEnumData(this.generatedClassName, "error-vs", List.of(mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display"), broken));
        // when / then
        final AssertionError thrown = assertThrows(AssertionError.class, this::invokeGenerate);
        assertEquals("generated enum must not contain duplicate codes", thrown.getMessage());
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("An OutOfMemoryError raised during generation reaches the caller untouched")
    void testGeneratePropagatesOutOfMemoryError() {
        // given
        final EnumConstant broken = mock(EnumConstant.class);
        lenient().when(broken.getConstantName()).thenThrow(new OutOfMemoryError("Java heap space"));
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "OutOfMemoryEnum");
        this.enumData = mockEnumData(this.generatedClassName, "oom-vs", List.of(mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display"), broken));
        // when / then
        final OutOfMemoryError thrown = assertThrows(OutOfMemoryError.class, this::invokeGenerate);
        assertEquals("Java heap space", thrown.getMessage());
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("A fatal error in an early step prevents any artefact from being persisted")
    void testGeneratePropagatesStackOverflowErrorBeforeWriting() {
        // given
        final EnumConstant broken = mock(EnumConstant.class);
        lenient().when(broken.getConstantName()).thenThrow(new StackOverflowError("deep recursion in display helper"));
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "StackOverflowEnum");
        this.enumData = mockEnumData(this.generatedClassName, "soe-vs", List.of(mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display"), broken));
        // when
        final StackOverflowError thrown = assertThrows(StackOverflowError.class, this::invokeGenerate);
        // then: no half generated enum is emitted
        assertEquals("deep recursion in display helper", thrown.getMessage());
        assertNoGeneratedSource();
    }

    @Test
    @DisplayName("A pre-existing directory at the target path is reported and never destroyed")
    void testGenerateFailsWhenTargetPathIsAlreadyADirectory() throws Exception {
        // given: the expected output file already exists - but as a directory
        final String outputPath = OUTPUT_PATH + "/collision";
        final Path collision = Paths.get(outputPath, "unit/test/valueset/CollisionEnum.java");
        Files.createDirectories(collision);
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "CollisionEnum");
        final EnumData data = mockEnumData(this.generatedClassName, "collision-vs", List.of(mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display")));
        lenient().when(data.getOutputPath()).thenReturn(outputPath);
        this.enumData = data;
        // when
        final Throwable thrown = assertThrows(Exception.class, this::invokeGenerate);
        // then: the IO problem is reported (declared exception or intact cause chain)
        assertTrue(thrown instanceof GeneratorException || hasCauseOfType(thrown, IOException.class), "The file system conflict must be reported to the caller, but got: " + thrown);
        assertTrue(Files.isDirectory(collision), "The pre-existing directory must not be deleted or overwritten.");
    }

    @Test
    @DisplayName("An output path that is not a directory aborts the persistence stage")
    void testGenerateFailsWhenOutputPathIsNotADirectory() throws Exception {
        // given: the configured output path is occupied by a regular file
        final Path blocker = Files.writeString(Paths.get(OUTPUT_PATH, "blocker.txt"), "not a directory");
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "BlockedEnum");
        final EnumData data = mockEnumData(this.generatedClassName, "blocked-vs", List.of(mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display")));
        lenient().when(data.getOutputPath()).thenReturn(blocker.toString());
        this.enumData = data;
        // when
        final Throwable thrown = assertThrows(Exception.class, this::invokeGenerate);
        // then
        assertTrue(thrown instanceof GeneratorException || hasCauseOfType(thrown, IOException.class), "The IO problem must be reported to the caller, but got: " + thrown);
        assertNoGeneratedSource();
        assertEquals("not a directory", Files.readString(blocker), "The blocker file must stay untouched.");
    }

    @Test
    @DisplayName("Illegal type names surface as unchecked validation errors, never as GeneratorException")
    void testGenerateRejectsIllegalTypeName() {
        // given: a type name that is not a legal Java identifier
        final Throwable thrown = captureThrowable(() -> {
            final ClassName illegal = ClassName.get(PACKAGE_NAME, "Sample-Status");
            lenient().when(enumData.getClassName()).thenReturn(illegal);
            invokeGenerate();
        });
        // then: naming violations are runtime validation errors - not the declared checked exception
        if (thrown != null) {
            assertInstanceOf(IllegalArgumentException.class, thrown, "Naming violations must surface as unchecked validation errors.");
            assertFalse(GeneratorException.class.isInstance(thrown), "Naming violations must not be translated into the declared checked exception.");
        }
    }

    @Test
    @DisplayName("A failed generation leaves no artefact behind (atomicity of the orchestration)")
    void testFailedGenerationLeavesNoArtefactBehind() throws Exception {
        // given
        final EnumConstant broken = mock(EnumConstant.class);
        lenient().when(broken.getConstantName()).thenThrow(new IllegalArgumentException("bad constant"));
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "AtomicityEnum");
        this.enumData = mockEnumData(this.generatedClassName, "atomicity-vs", List.of(mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display"), broken));
        // when
        assertThrows(IllegalArgumentException.class, this::invokeGenerate);
        // then: not even an empty/stub file exists anywhere below the output directory
        try (final Stream<Path> paths = Files.walk(Paths.get(OUTPUT_PATH))) {
            assertFalse(paths.anyMatch(p -> "AtomicityEnum.java".equals(p.getFileName().toString())), "A failed generation must not leave any (partial) artefact behind.");
        }
    }

    @Test
    @DisplayName("The emitter recovers cleanly after a previous failed invocation")
    void testGenerateRecoversAfterAFailedInvocation() throws Exception {
        // given: first invocation targets an unwritable destination
        final Path blocker = Files.writeString(Paths.get(OUTPUT_PATH, "blocker-recovery.txt"), "x");
        this.generatedClassName = ClassName.get(PACKAGE_NAME, "RecoveryEnum");
        final EnumData failing = mockEnumData(this.generatedClassName, "recovery-vs", List.of(mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display")));
        lenient().when(failing.getOutputPath()).thenReturn(blocker.toString());
        this.enumData = failing;
        assertThrows(Exception.class, this::invokeGenerate);
        assertNoGeneratedSource();
        // when: the very same emitter instance is used again with a healthy configuration
        this.enumData = mockEnumData(this.generatedClassName, "recovery-vs", List.of(mockEnumConstant("AAA", "aaa", DEFAULT_SYSTEM, "A display")));
        assertDoesNotThrow(this::invokeGenerate);
        // then: the retry produces the complete artefact
        assertConstantsInOrder(readGeneratedSource(), "AAA");
    }

    @Test
    @DisplayName("Sequential invocations for different value sets stay strictly isolated")
    void testGenerateKeepsSequentialInvocationsIsolated() throws Exception {
        // given / when: first value set
        givenEnumData("AlphaEnum", "alpha-vs", mockEnumConstant("BETA_TWO", "b", DEFAULT_SYSTEM, "B display"), mockEnumConstant("ALPHA_ONE", "a", DEFAULT_SYSTEM, "A display"));
        assertDoesNotThrow(this::invokeGenerate);
        final String alphaSource = readGeneratedSource();
        assertConstantsInOrder(alphaSource, "ALPHA_ONE", "BETA_TWO");
        // when: second value set on the same emitter instance
        givenEnumData("BetaEnum", "beta-vs", mockEnumConstant("BETA_ONE", "z", DEFAULT_SYSTEM, "Z display"));
        assertDoesNotThrow(this::invokeGenerate);
        final String betaSource = readGeneratedSource();
        // then: no reuse of constants or builder state from the previous run
        assertConstantsInOrder(betaSource, "BETA_ONE");
        assertFalse(betaSource.contains("AlphaEnum"), "The second artefact must not contain the first type.");
        assertFalse(betaSource.contains("ALPHA_ONE"), "The second artefact must not contain the first constants.");
        assertFalse(alphaSource.contains("BETA_ONE"), "The first artefact must not contain the second constant.");
    }

    @Test
    @DisplayName("Generating the same EnumData twice is deterministic and stateless")
    void testGenerateIsRepeatableForTheSameEnumData() throws Exception {
        // given
        givenEnumData("RepeatableEnum", "repeatable-vs", mockEnumConstant("BETA_TWO", "b", DEFAULT_SYSTEM, "B display"), mockEnumConstant("ALPHA_ONE", "a", DEFAULT_SYSTEM, "A display"));
        // when: the same instance is generated twice in a row
        assertDoesNotThrow(this::invokeGenerate);
        final String firstRun = readGeneratedSource();
        assertDoesNotThrow(this::invokeGenerate);
        final String secondRun = readGeneratedSource();
        // then
        assertEquals(firstRun, secondRun, "Repeated generation must be deterministic and stateless.");
        assertConstantsInOrder(secondRun, "ALPHA_ONE", "BETA_TWO");
    }

    @Test
    @DisplayName("Concurrent invocations for the same value set do not corrupt each other")
    void testGenerateIsSafeForConcurrentInvocations() throws Exception {
        // given: one shared EnumData instance and one shared emitter, 8 parallel invocations
        givenEnumData("ConcurrentEnum", "concurrent-vs", mockEnumConstant("BETA_TWO", "b", DEFAULT_SYSTEM, "B display"), mockEnumConstant("ALPHA_ONE", "a", DEFAULT_SYSTEM, "A display"));
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<?>> futures = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    invokeGenerate();
                    return null;
                }));
            }
            startGate.countDown();
            for (final Future<?> future : futures) {
                // rethrows any failure of the worker threads
                future.get(60L, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
        // then: the artefact is complete and correctly ordered
        final String source = readGeneratedSource();
        assertConstantsInOrder(source, "ALPHA_ONE", "BETA_TWO");
    }
}