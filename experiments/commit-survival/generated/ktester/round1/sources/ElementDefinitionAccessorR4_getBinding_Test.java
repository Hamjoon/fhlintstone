package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.times;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getBinding_Test {

    @Mock
    private IAccessorCache cache;

    @Mock
    private ElementDefinition elementDefinition;

    private ElementDefinitionAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a target class instance wired with its only dependency (the accessor cache)
        // and the wrapped FHIR object.
        this.accessor = new ElementDefinitionAccessorR4(this.cache, this.elementDefinition);
        assertNotNull(this.accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test; the mocks are managed by
        // the Mockito extension and are recreated for every test.
        this.accessor = null;
    }

    private static ElementDefinitionAccessorR4 constructQuietly(final IAccessorCache cache, final ElementDefinition model) {
        try {
            return new ElementDefinitionAccessorR4(cache, model);
        } catch (RuntimeException instantiationFailure) {
            return null;
        }
    }

//     static Stream<Arguments> elementDefinitionsWithBinding() {
//         return Stream.of(Arguments.of("lazily created binding component with value set", createLazyBinding()), Arguments.of("fully populated binding component", new ElementDefinition().setPath("Patient.name").getBindingElement().setValueSet("http://example.org/ValueSet/full").setStrength(ElementDefinition.BindingStrength.REQUIRED).setDescription("full binding")), Arguments.of("binding component with target profiles only", new ElementDefinition().setPath("Patient.identifier").getBindingElement().addTargetProfile("http://example.org/StructureDefinition/patient")));
//     }

//     private static ElementDefinition createLazyBinding() {
//         final ElementDefinition elementDefinition = new ElementDefinition().setPath("Patient.name");
//         elementDefinition.getBindingElement().setValueSet("http://example.org/ValueSet/lazy");
//         return elementDefinition;
//     }

    static Stream<Arguments> elementDefinitionsWithoutBinding() {
        return Stream.of(Arguments.of("only path/max/min populated", new ElementDefinition().setPath("Patient.name").setMax("1..1").setMin(0)), Arguments.of("completely empty", new ElementDefinition()));
    }

    @Test
    @DisplayName("getBinding() returns an empty Optional if the wrapped ElementDefinition has no binding")
    void test_GetBinding_WithoutValue() {
        // Given
        when(this.elementDefinition.hasBinding()).thenReturn(false);
        // When
        final Optional<IElementDefinitionBindingComponentAccessor> result = this.accessor.getBinding();
        // Then
        assertAll(() -> assertThat(result).isEmpty(), () -> verify(this.elementDefinition).hasBinding(), () -> verifyNoInteractions(this.cache));
    }

    @Test
    @DisplayName("getBinding() returns the cached binding accessor if a binding is present")
    void test_GetBinding_WithValue() {
        // Given
        final ElementDefinitionBindingComponent binding = mock(ElementDefinitionBindingComponent.class);
        final IElementDefinitionBindingComponentAccessor wrappedBinding = mock(IElementDefinitionBindingComponentAccessor.class);
        when(this.elementDefinition.hasBinding()).thenReturn(true);
        when(this.elementDefinition.getBinding()).thenReturn(binding);
        when(this.cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class)).thenReturn(wrappedBinding);
        // When
        final Optional<IElementDefinitionBindingComponentAccessor> result = this.accessor.getBinding();
        // Then
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result).contains(wrappedBinding), () -> verify(this.elementDefinition).hasBinding(), () -> verify(this.elementDefinition).getBinding(), () -> verify(this.cache).getAccessor(binding, IElementDefinitionBindingComponentAccessor.class));
    }

    @Test
    @DisplayName("getBinding() is idempotent and always returns the same accessor")
    void test_GetBinding_IsIdempotent() {
        // Given
        final ElementDefinitionBindingComponent binding = mock(ElementDefinitionBindingComponent.class);
        final IElementDefinitionBindingComponentAccessor wrappedBinding = mock(IElementDefinitionBindingComponentAccessor.class);
        when(this.elementDefinition.hasBinding()).thenReturn(true);
        when(this.elementDefinition.getBinding()).thenReturn(binding);
        when(this.cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class)).thenReturn(wrappedBinding);
        // When
        final Optional<IElementDefinitionBindingComponentAccessor> first = this.accessor.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> second = this.accessor.getBinding();
        // Then
        assertAll(() -> assertThat(first).contains(wrappedBinding), () -> assertThat(second).contains(wrappedBinding), () -> assertThat(first).isEqualTo(second));
    }

    @Test
    @DisplayName("getBinding() propagates an exception thrown by the wrapped ElementDefinition")
    void test_GetBinding_WrappedObjectThrows() {
        final IllegalStateException corruptedModel = new IllegalStateException("corrupted model");
        when(this.elementDefinition.hasBinding()).thenThrow(corruptedModel);
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.accessor.getBinding());
        assertAll(() -> assertSame(corruptedModel, thrown), () -> verifyNoInteractions(this.cache));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("elementDefinitionsWithBinding")
    @DisplayName("getBinding() wraps the cached accessor whenever hasBinding() is true (content independent)")
    void test_GetBinding_WithBindingComponent_ReturnsCachedAccessor(final String description, final ElementDefinition elementDefinition) {
        final IElementDefinitionBindingComponentAccessor bindingAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        final ElementDefinitionBindingComponent binding = elementDefinition.getBinding();
        when(this.cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class)).thenReturn(bindingAccessor);
        final ElementDefinitionAccessorR4 localAccessor = new ElementDefinitionAccessorR4(this.cache, elementDefinition);
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        assertAll(() -> assertThat(elementDefinition.hasBinding()).isTrue(), () -> assertThat(result).isPresent(), () -> assertThat(result.get()).isSameAs(bindingAccessor), () -> verify(this.cache, times(1)).getAccessor(binding, IElementDefinitionBindingComponentAccessor.class));
    }

    @Test
    @DisplayName("getBinding() delegates exactly once with the very same BindingComponent instance")
    void test_GetBinding_DelegatesToCacheExactlyOnce() {
        final ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent().setValueSet("http://example.org/ValueSet/cs");
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Patient.name");
        elementDefinition.setBinding(binding);
        final IElementDefinitionBindingComponentAccessor cachedAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(this.cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class)).thenReturn(cachedAccessor);
        final ElementDefinitionAccessorR4 localAccessor = new ElementDefinitionAccessorR4(this.cache, elementDefinition);
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        assertAll(() -> assertThat(result).contains(cachedAccessor), () -> assertThat(elementDefinition.getBinding()).isSameAs(binding), () -> verify(this.cache, times(1)).getAccessor(binding, IElementDefinitionBindingComponentAccessor.class));
    }

    @Test
    @DisplayName("getBinding() mirrors ElementDefinition#hasBinding() for an instantiated but empty BindingComponent")
    void test_GetBinding_EmptyBindingComponent_MirrorsHasBinding() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setBinding(new ElementDefinitionBindingComponent());
        final boolean reportedPresence = elementDefinition.hasBinding();
        final IElementDefinitionBindingComponentAccessor cachedAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        final ElementDefinitionAccessorR4 localAccessor = new ElementDefinitionAccessorR4(this.cache, elementDefinition);
        if (reportedPresence) {
            when(this.cache.getAccessor(elementDefinition.getBinding(), IElementDefinitionBindingComponentAccessor.class)).thenReturn(cachedAccessor);
            final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
            assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result).contains(cachedAccessor), () -> verify(this.cache, times(1)).getAccessor(elementDefinition.getBinding(), IElementDefinitionBindingComponentAccessor.class));
        } else {
            assertThat(localAccessor.getBinding()).isEmpty();
            verifyNoInteractions(this.cache);
        }
    }

    @Test
    @DisplayName("getBinding() propagates a NullPointerException if the cache cannot provide an accessor")
    void test_GetBinding_CacheReturnsNull_ThrowsNullPointerException() {
        final ElementDefinitionBindingComponent binding = mock(ElementDefinitionBindingComponent.class);
        when(this.elementDefinition.hasBinding()).thenReturn(true);
        when(this.elementDefinition.getBinding()).thenReturn(binding);
        when(this.cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class)).thenReturn(null);
        assertThatThrownBy(() -> this.accessor.getBinding()).isInstanceOf(NullPointerException.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("elementDefinitionsWithoutBinding")
    @DisplayName("getBinding() returns Optional.empty() and never consults the cache without a binding")
    void test_GetBinding_WithoutBindingComponent_ReturnsEmptyOptional(final String description, final ElementDefinition elementDefinition) {
        final ElementDefinitionAccessorR4 localAccessor = new ElementDefinitionAccessorR4(this.cache, elementDefinition);
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        assertAll(() -> assertThat(elementDefinition.hasBinding()).isFalse(), () -> assertThat(result).isEmpty(), () -> verifyNoInteractions(this.cache));
    }

    @Test
    @DisplayName("getBinding() reflects the live state of the wrapped ElementDefinition (binding removed)")
    void test_GetBinding_ReflectsLiveStateOfWrappedElement() {
        final ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent().setValueSet("http://example.org/ValueSet/cs");
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Patient.name");
        elementDefinition.setBinding(binding);
        final IElementDefinitionBindingComponentAccessor cachedAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(this.cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class)).thenReturn(cachedAccessor);
        final ElementDefinitionAccessorR4 localAccessor = new ElementDefinitionAccessorR4(this.cache, elementDefinition);
        final Optional<IElementDefinitionBindingComponentAccessor> first = localAccessor.getBinding();
        elementDefinition.setBinding(null);
        final Optional<IElementDefinitionBindingComponentAccessor> second = localAccessor.getBinding();
        assertAll(() -> assertThat(first).contains(cachedAccessor), () -> assertThat(second).isEmpty(), () -> verify(this.cache, times(1)).getAccessor(binding, IElementDefinitionBindingComponentAccessor.class));
    }

    @Test
    @DisplayName("getBinding() fails fast when the accessor is created with a null ElementDefinition")
    void test_GetBinding_NullModel_FailFast() {
        final ElementDefinitionAccessorR4 candidate = constructQuietly(this.cache, null);
        if (candidate == null) {
            verifyNoInteractions(this.cache);
            return;
        }
        final ElementDefinitionAccessorR4 localAccessor = candidate;
        assertThatThrownBy(() -> localAccessor.getBinding()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("getBinding() throws NullPointerException when the final model field is nullified via reflection")
    void test_GetBinding_NullFieldViaReflection_ThrowsNullPointerException() throws Exception {
        final Field field = ElementDefinitionAccessorR4.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(this.accessor, null);
        assertAll(() -> assertThatThrownBy(() -> this.accessor.getBinding()).isInstanceOf(NullPointerException.class), () -> verifyNoInteractions(this.cache));
    }
}