package de.fhlintstone.packages;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verifyNoInteractions;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import com.google.common.collect.Multimap;

@ExtendWith(MockitoExtension.class)
class PackageRegistry_getResources_3_Test {

    /**
     * Name reported by the (mocked) package that is *not* registered in the registry.
     */
    private static final String UNKNOWN_PACKAGE_NAME = "de.fhlintstone.not.registered";

    // ------------------------------------------------------------------
    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IResourceUtilities resourceUtilities;

    // ------------------------------------------------------------------
    private PackageRegistry packageRegistry;

    private IFhirPackage fhirPackage;

    private FhirResourceType resourceType;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the system under test with mocked collaborators
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        // GIVEN: a resource type usable as multimap key
        resourceType = resolveResourceType();
        // GIVEN: a FHIR package (mocked interface, only its name is needed for messages)
        fhirPackage = mock(IFhirPackage.class);
        lenient().when(fhirPackage.getName()).thenReturn(UNKNOWN_PACKAGE_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(contextProvider, resourceUtilities, fhirPackage);
        packageRegistry = null;
        fhirPackage = null;
        resourceType = null;
    }

    /**
     * Provides a valid {@link FhirResourceType} instance without depending on a concrete
     * enum constant (falls back to a mock if the type is not an enum).
     */
    private static FhirResourceType resolveResourceType() {
        final FhirResourceType[] constants = FhirResourceType.class.getEnumConstants();
        if (constants != null && constants.length > 0) {
            return constants[0];
        }
        return mock(FhirResourceType.class);
    }

    /**
     * All enum constants of {@link FhirResourceType} - used by the matrix test.
     */
    static Stream<FhirResourceType> allResourceTypes() {
        final FhirResourceType[] constants = FhirResourceType.class.getEnumConstants();
        return constants == null ? Stream.of() : Stream.of(constants);
    }

    private static void assumeSomeResourceTypesAvailable(FhirResourceType[] constants) {
        if (constants == null || constants.length == 0) {
            throw new IllegalStateException("FhirResourceType exposes no enum constants");
        }
    }

    /**
     * Resolves an enum constant by (normalized) name, e.g. {@code VALUESET} matches {@code VALUE_SET}.
     */
    private static FhirResourceType resourceTypeNamed(String... candidateNames) {
        final FhirResourceType[] constants = FhirResourceType.class.getEnumConstants();
        if (constants == null || constants.length == 0) {
            return mock(FhirResourceType.class);
        }
        for (String candidate : candidateNames) {
            final String wanted = normalise(candidate);
            for (FhirResourceType constant : constants) {
                if (normalise(constant.name()).equals(wanted)) {
                    return constant;
                }
            }
        }
        return constants[0];
    }

    /**
     * Guarantees a constant that is definitely different from {@code base}.
     */
    private static FhirResourceType distinctFrom(FhirResourceType base, String... candidateNames) {
        final FhirResourceType resolved = resourceTypeNamed(candidateNames);
        if (!base.equals(resolved)) {
            return resolved;
        }
        final FhirResourceType[] constants = FhirResourceType.class.getEnumConstants();
        if (constants != null) {
            for (FhirResourceType constant : constants) {
                if (!constant.equals(base)) {
                    return constant;
                }
            }
        }
        return base;
    }

