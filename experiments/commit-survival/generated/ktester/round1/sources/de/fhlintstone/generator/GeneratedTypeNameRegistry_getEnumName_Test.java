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
package de.fhlintstone.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.RETURNS_DEFAULTS;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
// import static org.junit.jupiter.api.Assumptions.assumeNotNull;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GeneratedTypeNameRegistry_getEnumName_Test {

    /**
     * A well known (real) URI that is used as the key of a registered enum name.
     */
    private static final URI KNOWN_VALUE_SET_URI = URI.create("http://some.uri/of/a/ValueSet");

    /**
     * A URI that is never registered inside the registry.
     */
    private static final URI UNKNOWN_VALUE_SET_URI = URI.create("http://some.uri/of/an/unregistered/ValueSet");

    /**
     * The class under test.
     */
    private GeneratedTypeNameRegistry registry;

    /**
     * Dependency: the process configuration handed over to the registry.
     */
    private ProcessConfiguration processConfiguration;

    /**
     * Dependency: a single value set enum configuration.
     */
    private ValueSetEnumConfiguration valueSetConfiguration;

    /**
     * Namespace that is used by all fixtures of the extended test cases.
     */
    private static final String GENERATED_NAMESPACE = "de.fhlintstone.generated";

    /**
     * First URI that is registered into the backing map of the registry.
     */
    private static final URI REGISTERED_A = URI.create("http://example.com/valueset/ValueSetA");

    /**
     * Cached class name belonging to {@link #REGISTERED_A}.
     */
    private static final ClassName CLASS_NAME_A = ClassName.get(GENERATED_NAMESPACE, "ValueSetAEnum");

    /**
     * Number of entries used by the concurrency test cases.
     */
    private static final int CONCURRENT_ENTRY_COUNT = 1000;

    /**
     * Number of parallel reader threads used by the concurrency test cases.
     */
    private static final int READER_THREAD_COUNT = 8;

    /**
     * Upper bound for waiting on asynchronous work.
     */
    private static final long CONCURRENCY_TIMEOUT_SECONDS = 30L;

    /**
     * Message used whenever the JVM/mock maker refuses an advanced test setup.
     */
    private static final String REFLECTION_ASSUMPTION_MESSAGE = "The private 'enumNames' field of GeneratedTypeNameRegistry cannot be rewritten " + "on this JVM (final field injection is not permitted).";

    @BeforeEach
    void setupBeforeEach() {
        // given: a fresh registry without any configuration
        this.registry = new GeneratedTypeNameRegistry();
        // given: mocked external configuration dependencies
        this.processConfiguration = mock(ProcessConfiguration.class);
        this.valueSetConfiguration = mock(ValueSetEnumConfiguration.class);
        when(this.processConfiguration.getDefaultNamespace()).thenReturn(Optional.of("default"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
    }

    @AfterEach
    void teardownAfterEach() {
        // when: releasing all references of the current test
        this.registry = null;
        this.processConfiguration = null;
        this.valueSetConfiguration = null;
    }

    static Stream<URI> lookupsOnAnUnconfiguredRegistry() {
        return Stream.of(URI.create("http://example.com/valueset/ValueSetA"), URI.create("urn:oid:1.2.276.0.76#unknown"), URI.create("http://some.uri/of/an/unregistered/ValueSet"));
    }

    static Stream<URI> similarButUnregisteredUris() {
        return Stream.of(URI.create("http://example.com/valueset/ValueSetB"), URI.create("urn:oid:1.2.276.0.76#unknown"), URI.create("http://example.com/valueset/ValueSetA/Sub"), URI.create("http://example.com/valueset/"));
    }

    static Stream<Arguments> registeredValueSets() {
        return Stream.of(Arguments.of(URI.create("http://example.com/valueset/ValueSetA"), "ValueSetAEnum"), Arguments.of(URI.create("http://example.com/valueset/ValueSetC"), "ValueSetCEnum"), Arguments.of(URI.create("urn:oid:1.2.276.0.76#SomeValueSet"), "SomeValueSetEnum"));
    }

    /**
     * Builds a mocked {@link ValueSetEnumConfiguration} for the given value set URI.
     */
    private ValueSetEnumConfiguration valueSetConfigurationFor(final URI valueSetURI, final String enumName, final Optional<String> targetNamespace) {
        final ValueSetEnumConfiguration configuration = mock(ValueSetEnumConfiguration.class);
        when(configuration.getValueSet()).thenReturn(valueSetURI);
        when(configuration.getEnumName()).thenReturn(enumName);
        when(configuration.getTargetNamespace()).thenReturn(targetNamespace);
        return configuration;
    }

    /**
     * Hands the given value set configurations over to the class under test.
     */
    private void applyConfiguration(final ValueSetEnumConfiguration... configurations) throws GeneratorException {
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.copyOf(configurations));
        this.registry.setConfiguration(this.processConfiguration);
    }

    /**
     * Replaces the private backing map of the registry. Returns {@code false} if the running JVM
     * refuses to rewrite a {@code final} field - the affected test cases are then skipped via an
     * assumption instead of failing spuriously.
     */
    private static boolean replaceBackingMap(final GeneratedTypeNameRegistry target, final Map<URI, ClassName> replacement) {
        try {
            final Field field = GeneratedTypeNameRegistry.class.getDeclaredField("enumNames");
            field.setAccessible(true);
            field.set(target, replacement);
            return true;
        } catch (final ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /**
     * Reads a (static) field of the class under test, e.g. the logger generated by {@code @XSlf4j}.
     */
    private static Object readStaticField(final String fieldName) {
        try {
            final Field field = GeneratedTypeNameRegistry.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(null);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Creates a {@link URI} probe instance with a deliberately broken key contract.
     * {@code java.net.URI} is final, therefore a Mockito mock is the only available vehicle.
     *
     * @param label          value returned by {@code toString()}
     * @param forcedHashCode hash code to return, or {@code null} to make {@code hashCode()} throw
     * @param explodeEquals  {@code true} if {@code equals(Object)} must throw an AssertionError
     * @return the probe instance or {@code null} if final classes cannot be mocked here
     */
    private static URI probeUri(final String label, final Integer forcedHashCode, final boolean explodeEquals) {
        try {
            return mock(URI.class, invocation -> {
                final String methodName = invocation.getMethod().getName();
                if ("hashCode".equals(methodName)) {
                    if (forcedHashCode == null) {
                        throw new IllegalStateException("boom");
                    }
                    return forcedHashCode;
                }
                if ("equals".equals(methodName) && explodeEquals) {
                    throw new AssertionError("equals-contract-violation");
                }
                if ("toString".equals(methodName)) {
                    return label;
                }
                return RETURNS_DEFAULTS.answer(invocation);
            });
        } catch (final RuntimeException | LinkageError e) {
            return null;
        }
    }

    /**
     * Determines whether {@code hashCode()} of the given probe really explodes.
     */
    private static boolean isHashCodeBroken(final URI candidate) {
        try {
            candidate.hashCode();
            return false;
        } catch (final RuntimeException | Error e) {
            return true;
        }
    }

    /**
     * Determines whether {@code equals(Object)} of the given probe really explodes.
     */
    private static boolean isEqualsBroken(final URI candidate) {
        try {
            candidate.equals(candidate);
            return false;
        } catch (final RuntimeException | Error e) {
            return true;
        }
    }

    @Test
    void test_GetEnumName_WithoutAnyConfigurationIsEmpty() {
        // given / when
        final var result = this.registry.getEnumName(KNOWN_VALUE_SET_URI);
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetEnumName_WithEmptyConfigurationIsEmpty() throws GeneratorException {
        // given
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of());
        this.registry.setConfiguration(this.processConfiguration);
        // when
        final var result = this.registry.getEnumName(KNOWN_VALUE_SET_URI);
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetEnumName_WithLocalNamespaceOnly() throws GeneratorException {
        // given
        when(this.valueSetConfiguration.getValueSet()).thenReturn(KNOWN_VALUE_SET_URI);
        when(this.valueSetConfiguration.getEnumName()).thenReturn("TheEnumName");
        when(this.valueSetConfiguration.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetConfiguration));
        this.registry.setConfiguration(this.processConfiguration);
        // when
        final var result = this.registry.getEnumName(KNOWN_VALUE_SET_URI);
        // then
        assertThat(result).contains(ClassName.get("local", "TheEnumName"));
    }

    @Test
    void test_GetEnumName_FallsBackToDefaultNamespace() throws GeneratorException {
        // given
        when(this.valueSetConfiguration.getValueSet()).thenReturn(KNOWN_VALUE_SET_URI);
        when(this.valueSetConfiguration.getEnumName()).thenReturn("TheEnumName");
        when(this.valueSetConfiguration.getTargetNamespace()).thenReturn(Optional.empty());
        when(this.processConfiguration.getDefaultNamespace()).thenReturn(Optional.of("default"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetConfiguration));
        this.registry.setConfiguration(this.processConfiguration);
        // when
        final var result = this.registry.getEnumName(KNOWN_VALUE_SET_URI);
        // then
        assertThat(result).contains(ClassName.get("default", "TheEnumName"));
    }

    @Test
    void test_GetEnumName_LocalNamespaceWinsOverDefaultNamespace() throws GeneratorException {
        // given
        when(this.valueSetConfiguration.getValueSet()).thenReturn(KNOWN_VALUE_SET_URI);
        when(this.valueSetConfiguration.getEnumName()).thenReturn("TheEnumName");
        when(this.valueSetConfiguration.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(this.processConfiguration.getDefaultNamespace()).thenReturn(Optional.of("default"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetConfiguration));
        this.registry.setConfiguration(this.processConfiguration);
        // when
        final var result = this.registry.getEnumName(KNOWN_VALUE_SET_URI);
        // then
        assertThat(result).contains(ClassName.get("local", "TheEnumName"));
    }

    @Test
    void test_GetEnumName_ForUnregisteredUriIsEmpty() throws GeneratorException {
        // given
        when(this.valueSetConfiguration.getValueSet()).thenReturn(KNOWN_VALUE_SET_URI);
        when(this.valueSetConfiguration.getEnumName()).thenReturn("TheEnumName");
        when(this.valueSetConfiguration.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetConfiguration));
        this.registry.setConfiguration(this.processConfiguration);
        // when
        final var result = this.registry.getEnumName(UNKNOWN_VALUE_SET_URI);
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetEnumName_IsIdempotentForRepeatedCalls() throws GeneratorException {
        // given
        when(this.valueSetConfiguration.getValueSet()).thenReturn(KNOWN_VALUE_SET_URI);
        when(this.valueSetConfiguration.getEnumName()).thenReturn("TheEnumName");
        when(this.valueSetConfiguration.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetConfiguration));
        this.registry.setConfiguration(this.processConfiguration);
        // when
        final var first = this.registry.getEnumName(KNOWN_VALUE_SET_URI);
        final var second = this.registry.getEnumName(KNOWN_VALUE_SET_URI);
        // then
        assertThat(first).isPresent();
        assertThat(second).isEqualTo(first);
        assertThat(first).contains(ClassName.get("local", "TheEnumName"));
    }

    @Test
    void test_SetConfiguration_WithMissingNamespaceThrowsGeneratorException() {
        // given
        when(this.valueSetConfiguration.getValueSet()).thenReturn(KNOWN_VALUE_SET_URI);
        when(this.valueSetConfiguration.getEnumName()).thenReturn("TheEnumName");
        when(this.valueSetConfiguration.getTargetNamespace()).thenReturn(Optional.empty());
        when(this.processConfiguration.getDefaultNamespace()).thenReturn(Optional.empty());
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetConfiguration));
        // when / then
        assertThatExceptionOfType(GeneratorException.class).isThrownBy(() -> this.registry.setConfiguration(this.processConfiguration));
        // and: the registry stays usable and reports an empty result
        assertThat(this.registry.getEnumName(KNOWN_VALUE_SET_URI)).isEmpty();
    }

    /**
     * Scenario: the registry was never configured (or was configured with an empty value set
     * list), therefore <em>any</em> lookup - including {@code null}, URN style URIs and
     * semantically similar URIs - must fall through to {@code logger.exit(Optional.empty())}.
     * Additionally the backing map must stay completely untouched.
     */
    @ParameterizedTest(name = "unconfigured registry lookup for [{0}] yields an empty Optional")
    @NullSource
    @MethodSource("lookupsOnAnUnconfiguredRegistry")
    void test_GetEnumName_OnUnconfiguredRegistryAlwaysReturnsEmpty(final URI valueSetURI) {
        // given: a brand new registry - no setConfiguration() call happened at all
        // when
        final Optional<ClassName> result = this.registry.getEnumName(valueSetURI);
        // then: FALSE branch is taken and nothing is registered as a side effect
        assertThat(result).isEmpty();
        assertThat(backingMapOf(this.registry)).isEmpty();
    }

    /**
     * Scenario: the registry already holds other entries, but the requested URI is not one of
     * them. Neither fuzzy nor prefix matching is applied - only an exact URI key hits the cache.
     */
    @ParameterizedTest(name = "unknown URI [{0}] against a populated registry yields an empty Optional")
    @MethodSource("similarButUnregisteredUris")
    void test_GetEnumName_ForSimilarButUnregisteredUriReturnsEmpty(final URI valueSetURI) throws GeneratorException {
        // given: exactly one registered value set ('.../ValueSetA')
        applyConfiguration(valueSetConfigurationFor(REGISTERED_A, "ValueSetAEnum", Optional.of(GENERATED_NAMESPACE)));
        // when
        final Optional<ClassName> result = this.registry.getEnumName(valueSetURI);
        // then
        assertThat(result).isEmpty();
        assertThat(backingMapOf(this.registry)).hasSize(1);
    }

    /**
     * Scenario: several distinct value sets are registered inside one configuration. Every
     * registered URI must independently resolve to its own cached {@link ClassName}; entries
     * must not shadow each other and the lookup must be scheme independent (HTTP and URN).
     */
    @ParameterizedTest(name = "registered URI [{0}] resolves to [{1}]")
    @MethodSource("registeredValueSets")
    void test_GetEnumName_ForEveryRegisteredUriReturnsItsCachedClassName(final URI valueSetURI, final String expectedEnumName) throws GeneratorException {
        // given: three independent registrations inside a single configuration
        applyConfiguration(valueSetConfigurationFor(REGISTERED_A, "ValueSetAEnum", Optional.of(GENERATED_NAMESPACE)), valueSetConfigurationFor(URI.create("http://example.com/valueset/ValueSetC"), "ValueSetCEnum", Optional.of(GENERATED_NAMESPACE)), valueSetConfigurationFor(URI.create("urn:oid:1.2.276.0.76#SomeValueSet"), "SomeValueSetEnum", Optional.of(GENERATED_NAMESPACE)));
        // when
        final Optional<ClassName> result = this.registry.getEnumName(valueSetURI);
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(ClassName.get(GENERATED_NAMESPACE, expectedEnumName));
    }

    /**
     * Scenario: idempotency of the TRUE branch - repeated lookups of the same URI consistently
     * return the identical cached value and never mutate the registry.
     */
    @Test
    void test_GetEnumName_RepeatedCacheHitsReturnTheIdenticalCachedValue() throws GeneratorException {
        // given
        applyConfiguration(valueSetConfigurationFor(REGISTERED_A, "ValueSetAEnum", Optional.of(GENERATED_NAMESPACE)));
        // when
        final Optional<ClassName> first = this.registry.getEnumName(REGISTERED_A);
        final Optional<ClassName> second = this.registry.getEnumName(REGISTERED_A);
        // then
        assertThat(first).contains(CLASS_NAME_A);
        assertThat(second).isEqualTo(first);
        assertThat(backingMapOf(this.registry)).hasSize(1);
    }

    /**
     * Scenario: the method reads the <em>live</em> state of the backing map. A registration
     * performed between two calls flips the outcome from the FALSE branch to the TRUE branch.
     */
    @Test
    void test_GetEnumName_TransitionsFromCacheMissToCacheHit() throws GeneratorException {
        // given / when: the URI is unknown before the configuration is applied
        assertThat(this.registry.getEnumName(REGISTERED_A)).isEmpty();
        // given: the very same URI becomes registered afterwards
        applyConfiguration(valueSetConfigurationFor(REGISTERED_A, "ValueSetAEnum", Optional.of(GENERATED_NAMESPACE)));
        // when / then: the next call now hits the TRUE branch
        assertThat(this.registry.getEnumName(REGISTERED_A)).contains(CLASS_NAME_A);
    }

    /**
     * Scenario: both branches are instrumented by the Lombok {@code @XSlf4j} logger
     * ({@code logger.entry(...)} / {@code logger.exit(...)}). The instrumentation must not
     * alter the returned value - the caller receives exactly the computed Optional.
     */
    @Test
    void test_GetEnumName_IsInstrumentedByTheGeneratedLoggerWithoutAlteringTheResult() {
        // given: the generated logger field of the @XSlf4j annotation
        assumeTrue(readStaticField("logger") != null, "@XSlf4j did not generate a 'logger' field on this build");
        // when: a lookup on an unconfigured registry (FALSE branch)
        final Optional<ClassName> missResult = this.registry.getEnumName(REGISTERED_A);
        // then: no exception, the logging did not swallow or wrap the result
        assertThat(missResult).isEmpty();
        assertThat(readStaticField("logger")).isNotNull();
    }

    /**
     * Scenario: the method neither caches nor leaks its own result object. Once the backing
     * entry is removed, the previously succeeding lookup degrades back to an empty Optional.
     */
    @Test
    void test_GetEnumName_DoesNotCacheItsOwnResult() throws GeneratorException {
        // given
        applyConfiguration(valueSetConfigurationFor(REGISTERED_A, "ValueSetAEnum", Optional.of(GENERATED_NAMESPACE)));
        assertThat(this.registry.getEnumName(REGISTERED_A)).contains(CLASS_NAME_A);
        // when: the backing entry is removed behind the scenes
        backingMapOf(this.registry).remove(REGISTERED_A);
        // then: the TRUE branch reverts to the FALSE branch behaviour
        assertThat(this.registry.getEnumName(REGISTERED_A)).isEmpty();
    }

    /**
     * Scenario (latent defect): the guard uses {@code containsKey()} instead of a null tolerant
     * {@code get()}. A key mapped to {@code null} therefore makes {@code Optional.of(null)}
     * throw an unchecked {@link NullPointerException} which is not wrapped or caught.
     */
    @Test
    void test_GetEnumName_WithNullValueUnderRegisteredKeyThrowsNullPointer() {
        // given: a registered key whose value is null
        final URI affected = URI.create("http://example.com/valueset/NullValued");
        backingMapOf(this.registry).put(affected, null);
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.registry.getEnumName(affected));
    }

    /**
     * Scenario: a single corrupted (null valued) entry only breaks its own lookup - the healthy
     * entry of the very same registry stays retrievable, isolating the NPE to the affected key.
     */
    @Test
    void test_GetEnumName_NullValuedEntryOnlyBreaksItsOwnLookup() {
        // given
        final URI healthy = URI.create("http://example.com/valueset/Good");
        final URI broken = URI.create("http://example.com/valueset/Broken");
        final ClassName healthyClassName = ClassName.get(GENERATED_NAMESPACE, "GoodEnum");
        final Map<URI, ClassName> backingMap = backingMapOf(this.registry);
        backingMap.put(healthy, healthyClassName);
        backingMap.put(broken, null);
        // when / then: the broken key explodes ...
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.registry.getEnumName(broken));
        // ... while the healthy key is unaffected
        assertThat(this.registry.getEnumName(healthy)).contains(healthyClassName);
    }

    /**
     * Scenario: the null-value NPE originates from {@code Optional.of(...)} and is therefore
     * completely independent of the URI scheme (URN keys behave exactly like HTTP keys).
     */
    @Test
    void test_GetEnumName_NullValueForUrnStyleKeyBehavesIdentically() {
        // given
        final URI broken = URI.create("urn:oid:1.2.276.0.76#Broken");
        backingMapOf(this.registry).put(broken, null);
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.registry.getEnumName(broken));
    }

    /**
     * Scenario: the method performs no null check on its own field, therefore a torn down /
     * uninitialized registry surfaces as a {@link NullPointerException} instead of silently
     * returning an empty Optional.
     */
    @Test
    void test_GetEnumName_WithNullBackingMapThrowsNullPointer() {
        // given
        assumeTrue(replaceBackingMap(this.registry, null), REFLECTION_ASSUMPTION_MESSAGE);
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.registry.getEnumName(REGISTERED_A));
    }

    /**
     * Scenario: contrast to the harmless "null URI on an empty HashMap" case - once the backing
     * collection is immutable, {@code containsKey(null)} triggers {@code MapN.probe()} which
     * dereferences the key and throws.
     */
    @Test
    void test_GetEnumName_WithImmutableBackingMapAndNullKeyThrowsNullPointer() {
        // given
        assumeTrue(replaceBackingMap(this.registry, Map.of(REGISTERED_A, CLASS_NAME_A)), REFLECTION_ASSUMPTION_MESSAGE);
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.registry.getEnumName(null));
    }

    /**
     * Scenario: the method only performs read operations, therefore a read-only backing
     * collection works perfectly - no {@code UnsupportedOperationException} is raised.
     */
    @Test
    void test_GetEnumName_WithUnmodifiableBackingMapStillResolvesKnownKeys() {
        // given
        assumeTrue(replaceBackingMap(this.registry, Collections.unmodifiableMap(Map.of(REGISTERED_A, CLASS_NAME_A))), REFLECTION_ASSUMPTION_MESSAGE);
        // when / then
        assertThat(this.registry.getEnumName(REGISTERED_A)).contains(CLASS_NAME_A);
    }

    /**
     * Scenario: FALSE branch against an immutable registry - an unknown URI simply yields an
     * empty Optional without triggering any write related exception.
     */
    @Test
    void test_GetEnumName_WithImmutableBackingMapAndUnknownKeyReturnsEmpty() {
        // given
        assumeTrue(replaceBackingMap(this.registry, Map.of(REGISTERED_A, CLASS_NAME_A)), REFLECTION_ASSUMPTION_MESSAGE);
        // when / then
        assertThat(this.registry.getEnumName(URI.create("http://example.com/valueset/NotRegistered"))).isEmpty();
    }

    /**
     * Scenario: {@code HashMap.containsKey(...)} hashes the key before anything else. A key
     * violating the {@code Object.hashCode()} contract lets the runtime exception escape the
     * method untouched - the method adds no exception translation layer.
     *
     * <p>{@code java.net.URI} is a final class, therefore a Mockito mock is used to obtain such
     * a key instance.
     */
