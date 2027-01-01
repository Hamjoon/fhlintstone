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
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.process.config.ProcessConfiguration;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import com.palantir.javapoet.ClassName;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class GeneratedTypeNameRegistry_getNestedClassName_Test {

    private static final URI STRUCTURE_DEFINITION_URI = URI.create("http://some.uri/of/a/StructureDefinition");

    private static final URI OTHER_STRUCTURE_DEFINITION_URI = URI.create("http://some.other.uri/of/an/OtherStructureDefinition");

    private static final String ELEMENT_ID = "nestedElement";

    /**
     * The class under test.
     */
    private GeneratedTypeNameRegistry registry;

    /**
     * The only external dependency of the registry (applied via the public setter).
     */
    @Mock
    private ProcessConfiguration processConfiguration;

    /**
     * A typical BPMN process document used by the white-box scenarios below.
     */
    private static final URI PROCESS_URI = URI.create("file:///processes/order-process.bpmn");

    /**
     * A typical BPMN element id.
     */
    private static final String TASK_ELEMENT_ID = "Task_1";

    /**
     * Reflection handle on the private URI builder (may be {@code null}).
     */
    private static final Method BUILD_NESTED_URI_METHOD = findBuildNestedUriMethod();

    /**
     * Reflection handle on the private backing map (may be {@code null}).
     */
    private static final Field CLASS_NAMES_FIELD = findClassNamesField();

    /**
     * Value/exception pair describing the outcome of a single lookup.
     */
    private static final class LookupResult {

        private final Optional<ClassName> value;

        private final RuntimeException failure;

        private LookupResult(final Optional<ClassName> value, final RuntimeException failure) {
            this.value = value;
            this.failure = failure;
        }

        static LookupResult succeeded(final Optional<ClassName> value) {
            return new LookupResult(value, null);
        }

        static LookupResult failed(final RuntimeException failure) {
            return new LookupResult(null, failure);
        }

        boolean threw() {
            return this.failure != null;
        }

        RuntimeException failure() {
            return this.failure;
        }

        Optional<ClassName> value() {
            return this.value;
        }
    }

    /**
     * A map view that refuses every mutation - proves the lookup path is read-only.
     */
    private static final class ImmutableViewMap extends AbstractMap<URI, ClassName> {

        private final Map<URI, ClassName> delegate;

        private ImmutableViewMap(final Map<URI, ClassName> delegate) {
            this.delegate = new HashMap<>(delegate);
        }

        @Override
        public Set<Entry<URI, ClassName>> entrySet() {
            return this.delegate.entrySet();
        }

        @Override
        public boolean containsKey(final Object key) {
            return this.delegate.containsKey(key);
        }

        @Override
        public ClassName get(final Object key) {
            return this.delegate.get(key);
        }
    }

    /**
     * A map whose lookup explodes - documents verbatim failure propagation.
     */
    private static final class ExplodingMap extends AbstractMap<URI, ClassName> {

        @Override
        public Set<Entry<URI, ClassName>> entrySet() {
            return Set.of();
        }

        @Override
        public boolean containsKey(final Object key) {
            throw new IllegalStateException("map-boom");
        }
    }

    /**
     * A map that always reports a hit while delivering no value.
     */
    private static final class PhantomHitMap extends AbstractMap<URI, ClassName> {

        @Override
        public Set<Entry<URI, ClassName>> entrySet() {
            return Set.of();
        }

        @Override
        public boolean containsKey(final Object key) {
            return true;
        }

        @Override
        public ClassName get(final Object key) {
            return null;
        }
    }

    /**
     * Counts the map interactions performed by the focal method.
     */
    private static final class RecordingMap extends HashMap<URI, ClassName> {

        private static final long serialVersionUID = 1L;

        private int containsKeyCalls;

        private int getCalls;

        @Override
        public boolean containsKey(final Object key) {
            this.containsKeyCalls++;
            return super.containsKey(key);
        }

        @Override
        public ClassName get(final Object key) {
            this.getCalls++;
            return super.get(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // "given": a fresh registry instance for every test case.
        this.registry = new GeneratedTypeNameRegistry();
    }

    @AfterEach
    void teardownAfterEach() {
        this.registry = null;
    }

    /**
     * Applies a process configuration that contains neither value set enums nor structure
     * definition classes, i.e. a configuration that cannot register any (nested) type name.
     */
    private void givenConfigurationWithoutRegisteredNames(final Optional<String> defaultNamespace) throws GeneratorException {
        lenient().when(this.processConfiguration.getDefaultNamespace()).thenReturn(defaultNamespace);
        lenient().when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of());
        lenient().when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        this.registry.setConfiguration(this.processConfiguration);
    }

    /**
     * Inputs used by the property test that relates the returned optional to the map content.
     *
     * @return a stream of parent URI / element id pairs
     */
    static Stream<Arguments> lookupInputs() {
        return Stream.of(Arguments.of(URI.create("file:///processes/order-process.bpmn"), "Task_1"), Arguments.of(URI.create("http://example.org/models/process.bpmn"), "StartEvent_1"), Arguments.of(URI.create("https://example.org/models/process.bpmn"), "UserTask_42"), Arguments.of(URI.create("file:///processes/order-process.bpmn#Task_1"), "IntermediateThrowEvent_2"), Arguments.of(URI.create("urn:fhlintstone:process"), "Element_X"));
    }

    /**
     * Element ids that are known to stress the URI construction step.
     *
     * @return a stream of hostile element ids
     */
    static Stream<Arguments> hostileElementIds() {
        return Stream.of(Arguments.of("Task%zz_1"), Arguments.of("Task?Query_1"), Arguments.of("Task\n_1"), Arguments.of("Task\\1"), Arguments.of("Task\uD83C\uDF1F_1"), Arguments.of("Task\u0000_1"), Arguments.of("Task\r_1"), Arguments.of("Task\u007F_1"));
    }

    private static Method findBuildNestedUriMethod() {
        try {
            Method method = GeneratedTypeNameRegistry.class.getDeclaredMethod("buildNestedURI", URI.class, String.class);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException | RuntimeException e) {
            return null;
        }
    }

    private static Field findClassNamesField() {
        try {
            Field field = GeneratedTypeNameRegistry.class.getDeclaredField("classNames");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Builds a syntactically valid Java identifier for the given element id.
     */
    private static ClassName classNameFor(final String elementId) {
        String simpleName = elementId == null ? "Unknown" : elementId.replaceAll("[^A-Za-z0-9_$]", "_");
        if (simpleName.isEmpty() || !Character.isJavaIdentifierStart(simpleName.charAt(0))) {
            simpleName = "_" + simpleName;
        }
        return ClassName.get("com.acme.process", simpleName);
    }

    /**
     * Extracts the element id that belongs to the given process URI (helper for the concurrency test).
     */
    private static String elementIdOf(final URI parentURI) {
        String path = parentURI.getPath();
        return "Task_" + path.substring(path.lastIndexOf('-') + 1, path.length() - ".bpmn".length());
    }

    private static void replaceBackingMap(final GeneratedTypeNameRegistry target, final Map<URI, ClassName> replacement) throws Exception {
        assumeTrue(CLASS_NAMES_FIELD != null, "the private field 'classNames' is not available");
        CLASS_NAMES_FIELD.set(target, replacement);
    }

    /**
     * Derives the search URI through the private builder (reflectively).
     */
    private static URI searchUriFor(final GeneratedTypeNameRegistry target, final URI parentURI, final String elementId) {
        assumeTrue(BUILD_NESTED_URI_METHOD != null, "the private method 'buildNestedURI(URI, String)' is not available");
        try {
            return (URI) BUILD_NESTED_URI_METHOD.invoke(target, parentURI, elementId);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new IllegalStateException(cause);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Like {@link #searchUriFor}, but signals a rejecting builder with {@code null}.
     */
    private URI searchUriOrNull(final URI parentURI, final String elementId) {
        try {
            return searchUriFor(this.registry, parentURI, elementId);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Seeds the registry with the entry that the private builder would derive.
     */
    private static void registerNested(final GeneratedTypeNameRegistry target, final URI parentURI, final String elementId, final ClassName className) throws Exception {
        URI searchUri = searchUriFor(target, parentURI, elementId);
        assumeTrue(searchUri != null, "the URI builder produced no search URI for '" + elementId + "'");
        backingMap(target).put(searchUri, className);
    }

    /**
     * Performs a lookup and captures either the value or the thrown exception.
     */
    private LookupResult lookup(final URI parentURI, final String elementId) {
        try {
            return LookupResult.succeeded(this.registry.getNestedClassName(parentURI, elementId));
        } catch (RuntimeException e) {
            return LookupResult.failed(e);
        }
    }

    @Test
    @DisplayName("returns an empty optional when no configuration has been applied")
    void testGetNestedClassName_NoConfiguration() {
        assertThat(this.registry.getNestedClassName(STRUCTURE_DEFINITION_URI, ELEMENT_ID)).isEmpty();
    }

    @Test
    @DisplayName("returns an empty optional for an empty configuration")
    void testGetNestedClassName_EmptyConfiguration() throws GeneratorException {
        givenConfigurationWithoutRegisteredNames(Optional.empty());
        assertThat(this.registry.getNestedClassName(STRUCTURE_DEFINITION_URI, ELEMENT_ID)).isEmpty();
    }

    @Test
    @DisplayName("returns an empty optional when only a default namespace is configured")
    void testGetNestedClassName_WithDefaultNamespaceOnly() throws GeneratorException {
        givenConfigurationWithoutRegisteredNames(Optional.of("default"));
        assertThat(this.registry.getNestedClassName(STRUCTURE_DEFINITION_URI, ELEMENT_ID)).isEmpty();
    }

    @Test
    @DisplayName("returns an empty optional for unknown parents and unknown element ids")
    void testGetNestedClassName_UnknownParentOrElementId() throws GeneratorException {
        givenConfigurationWithoutRegisteredNames(Optional.of("default"));
        assertThat(this.registry.getNestedClassName(OTHER_STRUCTURE_DEFINITION_URI, ELEMENT_ID)).isEmpty();
        assertThat(this.registry.getNestedClassName(STRUCTURE_DEFINITION_URI, "unknownElement")).isEmpty();
        assertThat(this.registry.getNestedClassName(STRUCTURE_DEFINITION_URI, "")).isEmpty();
    }

    @Test
    @DisplayName("lookup is repeatable and does not change the state of the registry")
    void testGetNestedClassName_IsRepeatable() throws GeneratorException {
        givenConfigurationWithoutRegisteredNames(Optional.of("default"));
        for (var i = 0; i < 3; i++) {
            assertThat(this.registry.getNestedClassName(STRUCTURE_DEFINITION_URI, ELEMENT_ID)).isEmpty();
        }
    }

    @Test
    @DisplayName("a nested name lookup does not influence the other lookups")
    void testGetNestedClassName_DoesNotAffectOtherLookups() throws GeneratorException {
        givenConfigurationWithoutRegisteredNames(Optional.of("default"));
        assertThat(this.registry.getNestedClassName(STRUCTURE_DEFINITION_URI, ELEMENT_ID)).isEmpty();
        assertThat(this.registry.getClassName(STRUCTURE_DEFINITION_URI)).isEmpty();
        assertThat(this.registry.getEnumName(STRUCTURE_DEFINITION_URI)).isEmpty();
    }

    /**
     * Happy path of the {@code true} branch: the nested URI produced by the private builder is
     * seeded with a class name and the lookup must hand exactly that value back.
     */
    @Test
    @DisplayName("hit: returns the registered class name for a known parent and element id")
    void testGetNestedClassName_ReturnsRegisteredClassNameOnHit() throws Exception {
        // given
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        // when
        Optional<ClassName> result = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(classNameFor(TASK_ELEMENT_ID));
        assertThat(result.get().packageName()).isEqualTo("com.acme.process");
        assertThat(result.get().simpleName()).isEqualTo("Task_1");
    }

    /**
     * The registry holds several entries - the lookup must select precisely the entry belonging to
     * the requested parent/element pair (no cross contamination between elements or parents).
     */
    @Test
    @DisplayName("hit: selects exactly the entry matching the requested element")
    void testGetNestedClassName_SelectsMatchingEntryAmongSeveral() throws Exception {
        // given
        ClassName intermediate = classNameFor("IntermediateThrowEvent_2");
        ClassName otherElement = classNameFor("Task_9");
        ClassName otherParent = classNameFor("Task_1_otherParent");
        registerNested(this.registry, PROCESS_URI, "IntermediateThrowEvent_2", intermediate);
        registerNested(this.registry, PROCESS_URI, "Task_9", otherElement);
        registerNested(this.registry, OTHER_STRUCTURE_DEFINITION_URI, TASK_ELEMENT_ID, otherParent);
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, "IntermediateThrowEvent_2")).contains(intermediate);
        assertThat(this.registry.getNestedClassName(PROCESS_URI, "Task_9")).contains(otherElement);
        assertThat(this.registry.getNestedClassName(OTHER_STRUCTURE_DEFINITION_URI, TASK_ELEMENT_ID)).contains(otherParent);
        assertThat(backingMap(this.registry)).hasSize(3);
    }

    /**
     * The method is a pure read operation: repeated calls deliver the same cached value and leave
     * the internal map untouched.
     */
    @Test
    @DisplayName("hit: repeated lookups are idempotent and never modify the registry")
    void testGetNestedClassName_IsIdempotent() throws Exception {
        // given
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        Map<URI, ClassName> map = backingMap(this.registry);
        int sizeBefore = map.size();
        // when
        Optional<ClassName> first = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
        Optional<ClassName> second = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(classNameFor(TASK_ELEMENT_ID));
        assertThat(second.get()).isSameAs(first.get());
        assertThat(map).hasSize(sizeBefore);
    }

    /**
     * The lookup relies on URI equality only - therefore arbitrary (hierarchical) URI schemes are
     * supported as well.
     */
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = { "jar:file:///libs/lib.jar!/sub/process.bpmn", "https://example.org/models/process.bpmn", "http://example.org/models/process.bpmn" })
    @DisplayName("hit: works for arbitrary URI schemes")
    void testGetNestedClassName_SupportsVariousUriSchemes(final String parentUriString) throws Exception {
        URI parent = URI.create(parentUriString);
        ClassName expected = classNameFor("SubProcess_1");
        URI searchUri = searchUriOrNull(parent, "SubProcess_1");
        if (searchUri == null) {
            // The private builder rejects this URI shape - the public method must fail identically.
            assertThatThrownBy(() -> this.registry.getNestedClassName(parent, "SubProcess_1")).isInstanceOf(RuntimeException.class);
            return;
        }
        backingMap(this.registry).put(searchUri, expected);
        assertThat(this.registry.getNestedClassName(parent, "SubProcess_1")).contains(expected);
    }

    /**
     * An empty registry always answers with an empty optional.
     */
    @Test
    @DisplayName("miss: an empty registry answers with an empty optional")
    void testGetNestedClassName_EmptyRegistry() {
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isEmpty();
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isEmpty();
    }

    /**
     * The registry is populated, but the requested element was never registered.
     */
    @Test
    @DisplayName("miss: an unknown element id in a populated registry")
    void testGetNestedClassName_UnknownElementIdInPopulatedRegistry() throws Exception {
        // given
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, "Task_Unknown")).isEmpty();
        assertThat(backingMap(this.registry)).hasSize(1);
    }

    /**
     * The lookup key is the <em>nested</em> URI, never the raw parent URI.
     */
    @Test
    @DisplayName("miss: the raw parent URI is not a valid lookup key")
    void testGetNestedClassName_RawParentUriIsNotMatched() throws Exception {
        // given
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        assumeTrue(!PROCESS_URI.equals(searchUri), "the builder does not nest the element id");
        backingMap(this.registry).put(PROCESS_URI, classNameFor(TASK_ELEMENT_ID));
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isEmpty();
    }

    /**
     * Element ids are compared as (case sensitive) URI components.
     */
    @Test
    @DisplayName("miss: element id lookup is case sensitive")
    void testGetNestedClassName_ElementIdLookupIsCaseSensitive() throws Exception {
        // given
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        URI registered = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        assumeTrue(!registered.equals(searchUriFor(this.registry, PROCESS_URI, "task_1")), "element ids are not case sensitive in this implementation");
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, "task_1")).isEmpty();
        assertThat(this.registry.getNestedClassName(PROCESS_URI, "TASK_1")).isEmpty();
    }

    /**
     * A parent URI that already carries a fragment only matches its exact nested form.
     */
    @Test
    @DisplayName("miss: a parent URI carrying a fragment matches only its exact nested form")
    void testGetNestedClassName_ParentUriWithFragment() throws Exception {
        // given
        URI fragmentedParent = URI.create("file:///processes/order-process.bpmn#Task_1");
        // expect: miss as long as nothing is registered
        assertThat(this.registry.getNestedClassName(fragmentedParent, TASK_ELEMENT_ID)).isEmpty();
        // after seeding the exactly derived key the very same query hits
        registerNested(this.registry, fragmentedParent, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        assertThat(this.registry.getNestedClassName(fragmentedParent, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
    }

    /**
     * Documents the (stable) behaviour for a {@code null} parent URI.
     */
    @Test
    @DisplayName("boundary: a null parent URI either fails fast or misses safely")
    void testGetNestedClassName_NullParentUri() throws Exception {
        LookupResult first = lookup(null, TASK_ELEMENT_ID);
        LookupResult second = lookup(null, TASK_ELEMENT_ID);
        assertThat(first.threw()).isEqualTo(second.threw());
        if (first.threw()) {
            assertThat(first.failure()).isInstanceOf(RuntimeException.class);
        } else {
            assertThat(first.value()).isEmpty();
            assertThat(second.value()).isEmpty();
        }
        assertThat(backingMap(this.registry)).isEmpty();
    }

    /**
     * Documents the (stable) behaviour for a {@code null} element id and proves no state is written.
     */
    @Test
    @DisplayName("boundary: a null element id neither corrupts nor populates the registry")
    void testGetNestedClassName_NullElementId() throws Exception {
        LookupResult result = lookup(PROCESS_URI, null);
        if (result.threw()) {
            assertThat(result.failure()).isInstanceOf(RuntimeException.class);
        } else {
            assertThat(result.value()).isEmpty();
        }
        assertThat(backingMap(this.registry)).isEmpty();
    }

    /**
     * Blank-value path of the URI builder.
     */
    @Test
    @DisplayName("boundary: an empty element id is handled deterministically")
    void testGetNestedClassName_EmptyElementIdIsHandledConsistently() throws Exception {
        LookupResult first = lookup(PROCESS_URI, "");
        LookupResult second = lookup(PROCESS_URI, "");
        assertThat(first.threw()).isEqualTo(second.threw());
        if (!first.threw()) {
            assertThat(first.value()).isEqualTo(second.value());
            assertThat(first.value()).isEmpty();
        }
        assertThat(backingMap(this.registry)).isEmpty();
    }

    /**
     * Special characters inside the parent document URI.
     */
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = { "file:///processes/order process.bpmn", "file:///processes/order#process.bpmn" })
    @DisplayName("boundary: special characters in the parent URI are handled deterministically")
    void testGetNestedClassName_SpecialCharactersInParentUri(final String parentUriString) throws Exception {
        LookupResult result = lookup(URI.create(parentUriString), TASK_ELEMENT_ID);
        if (result.threw()) {
            assertThat(result.failure()).isInstanceOf(RuntimeException.class);
        } else {
            assertThat(result.value()).isEmpty();
        }
        assertThat(backingMap(this.registry)).isEmpty();
    }

    /**
     * An opaque URN parent has no hierarchical path at all.
     */
    @Test
    @DisplayName("boundary: an opaque URN parent URI is handled deterministically")
    void testGetNestedClassName_OpaqueUrnParentUri() throws Exception {
        LookupResult result = lookup(URI.create("urn:no:scheme:known"), "Element_X");
        if (result.threw()) {
            assertThat(result.failure()).isInstanceOf(RuntimeException.class);
        } else {
            assertThat(result.value()).isEmpty();
        }
        assertThat(backingMap(this.registry)).isEmpty();
    }

    /**
     * Property test: for every input the presence of the returned optional mirrors the content of
     * the backing map for the derived search URI, and the method never writes.
     */
    @ParameterizedTest(name = "{0} / {1}")
    @MethodSource("lookupInputs")
    @DisplayName("population: presence of the result mirrors the content of the backing map")
    void testGetNestedClassName_PresenceMirrorsMapContent(final URI parentURI, final String elementId) throws Exception {
        // given: a decoy entry that must never be matched
        Map<URI, ClassName> map = backingMap(this.registry);
        map.put(URI.create("http://decoy.invalid/decoy"), ClassName.get("decoy", "Decoy"));
        // when
        LookupResult result = lookup(parentURI, elementId);
        // then
        if (result.threw()) {
            assertThat(result.failure()).isInstanceOf(RuntimeException.class);
        } else {
            URI searchUri = searchUriFor(this.registry, parentURI, elementId);
            assertThat(result.value().isPresent()).isEqualTo(map.containsKey(searchUri));
        }
        assertThat(map).hasSize(1);
    }

    /**
     * Logging contract: the {@code @XSlf4j} logger is created statically by Lombok and cannot be
     * replaced without bytecode instrumentation, therefore the observable part of the contract is
     * verified here - both the hit and the miss path always deliver a non-null {@link Optional}.
     */
    @Test
    @DisplayName("logging contract: both branches always deliver a non-null optional")
    void testGetNestedClassName_AlwaysReturnsANonNullOptional() throws Exception {
        // given
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        // when
        Optional<ClassName> hit = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
        Optional<ClassName> miss = this.registry.getNestedClassName(PROCESS_URI, "Task_Unknown");
        // then
        assertThat(hit).isNotNull();
        assertThat(miss).isNotNull();
        assertThat(hit).isEqualTo(Optional.of(classNameFor(TASK_ELEMENT_ID)));
        assertThat(miss).isEqualTo(Optional.empty());
    }

    /**
     * The map lookup relies on {@code URI.equals}/{@code hashCode}, not on reference identity.
     */
    @Test
    @DisplayName("equivalence: a structurally equal but distinct URI instance hits the registry")
    void testGetNestedClassName_MatchesDistinctButEqualUriInstance() throws Exception {
        // given
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        URI distinctInstance = URI.create(searchUri.toString());
        assertThat(distinctInstance).isNotSameAs(searchUri);
        assertThat(distinctInstance).isEqualTo(searchUri);
        backingMap(this.registry).put(distinctInstance, classNameFor(TASK_ELEMENT_ID));
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
    }

    /**
     * {@link URI#equals(Object)} compares the <em>decoded</em> components, therefore an escaped but
     * semantically identical key is matched. The assumption documents the JDK contract.
     */
    @Test
    @DisplayName("canonicalisation: an escaped but semantically equal key is matched")
    void testGetNestedClassName_EscapedEquivalentKeyIsMatched() throws Exception {
        // given
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        URI escaped = URI.create(searchUri.toString().replace("/processes/", "/proce%73ses/"));
        assumeTrue(searchUri.equals(escaped), "URI equality does not decode %73 to 's' in this JDK");
        backingMap(this.registry).put(escaped, classNameFor(TASK_ELEMENT_ID));
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
    }

    /**
     * {@link URI#equals(Object)} compares the scheme case insensitively.
     */
    @Test
    @DisplayName("canonicalisation: URI equality ignores the case of the scheme")
    void testGetNestedClassName_SchemeCaseIsIgnoredByUriEquality() throws Exception {
        // given
        URI upperCaseParent = URI.create("FILE:///processes/order-process.bpmn");
        URI searchUri = searchUriFor(this.registry, upperCaseParent, TASK_ELEMENT_ID);
        assumeTrue(!searchUri.isOpaque(), "the derived search URI is opaque");
        URI lowerCaseSchemeKey = URI.create(searchUri.toString().replaceFirst("FI", "fi"));
        assumeTrue(searchUri.equals(lowerCaseSchemeKey), "scheme case is relevant for this URI");
        backingMap(this.registry).put(lowerCaseSchemeKey, classNameFor(TASK_ELEMENT_ID));
        // when / then
        assertThat(this.registry.getNestedClassName(upperCaseParent, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
    }

    /**
     * Near-miss element ids must never be resolved by prefix/partial comparison logic.
     */
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = { "Task_1/", "Task_1 ", "Task_1x", "task_1", "Task__1", "Task_1_" })
    @DisplayName("canonicalisation: near-miss element ids never match a registered sibling")
    void testGetNestedClassName_NearMissElementIdsDoNotMatch(final String nearMissId) throws Exception {
        // given
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        URI registered = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        URI probed = searchUriOrNull(PROCESS_URI, nearMissId);
        if (probed == null) {
            // the builder rejects the near-miss id altogether
            assertThatThrownBy(() -> this.registry.getNestedClassName(PROCESS_URI, nearMissId)).isInstanceOf(RuntimeException.class);
            return;
        }
        assumeTrue(!registered.equals(probed), "the probe URI collides with the registered one");
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, nearMissId)).isEmpty();
    }

    /**
     * Documents that a present-but-null mapping fails loudly instead of returning {@code empty}.
     */
    @Test
    @DisplayName("degenerate value: a present-but-null mapping raises a NullPointerException")
    void testGetNestedClassName_NullValueRaisesNullPointerException() throws Exception {
        // given
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        backingMap(this.registry).put(searchUri, null);
        // when / then
        assertThatThrownBy(() -> this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isInstanceOf(NullPointerException.class);
    }

    /**
     * Arbitrary class names are passed through unchanged (reference identity).
     */
    @Test
    @DisplayName("value pass-through: the stored instance is returned by reference")
    void testGetNestedClassName_ReturnsStoredInstanceByIdentity() throws Exception {
        // given
        ClassName foreign = ClassName.get("other.pkg", "Whatever");
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, foreign);
        // when
        Optional<ClassName> result = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(foreign);
        assertThat(result.get().packageName()).isEqualTo("other.pkg");
        assertThat(result.get().simpleName()).isEqualTo("Whatever");
    }

    /**
     * The method always re-reads the live map - previous misses are never memoised.
     */
    @Test
    @DisplayName("state transition: a late registration is picked up immediately")
    void testGetNestedClassName_ReadsLiveMapOnEveryCall() throws Exception {
        // given / when
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isEmpty();
        // when
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        // then
        assertThat(backingMap(this.registry)).hasSize(1);
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
    }

    /**
     * Reverse transition: no stale value survives the removal of the key.
     */
    @Test
    @DisplayName("state transition: a removed registration is gone immediately")
    void testGetNestedClassName_NoStaleValueAfterRemoval() throws Exception {
        // given
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
        // when
        backingMap(this.registry).remove(searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID));
        // then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isEmpty();
    }

    /**
     * Despite {@code @Named}/{@code @Singleton} the backing map is per instance.
     */
    @Test
    @DisplayName("instance isolation: registrations are never shared between instances")
    void testGetNestedClassName_RegistriesAreIsolated() throws Exception {
        // given
        GeneratedTypeNameRegistry otherRegistry = new GeneratedTypeNameRegistry();
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
        assertThat(otherRegistry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isEmpty();
        assertThat(backingMap(otherRegistry)).isEmpty();
    }

    /**
     * No {@code javax.lang.model.SourceVersion} validation is applied during the lookup.
     */
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = { "_private", "123", "abstract", "$dollar", "CamelCase" })
    @DisplayName("identifier shapes: no Java identifier validation is applied")
    void testGetNestedClassName_NoIdentifierValidation(final String elementId) throws Exception {
        // given
        ClassName expected = classNameFor(elementId);
        registerNested(this.registry, PROCESS_URI, elementId, expected);
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, elementId)).contains(expected);
    }

    /**
     * Characters outside the US-ASCII range exercise the URI escaping rules.
     */
    @Test
    @DisplayName("non-ASCII element id is handled deterministically")
    void testGetNestedClassName_NonAsciiElementId() throws Exception {
        final String elementId = "T\u00E4sch_1";
        LookupResult result = lookup(PROCESS_URI, elementId);
        if (!result.threw()) {
            assertThat(result.value()).isEmpty();
            registerNested(this.registry, PROCESS_URI, elementId, classNameFor(elementId));
            assertThat(this.registry.getNestedClassName(PROCESS_URI, elementId)).contains(classNameFor(elementId));
        }
        assertThat(backingMap(this.registry)).hasSize(result.threw() ? 0 : 1);
    }

    /**
     * Whitespace is not trimmed - a blank-but-not-empty id is an ordinary value.
     */
    @Test
    @DisplayName("whitespace-only element id is not trimmed")
    void testGetNestedClassName_WhitespaceOnlyElementIdIsNotTrimmed() throws Exception {
        LookupResult whitespace = lookup(PROCESS_URI, "   ");
        LookupResult empty = lookup(PROCESS_URI, "");
        if (!whitespace.threw()) {
            assertThat(whitespace.value()).isEmpty();
        }
        if (!empty.threw()) {
            assertThat(empty.value()).isEmpty();
        }
        assertThat(backingMap(this.registry)).isEmpty();
    }

    /**
     * Oversized identifiers must neither break URI construction nor corrupt the registry.
     */
    @Test
    @DisplayName("extreme-length element id does not break the lookup")
    void testGetNestedClassName_ExtremeLengthElementId() throws Exception {
        // 10'000 characters
        String hugeElementId = "Task_".repeat(2000);
        LookupResult result = lookup(PROCESS_URI, hugeElementId);
        if (!result.threw()) {
            assertThat(result.value()).isEmpty();
        }
        assertThat(backingMap(this.registry)).isEmpty();
    }

    /**
     * A leading separator must never collide with a legitimately registered sibling element.
     */
    @Test
    @DisplayName("a path-like element id never collides with a registered sibling")
    void testGetNestedClassName_PathLikeElementIdDoesNotCollide() throws Exception {
        // given
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        // when
        LookupResult result = lookup(PROCESS_URI, "/Task_1");
        // then
        if (!result.threw()) {
            assertThat(result.value()).isNotEqualTo(Optional.of(classNameFor(TASK_ELEMENT_ID)));
        }
        assertThat(backingMap(this.registry)).hasSize(1);
    }

    /**
     * Guards against implementations that key the map by element id alone.
     */
    @Test
    @DisplayName("cross-parent isolation: the same element id under another parent never matches")
    void testGetNestedClassName_CrossParentIsolation() throws Exception {
        // given
        URI otherParent = URI.create("file:///processes/invoice-process.bpmn");
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        // when / then
        assertThat(this.registry.getNestedClassName(otherParent, TASK_ELEMENT_ID)).isEmpty();
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
    }

    /**
     * The scheme is part of the lookup key - no scheme stripping fallback exists.
     */
    @Test
    @DisplayName("the scheme is part of the lookup key")
    void testGetNestedClassName_SchemeIsPartOfTheKey() throws Exception {
        // given
        URI jarParent = URI.create("jar:file:///libs/lib.jar!/sub/process.bpmn");
        URI plainParent = URI.create("file:///libs/lib.jar!/sub/process.bpmn");
        URI registeredKey = searchUriOrNull(jarParent, "SubProcess_1");
        assumeTrue(registeredKey != null, "the URI builder rejects the jar style parent URI");
        backingMap(this.registry).put(registeredKey, classNameFor("SubProcess_1"));
        // when
        LookupResult result = lookup(plainParent, "SubProcess_1");
        // then
        if (!result.threw()) {
            assertThat(result.value()).isEmpty();
        }
    }

    /**
     * An empty authority and an explicit {@code localhost} authority are distinguished.
     */
    @Test
    @DisplayName("the authority component is part of the lookup key")
    void testGetNestedClassName_AuthorityIsPartOfTheKey() throws Exception {
        // given
        URI parentWithAuthority = URI.create("file://localhost/processes/order-process.bpmn");
        URI registeredKey = searchUriOrNull(parentWithAuthority, TASK_ELEMENT_ID);
        assumeTrue(registeredKey != null, "the URI builder rejects a parent carrying an authority");
        backingMap(this.registry).put(registeredKey, classNameFor(TASK_ELEMENT_ID));
        // when
        LookupResult result = lookup(PROCESS_URI, TASK_ELEMENT_ID);
        // then
        if (!result.threw()) {
            assertThat(result.value()).isEmpty();
        }
    }

    /**
     * Read-only concurrency contract: many threads performing lookups concurrently observe stable,
     * correct results and never trigger a mutation of the backing map.
     */
    @Test
    @DisplayName("concurrency: parallel read-only lookups always observe consistent results")
    void testGetNestedClassName_ConcurrentReadOnlyLookups() throws Exception {
        // given
        final int entryCount = 100;
        final int threadCount = 16;
        Map<URI, ClassName> registered = new HashMap<>();
        for (int i = 0; i < entryCount; i++) {
            URI parent = URI.create("file:///processes/process-" + i + ".bpmn");
            String elementId = "Task_" + i;
            ClassName className = classNameFor(elementId);
            backingMap(this.registry).put(searchUriFor(this.registry, parent, elementId), className);
            registered.put(parent, className);
        }
        AtomicReference<Throwable> failure = new AtomicReference<>();
        AtomicInteger mismatches = new AtomicInteger();
        CountDownLatch startGate = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(pool.submit(() -> {
                    try {
                        startGate.await();
                        for (int round = 0; round < 10; round++) {
                            for (Map.Entry<URI, ClassName> entry : registered.entrySet()) {
                                Optional<ClassName> result = this.registry.getNestedClassName(entry.getKey(), elementIdOf(entry.getKey()));
                                if (!result.equals(Optional.of(entry.getValue()))) {
                                    mismatches.incrementAndGet();
                                }
                            }
                            if (this.registry.getNestedClassName(PROCESS_URI, "Task_Unknown_" + round).isPresent()) {
                                mismatches.incrementAndGet();
                            }
                        }
                    } catch (Throwable throwable) {
                        failure.compareAndSet(null, throwable);
                    }
                }));
            }
            // when
            startGate.countDown();
            for (Future<?> future : futures) {
                future.get(60, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }
        // then
        assertThat(failure.get()).isNull();
        assertThat(mismatches.get()).isZero();
        assertThat(backingMap(this.registry)).hasSize(entryCount);
    }

    /**
     * The method never returns {@code null} and honours {@link Optional} equality semantics.
     */
    @Test
    @DisplayName("return contract: the method never returns null and honours Optional equality")
    void testGetNestedClassName_ReturnContract() throws Exception {
        // given
        registerNested(this.registry, PROCESS_URI, TASK_ELEMENT_ID, classNameFor(TASK_ELEMENT_ID));
        // when
        Optional<ClassName> hit = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
        Optional<ClassName> hitAgain = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
        Optional<ClassName> miss = this.registry.getNestedClassName(PROCESS_URI, "Task_Unknown");
        // then
        assertThat(hit).isNotNull();
        assertThat(hit).isEqualTo(Optional.of(classNameFor(TASK_ELEMENT_ID)));
        assertThat(hit).isEqualTo(hitAgain);
        assertThat(hitAgain.get()).isSameAs(hit.get());
        assertThat(miss).isNotNull().isEqualTo(Optional.empty());
    }

    /**
     * Swapping the whole backing collection while readers are active must never expose a torn or
     * half initialised state (the deterministic analogue of the classic TOCTOU probe; the pure
     * {@code containsKey}/{@code get} race is documented by the inconsistent-map test below).
     */
    @Test
    @DisplayName("concurrency: swapping the whole backing map never exposes a torn state")
    void testGetNestedClassName_WholeMapSwapDuringConcurrentReads() throws Exception {
        // given
        final ClassName expected = classNameFor(TASK_ELEMENT_ID);
        final URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        backingMap(this.registry).put(searchUri, expected);
        final int readerCount = 8;
        AtomicBoolean running = new AtomicBoolean(true);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        ExecutorService pool = Executors.newFixedThreadPool(readerCount + 1);
        List<Future<?>> readers = new ArrayList<>();
        try {
            for (int i = 0; i < readerCount; i++) {
                readers.add(pool.submit(() -> {
                    try {
                        while (running.get()) {
                            Optional<ClassName> result = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
                            if (!result.isPresent() || !expected.equals(result.get())) {
                                throw new AssertionError("torn read observed: " + result);
                            }
                        }
                    } catch (Throwable throwable) {
                        failure.compareAndSet(null, throwable);
                        running.set(false);
                    }
                }));
            }
            // when: one writer repeatedly publishes a freshly populated map
            Future<?> writer = pool.submit(() -> {
                try {
                    for (int i = 0; i < 500; i++) {
                        Map<URI, ClassName> fresh = new HashMap<>();
                        fresh.put(searchUri, expected);
                        replaceBackingMap(this.registry, fresh);
                    }
                } catch (Throwable throwable) {
                    failure.compareAndSet(null, throwable);
                }
            });
            writer.get(60, TimeUnit.SECONDS);
            running.set(false);
            for (Future<?> reader : readers) {
                reader.get(60, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }
        // then
        assertThat(failure.get()).isNull();
    }

    /**
     * Hostile element ids (illegal percent escapes, component delimiters, control characters,
     * astral plane characters, NUL bytes) must lead to a deterministic outcome and must never
     * touch the registry.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("hostileElementIds")
    @DisplayName("URI construction: hostile element ids fail deterministically without side effects")
    void testGetNestedClassName_HostileElementIds(final String elementId) throws Exception {
        LookupResult first = lookup(PROCESS_URI, elementId);
        LookupResult second = lookup(PROCESS_URI, elementId);
        assertThat(first.threw()).isEqualTo(second.threw());
        if (first.threw()) {
            assertThat(first.failure()).isInstanceOf(RuntimeException.class);
        } else {
            assertThat(first.value()).isEmpty();
            assertThat(second.value()).isEmpty();
        }
        assertThat(backingMap(this.registry)).isEmpty();
    }

    /**
     * An opaque {@code mailto:} parent has no path component to nest into.
     */
    @Test
    @DisplayName("URI construction: an opaque mailto parent URI is handled deterministically")
    void testGetNestedClassName_OpaqueMailtoParentUri() throws Exception {
        LookupResult result = lookup(URI.create("mailto:max.mustermann@example.org"), "Reply_1");
        if (result.threw()) {
            assertThat(result.failure()).isInstanceOf(RuntimeException.class);
        } else {
            assertThat(result.value()).isEmpty();
        }
        assertThat(backingMap(this.registry)).isEmpty();
    }

    /**
     * Documents the absence of defensive initialisation of the backing collection.
     */
    @Test
    @DisplayName("corrupted registry: a null backing map fails loudly")
    void testGetNestedClassName_NullBackingMapFailsLoudly() throws Exception {
        replaceBackingMap(this.registry, null);
        assertThatThrownBy(() -> this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isInstanceOf(NullPointerException.class);
    }

    /**
     * The lookup path is strictly read-only and works against an immutable registry.
     */
    @Test
    @DisplayName("hostile map: an immutable registry still serves the hit branch")
    void testGetNestedClassName_WorksWithImmutableMap() throws Exception {
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        replaceBackingMap(this.registry, new ImmutableViewMap(Collections.singletonMap(searchUri, classNameFor(TASK_ELEMENT_ID))));
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
    }

    /**
     * Infrastructure errors of the backing collection are propagated verbatim.
     */
    @Test
    @DisplayName("hostile map: failures of the backing collection are propagated verbatim")
    void testGetNestedClassName_PropagatesMapFailure() throws Exception {
        replaceBackingMap(this.registry, new ExplodingMap());
        assertThatThrownBy(() -> this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isInstanceOf(IllegalStateException.class).hasMessage("map-boom");
    }

    /**
     * A {@code containsKey == true} together with {@code get == null} surfaces as an NPE.
     */
    @Test
    @DisplayName("hostile map: an inconsistent map causes a NullPointerException")
    void testGetNestedClassName_InconsistentMapCausesNullPointerException() throws Exception {
        replaceBackingMap(this.registry, new PhantomHitMap());
        assertThatThrownBy(() -> this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isInstanceOf(NullPointerException.class);
    }

    /**
     * Decorated implementations are tolerated - only the {@link Map} contract is relied upon.
     */
    @Test
    @DisplayName("hostile map: a decorated (synchronised) map behaves like a plain one")
    void testGetNestedClassName_WorksWithDecoratedMap() throws Exception {
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        replaceBackingMap(this.registry, Collections.synchronizedMap(new HashMap<>(Collections.singletonMap(searchUri, classNameFor(TASK_ELEMENT_ID)))));
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
    }

    /**
     * Exactly one {@code containsKey} and - on the hit path only - one {@code get} per call.
     */
    @Test
    @DisplayName("call contract: exactly one containsKey and one get per hit")
    void testGetNestedClassName_PerformsMinimalNumberOfMapAccesses() throws Exception {
        // given
        RecordingMap map = new RecordingMap();
        map.put(searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID), classNameFor(TASK_ELEMENT_ID));
        replaceBackingMap(this.registry, map);
        // when: hit
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).contains(classNameFor(TASK_ELEMENT_ID));
        assertThat(map.containsKeyCalls).isEqualTo(1);
        assertThat(map.getCalls).isEqualTo(1);
        // when: miss
        assertThat(this.registry.getNestedClassName(PROCESS_URI, "Task_Unknown")).isEmpty();
        assertThat(map.containsKeyCalls).isEqualTo(2);
        assertThat(map.getCalls).isEqualTo(1);
    }

    /**
     * A polluted {@code null} key can never be matched and cannot break the lookup.
     */
    @Test
    @DisplayName("null key: a registered null key is ignored by a legitimate lookup")
    void testGetNestedClassName_IgnoresRegisteredNullKey() throws Exception {
        // given
        Map<URI, ClassName> map = backingMap(this.registry);
        map.put(null, classNameFor("NullKeyHolder"));
        // when / then
        assertThat(this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isEmpty();
        assertThat(map).hasSize(1);
    }

    /**
     * Documents the interaction of a possibly {@code null} search URI with a {@code null} key.
     */
    @Test
    @DisplayName("null key: interaction with a blank element id is stable")
    void testGetNestedClassName_BlankElementIdInteractingWithNullKey() throws Exception {
        // given
        Map<URI, ClassName> map = backingMap(this.registry);
        map.put(null, classNameFor("BlankElementHolder"));
        URI searchUri = searchUriOrNull(PROCESS_URI, "");
        // when
        LookupResult result = lookup(PROCESS_URI, "");
        // then
        if (result.threw()) {
            assertThat(result.failure()).isInstanceOf(RuntimeException.class);
        } else if (searchUri == null) {
            assertThat(result.value()).contains(classNameFor("BlankElementHolder"));
        } else {
            assertThat(result.value()).isEmpty();
        }
        assertThat(lookup(PROCESS_URI, "").threw()).isEqualTo(result.threw());
        assertThat(map).hasSize(1);
    }

    /**
     * Generic erasure defers the type error to the consuming side.
     */
    @Test
    @DisplayName("heap pollution: a wrongly typed value is returned unchecked and fails lazily")
    void testGetNestedClassName_WrongTypedValueIsReturnedUnchecked() throws Exception {
        // given
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        untypedMap(this.registry).put(searchUri, "com.acme.process.Task_1");
        // when: no checkcast happens inside the focal method
        Optional<?> result = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
        // then
        assertThat(result).isPresent();
        Object unwrapped = result.orElse(null);
        assertThat(unwrapped).isEqualTo("com.acme.process.Task_1");
        assertThatThrownBy(() -> {
            // fails here, far away from the origin
            ClassName ignored = (ClassName) unwrapped;
        }).isInstanceOf(ClassCastException.class);
        assertThat(backingMap(this.registry)).hasSize(1);
    }

    /**
     * A second heap-pollution variant using an unrelated JDK type.
     */
    @Test
    @DisplayName("heap pollution: any JDK object is passed through untouched")
    void testGetNestedClassName_ArbitraryObjectTypeIsPassedThrough() throws Exception {
        // given
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        untypedMap(this.registry).put(searchUri, String.class);
        // when
        Optional<?> result = this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID);
        // then
        assertThat(result).isPresent();
        assertThat(result.orElse(null)).isSameAs(String.class);
        assertThat(backingMap(this.registry)).hasSize(1);
    }

    @SuppressWarnings("unchecked")
    private static Map<URI, ClassName> backingMap(final GeneratedTypeNameRegistry target) throws Exception {
        assumeTrue(CLASS_NAMES_FIELD != null, "the private field 'classNames' is not available");
        return (Map<URI, ClassName>) CLASS_NAMES_FIELD.get(target);
    }

    @SuppressWarnings("unchecked")
    private static Map<URI, Object> untypedMap(final GeneratedTypeNameRegistry target) throws Exception {
        return (Map<URI, Object>) (Map<?, ?>) backingMap(target);
    }

    /**
     * Generic erasure defers the type error to the consuming side of the <em>caller</em>: because the
     * focal method reads the strongly typed {@code Map<URI, ClassName>}, the compiler inserts a
     * {@code checkcast} right at the map access. A polluted entry therefore fails eagerly inside the
     * lookup itself - the registry stays untouched either way.
     */
    @Test
    @DisplayName("heap pollution: a wrongly typed value fails eagerly with a ClassCastException")
    void testGetNestedClassName_WrongTypedValueCausesClassCastException() throws Exception {
        // given
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        untypedMap(this.registry).put(searchUri, "com.acme.process.Task_1");
        // when / then: the implicit checkcast happens inside the focal method
        assertThatThrownBy(() -> this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isInstanceOf(ClassCastException.class);
        // the polluted entry is still readable through the untyped view
        assertThat(untypedMap(this.registry).get(searchUri)).isEqualTo("com.acme.process.Task_1");
        assertThat(backingMap(this.registry)).hasSize(1);
    }

    /**
     * A second heap-pollution variant using an unrelated JDK type.
     */
    @Test
    @DisplayName("heap pollution: any non-ClassName object fails eagerly with a ClassCastException")
    void testGetNestedClassName_ArbitraryObjectTypeCausesClassCastException() throws Exception {
        // given
        URI searchUri = searchUriFor(this.registry, PROCESS_URI, TASK_ELEMENT_ID);
        untypedMap(this.registry).put(searchUri, String.class);
        // when / then
        assertThatThrownBy(() -> this.registry.getNestedClassName(PROCESS_URI, TASK_ELEMENT_ID)).isInstanceOf(ClassCastException.class);
        assertThat(untypedMap(this.registry).get(searchUri)).isSameAs(String.class);
        assertThat(backingMap(this.registry)).hasSize(1);
    }
}
