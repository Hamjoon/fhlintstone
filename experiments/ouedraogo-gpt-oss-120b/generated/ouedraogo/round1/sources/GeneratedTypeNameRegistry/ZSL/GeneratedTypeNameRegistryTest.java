package de.fhlintstone.generator;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;


import com.palantir.javapoet.ClassName;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.net.URI;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class GeneratedTypeNameRegistryTest {

    private GeneratedTypeNameRegistry registry;

    @Mock
    private ProcessConfiguration mockConfig;

    @Mock
    private ValueSetEnumConfiguration mockValueSet;

    @Mock
    private StructureDefinitionClassConfiguration mockStructureDef;

    @Mock
    private StructureDefinitionClassConfiguration.NestedClass mockNestedClass;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        registry = new GeneratedTypeNameRegistry();
    }

    /**
     * Helper to create a simple URI.
     */
    private URI uri(String s) {
        return URI.create(s);
    }

    /**
     * Test that a request for an unknown enum URI returns Optional.empty().
     */
    @Test
    public void testGetEnumName_NotFound() {
        URI unknown = uri("http://example.org/ValueSet/unknown");
        assertFalse(registry.getEnumName(unknown).isPresent());
    }

    /**
     * Test that a request for an unknown class URI returns Optional.empty().
     */
    @Test
    public void testGetClassName_NotFound() {
        URI unknown = uri("http://example.org/StructureDefinition/unknown");
        assertFalse(registry.getClassName(unknown).isPresent());
    }

    /**
     * Test that a request for an unknown nested class returns Optional.empty().
     */
    @Test
    public void testGetNestedClassName_NotFound() {
        URI parent = uri("http://example.org/StructureDefinition/Parent");
        assertFalse(registry.getNestedClassName(parent, "child").isPresent());
    }

    /**
     * Verify that a correctly configured ProcessConfiguration populates enum and class maps,
     * and that nested class URIs are handled.
     */
    @Test
    public void testSetConfiguration_PopulatesMaps() throws Exception {
        // ----- prepare value set configuration -----
        URI vsUri = uri("http://example.org/ValueSet/MyVS");
        when(mockValueSet.getValueSet()).thenReturn(vsUri);
        when(mockValueSet.getEnumName()).thenReturn("MyEnum");
        // No local namespace – rely on global default
        when(mockValueSet.getTargetNamespace()).thenReturn(Optional.empty());

        // ----- prepare structure definition configuration -----
        URI sdUri = uri("http://example.org/StructureDefinition/MySD");
        when(mockStructureDef.getStructureDefinition()).thenReturn(sdUri);
        when(mockStructureDef.getClassName()).thenReturn("MyClass");
        when(mockStructureDef.getTargetNamespace()).thenReturn(Optional.empty());

        // ----- nested class configuration -----
        when(mockNestedClass.getClassName()).thenReturn("Nested");
        when(mockNestedClass.getElementId()).thenReturn("nestedElement");
        List<StructureDefinitionClassConfiguration.NestedClass> nestedList = Collections.singletonList(mockNestedClass);
        when(mockStructureDef.getNestedClasses()).thenReturn(nestedList);

        // ----- global defaults -----
        when(mockConfig.getDefaultNamespace()).thenReturn(Optional.of("com.example"));
        when(mockConfig.getValueSetEnums()).thenReturn(Collections.singletonList(mockValueSet));
        when(mockConfig.getStructureDefinitionClasses()).thenReturn(Collections.singletonList(mockStructureDef));

        // ----- execute setConfiguration -----
        registry.setConfiguration(mockConfig);

        // ----- assertions for enum -----
        Optional<ClassName> enumResult = registry.getEnumName(vsUri);
        assertTrue(enumResult.isPresent());
        ClassName expectedEnum = ClassName.get("com.example", "MyEnum");
        assertEquals(expectedEnum, enumResult.get());

        // ----- assertions for class -----
        Optional<ClassName> classResult = registry.getClassName(sdUri);
        assertTrue(classResult.isPresent());
        ClassName expectedClass = ClassName.get("com.example", "MyClass");
        assertEquals(expectedClass, classResult.get());

        // ----- assertions for nested class -----
        Optional<ClassName> nestedResult = registry.getNestedClassName(sdUri, "nestedElement");
        assertTrue(nestedResult.isPresent());
        ClassName expectedNested = expectedClass.nestedClass("Nested");
        assertEquals(expectedNested, nestedResult.get());
    }

    /**
     * Verify that a missing namespace (both local and global) triggers a GeneratorException.
     */
    @Test
    public void testSetConfiguration_MissingNamespace_Throws() throws Exception {
        // value set with no namespace information
        URI vsUri = uri("http://example.org/ValueSet/NoNS");
        when(mockValueSet.getValueSet()).thenReturn(vsUri);
        when(mockValueSet.getEnumName()).thenReturn("NoNsEnum");
        when(mockValueSet.getTargetNamespace()).thenReturn(Optional.empty());

        // configuration without a default namespace
        when(mockConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(mockConfig.getValueSetEnums()).thenReturn(Collections.singletonList(mockValueSet));
        when(mockConfig.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        try {
            registry.setConfiguration(mockConfig);
            fail("Expected GeneratorException due to missing namespace");
        } catch (GeneratorException ex) {
            assertThat(ex.getMessage(), containsString("target namespace must be specified"));
        }
    }

    /**
     * Verify that an invalid enum name (empty string) results in a GeneratorException.
     */
    @Test
    public void testSetConfiguration_InvalidEnumName_Throws() throws Exception {
        URI vsUri = uri("http://example.org/ValueSet/BadEnum");
        when(mockValueSet.getValueSet()).thenReturn(vsUri);
        when(mockValueSet.getEnumName()).thenReturn(""); // invalid name
        when(mockValueSet.getTargetNamespace()).thenReturn(Optional.of("com.bad"));

        when(mockConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(mockConfig.getValueSetEnums()).thenReturn(Collections.singletonList(mockValueSet));
        when(mockConfig.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        try {
            registry.setConfiguration(mockConfig);
            fail("Expected GeneratorException due to empty enum name");
        } catch (GeneratorException ex) {
            assertThat(ex.getMessage(), containsString("target name must be specified"));
        }
    }

    /**
     * Verify that an invalid Java identifier for a class name triggers a GeneratorException.
     */
    @Test
    public void testSetConfiguration_InvalidClassName_Throws() throws Exception {
        // Structure definition with illegal class name (contains a dash)
        URI sdUri = uri("http://example.org/StructureDefinition/BadClass");
        when(mockStructureDef.getStructureDefinition()).thenReturn(sdUri);
        when(mockStructureDef.getClassName()).thenReturn("Bad-Class");
        when(mockStructureDef.getTargetNamespace()).thenReturn(Optional.of("com.bad"));
        when(mockStructureDef.getNestedClasses()).thenReturn(Collections.emptyList());

        when(mockConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(mockConfig.getValueSetEnums()).thenReturn(Collections.emptyList());
        when(mockConfig.getStructureDefinitionClasses()).thenReturn(Collections.singletonList(mockStructureDef));

        try {
            registry.setConfiguration(mockConfig);
            fail("Expected GeneratorException due to illegal class name");
        } catch (GeneratorException ex) {
            assertThat(ex.getMessage(), containsString("not a valid Java type name"));
        }
    }

    /**
     * Verify that a local namespace overrides the global default.
     */
    @Test
    public void testSetConfiguration_LocalNamespaceOverridesGlobal() throws Exception {
        // Value set with its own namespace
        URI vsUri = uri("http://example.org/ValueSet/LocalNS");
        when(mockValueSet.getValueSet()).thenReturn(vsUri);
        when(mockValueSet.getEnumName()).thenReturn("LocalEnum");
        when(mockValueSet.getTargetNamespace()).thenReturn(Optional.of("com.local"));

        // Global default namespace is different
        when(mockConfig.getDefaultNamespace()).thenReturn(Optional.of("com.global"));
        when(mockConfig.getValueSetEnums()).thenReturn(Collections.singletonList(mockValueSet));
        when(mockConfig.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        registry.setConfiguration(mockConfig);

        Optional<ClassName> result = registry.getEnumName(vsUri);
        assertTrue(result.isPresent());
        ClassName expected = ClassName.get("com.local", "LocalEnum");
        assertEquals(expected, result.get());
    }

    /**
     * Verify that nested URI construction correctly encodes the fragment.
     */
    @Test
    public void testBuildNestedURI_CorrectFragment() throws Exception {
        // Use reflection to invoke the private method buildNestedURI
        java.lang.reflect.Method method = GeneratedTypeNameRegistry.class.getDeclaredMethod("buildNestedURI", URI.class, String.class);
        method.setAccessible(true);

        URI parent = uri("http://example.org/StructureDefinition/Parent");
        String elementId = "childElement";

        URI nestedUri = (URI) method.invoke(registry, parent, elementId);
        // Expected format: same scheme + schemeSpecificPart + fragment = elementId
        assertEquals(parent.getScheme(), nestedUri.getScheme());
        assertEquals(parent.getSchemeSpecificPart(), nestedUri.getSchemeSpecificPart());
        assertEquals(elementId, nestedUri.getFragment());
    }
}
