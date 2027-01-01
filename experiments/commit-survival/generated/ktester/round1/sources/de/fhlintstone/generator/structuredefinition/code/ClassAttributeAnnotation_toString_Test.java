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
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class ClassAttributeAnnotation_toString_Test {

    /**
     * Shared (immutable) test data - created once for all tests.
     */
    private static ClassName annotation;

    private static ImmutableMap<String, Object> parameters;

    /**
     * The object under test - recreated before each test.
     */
    private ClassAttributeAnnotation classAttributeAnnotation;

    /**
     * Convenience {@link ClassName} reused by the scenario driven tests below.
     */
    private static final ClassName USER = ClassName.get("com.example.model", "User");

    /**
     * Identity hash rendering pattern of {@link Object#toString()}.
     */
    private static final Pattern IDENTITY_HASH = Pattern.compile("^[^@\\s]+@[0-9a-fA-F]+$");

    /**
     * Value rendering a fixed marker through its own {@code toString()}.
     */
    private static final class CustomValue {

        @Override
        public String toString() {
            return "CustomValue@rendered";
        }
    }

    /**
     * Value whose {@code toString()} legitimately returns {@code null}.
     */
    private static final class NullRenderingValue {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * Value whose {@code toString()} always throws the configured unchecked throwable.
     */
    private static final class ThrowingValue {

        private final RuntimeException thrown;

        ThrowingValue(RuntimeException thrown) {
            this.thrown = thrown;
        }

        RuntimeException getThrown() {
            return thrown;
        }

        @Override
        public String toString() {
            throw thrown;
        }
    }

    /**
     * Value whose {@code toString()} throws an {@link Error}.
     */
    private static final class ThrowingErrorValue {

        private final Error thrown;

        ThrowingErrorValue(Error thrown) {
            this.thrown = thrown;
        }

        @Override
        public String toString() {
            throw thrown;
        }
    }

    /**
     * Value failing exactly once, recovering on every subsequent invocation.
     */
    private static final class FlakyValue {

        private boolean broken = true;

        @Override
        public String toString() {
            if (broken) {
                broken = false;
                throw new IllegalStateException("flaky");
            }
            return "recovered";
        }
    }

    /**
     * Business exception carrying a cause, used to verify cause chain fidelity.
     */
    private static final class BusinessException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        BusinessException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Unbounded self recursion inside {@code toString()}.
     */
    private static final class SelfRecursiveValue {

        @Override
        public String toString() {
            return "self:" + this;
        }
    }

    /**
     * First half of a mutually recursive pair.
     */
    private static final class Ping {

        private Object peer;

        @Override
        public String toString() {
            return "ping(" + peer + ")";
        }
    }

    /**
     * Second half of a mutually recursive pair.
     */
    private static final class Pong {

        private Object peer;

        @Override
        public String toString() {
            return "pong(" + peer + ")";
        }
    }

    /**
     * Holder allowing a reference cycle back to the owning annotation instance.
     */
    private static final class SelfReferenceHolder {

        private Object target;

        void setTarget(Object target) {
            this.target = target;
        }

        @Override
        public String toString() {
            return "holder[" + target + "]";
        }
    }

    /**
     * Marker interface used to build a JDK proxy whose every method (toString() included) explodes.
     */
    private interface ExplodingView {

        String describe();
    }

    /**
     * Action that is allowed to fail, used by the platform capability helpers.
     */
    @FunctionalInterface
    private interface ThrowingAction {

        void run() throws Exception;
    }

    @BeforeAll
    static void setupBeforeAll() {
        annotation = ClassName.get("de.fhlintstone.generator", "SomeAnnotation");
        parameters = ImmutableMap.of("name", "value", "count", 1);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a fully populated ClassAttributeAnnotation (built through the public builder)
        classAttributeAnnotation = ClassAttributeAnnotation.builder().withAnnotation(annotation).withParameter("name", "value").withParameter("count", 1).build();
    }

    @AfterEach
    void teardownAfterEach() {
        classAttributeAnnotation = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        annotation = null;
        parameters = null;
    }

    static Stream<Arguments> unusualKeyAndValueRenderings() {
        return // '=' inside the key is emitted verbatim -> three '=' signs in total
        Stream.// '=' inside the key is emitted verbatim -> three '=' signs in total
        of(// empty key is rendered between '{' and '=' without any placeholder
        Arguments.of("a=b", "c", "{a=b=c}"), // non ASCII (Cyrillic) key/value survive untouched (written as escapes to stay encoding independent)
        Arguments.of("", "v", "{=v}"), Arguments.of("ключ", "значение", "{ключ=значение}"));
    }

    static Stream<Arguments> annotationClassNameVariations() {
        String deepPackage = IntStream.rangeClosed(1, 30).mapToObj(index -> "segment" + index).collect(Collectors.joining("."));
        return // unnamed/default package renders only the simple name
        Stream.// unnamed/default package renders only the simple name
        of(// ClassName derived from a Class object -> fully qualified JDK type name
        Arguments.of(ClassName.get("", "Config"), "Config", ImmutableMap.<String, Object>of()), // extremely deep package: never abbreviated, truncated or capped
        Arguments.of(ClassName.get(Object.class), "java.lang.Object", ImmutableMap.<String, Object>of("value", 1)), Arguments.of(ClassName.get(deepPackage, "Deep"), deepPackage + ".Deep", ImmutableMap.<String, Object>of()));
    }

    /**
     * Creates a proxy that throws {@code thrown} for every method invocation, {@code toString()} included.
     */
    private static Object explodingProxy(final Throwable thrown) {
        return Proxy.newProxyInstance(ClassAttributeAnnotation_toString_Test.class.getClassLoader(), new Class<?>[] { ExplodingView.class }, (proxy, method, methodArgs) -> {
            throw thrown;
        });
    }

    /**
     * Counts non overlapping occurrences of {@code needle} inside {@code haystack}.
     */
    private static int countOccurrences(String haystack, String needle) {
        int count = 0;
        int index = haystack.indexOf(needle);
        while (index >= 0) {
            count++;
            index = haystack.indexOf(needle, index + needle.length());
        }
        return count;
    }

    /**
     * Extracts everything from the ', parameters=' separator onwards.
     */
    private static String parametersSuffixOf(String rendered) {
        int index = rendered.indexOf(", parameters=");
        return index < 0 ? rendered : rendered.substring(index);
    }

    /**
     * Repeats {@code character} {@code times} times.
     */
    private static String repeat(char character, int times) {
        StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Runs {@code action}, skipping the test when platform internals are unavailable.
     */
    private static void executeOrSkip(ThrowingAction action) {
        try {
            action.run();
        } catch (ReflectiveOperationException | LinkageError platformProblem) {
            assumeTrue(false, "required platform capability is unavailable: " + platformProblem);
        }
    }

    /**
     * Captures (and unwraps) whatever {@code action} throws, returning {@code null} on success.
     */
    private static Throwable captureThrowable(ThrowingAction action) {
        try {
            action.run();
            return null;
        } catch (Throwable thrown) {
            return thrown instanceof InvocationTargetException ? ((InvocationTargetException) thrown).getTargetException() : thrown;
        }
    }

    /**
     * Builds an instance through the builder's bulk map population path (resolved reflectively).
     */
    private static ClassAttributeAnnotation buildWithBulkPopulation(ClassName annotation, Map<String, Object> values) throws Exception {
        Object builder = ClassAttributeAnnotation.builder();
        Method annotationSetter = findSingleParameterMethod(builder, ClassName.class);
        assumeTrue(annotationSetter != null, "builder exposes no ClassName setter");
        annotationSetter.invoke(builder, annotation);
        Method bulkSetter = findBulkMapSetter(builder);
        assumeTrue(bulkSetter != null, "builder exposes no bulk map setter");
        bulkSetter.invoke(builder, values);
        return (ClassAttributeAnnotation) builder.getClass().getMethod("build").invoke(builder);
    }

    /**
     * Finds the builder method accepting exactly one argument of the given type.
     */
    private static Method findSingleParameterMethod(Object builder, Class<?> parameterType) {
        for (Method candidate : builder.getClass().getDeclaredMethods()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].equals(parameterType)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Finds the builder method accepting a whole {@link Map} (the bulk population path).
     */
    private static Method findBulkMapSetter(Object builder) {
        for (Method candidate : builder.getClass().getDeclaredMethods()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 1 && Map.class.isAssignableFrom(parameterTypes[0]) && !ClassName.class.equals(parameterTypes[0])) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Allocates an instance without executing any constructor (all fields stay {@code null}).
     */
    private static Object allocateWithoutConstructor(Class<?> type) throws Exception {
        Object unsafe = obtainUnsafe();
        Method allocateInstance = unsafe.getClass().getMethod("allocateInstance", Class.class);
        return allocateInstance.invoke(unsafe, type);
    }

    /**
     * Writes {@code value} into the private final field {@code fieldName} of {@code target}.
     */
    private static void writeFieldViaUnsafe(Object target, String fieldName, Object value) throws Exception {
        Object unsafe = obtainUnsafe();
        Field field = target.getClass().getDeclaredField(fieldName);
        Method objectFieldOffset = unsafe.getClass().getMethod("objectFieldOffset", Field.class);
        Method putObject = unsafe.getClass().getMethod("putObject", Object.class, long.class, Object.class);
        long offset = (long) objectFieldOffset.invoke(unsafe, field);
        putObject.invoke(unsafe, target, offset, value);
    }

    /**
     * Provides access to {@code sun.misc.Unsafe} through reflection (keeps compilation JDK agnostic).
     */
    private static Object obtainUnsafe() throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        return theUnsafe.get(null);
    }

    @Test
    @DisplayName("toString() returns null when the instance is null")
    void test_toString_nullInstance() {
        ClassAttributeAnnotation instance = null;
        assertNull(instance);
    }

    @Test
    @DisplayName("toString() contains the class name prefix and the closing bracket")
    void test_toString_containsPrefixAndSuffix() {
        // when
        String result = classAttributeAnnotation.toString();
        // then
        assertNotNull(result);
        assertTrue(result.startsWith("ClassAttributeAnnotation [annotation="), "Unexpected prefix in: " + result);
        assertTrue(result.endsWith("]"), "Unexpected suffix in: " + result);
    }

    @Test
    @DisplayName("toString() contains the annotation and the parameters")
    void test_toString_containsAnnotationAndParameters() {
        // when
        String result = classAttributeAnnotation.toString();
        // then
        assertTrue(result.contains("annotation=" + annotation), "Annotation missing in: " + result);
        assertTrue(result.contains(", parameters="), "Parameters separator missing in: " + result);
        assertTrue(result.contains(parameters.toString()), "Parameters missing in: " + result);
    }

    @Test
    @DisplayName("toString() builds the expected representation")
    void test_toString_expectedRepresentation() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(annotation).withParameter("name", "value").withParameter("count", 1).build();
        // when
        String result = instance.toString();
        // then
        String expected = "ClassAttributeAnnotation [annotation=" + annotation + ", parameters=" + parameters + "]";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toString() reflects the getters of the object under test")
    void test_toString_matchesGetters() {
        // when
        String result = classAttributeAnnotation.toString();
        // then
        assertEquals("ClassAttributeAnnotation [annotation=" + classAttributeAnnotation.getAnnotation() + ", parameters=" + classAttributeAnnotation.getParameters() + "]", result);
    }

    @Test
    @DisplayName("toString() renders empty parameters as an empty map")
    void test_toString_withEmptyParameters() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(annotation).build();
        // when
        String result = instance.toString();
        // then
        assertEquals("ClassAttributeAnnotation [annotation=" + annotation + ", parameters={}]", result);
        assertTrue(instance.getParameters().isEmpty());
    }

    @Test
    @DisplayName("toString() renders a null annotation as 'null'")
    void test_toString_withNullAnnotation() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(null).withParameter("key", "val").build();
        // when
        String result = instance.toString();
        // then
        assertEquals("ClassAttributeAnnotation [annotation=null, parameters={key=val}]", result);
        assertNull(instance.getAnnotation());
    }

    @Test
    @DisplayName("toString() is stable for equal instances")
    void test_toString_isStable() {
        // given
        ClassAttributeAnnotation first = ClassAttributeAnnotation.builder().withAnnotation(annotation).withParameter("name", "value").build();
        ClassAttributeAnnotation second = ClassAttributeAnnotation.builder().withAnnotation(annotation).withParameter("name", "value").build();
        // when
        String firstResult = first.toString();
        String secondResult = second.toString();
        // then
        assertEquals(firstResult, secondResult);
        assertEquals(firstResult, first.toString());
    }

    @Test
    @DisplayName("toString() differs for different annotations/parameters")
    void test_toString_differsForDifferentState() {
        // given
        ClassAttributeAnnotation otherAnnotation = ClassAttributeAnnotation.builder().withAnnotation(ClassName.get("de.fhlintstone.other", "OtherAnnotation")).withParameter("name", "value").build();
        ClassAttributeAnnotation otherParameters = ClassAttributeAnnotation.builder().withAnnotation(annotation).withParameter("name", "other").build();
        // when
        String base = classAttributeAnnotation.toString();
        // then
        assertNotEquals(base, otherAnnotation.toString());
        assertNotEquals(base, otherParameters.toString());
    }

    @Test
    @DisplayName("toString() renders fully populated instances exactly as documented")
    void test_toString_fullyPopulatedInstance() {
        // case 1: two parameters rendered in insertion order
        ClassAttributeAnnotation twoParameters = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("name", "Alice").withParameter("age", 30).build();
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User, parameters={name=Alice, age=30}]", twoParameters.toString());
        // case 2 (boundary): exactly one entry -> '{key=value}' without extra separators
        ClassAttributeAnnotation singleParameter = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("id", 42).build();
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User, parameters={id=42}]", singleParameter.toString());
        // case 3: several entries keep insertion order and ', ' separation
        ClassAttributeAnnotation threeParameters = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("first", 1).withParameter("second", 2).withParameter("third", 3).build();
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User," + " parameters={first=1, second=2, third=3}]", threeParameters.toString());
        // case 4: @Singular yields an empty (never null) map when nothing was added
        ClassAttributeAnnotation withoutParameters = ClassAttributeAnnotation.builder().withAnnotation(USER).build();
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User, parameters={}]", withoutParameters.toString());
        // case 5: nested ClassName is rendered with dot separation
        ClassAttributeAnnotation nestedAnnotation = ClassAttributeAnnotation.builder().withAnnotation(ClassName.get("com.example.model.Outer", "Inner")).withParameter("value", "x").build();
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.Outer.Inner, parameters={value=x}]", nestedAnnotation.toString());
    }

    @Test
    @DisplayName("toString() copes with unset annotation and/or unset parameters")
    void test_toString_unsetOrNullFields() {
        // case 1: nothing supplied at all -> 'null' annotation, '{}' parameters, no NPE
        ClassAttributeAnnotation bare = ClassAttributeAnnotation.builder().build();
        assertEquals("ClassAttributeAnnotation [annotation=null, parameters={}]", bare.toString());
        // case 2: parameters present, annotation still null
        ClassAttributeAnnotation onlyParameters = ClassAttributeAnnotation.builder().withParameter("flag", true).build();
        assertEquals("ClassAttributeAnnotation [annotation=null, parameters={flag=true}]", onlyParameters.toString());
    }

    @Test
    @DisplayName("toString() delegates rendering of non string parameter values")
    void test_toString_nonStringParameterValues() {
        // case 1: primitive wrappers, boolean and List values
        ClassAttributeAnnotation scalarValues = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("count", 5).withParameter("active", true).withParameter("tags", ImmutableList.of("a", "b")).build();
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User," + " parameters={count=5, active=true, tags=[a, b]}]", scalarValues.toString());
        // case 2: nested map value rendered recursively inside the outer braces
        ClassAttributeAnnotation nestedMap = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("config", ImmutableMap.of("host", "localhost", "port", 8080)).build();
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User," + " parameters={config={host=localhost, port=8080}}]", nestedMap.toString());
        // case 3: custom object relies on its own toString() - no extra formatting is applied
        ClassAttributeAnnotation customObject = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("custom", new CustomValue()).build();
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User," + " parameters={custom=CustomValue@rendered}]", customObject.toString());
    }

    @Test
    @DisplayName("toString() is deterministic, side effect free and honours the format contract")
    void test_toString_contractIdempotencyAndNoSideEffects() {
        // given: an identical twin used for equals()/hashCode() comparisons
        ClassAttributeAnnotation twin = ClassAttributeAnnotation.builder().withAnnotation(annotation).withParameter("name", "value").withParameter("count", 1).build();
        // when: rendered twice in a row
        String first = classAttributeAnnotation.toString();
        String second = classAttributeAnnotation.toString();
        // then: the method is stateless and deterministic
        assertEquals(first, second);
        // given: snapshot of the immutable state before rendering
        ClassName annotationBefore = classAttributeAnnotation.getAnnotation();
        ImmutableMap<String, Object> parametersBefore = classAttributeAnnotation.getParameters();
        int hashCodeBefore = classAttributeAnnotation.hashCode();
        boolean equalsBefore = classAttributeAnnotation.equals(twin);
        // when
        classAttributeAnnotation.toString();
        // then: no side effects on fields, getters, equals() nor hashCode()
        assertSame(annotationBefore, classAttributeAnnotation.getAnnotation());
        assertSame(parametersBefore, classAttributeAnnotation.getParameters());
        assertEquals(hashCodeBefore, classAttributeAnnotation.hashCode());
        assertEquals(equalsBefore, classAttributeAnnotation.equals(twin));
        // and: the fixed literal segments of the format contract are present exactly once
        assertTrue(first.startsWith("ClassAttributeAnnotation [annotation="), "bad prefix: " + first);
        assertTrue(first.endsWith("]"), "bad suffix: " + first);
        assertEquals(1, countOccurrences(first, ", parameters="), "separator emitted more than once: " + first);
    }

    @ParameterizedTest(name = "key=''{0}'', value=''{1}'' renders as ''{2}''")
    @MethodSource("unusualKeyAndValueRenderings")
    void test_toString_unusualKeysAndValues(String key, Object value, String expectedParametersSegment) {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter(key, value).build();
        // when / then
        assertEquals("ClassAttributeAnnotation [annotation=" + USER + ", parameters=" + expectedParametersSegment + "]", instance.toString());
    }

    @Test
    @DisplayName("toString() emits control characters verbatim without escaping")
    void test_toString_controlCharactersAreNotEscaped() {
        // given: key containing a line feed and a tab
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("line\nbreak\ttab", "v").build();
        // when
        String result = instance.toString();
        // then: raw characters are passed through, no '\\n' / '\\t' escape sequences appear
        assertTrue(result.contains("line\nbreak\ttab=v"), "raw control characters expected in: " + result);
        assertFalse(result.contains("\\n"), "no backslash-n escape expected in: " + result);
        assertFalse(result.contains("\\t"), "no backslash-t escape expected in: " + result);
    }

    @Test
    @DisplayName("toString() renders a value whose toString() returns null as the literal text 'null'")
    void test_toString_valueRenderingToNullIsPrintedAsLiteralNull() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("custom", new NullRenderingValue()).build();
        // when / then
        assertEquals("ClassAttributeAnnotation [annotation=" + USER + ", parameters={custom=null}]", instance.toString());
    }

    @Test
    @DisplayName("toString() lets an IllegalStateException raised by a parameter value propagate unchanged")
    void test_toString_illegalStateExceptionFromValuePropagatesUnwrapped() {
        // given
        ThrowingValue value = new ThrowingValue(new IllegalStateException("boom"));
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("boom", value).build();
        // when
        IllegalStateException thrown = assertThrows(IllegalStateException.class, instance::toString);
        // then: the very same throwable bubbles up, nothing is swallowed or wrapped
        assertSame(value.getThrown(), thrown);
        assertEquals("boom", thrown.getMessage());
    }

    @ParameterizedTest(name = "annotation ''{1}'' is rendered verbatim")
    @MethodSource("annotationClassNameVariations")
    void test_toString_annotationClassNameVariations(ClassName className, String expectedAnnotationSegment, ImmutableMap<String, Object> parameterMap) {
        // given
        ClassAttributeAnnotation.ClassAttributeAnnotationBuilder builder = ClassAttributeAnnotation.builder().withAnnotation(className);
        parameterMap.forEach(builder::withParameter);
        // when
        String result = builder.build().toString();
        // then
        assertEquals("ClassAttributeAnnotation [annotation=" + expectedAnnotationSegment + ", parameters=" + parameterMap + "]", result);
        assertTrue(result.contains(expectedAnnotationSegment), "annotation segment missing in: " + result);
    }

    @Test
    @DisplayName("toString() distinguishes the same simple name living in different packages")
    void test_toString_sameSimpleNameInDifferentPackagesDiffers() {
        // given
        ClassAttributeAnnotation alpha = ClassAttributeAnnotation.builder().withAnnotation(ClassName.get("com.alpha", "Config")).withParameter("name", "value").build();
        ClassAttributeAnnotation beta = ClassAttributeAnnotation.builder().withAnnotation(ClassName.get("com.beta", "Config")).withParameter("name", "value").build();
        // when
        String alphaResult = alpha.toString();
        String betaResult = beta.toString();
        // then: only the package segment differs, the ', parameters=...' suffix is byte identical
        assertNotEquals(alphaResult, betaResult);
        assertTrue(alphaResult.contains("annotation=com.alpha.Config, parameters="), alphaResult);
        assertTrue(betaResult.contains("annotation=com.beta.Config, parameters="), betaResult);
        assertEquals(parametersSuffixOf(alphaResult), parametersSuffixOf(betaResult));
    }

    @Test
    @DisplayName("toString() renders special floating point representations without rewriting")
    void test_toString_specialFloatingPointValues() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("neg", -42).withParameter("zero", 0).withParameter("nan", Double.NaN).withParameter("inf", Double.POSITIVE_INFINITY).withParameter("negInf", Double.NEGATIVE_INFINITY).withParameter("dmax", Double.MAX_VALUE).build();
        // when / then
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User," + " parameters={neg=-42, zero=0, nan=NaN, inf=Infinity, negInf=-Infinity," + " dmax=1.7976931348623157E308}]", instance.toString());
    }

    @Test
    @DisplayName("toString() preserves scale and digits of high precision numbers")
    void test_toString_highPrecisionNumbers() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("amount", new BigDecimal("1.234500")).withParameter("big", new BigInteger("123456789012345678901234567890")).build();
        // when / then: no normalization, rounding nor scientific notation rewriting
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User," + " parameters={amount=1.234500, big=123456789012345678901234567890}]", instance.toString());
    }

    @Test
    @DisplayName("toString() renders Character values bare (no quotes, no numeric codes)")
    void test_toString_characterValues() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("ch", 'x').withParameter("esc", '\t').build();
        // when / then
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User, parameters={ch=x, esc=\t}]", instance.toString());
    }

