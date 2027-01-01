
package de.fhlintstone.generator.structuredefinition.code;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.GeneratorException;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

/**
 * Test suite for {@link CodeEmitter}.
 */
public class CodeEmitterTest {

    private static final ClassName CLASS_NAME = ClassName.get("de.fhlintstone.test", "TestResource");
    private static final ClassName BASE_RESOURCE = ClassName.get("org.hl7.fhir.r4.model", "Resource");
    private static final ClassName STRING_TYPE = ClassName.get("org.hl7.fhir.r4.model", "StringType");
    private static final ClassName BASE_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Base");
    private static final ClassName EXTENSION_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Extension");
    private static final String SD_URL = "http://hl7.org/fhir/StructureDefinition/TestResource";
    private static final String EXTENSION_URL = "http://example.com/StructureDefinition/foo";

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private CodeEmitter codeEmitter;

    @Before
    public void setUp() {
        accessorProvider = Mockito.mock(IAccessorProvider.class);
        frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(frameworkTypeLocator.getBaseType()).thenReturn(BASE_TYPE);
        Mockito.when(frameworkTypeLocator.getGenericType())
                .thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Type"));
        Mockito.when(frameworkTypeLocator.getPropertyType())
                .thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Property"));
        Mockito.when(frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);
        Mockito.when(frameworkTypeLocator.getConfigurationType())
                .thenReturn(ClassName.get("de.fhlintstone.config", "Configuration"));
        codeEmitter = new CodeEmitter(accessorProvider, frameworkTypeLocator);
    }

    // ------------------------------------------------------------------
    // construction
    // ------------------------------------------------------------------

    @Test
    public void testConstructorStoresAccessorProvider() throws Throwable {
        final CodeEmitter emitter = new CodeEmitter(accessorProvider, frameworkTypeLocator);
        final Method method = CodeEmitter.class.getDeclaredMethod("getAccessorProvider");
        method.setAccessible(true);
        assertSame(accessorProvider, method.invoke(emitter));
    }

    // ------------------------------------------------------------------
    // generate() - top level class basics
    // ------------------------------------------------------------------

    @Test
    public void testGenerateMinimalTopLevelClass() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();

        codeEmitter.generate(topLevelClass);

