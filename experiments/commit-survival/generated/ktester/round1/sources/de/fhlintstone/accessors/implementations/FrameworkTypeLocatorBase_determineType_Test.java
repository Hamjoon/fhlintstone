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
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;
import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FrameworkTypeLocatorBase_determineType_Test {

    /**
     * Same prefix as {@code FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX}.
     */
    private static final String STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    private static final String SOME_ELEMENT_NAME = "SomeElement";

    private static final String SOME_RESOURCE_NAME = "SomeResource";

    private static final String UNKNOWN_NAME = "NotARegisteredThing";

    private static final String NON_HL7_URI = "https://example.com/my.resource.uri";

    @Mock
    private IContextProvider contextProvider;

    private FrameworkTypeLocatorBase locator;

    /**
     * Same prefix as {@code FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX}.
     */
    private static final String VALUE_SET_PREFIX = "http://hl7.org/fhir/ValueSet/";

    /**
     * Stand-in for a generated implementation of a wired (non-framework) model type.
     */
    public static final class WiredPatientImpl {
    }

    /**
     * Stand-in for a generated implementation of a wired extension type.
     */
    public static final class WiredExtensionImpl {
    }

    /**
     * Stand-in for a generated implementation of a custom HL7 extension.
     */
    public static final class MyCustomExtensionImpl {
    }

    /**
     * Stand-in used for the boundary case with an empty element name.
     */
    public static final class EmptyNameImpl {
    }

    /**
     * Stand-in used to prove that the wired hook is not re-invoked.
     */
    public static final class OnceOnlyImpl {
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the dependency of the class under test
        this.locator = mock(FrameworkTypeLocatorBase.class, withSettings().useConstructor(this.contextProvider).defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void teardownAfterEach() {
        // release the reference to the (partial) mock, everything else is handled by the extension
        this.locator = null;
    }

    private static RuntimeResourceDefinition givenResourceDefinition(final Class<?> implementingClass) {
        final RuntimeResourceDefinition definition = mock(RuntimeResourceDefinition.class);
        doReturn(implementingClass).when(definition).getImplementingClass();
        return definition;
    }

    static Stream<Arguments> wiredImplementationArguments() {
        return // precedence check: even with the HL7 prefix the wired result wins
        Stream.// precedence check: even with the HL7 prefix the wired result wins
        of(// precedence check: even with the HL7 prefix the wired result wins
        arguments("http://example.com/model/Patient", WiredPatientImpl.class), arguments(STRUCTURE_DEFINITION_PREFIX + "my-extension", WiredExtensionImpl.class));
    }

    static Stream<Arguments> elementDefinitionArguments() {
        return // boundary: URI ends exactly at the prefix -> substring(prefix.length()) == ""
        Stream.// boundary: URI ends exactly at the prefix -> substring(prefix.length()) == ""
        of(// boundary: URI ends exactly at the prefix -> substring(prefix.length()) == ""
        arguments(STRUCTURE_DEFINITION_PREFIX + "my-custom-extension", "my-custom-extension", MyCustomExtensionImpl.class), arguments(STRUCTURE_DEFINITION_PREFIX, "", EmptyNameImpl.class));
    }

    @Test
    void test_DetermineType_ForWiredType() {
        // given
        final var resourceURI = URI.create(NON_HL7_URI);
        final var wiredTypeName = mock(TypeName.class);
        when(this.locator.getWiredImplementation(NON_HL7_URI)).thenReturn(Optional.of(wiredTypeName));
        // when
        final var result = this.locator.determineType(resourceURI);
        // then
        assertThat(result).contains(wiredTypeName);
        verify(this.locator).getWiredImplementation(NON_HL7_URI);
        // the framework lookup must not be performed if a wired type exists
        verify(this.contextProvider, never()).getElementDefinition(any(String.class));
        verify(this.contextProvider, never()).getResourceDefinition(any(String.class));
    }

    @Test
    void test_DetermineType_ForFrameworkElementDefinition() {
        // given - real types are required because ClassName.get() is used internally
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        final var elementDefinition = givenElementDefinition(StructureDefinition.class);
        doReturn(Optional.of(elementDefinition)).when(this.contextProvider).getElementDefinition(SOME_ELEMENT_NAME);
        final var resourceURI = URI.create(STRUCTURE_DEFINITION_PREFIX + SOME_ELEMENT_NAME);
        // when
        final var result = this.locator.determineType(resourceURI);
        // then
        assertThat(result).contains(ClassName.get(StructureDefinition.class));
        // the resource definition is only consulted if no element definition is known
        verify(this.contextProvider, never()).getResourceDefinition(any(String.class));
    }

    @Test
    void test_DetermineType_ForFrameworkResourceDefinition() {
        // given - real types are required because ClassName.get() is used internally
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        doReturn(Optional.empty()).when(this.contextProvider).getElementDefinition(SOME_RESOURCE_NAME);
        final var resourceDefinition = givenResourceDefinition(Patient.class);
        doReturn(Optional.of(resourceDefinition)).when(this.contextProvider).getResourceDefinition(SOME_RESOURCE_NAME);
        final var resourceURI = URI.create(STRUCTURE_DEFINITION_PREFIX + SOME_RESOURCE_NAME);
        // when
        final var result = this.locator.determineType(resourceURI);
        // then
        assertThat(result).contains(ClassName.get(Patient.class));
        verify(this.contextProvider).getElementDefinition(SOME_RESOURCE_NAME);
        verify(this.contextProvider).getResourceDefinition(SOME_RESOURCE_NAME);
    }

    @Test
    void test_DetermineType_ForUnknownStructureDefinition() {
        // given
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        doReturn(Optional.empty()).when(this.contextProvider).getElementDefinition(UNKNOWN_NAME);
        doReturn(Optional.empty()).when(this.contextProvider).getResourceDefinition(UNKNOWN_NAME);
        final var resourceURI = URI.create(STRUCTURE_DEFINITION_PREFIX + UNKNOWN_NAME);
        // when
        final var result = this.locator.determineType(resourceURI);
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_DetermineType_ForNonHl7UriWithoutWiredImplementation() {
        // given
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        final var resourceURI = URI.create(NON_HL7_URI);
        // when
        final var result = this.locator.determineType(resourceURI);
        // then - no framework lookup happens for URIs outside of the HL7 namespace
        assertThat(result).isEmpty();
        verify(this.locator).getWiredImplementation(NON_HL7_URI);
        verify(this.contextProvider, never()).getElementDefinition(any(String.class));
        verify(this.contextProvider, never()).getResourceDefinition(any(String.class));
    }

    @Test
    void test_DetermineType_ForEmptyStructureDefinitionName() {
        // given
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        doReturn(Optional.empty()).when(this.contextProvider).getElementDefinition("");
        doReturn(Optional.empty()).when(this.contextProvider).getResourceDefinition("");
        final var resourceURI = URI.create(STRUCTURE_DEFINITION_PREFIX);
        // when
        final var result = this.locator.determineType(resourceURI);
        // then
        assertThat(result).isEmpty();
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static BaseRuntimeElementDefinition givenElementDefinition(final Class<?> implementingClass) {
        final BaseRuntimeElementDefinition definition = mock(BaseRuntimeElementDefinition.class);
        doReturn(implementingClass).when(definition).getImplementingClass();
        return definition;
    }

    /**
     * Scenario: {@code getWiredImplementation} returns a non-empty {@link Optional}, therefore the compound condition
     * {@code result.isEmpty() && uriString.startsWith(HL7_STRUCTURE_DEFINITION_PREFIX)} is false and the whole HL7
     * block is skipped. This also holds for URIs carrying the HL7 structure-definition prefix - the wired
     * implementation always wins.
     */
    @ParameterizedTest(name = "wired implementation for ''{0}'' short-circuits the framework lookup")
    @MethodSource("wiredImplementationArguments")
    void test_DetermineType_ForWiredImplementation_SkipsFrameworkLookup(final String uriString, final Class<?> wiredImplementationClass) {
        // given
        final var resourceURI = URI.create(uriString);
        final var wiredTypeName = ClassName.get(wiredImplementationClass);
        when(this.locator.getWiredImplementation(uriString)).thenReturn(Optional.of(wiredTypeName));
        // when
        final var result = this.locator.determineType(resourceURI);
        // then - the exact TypeName delivered by the wired implementation is returned
        assertThat(result).contains(wiredTypeName);
        verify(this.locator).getWiredImplementation(uriString);
        // the context provider is never consulted
        verifyNoInteractions(this.contextProvider);
    }

    /**
     * Scenario: the wired implementation is unknown <em>and</em> the URI does not start with the
     * structure-definition prefix (different host, value-set prefix, upper-case prefix, opaque {@code urn} URI).
     * The method must return an empty {@link Optional} without touching the context provider.
     */
    @ParameterizedTest(name = "unresolved non structure-definition URI ''{0}'' yields no type")
    @ValueSource(strings = { "http://example.org/fhir/Patient", "http://hl7.org/fhir/ValueSet/my-valueset", "HTTP://HL7.ORG/FHIR/STRUCTUREDEFINITION/my-extension", "urn:oid:1.2.276.0.76.10.863" })
    void test_DetermineType_ForNonStructureDefinitionUri_ReturnsEmpty(final String uriString) {
        // given
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        // when
        final var result = this.locator.determineType(URI.create(uriString));
        // then - the prefix comparison is case sensitive and only structure definitions are resolved
        assertThat(result).isEmpty();
        verify(this.locator).getWiredImplementation(uriString);
        verifyNoInteractions(this.contextProvider);
    }

    /**
     * Scenario: the name stripped of the prefix is looked up in the element definitions and its implementing class
     * becomes the resulting {@link TypeName}. Includes the boundary case where the URI ends exactly at the prefix
     * length, so the extracted name is the empty string.
     */
    @ParameterizedTest(name = "element definition for name ''{1}''")
    @MethodSource("elementDefinitionArguments")
    void test_DetermineType_ResolvesThroughElementDefinition(final String uriString, final String expectedName, final Class<?> implementingClass) {
        // given
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        final var elementDefinition = givenElementDefinition(implementingClass);
        doReturn(Optional.of(elementDefinition)).when(this.contextProvider).getElementDefinition(expectedName);
        // when
        final var result = this.locator.determineType(URI.create(uriString));
        // then
        assertThat(result).contains(ClassName.get(implementingClass));
        verify(this.contextProvider, times(1)).getElementDefinition(expectedName);
        // the resource-definition fallback must be skipped
        verify(this.contextProvider, never()).getResourceDefinition(any(String.class));
    }

    /**
     * Scenario: the element-definition lookup misses, therefore the nested {@code if (result.isEmpty())} branch runs
     * and the resource definition provides the implementing class. Both lookups happen exactly once with the same
     * stripped name.
     */
    @Test
    void test_DetermineType_FallsBackToResourceDefinition() {
        // given
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        doReturn(Optional.empty()).when(this.contextProvider).getElementDefinition("patient");
        final var resourceDefinition = givenResourceDefinition(Patient.class);
        doReturn(Optional.of(resourceDefinition)).when(this.contextProvider).getResourceDefinition("patient");
        // when
        final var result = this.locator.determineType(URI.create(STRUCTURE_DEFINITION_PREFIX + "patient"));
        // then
        assertThat(result).contains(ClassName.get(Patient.class));
        verify(this.contextProvider, times(1)).getElementDefinition("patient");
        verify(this.contextProvider, times(1)).getResourceDefinition("patient");
    }

    /**
     * Scenario: both lookups miss - the method returns an empty {@link Optional} instead of failing, and each lookup
     * is performed exactly once.
     */
    @Test
    void test_DetermineType_ForUnknownStructureDefinition_PerformsBothLookupsExactlyOnce() {
        // given
        final var name = "does-not-exist";
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        doReturn(Optional.empty()).when(this.contextProvider).getElementDefinition(name);
        doReturn(Optional.empty()).when(this.contextProvider).getResourceDefinition(name);
        // when
        final var result = this.locator.determineType(URI.create(STRUCTURE_DEFINITION_PREFIX + name));
        // then
        assertThat(result).isEmpty();
        verify(this.contextProvider, times(1)).getElementDefinition(name);
        verify(this.contextProvider, times(1)).getResourceDefinition(name);
    }

    /**
     * Scenario: the method performs no null validation before evaluating {@code resourceURI.toString()}, therefore a
     * {@code null} argument leads to a {@link NullPointerException} and no collaborator interaction at all.
     */
    @Test
    void test_DetermineType_ForNullUri_ThrowsNullPointerException() {
        // given
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        // when / then
        assertThatThrownBy(() -> this.locator.determineType((URI) null)).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.contextProvider);
    }

    /**
     * Scenario: the name extraction is a plain {@code substring} - no decoding or normalisation is applied. Unusual
     * characters (here a percent-encoded space plus an additional path segment) are simply forwarded, which leads to
     * unresolved lookups.
     */
    @Test
    void test_DetermineType_ForOddTrailingName_IsForwardedVerbatim() {
        // given - a literal space cannot be expressed in a URI, therefore the encoded form is used
        final var name = "a%20b/c";
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        doReturn(Optional.empty()).when(this.contextProvider).getElementDefinition(name);
        doReturn(Optional.empty()).when(this.contextProvider).getResourceDefinition(name);
        // when
        final var result = this.locator.determineType(URI.create(STRUCTURE_DEFINITION_PREFIX + name));
        // then
        assertThat(result).isEmpty();
        verify(this.contextProvider).getElementDefinition(name);
        verify(this.contextProvider).getResourceDefinition(name);
    }

    /**
     * Scenario: the abstract hook always receives the plain {@code toString()} form of the URI (not a normalised or
     * decoded variant) and is consulted exactly once per invocation.
     */
    @Test
    void test_DetermineType_PassesPlainToStringFormToWiredHook() {
        // given
        final var resourceURI = URI.create("http://example.com/model/Observation");
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        final var captor = ArgumentCaptor.forClass(String.class);
        // when
        final var result = this.locator.determineType(resourceURI);
        // then
        assertThat(result).isEmpty();
        verify(this.locator, times(1)).getWiredImplementation(captor.capture());
        assertThat(captor.getValue()).isEqualTo(resourceURI.toString());
    }

    /**
     * Scenario: there is no try/catch around the wired-implementation hook, therefore failures there are not
     * swallowed and the HL7 fallback is never attempted.
     */
    @Test
    void test_DetermineType_PropagatesExceptionFromWiredHook() {
        // given
        when(this.locator.getWiredImplementation(any())).thenThrow(new IllegalStateException("wired lookup failed"));
        // when / then
        assertThatThrownBy(() -> this.locator.determineType(URI.create(STRUCTURE_DEFINITION_PREFIX + "boom"))).isInstanceOf(IllegalStateException.class).hasMessage("wired lookup failed");
        verifyNoInteractions(this.contextProvider);
    }

    /**
     * Scenario: a misbehaving hook that violates the {@link Optional} contract - the method does not null-guard the
     * returned reference, so {@code result.isEmpty()} raises a {@link NullPointerException}.
     */
    @Test
    void test_DetermineType_ForNullResultFromWiredHook_ThrowsNullPointerException() {
        // given
        when(this.locator.getWiredImplementation(any())).thenReturn(null);
        // when / then
        assertThatThrownBy(() -> this.locator.determineType(URI.create(STRUCTURE_DEFINITION_PREFIX + "weird"))).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.contextProvider);
    }

    /**
     * Scenario: the wired-implementation lookup happens exactly once even when the HL7 structure-definition branch is
     * executed, i.e. there is no retry loop.
     */
    @Test
    void test_DetermineType_ConsultsWiredHookExactlyOnceInsideHl7Branch() {
        // given
        final var name = "once-only";
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        final var elementDefinition = givenElementDefinition(OnceOnlyImpl.class);
        doReturn(Optional.of(elementDefinition)).when(this.contextProvider).getElementDefinition(name);
        // when
        final var result = this.locator.determineType(URI.create(STRUCTURE_DEFINITION_PREFIX + name));
        // then
        assertThat(result).contains(ClassName.get(OnceOnlyImpl.class));
        verify(this.locator, times(1)).getWiredImplementation(any());
        verify(this.contextProvider, never()).getResourceDefinition(any(String.class));
    }

    /**
     * Scenario: the unguarded dependency on the injected {@link IContextProvider} - the method never null-checks the
     * collaborator, so a {@code null} provider only becomes visible inside the HL7 branch (the wired short-circuit
     * hides the defect).
     */
    @Test
    void test_DetermineType_WithNullContextProvider_ThrowsInsideHl7Branch() {
        // given - rebuild the partial mock without injecting the context provider
        this.locator = mock(FrameworkTypeLocatorBase.class, withSettings().useConstructor((IContextProvider) null).defaultAnswer(CALLS_REAL_METHODS));
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        // when / then - no Optional is returned, the exception aborts the method
        assertThatThrownBy(() -> this.locator.determineType(URI.create(STRUCTURE_DEFINITION_PREFIX + "orphan"))).isInstanceOf(NullPointerException.class);
        // the injected mock (which is no longer referenced by the locator) stays untouched
        verifyNoInteractions(this.contextProvider);
    }

    /**
     * Scenario: there is no try/catch around the element-definition lookup, so a failing context provider aborts the
     * whole method before the resource-definition fallback can run (the fallback is no error-recovery mechanism).
     */
    @Test
    void test_DetermineType_PropagatesExceptionFromElementDefinitionLookup() {
        // given
        final var name = "broken-element";
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        doThrow(new RuntimeException("element definition lookup failed")).when(this.contextProvider).getElementDefinition(name);
        // when / then
        assertThatThrownBy(() -> this.locator.determineType(URI.create(STRUCTURE_DEFINITION_PREFIX + name))).isInstanceOf(RuntimeException.class).hasMessage("element definition lookup failed");
        verify(this.contextProvider, never()).getResourceDefinition(any(String.class));
    }

    /**
     * Scenario: exception path of the nested fallback lookup - a throwing resource-definition resolver must not be
     * swallowed into an "unresolved type" result.
     */
    @Test
    void test_DetermineType_PropagatesExceptionFromResourceDefinitionLookup() {
        // given
        final var name = "broken-resource";
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        doReturn(Optional.empty()).when(this.contextProvider).getElementDefinition(name);
        doThrow(new IllegalStateException("resource definition lookup failed")).when(this.contextProvider).getResourceDefinition(name);
        // when / then
        assertThatThrownBy(() -> this.locator.determineType(URI.create(STRUCTURE_DEFINITION_PREFIX + name))).isInstanceOf(IllegalStateException.class).hasMessage("resource definition lookup failed");
    }

    /**
     * Scenario: negative control - because the URI carries no structure-definition prefix, a context provider whose
     * lookups would fail loudly is never touched, proving that the exception paths above are only reachable through
     * the HL7 branch.
     */
    @Test
    void test_DetermineType_ForNonHl7Uri_NeverTouchesPoisonedContextProvider() {
        // given - both lookups would fail loudly if they were reached
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        doThrow(new RuntimeException("must not be reached")).when(this.contextProvider).getElementDefinition(any(String.class));
        doThrow(new RuntimeException("must not be reached")).when(this.contextProvider).getResourceDefinition(any(String.class));
        // when
        final var result = this.locator.determineType(URI.create("http://example.org/fhir/Patient"));
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(this.contextProvider);
    }
}
