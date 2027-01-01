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
 * See the License StructureDefinitionIntrospector_isDerivedFromPrimitiveType_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.fhir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.IPackageRegistry;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.stubbing.Answer;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.UnresolvableURIException;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionIntrospector_isDerivedFromPrimitiveType_Test {

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    IElementDefinitionAccessor elementDefinition;

    @Mock
    IElementTypeRefComponentAccessor elementTypeRefComponent;

    @Mock
    IStructureDefinitionAccessor structureDefinition;

    StructureDefinitionIntrospector introspector;

    private static final String STRING_TYPE_CODE = "http://hl7.org/fhir/StructureDefinition/string";

    private static final String CODE_TYPE_CODE = "http://hl7.org/fhir/StructureDefinition/code";

    private static final TypeName STRING_FRAMEWORK_TYPE = ClassName.get(String.class);

    private static final TypeName BOOLEAN_FRAMEWORK_TYPE = ClassName.get(Boolean.class);

    private static final TypeName INTEGER_FRAMEWORK_TYPE = ClassName.get(Integer.class);

    private static final TypeName COMPLEX_FRAMEWORK_TYPE = ClassName.get("de.fhlintstone.model", "Patient");

    @BeforeEach
    void setupBeforeEach() {
        // The mocks declared above are injected by the MockitoExtension.
        // Build the object under test with all of its dependencies.
        this.introspector = new StructureDefinitionIntrospector(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Return all mocks into a pristine state so that no state leaks into the next test.
        Mockito.reset(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator, this.elementDefinition, this.elementTypeRefComponent, this.structureDefinition);
    }

    /**
     * Stubs the type components reported by the element under test.
     * <p>
     * {@code doReturn(...)} is used (instead of {@code when(...).thenReturn(...)}) because the exact generic
     * return type of {@code getType()} is irrelevant for these tests – only the contained elements matter.
     */
    private void givenTypeComponents(IElementTypeRefComponentAccessor... typeComponents) {
        doReturn(List.of(typeComponents)).when(this.elementDefinition).getType();
    }

    /**
     * Builds a type component accessor reporting the given type code.
     */
    private IElementTypeRefComponentAccessor typeComponentWithCode(String typeCode) {
        final var component = mock(IElementTypeRefComponentAccessor.class);
        when(component.getCode()).thenReturn(Optional.of(typeCode));
        return component;
    }

    /**
     * Builds a type component accessor that does not report any type code.
     */
    private IElementTypeRefComponentAccessor typeComponentWithoutCode() {
        final var component = mock(IElementTypeRefComponentAccessor.class);
        when(component.getCode()).thenReturn(Optional.empty());
        return component;
    }

    /**
     * Prepares a single type code that can be mapped directly onto a framework type which <em>is</em> derived
     * from a primitive type. Returns the absolute structure definition reference built by the locator.
     */
    private URI givenSingleTypeCodeResolvingToPrimitiveFrameworkType(String typeCode, TypeName frameworkType) throws Exception {
        givenTypeComponents(typeComponentWithCode(typeCode));
        final var reference = URI.create(typeCode);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(frameworkType));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(frameworkType)).thenReturn(true);
        return reference;
    }

    /**
     * Prepares a single type code that <em>cannot</em> be mapped onto a framework type, so that the focal method
     * has to fall back to loading the corresponding structure definition.
     */
    private URI givenSingleTypeCodeWithoutDirectFrameworkTypeMapping(String typeCode) throws Exception {
        givenTypeComponents(typeComponentWithCode(typeCode));
        final var reference = URI.create(typeCode);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());
        when(this.accessorProvider.provideStructureDefinitionAccessor(reference)).thenReturn(this.structureDefinition);
        return reference;
    }

    /**
     * Turns an exception into a Mockito {@link Answer}.
     * <p>
     * Throwing the exception from within an {@code Answer} (rather than using {@code thenThrow}) keeps this test
     * independent from the exact {@code throws} clauses of the collaborator interfaces: the focal method catches
     * {@link UnresolvableURIException} and {@link URISyntaxException}, hence both may surface from any of the
     * collaborating calls.
     */
    private static Answer<?> failingWith(Throwable failure) {
        return invocation -> {
            throw failure;
        };
    }

    /**
     * Scenario: {@code getType()} reports no type component at all and the element has an id.
     * Expected  : {@link GeneratorException} naming the element; no collaborator is touched.
     */
    @Test
    void testNoTypeComponentsAtAll_throwsGeneratorExceptionNamingTheElement() throws Exception {
        givenTypeComponents();
        when(this.elementDefinition.getId()).thenReturn(Optional.of("Patient.name"));
        final var exception = assertThrows(GeneratorException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("Element Patient.name does not have a type code assigned");
        verifyNoInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    /**
     * Scenario: two type components exist but none of them reports a code, and the element has no id.
     * Expected  : the '(no ID)' placeholder is used inside the {@link GeneratorException} message.
     */
    @Test
    void testAllTypeComponentsWithoutCode_usesNoIdPlaceholder() throws Exception {
        givenTypeComponents(typeComponentWithoutCode(), typeComponentWithoutCode());
        when(this.elementDefinition.getId()).thenReturn(Optional.empty());
        final var exception = assertThrows(GeneratorException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("Element (no ID) does not have a type code assigned");
        verifyNoInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    /**
     * Scenario: the same type code is reported twice plus one component without a code.
     * Expected  : the {@code Set} collector collapses the duplicates, therefore the single-type branch is taken
     *             and the primitive check yields {@code true}.
     */
    @Test
    void testDuplicateTypeCodesAreCollapsedIntoASingleType() throws Exception {
        givenTypeComponents(typeComponentWithCode(STRING_TYPE_CODE), typeComponentWithCode(STRING_TYPE_CODE), typeComponentWithoutCode());
        final var reference = URI.create(STRING_TYPE_CODE);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(STRING_TYPE_CODE)).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(STRING_FRAMEWORK_TYPE));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(STRING_FRAMEWORK_TYPE)).thenReturn(true);
        assertThat(assertDoesNotThrow(() -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition))).isTrue();
        verify(this.accessorProvider, never()).provideStructureDefinitionAccessor(any(URI.class));
    }

    /**
     * Scenario: an element carrying more than one distinct type code (choice element).
     * Expected  : {@code false} is returned immediately; neither the framework type locator nor the accessor
     *             provider is consulted (a choice element can never be a single primitive type).
     */
    @ParameterizedTest
    @ValueSource(ints = { 2, 3 })
    void testMultipleDistinctTypeCodes_shortCircuitToFalse(int numberOfTypeCodes) throws Exception {
        givenTypeComponents(IntStream.rangeClosed(1, numberOfTypeCodes).mapToObj(index -> typeComponentWithCode(CODE_TYPE_CODE + index)).toArray(IElementTypeRefComponentAccessor[]::new));
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isFalse();
        verifyNoInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    /**
     * Scenario: two codes differing only in letter case.
     * Expected  : {@code Collectors.toSet()} is case sensitive, therefore both codes survive and the multi-type
     *             branch returns {@code false}.
     */
    @Test
    void testTypeCodesDifferingOnlyInCase_areTreatedAsDistinct() throws Exception {
        givenTypeComponents(typeComponentWithCode(STRING_TYPE_CODE), typeComponentWithCode("http://hl7.org/fhir/StructureDefinition/String"));
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isFalse();
        verifyNoInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    /**
     * Scenario: two codes that differ only by a trailing blank.
     * Expected  : no trimming/normalisation happens before the collection, so the whitespace variant counts as a
     *             second distinct type and the result is {@code false}.
     */
    @Test
    void testTypeCodesDifferingOnlyByWhitespace_areTreatedAsDistinct() throws Exception {
        givenTypeComponents(typeComponentWithCode("http://hl7.org/fhir/StructureDefinition/decimal"), typeComponentWithCode("http://hl7.org/fhir/StructureDefinition/decimal "));
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isFalse();
        verifyNoInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    /**
     * Scenario: the single type code maps onto a framework type derived from {@code PrimitiveType}.
     * Expected  : {@code true}; the structure definition hierarchy is never loaded.
     */
    @Test
    void testSingleTypeCodeResolvesToPrimitiveFrameworkType_returnsTrue() throws Exception {
        givenSingleTypeCodeResolvingToPrimitiveFrameworkType(STRING_TYPE_CODE, STRING_FRAMEWORK_TYPE);
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isTrue();
        verify(this.accessorProvider, never()).provideStructureDefinitionAccessor(any(URI.class));
    }

    /**
     * Scenario: the single type code maps onto a complex (non primitive) framework type.
     * Expected  : {@code false}; the hierarchy search is skipped entirely.
     */
    @Test
    void testSingleTypeCodeResolvesToNonPrimitiveFrameworkType_returnsFalse() throws Exception {
        givenTypeComponents(typeComponentWithCode(STRING_TYPE_CODE));
        final var reference = URI.create(STRING_TYPE_CODE);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(STRING_TYPE_CODE)).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(COMPLEX_FRAMEWORK_TYPE));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(COMPLEX_FRAMEWORK_TYPE)).thenReturn(false);
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isFalse();
        verify(this.accessorProvider, never()).provideStructureDefinitionAccessor(any(URI.class));
    }

    /**
     * Scenario: a short/canonical FHIR type name ('boolean') instead of a full structure definition URL.
     * Expected  : the locator normalises the code into an absolute reference which then resolves to a primitive
     *             framework type &rarr; {@code true}.
     */
    @Test
    void testShortCanonicalTypeCodeIsNormalisedToAnAbsoluteReference() throws Exception {
        givenSingleTypeCodeResolvingToPrimitiveFrameworkType("boolean", BOOLEAN_FRAMEWORK_TYPE);
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isTrue();
        verify(this.frameworkTypeLocator).makeAbsoluteStructureDefinitionReference("boolean");
        verify(this.frameworkTypeLocator).determineType(URI.create("http://hl7.org/fhir/StructureDefinition/boolean"));
        verify(this.accessorProvider, never()).provideStructureDefinitionAccessor(any(URI.class));
    }

    /**
     * Scenario: a FHIRPath system type (<em>can</em> be mapped onto a framework type).
     * Expected  : the successful 'framework type present' path is taken &rarr; {@code true}, no structure
     *             definition lookup happens.
     */
    @Test
    void testFhirPathSystemTypeMappedToAFrameworkType_returnsTrue() throws Exception {
        final var typeCode = "http://hl7.org/fhirpath/System.Integer";
        givenSingleTypeCodeResolvingToPrimitiveFrameworkType(typeCode, INTEGER_FRAMEWORK_TYPE);
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isTrue();
        verify(this.accessorProvider, never()).provideStructureDefinitionAccessor(any(URI.class));
    }

    /**
     * Scenario: the type code has no direct framework type, but an ancestor structure definition maps onto a
     * primitive derived framework type.
     * Expected  : {@code true} (result of the hierarchy search).
     */
    @Test
    void testHierarchyContainsPrimitiveDerivedAncestor_returnsTrue() throws Exception {
        final var typeCode = "http://hl7.org/fhir/StructureDefinition/my-uri";
        givenSingleTypeCodeWithoutDirectFrameworkTypeMapping(typeCode);
        final var ancestorUrl = URI.create(STRING_TYPE_CODE);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.of(STRING_TYPE_CODE));
        when(this.frameworkTypeLocator.determineType(ancestorUrl)).thenReturn(Optional.of(STRING_FRAMEWORK_TYPE));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(STRING_FRAMEWORK_TYPE)).thenReturn(true);
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isTrue();
    }

    /**
     * Scenario: the discovered ancestor maps onto a complex framework type.
     * Expected  : {@code false} – the hierarchy result is passed through unchanged.
     */
    @Test
    void testHierarchyContainsNonPrimitiveAncestor_returnsFalse() throws Exception {
        final var typeCode = "http://hl7.org/fhir/StructureDefinition/BackboneElement";
        givenSingleTypeCodeWithoutDirectFrameworkTypeMapping(typeCode);
        final var ancestorUrl = URI.create(STRING_TYPE_CODE);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.of(STRING_TYPE_CODE));
        when(this.frameworkTypeLocator.determineType(ancestorUrl)).thenReturn(Optional.of(COMPLEX_FRAMEWORK_TYPE));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(COMPLEX_FRAMEWORK_TYPE)).thenReturn(false);
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isFalse();
    }

    /**
     * Scenario: the structure definition (and – because the mock reports no base definition – the whole reachable
     * hierarchy) cannot be mapped onto any framework type.
     * Expected  : {@code false} via {@code result.orElse(false)}.
     */
    @Test
    void testHierarchyWithoutAnyMappableAncestor_fallsBackToFalse() throws Exception {
        final var typeCode = "http://hl7.org/fhir/StructureDefinition/SomeCustomElement";
        givenSingleTypeCodeWithoutDirectFrameworkTypeMapping(typeCode);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.of(typeCode));
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isFalse();
    }

    /**
     * Scenario: a self referencing structure definition (its url equals the requested type code) whose url cannot
     * be mapped onto a framework type.
     * Expected  : the traversal terminates and {@code false} is returned – no infinite recursion, no exception.
     */
    @Test
    void testSelfReferencingStructureDefinition_terminatesAndReturnsFalse() throws Exception {
        final var typeCode = "http://hl7.org/fhir/StructureDefinition/SelfReferencing";
        givenSingleTypeCodeWithoutDirectFrameworkTypeMapping(typeCode);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.of(typeCode));
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isFalse();
        // the url of the self referencing definition is inspected, but never resolvable
        verify(this.frameworkTypeLocator, times(1)).determineType(URI.create(typeCode));
    }

    /**
     * Scenario: a structure definition inside the hierarchy does not report any url.
     * Expected  : the unchecked {@link NoSuchElementException} of {@code orElseThrow()} escapes the method (it is
     *             neither a {@link GeneratorException} nor covered by the catch clause).
     */
    @Test
    void testStructureDefinitionWithoutUrl_propagatesNoSuchElementException() throws Exception {
        final var typeCode = "http://hl7.org/fhir/StructureDefinition/Broken";
        givenSingleTypeCodeWithoutDirectFrameworkTypeMapping(typeCode);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
    }

    /**
     * Scenario: the structure definition of a FHIRPath system type cannot be loaded.
     * Expected  : {@link GeneratorException} describing the type reference and the element, caused by the
     *             {@link UnresolvableURIException}.
     */
    @Test
    void testUnresolvableStructureDefinition_isWrappedIntoGeneratorException() throws Exception {
        final var typeCode = "http://hl7.org/fhirpath/System.String";
        givenTypeComponents(typeComponentWithCode(typeCode));
        final var reference = URI.create(typeCode);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());
        when(this.elementDefinition.getId()).thenReturn(Optional.of("Observation.value"));
        when(this.accessorProvider.provideStructureDefinitionAccessor(reference)).thenAnswer(failingWith(new UnresolvableURIException("cannot load " + typeCode)));
        final var exception = assertThrows(GeneratorException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("Unable to resolve type reference " + typeCode + " of element Observation.value");
        assertThat(exception.getCause()).isInstanceOf(UnresolvableURIException.class);
    }

    /**
     * Scenario: the type code itself cannot be turned into an absolute structure definition reference.
     * Expected  : {@link GeneratorException} whose cause is the original {@link UnresolvableURIException}.
     */
    @Test
    void testUnresolvableTypeCode_isWrappedIntoGeneratorException() throws Exception {
        final var typeCode = "http://hl7.org/fhir/StructureDefinition/DoesNotExist";
        givenTypeComponents(typeComponentWithCode(typeCode));
        when(this.elementDefinition.getId()).thenReturn(Optional.of("Patient.unknown"));
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenAnswer(failingWith(new UnresolvableURIException("unable to resolve " + typeCode)));
        final var exception = assertThrows(GeneratorException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("Unable to resolve type reference " + typeCode + " of element Patient.unknown");
        assertThat(exception.getCause()).isInstanceOf(UnresolvableURIException.class);
        verifyNoInteractions(this.accessorProvider);
    }

    /**
     * Scenario: an empty type code (passes the {@code isPresent} filter!) and an element without id.
     * Expected  : {@link GeneratorException} whose message contains the empty code (double space) and the
     *             '(no ID)' placeholder.
     */
    @Test
    void testEmptyTypeCodeWithoutElementId_producesDoubleSpaceInMessage() throws Exception {
        givenTypeComponents(typeComponentWithCode(""));
        when(this.elementDefinition.getId()).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("")).thenAnswer(failingWith(new UnresolvableURIException("empty type code")));
        final var exception = assertThrows(GeneratorException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("Unable to resolve type reference  of element (no ID)");
        assertThat(exception.getCause()).isInstanceOf(UnresolvableURIException.class);
    }

    /**
     * Scenario: determining the framework type fails with a {@link URISyntaxException}.
     * Expected  : the second arm of the multi-catch clause wraps the failure into a {@link GeneratorException}.
     */
    @Test
    void testUriSyntaxException_isWrappedIntoGeneratorException() throws Exception {
        givenTypeComponents(typeComponentWithCode(STRING_TYPE_CODE));
        final var reference = URI.create(STRING_TYPE_CODE);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(STRING_TYPE_CODE)).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenAnswer(failingWith(new URISyntaxException("bad uri", "illegal character")));
        final var exception = assertThrows(GeneratorException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("Unable to resolve type reference " + STRING_TYPE_CODE + " of element (no ID)");
        assertThat(exception.getCause()).isInstanceOf(URISyntaxException.class);
    }

    /**
     * Scenario: a structure definition inside the hierarchy reports a malformed url.
     * Expected  : {@code URI.create(...)} raises an unchecked {@link IllegalArgumentException} which bypasses the
     *             {@link GeneratorException} wrapping.
     */
    @Test
    void testMalformedUrlInsideHierarchy_propagatesIllegalArgumentException() throws Exception {
        final var typeCode = "http://hl7.org/fhir/StructureDefinition/Malformed";
        givenSingleTypeCodeWithoutDirectFrameworkTypeMapping(typeCode);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.of("not a valid uri ::"));
        assertThrows(IllegalArgumentException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
    }

    /**
     * Scenario: the method is invoked with a {@code null} element definition.
     * Expected  : an unchecked {@link NullPointerException} – the method performs no null guard.
     */
    @Test
    void testNullElementDefinition_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> this.introspector.isDerivedFromPrimitiveType(null));
        verifyNoInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    /**
     * Scenario: a malformed accessor returns {@code null} instead of a type collection.
     * Expected  : the {@link NullPointerException} is raised by the {@code .stream()} call, before any type code
     *             is collected or any error message is formatted.
     */
    @Test
    void testNullTypeCollection_throwsNullPointerException() {
        doReturn(null).when(this.elementDefinition).getType();
        assertThrows(NullPointerException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        verifyNoInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    /**
     * Scenario: loading the structure definition fails with an unchecked exception.
     * Expected  : the {@link IllegalStateException} propagates unchanged – only
     *             {@link UnresolvableURIException}/{@link URISyntaxException} are caught.
     */
    @Test
    void testUncheckedFailureWhileLoadingStructureDefinition_propagatesUnwrapped() throws Exception {
        final var typeCode = "http://hl7.org/fhir/StructureDefinition/Observation";
        givenTypeComponents(typeComponentWithCode(typeCode));
        final var reference = URI.create(typeCode);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());
        when(this.accessorProvider.provideStructureDefinitionAccessor(reference)).thenThrow(new IllegalStateException("resource not found in package registry"));
        final var exception = assertThrows(IllegalStateException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("resource not found in package registry");
    }

    /**
     * Scenario: the delegated primitive-type check inside the try block fails with a runtime exception.
     * Expected  : the exception propagates unwrapped (message preserved) – the catch clause does not swallow it.
     */
    @Test
    void testUncheckedFailureDuringPrimitiveCheck_propagatesUnwrapped() throws Exception {
        givenTypeComponents(typeComponentWithCode(STRING_TYPE_CODE));
        final var reference = URI.create(STRING_TYPE_CODE);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(STRING_TYPE_CODE)).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(STRING_FRAMEWORK_TYPE));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(STRING_FRAMEWORK_TYPE)).thenThrow(new RuntimeException("type hierarchy could not be inspected"));
        final var exception = assertThrows(RuntimeException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("type hierarchy could not be inspected");
    }

    /**
     * Scenario: the base structure hierarchy traversal itself raises a {@link GeneratorException}.
     * Expected  : the very same exception instance is propagated – it is not re-wrapped.
     */
    @Test
    void testGeneratorExceptionFromHierarchyTraversal_isPropagatedVerbatim() throws Exception {
        final var typeCode = "http://hl7.org/fhir/StructureDefinition/CustomPrimitive";
        givenTypeComponents(typeComponentWithCode(typeCode));
        final var original = new GeneratorException("Unable to load base structure definition " + typeCode);
        final var reference = URI.create(typeCode);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());
        when(this.accessorProvider.provideStructureDefinitionAccessor(reference)).thenAnswer(failingWith(original));
        final var exception = assertThrows(GeneratorException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).isSameAs(original);
    }

    /**
     * Scenario: successful resolution of a primitive type.
     * Expected  : {@code true} and the element id is never consulted – it is used exclusively for diagnostics.
     */
    @Test
    void testElementIdIsNeverConsultedOnTheSuccessfulPath() throws Exception {
        givenSingleTypeCodeResolvingToPrimitiveFrameworkType(STRING_TYPE_CODE, STRING_FRAMEWORK_TYPE);
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isTrue();
        verify(this.elementDefinition, never()).getId();
    }

    /**
     * Scenario: no type code assigned ('case 0').
     * Expected  : the element id is read exactly once in order to build the exception message.
     */
    @Test
    void testElementIdIsReadExactlyOnceWhenBuildingTheErrorMessage() throws Exception {
        givenTypeComponents();
        when(this.elementDefinition.getId()).thenReturn(Optional.of("Patient.name"));
        assertThrows(GeneratorException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        verify(this.elementDefinition, times(1)).getId();
    }

    /**
     * Scenario: a one-shot stream is handed in by the accessor.
     * Expected  : {@code getType()} is consumed exactly once by the switch evaluation.
     */
    @Test
    void testTypeCollectionIsConsumedExactlyOnce() throws Exception {
        givenSingleTypeCodeResolvingToPrimitiveFrameworkType(STRING_TYPE_CODE, STRING_FRAMEWORK_TYPE);
        assertThat(this.introspector.isDerivedFromPrimitiveType(this.elementDefinition)).isTrue();
        verify(this.elementDefinition, times(1)).getType();
    }

    /**
     * Scenario: reading the type components fails.
     * Expected  : the {@link RuntimeException} propagates unwrapped – the collection happens <em>before</em> the
     *             try block, therefore no {@link GeneratorException} is produced.
     */
    @Test
    void testFailureWhileReadingTypeComponents_propagatesUnwrapped() {
        when(this.elementDefinition.getType()).thenThrow(new RuntimeException("type components could not be read"));
        final var exception = assertThrows(RuntimeException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("type components could not be read");
        verifyNoInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    /**
     * Scenario: the second type component blows up while its code is being read.
     * Expected  : the {@link IllegalStateException} propagates unwrapped; the already collected code is discarded
     *             (neither the single-type nor the multi-type branch is entered).
     */
    @Test
    void testFailureWhileReadingATypeCode_discardsPartialResults() {
        final var brokenComponent = mock(IElementTypeRefComponentAccessor.class);
        when(brokenComponent.getCode()).thenThrow(new IllegalStateException("corrupt element definition"));
        doReturn(List.of(typeComponentWithCode(STRING_TYPE_CODE), brokenComponent)).when(this.elementDefinition).getType();
        final var exception = assertThrows(IllegalStateException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
        assertThat(exception).hasMessage("corrupt element definition");
        verifyNoInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    /**
     * Scenario: 'case 0' but the accessor returns {@code null} instead of an {@link Optional} id.
     * Expected  : the intended {@link GeneratorException} is NOT created – building the message crashes with an
     *             unchecked {@link NullPointerException}.
     */
    @Test
    void testNullIdInCaseZero_crashesWhileBuildingTheErrorMessage() {
        givenTypeComponents();
        when(this.elementDefinition.getId()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
    }

    /**
     * Scenario: 'case 0' but the accessor is strict and throws instead of returning an empty {@link Optional}.
     * Expected  : the {@link NoSuchElementException} escapes instead of the documented {@link GeneratorException}.
     */
    @Test
    void testStrictIdAccessorInCaseZero_escapesWithNoSuchElementException() {
        givenTypeComponents();
        when(this.elementDefinition.getId()).thenThrow(new NoSuchElementException("No id present"));
        assertThrows(NoSuchElementException.class, () -> this.introspector.isDerivedFromPrimitiveType(this.elementDefinition));
    }
}
