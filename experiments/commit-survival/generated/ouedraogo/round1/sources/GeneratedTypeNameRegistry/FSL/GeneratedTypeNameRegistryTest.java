package de.fhlintstone.generator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.palantir.javapoet.ClassName;
import java.net.URI;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for {@link GeneratedTypeNameRegistry}.
 *
 * <p>The public surface of {@link GeneratedTypeNameRegistry} that can be exercised without building a full
 * {@link de.fhlintstone.process.config.ProcessConfiguration} object graph is the lookup behaviour of a freshly
 * created registry (i.e. before {@code setConfiguration(..)} populated the internal maps): every lookup must
 * report "not found" instead of failing, and the lookups must remain stable and independent from each other.</p>
 */
public class GeneratedTypeNameRegistryTest {

    private static final URI VALUE_SET_URI = URI.create("http://terminology.hl7.org/ValueSet/administrative-gender");
    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI OTHER_STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Encounter");
    private static final URI NESTED_URI_WITH_FRAGMENT =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient#Patient.name");

    private GeneratedTypeNameRegistry registry;

    @Before
    public void setUp() {
        registry = new GeneratedTypeNameRegistry();
        assertNotNull("The registry must be instantiable", registry);
    }

    // ---------------------------------------------------------------- getEnumName

    @Test
    public void testGetEnumNameReturnsEmptyForFreshRegistry() {
        final Optional<ClassName> result = registry.getEnumName(VALUE_SET_URI);

        assertNotNull(result);
        assertFalse("No configuration has been applied, so nothing may be registered", result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetEnumNameIsStableAcrossRepeatedCalls() {
        final Optional<ClassName> first = registry.getEnumName(VALUE_SET_URI);
        final Optional<ClassName> second = registry.getEnumName(VALUE_SET_URI);

        assertEquals(first, second);
        assertEquals(Optional.empty(), first);
        assertEquals(Optional.empty(), second);
    }

    @Test
    public void testGetEnumNameDistinguishesDifferentUris() {
        assertTrue(registry.getEnumName(VALUE_SET_URI).isEmpty());
        assertTrue(registry.getEnumName(STRUCTURE_DEFINITION_URI).isEmpty());
        assertTrue(registry.getEnumName(OTHER_STRUCTURE_DEFINITION_URI).isEmpty());
        assertTrue(registry.getEnumName(NESTED_URI_WITH_FRAGMENT).isEmpty());
    }

    @Test
    public void testGetEnumNameDoesNotMatchEquivalentButNonIdenticalUris() {
        // A structurally equivalent URI instance that is not the very same key must not be resolved either.
        final URI equivalentValueSetUri = URI.create("http://terminology.hl7.org/ValueSet/administrative-gender");
        assertEquals(equivalentValueSetUri, VALUE_SET_URI);

        assertTrue(registry.getEnumName(equivalentValueSetUri).isEmpty());
        // Trailing slash / different fragment variants are simply unknown keys as well.
        assertTrue(registry.getEnumName(URI.create("http://terminology.hl7.org/ValueSet/")).isEmpty());
        assertTrue(registry.getEnumName(URI.create("#administrative-gender")).isEmpty());
    }

    // --------------------------------------------------------------- getClassName

    @Test
    public void testGetClassNameReturnsEmptyForFreshRegistry() {
        final Optional<ClassName> result = registry.getClassName(STRUCTURE_DEFINITION_URI);

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetClassNameIsStableAcrossRepeatedCalls() {
        assertEquals(Optional.empty(), registry.getClassName(STRUCTURE_DEFINITION_URI));
        assertEquals(Optional.empty(), registry.getClassName(STRUCTURE_DEFINITION_URI));
    }

    @Test
    public void testGetClassNameIgnoresValueSetUris() {
        // Value sets and structure definitions live in separate registries - neither may resolve here.
        assertTrue(registry.getClassName(VALUE_SET_URI).isEmpty());
        assertTrue(registry.getEnumName(STRUCTURE_DEFINITION_URI).isEmpty());
    }

    // --------------------------------------------------------- getNestedClassName

    @Test
    public void testGetNestedClassNameReturnsEmptyForFreshRegistry() {
        final Optional<ClassName> result = registry.getNestedClassName(STRUCTURE_DEFINITION_URI, "Patient.name");

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetNestedClassNameBuildsFragmentUriInternally() {
        // "Patient.name" is appended as fragment of the parent URI -> identical to an explicit fragment URI lookup.
        assertTrue(registry.getNestedClassName(STRUCTURE_DEFINITION_URI, "Patient.name").isEmpty());
        assertTrue(registry.getClassName(NESTED_URI_WITH_FRAGMENT).isEmpty());
        assertEquals(registry.getNestedClassName(STRUCTURE_DEFINITION_URI, "Patient.name"),
                registry.getNestedClassName(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"),
                        "Patient.name"));
    }

    @Test
    public void testGetNestedClassNameHandlesEmptyAndSpecialElementIds() {
        assertTrue(registry.getNestedClassName(STRUCTURE_DEFINITION_URI, "").isEmpty());
        assertTrue(registry.getNestedClassName(STRUCTURE_DEFINITION_URI, "name").isEmpty());
        assertTrue(registry.getNestedClassName(OTHER_STRUCTURE_DEFINITION_URI, "#nested").isEmpty());
    }

    @Test
    public void testLookupsDoNotModifyRegistryState() {
        final Optional<ClassName> before = registry.getNestedClassName(STRUCTURE_DEFINITION_URI, "Patient.name");

        registry.getEnumName(VALUE_SET_URI);
        registry.getClassName(STRUCTURE_DEFINITION_URI);
        registry.getNestedClassName(OTHER_STRUCTURE_DEFINITION_URI, "Encounter.type");

        assertEquals(before, registry.getNestedClassName(STRUCTURE_DEFINITION_URI, "Patient.name"));
        assertEquals(Optional.empty(), registry.getEnumName(VALUE_SET_URI));
        assertEquals(Optional.empty(), registry.getClassName(STRUCTURE_DEFINITION_URI));
    }

    // ------------------------------------------------------ interface compatibility

    @Test
    public void testRegistryIsUsableAsInterface() {
        final IGeneratedTypeNameRegistry typedRegistry = registry;

        assertTrue(typedRegistry.getEnumName(VALUE_SET_URI).isEmpty());
        assertTrue(typedRegistry.getClassName(STRUCTURE_DEFINITION_URI).isEmpty());
        assertTrue(typedRegistry.getNestedClassName(STRUCTURE_DEFINITION_URI, "Patient.birthDate").isEmpty());
    }
}
