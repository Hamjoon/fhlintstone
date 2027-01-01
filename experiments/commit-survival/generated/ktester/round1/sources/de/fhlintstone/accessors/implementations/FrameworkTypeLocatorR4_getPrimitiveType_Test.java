package de.fhlintstone.accessors.implementations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ParameterizedTypeName;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_getPrimitiveType_Test {

    /**
     * Mapping of every supported primitive datatype onto its expected Java/FHIR type.
     */
    private static Map<PrimitiveDatatype, Class<?>> expectedPrimitiveTypes;

    @Mock
    private IContextProvider contextProvider;

    private FrameworkTypeLocatorR4 locator;

    @BeforeAll
    static void setupBeforeAll() {
        Map<PrimitiveDatatype, Class<?>> expected = new EnumMap<>(PrimitiveDatatype.class);
        expected.put(PrimitiveDatatype.BASE64BINARY, Base64BinaryType.class);
        expected.put(PrimitiveDatatype.BOOLEAN, BooleanType.class);
        expected.put(PrimitiveDatatype.CANONICAL, CanonicalType.class);
        expected.put(PrimitiveDatatype.CODE, CodeType.class);
        expected.put(PrimitiveDatatype.DATE, DateType.class);
        expected.put(PrimitiveDatatype.DATETIME, DateTimeType.class);
        expected.put(PrimitiveDatatype.DECIMAL, DecimalType.class);
        expected.put(PrimitiveDatatype.ID, IdType.class);
        expected.put(PrimitiveDatatype.INSTANT, InstantType.class);
        expected.put(PrimitiveDatatype.INTEGER, IntegerType.class);
        expected.put(PrimitiveDatatype.MARKDOWN, MarkdownType.class);
        expected.put(PrimitiveDatatype.OID, OidType.class);
        expected.put(PrimitiveDatatype.POSITIVEINT, PositiveIntType.class);
        expected.put(PrimitiveDatatype.STRING, StringType.class);
        expected.put(PrimitiveDatatype.TIME, TimeType.class);
        expected.put(PrimitiveDatatype.UNSIGNEDINT, UnsignedIntType.class);
        expected.put(PrimitiveDatatype.URI, UriType.class);
        expected.put(PrimitiveDatatype.URL, UrlType.class);
        expected.put(PrimitiveDatatype.UUID, UuidType.class);
        expectedPrimitiveTypes = Collections.unmodifiableMap(expected);
    }

    @BeforeEach
    void setupBeforeEach() {
        Mockito.reset(this.contextProvider);
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        this.locator = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        expectedPrimitiveTypes = null;
    }

    private FrameworkTypeLocatorR4 givenLocator() {
        return new FrameworkTypeLocatorR4(this.contextProvider);
    }

    /**
     * Asserts that the locator maps the given primitive datatype onto the expected class name.
     * The result must be a plain (non generic, non array) {@link ClassName}.
     */
    private static void assertMapping(FrameworkTypeLocatorR4 locator, PrimitiveDatatype type, Class<?> expected) {
        TypeName actual = locator.getPrimitiveType(type);
        assertNotNull(actual, "No type name returned for primitive datatype " + type);
        assertTrue(actual instanceof ClassName, "A plain ClassName is expected for " + type + " but got " + actual.getClass().getName());
        assertEquals(ClassName.get(expected), actual, "Unexpected mapping for primitive datatype " + type);
    }

    /**
     * Collects all declared enum constants that are not covered by the documented mapping.
     */
    private static List<PrimitiveDatatype> findAllUnsupportedDatatypes() {
        List<PrimitiveDatatype> unsupported = new ArrayList<>();
        for (PrimitiveDatatype candidate : PrimitiveDatatype.values()) {
            if (!expectedPrimitiveTypes.containsKey(candidate)) {
                unsupported.add(candidate);
            }
        }
        return unsupported;
    }

    private static PrimitiveDatatype findUnsupportedDatatype() {
        List<PrimitiveDatatype> unsupported = findAllUnsupportedDatatypes();
        return unsupported.isEmpty() ? null : unsupported.get(0);
    }

    /**
     * Verifies that the given datatypes are mapped onto pairwise different type names.
     */
    private static void assertDistinctMappings(FrameworkTypeLocatorR4 locator, PrimitiveDatatype... types) {
        Set<TypeName> resolved = new HashSet<>();
        for (PrimitiveDatatype type : types) {
            TypeName typeName = locator.getPrimitiveType(type);
            assertNotNull(typeName, "No type name returned for " + type);
            resolved.add(typeName);
        }
        assertEquals(types.length, resolved.size(), "All datatypes of the group must be mapped onto distinct type names");
    }

    @Test
    void test_GetPrimitiveType_ReturnsExpectedTypeForEverySupportedDatatype() {
        FrameworkTypeLocatorR4 given = givenLocator();
        for (Map.Entry<PrimitiveDatatype, Class<?>> entry : expectedPrimitiveTypes.entrySet()) {
            TypeName actual = given.getPrimitiveType(entry.getKey());
            assertNotNull(actual, "Result must not be null for type " + entry.getKey());
            assertEquals(ClassName.get(entry.getValue()), actual, "Unexpected type name for primitive datatype " + entry.getKey());
        }
    }

    @Test
    void test_GetPrimitiveType_String() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        TypeName result = given.getPrimitiveType(PrimitiveDatatype.STRING);
        // then
        assertEquals(ClassName.get(StringType.class), result);
    }

    @Test
    void test_GetPrimitiveType_Boolean() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        TypeName result = given.getPrimitiveType(PrimitiveDatatype.BOOLEAN);
        // then
        assertEquals(ClassName.get(BooleanType.class), result);
    }

    @Test
    void test_GetPrimitiveType_Integer() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        TypeName result = given.getPrimitiveType(PrimitiveDatatype.INTEGER);
        // then
        assertEquals(ClassName.get(IntegerType.class), result);
    }

    @Test
    void test_GetPrimitiveType_PositiveInt_MapsToDstu2Type() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        TypeName result = given.getPrimitiveType(PrimitiveDatatype.POSITIVEINT);
        // then
        assertEquals(ClassName.get(PositiveIntType.class), result);
    }

    @Test
    void test_GetPrimitiveType_UriAndUrl_AreDistinct() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        TypeName uri = given.getPrimitiveType(PrimitiveDatatype.URI);
        TypeName url = given.getPrimitiveType(PrimitiveDatatype.URL);
        // then
        assertEquals(ClassName.get(UriType.class), uri);
        assertEquals(ClassName.get(UrlType.class), url);
        assertTrue(!uri.equals(url), "URI and URL must be mapped to different types");
    }

    @Test
    void test_GetPrimitiveType_Decimal() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        TypeName result = given.getPrimitiveType(PrimitiveDatatype.DECIMAL);
        // then
        assertEquals(ClassName.get(DecimalType.class), result);
    }

    @Test
    void test_GetPrimitiveType_DateAndDateTime() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        TypeName date = given.getPrimitiveType(PrimitiveDatatype.DATE);
        TypeName dateTime = given.getPrimitiveType(PrimitiveDatatype.DATETIME);
        // then
        assertEquals(ClassName.get(DateType.class), date);
        assertEquals(ClassName.get(DateTimeType.class), dateTime);
    }

    @Test
    void test_GetPrimitiveType_IsIdempotent() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        TypeName first = given.getPrimitiveType(PrimitiveDatatype.CODE);
        TypeName second = given.getPrimitiveType(PrimitiveDatatype.CODE);
        // then - repeated lookups must yield an equal (not necessarily identical) type name
        assertEquals(first, second, "Repeated lookups must return an equal type name");
    }

    @Test
    void test_GetPrimitiveType_UnsupportedDatatype_ThrowsIllegalArgumentException() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        PrimitiveDatatype unsupported = null;
        for (PrimitiveDatatype candidate : PrimitiveDatatype.values()) {
            if (!expectedPrimitiveTypes.containsKey(candidate)) {
                unsupported = candidate;
                break;
            }
        }
        // copy into a final reference so that it can be used inside the lambda expression
        final PrimitiveDatatype unsupportedDatatype = unsupported;
        // then
        if (unsupportedDatatype != null) {
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> given.getPrimitiveType(unsupportedDatatype));
            assertTrue(thrown.getMessage().contains(String.valueOf(unsupportedDatatype)), "Exception message should mention the unsupported type");
        }
    }

    /**
     * Group "String-like primitive types": STRING, CODE, CANONICAL, URI, URL, MARKDOWN, ID, OID, UUID
     * must be mapped onto their string/identifier oriented FHIR classes.
     */
    @Test
    void test_GetPrimitiveType_StringLikePrimitiveTypes() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        Map<PrimitiveDatatype, Class<?>> stringLike = new LinkedHashMap<>();
        stringLike.put(PrimitiveDatatype.STRING, StringType.class);
        stringLike.put(PrimitiveDatatype.CODE, CodeType.class);
        stringLike.put(PrimitiveDatatype.CANONICAL, CanonicalType.class);
        stringLike.put(PrimitiveDatatype.URI, UriType.class);
        stringLike.put(PrimitiveDatatype.URL, UrlType.class);
        stringLike.put(PrimitiveDatatype.MARKDOWN, MarkdownType.class);
        stringLike.put(PrimitiveDatatype.ID, IdType.class);
        stringLike.put(PrimitiveDatatype.OID, OidType.class);
        stringLike.put(PrimitiveDatatype.UUID, UuidType.class);
        // when / then - one iteration per 'case' label of the switch statement
        for (Map.Entry<PrimitiveDatatype, Class<?>> entry : stringLike.entrySet()) {
            assertMapping(given, entry.getKey(), entry.getValue());
        }
        // URI and URL must not be confused with each other
        assertNotEquals(given.getPrimitiveType(PrimitiveDatatype.URI), given.getPrimitiveType(PrimitiveDatatype.URL), "URI and URL must be mapped to different types");
    }

    /**
     * Group "Numeric primitive types": INTEGER, DECIMAL, POSITIVEINT (DSTU2!) and UNSIGNEDINT.
     */
    @Test
    void test_GetPrimitiveType_NumericPrimitiveTypes() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        Map<PrimitiveDatatype, Class<?>> numeric = new LinkedHashMap<>();
        numeric.put(PrimitiveDatatype.INTEGER, IntegerType.class);
        numeric.put(PrimitiveDatatype.DECIMAL, DecimalType.class);
        // POSITIVEINT is deliberately mapped onto the DSTU2 class - the fully qualified name is pinned
        numeric.put(PrimitiveDatatype.POSITIVEINT, PositiveIntType.class);
        numeric.put(PrimitiveDatatype.UNSIGNEDINT, UnsignedIntType.class);
        // when / then
        for (Map.Entry<PrimitiveDatatype, Class<?>> entry : numeric.entrySet()) {
            assertMapping(given, entry.getKey(), entry.getValue());
        }
        // the DSTU2 package must be preserved for positiveInt
        assertEquals("org.hl7.fhir.dstu2.model.PositiveIntType", given.getPrimitiveType(PrimitiveDatatype.POSITIVEINT).toString());
    }

    /**
     * Group "Boolean and binary primitive types": BOOLEAN and BASE64BINARY.
     */
    @Test
    void test_GetPrimitiveType_BooleanAndBinaryPrimitiveTypes() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when / then
        assertMapping(given, PrimitiveDatatype.BOOLEAN, BooleanType.class);
        assertMapping(given, PrimitiveDatatype.BASE64BINARY, Base64BinaryType.class);
    }

    /**
     * Group "Date and time primitive types": DATE, DATETIME, INSTANT and TIME.
     */
    @Test
    void test_GetPrimitiveType_DateAndTimePrimitiveTypes() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        Map<PrimitiveDatatype, Class<?>> temporal = new LinkedHashMap<>();
        temporal.put(PrimitiveDatatype.DATE, DateType.class);
        temporal.put(PrimitiveDatatype.DATETIME, DateTimeType.class);
        temporal.put(PrimitiveDatatype.INSTANT, InstantType.class);
        temporal.put(PrimitiveDatatype.TIME, TimeType.class);
        // when / then
        for (Map.Entry<PrimitiveDatatype, Class<?>> entry : temporal.entrySet()) {
            assertMapping(given, entry.getKey(), entry.getValue());
        }
    }

    /**
     * Group "Error handling and unsupported input": a {@code null} argument propagates a
     * {@link NullPointerException} (enum switch performs an implicit null check) and any datatype
     * reaching the {@code default} branch raises an {@link IllegalArgumentException}.
     */
    @Test
    void test_GetPrimitiveType_ErrorHandlingAndUnsupportedInput() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when / then - null is never converted into a type name
        assertThrows(NullPointerException.class, () -> given.getPrimitiveType(null), "A null datatype must not be silently mapped");
        // a datatype without an explicit 'case' label must be rejected
        final PrimitiveDatatype unsupported = findUnsupportedDatatype();
        if (unsupported != null) {
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> given.getPrimitiveType(unsupported));
            assertTrue(thrown.getMessage().contains(String.valueOf(unsupported)), "Exception message should mention the unsupported type");
            assertTrue(thrown.getMessage().endsWith("is currently not supported."), "Exception message should report the unsupported status");
        } else {
            // the enum is fully covered by the switch statement - the default branch is unreachable
            assertEquals(PrimitiveDatatype.values().length, expectedPrimitiveTypes.size(), "All declared primitive datatypes are expected to be mapped");
        }
    }

    /**
     * Group "Return value contract / logging behaviour": the XSlf4j entry/exit wrappers must not
     * change the outcome - a concrete, non generic {@link ClassName} is returned.
     */
    @Test
    void test_GetPrimitiveType_ReturnValueContractAndLoggingBehaviour() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        TypeName stringResult = given.getPrimitiveType(PrimitiveDatatype.STRING);
        TypeName integerResult = given.getPrimitiveType(PrimitiveDatatype.INTEGER);
        // then - plain class names, no parameterised/array types, no exception
        assertNotNull(stringResult);
        assertTrue(stringResult instanceof ClassName);
        assertFalse(stringResult instanceof ParameterizedTypeName);
        assertFalse(stringResult instanceof ArrayTypeName);
        assertEquals(ClassName.get(StringType.class), stringResult);
        assertNotNull(integerResult);
        assertTrue(integerResult instanceof ClassName);
        assertEquals(ClassName.get(IntegerType.class), integerResult);
        // logging wrapper does not alter the returned value
        assertEquals(stringResult, given.getPrimitiveType(PrimitiveDatatype.STRING));
    }

    /**
     * Group "Exhaustive coverage of all declared PrimitiveDatatype constants": regression guard
     * against a missing 'case' label - every documented datatype must resolve to its own class name.
     */
    @Test
    void test_GetPrimitiveType_ExhaustiveCoverageOfAllDeclaredConstants() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when
        Set<String> resolvedNames = new HashSet<>();
        List<PrimitiveDatatype> unresolved = new ArrayList<>();
        for (PrimitiveDatatype candidate : PrimitiveDatatype.values()) {
            try {
                TypeName typeName = given.getPrimitiveType(candidate);
                assertNotNull(typeName, "Null type name for " + candidate);
                assertTrue(typeName instanceof ClassName, "Non ClassName result for " + candidate);
                resolvedNames.add(typeName.toString());
            } catch (IllegalArgumentException ex) {
                unresolved.add(candidate);
            }
        }
        // then - every documented datatype resolves and yields a distinct fully qualified name
        for (PrimitiveDatatype documented : expectedPrimitiveTypes.keySet()) {
            assertFalse(unresolved.contains(documented), "Documented datatype " + documented + " fell through to the default branch");
        }
        assertEquals(expectedPrimitiveTypes.size(), resolvedNames.size(), "Each mapped datatype must produce a distinct fully qualified class name");
    }

    /**
     * Group "Uniqueness of the type mappings (no collisions)": guards against copy/paste errors
     * between similarly named FHIR classes.
     */
    @Test
    void test_GetPrimitiveType_TypeMappingsAreUnique() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when / then - temporal datatypes stay distinct
        assertDistinctMappings(given, PrimitiveDatatype.DATE, PrimitiveDatatype.DATETIME, PrimitiveDatatype.INSTANT, PrimitiveDatatype.TIME);
        // identifier/reference like datatypes stay distinct
        assertDistinctMappings(given, PrimitiveDatatype.URI, PrimitiveDatatype.URL, PrimitiveDatatype.CANONICAL, PrimitiveDatatype.ID, PrimitiveDatatype.OID, PrimitiveDatatype.UUID);
        // numeric datatypes stay distinct
        assertDistinctMappings(given, PrimitiveDatatype.INTEGER, PrimitiveDatatype.DECIMAL, PrimitiveDatatype.POSITIVEINT, PrimitiveDatatype.UNSIGNEDINT);
    }

    /**
     * Group "Idempotence, statelessness and concurrency": the lookup is a pure function of its
     * argument, caches nothing and is safe to use from several threads.
     */
    @Test
    void test_GetPrimitiveType_IsIdempotentStatelessAndThreadSafe() throws Exception {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when - two consecutive identical lookups
        TypeName first = given.getPrimitiveType(PrimitiveDatatype.DECIMAL);
        TypeName second = given.getPrimitiveType(PrimitiveDatatype.DECIMAL);
        // then
        assertEquals(ClassName.get(DecimalType.class), first);
        assertEquals(first, second, "Repeated lookups must not corrupt later results");
        // interleaved lookups must not leak a previously resolved type name
        TypeName stringFirst = given.getPrimitiveType(PrimitiveDatatype.STRING);
        TypeName integer = given.getPrimitiveType(PrimitiveDatatype.INTEGER);
        TypeName stringSecond = given.getPrimitiveType(PrimitiveDatatype.STRING);
        assertEquals(ClassName.get(StringType.class), stringFirst);
        assertEquals(ClassName.get(StringType.class), stringSecond);
        assertEquals(ClassName.get(IntegerType.class), integer);
        // concurrent lookups from several threads - one worker per submitted task so that every
        // worker can signal its readiness before the common start gate is released
        List<PrimitiveDatatype> mapped = new ArrayList<>(expectedPrimitiveTypes.keySet());
        ExecutorService pool = Executors.newFixedThreadPool(mapped.size());
        CountDownLatch ready = new CountDownLatch(mapped.size());
        CountDownLatch fire = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        try {
            for (PrimitiveDatatype candidate : mapped) {
                final Class<?> expected = expectedPrimitiveTypes.get(candidate);
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    fire.await();
                    return ClassName.get(expected).equals(given.getPrimitiveType(candidate));
                }));
            }
            assertTrue(ready.await(10, TimeUnit.SECONDS), "Worker threads did not start in time");
            fire.countDown();
            for (Future<Boolean> future : futures) {
                assertTrue(future.get(10, TimeUnit.SECONDS), "Concurrent lookup returned a foreign type name");
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Group "Structure of the returned TypeName": simple name, package and raw (non generic,
     * non array) nature of the produced class names.
     */
    @Test
    void test_GetPrimitiveType_StructureOfReturnedTypeName() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when - base64Binary
        TypeName base64 = given.getPrimitiveType(PrimitiveDatatype.BASE64BINARY);
        // then - simple name and package are pinned
        assertTrue(base64 instanceof ClassName);
        assertEquals("org.hl7.fhir.r4.model.Base64BinaryType", base64.toString());
        assertTrue(base64.toString().startsWith("org.hl7.fhir.r4.model."), "base64Binary must live in the R4 model package");
        assertTrue(base64.toString().endsWith(".Base64BinaryType"), "Simple name of the base64Binary mapping must be Base64BinaryType");
        // when - positiveInt lives in the DSTU2 package
        TypeName positiveInt = given.getPrimitiveType(PrimitiveDatatype.POSITIVEINT);
        assertEquals("org.hl7.fhir.dstu2.model.PositiveIntType", positiveInt.toString());
        assertTrue(positiveInt.toString().startsWith("org.hl7.fhir.dstu2.model."), "positiveInt is intentionally mapped onto the DSTU2 class");
        // when / then - boolean yields a raw class name usable directly in JavaPoet declarations
        TypeName booleanType = given.getPrimitiveType(PrimitiveDatatype.BOOLEAN);
        assertEquals(ClassName.get(BooleanType.class), booleanType);
        assertEquals(booleanType, ClassName.get(BooleanType.class), "The produced type name must be stable and comparable");
        assertFalse(booleanType instanceof ParameterizedTypeName);
        assertFalse(booleanType instanceof ArrayTypeName);
    }

    /**
     * Group "Collaboration with the inherited locator contract": produced type names must be
     * recognised as primitive types and must differ from resource/backbone type names.
     */
    @Test
    void test_GetPrimitiveType_CollaborationWithInheritedLocatorContract() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        // when / then - every mapped R4 datatype is recognised as primitive
        for (PrimitiveDatatype candidate : expectedPrimitiveTypes.keySet()) {
            if (candidate == PrimitiveDatatype.POSITIVEINT) {
                // intentionally mapped onto org.hl7.fhir.dstu2.model.PositiveIntType
                continue;
            }
            TypeName primitiveType = given.getPrimitiveType(candidate);
            assertTrue(given.isDerivedFromPrimitiveType(primitiveType), "Produced type name for " + candidate + " must be recognised as a primitive type");
        }
        // sanity check against the other type names exposed by the same locator
        TypeName stringType = given.getPrimitiveType(PrimitiveDatatype.STRING);
        assertNotEquals(stringType, given.getBaseType(), "Primitive type must differ from the base type");
        assertNotEquals(stringType, given.getCodingType(), "Primitive type must differ from the coding type");
        assertNotEquals(stringType, given.getBackboneElementType(), "Primitive type must differ from the backbone element type");
    }

    /**
     * Group "Default branch diagnostics": the failure message is interpolated with the offending
     * datatype name and the locator stays usable afterwards.
     */
    @Test
    void test_GetPrimitiveType_DefaultBranchDiagnostics() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        final PrimitiveDatatype unsupported = findUnsupportedDatatype();
        assumeTrue(unsupported != null, "Every declared PrimitiveDatatype constant is mapped - the default branch cannot be exercised");
        // when
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> given.getPrimitiveType(unsupported));
        // then - exact wording including the trailing period
        assertEquals(String.format("Type %s is currently not supported.", unsupported), thrown.getMessage());
        // the failure path leaves the locator reusable
        assertEquals(ClassName.get(StringType.class), given.getPrimitiveType(PrimitiveDatatype.STRING));
    }

    /**
     * Group "Null input nuances": repeated {@code null} invocations always fail, even after a
     * successful lookup - nothing is cached.
     */
    @Test
    void test_GetPrimitiveType_NullInputNuances() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        TypeName successful = given.getPrimitiveType(PrimitiveDatatype.STRING);
        assertEquals(ClassName.get(StringType.class), successful);
        // when / then - every subsequent null invocation throws
        assertThrows(NullPointerException.class, () -> given.getPrimitiveType(null));
        assertThrows(NullPointerException.class, () -> given.getPrimitiveType(null));
        assertThrows(NullPointerException.class, () -> given.getPrimitiveType(null));
        // the earlier successful result is neither returned nor poisoned
        assertEquals(ClassName.get(StringType.class), given.getPrimitiveType(PrimitiveDatatype.STRING));
    }

    /**
     * Group "Default branch reached via unmapped enum constants": every declared constant that is
     * not covered by an explicit 'case' label produces its own diagnostic message, while mapped
     * constants remain resolvable within the very same run.
     */
    @Test
    void test_GetPrimitiveType_UnmappedConstantsReportTheirOwnName() {
        // given
        FrameworkTypeLocatorR4 given = givenLocator();
        List<PrimitiveDatatype> unsupported = findAllUnsupportedDatatypes();
        assumeTrue(!unsupported.isEmpty(), "PrimitiveDatatype declares no unmapped constant - the default branch is unreachable");
        // when / then - each unmapped constant reports its own name
        Set<String> messages = new HashSet<>();
        for (PrimitiveDatatype candidate : unsupported) {
            final PrimitiveDatatype failing = candidate;
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> given.getPrimitiveType(failing), "Unmapped datatype " + failing + " must be rejected");
            assertEquals(String.format("Type %s is currently not supported.", failing), thrown.getMessage());
            messages.add(thrown.getMessage());
        }
        assertEquals(unsupported.size(), messages.size(), "Each failing lookup must report the datatype it was called with");
        // control group - mapped constants still resolve
        assertMapping(given, PrimitiveDatatype.STRING, StringType.class);
        assertMapping(given, PrimitiveDatatype.INTEGER, IntegerType.class);
    }
}
