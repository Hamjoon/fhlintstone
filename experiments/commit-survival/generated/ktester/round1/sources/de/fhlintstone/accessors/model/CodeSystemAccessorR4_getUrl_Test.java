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
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR4_getUrl_Test {

    /**
     * Shared (stateless) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R4 resource.
     */
    private CodeSystem wrapped;

    /**
     * The object under test.
     */
    private CodeSystemAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is stateless for this test, so it can be shared.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        wrapped = mock(CodeSystem.class);
        accessor = new CodeSystemAccessorR4(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(wrapped);
        wrapped = null;
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Data provider for the TRUE branch: canonical url, url with a '#' version suffix and a
     * non-empty-but-blank url (HAPI's {@code hasUrl()} only rejects {@code null}/empty values).
     */
    static Stream<Arguments> presentUrlValues() {
        return Stream.of(// canonical url
        arguments("http://hl7.org/fhir/CodeSystem/example", "http://hl7.org/fhir/CodeSystem/example"), // url containing a version suffix - must be returned verbatim (no trimming/parsing)
        arguments("http://example.com/fhir/CodeSystem/test#2024-01-01", "http://example.com/fhir/CodeSystem/test#2024-01-01"), // url with embedded whitespace - still a non-blank value, hence present and verbatim
        arguments("http://example.com/fhir/CodeSystem/example code", "http://example.com/fhir/CodeSystem/example code"));
    }

    /**
     * Data provider for the ELSE branch: never assigned, empty string, explicitly cleared.
     */
    static Stream<Arguments> absentUrlValues() {
        return Stream.of(// freshly created resource - url was never assigned
        arguments("url element never assigned", (Supplier<CodeSystem>) CodeSystem::new), // url assigned and afterwards cleared again
        arguments("url explicitly set to \"\"", (Supplier<CodeSystem>) () -> codeSystemWithUrl("")), arguments("url set and then cleared via setUrl(null)", (Supplier<CodeSystem>) () -> {
            final CodeSystem codeSystem = codeSystemWithUrl("http://example.com/cs/v1");
            codeSystem.setUrl(null);
            return codeSystem;
        }), // blank values are considered "not present" as well
        arguments("url consisting of spaces only", (Supplier<CodeSystem>) () -> codeSystemWithUrl("   ")), arguments("url consisting of newline/tab/space only", (Supplier<CodeSystem>) () -> codeSystemWithUrl("\n\t ")));
    }

    /**
     * Data provider with unicode, oversized, lazily created and whitespace-only url payloads.
     */
    static Stream<Arguments> unusualUrlPayloads() {
        final String nonAsciiUrl = "http://example.com/fhir/CodeSystem/k\u00f6de-system#2024\u201101\u201101";
        final String oversizedUrl = "http://example.com/fhir/CodeSystem/" + repeat("a", 10_001);
        final String urlWithEmbeddedWhitespace = "http://example.com/fhir/CodeSystem/code system";
        return Stream.of(arguments("non-ASCII / special characters pass through unchanged", (Supplier<CodeSystem>) () -> codeSystemWithUrl(nonAsciiUrl), nonAsciiUrl), arguments("very long canonical url (> 10,000 characters) is not truncated", (Supplier<CodeSystem>) () -> codeSystemWithUrl(oversizedUrl), oversizedUrl), arguments("url element created lazily (no explicit id, never set via setUrl)", (Supplier<CodeSystem>) () -> {
            final CodeSystem codeSystem = new CodeSystem();
            codeSystem.getUrlElement().setValue("http://example.com/cs/lazy");
            return codeSystem;
        }, "http://example.com/cs/lazy"), arguments("embedded whitespace is neither trimmed nor encoded", (Supplier<CodeSystem>) () -> codeSystemWithUrl(urlWithEmbeddedWhitespace), urlWithEmbeddedWhitespace));
    }

    /**
     * Wraps a real (un-mocked) FHIR resource into a new accessor sharing the common cache.
     */
    private static CodeSystemAccessorR4 accessorWrapping(final CodeSystem codeSystem) {
        final CodeSystemAccessorR4 result = new CodeSystemAccessorR4(cache, codeSystem);
        assertNotNull(result);
        return result;
    }

    /**
     * Convenience factory for a {@link CodeSystem} with the given url value.
     */
    private static CodeSystem codeSystemWithUrl(final String url) {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(url);
        return codeSystem;
    }

    /**
     * Builds a repeated payload without relying on {@code String#repeat}.
     */
    private static String repeat(final String unit, final int count) {
        final StringBuilder builder = new StringBuilder(unit.length() * count);
        for (int i = 0; i < count; i++) {
            builder.append(unit);
        }
        return builder.toString();
    }

    /**
     * Runs {@code task} concurrently on {@code threadCount} threads which are released together and
     * records the first occurring failure (if any) in {@code failure}.
     */
    private static void runInParallel(final int threadCount, final int unusedIterations, final Runnable task, final AtomicReference<Throwable> failure) throws Exception {
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch ready = new CountDownLatch(threadCount);
        final CountDownLatch go = new CountDownLatch(1);
        try {
            final List<Future<?>> futures = new ArrayList<>(threadCount);
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    try {
                        go.await();
                        task.run();
                    } catch (final Throwable t) {
                        failure.compareAndSet(null, t);
                    }
                }));
            }
            ready.await(30, TimeUnit.SECONDS);
            go.countDown();
            for (final Future<?> future : futures) {
                future.get(60, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void test_GetUrl_WithoutUrl() {
        // given
        when(wrapped.hasUrl()).thenReturn(false);
        // when
        final Optional<String> url = accessor.getUrl();
        // then
        assertThat(url).isEmpty();
    }

    @Test
    void test_GetUrl_WithUrl() {
        // given
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> url = accessor.getUrl();
        // then
        assertThat(url).isPresent();
        assertThat(url).contains("Lorem ipsum");
    }

    @ParameterizedTest(name = "[{index}] url = \"{0}\"")
    @MethodSource("presentUrlValues")
    void test_GetUrl_WhenUrlElementIsPresent(final String configuredUrl, final String expectedUrl) {
        // given - a real (un-mocked) CodeSystem whose url element has been populated
        final CodeSystem codeSystem = codeSystemWithUrl(configuredUrl);
        final CodeSystemAccessorR4 subject = accessorWrapping(codeSystem);
        // when
        final Optional<String> url = subject.getUrl();
        // then - TRUE branch: present Optional carrying exactly the configured url
        assertThat(url).isNotNull();
        assertThat(url.isPresent()).isTrue();
        assertThat(url.get()).isEqualTo(expectedUrl);
        assertThat(url).contains(expectedUrl);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentUrlValues")
    void test_GetUrl_WhenUrlElementIsAbsent(final String scenario, final Supplier<CodeSystem> codeSystemFactory) {
        // given
        final CodeSystem codeSystem = codeSystemFactory.get();
        final CodeSystemAccessorR4 subject = accessorWrapping(codeSystem);
        // when
        final Optional<String> url = subject.getUrl();
        // then - ELSE branch: empty Optional, never a present-but-empty string
        assertThat(url).isNotNull();
        assertThat(url.isPresent()).isFalse();
        assertThat(url).isEmpty();
        assertThatThrownBy(() -> url.get()).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void test_GetUrl_NeverReturnsNull_AndIsRepeatable() {
        // given
        final CodeSystem codeSystem = codeSystemWithUrl("http://example.com/fhir/CodeSystem/example");
        final CodeSystemAccessorR4 subject = accessorWrapping(codeSystem);
        // case 1: the returned reference is never null (present case ...)
        final Optional<String> first = subject.getUrl();
        assertThat(first).isNotNull();
        assertThat(first.isPresent()).isTrue();
        // ... and also for the absent case, so callers may safely chain map/orElse
        final CodeSystemAccessorR4 withoutUrl = accessorWrapping(new CodeSystem());
        assertThat(withoutUrl.getUrl()).isNotNull();
        assertThat(withoutUrl.getUrl()).isEmpty();
        // case 2: side-effect free / idempotent - repeated calls return equal values
        final Optional<String> second = subject.getUrl();
        assertThat(second).isEqualTo(first);
        assertThat(second.get()).isEqualTo(first.get());
        assertThat(subject.getUrl()).isEqualTo(second);
        // case 3: no mutable handle is leaked - the wrapped resource keeps its own value untouched
        assertThat(codeSystem.getUrl()).isEqualTo("http://example.com/fhir/CodeSystem/example");
        assertThat(subject.getUrl()).contains("http://example.com/fhir/CodeSystem/example");
    }

    @Test
    void test_GetUrl_ReflectsLiveStateOfTheWrappedResource() {
        // case 1: url overwritten before the very first getUrl() invocation -> newest value wins
        final CodeSystem overwritten = codeSystemWithUrl("http://example.com/cs/v1");
        overwritten.setUrl("http://example.com/cs/v2");
        assertThat(accessorWrapping(overwritten).getUrl()).contains("http://example.com/cs/v2");
        // case 2: existing url element value emptied through the primitive-typeString path
        final CodeSystem emptied = codeSystemWithUrl("http://example.com/cs");
        emptied.getUrlElement().setValue("");
        assertThat(accessorWrapping(emptied).getUrl()).isEmpty();
        // case 3: shared-reference semantics - external mutation after construction is observable
        final CodeSystem shared = codeSystemWithUrl("http://example.com/original");
        final CodeSystemAccessorR4 subject = accessorWrapping(shared);
        assertThat(subject.getUrl()).contains("http://example.com/original");
        shared.setUrl("http://example.com/mutated");
        assertThat(subject.getUrl()).contains("http://example.com/mutated");
    }

    @Test
    void test_GetUrl_UnderConcurrentAccess() throws Exception {
        // ---- phase 1 (baseline): parallel readers on a stable url must all see the same value -----
        final String stableUrl = "http://example.com/cs/stable";
        final CodeSystemAccessorR4 stableAccessor = accessorWrapping(codeSystemWithUrl(stableUrl));
        final List<Optional<String>> stableResults = Collections.synchronizedList(new ArrayList<>());
        final AtomicReference<Throwable> stableFailure = new AtomicReference<>();
        runInParallel(8, 500, () -> {
            for (int i = 0; i < 500; i++) {
                stableResults.add(stableAccessor.getUrl());
            }
        }, stableFailure);
        assertThat(stableFailure.get()).isNull();
        assertThat(stableResults).isNotEmpty();
        assertThat(stableResults).allMatch(result -> result.isPresent() && stableUrl.equals(result.get()));
        // ---- phase 2: one reader while another thread mutates (v1 -> v2 -> cleared) ---------------
        final CodeSystem volatileResource = codeSystemWithUrl("http://example.com/cs/v1");
        final CodeSystemAccessorR4 volatileAccessor = accessorWrapping(volatileResource);
        final List<Optional<String>> observed = Collections.synchronizedList(new ArrayList<>());
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final CountDownLatch startSignal = new CountDownLatch(1);
        final Thread mutator = new Thread(() -> {
            try {
                startSignal.await();
                volatileResource.setUrl("http://example.com/cs/v2");
                Thread.sleep(1L);
                volatileResource.setUrl(null);
            } catch (final Throwable t) {
                failure.compareAndSet(null, t);
            }
        }, "url-mutator");
        final Thread reader = new Thread(() -> {
            try {
                startSignal.await();
                for (int i = 0; i < 5000; i++) {
                    observed.add(volatileAccessor.getUrl());
                }
            } catch (final Throwable t) {
                failure.compareAndSet(null, t);
            }
        }, "url-reader");
        mutator.start();
        reader.start();
        startSignal.countDown();
        mutator.join(TimeUnit.SECONDS.toMillis(30));
        reader.join(TimeUnit.SECONDS.toMillis(30));
        // then - no exception at all, and only the three legal states may be observed
        assertThat(failure.get()).isNull();
        assertThat(observed).isNotEmpty();
        assertThat(observed).allMatch(result -> Optional.of("http://example.com/cs/v1").equals(result) || Optional.of("http://example.com/cs/v2").equals(result) || result.isEmpty());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unusualUrlPayloads")
    void test_GetUrl_RobustAgainstUnusualUrlPayloads(final String scenario, final Supplier<CodeSystem> codeSystemFactory, final String expectedUrl) {
        // given
        final CodeSystemAccessorR4 subject = accessorWrapping(codeSystemFactory.get());
        // when
        final Optional<String> url = subject.getUrl();
        // then - no encoding, normalization, trimming, length validation or exception
        assertThat(url).isNotNull();
        assertThat(url.isPresent()).isTrue();
        assertThat(url.get()).isEqualTo(expectedUrl);
    }
}