        final Path expectedFile = generatedFile(topLevelClass.getOutputPath());
        assertTrue("Generated file " + expectedFile + " does not exist", Files.exists(expectedFile));

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("public class TestResource extends Resource"));
        assertTrue(code.contains("public String fhirType()"));
        assertTrue(code.contains("return \"TestResource\";"));
        assertTrue(code.contains("Representation of the HL7 FHIR StructureDefinition TestResource"));
        assertTrue(code.contains(SD_URL));
        assertFalse(code.contains("addChild"));
        assertFalse(code.contains("copyValues"));
    }

    @Test
    public void testGenerateAbstractTopLevelClass() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.isAbstractClass()).thenReturn(true);
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT, false, false, false);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("public abstract class TestResource"));
        assertFalse(code.contains("public TestResource copy()"));
        assertTrue(code.contains("public TestResource copyValues(TestResource dst)"));
    }

    @Test
    public void testGenerateWithDescription() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.getDescription()).thenReturn(Optional.of("A short description."));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("A short description."));
    }

    @Test
    public void testGenerateWithResourceAnnotation() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("@ResourceDef"));
        assertTrue(code.contains(SD_URL));
    }

    @Test
    public void testGenerateWithDatatypeAnnotation() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("@DatatypeDef"));
        assertTrue(code.contains("TestResource"));
    }

    @Test
    public void testGenerateWithBlockAnnotation() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("@Block"));
    }

    // ------------------------------------------------------------------
    // generate() - nested classes
    // ------------------------------------------------------------------

    @Test
    public void testGenerateNestedClassWithBlockAnnotation() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final INestedClass nestedClass = mockNestedClass("NestedElement", "TestResource.value");
        Mockito.when(nestedClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(nestedClass));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("NestedElement"));
        assertTrue(code.contains("@Block"));
        assertTrue(code.contains("Representation of the element TestResource.value"));
    }

    @Test
    public void testGenerateNestedClassWithDatatypeAnnotation() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final INestedClass nestedClass = mockNestedClass("NestedElement", "TestResource.value");
        Mockito.when(nestedClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(nestedClass));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("@DatatypeDef"));
        assertTrue(code.contains("NestedElement"));
    }

    @Test
    public void testGenerateAbstractNestedClass() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final INestedClass nestedClass = mockNestedClass("NestedElement", "TestResource.value");
        Mockito.when(nestedClass.isAbstractClass()).thenReturn(true);
        Mockito.when(nestedClass.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(nestedClass));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("NestedElement"));
        assertTrue(code.contains("Representation of the element TestResource.value"));
    }

    @Test
    public void testGenerateNestedClassWithResourceAnnotationThrowsException() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final INestedClass nestedClass = mockNestedClass("NestedElement", "TestResource.value");
        Mockito.when(nestedClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(nestedClass));

        try {
            codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for a nested @ResourceDef class");
        } catch (final GeneratorException expected) {
            assertTrue(expected.getMessage().contains("@ResourceDef"));
        }
    }

    // ------------------------------------------------------------------
    // generate() - accessors
    // ------------------------------------------------------------------

    @Test
    public void testGenerateSingleTypeNonRepeatingPrimitiveAttribute() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE, false, false, true);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("private StringType fooBar;"));
        assertTrue(code.contains("Description of fooBar"));
        assertTrue(code.contains("public String getFooBar()"));
        assertTrue(code.contains("getFooBarElement()"));
        assertTrue(code.contains("public boolean hasFooBar()"));
        assertTrue(code.contains("public boolean hasFooBarElement()"));
        assertTrue(code.contains("public TestResource setFooBarElement("));
        assertTrue(code.contains("public TestResource setFooBar(String value)"));
        assertTrue(code.contains("public StringType addFooBarElement()"));
        assertTrue(code.contains("public TestResource addFooBar(String value)"));
        assertTrue(code.contains("public boolean isEmpty()"));
        assertTrue(code.contains("public boolean equalsDeep(Base other)"));
        assertTrue(code.contains("public boolean equalsShallow(Base other)"));
        assertTrue(code.contains("public Base getProperty(int hash, String name, boolean checkValid)"));
        assertTrue(code.contains("public Property getNamedProperty(int hash, String name, boolean checkValid)"));
        assertTrue(code.contains("public String[] getTypesForProperty(int hash, String name)"));
        assertTrue(code.contains("public Base makeProperty(int hash, String name)"));
        assertTrue(code.contains("protected void listChildren("));
        assertTrue(code.contains("public Base setProperty(int hash, String name, Base value)"));
        assertTrue(code.contains("public Base setProperty(String name, Base value)"));
        assertTrue(code.contains("public void removeChild(String name, Base value)"));
        assertTrue(code.contains("public Base addChild(String name)"));
    }

    @Test
    public void testGenerateSingleTypeNonRepeatingElementAttribute() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT, false, false, false);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("private Base fooBar;"));
        assertTrue(code.contains("public Base getFooBar()"));
        assertTrue(code.contains("public boolean hasFooBar()"));
        assertTrue(code.contains("public TestResource setFooBar(Base value)"));
        assertFalse(code.contains("addFooBar"));
    }

    @Test
    public void testGenerateSingleTypeRepeatingPrimitiveAttribute() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE, false, true, true);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("private List<StringType> fooBar;"));
        assertTrue(code.contains("public StringType addFooBarElement()"));
        assertTrue(code.contains("public TestResource addFooBar(String value)"));
        assertTrue(code.contains("public List<StringType> getFooBar()"));
        assertTrue(code.contains("public StringType getFooBarFirstRep()"));
        assertTrue(code.contains("public boolean hasFooBar()"));
        assertTrue(code.contains("public TestResource setFooBar(List<StringType> value)"));
    }

    @Test
    public void testGenerateSingleTypeRepeatingElementAttribute() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT, false, true, false);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("private List<Base> fooBar;"));
        assertTrue(code.contains("public Base addFooBar()"));
        assertTrue(code.contains("public TestResource addFooBar(Base value)"));
        assertTrue(code.contains("public List<Base> getFooBar()"));
        assertTrue(code.contains("public Base getFooBarFirstRep()"));
        assertTrue(code.contains("public boolean hasFooBar()"));
        assertTrue(code.contains("public TestResource setFooBar(List<Base> value)"));
    }

    @Test
    public void testGenerateMultiTypeNonRepeatingAttribute() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.MULTI_TYPE_NON_REPEATING, true, false, false);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("private Base fooBar;"));
        assertTrue(code.contains("public Type getFooBar()"));
        assertTrue(code.contains("public StringType getFooBarString()"));
        assertTrue(code.contains("public boolean hasFooBar()"));
        assertTrue(code.contains("public boolean hasFooBarString()"));
        assertTrue(code.contains("public TestResource setFooBar(Base value)"));
        assertTrue(code.contains("public TestResource setFooBar(StringType value)"));
        assertTrue(code.contains("fooBarString"));
    }

    @Test
    public void testGenerateMultiTypeRepeatingAttribute() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.MULTI_TYPE_REPEATING, true, true, false);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("private List<Base> fooBar;"));
        assertTrue(code.contains("public Base addFooBarString()"));
        assertTrue(code.contains("public TestResource addFooBar(StringType value)"));
        assertTrue(code.contains("public List<Base> getFooBar()"));
        assertTrue(code.contains("public boolean hasFooBar()"));
        assertTrue(code.contains("public TestResource setFooBar(List<Base> value)"));
    }

    @Test
    public void testGenerateMultiTypeRepeatingAttributeWithoutTypeCodeThrowsException() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.MULTI_TYPE_REPEATING, true, true, false);
        Mockito.when(attribute.getModelTypes())
                .thenReturn(ImmutableList.of(mockModelType(null, STRING_TYPE)));
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        try {
            codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for a model type without type code");
        } catch (final GeneratorException expected) {
            assertTrue(expected.getMessage().contains("without a type code"));
        }
    }

    @Test
    public void testGenerateMultiTypeAttributeWithNonClassModelTypeThrowsException() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.MULTI_TYPE_NON_REPEATING, true, false, false);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(
                mockModelType("string", ParameterizedTypeName.get(ClassName.get(List.class), STRING_TYPE))));
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        try {
            codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for a model type that is not a class");
        } catch (final GeneratorException expected) {
            assertTrue(expected.getMessage().contains("Model type must refer to a class"));
        }
    }

    // ------------------------------------------------------------------
    // generate() - extensions
    // ------------------------------------------------------------------

    @Test
    public void testGenerateExtensionMethods() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE, false, false, true);
        Mockito.when(attribute.isExtension()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.of(EXTENSION_URL));
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("public List<Extension> getExtension()"));
        assertTrue(code.contains(EXTENSION_URL));
        assertTrue(code.contains("public boolean hasExtension()"));
        assertTrue(code.contains("hasExtension |= this.hasFooBar();"));
        assertFalse(code.contains("getModifierExtension()"));
    }

    @Test
    public void testGenerateRepeatingExtensionMethods() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT, false, true, false);
        Mockito.when(attribute.isExtension()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.of(EXTENSION_URL));
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("public List<Extension> getExtension()"));
        assertTrue(code.contains("for(var value: fooBar)"));
    }

    @Test
    public void testGenerateModifierExtensionMethods() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE, false, false, true);
        Mockito.when(attribute.isModifierExtension()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.of(EXTENSION_URL));
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("public List<Extension> getModifierExtension()"));
        assertTrue(code.contains("public boolean hasModifierExtension()"));
        assertTrue(code.contains("hasExtension |= this.hasFooBar();"));
        assertFalse(code.contains("public List<Extension> getExtension()"));
    }

    @Test
    public void testGenerateExtensionWithoutUrlThrowsException() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE, false, false, true);
        Mockito.when(attribute.isExtension()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        try {
            codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for an extension without URL");
        } catch (final GeneratorException expected) {
            assertTrue(expected.getMessage().contains("does not provide an extension URL"));
        }
    }

    @Test
    public void testGeneratePrimitiveDerivedClassWithoutExtensions() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE, false, false, true);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertFalse(code.contains("getExtension()"));
        assertFalse(code.contains("hasModifierExtension()"));
    }

    // ------------------------------------------------------------------
    // generate() - fixed value rules / factory method
    // ------------------------------------------------------------------

    @Test
    public void testGenerateFactoryMethodForSimpleFixedValueRule() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IFixedValueRule rule = mockFixedValueRule(
                "TestResource.status", "status", Optional.empty(),
                ClassName.get("org.hl7.fhir.r4.model", "Enumeration"),
                Optional.of("active"), false);
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of(rule));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("public static TestResource create()"));
        assertTrue(code.contains("final var _result = new TestResource();"));
        assertTrue(code.contains("final var status = new Enumeration(\"active\");"));
        assertTrue(code.contains("_result.setProperty(\"status\", status);"));
        assertTrue(code.contains("return _result;"));
        assertTrue(code.contains("<li>TestResource.status = active</li>"));
    }

    @Test
    public void testGenerateFactoryMethodForLiteralFixedValueRule() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IFixedValueRule rule = mockFixedValueRule(
                "TestResource.status", "status", Optional.empty(),
                ClassName.get("org.hl7.fhir.r4.model", "Enumeration"),
                Optional.of("active"), true);
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of(rule));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("final var status = new Enumeration(active);"));
        assertTrue(code.contains("<li>TestResource.status = active</li>"));
    }

    @Test
    public void testGenerateFactoryMethodForNestedFixedValueRule() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IFixedValueRule child = mockFixedValueRule(
                "TestResource.subject.reference", "reference", Optional.empty(),
                STRING_TYPE, Optional.of("Patient/1"), false);
        final IFixedValueRule parent = mockFixedValueRule(
                "TestResource.subject", "subject", Optional.of("subject"),
                ClassName.get("org.hl7.fhir.r4.model", "Reference"),
                Optional.empty(), false);
        Mockito.when(parent.getProperties()).thenReturn(ImmutableList.of(child));
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of(parent));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("final var subject = new Reference();"));
        assertTrue(code.contains("final var reference = new StringType(\"Patient/1\");"));
        assertTrue(code.contains("subject.setProperty(\"reference\", reference);"));
        assertTrue(code.contains("subject.setProperty(\"subject\", subject);"));
        assertTrue(code.contains("<li>TestResource.subject.reference = Patient/1</li>"));
    }

    @Test
    public void testGenerateFactoryMethodForMultiTypePropertyName() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final IFixedValueRule rule = mockFixedValueRule(
                "TestResource.valueString", "value[x]", Optional.empty(),
                STRING_TYPE, Optional.of("abc"), false);
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of(rule));

        codeEmitter.generate(topLevelClass);

        final String code = readGeneratedCode(topLevelClass.getOutputPath());
        assertTrue(code.contains("final var valueString = new StringType(\"abc\");"));
        assertTrue(code.contains("_result.setProperty(\"value[x]\", valueString);"));
    }

    // ------------------------------------------------------------------
    // generate() - error handling
    // ------------------------------------------------------------------

    @Test
    public void testGenerateFailsWhenOutputPathIsUnusable() throws Exception {
        final ITopLevelClass topLevelClass = mockTopLevelClass();
        final File blockingFile = temporaryFolder.newFile("blocking.txt");
        Mockito.when(topLevelClass.getOutputPath()).thenReturn(blockingFile.getAbsolutePath() + "/subdir");

        try {
            codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for an unusable output path");
        } catch (final GeneratorException expected) {
            assertTrue(expected.getMessage().contains("Unable to write generated implementation"));
        }
    }

    // ------------------------------------------------------------------
    // internal helper methods (accessed via reflection)
    // ------------------------------------------------------------------

    @Test
    public void testGetFormatStringForSingleValues() throws Throwable {
        final Class<?>[] parameterTypes = new Class<?>[] { Object.class };

        assertEquals("$S", invokePrivate(codeEmitter, "getFormatString", parameterTypes,
                new Object[] { "some text" }));
        assertEquals("$T.class", invokePrivate(codeEmitter, "getFormatString", parameterTypes,
                new Object[] { STRING_TYPE }));
        assertEquals("$L", invokePrivate(codeEmitter, "getFormatString", parameterTypes,
                new Object[] { Integer.valueOf(42) }));
    }

    @Test
    public void testGetFormatStringForArrays() throws Throwable {
        final Class<?>[] parameterTypes = new Class<?>[] { Object[].class };

        assertEquals("{ $S, $S }", invokePrivate(codeEmitter, "getFormatString", parameterTypes,
                new Object[] { new String[] { "a", "b" } }));
        assertEquals("{ $T.class, $T.class }", invokePrivate(codeEmitter, "getFormatString", parameterTypes,
                new Object[] { new TypeName[] { STRING_TYPE, BASE_TYPE } }));
        assertEquals("{ $L }", invokePrivate(codeEmitter, "getFormatString", parameterTypes,
                new Object[] { new Integer[] { Integer.valueOf(7) } }));
        assertEquals("{  }", invokePrivate(codeEmitter, "getFormatString", parameterTypes,
                new Object[] { new Object[0] }));
    }

    @Test
    public void testGetMethodName() throws Throwable {
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE, false, false, true);
        final Class<?>[] twoTypes = new Class<?>[] { String.class, IClassAttribute.class };
        final Class<?>[] threeTypes = new Class<?>[] { String.class, IClassAttribute.class, String.class };

        assertEquals("getFooBar", invokePrivate(codeEmitter, "getMethodName", twoTypes,
                new Object[] { "get", attribute }));
        assertEquals("hasFooBarElement", invokePrivate(codeEmitter, "getMethodName", threeTypes,
                new Object[] { "has", attribute, "Element" }));
        assertEquals("setFooBar", invokePrivate(codeEmitter, "getMethodName", twoTypes,
                new Object[] { "SET", attribute }));

        final IClassAttribute otherAttribute = mockAttribute("value", "value",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT, false, false, false);
        assertEquals("getValue", invokePrivate(codeEmitter, "getMethodName", twoTypes,
                new Object[] { "get", otherAttribute }));
    }

    @Test
    public void testGetAdderAndGetterNames() throws Throwable {
        final Class<?>[] attributeType = new Class<?>[] { IClassAttribute.class };

        final IClassAttribute primitiveAttribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE, false, true, true);
        assertEquals("addFooBarElement", invokePrivate(codeEmitter, "getAdderForNewSingleTypeName", attributeType,
                new Object[] { primitiveAttribute }));
        assertEquals("getFooBarElement", invokePrivate(codeEmitter, "getGetterForSingleElementTypeName", attributeType,
                new Object[] { primitiveAttribute }));
        assertEquals("getFooBar", invokePrivate(codeEmitter, "getGetterForGenericMultiTypeName", attributeType,
                new Object[] { primitiveAttribute }));

        final IClassAttribute elementAttribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT, false, true, false);
        assertEquals("addFooBar", invokePrivate(codeEmitter, "getAdderForNewSingleTypeName", attributeType,
                new Object[] { elementAttribute }));
        assertEquals("getFooBar", invokePrivate(codeEmitter, "getGetterForSingleElementTypeName", attributeType,
                new Object[] { elementAttribute }));
    }

    @Test
    public void testGetMappedModelType() throws Throwable {
        final Class<?>[] parameterTypes = new Class<?>[] { IMappedType.class };

        assertEquals(STRING_TYPE, invokePrivate(codeEmitter, "getMappedModelType", parameterTypes,
                new Object[] { mockModelType("string", STRING_TYPE) }));

        try {
            invokePrivate(codeEmitter, "getMappedModelType", parameterTypes,
                    new Object[] { mockModelType("string", null) });
            fail("Expected a GeneratorException for an unmapped model type");
        } catch (final GeneratorException expected) {
            assertTrue(expected.getMessage().contains("must have been mapped to a Java type"));
        }
    }

    @Test
    public void testGetAdderForNewMultiTypeName() throws Throwable {
        final Class<?>[] parameterTypes = new Class<?>[] { IClassAttribute.class, IMappedType.class };
        final IClassAttribute attribute = mockAttribute("fooBar", "fooBar",
                AccessorGenerationMode.MULTI_TYPE_REPEATING, true, true, false);

        assertEquals("addFooBarString", invokePrivate(codeEmitter, "getAdderForNewMultiTypeName", parameterTypes,
                new Object[] { attribute, mockModelType("string", STRING_TYPE) }));

        try {
            invokePrivate(codeEmitter, "getAdderForNewMultiTypeName", parameterTypes,
                    new Object[] { attribute, mockModelType(null, STRING_TYPE) });
            fail("Expected a GeneratorException for a model type without type code");
        } catch (final GeneratorException expected) {
            assertTrue(expected.getMessage().contains("without a type code"));
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private Object invokePrivate(CodeEmitter emitter, String methodName, Class<?>[] parameterTypes, Object[] arguments)
            throws Throwable {
        final Method method = CodeEmitter.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return method.invoke(emitter, arguments);
        } catch (final InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private Path generatedFile(String outputPath) {
        return Path.of(outputPath, "de", "fhlintstone", "test", "TestResource.java");
    }

    private String readGeneratedCode(String outputPath) throws IOException {
        final Path file = generatedFile(outputPath);
        assertTrue("Generated file " + file + " does not exist", Files.exists(file));
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    private ITopLevelClass mockTopLevelClass() {
        final ITopLevelClass topLevelClass = Mockito.mock(ITopLevelClass.class);
        Mockito.when(topLevelClass.getClassName()).thenReturn(CLASS_NAME);
        Mockito.when(topLevelClass.getSuperclassName()).thenReturn(BASE_RESOURCE);
        Mockito.when(topLevelClass.isAbstractClass()).thenReturn(false);
        Mockito.when(topLevelClass.getStructureDefinitionName()).thenReturn("TestResource");
        Mockito.when(topLevelClass.getStructureDefinitionURL()).thenReturn(SD_URL);
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(false);
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getDescription()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getOutputPath()).thenReturn(temporaryFolder.getRoot().getAbsolutePath());
        return topLevelClass;
    }

    private INestedClass mockNestedClass(String simpleName, String elementId) {
        final INestedClass nestedClass = Mockito.mock(INestedClass.class);
        Mockito.when(nestedClass.getClassName()).thenReturn(ClassName.get("de.fhlintstone.test", simpleName));
        Mockito.when(nestedClass.getSuperclassName()).thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Element"));
        Mockito.when(nestedClass.isAbstractClass()).thenReturn(false);
        Mockito.when(nestedClass.getStructureDefinitionName()).thenReturn(simpleName);
        Mockito.when(nestedClass.getStructureDefinitionURL()).thenReturn(SD_URL + "/" + simpleName);
        Mockito.when(nestedClass.isDerivedFromPrimitiveType()).thenReturn(false);
        Mockito.when(nestedClass.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(nestedClass.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(nestedClass.getFixedValueRules()).thenReturn(ImmutableList.of());
        Mockito.when(nestedClass.getElementId()).thenReturn(elementId);
        return nestedClass;
    }

    private IClassAttribute mockAttribute(
            String name,
            String fhirName,
            AccessorGenerationMode mode,
            boolean multiType,
            boolean repeating,
            boolean primitive) {
        final IClassAttribute attribute = Mockito.mock(IClassAttribute.class);
        final TypeName attributeType = primitive ? STRING_TYPE : BASE_TYPE;
        final TypeName actualType = repeating
                ? ParameterizedTypeName.get(ClassName.get(List.class), attributeType)
                : attributeType;
        final Optional<TypeName> primitiveType = primitive
                ? Optional.of(ClassName.get(String.class))
                : Optional.empty();

        Mockito.when(attribute.getName()).thenReturn(name);
        Mockito.when(attribute.getFhirName()).thenReturn(fhirName);
        Mockito.when(attribute.getElementId()).thenReturn("TestResource." + fhirName);
        Mockito.when(attribute.getDescription()).thenReturn(Optional.of("Description of " + fhirName));
        Mockito.when(attribute.getAttributeType()).thenReturn(attributeType);
        Mockito.when(attribute.getActualType()).thenReturn(actualType);
        Mockito.when(attribute.getCreationType()).thenReturn(ClassName.get(ArrayList.class));
        Mockito.when(attribute.getPrimitiveType()).thenReturn(primitiveType);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(mockModelType("string", STRING_TYPE)));
        Mockito.when(attribute.getPropertyTypes()).thenReturn(ImmutableList.of("string"));
        Mockito.when(attribute.getBaseCastingMethod()).thenReturn(Optional.empty());
        Mockito.when(attribute.isMultiType()).thenReturn(multiType);
        Mockito.when(attribute.isRepeating()).thenReturn(repeating);
        Mockito.when(attribute.getAccessorGenerationMode()).thenReturn(mode);
        Mockito.when(attribute.getMin()).thenReturn(0);
        Mockito.when(attribute.getMax()).thenReturn(repeating ? -1 : 1);
        Mockito.when(attribute.isDerivedFromPrimitiveType()).thenReturn(primitive);
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.of("Definition of " + fhirName));
        Mockito.when(attribute.getAnnotations()).thenReturn(ImmutableList.of());
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifierExtension()).thenReturn(false);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        return attribute;
    }

    private IMappedType mockModelType(String typeCode, TypeName type) {
        final IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getTypeCode()).thenReturn(Optional.ofNullable(typeCode));
        Mockito.when(mappedType.getType()).thenReturn(Optional.ofNullable(type));
        Mockito.when(mappedType.getFrameworkType()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getPreferredType()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getProfile()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getProfileURI()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getTypeCodeURI()).thenReturn(Optional.empty());
        return mappedType;
    }

    private IFixedValueRule mockFixedValueRule(
            String path,
            String propertyName,
            Optional<String> prefix,
            TypeName propertyType,
            Optional<String> value,
            boolean literal) {
        final IFixedValueRule rule = Mockito.mock(IFixedValueRule.class);
        Mockito.when(rule.getPath()).thenReturn(path);
        Mockito.when(rule.getPropertyName()).thenReturn(propertyName);
        Mockito.when(rule.getPrefix()).thenReturn(prefix);
        Mockito.when(rule.getPropertyType()).thenReturn(propertyType);
        Mockito.when(rule.getValue()).thenReturn(value);
        Mockito.when(rule.isLiteral()).thenReturn(literal);
        Mockito.when(rule.getProperties()).thenReturn(ImmutableList.of());
        return rule;
    }
}

