package de.fhlintstone.generator;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.lang.reflect.Field;
import java.net.URI;
import java.util.Collections;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link GeneratedTypeNameRegistry}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful registration of enum and class names (including namespace handling).</li>
 *   <li>Failure cases for missing namespaces and invalid Java identifiers.</li>
 *   <li>Retrieval of top‑level and nested class names.</li>
 *   <li>Behaviour of the internal URI builder when fed with illegal fragment values.</li>
 * </ul>
 *
 * Only the public API of the production code and the constructors / methods that appear
 * in the supplied source files are used.  Mockito is employed to create concrete instances
 * of the configuration objects because their real constructors are not part of the public
 * API supplied for the kata.
 */
public class GeneratedTypeNameRegistryTest {

    /**
     * Helper that creates a {@link GeneratedTypeNameRegistry} and injects a pre‑populated
     * {@code classNames} map via reflection.  This is required for testing {@code getNestedClassName}
     * without depending on the (undisclosed) nested‑class configuration type.
     */
    private GeneratedTypeNameRegistry createRegistryWithClassNames(Map<URI, ClassName> classNames) throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // Access the private field `classNames` and replace its content.
        Field field = GeneratedTypeNameRegistry.class.getDeclaredField("classNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<URI, ClassName> internalMap = (Map<URI, ClassName>) field.get(registry);
        internalMap.clear();
        internalMap.putAll(classNames);
        return registry;
    }