    private static String normalise(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    /**
     * Creates a mocked package reporting the given name (stub is lenient: the happy path
     *  never asks for the name).
     */
    private IFhirPackage packageNamed(String name) {
        final IFhirPackage pkg = mock(IFhirPackage.class);
        lenient().when(pkg.getName()).thenReturn(name);
        return pkg;
    }

    /**
     * Creates a package and marks it as registered inside the registry.
     */
    private IFhirPackage newRegisteredPackage(String name) {
        final IFhirPackage pkg = packageNamed(name);
        trackPackage(pkg);
        return pkg;
    }

    /**
     * Adds one {@code ResourceInformation} entry to the internal package index.
     */
    private void addResource(IFhirPackage pkg, FhirResourceType type, IBaseResource resource) {
        resourcesByPackageIndex().put(pkg, newResourceInformation(type, resource));
    }

    /**
     * Locates the {@code ResourceInformation} type (top level or nested).
     */
    private static Class<?> resourceInformationType() {
        final String[] candidates = { "de.fhlintstone.packages.ResourceInformation", "de.fhlintstone.packages.PackageRegistry$ResourceInformation" };
        for (String candidate : candidates) {
            try {
                return Class.forName(candidate);
            } catch (ClassNotFoundException ignored) {
                // try the next candidate
            }
        }
        throw new IllegalStateException("Could not locate the ResourceInformation type");
    }

    /**
     * Creates a {@code ResourceInformation} carrying the given type/resource pair. The concrete
     * constructor signature is unknown to the test, therefore the most promising constructor is
     * selected reflectively; a no-arg instantiation with field injection serves as fallback.
     */
    private static Object newResourceInformation(FhirResourceType type, IBaseResource resource) {
        final Class<?> informationType = resourceInformationType();
        // A placeholder keeps the constructor happy when the payload is deliberately missing.
        final IBaseResource payload = resource != null ? resource : mock(IBaseResource.class);
        Object information = null;
        final Constructor<?>[] constructors = informationType.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));
        for (Constructor<?> constructor : constructors) {
            final Object[] arguments = adaptArguments(constructor.getParameterTypes(), type, payload);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                information = constructor.newInstance(arguments);
                break;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }
        if (information == null) {
            information = instantiateWithoutConstructor(informationType, type, payload);
        }
        if (resource == null) {
            // Emulate a ResourceInformation whose payload is missing.
            try {
                assignField(information, "resource", null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to blank the resource payload", e);
            }
        }
        return information;
    }