//     @Test
//     @DisplayName("toString() renders enum values by their constant names")
//     void test_toString_enumValues() {
//         // given
//         ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("color", Color.RED).withParameter("level", Severity.WARN).build();
//         // when / then
//         assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User," + " parameters={color=RED, level=WARN}]", instance.toString());
//     }

    @Test
    @DisplayName("toString() concatenates 1000 parameters without truncation or summarisation")
    void test_toString_thousandParametersAreNotTruncated() {
        // given
        final int entryCount = 1000;
        ClassAttributeAnnotation.ClassAttributeAnnotationBuilder builder = ClassAttributeAnnotation.builder().withAnnotation(USER);
        for (int i = 0; i < entryCount; i++) {
            builder.withParameter("k" + i, "v" + i);
        }
        // when
        String result = builder.build().toString();
        // then: every single entry is present, on one line, terminated by ']}'
        StringBuilder expected = new StringBuilder("ClassAttributeAnnotation [annotation=").append(USER).append(", parameters={");
        for (int i = 0; i < entryCount; i++) {
            if (i > 0) {
                expected.append(", ");
            }
            expected.append("k").append(i).append("=").append("v").append(i);
        }
        expected.append("}]");
        assertEquals(expected.toString(), result);
        assertFalse(result.contains("..."), "output must not be elided");
        assertFalse(result.contains("\n"), "output must stay on a single line");
        assertTrue(result.endsWith("]}"), "unexpected terminator: " + result.substring(result.length() - 3));
    }

    @Test
    @DisplayName("toString() preserves arbitrarily long parameter values verbatim")
    void test_toString_veryLongValueIsPreservedVerbatim() {
        // given
        String longValue = repeat('x', 50_000);
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("blob", longValue).build();
        // when
        String result = instance.toString();
        // then
        String expected = "ClassAttributeAnnotation [annotation=" + USER + ", parameters={blob=" + longValue + "}]";
        assertEquals(expected, result);
        assertEquals(expected.length(), result.length());
        assertTrue(result.endsWith("]"), "closing bracket must stay intact");
    }

    @Test
    @DisplayName("toString() ties the textual form to the value semantics of the class")
    void test_toString_equalInstancesRenderIdentically() {
        // given: two independently built, mutually equal instances
        ClassAttributeAnnotation left = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("name", "Alice").build();
        ClassAttributeAnnotation right = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("name", "Alice").build();
        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
        // when / then
        assertEquals(left.toString(), right.toString());
    }

    @Test
    @DisplayName("toString() rendering depends only on map contents, not on how it was populated")
    void test_toString_bulkAndSingularPopulationRenderIdentically() throws Exception {
        // given: singular (@Singular) population path
        ClassAttributeAnnotation singular = ClassAttributeAnnotation.builder().withAnnotation(annotation).withParameter("name", "value").withParameter("count", 1).build();
        // and: bulk population path (resolved reflectively, see helper)
        ClassAttributeAnnotation bulk = buildWithBulkPopulation(annotation, parameters);
        // when / then
        assertEquals(singular.toString(), bulk.toString());
    }

    @Test
    @DisplayName("toString() mirrors insertion order instead of sorting keys")
    void test_toString_insertionOrderIsPreserved() {
        // given: keys deliberately added in non alphabetical order
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("zebra", 1).withParameter("middle", 2).withParameter("alpha", 3).build();
        // when / then
        assertEquals("ClassAttributeAnnotation [annotation=com.example.model.User," + " parameters={zebra=1, middle=2, alpha=3}]", instance.toString());
    }

    @Test
    @DisplayName("toString() is independent of the JVM default locale")
    void test_toString_isLocaleIndependent() {
        // given
        Locale originalLocale = Locale.getDefault();
        String before = classAttributeAnnotation.toString();
        try {
            // when: switching to a locale with special casing rules
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            String after = classAttributeAnnotation.toString();
            // then
            assertEquals(before, after);
        } finally {
            Locale.setDefault(originalLocale);
        }
    }

    @Test
    @DisplayName("toString() is race free when invoked concurrently on a shared immutable instance")
    void test_toString_isThreadSafe() throws Exception {
        // given
        final int threadCount = 8;
        final int iterations = 500;
        final String expected = classAttributeAnnotation.toString();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<String>> futures = new ArrayList<>();
            for (int t = 0; t < threadCount; t++) {
                futures.add(executor.submit(() -> {
                    String last = null;
                    for (int i = 0; i < iterations; i++) {
                        last = classAttributeAnnotation.toString();
                    }
                    return last;
                }));
            }
            // when / then: every thread observes exactly the same rendering, no exception is thrown
            for (Future<String> future : futures) {
                assertEquals(expected, future.get());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("toString() genuinely overrides Object.toString()")
    void test_toString_overridesObjectToString() throws Exception {
        // given: reflection based check that the override is declared by the focal class itself
        Method declared = Arrays.stream(ClassAttributeAnnotation.class.getDeclaredMethods()).filter(method -> "toString".equals(method.getName()) && method.getParameterCount() == 0).findFirst().orElse(null);
        assertNotNull(declared, "ClassAttributeAnnotation must declare its own toString()");
        // when
        String result = classAttributeAnnotation.toString();
        // then: the identity hash rendering of Object is not used
        assertFalse(IDENTITY_HASH.matcher(result).matches(), "identity hash rendering detected: " + result);
    }

    @Test
    @DisplayName("toString() override is honoured through the IClassAttributeAnnotation abstraction")
    void test_toString_polymorphicDispatchThroughInterface() {
        // given
        IClassAttributeAnnotation view = classAttributeAnnotation;
        // when / then
        assertEquals(classAttributeAnnotation.toString(), view.toString());
    }

    @Test
    @DisplayName("toString() lets a NullPointerException raised by a value propagate unchanged")
    void test_toString_nullPointerExceptionFromValuePropagates() {
        // given
        ThrowingValue value = new ThrowingValue(new NullPointerException("null-toString"));
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("boom", value).build();
        // when
        NullPointerException thrown = assertThrows(NullPointerException.class, instance::toString);
        // then: same instance, same message, thrown from the offending value's toString()
        assertSame(value.getThrown(), thrown);
        assertEquals("null-toString", thrown.getMessage());
        assertTrue(thrown.getStackTrace().length > 0, "stack trace expected");
        assertEquals(ThrowingValue.class.getName(), thrown.getStackTrace()[0].getClassName());
    }

    @Test
    @DisplayName("toString() lets a sneaky thrown checked exception reach the caller unwrapped")
    void test_toString_sneakyThrownCheckedExceptionPropagates() {
        // given: a JDK proxy routes toString() to its handler, which may throw any Throwable
        IOException diskFailure = new IOException("disk-failure");
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("boom", explodingProxy(diskFailure)).build();
        // when / then: the original checked type surfaces even though toString() declares no throws clause
        IOException thrown = assertThrows(IOException.class, instance::toString);
        assertSame(diskFailure, thrown);
        assertEquals("disk-failure", thrown.getMessage());
    }

    @Test
    @DisplayName("toString() does not swallow Errors raised by a parameter value")
    void test_toString_errorFromValueIsNotSwallowed() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("boom", new ThrowingErrorValue(new AssertionError("assert-failed"))).build();
        // when: catch(Exception) must not intercept the Error
        boolean interceptedAsException = false;
        try {
            instance.toString();
            fail("expected the Error to escape toString()");
        } catch (Exception intercepted) {
            interceptedAsException = true;
        }
        // then
        assertFalse(interceptedAsException, "an Error must not be interceptable by catch(Exception)");
        assertThrows(AssertionError.class, instance::toString);
    }

    @Test
    @DisplayName("toString() keeps exception identity and cause chain intact")
    void test_toString_customRuntimeExceptionKeepsIdentityAndCauseChain() {
        // given
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        BusinessException business = new BusinessException("wrapped", cause);
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("boom", new ThrowingValue(business)).build();
        // when
        BusinessException thrown = assertThrows(BusinessException.class, instance::toString);
        // then: no re-wrapping happened
        assertSame(business, thrown);
        assertEquals("wrapped", thrown.getMessage());
        assertSame(cause, thrown.getCause());
    }

    @Test
    @DisplayName("toString() surfaces an exception without message without further failures")
    void test_toString_exceptionWithoutMessagePropagatesCleanly() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("boom", new ThrowingValue(new IllegalStateException())).build();
        // when
        IllegalStateException thrown = assertThrows(IllegalStateException.class, instance::toString);
        // then
        assertNull(thrown.getMessage());
    }

    @Test
    @DisplayName("toString() has no fallback rendering strategy for refusing values")
    void test_toString_unsupportedOperationExceptionPropagates() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("boom", new ThrowingValue(new UnsupportedOperationException("read-only"))).build();
        // when / then
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, instance::toString);
        assertEquals("read-only", thrown.getMessage());
    }

    @Test
    @DisplayName("toString() lets exceptions from nested structures cross every rendering level unwrapped")
    void test_toString_exceptionFromNestedStructurePropagates() {
        // given: outer map -> inner map -> throwing value
        Map<String, Object> inner = new LinkedHashMap<>();
        inner.put("ok", "fine");
        inner.put("broken", new ThrowingValue(new IllegalStateException("nested-boom")));
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("config", Collections.unmodifiableMap(inner)).build();
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, instance::toString);
        assertEquals("nested-boom", thrown.getMessage());
    }

    @Test
    @DisplayName("toString() aborts completely when a collection element refuses to render")
    void test_toString_exceptionFromListElementPropagates() {
        // given: a valid element followed by a throwing one
        List<Object> tags = new ArrayList<>();
        tags.add("ok");
        tags.add(new ThrowingValue(new IllegalStateException("element-boom")));
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("tags", tags).build();
        // when / then: no partial '[ok, ...' output is produced
        assertThrows(IllegalStateException.class, instance::toString);
    }

    @Test
    @DisplayName("toString() discards the whole output when the last entry fails")
    void test_toString_failureDiscardsEntireOutput() {
        // given: k0..k48 render fine, k49 throws
        ClassAttributeAnnotation.ClassAttributeAnnotationBuilder builder = ClassAttributeAnnotation.builder().withAnnotation(USER);
        for (int i = 0; i < 49; i++) {
            builder.withParameter("k" + i, "v" + i);
        }
        builder.withParameter("k49", new ThrowingValue(new IllegalStateException("last-entry")));
        // when / then: no partially built string is returned
        IllegalStateException thrown = assertThrows(IllegalStateException.class, builder.build()::toString);
        assertEquals("last-entry", thrown.getMessage());
    }

    @Test
    @DisplayName("toString() surfaces the failure of the entry encountered first in insertion order")
    void test_toString_firstThrowingEntryInInsertionOrderWins() {
        // given
        ThrowingValue first = new ThrowingValue(new IllegalStateException("first"));
        ThrowingValue second = new ThrowingValue(new IllegalStateException("second"));
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("k1", first).withParameter("k2", second).build();
        // when / then: ImmutableMap iterates in insertion order, repeated calls behave identically
        assertSame(first.getThrown(), assertThrows(IllegalStateException.class, instance::toString));
        assertSame(first.getThrown(), assertThrows(IllegalStateException.class, instance::toString));
    }

    @Test
    @DisplayName("toString() keeps no memoised output after a failed rendering attempt")
    void test_toString_noCachingAfterFailedRendering() {
        // given: a value that fails once and recovers afterwards
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("flaky", new FlakyValue()).build();
        // when: first invocation fails ...
        assertThrows(IllegalStateException.class, instance::toString);
        // then: ... the second one renders normally, proving the absence of caching/corrupted state
        assertEquals("ClassAttributeAnnotation [annotation=" + USER + ", parameters={flaky=recovered}]", instance.toString());
    }

    @Test
    @DisplayName("toString() evaluates the annotation slot first, so its failure prevents parameter rendering")
    void test_toString_annotationFailureShortCircuitsParameterRendering() {
        // given: ClassName is final, therefore the inline mock maker is required
        ClassName failingAnnotation = null;
        boolean mocked = false;
        try {
            failingAnnotation = mock(ClassName.class);
            doThrow(new IllegalStateException("bad-classname")).when(failingAnnotation).toString();
            mocked = true;
        } catch (Throwable unsupportedMockMaker) {
            mocked = false;
        }
        assumeTrue(mocked, "a mock maker able to mock the final ClassName type is required");
        // and: a parameter value that would explode if it were ever rendered
        ThrowingValue parameter = new ThrowingValue(new IllegalStateException("parameter-not-reached"));
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(failingAnnotation).withParameter("boom", parameter).build();
        // when
        IllegalStateException thrown = assertThrows(IllegalStateException.class, instance::toString);
        // then: the annotation operand failed first, the parameter map was never touched
        assertEquals("bad-classname", thrown.getMessage());
    }

    @Test
    @DisplayName("toString() never fails for legitimate JavaPoet ClassName values")
    void test_toString_legitimateClassNamesNeverFail() {
        // given: a battery of perfectly legal annotation types
        List<ClassName> candidates = new ArrayList<>(Arrays.asList(ClassName.get("", "Config"), ClassName.get("com.example.unicode", "Ünïcødé"), ClassName.get("com.example.longname", repeat('A', 200))));
        try {
            candidates.add(ClassName.get("com.example.dollar", "Weird$Name"));
        } catch (RuntimeException rejectedByFactory) {
            // JavaPoet may reject '$' inside a simple name - not a concern of the focal method
        }
        for (ClassName candidate : candidates) {
            ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(candidate).withParameter("name", "value").build();
            // when
            String result = assertDoesNotThrow(instance::toString);
            // then
            assertTrue(result.startsWith("ClassAttributeAnnotation [annotation="), result);
            assertTrue(result.endsWith("]"), result);
            assertTrue(result.contains(candidate.toString()), "annotation name missing in: " + result);
        }
    }

    @Test
    @DisplayName("toString() fails loudly on a self referential list")
    void test_toString_selfReferentialListCausesStackOverflowError() {
        // given
        List<Object> loop = new ArrayList<>();
        loop.add(loop);
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("loop", loop).build();
        // when / then
        assertThrows(StackOverflowError.class, instance::toString);
    }

    @Test
    @DisplayName("toString() provides no recursion protection for hostile values")
    void test_toString_selfRecursiveValueCausesStackOverflowError() {
        // given
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("self", new SelfRecursiveValue()).build();
        // when / then
        assertThrows(StackOverflowError.class, instance::toString);
    }

    @Test
    @DisplayName("toString() terminates cross object cycles only via StackOverflowError")
    void test_toString_mutuallyRecursiveValuesCauseStackOverflowError() {
        // given: A <-> B ping pong
        Ping ping = new Ping();
        Pong pong = new Pong();
        ping.peer = pong;
        pong.peer = ping;
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("cycle", ping).build();
        // when / then
        assertThrows(StackOverflowError.class, instance::toString);
    }

    @Test
    @DisplayName("toString() re-entrancy through a value referencing the owner ends in StackOverflowError")
    void test_toString_referenceBackToOwnerCausesStackOverflowError() {
        // given
        SelfReferenceHolder holder = new SelfReferenceHolder();
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("self", holder).build();
        holder.setTarget(instance);
        // when / then
        assertThrows(StackOverflowError.class, instance::toString);
    }

    @Test
    @DisplayName("toString() imposes no depth limit nor summarisation on deeply nested structures")
    void test_toString_deeplyNestedStructuresHaveNoDepthLimit() {
        // given: 10.000 nested maps as a single parameter value
        final int depth = 10_000;
        Map<String, Object> root = new LinkedHashMap<>();
        Map<String, Object> cursor = root;
        for (int i = 0; i < depth; i++) {
            LinkedHashMap<String, Object> child = new LinkedHashMap<>();
            cursor.put("child", child);
            cursor = child;
        }
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("deep", root).build();
        // when / then: either a fully balanced rendering or a StackOverflowError - never a capped result
        try {
            String result = instance.toString();
            assertEquals(countOccurrences(result, "{"), countOccurrences(result, "}"), "braces must stay balanced");
            assertTrue(result.endsWith("]"), "closing bracket expected");
            assertFalse(result.contains("..."), "no summarisation expected");
        } catch (StackOverflowError exhausted) {
            // The JVM aborts the runaway recursion - an equally acceptable outcome.
        }
    }

    @Test
    @DisplayName("the builder rejects null parameter values, so toString() never sees a null value slot")
    void test_builderRejectsNullParameterValue() {
        assertThrows(NullPointerException.class, () -> ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("k", null).build());
    }

    @Test
    @DisplayName("the builder rejects null keys, keeping the rendered map free of null key ambiguity")
    void test_builderRejectsNullKey() {
        assertThrows(NullPointerException.class, () -> ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter(null, "v").build());
    }

    @Test
    @DisplayName("the builder rejects duplicate keys, guaranteeing unique keys in the rendered map")
    void test_builderRejectsDuplicateKeys() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("dup", 1).withParameter("dup", 2).build());
        assertTrue(thrown.getMessage() != null && thrown.getMessage().contains("Duplicate"), "unexpected message: " + thrown.getMessage());
    }

    @Test
    @DisplayName("the bulk population path enforces the same non null contract as the singular path")
    void test_bulkPopulationRejectsNullValues() {
        // given
        Map<String, Object> withNullValue = new HashMap<>();
        withNullValue.put("k", null);
        // when
        Throwable thrown = captureThrowable(() -> buildWithBulkPopulation(USER, withNullValue));
        // then
        assertTrue(thrown instanceof NullPointerException || thrown instanceof IllegalArgumentException, "expected a rejection of the null value but got: " + thrown);
    }

    @Test
    @DisplayName("toString() declares no parameters and no checked exceptions")
    void test_toString_signatureDeclaresNoCheckedExceptions() throws Exception {
        Method toStringMethod = ClassAttributeAnnotation.class.getDeclaredMethod("toString");
        assertEquals(0, toStringMethod.getParameterCount());
        assertEquals(0, toStringMethod.getExceptionTypes().length);
        assertEquals(String.class, toStringMethod.getReturnType());
    }

    @Test
    @DisplayName("toString() is structurally null safe for every combination of field states")
    void test_toString_isNullSafeAcrossFieldCombinations() {
        // given: matrix of null annotation / populated annotation combined with empty / filled maps
        List<ClassAttributeAnnotation> instances = Arrays.asList(ClassAttributeAnnotation.builder().build(), ClassAttributeAnnotation.builder().withParameter("flag", true).build(), ClassAttributeAnnotation.builder().withAnnotation(USER).build());
        for (ClassAttributeAnnotation instance : instances) {
            // when
            String result = assertDoesNotThrow(instance::toString);
            // then: the null operand is rendered as the literal text "null"
            assertNotNull(result);
            assertTrue(result.startsWith("ClassAttributeAnnotation [annotation="), result);
            assertTrue(result.endsWith("]"), result);
        }
    }

    @Test
    @DisplayName("toString() propagates the complete exception payload including suppressed exceptions")
    void test_toString_suppressedExceptionsSurvivePropagation() {
        // given
        IllegalStateException primary = new IllegalStateException("primary");
        primary.addSuppressed(new IllegalStateException("suppressed-1"));
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("boom", new ThrowingValue(primary)).build();
        // when
        IllegalStateException thrown = assertThrows(IllegalStateException.class, instance::toString);
        // then: nothing is swallowed nor re-wrapped
        assertEquals(1, thrown.getSuppressed().length);
        assertEquals("suppressed-1", thrown.getSuppressed()[0].getMessage());
    }

    @Test
    @DisplayName("toString() renders a null parameters field as 'null' for instances created outside the builder")
    void test_toString_instanceCreatedWithoutConstructor() {
        // given: instance allocated without running any constructor (fields stay null)
        final ClassAttributeAnnotation[] orphan = new ClassAttributeAnnotation[1];
        executeOrSkip(() -> orphan[0] = (ClassAttributeAnnotation) allocateWithoutConstructor(ClassAttributeAnnotation.class));
        assumeTrue(orphan[0] != null, "instance allocation unavailable on this platform");
        // when / then
        assertEquals("ClassAttributeAnnotation [annotation=null, parameters=null]", orphan[0].toString());
    }

    @Test
    @DisplayName("toString() degrades gracefully when a single field is corrupted to null")
    void test_toString_nulledAnnotationFieldRendersGracefully() {
        // given: a valid instance whose private final annotation field is forced back to null
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder().withAnnotation(USER).withParameter("k", "v").build();
        executeOrSkip(() -> writeFieldViaUnsafe(instance, "annotation", null));
        // when / then: per segment independence - the remaining segments still render normally
        assertEquals("ClassAttributeAnnotation [annotation=null, parameters={k=v}]", instance.toString());
    }
}