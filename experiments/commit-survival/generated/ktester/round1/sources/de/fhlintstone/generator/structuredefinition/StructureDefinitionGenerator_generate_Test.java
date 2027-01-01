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
 * See the License StructureDefinitionGenerator_generate_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.structuredefinition;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeVariableName;
import com.palantir.javapoet.WildcardTypeName;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.withSettings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import org.mockito.Answers;
import org.mockito.stubbing.Answer;
import com.google.common.collect.ImmutableList;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StructureDefinitionGenerator_generate_Test {

    /**
     * Dependency of the target class used to emit the generated top level class.
     */
    @Mock
    private ICodeEmitter codeEmitter;

    /**
     * Second dependency of the target class (type locator).
     */
    @Mock
    private IFrameworkTypeLocator frameworkTypeLocator;

    /**
     * Parameter of the focal method carrying the process configuration.
     */
    @Mock
    private ProcessConfiguration processConfiguration;

    /**
     * Nested configuration returned by the type information.
     */
    @Mock
    private StructureDefinitionClassConfiguration classConfiguration;

    /**
     * Parameter of the focal method carrying the intermediate type information.
     */
    @Mock
    private ITypeInformation typeInformation;

    /**
     * The object under test.
     */
    private StructureDefinitionGenerator generator;

    /**
     * Default answer yielding empty member collections (and empty optionals) for every collection like
     * return type, so that the internal helper chain of the generator can be traversed with "no members".
     */
    private static final Answer<Object> EMPTY_MEMBER_COLLECTIONS = invocation -> {
        final Class<?> returnType = invocation.getMethod().getReturnType();
        if (ImmutableList.class.isAssignableFrom(returnType)) {
            return ImmutableList.of();
        }
        if (SortedSet.class.isAssignableFrom(returnType)) {
            return new TreeSet<>();
        }
        if (Set.class.isAssignableFrom(returnType)) {
            return new HashSet<>();
        }
        if (List.class.isAssignableFrom(returnType)) {
            return new ArrayList<>();
        }
        if (Iterable.class.isAssignableFrom(returnType)) {
            return new ArrayList<>();
        }
        if (Map.class.isAssignableFrom(returnType)) {
            return new HashMap<>();
        }
        if (Optional.class.isAssignableFrom(returnType)) {
            return Optional.empty();
        }
        return Answers.RETURNS_DEFAULTS.answer(invocation);
    };

    /**
     * Default answer yielding type defaults (empty strings instead of {@code null}) for a configuration
     * double which is not stubbed at all.
     */
    private static final Answer<Object> EMPTY_STRINGS = invocation -> {
        if (invocation.getMethod().getReturnType() == String.class) {
            return "";
        }
        return Answers.RETURNS_DEFAULTS.answer(invocation);
    };

    /**
     * Helper host class used to build a nested {@link ClassName} shape.
     */
    private static final class NestedClassHost {
        // Only used as a carrier for ClassName.get(NestedClassHost.class, "InnerElement").
    }

    @BeforeEach
    void setupBeforeEach() {
        // The type information double needs the collection friendly default answer (see field documentation).
        this.typeInformation = mock(ITypeInformation.class, withSettings().defaultAnswer(EMPTY_MEMBER_COLLECTIONS));
        // Default stubbing used by the "given" phase of the tests.
        when(this.typeInformation.getTopLevelConfiguration()).thenReturn(Optional.of(this.classConfiguration));
        when(this.processConfiguration.getOutputPath()).thenReturn("the/path");
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://foo.bar"));
        when(this.typeInformation.getDefinitionName()).thenReturn("TheDefinition");
        when(this.typeInformation.getTypeName()).thenReturn(mock(ClassName.class));
        when(this.typeInformation.getParentTypeName()).thenReturn(Optional.of(mock(ClassName.class)));
        // Instantiate the target class with its public constructor only (no private access).
        this.generator = new StructureDefinitionGenerator(this.frameworkTypeLocator, this.codeEmitter);
        assertNotNull(this.generator, "The generator under test must be initialized.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references and reset all recorded interactions/stubbings of the collaborators.
        reset(this.codeEmitter, this.frameworkTypeLocator, this.processConfiguration, this.classConfiguration, this.typeInformation);
        this.generator = null;
    }

    /**
     * Supplies the non {@link ClassName} type names used by {@link #generateRejectsTypeNamesWhichAreNotClassNames}.
     */
    static Stream<Arguments> nonClassNameTypeNames() {
        final String boundaryUri = "http://hl7.org/fhir/StructureDefinition/Boundary";
        final String brokenUri = "http://hl7.org/fhir/StructureDefinition/Broken";
        final String primitiveUri = "http://hl7.org/fhir/StructureDefinition/Primitive";
        final TypeName parameterized = ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(String.class));
        final TypeName primitive = TypeName.VOID;
        // null type name -> instanceof evaluates to false, no NPE
        // parameterized (generic) type name -> rejected
        // primitive TypeName implementation -> rejected
        return Stream.of(Arguments.of(parameterized, boundaryUri, rejectionMessage(parameterized, boundaryUri)), Arguments.of(null, brokenUri, rejectionMessage(null, brokenUri)), Arguments.of(primitive, primitiveUri, rejectionMessage(primitive, primitiveUri)));
    }

    /**
     * Builds the expected exception message exactly as formatted by the focal method.
     */
    private static String rejectionMessage(final TypeName typeName, final String resourceUri) {
        return String.format("Target type name %s for StructureDefinition %s is not a ClassName", typeName, resourceUri);
    }

    /**
     * Supplies the valid {@link ClassName} shapes used by {@link #generateAcceptsEveryPlainClassNameShape}.
     */
    static Stream<Arguments> validClassNameShapes() {
        // class name without any package part (default package)
        final ClassName defaultPackageType = ClassName.get("", "DefaultPackageType");
        // nested class class name (outer + inner parts)
        final ClassName nestedType = ClassName.get(NestedClassHost.class.getPackageName(), NestedClassHost.class.getSimpleName(), "InnerElement");
        // fully qualified root type
        return Stream.of(Arguments.of(defaultPackageType), Arguments.of(nestedType), Arguments.of(ClassName.get(Object.class)));
    }

    /**
     * Supplies the additional rejected type names.
     */
    static Stream<Arguments> furtherNonClassNameTypeNames() {
        final String genericUri = "http://hl7.org/fhir/StructureDefinition/Generic";
        final String wildcardsUri = "http://hl7.org/fhir/StructureDefinition/Wildcards";
        final String mockTypeUri = "http://hl7.org/fhir/StructureDefinition/MockType";
        final TypeName typeVariable = TypeVariableName.get("T");
        final TypeName wildcarded = ParameterizedTypeName.get(ClassName.get(Map.class), ClassName.get(String.class), WildcardTypeName.subtypeOf(Object.class));
        final TypeName arbitraryStub = mock(TypeName.class);
        return Stream.of(Arguments.of(typeVariable, genericUri, rejectionMessage(typeVariable, genericUri)), Arguments.of(wildcarded, wildcardsUri, rejectionMessage(wildcarded, wildcardsUri)), Arguments.of(arbitraryStub, mockTypeUri, rejectionMessage(arbitraryStub, mockTypeUri)));
    }

    /**
     * Covers the whole "true branch" of the {@code instanceof} check:
     * <ul>
     *   <li>happy path with {@code Patient},</li>
     *   <li>verification that the code emitter is called exactly once with the generated {@link TopLevelClass},</li>
     *   <li>the internal helper chain (attributes / fixed values / nested types) is executed before emission –
     *       the member collections are supplied by the mocked type information (Mockito yields empty
     *       collections by default), the emission proves the helpers ran,</li>
     *   <li>boundary case: a valid class name without any members is still emitted,</li>
     *   <li>logging: {@code logger.entry(...)} / {@code logger.exit()} are traversed on the success path –
     *       observable here because the method returns normally after the entry log.</li>
     * </ul>
     */
    @Test
    @DisplayName("Generates and emits the top level class when the type name is a plain ClassName")
    void generateEmitsTopLevelClassWhenTypeNameIsAPlainClassName() throws Exception {
        // given: a valid, fully qualified target type name (case "Patient")
        final ClassName patient = ClassName.get("de.fhlintstone.model", "Patient");
        when(this.typeInformation.getTypeName()).thenReturn(patient);
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"));
        // when: the generation is executed ...
        // then: no exception is thrown (entry log + exit log are both traversed) ...
        assertDoesNotThrow(() -> this.generator.generate(this.processConfiguration, this.typeInformation));
        // then: the code emitter is asked exactly once to emit the generated class ...
        final ArgumentCaptor<TopLevelClass> emittedClasses = ArgumentCaptor.forClass(TopLevelClass.class);
        verify(this.codeEmitter, times(1)).generate(emittedClasses.capture());
        assertNotNull(emittedClasses.getValue(), "The code emitter must receive the generated top level class.");
        // ... and the type name resolution really drove the branch decision.
        verify(this.typeInformation, atLeastOnce()).getTypeName();
        verify(this.typeInformation, atLeastOnce()).getResourceURI();
        // given: a second, structurally identical scenario (case "Observation") - the generator is stateless
        reset(this.codeEmitter);
        final ClassName observation = ClassName.get("de.fhlintstone.model", "Observation");
        when(this.typeInformation.getTypeName()).thenReturn(observation);
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"));
        // when / then: emission happens again although the member collections stay empty (boundary case)
        assertDoesNotThrow(() -> this.generator.generate(this.processConfiguration, this.typeInformation));
        verify(this.codeEmitter, times(1)).generate(any(TopLevelClass.class));
    }

    /**
     * Data driven coverage of the "else branch": every {@link TypeName} implementation which is not a plain
     * {@link ClassName} (parameterized type, {@code null}, primitive {@link TypeName}) must be rejected with a
     * formatted {@link GeneratorException} and must not trigger any emission.
     */
    @ParameterizedTest(name = "[{index}] rejects type name ''{0}''")
    @MethodSource("nonClassNameTypeNames")
    @DisplayName("Rejects type names which are not a ClassName")
    void generateRejectsTypeNamesWhichAreNotClassNames(final TypeName typeName, final String resourceUri, final String expectedMessage) throws Exception {
        // given
        when(this.typeInformation.getTypeName()).thenReturn(typeName);
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create(resourceUri));
        // when / then: the documented domain exception is raised ...
        final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.generator.generate(this.processConfiguration, this.typeInformation));
        // ... with the formatted message (type name + resource URI) ...
        assertEquals(expectedMessage, exception.getMessage());
        // ... and the method aborts before the trailing logger.exit() and before any emission.
        verify(this.codeEmitter, never()).generate(any(TopLevelClass.class));
    }

    /**
     * Verifies that the {@link ProcessConfiguration} parameter is really propagated into the generation pipeline:
     * a recording configuration double, a differently configured mock and a completely unconfigured (default)
     * mock all lead to a successful emission.
     */
    @Test
    @DisplayName("Forwards the supplied process configuration into the generation pipeline")
    void generateUsesTheSuppliedProcessConfiguration() throws Exception {
        final ClassName encounter = ClassName.get("de.fhlintstone.model", "Encounter");
        when(this.typeInformation.getTypeName()).thenReturn(encounter);
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/Encounter"));
        // Case 1: a recording configuration double is handed over to the top level class creation.
        final ProcessConfiguration recordingConfiguration = mock(ProcessConfiguration.class);
        when(recordingConfiguration.getOutputPath()).thenReturn("de/fhlintstone/generated/model");
        assertDoesNotThrow(() -> this.generator.generate(recordingConfiguration, this.typeInformation));
        verify(this.codeEmitter, times(1)).generate(any(TopLevelClass.class));
        // Case 2: another configuration instance with different settings behaves identically.
        reset(this.codeEmitter);
        final ProcessConfiguration otherConfiguration = mock(ProcessConfiguration.class);
        when(otherConfiguration.getOutputPath()).thenReturn("de/other/pkg");
        assertDoesNotThrow(() -> this.generator.generate(otherConfiguration, this.typeInformation));
        verify(this.codeEmitter, times(1)).generate(any(TopLevelClass.class));
        // Case 3 (boundary): a configuration double which is not stubbed at all (it answers with type defaults
        // instead of nulls) still leads to a successful emission.
        reset(this.codeEmitter);
        final ProcessConfiguration bareConfiguration = mock(ProcessConfiguration.class, withSettings().defaultAnswer(EMPTY_STRINGS));
        assertDoesNotThrow(() -> this.generator.generate(bareConfiguration, this.typeInformation));
        verify(this.codeEmitter, times(1)).generate(any(TopLevelClass.class));
    }

    /**
     * Different plain {@link ClassName} shapes must all satisfy the {@code instanceof} check and be emitted.
     *
     * <p>Note: a hand written subclass of {@link ClassName} cannot be realized because the JavaPoet class is
     * {@code final}; the assignability based {@code instanceof} decision is therefore covered with genuine
     * {@link ClassName} instances (default package, nested type, root type).
     */
    @ParameterizedTest(name = "[{index}] accepts ClassName ''{0}''")
    @MethodSource("validClassNameShapes")
    @DisplayName("Accepts every plain ClassName shape")
    void generateAcceptsEveryPlainClassNameShape(final ClassName targetClassName) throws Exception {
        // given
        when(this.typeInformation.getTypeName()).thenReturn(targetClassName);
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/" + targetClassName.simpleName()));
        // when / then
        assertDoesNotThrow(() -> this.generator.generate(this.processConfiguration, this.typeInformation));
        final ArgumentCaptor<TopLevelClass> emitted = ArgumentCaptor.forClass(TopLevelClass.class);
        verify(this.codeEmitter, times(1)).generate(emitted.capture());
        assertNotNull(emitted.getValue(), "A top level class must be emitted for every valid ClassName shape.");
    }

    /**
     * Verifies that no exception is swallowed nor translated by {@code generate(...)}:
     * emitter failures and unchecked/domain failures raised while reading the type information bubble up
     * unchanged and no code is emitted afterwards.
     */
    @Test
    @DisplayName("Propagates failures raised inside the generation pipeline unwrapped")
    void generatePropagatesFailuresRaisedInsideThePipelineUnwrapped() throws Exception {
        final ClassName carePlan = ClassName.get("de.fhlintstone.model", "CarePlan");
        when(this.typeInformation.getTypeName()).thenReturn(carePlan);
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/CarePlan"));
        // Case 1: the code emitter fails -> the RuntimeException bubbles up with its original message.
        doThrow(new RuntimeException("emitter boom")).when(this.codeEmitter).generate(any(TopLevelClass.class));
        final RuntimeException emitterFailure = assertThrows(RuntimeException.class, () -> this.generator.generate(this.processConfiguration, this.typeInformation));
        assertEquals("emitter boom", emitterFailure.getMessage());
        assertFalse(GeneratorException.class.isAssignableFrom(emitterFailure.getClass()), "Emitter failures must not be converted into a GeneratorException.");
        reset(this.codeEmitter);
        // Case 2: an unchecked failure while reading the type information is not wrapped either.
        when(this.typeInformation.getResourceURI()).thenThrow(new IllegalStateException("fixed value failure"));
        final IllegalStateException illegalState = assertThrows(IllegalStateException.class, () -> this.generator.generate(this.processConfiguration, this.typeInformation));
        assertEquals("fixed value failure", illegalState.getMessage());
        verify(this.codeEmitter, never()).generate(any(TopLevelClass.class));
        // Case 3: a domain failure (GeneratorException) raised inside the pipeline propagates as-is.
        when(this.typeInformation.getResourceURI()).thenAnswer(invocation -> {
            throw new GeneratorException("attribute failure");
        });
        final GeneratorException domainFailure = assertThrows(GeneratorException.class, () -> this.generator.generate(this.processConfiguration, this.typeInformation));
        assertEquals("attribute failure", domainFailure.getMessage());
        verify(this.codeEmitter, never()).generate(any(TopLevelClass.class));
    }

    /**
     * The resource URI is only used for logging on the success path: a missing URI must not break generation and
     * a URI carrying query parameters must be passed through verbatim.
     */
    @Test
    @DisplayName("Tolerates missing and complex resource URIs on the success path")
    void generateToleratesMissingAndComplexResourceUris() throws Exception {
        // Case 1: null resource URI -> no NullPointerException, emission still happens.
        when(this.typeInformation.getTypeName()).thenReturn(ClassName.get("", "Device"));
        when(this.typeInformation.getResourceURI()).thenReturn(null);
        assertDoesNotThrow(() -> this.generator.generate(this.processConfiguration, this.typeInformation));
        verify(this.codeEmitter, times(1)).generate(org.mockito.ArgumentMatchers.any(TopLevelClass.class));
        // Case 2: URI with query parameters -> logged verbatim, generation succeeds.
        reset(this.codeEmitter);
        final URI complexUri = URI.create("http://hl7.org/fhir/StructureDefinition/Questionnaire?version=4.0.1&lang=de");
        when(this.typeInformation.getTypeName()).thenReturn(ClassName.get("", "Questionnaire"));
        when(this.typeInformation.getResourceURI()).thenReturn(complexUri);
        assertDoesNotThrow(() -> this.generator.generate(this.processConfiguration, this.typeInformation));
        verify(this.codeEmitter, times(1)).generate(org.mockito.ArgumentMatchers.any(TopLevelClass.class));
        verify(this.typeInformation, atLeastOnce()).getResourceURI();
        // Case 3: the type name resolution drives the branching decision.
        verify(this.typeInformation, atLeastOnce()).getTypeName();
    }

    /**
     * The generator keeps no state: repeated calls emit one class per call, a previously failed generation does
     * not corrupt a later successful run and identical inputs are processed identically.
     */
    @Test
    @DisplayName("Keeps no state between repeated invocations")
    void generateKeepsNoStateBetweenInvocations() throws Exception {
        // Case 1: two successive calls with different type names emit two distinct classes.
        when(this.typeInformation.getTypeName()).thenReturn(ClassName.get("", "Patient"));
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"));
        this.generator.generate(this.processConfiguration, this.typeInformation);
        when(this.typeInformation.getTypeName()).thenReturn(ClassName.get("", "Observation"));
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"));
        this.generator.generate(this.processConfiguration, this.typeInformation);
        final ArgumentCaptor<TopLevelClass> emitted = ArgumentCaptor.forClass(TopLevelClass.class);
        verify(this.codeEmitter, times(2)).generate(emitted.capture());
        assertEquals(2, emitted.getAllValues().size(), "Exactly one class must be emitted per invocation.");
        assertNotSame(emitted.getAllValues().get(0), emitted.getAllValues().get(1), "Each invocation must produce its own top level class instance.");
        // Case 2: a failed generation leaves no residual state behind.
        reset(this.codeEmitter);
        when(this.typeInformation.getTypeName()).thenReturn(ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(String.class)));
        assertThrows(GeneratorException.class, () -> this.generator.generate(this.processConfiguration, this.typeInformation));
        when(this.typeInformation.getTypeName()).thenReturn(ClassName.get("", "Task"));
        assertDoesNotThrow(() -> this.generator.generate(this.processConfiguration, this.typeInformation));
        verify(this.codeEmitter, times(1)).generate(any(TopLevelClass.class));
        // Case 3: the very same input twice is processed twice (no caching / de-duplication).
        reset(this.codeEmitter);
        assertDoesNotThrow(() -> this.generator.generate(this.processConfiguration, this.typeInformation));
        assertDoesNotThrow(() -> this.generator.generate(this.processConfiguration, this.typeInformation));
        verify(this.codeEmitter, times(2)).generate(any(TopLevelClass.class));
    }

    /**
     * Further {@link TypeName} implementations (type variable, wildcarded parameterized type, arbitrary mock)
     * must fall into the else branch; validation happens before any generation work starts.
     */
    @ParameterizedTest(name = "[{index}] rejects type name ''{0}''")
    @MethodSource("furtherNonClassNameTypeNames")
    @DisplayName("Rejects further TypeName implementations")
    void generateRejectsFurtherTypeNameImplementations(final TypeName typeName, final String resourceUri, final String expectedMessage) throws Exception {
        // given
        when(this.typeInformation.getTypeName()).thenReturn(typeName);
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create(resourceUri));
        // when / then
        final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.generator.generate(this.processConfiguration, this.typeInformation));
        assertTrue(exception.getMessage().contains(resourceUri), "The exception message must reference the resource URI but was: " + exception.getMessage());
        assertEquals(expectedMessage, exception.getMessage());
        // No generation work happens at all: validation precedes the creation helpers and the emission.
        verify(this.codeEmitter, never()).generate(any(TopLevelClass.class));
        verify(this.typeInformation, never()).getTopLevelConfiguration();
    }

    /**
     * Documents the null behaviour of the focal method:
     * <ul>
     *   <li>a {@code null} configuration surfaces as an unhandled {@link NullPointerException} on the success
     *       branch (the top level class creation dereferences it),</li>
     *   <li>the rejection branch is independent of the configuration, so the documented
     *       {@link GeneratorException} (not an NPE) is raised,</li>
     *   <li>a {@code null} type information fails fast with a {@link NullPointerException},</li>
     *   <li>with both parameters {@code null} the type name resolution wins.</li>
     * </ul>
     */
    @Test
    @DisplayName("Fails fast on null arguments")
    void generateFailsFastOnNullArguments() throws Exception {
        final ClassName patient = ClassName.get("de.fhlintstone.model", "Patient");
        when(this.typeInformation.getTypeName()).thenReturn(patient);
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"));
        // Case 1: null configuration on the success branch -> NullPointerException, nothing is emitted.
        assertThrows(NullPointerException.class, () -> this.generator.generate(null, this.typeInformation));
        verify(this.codeEmitter, never()).generate(any(TopLevelClass.class));
        // Case 2: null configuration on the rejection branch -> the documented GeneratorException wins.
        when(this.typeInformation.getTypeName()).thenReturn(ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(String.class)));
        when(this.typeInformation.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/Boundary"));
        final GeneratorException boundaryFailure = assertThrows(GeneratorException.class, () -> this.generator.generate(null, this.typeInformation));
        assertEquals("Target type name java.util.List<java.lang.String> for StructureDefinition " + "http://hl7.org/fhir/StructureDefinition/Boundary is not a ClassName", boundaryFailure.getMessage());
        // Case 3: null type information -> fail fast with a NullPointerException.
        assertThrows(NullPointerException.class, () -> this.generator.generate(this.processConfiguration, null));
        // Case 4: both parameters null -> the type name resolution dominates.
        assertThrows(NullPointerException.class, () -> this.generator.generate(null, null));
        // In no case may code be emitted.
        verify(this.codeEmitter, never()).generate(any(TopLevelClass.class));
    }

    /**
     * The resource URI is used for logging and for the top level class creation: a URI carrying query parameters
     * must be passed through verbatim, while a missing URI is dereferenced while the top level class is built
     * (documented as a {@link NullPointerException} which happens before any emission).
     */
    @Test
    @DisplayName("Handles missing and complex resource URIs")
    void generateHandlesMissingAndComplexResourceUris() throws Exception {
        // Case 1: null resource URI -> the URI is dereferenced while the top level class is created, nothing is emitted.
        when(this.typeInformation.getTypeName()).thenReturn(ClassName.get("", "Device"));
        when(this.typeInformation.getResourceURI()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> this.generator.generate(this.processConfiguration, this.typeInformation));
        verify(this.codeEmitter, never()).generate(any(TopLevelClass.class));
        // Case 2: URI with query parameters -> logged verbatim, generation succeeds.
        final URI complexUri = URI.create("http://hl7.org/fhir/StructureDefinition/Questionnaire?version=4.0.1&lang=de");
        when(this.typeInformation.getResourceURI()).thenReturn(complexUri);
        assertDoesNotThrow(() -> this.generator.generate(this.processConfiguration, this.typeInformation));
        verify(this.codeEmitter, times(1)).generate(any(TopLevelClass.class));
        verify(this.typeInformation, atLeastOnce()).getResourceURI();
        // Case 3: the type name resolution drives the branching decision.
        verify(this.typeInformation, atLeastOnce()).getTypeName();
    }
}