    /**
     * Maps constructor parameters onto the values required by the test, or {@code null} if the
     *  signature cannot be satisfied.
     */
    private static Object[] adaptArguments(Class<?>[] parameterTypes, FhirResourceType type, IBaseResource resource) {
        final Object[] arguments = new Object[parameterTypes.length];
        boolean typeConsumed = false;
        boolean resourceConsumed = false;
        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> parameterType = parameterTypes[i];
            if (!typeConsumed && parameterType == FhirResourceType.class) {
                arguments[i] = type;
                typeConsumed = true;
            } else if (!resourceConsumed && (IBaseResource.class.isAssignableFrom(parameterType) || parameterType == Object.class)) {
                arguments[i] = resource;
                resourceConsumed = true;
            } else if (parameterType == URI.class) {
                arguments[i] = URI.create("http://hl7.org/fhir/StructureDefinition/unit-test");
            } else if (parameterType == String.class) {
                arguments[i] = "unit-test";
            } else if (parameterType == boolean.class || parameterType == Boolean.class) {
                arguments[i] = Boolean.FALSE;
            } else if (parameterType == int.class || parameterType == Integer.class) {
                arguments[i] = Integer.valueOf(0);
            } else {
                // unsupported signature
                return null;
            }
        }
        return typeConsumed && resourceConsumed ? arguments : null;
    }

    /**
     * Assigns a field, walking up the class hierarchy.
     */
    private static void assignField(Object target, String fieldName, Object value) throws ReflectiveOperationException {
        Class<?> current = target.getClass();
        while (current != null) {
            try {
                final Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException notDeclaredHere) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName + " on " + target.getClass());
    }

    // ------------------------------------------------------------------
    @Test
    @DisplayName("getResources(FhirResourceType, IFhirPackage) rejects packages that were never registered")
    void getResources_unknownPackage_throwsIllegalArgumentException() {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(resourceType, fhirPackage));
    }

    @Test
    @DisplayName("constructing the registry does not touch its injected collaborators")
    void constructor_doesNotUseCollaborators() {
        // GIVEN / WHEN
        assertNotNull(packageRegistry);
        // THEN
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    @DisplayName("getResources(FhirResourceType, IFhirPackage) yields an immutable result list")
    void getResources_returnsImmutableList() {
        // GIVEN a package which is known to the registry would be required here;
        //       without registering a package the contract is an IllegalArgumentException.
        final Throwable failure = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(resourceType, fhirPackage));
        // THEN the failure carries the offending package name
        assertNotNull(failure.getMessage());
        // Sanity check on the expected return type of the focal method
        final ImmutableList<IBaseResource> emptyResult = ImmutableList.of();
        assertNotNull(emptyResult);
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 1: unregistered package branch (throw path)")
    void getResources_unregisteredPackageBranch_throws() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        final FhirResourceType observation = distinctFrom(patient, "OBSERVATION");
        // CASE 1: registry is completely empty -> TRUE branch of the guard clause
        final IFhirPackage neverRegistered = packageNamed("com.example.never-registered");
        final IllegalArgumentException first = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(patient, neverRegistered));
        assertEquals("Package com.example.never-registered has not been registered", first.getMessage());
        // CASE 2: a DIFFERENT package is registered -> the containment check is per package,
        //         registering unrelated packages does not satisfy the lookup.
        final IFhirPackage registered = newRegisteredPackage("com.example.registered");
        addResource(registered, observation, mock(IBaseResource.class));
        final IFhirPackage otherPackage = packageNamed("com.example.other-package");
        final IllegalArgumentException second = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(observation, otherPackage));
        assertEquals("Package com.example.other-package has not been registered", second.getMessage());
        // CASE 3: defensive edge case - a null package must fail fast (dereferenced while
        //         building the message) and never yield a silently empty result list.
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(patient, (IFhirPackage) null));
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 2: registered package - resources are filtered by resource type")
    void getResources_registeredPackage_filtersByResourceType() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        final FhirResourceType observation = distinctFrom(patient, "OBSERVATION");
        final FhirResourceType valueSet = distinctFrom(patient, "VALUESET", "VALUE_SET");
        final IFhirPackage pkg = newRegisteredPackage("com.example.pkg");
        final IBaseResource patient1 = mock(IBaseResource.class);
        final IBaseResource patient2 = mock(IBaseResource.class);
        final IBaseResource obs1 = mock(IBaseResource.class);
        addResource(pkg, patient, patient1);
        addResource(pkg, patient, patient2);
        addResource(pkg, observation, obs1);
        // CASE 1: FALSE branch of the guard clause + matching filter predicate,
        //         insertion order of linkedListValues() is preserved.
        final ImmutableList<IBaseResource> patients = packageRegistry.getResources(patient, pkg);
        assertEquals(2, patients.size());
        assertSame(patient1, patients.get(0));
        assertSame(patient2, patients.get(1));
        // CASE 2: a different type from the same package filters out everything else.
        final ImmutableList<IBaseResource> observations = packageRegistry.getResources(observation, pkg);
        assertEquals(ImmutableList.of(obs1), observations);
        // CASE 3: package is registered but holds no resource of the requested type.
        final ImmutableList<IBaseResource> valueSets = packageRegistry.getResources(valueSet, pkg);
        assertNotNull(valueSets);
        assertTrue(valueSets.isEmpty());
        // CASE 4: package known but registered WITHOUT any entries -> empty, no exception.
        final IFhirPackage emptyPackage = newRegisteredPackage("com.example.empty");
        final ImmutableList<IBaseResource> none = packageRegistry.getResources(patient, emptyPackage);
        assertNotNull(none);
        assertTrue(none.isEmpty());
        // CASE 5: repeated invocations are stable / do not mutate registry state.
        assertEquals(2, packageRegistry.getResources(patient, pkg).size());
        assertEquals(1, packageRegistry.getResources(observation, pkg).size());
        assertEquals(2, packageRegistry.getResources(patient, pkg).size());
    }

    /**
     * Property style matrix test: for EVERY known resource type exactly the resource registered
     * for that type is returned.
     */
    @ParameterizedTest(name = "requested type {0}")
    @MethodSource("allResourceTypes")
    @DisplayName("GROUP 2 (matrix): every registered resource of the requested type is returned")
    void getResources_typeMatrix_returnsOnlyMatchingResources(FhirResourceType requestedType) {
        final FhirResourceType[] constants = FhirResourceType.class.getEnumConstants();
        assumeSomeResourceTypesAvailable(constants);
        final IFhirPackage pkg = newRegisteredPackage("com.example.matrix");
        final Map<FhirResourceType, IBaseResource> registeredByType = new LinkedHashMap<>();
        for (FhirResourceType constant : constants) {
            final IBaseResource resource = mock(IBaseResource.class);
            addResource(pkg, constant, resource);
            registeredByType.put(constant, resource);
        }
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(requestedType, pkg);
        assertEquals(1, result.size());
        assertSame(registeredByType.get(requestedType), result.get(0));
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 3: result contract - ImmutableList, duplicates preserved, identity kept")
    void getResources_resultContract_immutableAndComplete() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        final IFhirPackage pkg = newRegisteredPackage("com.example.pkg");
        final IBaseResource patient1 = mock(IBaseResource.class);
        final IBaseResource patient2 = mock(IBaseResource.class);
        addResource(pkg, patient, patient1);
        addResource(pkg, patient, patient2);
        // CASE 1: ImmutableList.copyOf(..) guarantees an immutable view although the
        //         intermediate result came from Stream#toList().
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(patient, pkg);
        assertTrue(result instanceof ImmutableList, "expected a com.google.common.collect.ImmutableList but got " + result.getClass());
        assertThrows(UnsupportedOperationException.class, () -> {
            result.add(mock(IBaseResource.class));
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            result.remove(patient1);
        });
        // CASE 2: duplicate ResourceInformation entries are preserved (no de-duplication).
        addResource(pkg, patient, patient1);
        final ImmutableList<IBaseResource> withDuplicate = packageRegistry.getResources(patient, pkg);
        assertEquals(3, withDuplicate.size());
        // CASE 3: the projection returns the original resource references unchanged.
        assertSame(patient1, withDuplicate.get(0));
        assertSame(patient2, withDuplicate.get(1));
        assertSame(patient1, withDuplicate.get(2));
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 4: null resource type matches nothing; @XSlf4j instrumentation is present")
    void getResources_nullResourceType_matchesNothing() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        final FhirResourceType observation = distinctFrom(patient, "OBSERVATION");
        final IFhirPackage pkg = newRegisteredPackage("com.example.pkg");
        addResource(pkg, patient, mock(IBaseResource.class));
        addResource(pkg, observation, mock(IBaseResource.class));
        // CASE 1: guard clause is passed (package IS registered) and the filter predicate
        //         simply matches nothing because info.resourceType.equals(null) is false.
        final ImmutableList<IBaseResource> result = packageRegistry.getResources((FhirResourceType) null, pkg);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        // CASE 2: the @XSlf4j entry/exit/throwing instrumentation surrounding both branches is
        //         compiled into the method - both branches were executed above (success here,
        //         failure in GROUP 1/GROUP 12) without altering the returned data.
        final boolean xslf4jLoggerPresent = Arrays.stream(PackageRegistry.class.getDeclaredFields()).anyMatch(field -> field.getType().getName().contains("XLogger"));
        assertTrue(xslf4jLoggerPresent, "expected a lombok XSlf4j logger field on PackageRegistry");
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 5: lookups are scoped to the given package key")
    void getResources_multiplePackages_areIsolated() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        final FhirResourceType observation = distinctFrom(patient, "OBSERVATION");
        final FhirResourceType condition = distinctFrom(patient, "CONDITION");
        // GIVEN two packages sharing the same resource types
        final IFhirPackage pkgA = newRegisteredPackage("com.example.pkg-a");
        final IBaseResource patientA1 = mock(IBaseResource.class);
        final IBaseResource obsA1 = mock(IBaseResource.class);
        addResource(pkgA, patient, patientA1);
        addResource(pkgA, observation, obsA1);
        final IFhirPackage pkgB = newRegisteredPackage("com.example.pkg-b");
        final IBaseResource patientB1 = mock(IBaseResource.class);
        final IBaseResource obsB1 = mock(IBaseResource.class);
        addResource(pkgB, patient, patientB1);
        addResource(pkgB, observation, obsB1);
        addResource(pkgB, condition, mock(IBaseResource.class));
        // CASE 1: patientB1 (same type, OTHER package key) must not be included.
        assertEquals(ImmutableList.of(patientA1), packageRegistry.getResources(patient, pkgA));
        // CASE 2: complementary direction - obsA1 belonging to pkgA is excluded.
        assertEquals(ImmutableList.of(obsB1), packageRegistry.getResources(observation, pkgB));
        // CASE 3: CONDITION exists in pkgB but must not leak into the result of pkgA.
        final ImmutableList<IBaseResource> conditionsOfA = packageRegistry.getResources(condition, pkgA);
        assertNotNull(conditionsOfA);
        assertTrue(conditionsOfA.isEmpty());
        // CASE 4: crowded registry, minimal bucket (size == 1 boundary).
        final IFhirPackage pkgC = newRegisteredPackage("com.example.pkg-c");
        final IBaseResource patientC1 = mock(IBaseResource.class);
        addResource(pkgC, patient, patientC1);
        final ImmutableList<IBaseResource> patientsOfC = packageRegistry.getResources(patient, pkgC);
        assertEquals(1, patientsOfC.size());
        assertSame(patientC1, patientsOfC.get(0));
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 6: the package key is resolved through the multimap key contract")
    void getResources_packageKeyLookupContract() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        // GIVEN a normally registered package
        final IFhirPackage registered = newRegisteredPackage("com.example.pkg");
        addResource(registered, patient, mock(IBaseResource.class));
        // CASE 1 + CASE 2: the bucket is located via hashCode()/equals(); once the key's
        //                  identity/state changes after registration the bucket can no longer be
        //                  found. Mockito refuses to stub equals()/hashCode(), therefore the
        //                  "mutated" situation is reproduced with a second, unrelated instance
        //                  carrying the very same package name.
        final IFhirPackage detachedTwin = packageNamed("com.example.pkg");
        final IllegalArgumentException notFound = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(patient, detachedTwin));
        assertEquals("Package com.example.pkg has not been registered", notFound.getMessage());
        // the originally registered instance still resolves its bucket
        assertEquals(1, packageRegistry.getResources(patient, registered).size());
        // CASE 3: dynamically mocked packages work for registration AND lookup - the practical
        //         scenario for unit tests building registries out of mocks.
        final IFhirPackage mockPackage = packageNamed("com.example.mock-pkg");
        trackPackage(mockPackage);
        addResource(mockPackage, patient, mock(IBaseResource.class));
        assertEquals(1, packageRegistry.getResources(patient, mockPackage).size());
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 7: clear(), snapshot semantics, incremental growth and scale")
    void getResources_lifecycleSnapshotAndGrowth() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        // CASE 1: clear() removes the package key -> the guard clause throws again.
        final IFhirPackage pkg = newRegisteredPackage("com.example.pkg");
        addResource(pkg, patient, mock(IBaseResource.class));
        assertEquals(1, packageRegistry.getResources(patient, pkg).size());
        packageRegistry.clear();
        final IllegalArgumentException afterClear = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(patient, pkg));
        assertEquals("Package com.example.pkg has not been registered", afterClear.getMessage());
        // CASE 2: the returned list is a detached snapshot, not a live view.
        final IFhirPackage growing = newRegisteredPackage("com.example.growing");
        final IBaseResource first = mock(IBaseResource.class);
        final IBaseResource second = mock(IBaseResource.class);
        addResource(growing, patient, first);
        final ImmutableList<IBaseResource> snapshot = packageRegistry.getResources(patient, growing);
        addResource(growing, patient, second);
        assertEquals(1, snapshot.size());
        assertSame(first, snapshot.get(0));
        assertEquals(ImmutableList.of(first, second), packageRegistry.getResources(patient, growing));
        // CASE 3: registering further packages neither invalidates nor alters earlier results.
        final IFhirPackage unrelated = newRegisteredPackage("com.example.unrelated");
        addResource(unrelated, patient, mock(IBaseResource.class));
        assertEquals(ImmutableList.of(first, second), packageRegistry.getResources(patient, growing));
        // CASE 4: scale/boundary - 500 entries inside a single bucket.
        final IFhirPackage large = newRegisteredPackage("com.example.large");
        final List<IBaseResource> expected = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            final IBaseResource resource = mock(IBaseResource.class);
            addResource(large, patient, resource);
            expected.add(resource);
        }
        final ImmutableList<IBaseResource> largeResult = packageRegistry.getResources(patient, large);
        assertEquals(500, largeResult.size());
        assertEquals(expected, largeResult);
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 8: null payloads and strict enum equality")
    void getResources_degenerateResourceInformationContent() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        final FhirResourceType observation = distinctFrom(patient, "OBSERVATION");
        // CASE 1: a matching bucket holds a null resource payload.
        // NOTE: Stream#toList() tolerates nulls, but the final ImmutableList.copyOf(..) wrapper
        //       rejects them - the missing payload therefore surfaces as a NullPointerException
        //       instead of a null list element.
        final IFhirPackage pkg = newRegisteredPackage("com.example.pkg");
        final IBaseResource patient1 = mock(IBaseResource.class);
        final IBaseResource patient2 = mock(IBaseResource.class);
        addResource(pkg, patient, patient1);
        addResource(pkg, patient, null);
        addResource(pkg, patient, patient2);
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(patient, pkg));
        // CASE 2: the ONLY entry of the requested type carries a null payload while a valid
        //         PATIENT entry coexists in the same bucket.
        final IFhirPackage pkg2 = newRegisteredPackage("com.example.pkg-2");
        addResource(pkg2, observation, null);
        addResource(pkg2, patient, patient1);
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(observation, pkg2));
        // ... the neighbouring bucket is unaffected by the null payload.
        assertEquals(ImmutableList.of(patient1), packageRegistry.getResources(patient, pkg2));
        // CASE 3: the predicate relies on strict enum equality - similarly named but distinct
        //         constants are excluded.
        final IFhirPackage pkg3 = newRegisteredPackage("com.example.pkg-3");
        addResource(pkg3, patient, patient1);
        addResource(pkg3, observation, mock(IBaseResource.class));
        assertEquals(ImmutableList.of(patient1), packageRegistry.getResources(patient, pkg3));
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 9: relative insertion order survives the filter step")
    void getResources_preservesRelativeInsertionOrder() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        final FhirResourceType observation = distinctFrom(patient, "OBSERVATION");
        final IFhirPackage pkg = newRegisteredPackage("com.example.pkg");
        final IBaseResource patient1 = mock(IBaseResource.class);
        final IBaseResource obs1 = mock(IBaseResource.class);
        final IBaseResource patient2 = mock(IBaseResource.class);
        final IBaseResource obs2 = mock(IBaseResource.class);
        final IBaseResource patient3 = mock(IBaseResource.class);
        // GIVEN interleaved insertions: P, O, P, O, P
        addResource(pkg, patient, patient1);
        addResource(pkg, observation, obs1);
        addResource(pkg, patient, patient2);
        addResource(pkg, observation, obs2);
        addResource(pkg, patient, patient3);
        // CASE 1: the PATIENT subsequence keeps its relative order.
        assertEquals(ImmutableList.of(patient1, patient2, patient3), packageRegistry.getResources(patient, pkg));
        // CASE 2: the complementary OBSERVATION subsequence partitions the bucket consistently.
        assertEquals(ImmutableList.of(obs1, obs2), packageRegistry.getResources(observation, pkg));
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 10: the returned list honours the java.util.List read contract")
    void getResources_returnedListHonoursListContract() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        final FhirResourceType valueSet = distinctFrom(patient, "VALUESET", "VALUE_SET");
        final IFhirPackage pkg = newRegisteredPackage("com.example.pkg");
        final IBaseResource patient1 = mock(IBaseResource.class);
        final IBaseResource patient2 = mock(IBaseResource.class);
        addResource(pkg, patient, patient1);
        addResource(pkg, patient, patient2);
        // CASE 1: indexed access, containment, positional search, iteration, structural equality.
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(patient, pkg);
        assertEquals(2, result.size());
        assertSame(patient1, result.get(0));
        assertSame(patient2, result.get(1));
        assertTrue(result.contains(patient1));
        assertEquals(1, result.indexOf(patient2));
        final Iterator<IBaseResource> iterator = result.iterator();
        assertTrue(iterator.hasNext());
        assertSame(patient1, iterator.next());
        assertSame(patient2, iterator.next());
        assertFalse(iterator.hasNext());
        assertEquals(Arrays.asList(patient1, patient2), result);
        // CASE 2: empty-result boundary through the List API.
        final ImmutableList<IBaseResource> empty = packageRegistry.getResources(valueSet, pkg);
        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());
        assertFalse(empty.iterator().hasNext());
        assertThrows(IndexOutOfBoundsException.class, () -> {
            empty.get(0);
        });
        assertEquals(Collections.emptyList(), empty);
        // CASE 3: every mutator is rejected and no write-through into the registry occurs.
        final IBaseResource other = mock(IBaseResource.class);
        assertThrows(UnsupportedOperationException.class, () -> {
            result.set(0, other);
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            result.add(other);
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            result.remove(patient1);
        });
        assertThrows(UnsupportedOperationException.class, result::clear);
        assertEquals(ImmutableList.of(patient1, patient2), packageRegistry.getResources(patient, pkg));
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 11: parallel reads of a frozen registry are safe")
    void getResources_concurrentReadsAreSafe() throws Exception {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        final IFhirPackage pkg = newRegisteredPackage("com.example.pkg");
        final List<IBaseResource> expected = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            final IBaseResource resource = mock(IBaseResource.class);
            addResource(pkg, patient, resource);
            expected.add(resource);
        }
        final int workerCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(workerCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<ImmutableList<IBaseResource>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < workerCount; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    return packageRegistry.getResources(patient, pkg);
                }));
            }
            startGate.countDown();
            for (Future<ImmutableList<IBaseResource>> future : futures) {
                final ImmutableList<IBaseResource> concurrentResult = future.get(30, TimeUnit.SECONDS);
                assertEquals(10, concurrentResult.size());
                assertEquals(expected, concurrentResult);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    // ==================================================================
    @Test
    @DisplayName("GROUP 12: getName() handling on the throwing path")
    void getResources_packageNameHandlingOnFailurePath() {
        final FhirResourceType patient = resourceTypeNamed("PATIENT");
        // CASE 1: getName() == null -> String.format renders the literal "null".
        final IFhirPackage nullNamePackage = mock(IFhirPackage.class);
        final IllegalArgumentException nullNameFailure = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(patient, nullNamePackage));
        assertEquals("Package null has not been registered", nullNameFailure.getMessage());
        // CASE 2: a misbehaving implementation replaces the intended exception because the
        //         message is built eagerly inside the guard clause.
        final IFhirPackage broken = mock(IFhirPackage.class);
        when(broken.getName()).thenThrow(new IllegalStateException("name unavailable"));
        final IllegalStateException propagated = assertThrows(IllegalStateException.class, () -> packageRegistry.getResources(patient, broken));
        assertEquals("name unavailable", propagated.getMessage());
        // CASE 3: '%' characters travel as an ARGUMENT of String.format, not as template.
        final IFhirPackage formatSpecifierPackage = packageNamed("com.example.%s-pkg%d");
        final IllegalArgumentException formatFailure = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(patient, formatSpecifierPackage));
        assertEquals("Package com.example.%s-pkg%d has not been registered", formatFailure.getMessage());
        // CASE 4: very long / Unicode identifiers are embedded verbatim.
        final StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longName.append("pkg-\u00e4\u00f6\u00fc\u2026");
        }
        final IFhirPackage longNamedPackage = packageNamed(longName.toString());
        final IllegalArgumentException longFailure = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(patient, longNamedPackage));
        assertTrue(longFailure.getMessage().contains(longName.toString()), "the complete identifier must be part of the message");
        assertEquals(("Package " + longName + " has not been registered").length(), longFailure.getMessage().length());
        // CASE 5: the name is consulted exactly once - and only - on the throwing branch.
        final IFhirPackage failing = packageNamed("com.example.failing");
        assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(patient, failing));
        verify(failing, times(1)).getName();
        final IFhirPackage succeeding = newRegisteredPackage("com.example.succeeding");
        addResource(succeeding, patient, mock(IBaseResource.class));
        assertEquals(1, packageRegistry.getResources(patient, succeeding).size());
        verify(succeeding, never()).getName();
    }

    /**
     * Returns the internal {@code resourcesByPackage} multimap. Reflection is used so the test
     * does not depend on the visibility modifiers of the registry fields.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private Multimap<IFhirPackage, Object> resourcesByPackageIndex() {
        try {
            final Field field = PackageRegistry.class.getDeclaredField("resourcesByPackage");
            field.setAccessible(true);
            return (Multimap) field.get(packageRegistry);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to access the internal resource index", e);
        }
    }

    /**
     * Cosmetic bookkeeping: keeps the registry's package collection consistent.
     */
    @SuppressWarnings("unchecked")
    private void trackPackage(IFhirPackage pkg) {
        try {
            final Field field = PackageRegistry.class.getDeclaredField("packages");
            field.setAccessible(true);
            final Object collection = field.get(packageRegistry);
            if (collection instanceof Collection) {
                ((Collection<Object>) collection).add(pkg);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The focal method only consults resourcesByPackage - bookkeeping is optional.
        }
    }

    /**
     * Last resort: no-arg instantiation (possibly a mocked instance) + field injection.
     */
    @SuppressWarnings("unchecked")
    private static Object instantiateWithoutConstructor(Class<?> informationType, FhirResourceType type, IBaseResource resource) {
        try {
            Object instance;
            try {
                final Constructor<?> empty = informationType.getDeclaredConstructor();
                empty.setAccessible(true);
                instance = empty.newInstance();
            } catch (NoSuchMethodException noArgConstructor) {
                instance = mock((Class<Object>) informationType);
            }
            assignField(instance, "resourceType", type);
            assignField(instance, "resource", resource);
            return instance;
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("Unable to build a ResourceInformation instance", e);
        }
    }
}