//     @Test
//     void test_GetEnumName_PropagatesRuntimeExceptionOfKeyHashCodeUnchanged() {
//         // given
//         final URI explodingKey = probeUri("exploding-key", null, false);
//         assumeNotNull(explodingKey, "the current mock maker cannot mock the final class java.net.URI");
//         assumeTrue(isHashCodeBroken(explodingKey), "hashCode() of the URI probe is not intercepted by the current mock maker");
//         // when / then: the original exception is propagated without any wrapping
//         assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.registry.getEnumName(explodingKey)).withMessage("boom");
//     }

    /**
     * Scenario: the second half of the key contract ({@code equals}) inside the TRUE branch
     * evaluation path. A colliding hash code drives {@code HashMap} into key comparison, so an
     * exploding {@code equals()} surfaces as the original {@link AssertionError}.
     */
//     @Test
//     void test_GetEnumName_PropagatesThrowableOfCollidingKeyEquals() {
//         // given: one registered entry plus a probe key sharing its hash code
//         backingMapOf(this.registry).put(REGISTERED_A, CLASS_NAME_A);
//         final URI collidingKey = probeUri("colliding-key", REGISTERED_A.hashCode(), true);
//         assumeNotNull(collidingKey, "the current mock maker cannot mock the final class java.net.URI");
//         assumeTrue(isEqualsBroken(collidingKey), "equals() of the URI probe is not intercepted by the current mock maker");
//         // when / then
//         assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> this.registry.getEnumName(collidingKey)).withMessage("equals-contract-violation");
//     }

    /**
     * Scenario: a degenerate but non throwing key implementation (constant hash code). The
     * method must faithfully delegate to {@code HashMap} semantics: either a miss or the
     * colliding registered value - never a partial/corrupt result and never an exception.
     */