    /**
     * Verifies that a correctly configured {@link ValueSetEnumConfiguration} is stored and
     * can be retrieved via {@link IGeneratedTypeNameRegistry#getEnumName(URI)}.
     */
    @Test
    public void testSetConfigurationAndGetEnumName_success() throws Exception {
        // --- arrange ---------------------------------------------------------
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        ValueSetEnumConfiguration vsCfg = Mockito.mock(ValueSetEnumConfiguration.class);

        URI enumUri = new URI("http://example.org/fhir/ValueSet/TestEnum");
        String enumSimpleName = "TestEnum";
        String enumNamespace = "com.example.enums";

        Mockito.when(vsCfg.getValueSet()).thenReturn(enumUri);
        Mockito.when(vsCfg.getEnumName()).thenReturn(enumSimpleName);
        Mockito.when(vsCfg.getTargetNamespace()).thenReturn(Optional.of(enumNamespace));

        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsCfg));
        Mockito.when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getDefaultNamespace()).thenReturn(Optional.empty());

        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // --- act -------------------------------------------------------------
        registry.setConfiguration(cfg);
        Optional<ClassName> result = registry.getEnumName(enumUri);

        // --- assert ----------------------------------------------------------
        assertTrue("Enum name should be present", result.isPresent());
        ClassName className = result.get();
        assertEquals("Package must match the configured namespace", enumNamespace, className.packageName());
        assertEquals("Simple name must match the configured enum name", enumSimpleName, className.simpleName());

        // unknown URI must yield empty
        assertFalse("Unknown enum URI must return empty", registry.getEnumName(new URI("urn:unknown")).isPresent());
    }

    /**
     * Verifies that a correctly configured {@link StructureDefinitionClassConfiguration}
     * is stored and can be retrieved via {@link IGeneratedTypeNameRegistry#getClassName(URI)}.
     */
    @Test
    public void testSetConfigurationAndGetClassName_success() throws Exception {
        // --- arrange ---------------------------------------------------------
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        StructureDefinitionClassConfiguration sdCfg = Mockito.mock(StructureDefinitionClassConfiguration.class);

        URI sdUri = new URI("http://hl7.org/fhir/StructureDefinition/Patient");
        String classSimpleName = "Patient";
        String classNamespace = "com.example.model";

        Mockito.when(sdCfg.getStructureDefinition()).thenReturn(sdUri);
        Mockito.when(sdCfg.getClassName()).thenReturn(classSimpleName);
        Mockito.when(sdCfg.getTargetNamespace()).thenReturn(Optional.of(classNamespace));
        Mockito.when(sdCfg.getNestedClasses()).thenReturn(Collections.emptyList());

        Mockito.when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.singletonList(sdCfg));
        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getDefaultNamespace()).thenReturn(Optional.empty());

        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // --- act -------------------------------------------------------------
        registry.setConfiguration(cfg);
        Optional<ClassName> result = registry.getClassName(sdUri);

        // --- assert ----------------------------------------------------------
        assertTrue("Class name should be present", result.isPresent());
        ClassName className = result.get();
        assertEquals("Package must match the configured namespace", classNamespace, className.packageName());
        assertEquals("Simple name must match the configured class name", classSimpleName, className.simpleName());

        // unknown URI must yield empty
        assertFalse("Unknown class URI must return empty",
                registry.getClassName(new URI("urn:unknown")).isPresent());
    }

    /**
     * When neither a global default nor a per‑entry namespace is supplied,
     * {@link GeneratedTypeNameRegistry#setConfiguration(ProcessConfiguration)} must fail
     * with a {@link GeneratorException}.
     */
    @Test
    public void testSetConfiguration_missingNamespace_throws() throws Exception {
        // --- arrange ---------------------------------------------------------
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        ValueSetEnumConfiguration vsCfg = Mockito.mock(ValueSetEnumConfiguration.class);

        Mockito.when(vsCfg.getValueSet()).thenReturn(new URI("urn:test"));
        Mockito.when(vsCfg.getEnumName()).thenReturn("TestEnum");
        Mockito.when(vsCfg.getTargetNamespace()).thenReturn(Optional.empty());

        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsCfg));
        Mockito.when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getDefaultNamespace()).thenReturn(Optional.empty());

        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // --- act & assert ----------------------------------------------------
        try {
            registry.setConfiguration(cfg);
            fail("Expected GeneratorException due to missing namespace");
        } catch (GeneratorException ex) {
            assertThat(ex.getMessage(),
                    containsString("The target namespace must be specified"));
        }
    }

    /**
     * Invalid Java identifiers (e.g. starting with a digit) must be rejected during
     * configuration processing, resulting in a {@link GeneratorException}.
     */
    @Test
    public void testSetConfiguration_invalidEnumName_throws() throws Exception {
        // --- arrange ---------------------------------------------------------
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        ValueSetEnumConfiguration vsCfg = Mockito.mock(ValueSetEnumConfiguration.class);

        Mockito.when(vsCfg.getValueSet()).thenReturn(new URI("urn:test"));
        Mockito.when(vsCfg.getEnumName()).thenReturn("1Invalid"); // not a valid Java identifier
        Mockito.when(vsCfg.getTargetNamespace()).thenReturn(Optional.of("com.example"));

        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsCfg));
        Mockito.when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getDefaultNamespace()).thenReturn(Optional.empty());

        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // --- act & assert ----------------------------------------------------
        try {
            registry.setConfiguration(cfg);
            fail("Expected GeneratorException due to invalid enum name");
        } catch (GeneratorException ex) {
            assertThat(ex.getMessage(),
                    containsString("is not a valid Java type name"));
        }
    }

    /**
     * The global default namespace must be used when a configuration entry does not
     * specify its own namespace.
     */
    @Test
    public void testSetConfiguration_usesGlobalDefaultNamespace() throws Exception {
        // --- arrange ---------------------------------------------------------
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        ValueSetEnumConfiguration vsCfg = Mockito.mock(ValueSetEnumConfiguration.class);

        URI uri = new URI("urn:test");
        String enumName = "GlobalEnum";
        String globalNs = "com.global";

        Mockito.when(vsCfg.getValueSet()).thenReturn(uri);
        Mockito.when(vsCfg.getEnumName()).thenReturn(enumName);
        Mockito.when(vsCfg.getTargetNamespace()).thenReturn(Optional.empty());

        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsCfg));
        Mockito.when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getDefaultNamespace()).thenReturn(Optional.of(globalNs));

        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // --- act -------------------------------------------------------------
        registry.setConfiguration(cfg);
        Optional<ClassName> result = registry.getEnumName(uri);

        // --- assert ----------------------------------------------------------
        assertTrue(result.isPresent());
        ClassName className = result.get();
        assertEquals(globalNs, className.packageName());
        assertEquals(enumName, className.simpleName());
    }

    /**
     * {@link IGeneratedTypeNameRegistry#getNestedClassName(URI, String)} must correctly
     * resolve a nested class that has been registered under a URI consisting of the
     * parent URI plus a fragment.
     */
    @Test
    public void testGetNestedClassName_success() throws Exception {
        // --- arrange ---------------------------------------------------------
        URI parentUri = new URI("http://hl7.org/fhir/StructureDefinition/Observation");
        String elementId = "Observation.value[x]";
        // Build the same URI the production code would build.
        URI nestedUri = new URI(parentUri.getScheme(),
                               parentUri.getSchemeSpecificPart(),
                               elementId);

        ClassName outer = ClassName.get("com.example", "Observation");
        ClassName nested = outer.nestedClass("ValueX");

        Map<URI, ClassName> map = new HashMap<>();
        map.put(nestedUri, nested);

        GeneratedTypeNameRegistry registry = createRegistryWithClassNames(map);

        // --- act -------------------------------------------------------------
        Optional<ClassName> opt = registry.getNestedClassName(parentUri, elementId);

        // --- assert ----------------------------------------------------------
        assertTrue("Nested class should be found", opt.isPresent());
        assertEquals(nested, opt.get());
    }

    /**
     * If the fragment part supplied to {@code getNestedClassName} cannot be turned
     * into a valid URI, the method must wrap the {@link URISyntaxException} into a
     * {@link RuntimeException}.
     */
    @Test
    public void testGetNestedClassName_invalidFragment_throwsRuntimeException() throws Exception {
        // --- arrange ---------------------------------------------------------
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        StructureDefinitionClassConfiguration sdCfg = Mockito.mock(StructureDefinitionClassConfiguration.class);

        URI sdUri = new URI("http://hl7.org/fhir/StructureDefinition/Patient");
        Mockito.when(sdCfg.getStructureDefinition()).thenReturn(sdUri);
        Mockito.when(sdCfg.getClassName()).thenReturn("Patient");
        Mockito.when(sdCfg.getTargetNamespace()).thenReturn(Optional.of("com.example"));
        Mockito.when(sdCfg.getNestedClasses()).thenReturn(Collections.emptyList());

        Mockito.when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.singletonList(sdCfg));
        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getDefaultNamespace()).thenReturn(Optional.empty());

        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(cfg);

        // Illegal fragment (space is not allowed)
        String illegalFragment = "invalid fragment";

        // --- act & assert ----------------------------------------------------
        try {
            registry.getNestedClassName(sdUri, illegalFragment);
            fail("Expected RuntimeException due to illegal fragment");
        } catch (RuntimeException ex) {
            assertThat(ex.getCause(), instanceOf(URISyntaxException.class));
            assertThat(ex.getMessage(),
                    containsString("Unable to create URI for nested class"));
        }
    }
}
