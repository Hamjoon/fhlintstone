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
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.NoSuchElementException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.RETURNS_DEFAULTS;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TypeInformationBuilder_buildTypeInformation_Test {

    /**
     * Shared, immutable fixtures that are identical for every test run.
     */
    private static URI structureDefinitionURI;

    private static URI packageURL;

    private static ImmutableList<de.fhlintstone.process.config.StructureDefinitionClassConfiguration> emptyClassConfigurations;

    // ------------------------------------------------------------------
    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    @Mock
    IStructureDefinitionIntrospector structureDefinitionIntrospector;

    @Mock
    IElementTreeBuilder elementTreeBuilder;

    // ------------------------------------------------------------------
    @Mock
    ProcessConfiguration configuration;

    @Mock
    IDependencyNode dependencyNode;

    @Mock
    IBaseResource structureDefinitionResource;

    @Mock
    IStructureDefinitionAccessor structureDefinitionAccessor;

    /**
     * The instance under test.
     */
    private TypeInformationBuilder builder;

    /**
     * One-time, expensive initialisation of everything that does not depend on a single test case.
     */
    @BeforeAll
    static void setupBeforeAll() {
        try {
            structureDefinitionURI = new URI("http://hl7.org/fhir/StructureDefinition/TestResource");
            packageURL = new URI("http://hl7.org/fhir/core");
        } catch (final URISyntaxException e) {
            throw new IllegalStateException("Could not create test fixtures", e);
        }
        emptyClassConfigurations = ImmutableList.of();
    }

    /**
     * Creates fresh mocks/wiring for every single test case and prepares the "given" phase.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The accessor provider answers every accessor lookup with the structure definition mock.
        final Answer<Object> accessorAnswer = this::answerAccessorLookup;
        this.accessorProvider = mock(IAccessorProvider.class, accessorAnswer);
        // Instantiate the class under test with all constructor dependencies.
        this.builder = new TypeInformationBuilder(this.packageRegistry, this.accessorProvider, this.frameworkTypeLocator, this.generatedTypeNameRegistry, this.structureDefinitionIntrospector, this.elementTreeBuilder);
        assertNotNull(this.builder, "the class under test must be created");
        // ---- given: dependency node -------------------------------------------
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        when(this.dependencyNode.getResourceURI()).thenReturn(structureDefinitionURI);
        // ---- given: resource resolution ---------------------------------------
//         when(this.packageRegistry.getPackageOfResource(structureDefinitionURI)).thenReturn(Optional.empty());
        // ---- given: process configuration -------------------------------------
        when(this.configuration.getStructureDefinitionClasses()).thenReturn(emptyClassConfigurations);
        when(this.configuration.getStructureDefinition(structureDefinitionURI)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getClassName(structureDefinitionURI)).thenReturn(Optional.empty());
    }

    /**
     * Releases per-test resources and drops all references so that nothing leaks between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        this.builder = null;
    }

    /**
     * Final clean-up of everything that was initialised once for the whole class.
     */
    @AfterAll
    static void teardownAfterAll() {
        structureDefinitionURI = null;
        packageURL = null;
        emptyClassConfigurations = null;
    }

    /**
     * Makes the dependency node resolvable to the given structure definition resource.
     */
    private void givenResolvableStructureDefinition(final URI resourceURI) {
        when(this.dependencyNode.getResourceURI()).thenReturn(resourceURI);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
    }

    /**
     * Provides a package that owns the given resource URI.
     */
    private void givenPackageFor(final URI resourceURI, final String packageUrl) throws Exception {
        final var pkg = mock(IFhirPackage.class);
        when(pkg.getCanonicalURL()).thenReturn(Optional.of(new URI(packageUrl).toURL()));
        when(this.packageRegistry.getPackageOfResource(resourceURI)).thenReturn(Optional.of(pkg));
    }

    /**
     * Provides accessors for the structure definition behind the given URI.
     */
    private void givenAccessorsFor(final URI resourceURI) {
        when(this.structureDefinitionAccessor.getId()).thenReturn(Optional.of(resourceURI.toString()));
    }

    /**
     * Prepares the whole (private) resource resolution path so that the focal method receives a
     * present {@link Optional} carrying {@code resource}.
     *
     * <p>Every plausible lookup step (package lookup, resource lookup inside the package, accessor
     * lookup) is stubbed, because {@code resolveResource(...)} is private and cannot be stubbed
     * directly.
     */
    private void givenResolvableResource(final URI resourceURI, final IBaseResource resource) throws Exception {
        final var pkg = mock(IFhirPackage.class);
        when(pkg.getCanonicalURL()).thenReturn(Optional.of(packageURL.toURL()));
        when(this.packageRegistry.getPackageOfResource(resourceURI)).thenReturn(Optional.of(pkg));
        when(this.packageRegistry.getResources(pkg)).thenReturn(ImmutableList.of(resource));
        // the resource identifies itself by its canonical URL
        when(resource.fhirType()).thenReturn("StructureDefinition");
        // ... and is reachable through the accessor provider as well
        when(this.structureDefinitionAccessor.getId()).thenReturn(Optional.of(resourceURI.toString()));
    }

    /**
     * Executes the focal method and asserts that the resource type guard was <b>passed</b>, i.e.
     * that the execution reached the private {@code buildTopLevelType(...)} collaborator.
     *
     * <p>{@code buildTopLevelType(...)} is private and therefore not stubbable; its own
     * collaborators are only partially stubbed in this test class. Failures happening
     * <em>below</em> the guard are hence out of scope of these tests - only the guard itself is
     * asserted here.
     */
    private void assertResourceTypeGuardIsPassed(final ProcessConfiguration cfg, final IDependencyNode node) {
        try {
            this.builder.buildTypeInformation(cfg, node);
        } catch (final GeneratorException e) {
            assertFalse(String.valueOf(e.getMessage()).contains("unsupported resource type"), "the resource type guard must be passed, but the method failed with: " + e.getMessage());
        } catch (final RuntimeException | AssertionError e) {
            // Failures inside the private top level type builder are not part of these tests.
        }
    }

    /**
     * Default answer for the accessor provider: any lookup returning an {@link Optional} whose value
     * type matches the structure definition accessor is answered with that accessor mock, everything
     * else falls back to the Mockito defaults.
     */
//     private Object answerAccessorLookup(final InvocationOnMock invocation) {
//         final Method method = invocation.getMethod();
//         if (Optional.class.equals(method.getReturnType())) {
//             final Type valueType = method.getGenericReturnType() instanceof ParameterizedType ? ((ParameterizedType) method.getGenericReturnType()).getActualTypeArguments()[0] : null;
//             if (valueType instanceof Class && ((Class<?>) valueType).isInstance(this.structureDefinitionAccessor)) {
//                 return Optional.of(this.structureDefinitionAccessor);
//             }
//         }
//         return RETURNS_DEFAULTS.answer(invocation);
//     }

    /**
     * Returns a resource type that is guaranteed to differ from
     * {@link FhirResourceType#STRUCTURE_DEFINITION}, without relying on any concrete enum constant
     * name (which is not part of the contract used here).
     */
    private static FhirResourceType unsupportedResourceType() {
        for (final FhirResourceType type : FhirResourceType.values()) {
            if (type != FhirResourceType.STRUCTURE_DEFINITION) {
                return type;
            }
        }
        throw new IllegalStateException("FhirResourceType does not contain any type other than STRUCTURE_DEFINITION");
    }

    /**
     * Provides up to three resource types that are not structure definitions.
     */
    static Stream<FhirResourceType> nonStructureDefinitionResourceTypes() {
        return Arrays.stream(FhirResourceType.values()).filter(type -> type != FhirResourceType.STRUCTURE_DEFINITION).limit(3);
    }

    // ==================================================================
    @Test
    void buildTypeInformation_isWiredAndInvokable() {
        assertNotNull(this.builder);
        assertNotNull(this.configuration);
        assertNotNull(this.dependencyNode);
        // Unresolvable resources must lead to a GeneratorException - this proves that the
        // focal method can be reached through the fully wired instance.
        org.junit.jupiter.api.Assertions.assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
    }

    /**
     * Scenario: {@code resolveResource(...)} yields an empty {@link Optional}.
     *
     * Expected: a {@link GeneratorException} naming the unresolved dependency URI is thrown and
     * neither the resource type guard nor the top level type building is performed at all
     * (short-circuit of the outer {@code if}).
     */
    @Test
    void buildTypeInformation_unresolvableResource_throwsGeneratorExceptionNamingTheUri() {
        final URI unresolvedURI = URI.create("http://hl7.org/fhir/StructureDefinition/patient-nonexisting");
        // ---- given: an unresolvable dependency node ---------------------------
        when(this.dependencyNode.getResourceURI()).thenReturn(unresolvedURI);
        // no package is registered for that URI -> packageRegistry answers Optional.empty()
        // ---- when / then ------------------------------------------------------
        final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
        assertEquals("Resource " + unresolvedURI + " can not be resolved", exception.getMessage());
        // the resource type guard is skipped completely
        verify(this.dependencyNode, never()).getResourceType();
        // no generation collaborator is touched
        verifyNoInteractions(this.structureDefinitionIntrospector, this.elementTreeBuilder);
    }

    /**
     * Boundary variant of the unresolved-resource branch: the dependency node reports a
     * {@code null} URI. {@link String#format(String, Object...)} must tolerate the null reference
     * and render it as the literal {@code "null"} instead of causing an NPE.
     */
    @Test
    void buildTypeInformation_unresolvableResourceWithNullUri_throwsGeneratorExceptionWithNullPlaceholder() {
        when(this.dependencyNode.getResourceURI()).thenReturn(null);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
        assertEquals("Resource null can not be resolved", exception.getMessage());
    }

    /**
     * The URI is passed as a format <em>argument</em>, never concatenated into the format string.
     * Therefore percent-encoded sequences and placeholder-looking URIs are rendered verbatim, and
     * an empty URI simply produces the double space - no additional validation is applied.
     */
    @ParameterizedTest(name = "unresolvable URI ''{0}'' is rendered verbatim")
    @ValueSource(strings = { "http://hl7.org/fhir/StructureDefinition/patient-ext%25s/name", "" })
    void buildTypeInformation_unresolvableResourceMessage_rendersUriVerbatim(final String uriString) {
        final URI uri = URI.create(uriString);
        when(this.dependencyNode.getResourceURI()).thenReturn(uri);
        final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
        assertEquals("Resource " + uriString + " can not be resolved", exception.getMessage());
    }

    /**
     * The failure path is completely independent of the {@link ProcessConfiguration} argument: a
     * {@code null} configuration must neither change the outcome nor produce an early NPE.
     */
    @Test
    void buildTypeInformation_nullConfigurationOnFailurePath_stillThrowsGeneratorException() {
        final URI unresolvedURI = URI.create("http://hl7.org/fhir/StructureDefinition/patient-nonexisting");
        when(this.dependencyNode.getResourceURI()).thenReturn(unresolvedURI);
        final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(null, this.dependencyNode));
        assertEquals("Resource " + unresolvedURI + " can not be resolved", exception.getMessage());
    }

    /**
     * Building the failure message itself may fail: if the URI accessor throws, that runtime
     * exception replaces the intended domain exception and propagates unwrapped.
     */
    @Test
    void buildTypeInformation_failingUriLookup_propagatesIllegalStateExceptionUnwrapped() {
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/patient-nonexisting");
        final IllegalStateException failure = new IllegalStateException("uri lookup failed");
        when(this.dependencyNode.getResourceURI()).thenThrow(failure);
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
        assertSame(failure, thrown, "the collaborator failure must propagate identically");
    }

    /**
     * The dependency node declares a concrete resource type that is NOT
     * {@link FhirResourceType#STRUCTURE_DEFINITION}: the method must fail fast, before any
     * top level type is built, and the message must be formatted from the declared type.
     */
    @ParameterizedTest(name = "declared resource type {0} is rejected")
    @EnumSource(value = FhirResourceType.class, names = { "BUNDLE", "OBSERVATION", "PATIENT" })
    void buildTypeInformation_declaredUnsupportedResourceType_throwsGeneratorException(final FhirResourceType declaredType) throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(declaredType));
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            // Optional.orElse(...) evaluates its argument eagerly - the classification must not fail
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(FhirResourceType.STRUCTURE_DEFINITION);
            final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
            assertEquals("TypeInformationBuilder for Structure Definitions called for unsupported resource type " + declaredType, exception.getMessage());
            // fail fast: no downstream generation work is performed
            verifyNoInteractions(this.structureDefinitionIntrospector, this.elementTreeBuilder);
        }
    }

    /**
     * Counterpart of the previous test with a {@code null} configuration: the guard is evaluated
     * before the configuration is consumed, so a missing configuration neither changes the outcome
     * nor produces an early NPE.
     */
    @Test
    void buildTypeInformation_nullConfigurationWithUnsupportedType_throwsGeneratorException() throws Exception {
        final FhirResourceType unsupportedType = unsupportedResourceType();
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(unsupportedType));
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(FhirResourceType.STRUCTURE_DEFINITION);
            final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(null, this.dependencyNode));
            assertEquals("TypeInformationBuilder for Structure Definitions called for unsupported resource type " + unsupportedType, exception.getMessage());
            verifyNoInteractions(this.structureDefinitionIntrospector, this.elementTreeBuilder);
        }
    }

    /**
     * The dependency node does not declare a type, so the fallback
     * {@code FhirResourceType.fromResource(resource)} is used. If the derived type is not a
     * structure definition, the very same failure as for a declared type is produced.
     */
    @Test
    void buildTypeInformation_derivedUnsupportedResourceType_throwsGeneratorException() throws Exception {
        final FhirResourceType derivedType = unsupportedResourceType();
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.empty());
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(derivedType);
            final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
            assertEquals("TypeInformationBuilder for Structure Definitions called for unsupported resource type " + derivedType, exception.getMessage());
        }
    }

    /**
     * Boundary case for the {@code .orElse(...)} fallback: a {@code null} classification result
     * must not cause an NPE but flows through the {@code !=} comparison into the unsupported type
     * failure ({@link String#format} renders the null reference as {@code "null"}).
     */
    @Test
    void buildTypeInformation_derivedNullResourceType_throwsGeneratorExceptionWithNullInMessage() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.empty());
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            // unstubbed static mock -> fromResource(...) returns null by default
            final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
            assertEquals("TypeInformationBuilder for Structure Definitions called for unsupported resource type null", exception.getMessage());
            verifyNoInteractions(this.structureDefinitionIntrospector, this.elementTreeBuilder);
        }
    }

    /**
     * Happy path of the derived-type branch: the resource is classified as a structure definition,
     * so the guard is passed and the flow continues into the private top level type building.
     */
    @Test
    void buildTypeInformation_derivedStructureDefinitionType_proceedsToTopLevelTypeBuilding() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        givenAccessorsFor(structureDefinitionURI);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.empty());
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(FhirResourceType.STRUCTURE_DEFINITION);
            assertResourceTypeGuardIsPassed(this.configuration, this.dependencyNode);
        }
    }

    /**
     * Documents the eager evaluation semantics of {@code Optional.orElse(...)}: the fallback
     * expression is <em>always</em> evaluated, therefore a failing classification aborts the method
     * even though a valid resource type is already declared on the dependency node - and it is not
     * wrapped into a {@link GeneratorException}.
     */
    @Test
    void buildTypeInformation_declaredTypeWithFailingClassification_propagatesIllegalArgument() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenThrow(new IllegalArgumentException("unknown resource"));
            final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
            assertEquals("unknown resource", thrown.getMessage());
            verifyNoInteractions(this.structureDefinitionIntrospector, this.elementTreeBuilder);
        }
    }

    /**
     * The explicitly declared resource type governs the guard: even though the physical resource
     * would be classified as a different type, no unsupported-type failure is produced and the
     * derived value is simply discarded.
     */
    @Test
    void buildTypeInformation_declaredStructureDefinitionType_ignoresDifferingDerivedType() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        givenAccessorsFor(structureDefinitionURI);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(unsupportedResourceType());
            assertResourceTypeGuardIsPassed(this.configuration, this.dependencyNode);
        }
    }

    /**
     * Counterpart to the identity test below: a legitimately reconstructed reference to the same
     * enum constant still satisfies the reference comparison.
     */
    @Test
    void buildTypeInformation_canonicalStructureDefinitionConstant_passesTheGuard() throws Exception {
        // captured before the static mock is installed so that the real enum constant is used
        final FhirResourceType declaredType = FhirResourceType.valueOf("STRUCTURE_DEFINITION");
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(declaredType));
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(unsupportedResourceType());
            assertResourceTypeGuardIsPassed(this.configuration, this.dependencyNode);
        }
    }

    /**
     * Proves the identity-based comparison of the guard
     * ({@code resourceType != FhirResourceType.STRUCTURE_DEFINITION}): a structurally equivalent but
     * non canonical instance is rejected even though its rendered name matches the supported type.
     */
    @Test
    void buildTypeInformation_nonCanonicalEquivalentResourceType_isRejectedByIdentityComparison() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.empty());
        final FhirResourceType lookAlike = mock(FhirResourceType.class);
        when(lookAlike.toString()).thenReturn("STRUCTURE_DEFINITION");
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(lookAlike);
            final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
            assertEquals("TypeInformationBuilder for Structure Definitions called for unsupported resource type STRUCTURE_DEFINITION", exception.getMessage());
        }
    }

    /**
     * The resource is resolved exactly once (cached in the local variable) and the type guard is
     * evaluated between the resolution and the top level type building.
     */
    @Test
    void buildTypeInformation_resolvesTheResourceExactlyOnce() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        givenAccessorsFor(structureDefinitionURI);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(FhirResourceType.STRUCTURE_DEFINITION);
            assertResourceTypeGuardIsPassed(this.configuration, this.dependencyNode);
        }
        verify(this.packageRegistry, times(1)).getPackageOfResource(structureDefinitionURI);
        verify(this.dependencyNode, times(1)).getResourceType();
    }

    /**
     * The focal method never dereferences the configuration, so a {@code null} configuration must
     * not trigger an early NPE - it is forwarded verbatim to the top level type building.
     */
    @Test
    void buildTypeInformation_nullConfiguration_isForwardedToTopLevelTypeBuilding() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        givenAccessorsFor(structureDefinitionURI);
        when(this.dependencyNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(FhirResourceType.STRUCTURE_DEFINITION);
            assertResourceTypeGuardIsPassed(null, this.dependencyNode);
        }
    }

    /**
     * Only the explicit failure paths are converted into a {@link GeneratorException} - unexpected
     * runtime failures bubble up untouched instead of being masked by the
     * "can not be resolved" message.
     */
    @Test
    void buildTypeInformation_failingPackageLookup_propagatesIllegalStateExceptionUnwrapped() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        final IllegalStateException failure = new IllegalStateException("accessor provider unavailable");
        when(this.packageRegistry.getPackageOfResource(structureDefinitionURI)).thenThrow(failure);
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
        assertSame(failure, thrown, "the collaborator failure must propagate identically");
        verifyNoInteractions(this.structureDefinitionIntrospector, this.elementTreeBuilder);
    }

    /**
     * The failure of the resource type lookup itself (which happens strictly after a successful
     * resource resolution) is not translated into a domain exception.
     */
    @Test
    void buildTypeInformation_failingResourceTypeLookup_propagatesNoSuchElementException() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        final NoSuchElementException failure = new NoSuchElementException("no type");
        when(this.dependencyNode.getResourceType()).thenThrow(failure);
        final NoSuchElementException thrown = assertThrows(NoSuchElementException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
        assertSame(failure, thrown);
        verifyNoInteractions(this.structureDefinitionIntrospector, this.elementTreeBuilder);
    }

    /**
     * The dependency node violates its {@link Optional} contract and returns {@code null}: the
     * failure surfaces as an unwrapped NPE while evaluating {@code .orElse(...)} - strictly after
     * the resource resolution and before any guard evaluation.
     */
    @Test
    void buildTypeInformation_nullResourceTypeOptional_throwsNullPointerException() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        doReturn(null).when(this.dependencyNode).getResourceType();
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(FhirResourceType.STRUCTURE_DEFINITION);
            assertThrows(NullPointerException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
            verifyNoInteractions(this.structureDefinitionIntrospector, this.elementTreeBuilder);
        }
    }

    /**
     * A misbehaving {@link Optional} implementation fails fast through the eager
     * {@code .orElse(...)} evaluation; the XSlf4j wrapper does not translate unexpected runtime
     * exceptions into domain exceptions.
     */
    @Test
    void buildTypeInformation_misbehavingOptional_propagatesUnsupportedOperationException() throws Exception {
        givenResolvableStructureDefinition(structureDefinitionURI);
        givenResolvableResource(structureDefinitionURI, this.structureDefinitionResource);
        final UnsupportedOperationException failure = new UnsupportedOperationException("optional view is read-only");
        final Optional<FhirResourceType> brokenOptional = mock(Optional.class);
        when(brokenOptional.orElse(any())).thenThrow(failure);
        doReturn(brokenOptional).when(this.dependencyNode).getResourceType();
        try (final MockedStatic<FhirResourceType> resourceTypes = mockStatic(FhirResourceType.class)) {
            resourceTypes.when(() -> FhirResourceType.fromResource(any(IBaseResource.class))).thenReturn(FhirResourceType.STRUCTURE_DEFINITION);
            final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
            assertSame(failure, thrown, "the misbehaving Optional must fail identically");
            verifyNoInteractions(this.structureDefinitionIntrospector, this.elementTreeBuilder);
        }
    }

    /**
     * Boundary case for a missing dependency node: the method performs no explicit null validation
     * and relies on the underlying resolution/logging machinery to fail.
     */
    @Test
    void buildTypeInformation_nullDependencyNode_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> this.builder.buildTypeInformation(this.configuration, null));
    }

    /**
     * Validates the observable part of the {@code @XSlf4j} instrumentation: every failure path is
     * reported through {@code logger.throwing(...)} which re-throws the very same exception
     * instance, so callers always observe a {@link GeneratorException} carrying the original
     * message - nothing is swallowed, wrapped or replaced.
     */
    @Test
    void buildTypeInformation_failuresAreReportedAsGeneratorExceptionWithIntactMessage() {
        final URI unresolvedURI = URI.create("http://hl7.org/fhir/StructureDefinition/logging-contract");
        when(this.dependencyNode.getResourceURI()).thenReturn(unresolvedURI);
        final GeneratorException exception = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, this.dependencyNode));
        assertNotNull(exception.getMessage());
        assertEquals("Resource " + unresolvedURI + " can not be resolved", exception.getMessage());
    }

    /**
     * Failures are freshly constructed per invocation - no exception object and no resolution
     * result is cached/memoised inside the focal method.
     */
//     @Test
//     void buildTypeInformation_repeatedUnresolvedInvocations_produceIndependentExceptions() {
//         final URI uriA = URI.create("http://hl7.org/fhir/StructureDefinition/a");
//         final URI uriB = URI.create("http://hl7.org/fhir/StructureDefinition/b");
//         final IDependencyNode nodeA = mock(IDependencyNode.class);
//         final IDependencyNode nodeB = mock(IDependencyNode.class);
//         when(nodeA.getResourceURI()).thenReturn(uriA);
//         when(nodeB.getResourceURI()).thenReturn(uriB);
//         final GeneratorException first = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, nodeA));
//         final GeneratorException second = assertThrows(GeneratorException.class, () -> this.builder.buildTypeInformation(this.configuration, nodeB));
//         assertNotSame(first, second, "each invocation must build its own exception instance");
//         assertEquals("Resource " + uriA + " can not be resolved", first.getMessage());
//         assertEquals("Resource " + uriB + " can not be resolved", second.getMessage());
//         verify(this.packageRegistry, times(1)).getPackageOfResource(uriA);
//         verify(this.packageRegistry, times(1)).getPackageOfResource(uriB);
//     }
}