//     @Test
//     void test_GetEnumName_WithDegenerateKeyHashNeverInventsMatches() {
//         // given
//         backingMapOf(this.registry).put(REGISTERED_A, CLASS_NAME_A);
//         final URI degenerateKey = probeUri("degenerate-key", 42, false);
//         assumeNotNull(degenerateKey, "the current mock maker cannot mock the final class java.net.URI");
//         // when
//         final Optional<ClassName> result = this.registry.getEnumName(degenerateKey);
//         // then
//         assertThat(result).satisfiesAnyOf(observed -> assertThat(observed).isEmpty(), observed -> assertThat(observed).contains(CLASS_NAME_A));
//     }

    /**
     * Scenario: the registry is keyed by value semantics - a freshly parsed, non identical yet
     * {@code equals()} URI instance must hit the cache.
     */
    @Test
    void test_GetEnumName_MatchesByValueSemanticsInsteadOfReferenceIdentity() throws GeneratorException {
        // given
        applyConfiguration(valueSetConfigurationFor(REGISTERED_A, "ValueSetAEnum", Optional.of(GENERATED_NAMESPACE)));
        final URI equalButDistinct = URI.create(new String(REGISTERED_A.toString()));
        assertThat(equalButDistinct).isEqualTo(REGISTERED_A).isNotSameAs(REGISTERED_A);
        // when
        final Optional<ClassName> result = this.registry.getEnumName(equalButDistinct);
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(CLASS_NAME_A);
    }

    /**
     * Scenario: boundary of URI equality - a differently cased authority must NOT match the
     * registered key, proving that no normalization is applied before the lookup.
     */
    @Test
    void test_GetEnumName_DoesNotNormalizeTheUriCase() throws GeneratorException {
        // given
        applyConfiguration(valueSetConfigurationFor(REGISTERED_A, "ValueSetAEnum", Optional.of(GENERATED_NAMESPACE)));
        // when
        final Optional<ClassName> result = this.registry.getEnumName(URI.create("HTTP://EXAMPLE.COM/valueset/ValueSetA"));
        // then
        assertThat(result).isEmpty();
        assertThat(backingMapOf(this.registry)).hasSize(1);
    }

    /**
     * Scenario: a fragment produces a different URI value, therefore the FALSE branch is taken
     * and no entry is created or overwritten.
     */
    @Test
    void test_GetEnumName_TreatsTheFragmentAsPartOfTheKey() throws GeneratorException {
        // given
        applyConfiguration(valueSetConfigurationFor(REGISTERED_A, "ValueSetAEnum", Optional.of(GENERATED_NAMESPACE)));
        // when
        final Optional<ClassName> result = this.registry.getEnumName(URI.create("http://example.com/valueset/ValueSetA#fragment"));
        // then
        assertThat(result).isEmpty();
        assertThat(backingMapOf(this.registry)).hasSize(1);
    }

    /**
     * Scenario: read-only concurrency. All writes happen <em>before</em> the readers start, so
     * parallel access to a stable registry must be safe and must produce identical, non-null
     * Optionals in every reader thread (guards against accidental mutation of the shared map).
     */
    @Test
    void test_GetEnumName_ConcurrentReadersOnAFullyPopulatedRegistryAgree() throws Exception {
        // given: the registry is completely populated before any reader is started
        final GeneratedTypeNameRegistry localRegistry = this.registry;
        final Map<URI, ClassName> backingMap = backingMapOf(localRegistry);
        final List<URI> registeredUris = new ArrayList<>(CONCURRENT_ENTRY_COUNT);
        final List<Optional<ClassName>> expectedResults = new ArrayList<>(CONCURRENT_ENTRY_COUNT);
        for (int index = 1; index <= CONCURRENT_ENTRY_COUNT; index++) {
            final URI uri = URI.create("http://example.com/valueset/ValueSet" + index);
            final ClassName className = ClassName.get(GENERATED_NAMESPACE, "ValueSet" + index + "Enum");
            backingMap.put(uri, className);
            registeredUris.add(uri);
            expectedResults.add(Optional.of(className));
        }
        // when: the very same lookups are executed from several threads in parallel
        final ExecutorService readers = Executors.newFixedThreadPool(READER_THREAD_COUNT);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<List<Optional<ClassName>>>> futures = new ArrayList<>(READER_THREAD_COUNT);
        try {
            for (int thread = 0; thread < READER_THREAD_COUNT; thread++) {
                futures.add(readers.submit(() -> {
                    final List<Optional<ClassName>> observed = new ArrayList<>(registeredUris.size());
                    startGate.await();
                    for (final URI uri : registeredUris) {
                        observed.add(localRegistry.getEnumName(uri));
                    }
                    return observed;
                }));
            }
            startGate.countDown();
            // then: no reader failed and every reader observed the identical result set
            for (final Future<List<Optional<ClassName>>> future : futures) {
                assertThat(future.get(CONCURRENCY_TIMEOUT_SECONDS, TimeUnit.SECONDS)).isEqualTo(expectedResults);
            }
        } finally {
            readers.shutdownNow();
        }
    }

    /**
     * Scenario: documents the unsynchronized nature of the backing {@code HashMap}. Because the
     * read path performs no iteration, no {@code ConcurrentModificationException} can escape and
     * a stable (never modified) key always resolves to its registered class name.
     */
    @Test
    void test_GetEnumName_ReadPathStaysCorrectWhileEntriesAreAddedConcurrently() throws Exception {
        // given: a stable key that is never touched by the writer
        final GeneratedTypeNameRegistry localRegistry = this.registry;
        final Map<URI, ClassName> backingMap = backingMapOf(localRegistry);
        final URI stableUri = URI.create("http://example.com/valueset/Stable");
        final ClassName stableClassName = ClassName.get(GENERATED_NAMESPACE, "StableEnum");
        backingMap.put(stableUri, stableClassName);
        final List<Optional<ClassName>> observedResults = new CopyOnWriteArrayList<>();
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            // given: a writer that continuously adds unrelated entries ...
            final Future<?> writer = executor.submit(() -> {
                for (int index = 0; index < CONCURRENT_ENTRY_COUNT; index++) {
                    backingMap.put(URI.create("http://example.com/valueset/Written" + index), ClassName.get(GENERATED_NAMESPACE, "Written" + index + "Enum"));
                }
                return null;
            });
            // ... while a reader repeatedly queries the stable key
            final Future<?> reader = executor.submit(() -> {
                for (int index = 0; index < CONCURRENT_ENTRY_COUNT; index++) {
                    observedResults.add(localRegistry.getEnumName(stableUri));
                }
                return null;
            });
            // when: both tasks run concurrently
            writer.get(CONCURRENCY_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            reader.get(CONCURRENCY_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }
        // then: no NPE, no CME and the stable key resolved correctly throughout
        assertThat(observedResults).isNotEmpty();
        assertThat(observedResults).containsOnly(Optional.of(stableClassName));
    }

    /**
     * Reads the private backing map of the registry (read access is always permitted, even for
     * a {@code final} field).
     */
    @SuppressWarnings("unchecked")
    private static Map<URI, ClassName> backingMapOf(final GeneratedTypeNameRegistry target) {
        try {
            final Field field = GeneratedTypeNameRegistry.class.getDeclaredField("enumNames");
            field.setAccessible(true);
            return (Map<URI, ClassName>) field.get(target);
        } catch (final NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalStateException("Unable to access the private 'enumNames' field", e);
        }
    }
}