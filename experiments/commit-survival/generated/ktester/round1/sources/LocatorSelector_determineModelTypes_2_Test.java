package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verifyNoInteractions;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_determineModelTypes_2_Test {

    /**
     * Shared (static) dependency, created once for the whole test class.
     */
    private static IContextProvider sharedContextProvider;

    private IContextProvider contextProvider;

    private IElementDefinitionAccessor element;

    private Function<URI, Optional<TypeName>> preferredTypeMapper;

    private LocatorSelector selector;

    @BeforeAll
    static void setupBeforeAll() {
        sharedContextProvider = mock(IContextProvider.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        contextProvider = mock(IContextProvider.class);
        element = mock(IElementDefinitionAccessor.class);
        preferredTypeMapper = uri -> Optional.of(ClassName.get(String.class));
        selector = null;
    }

    @AfterEach
    void teardownAfterEach() {
        reset(contextProvider, element);
        contextProvider = null;
        element = null;
        preferredTypeMapper = null;
        selector = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedContextProvider = null;
    }

    /**
     * Replaces the memoized locator supplier of the given selector with a fixed stand-in locator.
     *
     * <p>The supplier is created inside {@link LocatorSelector} and resolves the release specific
     * locator lazily. Exchanging it allows to observe exactly what the focal method delivers to the
     * resolved locator (result, arguments, exceptions) without depending on the internals of
     * {@link FrameworkTypeLocatorR4}. The supplier is held in a private instance field, hence
     * reflection is required - the focal method itself is always invoked through its public API.
     */
    private static void installStandInLocator(final LocatorSelector target, final IFrameworkTypeLocator standIn) throws Exception {
        final Field supplierField = LocatorSelector.class.getDeclaredField("locatorSupplier");
        supplierField.setAccessible(true);
        supplierField.set(target, Suppliers.ofInstance(standIn));
    }

    /**
     * Asserts that two outcomes are equivalent: either both completed silently or both failed in
     * exactly the same way (same exception type and same message).
     */
    private static void assertEquivalentOutcome(final Throwable actual, final Throwable expected) {
        if (expected == null) {
            assertThat(actual).isNull();
        } else {
            assertThat(actual).isNotNull();
            assertThat(actual.getClass()).isEqualTo(expected.getClass());
            assertThat(actual.getMessage()).isEqualTo(expected.getMessage());
        }
    }

    @Test
    void test_determineModelTypes_R4_delegatesToReleaseSpecificLocator()throws Exception {
        // === Scenario 1: happy path - the locator's collection is returned unchanged ===========
        // given: a fully controlled stand-in for the resolved locator
        selector = new LocatorSelector(contextProvider);
        final var r4Locator = mock(IFrameworkTypeLocator.class);
        final var expectedTypes = mappedTypes(2);
        when(r4Locator.determineModelTypes(element, preferredTypeMapper)).thenReturn(expectedTypes);
        installStandInLocator(selector, r4Locator);
        // when
        final var actualTypes = selector.determineModelTypes(element, preferredTypeMapper);
        // then: the delegate's result is propagated unchanged (same instance, same content) and the
        //       element accessor as well as the type mapper are handed over by reference
        assertThat(actualTypes).isSameAs(expectedTypes);
        assertThat(actualTypes).hasSize(2);
        verify(r4Locator).determineModelTypes(same(element), same(preferredTypeMapper));
        // === Scenario 2: boundary - the locator finds no model types at all ====================
        selector = new LocatorSelector(contextProvider);
        final var emptyLocator = mock(IFrameworkTypeLocator.class);
        when(emptyLocator.determineModelTypes(element, preferredTypeMapper)).thenReturn(ImmutableList.of());
        installStandInLocator(selector, emptyLocator);
        // when
        final var emptyResult = selector.determineModelTypes(element, preferredTypeMapper);
        // then: an empty - but never null - collection is propagated
        assertThat(emptyResult).isNotNull();
        assertThat(emptyResult).isEmpty();
        // === Scenario 3: real R4 locator - the call is handed over to FrameworkTypeLocatorR4 ====
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        selector = new LocatorSelector(contextProvider);
        final var releaseSpecificLocator = new FrameworkTypeLocatorR4(contextProvider);
        // when
        final var actual = catchThrowable(() -> selector.determineModelTypes(element, preferredTypeMapper));
        final var expected = catchThrowable(() -> releaseSpecificLocator.determineModelTypes(element, preferredTypeMapper));
        // then: the call is handed over to the release dependent locator (R4)
        assertEquivalentOutcome(actual, expected);
    }

    @Test
    void test_determineModelTypes_unsupportedVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        selector = new LocatorSelector(contextProvider);
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.determineModelTypes(element, preferredTypeMapper));
    }

    @Test
    void test_determineModelTypes_uninitializedContext() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        selector = new LocatorSelector(contextProvider);
        // when / then
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.determineModelTypes(element, preferredTypeMapper));
    }

    @Test
    void test_determineModelTypes_locatorIsResolvedLazily() {
        // === Scenario 1: instantiation performs no work =======================================
        // given: a pristine context provider (the shared mock is reset to isolate this scenario)
        reset(sharedContextProvider);
        when(sharedContextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when: the selector is merely constructed
        final var lazySelector = new LocatorSelector(sharedContextProvider);
        // then: no interaction with the context provider happened during construction
        assertThat(lazySelector).isNotNull();
        verifyNoInteractions(sharedContextProvider);
        // when: the focal method is used for the first time
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> lazySelector.determineModelTypes(element, preferredTypeMapper));
        // then: only now the FHIR version is looked up in order to select the locator
        verify(sharedContextProvider).getFhirVersion();
        // === Scenario 2: the version lookup precedes the processing of the element =============
        final var orderedProvider = mock(IContextProvider.class);
        when(orderedProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var orderedSelector = new LocatorSelector(orderedProvider);
        verifyNoInteractions(orderedProvider);
        final var reference = new FrameworkTypeLocatorR4(orderedProvider);
        final var expected = catchThrowable(() -> reference.determineModelTypes(element, preferredTypeMapper));
        final var actual = catchThrowable(() -> orderedSelector.determineModelTypes(element, preferredTypeMapper));
        // the R4 locator - selected on the basis of the preceding version lookup - processed the element
        assertEquivalentOutcome(actual, expected);
        verify(orderedProvider, atLeastOnce()).getFhirVersion();
    }

    /**
     * Builds an immutable collection filled with opaque placeholders. The concrete
     * {@link IMappedType} instances are irrelevant for the focal method - it only forwards whatever
     * collection the resolved locator delivers - therefore arbitrary stand-ins are sufficient.
     */
    @SuppressWarnings("unchecked")
    private static ImmutableCollection<IMappedType> mappedTypes(final int amount) {
        final List<Object> placeholders = new ArrayList<>(amount);
        for (int index = 0; index < amount; index++) {
            placeholders.add(new Object());
        }
        return (ImmutableCollection<IMappedType>) (ImmutableCollection<?>) ImmutableList.copyOf(placeholders);
    }

    @Test
    void test_determineModelTypes_propagatesCheckedExceptionOfTheDelegate() throws Exception {
        // given: the resolved locator fails with a (checked) TypeLocatorException
        selector = new LocatorSelector(contextProvider);
        final var failingLocator = mock(IFrameworkTypeLocator.class);
        // the mock stands in for a specialised TypeLocatorException subclass
        final var failure = mock(TypeLocatorException.class);
        when(failure.getMessage()).thenReturn("cannot resolve type");
        when(failingLocator.determineModelTypes(element, preferredTypeMapper)).thenThrow(failure);
        installStandInLocator(selector, failingLocator);
        // when
        final var thrown = catchThrowable(() -> selector.determineModelTypes(element, preferredTypeMapper));
        // then: the very same exception instance reaches the caller - neither wrapped nor swallowed
        assertThat(thrown).isSameAs(failure);
        assertThat(thrown).isInstanceOf(TypeLocatorException.class);
        // the concrete runtime type is preserved (callers may catch the specialised subtype)
        assertThat(thrown.getClass()).isNotEqualTo(TypeLocatorException.class);
        assertThat(thrown.getMessage()).isEqualTo("cannot resolve type");
    }

    @ParameterizedTest(name = "FHIR version {0} falls into the default branch of the switch")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = { "R4" })
    void test_determineModelTypes_unsupportedFhirVersions(final FhirVersionEnum fhirVersion) {
        // given: the context provider reports a version without a locator implementation
        //        (covers e.g. DSTU2, DSTU3, R4B and R5 - only R4 is supported)
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
        selector = new LocatorSelector(contextProvider);
        // when / then: the supplier aborts with UnsupportedFHIRVersionException carrying the version
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.determineModelTypes(element, preferredTypeMapper));
        // then: the reported version was consulted, but no locator was ever resolved nor invoked
        verify(contextProvider, atLeastOnce()).getFhirVersion();
    }

    @Test
    void test_determineModelTypes_missingFhirVersion() {
        // given: the context provider cannot supply a FHIR version at all
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        selector = new LocatorSelector(contextProvider);
        // when / then: Optional.orElseThrow() fails before the switch statement is evaluated
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.determineModelTypes(element, preferredTypeMapper));
        // then: no UnsupportedFHIRVersionException is raised for an absent version
        assertThat(catchThrowable(() -> selector.determineModelTypes(element, preferredTypeMapper))).isNotInstanceOf(UnsupportedFHIRVersionException.class);
    }

    @Test
    void test_determineModelTypes_locatorSupplierIsMemoized()throws Exception {
        // === Scenario 1: a successfully resolved locator is cached =============================
        // given: the first lookup reports the supported version R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        selector = new LocatorSelector(contextProvider);
        // when: the focal method is invoked a first time (resolves and caches the R4 locator) ...
        final var firstOutcome = catchThrowable(() -> selector.determineModelTypes(element, preferredTypeMapper));
        // ... and the context provider meanwhile starts reporting an unsupported version ...
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // ... which is invoked a second time
        final var secondOutcome = catchThrowable(() -> selector.determineModelTypes(element, preferredTypeMapper));
        // then: the cached locator is reused, therefore the changed version has no effect at all
        assertEquivalentOutcome(secondOutcome, firstOutcome);
        verify(contextProvider, atLeastOnce()).getFhirVersion();
        // === Scenario 2: a failed resolution is NOT cached =====================================
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        selector = new LocatorSelector(contextProvider);
        // when / then: the unsupported version blows up ...
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.determineModelTypes(element, preferredTypeMapper));
        // given: afterwards the context provider reports a supported version
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var reference = new FrameworkTypeLocatorR4(contextProvider);
        final var expected = catchThrowable(() -> reference.determineModelTypes(element, preferredTypeMapper));
        // when: the supplier is recomputed and the R4 locator is used
        final var actual = catchThrowable(() -> selector.determineModelTypes(element, preferredTypeMapper));
        // then: the second invocation succeeds just like a directly used R4 locator
        assertEquivalentOutcome(actual, expected);
        // === Scenario 3: null arguments are forwarded verbatim ================================
        selector = new LocatorSelector(contextProvider);
        final var nullTolerantLocator = mock(IFrameworkTypeLocator.class);
        when(nullTolerantLocator.determineModelTypes(isNull(), isNull())).thenReturn(ImmutableList.of());
        installStandInLocator(selector, nullTolerantLocator);
        // when: the focal method performs no null checks of its own
        final var nullOutcome = catchThrowable(() -> selector.determineModelTypes(null, null));
        // then: no NullPointerException originates from the selector itself
        assertThat(nullOutcome).isNull();
        verify(nullTolerantLocator).determineModelTypes(isNull(), isNull());
    }

    @Test
    void test_determineModelTypes_runtimeFailuresOfTheDelegateReachTheCaller() throws Exception {
        // === Scenario 1: unchecked exception of the resolved locator ==========================
        final var crash = new IllegalStateException("framework locator crashed");
        selector = new LocatorSelector(contextProvider);
        final var crashingLocator = mock(IFrameworkTypeLocator.class);
        when(crashingLocator.determineModelTypes(element, preferredTypeMapper)).thenThrow(crash);
        installStandInLocator(selector, crashingLocator);
        // the very same instance is propagated - no wrapping, no swallowing
        assertThat(catchThrowable(() -> selector.determineModelTypes(element, preferredTypeMapper))).isSameAs(crash);
        // === Scenario 2: failure caused by invalid arguments inside the locator ===============
        final var dereferenceFailure = new NullPointerException("null element accessor dereferenced");
        selector = new LocatorSelector(contextProvider);
        final var nullPointerLocator = mock(IFrameworkTypeLocator.class);
        when(nullPointerLocator.determineModelTypes(element, preferredTypeMapper)).thenThrow(dereferenceFailure);
        installStandInLocator(selector, nullPointerLocator);
        // the failure is surfaced verbatim instead of being masked
        assertThat(catchThrowable(() -> selector.determineModelTypes(element, preferredTypeMapper))).isSameAs(dereferenceFailure);
        // === Scenario 3: fatal JVM error ======================================================
        final var fatal = new StackOverflowError("delegate exhausted the stack");
        selector = new LocatorSelector(contextProvider);
        final var errorLocator = mock(IFrameworkTypeLocator.class);
        when(errorLocator.determineModelTypes(element, preferredTypeMapper)).thenThrow(fatal);
        installStandInLocator(selector, errorLocator);
        // Errors are not intercepted and not converted into application exceptions
        assertThat(catchThrowable(() -> selector.determineModelTypes(element, preferredTypeMapper))).isSameAs(fatal);
    }
}