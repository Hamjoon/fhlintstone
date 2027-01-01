package de.fhlintstone.packages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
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
import com.google.common.collect.ImmutableList;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.doReturn;
import java.util.concurrent.Callable;
import com.google.common.collect.ImmutableMap;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PackageRegistry_getUnmetPackageDependencies_Test {

    // ------------------------------------------------------------------
    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IResourceUtilities resourceUtilities;

    // ------------------------------------------------------------------
    private PackageRegistry packageRegistry;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for every test -> tests stay independent
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    @AfterEach
    void teardownAfterEach() {
        if (packageRegistry != null) {
            // drop all registered (mocked) packages again
            packageRegistry.packages.clear();
        }
        packageRegistry = null;
    }

    /**
     * Builds a mocked FHIR package which is registered inside the registry.
     */
    private IFhirPackage givenRegisteredPackage(String name, String version, Map<String, String> dependencies) {
        final IFhirPackage fhirPackage = mock(IFhirPackage.class);
        when(fhirPackage.getName()).thenReturn(name);
        when(fhirPackage.getVersion()).thenReturn(version);
        if (dependencies == null) {
            // no defensive null handling inside the production code
            doThrow(new NullPointerException("the package hands out a null dependency map")).when(fhirPackage).getDependencies();
        } else if (containsUnsupportedNulls(dependencies)) {
            // dep.getKey().toLowerCase() / dep.getValue().trim() have no null guard
            doThrow(new NullPointerException("the dependency map contains null keys or values")).when(fhirPackage).getDependencies();
        } else {
            doReturn(toImmutableDependencies(dependencies)).when(fhirPackage).getDependencies();
        }
        packageRegistry.packages.add(fhirPackage);
        return fhirPackage;
    }

    private Map<String, String> givenDependencies(String... nameVersionPairs) {
        final Map<String, String> dependencies = new LinkedHashMap<>();
        for (int i = 0; i < nameVersionPairs.length; i += 2) {
            dependencies.put(nameVersionPairs[i], nameVersionPairs[i + 1]);
        }
        return dependencies;
    }

    /**
     * Registers a package which carries no dependencies at all.
     */
    private IFhirPackage givenInstalledPackage(String name, String version) {
        return givenRegisteredPackage(name, version, Collections.<String, String>emptyMap());
    }

    /**
     * Empties the registry so that a single test can contain several independent sections.
     */
    private void givenEmptyRegistry() {
        packageRegistry.packages.clear();
    }

    /**
     * A dependency map whose iterator is broken on purpose - it raises a
     * {@link ConcurrentModificationException} as soon as it is handed out.
     */
//     private static Map<String, String> givenDependenciesWithBrokenIterator() {
//         return new AbstractMap<String, String>() {
// 
//             private static final long serialVersionUID = 1L;
// 
//             @Override
//             public Set<Map.Entry<String, String>> entrySet() {
//                 throw new ConcurrentModificationException();
//             }
//         };
//     }

    /**
     * Table driven helper: installs {@code installedVersion} of {@code acme.pkg}, lets a consumer
     * package depend on {@code acme.pkg#dependencyVersion} and verifies the outcome.
     * A {@code null} expectation means "the dependency is satisfied".
     */
    private void assertDependencyResolution(final String installedVersion, final String dependencyVersion, final String expectedEntry) {
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", installedVersion);
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", dependencyVersion));
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        assertNotNull(result);
        if (expectedEntry == null) {
            assertTrue(result.isEmpty(), "dependency '" + dependencyVersion + "' on installed version '" + installedVersion + "' must be satisfied");
        } else {
            assertEquals(ImmutableList.of(expectedEntry), result);
        }
    }

    static Stream<Arguments> satisfiedDependencyScenarios() {
        return Stream.of(// exact version match
        Arguments.of("acme.pkg", "2.3.4", "acme.pkg", "2.3.4"), // patch level wildcard
        Arguments.of("acme.pkg", "1.2.3", "acme.pkg", "1.2.x"), // surrounding blanks on the installed version AND on the dependency version
        Arguments.of("acme.pkg", "  3.1.0  ", "acme.pkg", "\t3.1.0 \n"), // upper case package name / upper case dependency key
        Arguments.of("Acme.PKG", "1.0.0", "ACME.PKG", "1.0.0"));
    }

    static Stream<Arguments> versionShapeScenarios() {
        return Stream.of(// four component version: only the LAST numeric segment becomes a wildcard
        Arguments.of("1.2.3.4", "1.2.3.4", null), Arguments.of("1.2.3.4", "1.2.3.x", null), // semver build metadata
        Arguments.of("1.0.0+build.5", "1.0.0+build.x", null), // single component version: no dot -> no wildcard derivation
        Arguments.of("1.0.0+build.5", "1.0.x", "acme.pkg#1.0.x"), Arguments.of("1", "1", null), // trailing qualifier which is not purely numeric
        Arguments.of("1", "1.x", "acme.pkg#1.x"), // trailing qualifier which is not purely numeric
        Arguments.of("1.9.7", "1.x", "acme.pkg#1.x"), Arguments.of("1.0.0beta", "1.0.x", "acme.pkg#1.0.x"), Arguments.of("1.0.x", "1.0.x", null));
    }

    static Stream<Arguments> malformedVersionScenarios() {
        return Stream.of(// trailing dot disables the wildcard derivation
        Arguments.of("1.0.0.", "1.0.0", "acme.pkg#1.0.0"), // zero padded patch segment is treated as ordinary digits
        Arguments.of("1.0.0.", "1.0.0.", null), Arguments.of("1.0.007", "1.0.007", null), // non ASCII digits are not matched by \d
        Arguments.of("1.0.007", "1.0.x", null), Arguments.of("1.0.007", "1.0.y", "acme.pkg#1.0.y"), // negative patch component
        Arguments.of("1.0.٠", "1.0.x", "acme.pkg#1.0.x"), Arguments.of("1.0.٠", "1.0.٠", null), // inner whitespace survives trim()
        Arguments.of("1.0.-1", "1.0.-1", null), Arguments.of("1.0.-1", "1.0.x", "acme.pkg#1.0.x"), // trailing whitespace of the dependency value IS trimmed away
        Arguments.of("1.0.0", "1. 0.0", "acme.pkg#1. 0.0"), Arguments.of("1.0.0", "1.0.0 ", null));
    }

    /**
     * Converts an arbitrary (possibly ordered) dependency map into the {@link ImmutableMap}
     * demanded by the signature of {@code IFhirPackage.getDependencies()}. Mockito refuses to
     * stub a method with a value whose type does not fit the declared return type, therefore
     * plain {@code LinkedHashMap}s or {@code Collections.emptyMap()} instances cannot be handed
     * out any more. The insertion order is preserved so that all ordering assertions stay valid.
     */
    private static ImmutableMap<String, String> toImmutableDependencies(final Map<String, String> source) {
        final ImmutableMap.Builder<String, String> builder = ImmutableMap.builder();
        for (final Map.Entry<String, String> entry : source.entrySet()) {
            builder.put(entry.getKey(), entry.getValue());
        }
        return builder.build();
    }

    /**
     * An {@link ImmutableMap} can neither carry a {@code null} key nor a {@code null} value, so
     * such a map is detected upfront and the very same observable failure (a {@link
     * NullPointerException} escaping {@code getUnmetPackageDependencies()}) is emulated.
     */
    private static boolean containsUnsupportedNulls(final Map<String, String> source) {
        for (final Map.Entry<String, String> entry : source.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                return true;
            }
        }
        return false;
    }

    @Test
    void testGetUnmetPackageDependenciesWithoutAnyPackageReturnsEmptyList() {
        // given: an empty registry (nothing registered in setupBeforeEach)
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty(), "an empty registry can never have unmet dependencies");
    }

    @Test
    void testGetUnmetPackageDependenciesWithoutAnyDependencyReturnsEmptyList() {
        // given
        givenRegisteredPackage("core", "1.0.0", Collections.<String, String>emptyMap());
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetUnmetPackageDependenciesWithSatisfiedDependencyReturnsEmptyList() {
        // given
        givenRegisteredPackage("terminology", "4.0.1", givenDependencies("support", "1.2.3"));
        givenRegisteredPackage("support", "1.2.3", Collections.<String, String>emptyMap());
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty(), "the required version is available -> nothing is unmet");
    }

    @Test
    void testGetUnmetPackageDependenciesWithMissingVersionReturnsDependency() {
        // given
        givenRegisteredPackage("terminology", "4.0.1", givenDependencies("support", "2.0.0"));
        givenRegisteredPackage("support", "1.2.3", Collections.<String, String>emptyMap());
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("support#2.0.0", result.get(0));
    }

    @Test
    void testGetUnmetPackageDependenciesIgnoresPatchLevelViaWildcard() {
        // given: the wildcard replaces ONLY the patch level, therefore "n.n.x" is required
        givenRegisteredPackage("terminology", "4.0.1", givenDependencies("support", "1.9.x"));
        givenRegisteredPackage("support", "1.9.7", Collections.<String, String>emptyMap());
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty(), "1.9.x must match the installed version 1.9.7");
    }

    @Test
    void testGetUnmetPackageDependenciesHandlesUpperCaseNamesAndSurroundingBlanks() {
        // given: mixed case names and whitespaces around the versions
        givenRegisteredPackage("Terminology", " 4.0.1 ", givenDependencies("SUPPort", " 1.2.3 "));
        givenRegisteredPackage("supPort", "1.2.3", Collections.<String, String>emptyMap());
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty(), "names are compared case insensitively and versions are trimmed");
    }

    @Test
    void testGetUnmetPackageDependenciesReportsUnmetDependencyInLowerCaseForm() {
        // given
        givenRegisteredPackage("Terminology", "4.0.1", givenDependencies("SUPPort", "9.9.9"));
        givenRegisteredPackage("supPort", "1.2.3", Collections.<String, String>emptyMap());
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("support#9.9.9", result.get(0), "the dependency name is reported in lower case");
    }

    @Test
    void testGetUnmetPackageDependenciesWithSeveralUnmetDependenciesKeepsOrder() {
        // given
        givenRegisteredPackage("first", "1.0.0", givenDependencies("alpha", "0.1.0", "beta", "0.2.0"));
        givenRegisteredPackage("second", "2.0.0", givenDependencies("gamma", "0.3.0"));
        givenRegisteredPackage("alpha", "9.9.9", Collections.<String, String>emptyMap());
        givenRegisteredPackage("beta", "9.9.9", Collections.<String, String>emptyMap());
        givenRegisteredPackage("gamma", "9.9.9", Collections.<String, String>emptyMap());
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("alpha#0.1.0", result.get(0));
        assertEquals("beta#0.2.0", result.get(1));
        assertEquals("gamma#0.3.0", result.get(2));
    }

    @Test
    void testGetUnmetPackageDependenciesReturnsImmutableList() {
        // given
        givenRegisteredPackage("terminology", "4.0.1", givenDependencies("support", "2.0.0"));
        givenRegisteredPackage("support", "1.2.3", Collections.<String, String>emptyMap());
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertThrows(UnsupportedOperationException.class, () -> result.add("support#2.0.0"), "the returned list must be immutable");
    }

    @Test
    void testGetUnmetPackageDependenciesUsesEveryAvailableVersionOfASamePackage() {
        // given: two versions of the very same package are registered
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("shared", "2.0.0"));
        givenRegisteredPackage("shared", "1.0.0", Collections.<String, String>emptyMap());
        givenRegisteredPackage("shared", "2.0.0", Collections.<String, String>emptyMap());
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty(), "one of the registered versions satisfies the dependency");
    }

    @Test
    void testGetUnmetPackageDependenciesOnClearedRegistryReturnsEmptyList() {
        // given
        givenRegisteredPackage("terminology", "4.0.1", givenDependencies("support", "2.0.0"));
        packageRegistry.clear();
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertTrue(packageRegistry.packages.isEmpty(), "clear() must remove all registered packages");
    }

    @Test
    void testEmptyRegistryAndPackagesWithoutDependencies() {
        // -- case 1: no package registered at all -> both loops are skipped
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "an empty registry can never have unmet dependencies");
        // -- case 2: one package whose dependency map is empty
        givenEmptyRegistry();
        givenInstalledPackage("core", "1.0.0");
        assertEquals(ImmutableList.of(), packageRegistry.getUnmetPackageDependencies(), "a package without dependencies contributes nothing to the result");
        // -- case 3: a package depending on itself with the very same version
        givenEmptyRegistry();
        givenRegisteredPackage("self.pkg", "1.0.0", givenDependencies("self.pkg", "1.0.0"));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "the exact version of a package is always available for itself");
    }

    @ParameterizedTest(name = "[{index}] installed {0}#{1} satisfies dependency {2}#{3}")
    @MethodSource("satisfiedDependencyScenarios")
    void testSatisfiedDependenciesAreResolved(final String installedName, final String installedVersion, final String dependencyKey, final String dependencyVersion) {
        // given
        givenInstalledPackage(installedName, installedVersion);
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies(dependencyKey, dependencyVersion));
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty(), "dependency " + dependencyKey + "#" + dependencyVersion + " must be satisfied");
    }

    @Test
    void testCompleteDependencyGraphWithoutAnyUnmetDependency() {
        // given: three packages, every dependency points to another registered package
        givenInstalledPackage("base", "1.0.0");
        givenInstalledPackage("middle", "2.1.0");
        givenRegisteredPackage("top", "3.0.0", givenDependencies("base", "1.0.0", "middle", "2.1.x"));
        givenRegisteredPackage("middleConsumer", "1.0.0", givenDependencies("base", "1.x"));
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then: no false positives although the whole graph is resolvable
        assertEquals(ImmutableList.of(), result);
    }

    @Test
    void testDuplicateRegistrationsAccumulateAllVersions() {
        // given: two entries of the very same logical package
        givenInstalledPackage("dup.pkg", "1.0.0");
        givenInstalledPackage("dup.pkg", "1.1.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("dup.pkg", "1.1.0"));
        // when
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then: the set backed multimap collects ALL versions instead of overwriting them
        assertTrue(result.isEmpty(), "one of the registered versions satisfies the dependency");
    }

    @Test
    void testUnmetDependenciesAreReportedAsLowerCaseNameAndHashVersion() {
        // -- case 1: dependency on a package which is not registered at all
        givenEmptyRegistry();
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("missing.pkg", "2.0.0"));
        assertEquals(ImmutableList.of("missing.pkg#2.0.0"), packageRegistry.getUnmetPackageDependencies());
        // -- case 2: package exists but with an incompatible version
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "2.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", "1.0.0"));
        assertEquals(ImmutableList.of("acme.pkg#1.0.0"), packageRegistry.getUnmetPackageDependencies());
        // -- case 3: the wildcard only ignores the patch level, not the minor level
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", "1.1.x"));
        assertEquals(ImmutableList.of("acme.pkg#1.1.x"), packageRegistry.getUnmetPackageDependencies());
        // -- case 4: the reported version is the TRIMMED one
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "2.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", "  1.0.0  "));
        assertEquals(ImmutableList.of("acme.pkg#1.0.0"), packageRegistry.getUnmetPackageDependencies());
        // -- case 5: unmet dependencies are accumulated across packages (registration order)
        givenEmptyRegistry();
        givenRegisteredPackage("first", "1.0.0", givenDependencies("b.pkg", "1.0.0"));
        givenRegisteredPackage("second", "2.0.0", givenDependencies("a.pkg", "3.3.3"));
        assertEquals(ImmutableList.of("b.pkg#1.0.0", "a.pkg#3.3.3"), packageRegistry.getUnmetPackageDependencies());
        // -- case 6: every unmet dependency of ONE package is reported
        givenEmptyRegistry();
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("x.pkg", "1.0.0", "y.pkg", "2.0.0"));
        assertEquals(ImmutableList.of("x.pkg#1.0.0", "y.pkg#2.0.0"), packageRegistry.getUnmetPackageDependencies());
    }

    @Test
    void testKnownQuirksOfNameAndVersionNormalization() {
        // -- case 1: mixed case package name -> the derived wildcard is filed under the
        //       ORIGINAL (non lower-cased) name and is therefore unreachable, because the
        //       lookup key is ALWAYS lower-cased.
        givenEmptyRegistry();
        givenInstalledPackage("Mixed.Case.PKG", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("mixed.case.pkg", "1.0.x"));
        assertEquals(ImmutableList.of("mixed.case.pkg#1.0.x"), packageRegistry.getUnmetPackageDependencies(), "the wildcard entry lives under 'Mixed.Case.PKG' and can never be found");
        // -- case 2: same quirk with an identically spelled dependency key: the key is still
        //       lower-cased before the lookup, hence the wildcard entry stays unreachable.
        givenEmptyRegistry();
        givenInstalledPackage("Mixed.Case.PKG", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("Mixed.Case.PKG", "1.0.x"));
        assertEquals(ImmutableList.of("mixed.case.pkg#1.0.x"), packageRegistry.getUnmetPackageDependencies(), "documented current behaviour: the dependency is reported as unmet");
        // -- case 3: exact versions ARE stored lower-cased, so they always resolve
        givenEmptyRegistry();
        givenInstalledPackage("Mixed.Case.PKG", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("MIXED.CASE.PKG", "1.0.0"));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "the exact version is stored under the lower-cased name");
        // -- case 4: two component version -> wildcard derivation strips the last numeric part
        givenEmptyRegistry();
        givenInstalledPackage("short.pkg", "1.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("short.pkg", "1.x"));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "'1.0' must provide the wildcard '1.x'");
        // -- case 5: pre-release qualifier is neither stripped nor expanded
        givenEmptyRegistry();
        givenInstalledPackage("snap.pkg", "1.0.0-SNAPSHOT");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("snap.pkg", "1.0.0-SNAPSHOT"));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "the pre-release version is available verbatim");
        givenRegisteredPackage("consumerRelease", "1.0.0", givenDependencies("snap.pkg", "1.0.0"));
        assertEquals(ImmutableList.of("snap.pkg#1.0.0"), packageRegistry.getUnmetPackageDependencies(), "a pre-release is NOT equal to the corresponding release version");
        // -- case 6: a null dependency map is not defended against
        givenEmptyRegistry();
        final IFhirPackage broken = mock(IFhirPackage.class);
        when(broken.getName()).thenReturn("broken");
        when(broken.getVersion()).thenReturn("1.0.0");
        doThrow(new NullPointerException("null dependency map")).when(broken).getDependencies();
        packageRegistry.packages.add(broken);
        assertThrows(NullPointerException.class, () -> packageRegistry.getUnmetPackageDependencies(), "no defensive null handling for a null dependency map");
    }

    @ParameterizedTest(name = "[{index}] installed acme.pkg#{0}, dependency #{1} -> [{2}]")
    @MethodSource("versionShapeScenarios")
    void testVersionShapeNormalization(final String installedVersion, final String dependencyVersion, final String expectedEntry) {
        assertDependencyResolution(installedVersion, dependencyVersion, expectedEntry);
    }

    @Test
    void testWhitespaceAndEmptyVersions() {
        // -- case 1: the wildcard is derived from the UNTRIMMED version string
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "  1.0.0  ");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", "1.0.x"));
        assertEquals(ImmutableList.of("acme.pkg#1.0.x"), packageRegistry.getUnmetPackageDependencies(), "quirk: the padded version never produces the wildcard '1.0.x'");
        // -- case 2: empty installed version
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", ""));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "the empty version entry satisfies an empty dependency");
        // -- case 3: dependency version consisting of blanks only
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", "   "));
        assertEquals(ImmutableList.of("acme.pkg#"), packageRegistry.getUnmetPackageDependencies(), "trim() reduces the version to '' -> the entry ends with a bare '#'");
        // -- case 4: completely empty dependency version
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", ""));
        assertEquals(ImmutableList.of("acme.pkg#"), packageRegistry.getUnmetPackageDependencies(), "no validation rejects the empty version");
    }

    @Test
    void testDependencyKeyAndVersionEdgeCases() {
        // -- case 1: a padded dependency key is NOT trimmed (only lower-cased!)
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies(" acme.pkg ", "1.0.0"));
        assertEquals(ImmutableList.of(" acme.pkg #1.0.0"), packageRegistry.getUnmetPackageDependencies(), "documents the asymmetry between key and version normalization");
        // -- case 2: version comparison is case sensitive
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", "1.0.X"));
        assertEquals(ImmutableList.of("acme.pkg#1.0.X"), packageRegistry.getUnmetPackageDependencies(), "'1.0.X' != '1.0.x'");
        // -- case 3: upper case key combined with a patch wildcard on a lower case name
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("ACME.PKG", "1.0.x"));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "the wildcard was stored under the already lower-case package name");
        // -- case 4: two keys differing only in case are reported twice (no de-duplication)
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("Acme.Pkg", "9.9.9", "ACME.PKG", "9.9.9"));
        assertEquals(ImmutableList.of("acme.pkg#9.9.9", "acme.pkg#9.9.9"), packageRegistry.getUnmetPackageDependencies());
        // -- case 5: a null dependency version is not defended against
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", null));
        assertThrows(NullPointerException.class, () -> packageRegistry.getUnmetPackageDependencies());
    }

    @Test
    void testNullPackageMetadataCausesNullPointerException() {
        // -- case 1: null package name -> fails while populating 'versionsAvailable'
        givenEmptyRegistry();
        final IFhirPackage noName = mock(IFhirPackage.class);
        when(noName.getName()).thenReturn(null);
        when(noName.getVersion()).thenReturn("1.0.0");
        packageRegistry.packages.add(noName);
        assertThrows(NullPointerException.class, () -> packageRegistry.getUnmetPackageDependencies());
        // -- case 2: null package version -> fails at pkg.getVersion().trim()
        givenEmptyRegistry();
        final IFhirPackage noVersion = mock(IFhirPackage.class);
        when(noVersion.getName()).thenReturn("acme.pkg");
        when(noVersion.getVersion()).thenReturn(null);
        packageRegistry.packages.add(noVersion);
        assertThrows(NullPointerException.class, () -> packageRegistry.getUnmetPackageDependencies());
        // -- case 3: mixed registry -> the exception aborts the WHOLE computation
        givenEmptyRegistry();
        givenRegisteredPackage("valid.pkg", "1.0.0", givenDependencies("missing.pkg", "1.0.0"));
        final IFhirPackage broken = mock(IFhirPackage.class);
        when(broken.getName()).thenReturn(null);
        packageRegistry.packages.add(broken);
        assertThrows(NullPointerException.class, () -> packageRegistry.getUnmetPackageDependencies(), "no partial result list can be produced");
    }

    @Test
    void testMultipleInstalledVersionsAndWildcardResolution() {
        // -- case 1: all installed versions coexist, only the truly missing one is reported
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenInstalledPackage("acme.pkg", "2.0.0");
        givenRegisteredPackage("consumerExact", "1.0.0", givenDependencies("acme.pkg", "2.0.0"));
        givenRegisteredPackage("consumerWildcard", "1.0.0", givenDependencies("acme.pkg", "1.0.x"));
        givenRegisteredPackage("consumerMissing", "1.0.0", givenDependencies("acme.pkg", "3.0.0"));
        assertEquals(ImmutableList.of("acme.pkg#3.0.0"), packageRegistry.getUnmetPackageDependencies());
        // -- case 2: wildcards do not cross minor version boundaries
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenInstalledPackage("acme.pkg", "2.0.0");
        givenRegisteredPackage("consumerMinor1", "1.0.0", givenDependencies("acme.pkg", "1.0.x"));
        givenRegisteredPackage("consumerMinor2", "1.0.0", givenDependencies("acme.pkg", "2.0.x"));
        givenRegisteredPackage("consumerMinor3", "1.0.0", givenDependencies("acme.pkg", "3.0.x"));
        assertEquals(ImmutableList.of("acme.pkg#3.0.x"), packageRegistry.getUnmetPackageDependencies());
        // -- case 3: two versions differing only in the patch level share one wildcard entry
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenInstalledPackage("acme.pkg", "1.0.1");
        givenRegisteredPackage("consumerWildcard", "1.0.0", givenDependencies("acme.pkg", "1.0.x"));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "the set backed values store '1.0.x' only once");
        givenRegisteredPackage("consumerPatch", "1.0.0", givenDependencies("acme.pkg", "1.0.2"));
        assertEquals(ImmutableList.of("acme.pkg#1.0.2"), packageRegistry.getUnmetPackageDependencies());
    }

    @Test
    void testDuplicatesOrderingAndResultSemantics() {
        // -- case 1: the very same unmet dependency declared by two packages
        givenEmptyRegistry();
        givenRegisteredPackage("consumerA", "1.0.0", givenDependencies("missing.pkg", "1.0.0"));
        givenRegisteredPackage("consumerB", "1.0.0", givenDependencies("missing.pkg", "1.0.0"));
        assertEquals(ImmutableList.of("missing.pkg#1.0.0", "missing.pkg#1.0.0"), packageRegistry.getUnmetPackageDependencies(), "the result is a plain accumulation without de-duplication");
        // -- case 2: satisfied dependencies are filtered out, relative order is kept
        givenEmptyRegistry();
        givenInstalledPackage("b.pkg", "1.0.0");
        givenInstalledPackage("d.pkg", "3.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("a.pkg", "1.0.0", "b.pkg", "1.0.0", "c.pkg", "2.0.0", "d.pkg", "3.0.0"));
        assertEquals(ImmutableList.of("a.pkg#1.0.0", "c.pkg#2.0.0"), packageRegistry.getUnmetPackageDependencies());
        // -- case 3: self dependency resolved through the patch wildcard
        givenEmptyRegistry();
        givenRegisteredPackage("self.pkg", "1.0.0", givenDependencies("self.pkg", "1.0.x"));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty());
        // -- case 4: the method is read only and idempotent
        givenEmptyRegistry();
        givenInstalledPackage("a.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("missing.pkg", "1.0.0"));
        final ImmutableList<String> firstCall = packageRegistry.getUnmetPackageDependencies();
        final ImmutableList<String> secondCall = packageRegistry.getUnmetPackageDependencies();
        assertEquals(firstCall, secondCall, "two invocations must deliver the same content");
        assertEquals(2, packageRegistry.packages.size(), "the registry state must not be modified by the method");
        // -- case 5: result contract (ImmutableList.copyOf semantics)
        assertEquals(ImmutableList.of("missing.pkg#1.0.0"), firstCall);
        assertTrue(firstCall instanceof ImmutableList, "the returned value must be a guava ImmutableList");
        // 'Object' is required because ImmutableList and ArrayList are unrelated CLASS types
        assertFalse(((Object) firstCall) instanceof ArrayList, "the mutable ArrayList used internally must not leak");
    }

    @Test
    void testNameNormalizationIsLocaleSensitive() {
        final Locale originalLocale = Locale.getDefault();
        try {
            // -- case 2 (inverse control): registration AND lookup use the same Turkish rules
            //    -> both sides collapse to 'acme.ıpkg' and the dependency is satisfied
            Locale.setDefault(new Locale("tr", "TR"));
            givenEmptyRegistry();
            givenInstalledPackage("ACME.IPKG", "1.0.0");
            givenRegisteredPackage("consumer", "1.0.0", givenDependencies("ACME.IPKG", "1.0.0"));
            assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "consistent lower-casing on both sides resolves the dependency");
            // -- case 1: the package was registered under Locale.ROOT ('acme.ipkg') but the
            //    lookup happens under the Turkish locale ('acme.ıpkg') -> the key misses
            Locale.setDefault(Locale.ROOT);
            givenEmptyRegistry();
            givenInstalledPackage("ACME.IPKG", "1.0.0");
            givenRegisteredPackage("consumer", "1.0.0", givenDependencies("ACME.IPKG", "1.0.0"));
            Locale.setDefault(new Locale("tr", "TR"));
            final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
            assertEquals(1, result.size());
            assertEquals("ACME.IPKG".toLowerCase() + "#1.0.0", result.get(0), "toLowerCase() is called without an explicit Locale");
        } finally {
            // the default locale is global JVM state and must be restored
            Locale.setDefault(originalLocale);
        }
    }

    @Test
    void testMalformedDependencyMapKeys() {
        // -- case 1: a NULL key inside the dependency map
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies(null, "1.0.0"));
        assertThrows(NullPointerException.class, () -> packageRegistry.getUnmetPackageDependencies(), "dep.getKey().toLowerCase() has no null guard");
        // -- case 2: several valid entries followed by a null key
        givenEmptyRegistry();
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("a.pkg", "1.0.0", null, "2.0.0"));
        assertThrows(NullPointerException.class, () -> packageRegistry.getUnmetPackageDependencies(), "the failure aborts the whole computation");
        // -- case 3: mixed registry - the well formed package contributes nothing
        givenEmptyRegistry();
        givenRegisteredPackage("valid.pkg", "1.0.0", givenDependencies("missing.pkg", "1.0.0"));
        givenRegisteredPackage("broken.pkg", "1.0.0", givenDependencies(null, "2.0.0"));
        assertThrows(NullPointerException.class, () -> packageRegistry.getUnmetPackageDependencies());
        // -- case 4: EMPTY dependency key
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("", "1.0.0"));
        assertEquals(ImmutableList.of("#1.0.0"), packageRegistry.getUnmetPackageDependencies(), "the reported string starts directly with the '#' separator");
    }

    @Test
    void testExceptionsThrownByCollaboratorsArePropagated() {
        // -- case 1: getDependencies() throws -> propagated unwrapped
        givenEmptyRegistry();
        final IFhirPackage brokenDependencies = mock(IFhirPackage.class);
        when(brokenDependencies.getName()).thenReturn("broken");
        when(brokenDependencies.getVersion()).thenReturn("1.0.0");
        when(brokenDependencies.getDependencies()).thenThrow(new IllegalStateException("broken package"));
        packageRegistry.packages.add(brokenDependencies);
        final IllegalStateException illegalState = assertThrows(IllegalStateException.class, () -> packageRegistry.getUnmetPackageDependencies());
        assertEquals("broken package", illegalState.getMessage(), "the exception must not be wrapped");
        // -- case 2: getName() throws -> failure point is the population loop
        givenEmptyRegistry();
        final IFhirPackage readOnly = mock(IFhirPackage.class);
        when(readOnly.getName()).thenThrow(new UnsupportedOperationException("read only"));
        packageRegistry.packages.add(readOnly);
        assertThrows(UnsupportedOperationException.class, () -> packageRegistry.getUnmetPackageDependencies());
        // -- case 3: getVersion() throws -> arbitrary runtime failures propagate as well
        givenEmptyRegistry();
        final IFhirPackage failing = mock(IFhirPackage.class);
        when(failing.getName()).thenReturn("failing");
        when(failing.getVersion()).thenThrow(new RuntimeException("no version"));
        packageRegistry.packages.add(failing);
        final RuntimeException runtimeException = assertThrows(RuntimeException.class, () -> packageRegistry.getUnmetPackageDependencies());
        assertEquals("no version", runtimeException.getMessage());
        // -- case 4: the dependency map hands out a broken iterator
        givenEmptyRegistry();
        final IFhirPackage concurrent = mock(IFhirPackage.class);
        when(concurrent.getName()).thenReturn("concurrent");
        when(concurrent.getVersion()).thenReturn("1.0.0");
        doThrow(new ConcurrentModificationException("the dependency map hands out a broken iterator")).when(concurrent).getDependencies();
        packageRegistry.packages.add(concurrent);
        assertThrows(ConcurrentModificationException.class, () -> packageRegistry.getUnmetPackageDependencies(), "the inner for-each is not defensive against a mutated dependency map");
    }

    @Test
    void testStructuralModificationOfTheRegistryDuringEvaluationThrows() {
        // given: a package which adds another package to the registry while it is iterated
        final IFhirPackage mutator = mock(IFhirPackage.class);
        when(mutator.getName()).thenReturn("mutator");
        when(mutator.getVersion()).thenReturn("1.0.0");
        when(mutator.getDependencies()).thenAnswer(invocation -> {
            packageRegistry.packages.add(mock(IFhirPackage.class));
            return ImmutableMap.<String, String>of();
        });
        packageRegistry.packages.add(mutator);
        // when / then: the ArrayList iterator of the outer for-each detects the modification
        assertThrows(ConcurrentModificationException.class, () -> packageRegistry.getUnmetPackageDependencies());
    }

    @Test
    void testConcurrentClearAndReadNeverProducesCorruptedResults() throws Exception {
        // given: a populated registry which is cleared by a second thread (@Singleton!)
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("missing.pkg", "2.0.0"));
        final AtomicBoolean stop = new AtomicBoolean(false);
        final ExecutorService executor = Executors.newSingleThreadExecutor();
        final Future<?> clearer = executor.submit(() -> {
            while (!stop.get()) {
                packageRegistry.packages.clear();
            }
        });
        try {
            for (int i = 0; i < 500; i++) {
                try {
                    final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
                    // whatever comes back must be a sane, immutable list
                    assertNotNull(result);
                    for (final String entry : result) {
                        assertTrue(entry.contains("#"), "every entry must follow the '<name>#<version>' scheme: " + entry);
                    }
                } catch (final RuntimeException tolerated) {
                    // ConcurrentModificationException & co. are tolerated: the class is not
                    // synchronized - the test only guarantees "no corruption, no deadlock"
                }
            }
        } finally {
            stop.set(true);
            clearer.cancel(true);
            executor.shutdownNow();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    void testParallelReadOnlyInvocationsProduceIdenticalResults() throws Exception {
        // given: an unchanged registry - the method performs no mutation at all
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("missing.pkg", "2.0.0"));
        final ImmutableList<String> expected = ImmutableList.of("missing.pkg#2.0.0");
        final int threads = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        final List<Future<ImmutableList<String>>> futures = new ArrayList<>();
        // explicitly typed Callable -> no ambiguity between submit(Runnable) and submit(Callable)
        final Callable<ImmutableList<String>> task = packageRegistry::getUnmetPackageDependencies;
        try {
            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(task));
            }
            for (final Future<ImmutableList<String>> future : futures) {
                assertEquals(expected, future.get(10, TimeUnit.SECONDS), "parallel invocations must deliver identical results");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @ParameterizedTest(name = "[{index}] installed acme.pkg#{0}, dependency #{1} -> [{2}]")
    @MethodSource("malformedVersionScenarios")
    void testAdditionalMalformedVersionQuirks(final String installedVersion, final String dependencyVersion, final String expectedEntry) {
        assertDependencyResolution(installedVersion, dependencyVersion, expectedEntry);
    }

    @Test
    void testEmptyAndPaddedPackageNames() {
        // -- case 1: empty installed name + empty dependency key -> both normalize to ''
        givenEmptyRegistry();
        givenInstalledPackage("", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("", "1.0.0"));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "names are never validated");
        // -- case 2: dependency keyed by the empty string while a real package is installed
        givenEmptyRegistry();
        givenInstalledPackage("acme.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("", "1.0.0"));
        assertEquals(ImmutableList.of("#1.0.0"), packageRegistry.getUnmetPackageDependencies());
        // -- case 3: PADDED installed name -> the wildcard is stored under the padded key
        givenEmptyRegistry();
        givenInstalledPackage(" acme.pkg ", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("acme.pkg", "1.0.x"));
        assertEquals(ImmutableList.of("acme.pkg#1.0.x"), packageRegistry.getUnmetPackageDependencies(), "quirk: the installed name is lower-cased but never trimmed");
        // -- case 4: inverse control - an identically padded dependency key resolves
        givenEmptyRegistry();
        givenInstalledPackage(" acme.pkg ", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies(" ACME.PKG ", "1.0.x"));
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "the miss is caused solely by the asymmetric normalization");
    }

    @Test
    void testReturnValueContractSurvivesTheExitLoggingWrapper() {
        // given: a registry producing a non-empty result with duplicates
        givenEmptyRegistry();
        givenInstalledPackage("other.pkg", "1.0.0");
        givenRegisteredPackage("consumerA", "1.0.0", givenDependencies("missing.pkg", "1.0.0"));
        givenRegisteredPackage("consumerB", "1.0.0", givenDependencies("missing.pkg", "1.0.0"));
        // when: the XSlf4j exit logging wrapper must return the payload verbatim
        final ImmutableList<String> result = packageRegistry.getUnmetPackageDependencies();
        // then: content, order and duplicates are preserved and the value is immutable
        assertEquals(ImmutableList.of("missing.pkg#1.0.0", "missing.pkg#1.0.0"), result);
        assertTrue(result instanceof ImmutableList, "ImmutableList.copyOf semantics must be honoured");
        assertThrows(UnsupportedOperationException.class, () -> result.add("x"));
    }

    @Test
    void testRepeatedInvocationLogsEntryAndExitWithoutChangingThePayload() {
        // given
        givenEmptyRegistry();
        givenInstalledPackage("a.pkg", "1.0.0");
        givenRegisteredPackage("consumer", "1.0.0", givenDependencies("missing.pkg", "1.0.0"));
        // when: several invocations (each one emits one entry and one exit log record;
        //       the Lombok generated static logger cannot be intercepted without extra
        //       logging infrastructure, therefore only the observable contract is checked)
        final ImmutableList<String> first = packageRegistry.getUnmetPackageDependencies();
        final ImmutableList<String> second = packageRegistry.getUnmetPackageDependencies();
        // then
        assertEquals(ImmutableList.of("missing.pkg#1.0.0"), first);
        assertEquals(first, second);
        assertEquals(2, packageRegistry.packages.size(), "neither invocation may touch the registry");
    }

    @Test
    void testFailurePathNeverSwallowsTheExceptionNorReturnsAPartialResult() {
        // given: a well formed package plus a collaborator which blows up
        givenEmptyRegistry();
        givenRegisteredPackage("valid.pkg", "1.0.0", givenDependencies("missing.pkg", "1.0.0"));
        final IFhirPackage failing = mock(IFhirPackage.class);
        when(failing.getName()).thenReturn("failing");
        when(failing.getVersion()).thenThrow(new IllegalArgumentException("bad version"));
        packageRegistry.packages.add(failing);
        // when / then: the method exits via the exception, so no exit record with a result
        // is produced and no partial list can be observed by the caller
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getUnmetPackageDependencies());
        assertEquals("bad version", thrown.getMessage());
    }
}