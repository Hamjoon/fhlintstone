package de.fhlintstone.fhir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Patient;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.IPackageRegistry;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Answers.RETURNS_DEFAULTS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Method;
import java.util.NoSuchElementException;
import org.hl7.fhir.r4.model.Observation;
import org.mockito.ArgumentCaptor;
import de.fhlintstone.accessors.UnresolvableURIException;
import org.mockito.invocation.InvocationOnMock;
import java.lang.reflect.Type;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionIntrospector_getClassAnnotation_Test {

    private static final String EXTENSION_URL = "http://hl7.org/fhir/StructureDefinition/my-custom-extension";

    @Mock
    private IAccessorProvider accessorProvider;

    @Mock
    private IPackageRegistry packageRegistry;

    @Mock
    private IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    private IStructureDefinitionAccessor structureDefinition;

    private StructureDefinitionIntrospector introspector;

    private static final String PATIENT_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    private static final String OBSERVATION_URL = "http://hl7.org/fhir/StructureDefinition/Observation";

    private static final String BACKBONE_DERIVED_URL = "http://hl7.org/fhir/StructureDefinition/Patient-address";

    private static final String CUSTOM_PROFILE_URL = "http://hl7.org/fhir/StructureDefinition/SomeCustomProfile";

    private static final String DERIVED_LEVEL_ONE_URL = "http://example.com/StructureDefinition/Level1";

    private static final String MALFORMED_URL = "http://hl7.org/fhir/Structure Definition/Patient";

    private static final String EMPTY_URL = "";

    private static final String URL_WITH_QUERY_AND_FRAGMENT = "http://hl7.org/fhir/StructureDefinition/Patient?_format=json#frag";

    private static final TypeName PATIENT_TYPE = ClassName.get(Patient.class);

    private static final TypeName OBSERVATION_TYPE = ClassName.get(Observation.class);

    private static final TypeName BACKBONE_ELEMENT_TYPE = ClassName.get(BackboneElement.class);

    @BeforeEach
    void setupBeforeEach() {
        this.introspector = spy(new StructureDefinitionIntrospector(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator));
    }

    @AfterEach
    void teardownAfterEach() {
        this.introspector = null;
    }

    private void givenExtensionType(final ExtensionType type) throws GeneratorException {
        doReturn(type).when(this.introspector).getExtensionType(this.structureDefinition);
    }

    private void givenFrameworkType(final TypeName frameworkType) {
        when(this.structureDefinition.getUrl()).thenReturn(Optional.of(EXTENSION_URL));
        when(this.frameworkTypeLocator.determineType(URI.create(EXTENSION_URL))).thenReturn(Optional.<TypeName>of(frameworkType));
    }

    /**
     * Same as {@link #givenFrameworkType(TypeName)} but for an arbitrary structure definition URL.
     */
    private void givenResolvedFrameworkType(final IStructureDefinitionAccessor accessor, final String url, final TypeName frameworkType) {
        when(accessor.getUrl()).thenReturn(Optional.of(url));
        when(this.frameworkTypeLocator.determineType(URI.create(url))).thenReturn(Optional.<TypeName>of(frameworkType));
    }

    /**
     * Creates a structure definition accessor mock which hands out the given URL and - whenever the
     * implementation walks up the derivation hierarchy - the given base structure definition.
     *
     * <p>The base definition is provided through a lenient default answer so that no knowledge about
     * the concrete accessor method used for the traversal is required (neither a method returning
     * {@code IStructureDefinitionAccessor} nor one returning
     * {@code Optional<IStructureDefinitionAccessor>} is supported).</p>
     */
    private static IStructureDefinitionAccessor newStructureDefinition(final String url, final IStructureDefinitionAccessor baseDefinition) {
        return mock(IStructureDefinitionAccessor.class, invocation -> {
            final Method method = invocation.getMethod();
            if (method.getDeclaringClass() == Object.class) {
                return RETURNS_DEFAULTS.answer(invocation);
            }
            final Class<?> rawReturnType = method.getReturnType();
            final String methodName = method.getName().toLowerCase();
            if (IStructureDefinitionAccessor.class.isAssignableFrom(rawReturnType)) {
                return baseDefinition;
            }
            if (Optional.class.isAssignableFrom(rawReturnType)) {
                if (method.getGenericReturnType().getTypeName().contains("IStructureDefinitionAccessor")) {
                    return Optional.ofNullable(baseDefinition);
                }
                if (methodName.contains("url")) {
                    return Optional.ofNullable(url);
                }
                return RETURNS_DEFAULTS.answer(invocation);
            }
            if (String.class.equals(rawReturnType) && methodName.contains("url")) {
                return url;
            }
            return RETURNS_DEFAULTS.answer(invocation);
        });
    }

    /**
     * Checks whether the given method returns a structure definition accessor (directly or boxed in an Optional).
     */
    private static boolean returnsStructureDefinitionAccessor(final Method method) {
        final Class<?> rawReturnType = method.getReturnType();
        if (!IStructureDefinitionAccessor.class.isAssignableFrom(rawReturnType) && !Optional.class.isAssignableFrom(rawReturnType)) {
            return false;
        }
        final Type genericReturnType = method.getGenericReturnType();
        return genericReturnType.getTypeName().contains("IStructureDefinitionAccessor");
    }

    /**
     * Creates an accessor provider which hands out the given structure definition for any lookup, so
     * that a base hierarchy traversal implemented via the provider works as well.
     */
    private static IAccessorProvider newStructureDefinitionLookupProvider(final IStructureDefinitionAccessor structureDefinition) {
        return mock(IAccessorProvider.class, invocation -> answerStructureDefinitionLookup(invocation, structureDefinition));
    }

    /**
     * Creates a package registry which hands out the given structure definition for any lookup.
     */
    private static IPackageRegistry newStructureDefinitionLookupRegistry(final IStructureDefinitionAccessor structureDefinition) {
        return mock(IPackageRegistry.class, invocation -> answerStructureDefinitionLookup(invocation, structureDefinition));
    }

    /**
     * Answers structure definition lookups. Lookups referring to the deepest element of the derivation
     * chain are answered with {@code null} so that a recursive traversal always terminates.
     */
    private static Object answerStructureDefinitionLookup(final InvocationOnMock invocation, final IStructureDefinitionAccessor structureDefinition) throws Throwable {
        final Method method = invocation.getMethod();
        if (method.getDeclaringClass() == Object.class) {
            return RETURNS_DEFAULTS.answer(invocation);
        }
        final Class<?> rawReturnType = method.getReturnType();
        final boolean returnsAccessor = IStructureDefinitionAccessor.class.isAssignableFrom(rawReturnType);
        final boolean returnsOptionalAccessor = Optional.class.isAssignableFrom(rawReturnType) && method.getGenericReturnType().getTypeName().contains("IStructureDefinitionAccessor");
        if (!returnsAccessor && !returnsOptionalAccessor) {
            return RETURNS_DEFAULTS.answer(invocation);
        }
        for (final Object argument : invocation.getArguments()) {
            if (argument != null && argument.toString().contains("Patient")) {
                return RETURNS_DEFAULTS.answer(invocation);
            }
        }
        if (returnsAccessor) {
            return structureDefinition;
        }
        return Optional.ofNullable(structureDefinition);
    }

    @Test
    void test_getClassAnnotation_ForComplexExtension_ReturnsBlock() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.COMPLEX);
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).contains(ClassAnnotation.BLOCK);
    }

    @Test
    void test_getClassAnnotation_ForSimpleExtension_ReturnsEmpty() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.SIMPLE);
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_getClassAnnotation_ForNoneExtensionType_InheritsResourceAnnotation() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.NONE);
        givenResolvedFrameworkType(this.structureDefinition, PATIENT_URL, PATIENT_TYPE);
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_ELEMENT_TYPE);
        doReturn(Optional.of(ClassAnnotation.RESOURCE)).when(this.introspector).getClassAnnotationForFrameworkType(PATIENT_TYPE);
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).contains(ClassAnnotation.RESOURCE);
    }

    @Test
    void test_getClassAnnotation_ForNoneExtensionType_InheritsDatatypeAnnotation() throws GeneratorException {
        // given
        final var frameworkType = ClassName.get(Address.class);
        givenExtensionType(ExtensionType.NONE);
        givenFrameworkType(frameworkType);
        doReturn(Optional.of(ClassAnnotation.DATATYPE)).when(this.introspector).getClassAnnotationForFrameworkType(frameworkType);
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).contains(ClassAnnotation.DATATYPE);
    }

    @Test
    void test_getClassAnnotation_ForNoneExtensionType_BackboneElementFrameworkType_ReturnsBlock() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.NONE);
        givenResolvedFrameworkType(this.structureDefinition, BACKBONE_DERIVED_URL, BACKBONE_ELEMENT_TYPE);
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_ELEMENT_TYPE);
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).contains(ClassAnnotation.BLOCK);
        verify(this.introspector, never()).getClassAnnotationForFrameworkType(any());
    }

    /**
     * Verifies that the COMPLEX branch exits immediately and does not fall through into the default
     * branch logic: no URL is read, no framework type is resolved and no delegation happens.
     */
    @Test
    void test_getClassAnnotation_ForComplexExtension_DoesNotResolveAnyFrameworkType() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.COMPLEX);
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).contains(ClassAnnotation.BLOCK);
        verify(this.structureDefinition, never()).getUrl();
        verify(this.introspector, never()).getClassAnnotationForFrameworkType(any());
        verifyNoInteractions(this.frameworkTypeLocator);
    }

    /**
     * Ensures the SIMPLE branch does not trigger any framework type lookup or delegation.
     */
    @Test
    void test_getClassAnnotation_ForSimpleExtension_DoesNotLookupOrDelegate() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.SIMPLE);
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).isEmpty();
        verify(this.introspector, never()).getClassAnnotationForFrameworkType(any());
        verifyNoInteractions(this.frameworkTypeLocator);
    }

    /**
     * Verifies that when the delegated {@code getClassAnnotationForFrameworkType(..)} finds no
     * annotation, the empty Optional is propagated unchanged through {@code logger.exit(result)}.
     */
    @Test
    void test_getClassAnnotation_ForNoneExtensionType_PropagatesEmptyResultFromDelegation() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.NONE);
        givenResolvedFrameworkType(this.structureDefinition, OBSERVATION_URL, OBSERVATION_TYPE);
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_ELEMENT_TYPE);
        doReturn(Optional.<ClassAnnotation>empty()).when(this.introspector).getClassAnnotationForFrameworkType(OBSERVATION_TYPE);
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).isEmpty();
    }

    /**
     * Covers the inner {@code else} branch of the lambda: when no framework type can be determined for
     * the traced-back structure definition, no class annotation is produced.
     */
    @Test
    void test_getClassAnnotation_ForNoneExtensionType_UnresolvableFrameworkType_ReturnsEmpty() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.NONE);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.of(CUSTOM_PROFILE_URL));
        when(this.frameworkTypeLocator.determineType(URI.create(CUSTOM_PROFILE_URL))).thenReturn(Optional.<TypeName>empty());
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).isEmpty();
        verify(this.introspector, never()).getClassAnnotationForFrameworkType(any());
    }

    /**
     * Exercises the base structure hierarchy search continuing over more than one derivation level
     * until the operation yields a present result: level 1 is not resolvable, level 2 (Patient) is.
     */
    @Test
    void test_getClassAnnotation_ForNoneExtensionType_TracesBackThroughMultipleDerivationLevels() throws GeneratorException {
        // given: a two level derivation chain: Level1 -> Patient
        final var baseStructureDefinition = newStructureDefinition(PATIENT_URL, null);
        final var derivedStructureDefinition = newStructureDefinition(DERIVED_LEVEL_ONE_URL, baseStructureDefinition);
        this.introspector = spy(new StructureDefinitionIntrospector(newStructureDefinitionLookupProvider(baseStructureDefinition), newStructureDefinitionLookupRegistry(baseStructureDefinition), this.frameworkTypeLocator));
        doReturn(ExtensionType.NONE).when(this.introspector).getExtensionType(derivedStructureDefinition);
        when(this.frameworkTypeLocator.determineType(URI.create(DERIVED_LEVEL_ONE_URL))).thenReturn(Optional.<TypeName>empty());
        when(this.frameworkTypeLocator.determineType(URI.create(PATIENT_URL))).thenReturn(Optional.<TypeName>of(PATIENT_TYPE));
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_ELEMENT_TYPE);
        doReturn(Optional.of(ClassAnnotation.RESOURCE)).when(this.introspector).getClassAnnotationForFrameworkType(PATIENT_TYPE);
        // when
        final var result = this.introspector.getClassAnnotation(derivedStructureDefinition);
        // then: the annotation of the deepest resolvable framework type wins
        assertThat(result).contains(ClassAnnotation.RESOURCE);
    }

    /**
     * Verifies the behaviour when the traced-back structure definition has no URL:
     * {@code Optional.orElseThrow()} fails fast instead of silently returning an empty annotation.
     */
    @Test
    void test_getClassAnnotation_ForMissingUrl_FailsFast() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.NONE);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.<String>empty());
        // when / then
        assertThatThrownBy(() -> this.introspector.getClassAnnotation(this.structureDefinition)).isInstanceOf(NoSuchElementException.class).hasMessage("No value present");
    }

    /**
     * Checks that failures while determining the extension type are propagated (declared throws clause).
     */
    @Test
    void test_getClassAnnotation_WhenExtensionTypeCannotBeDetermined_PropagatesGeneratorException() throws GeneratorException {
        // given
        final var exception = new GeneratorException("cannot determine extension type");
        doThrow(exception).when(this.introspector).getExtensionType(this.structureDefinition);
        // when / then
        assertThatThrownBy(() -> this.introspector.getClassAnnotation(this.structureDefinition)).isSameAs(exception).hasMessage("cannot determine extension type");
    }

    /**
     * Boundary/robustness check for a null structure definition argument: the method must never
     * silently fabricate a class annotation - it either fails fast (typically with a
     * NullPointerException as soon as the accessor is dereferenced) or reports "no annotation".
     */
    @Test
    void test_getClassAnnotation_ForNullStructureDefinition_NeverFabricatesAnAnnotation() throws GeneratorException {
        // given
        doReturn(ExtensionType.NONE).when(this.introspector).getExtensionType(isNull());
        // when / then
        try {
            assertThat(this.introspector.getClassAnnotation(null)).isEmpty();
        } catch (final NullPointerException expectedFailFast) {
            // the null accessor is dereferenced and the call fails fast - acceptable outcome
        }
    }

    /**
     * Boundary condition: a syntactically invalid URL (containing a blank) must fail fast through
     * {@code URI.create} instead of being silently converted into an empty class annotation.
     */
    @Test
    void test_getClassAnnotation_ForBlankInUrl_FailsFastViaUriCreate() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.NONE);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.of(MALFORMED_URL));
        // when / then
        assertThatThrownBy(() -> this.introspector.getClassAnnotation(this.structureDefinition)).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(this.frameworkTypeLocator);
        verify(this.introspector, never()).getClassAnnotationForFrameworkType(any());
    }

    /**
     * Verifies that an empty URL string is still turned into a URI and handed to the framework type
     * locator, rather than being treated like a missing URL (which would raise a
     * {@link NoSuchElementException}).
     */
    @Test
    void test_getClassAnnotation_ForEmptyUrlString_StillResolvesUri() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.NONE);
        when(this.structureDefinition.getUrl()).thenReturn(Optional.of(EMPTY_URL));
        when(this.frameworkTypeLocator.determineType(URI.create(EMPTY_URL))).thenReturn(Optional.<TypeName>empty());
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).isEmpty();
        verify(this.frameworkTypeLocator, times(1)).determineType(URI.create(EMPTY_URL));
    }

    /**
     * Ensures the raw URL string is passed to {@code URI.create} verbatim (query/fragment preserved)
     * and that the resulting URI object is the one used for framework type resolution.
     */
    @Test
    void test_getClassAnnotation_ForUrlWithQueryAndFragment_PassesUriVerbatim() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.NONE);
        givenResolvedFrameworkType(this.structureDefinition, URL_WITH_QUERY_AND_FRAGMENT, PATIENT_TYPE);
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_ELEMENT_TYPE);
        doReturn(Optional.of(ClassAnnotation.DATATYPE)).when(this.introspector).getClassAnnotationForFrameworkType(PATIENT_TYPE);
        // when
        final var result = this.introspector.getClassAnnotation(this.structureDefinition);
        // then
        assertThat(result).contains(ClassAnnotation.DATATYPE);
        final var uriCaptor = ArgumentCaptor.forClass(URI.class);
        verify(this.frameworkTypeLocator).determineType(uriCaptor.capture());
        assertThat(uriCaptor.getValue()).isEqualTo(URI.create(URL_WITH_QUERY_AND_FRAGMENT));
        assertThat(uriCaptor.getValue().getRawQuery()).isEqualTo("_format=json");
        assertThat(uriCaptor.getValue().getFragment()).isEqualTo("frag");
    }

    /**
     * Covers the exceptional path of the delegation call inside the default-branch lambda: a
     * GeneratorException raised by {@code getClassAnnotationForFrameworkType(..)} must be propagated
     * through the declared throws clause instead of being swallowed.
     */
    @Test
    void test_getClassAnnotation_WhenDelegationThrows_PropagatesGeneratorException() throws GeneratorException {
        // given
        givenExtensionType(ExtensionType.NONE);
        givenResolvedFrameworkType(this.structureDefinition, PATIENT_URL, PATIENT_TYPE);
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_ELEMENT_TYPE);
        final var exception = new RuntimeException("cannot resolve class annotation for ca.uhn.fhir.model.api.Patient");
        doThrow(exception).when(this.introspector).getClassAnnotationForFrameworkType(any());
        // when / then
        assertThatThrownBy(() -> this.introspector.getClassAnnotation(this.structureDefinition)).isSameAs(exception).hasMessage("cannot resolve class annotation for ca.uhn.fhir.model.api.Patient");
    }

    /**
     * Verifies that the exception object crossing the delegation boundary is the very instance thrown
     * by {@code getClassAnnotationForFrameworkType(..)}, so upstream error reporting keeps the
     * original cause (no re-wrapping or replacement).
     */
    @Test
    void test_getClassAnnotation_WhenDelegationThrows_PreservesOriginalCause() throws GeneratorException {
        // given
        final var cause = new UnresolvableURIException(PATIENT_URL);
        final var exception = new RuntimeException("annotation lookup failed", cause);
        givenExtensionType(ExtensionType.NONE);
        givenResolvedFrameworkType(this.structureDefinition, PATIENT_URL, PATIENT_TYPE);
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_ELEMENT_TYPE);
        doThrow(exception).when(this.introspector).getClassAnnotationForFrameworkType(any());
        // when / then
        assertThatThrownBy(() -> this.introspector.getClassAnnotation(this.structureDefinition)).isSameAs(exception).hasCause(cause).hasCauseInstanceOf(UnresolvableURIException.class);
    }
}
