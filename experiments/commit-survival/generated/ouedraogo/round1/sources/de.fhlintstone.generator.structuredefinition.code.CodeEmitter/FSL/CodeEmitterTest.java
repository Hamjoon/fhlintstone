
package de.fhlintstone.generator.structuredefinition.code;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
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
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

/**
 * Tests for {@link CodeEmitter}.
 */
public class CodeEmitterTest {

    private static final ClassName BASE_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Base");
    private static final ClassName STRING_TYPE = ClassName.get("org.hl7.fhir.r4.model", "StringType");
    private static final ClassName URI_TYPE = ClassName.get("org.hl7.fhir.r4.model", "UriType");
    private static final ClassName CODE_TYPE = ClassName.get("org.hl7.fhir.r4.model", "CodeType");
    private static final ClassName TYPE_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Type");
    private static final ClassName EXTENSION_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Extension");
    private static final ClassName JAVA_STRING = ClassName.get("java.lang", "String");

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    private IFrameworkTypeLocator frameworkTypeLocator;

    private CodeEmitter emitter;

    @Before
    public void setUp() {
        frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(frameworkTypeLocator.getConfigurationType())
                .thenReturn(ClassName.get("ca.uhn.fhir.context", "FhirContext"));
        Mockito.when(frameworkTypeLocator.getBaseType()).thenReturn(BASE_TYPE);
        Mockito.when(frameworkTypeLocator.getGenericType()).thenReturn(TYPE_TYPE);
        Mockito.when(frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);
        Mockito.when(frameworkTypeLocator.getPropertyType())
                .thenReturn(ClassName.get("org.hl7.fhir.r4.model", "Property"));
        emitter = new CodeEmitter(Mockito.mock(IAccessorProvider.class), frameworkTypeLocator);
    }

    // ------------------------------------------------------------------
    // construction
    // ------------------------------------------------------------------

    @Test
    public void testConstructorStoresDependencies() throws Exception {
        IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        CodeEmitter codeEmitter = new CodeEmitter(accessorProvider, frameworkTypeLocator);

        assertTrue(codeEmitter instanceof ICodeEmitter);

        Field providerField = CodeEmitter.class.getDeclaredField("accessorProvider");
        providerField.setAccessible(true);
        assertSame(accessorProvider, providerField.get(codeEmitter));

        Field locatorField = CodeEmitter.class.getDeclaredField("frameworkTypeLocator");
        locatorField.setAccessible(true);
        assertSame(frameworkTypeLocator, locatorField.get(codeEmitter));
    }

    // ------------------------------------------------------------------
    // getFormatString(Object)
    // ------------------------------------------------------------------

    @Test
    public void testGetFormatStringForObject() throws Exception {
        assertEquals("$S", invoke("getFormatString", new Class<?>[] { Object.class }, "hello"));
        assertEquals("$T.class", invoke("getFormatString", new Class<?>[] { Object.class }, STRING_TYPE));
        assertEquals("$L", invoke("getFormatString", new Class<?>[] { Object.class }, Integer.valueOf(42)));
        assertEquals("$L", invoke("getFormatString", new Class<?>[] { Object.class }, Boolean.TRUE));
        assertEquals("$L", invoke("getFormatString", new Class<?>[] { Object.class }, (Object) null));
    }

    // ------------------------------------------------------------------
    // getFormatString(Object[])
    // ------------------------------------------------------------------

    @Test
    public void testGetFormatStringForObjectArray() throws Exception {
        assertEquals("{ $S, $S }",
                invoke("getFormatString", new Class<?>[] { Object[].class }, new String[] { "a", "b" }));
        assertEquals("{ $T.class }",
                invoke("getFormatString", new Class<?>[] { Object[].class }, new TypeName[] { STRING_TYPE }));
        assertEquals("{ $L, $L }",
                invoke("getFormatString", new Class<?>[] { Object[].class }, new int[] { 1, 2 }));
        assertEquals("{  }",
                invoke("getFormatString", new Class<?>[] { Object[].class }, new String[0]));
    }

    @Test
    public void testGetFormatStringForNullArrayFails() throws Exception {
        try {
            invoke("getFormatString", new Class<?>[] { Object[].class }, (Object) null);
            fail("expected a NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // method name helpers
    // ------------------------------------------------------------------

    @Test
    public void testGetMethodName() throws Exception {
        IClassAttribute attribute = newAttribute("fooBar");
        assertEquals("getFooBar", invoke("getMethodName",
                new Class<?>[] { String.class, IClassAttribute.class }, "get", attribute));
        assertEquals("setFooBar", invoke("getMethodName",
                new Class<?>[] { String.class, IClassAttribute.class }, "set", attribute));
        assertEquals("hasFooBar", invoke("getMethodName",
                new Class<?>[] { String.class, IClassAttribute.class }, "has", attribute));

        IClassAttribute alreadyUpper = newAttribute("Foo");
        assertEquals("getFoo", invoke("getMethodName",
                new Class<?>[] { String.class, IClassAttribute.class }, "get", alreadyUpper));
    }

    @Test
    public void testGetMethodNameWithSuffix() throws Exception {
        IClassAttribute attribute = newAttribute("fooBar");
        assertEquals("getFooBarElement", invoke("getMethodName",
                new Class<?>[] { String.class, IClassAttribute.class, String.class }, "get", attribute, "Element"));
        assertEquals("hasFooBarFirstRep", invoke("getMethodName",
                new Class<?>[] { String.class, IClassAttribute.class, String.class }, "has", attribute, "FirstRep"));

        IClassAttribute alreadyUpper = newAttribute("Foo");
        assertEquals("setFooElement", invoke("getMethodName",
                new Class<?>[] { String.class, IClassAttribute.class, String.class }, "set", alreadyUpper, "element"));
    }

    @Test
    public void testGetAdderForNewSingleTypeName() throws Exception {
        IClassAttribute elementAttribute = newAttribute("fooBar");
        assertEquals("addFooBar", invoke("getAdderForNewSingleTypeName",
                new Class<?>[] { IClassAttribute.class }, elementAttribute));

        IClassAttribute primitiveAttribute = newAttribute("fooBar");
        Mockito.when(primitiveAttribute.getPrimitiveType()).thenReturn(Optional.<TypeName>of(JAVA_STRING));
        assertEquals("addFooBarElement", invoke("getAdderForNewSingleTypeName",
                new Class<?>[] { IClassAttribute.class }, primitiveAttribute));
    }

    @Test
    public void testGetGetterForSingleElementTypeName() throws Exception {
        IClassAttribute elementAttribute = newAttribute("fooBar");
        assertEquals("getFooBar", invoke("getGetterForSingleElementTypeName",
                new Class<?>[] { IClassAttribute.class }, elementAttribute));

        IClassAttribute primitiveAttribute = newAttribute("fooBar");
        Mockito.when(primitiveAttribute.getPrimitiveType()).thenReturn(Optional.<TypeName>of(JAVA_STRING));
        assertEquals("getFooBarElement", invoke("getGetterForSingleElementTypeName",
                new Class<?>[] { IClassAttribute.class }, primitiveAttribute));
    }

    @Test
    public void testGetGetterForGenericMultiTypeName() throws Exception {
        assertEquals("getFooBar", invoke("getGetterForGenericMultiTypeName",
                new Class<?>[] { IClassAttribute.class }, newAttribute("fooBar")));
    }

    @Test
    public void testGetAdderForNewMultiTypeName() throws Exception {
        IClassAttribute attribute = newAttribute("fooBar");
        IMappedType mappedType = newMappedType("string", STRING_TYPE);
        assertEquals("addFooBarString", invoke("getAdderForNewMultiTypeName",
                new Class<?>[] { IClassAttribute.class, IMappedType.class }, attribute, mappedType));
    }

    @Test
    public void testGetAdderForNewMultiTypeNameWithoutTypeCodeFails() throws Exception {
        IClassAttribute attribute = newAttribute("fooBar");
        IMappedType mappedType = newMappedType(null, STRING_TYPE);
        try {
            invoke("getAdderForNewMultiTypeName",
                    new Class<?>[] { IClassAttribute.class, IMappedType.class }, attribute, mappedType);
            fail("expected a GeneratorException");
        } catch (GeneratorException expected) {
            assertTrue(expected.getMessage().contains("without a type code"));
        }
    }

    @Test
    public void testGetMappedModelType() throws Exception {
        assertEquals(STRING_TYPE, invoke("getMappedModelType",
                new Class<?>[] { IMappedType.class }, newMappedType("string", STRING_TYPE)));
    }

    @Test
    public void testGetMappedModelTypeWithoutTypeFails() throws Exception {
        IMappedType mappedType = newMappedType("string", null);
        try {
            invoke("getMappedModelType", new Class<?>[] { IMappedType.class }, mappedType);
            fail("expected a GeneratorException");
        } catch (GeneratorException expected) {
            assertTrue(expected.getMessage().contains("must have been mapped"));
        }
    }

    // ------------------------------------------------------------------
    // generate() - basic cases
    // ------------------------------------------------------------------

    @Test
    public void testGenerateClassWithoutAttributes() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("public class Sample"));
        assertTrue(code.contains("fhirType"));
        assertTrue(code.contains("\"Sample\""));
        assertTrue(code.contains("@Generated"));
        assertFalse(code.contains("@ResourceDef"));
        assertFalse(code.contains("@DatatypeDef"));
        assertFalse(code.contains("copy"));
    }

    @Test
    public void testGenerateClassWithDescriptionAndAbstractFlag() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        Mockito.when(topLevelClass.getDescription()).thenReturn(Optional.of("A very special class."));
        Mockito.when(topLevelClass.isAbstractClass()).thenReturn(true);

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("A very special class."));
        assertTrue(code.contains("public abstract class Sample"));
        assertFalse(code.contains("copy"));
    }

    @Test
    public void testGenerateClassWithResourceAnnotation() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("@ResourceDef"));
        assertTrue(code.contains("http://example.org/StructureDefinition/Sample"));
    }

    @Test
    public void testGenerateClassWithDatatypeAnnotation() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("@DatatypeDef"));
        assertTrue(code.contains("Sample"));
    }

    @Test
    public void testGenerateClassWithBlockAnnotation() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("@Block"));
    }

    // ------------------------------------------------------------------
    // generate() - attributes / accessors
    // ------------------------------------------------------------------

    @Test
    public void testGenerateWithSingleNonRepeatingElementAttribute() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        IClassAttribute attribute = newAttribute("fooBar");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("getFooBar()"));
        assertTrue(code.contains("hasFooBar()"));
        assertTrue(code.contains("setFooBar("));
        assertTrue(code.contains("addChild"));
        assertTrue(code.contains("removeChild"));
        assertTrue(code.contains("copyValues"));
        assertTrue(code.contains("equalsDeep"));
        assertTrue(code.contains("equalsShallow"));
        assertTrue(code.contains("isEmpty"));
        assertTrue(code.contains("getNamedProperty"));
        assertTrue(code.contains("getProperty"));
        assertTrue(code.contains("getTypesForProperty"));
        assertTrue(code.contains("listChildren"));
        assertTrue(code.contains("makeProperty"));
        assertTrue(code.contains("setProperty"));
    }

    @Test
    public void testGenerateWithSingleNonRepeatingPrimitiveAttribute() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        IClassAttribute attribute = newAttribute("fooBar");
        makePrimitive(attribute);
        Mockito.when(attribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("getFooBarElement()"));
        assertTrue(code.contains("hasFooBarElement()"));
        assertTrue(code.contains("setFooBarElement("));
    }

    @Test
    public void testGenerateWithSingleRepeatingElementAttribute() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        IClassAttribute attribute = newAttribute("fooBar");
        makeRepeating(attribute);
        Mockito.when(attribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("getFooBarFirstRep()"));
        assertTrue(code.contains("addFooBar("));
        assertTrue(code.contains("hasFooBar()"));
    }

    @Test
    public void testGenerateWithSingleRepeatingPrimitiveAttribute() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        IClassAttribute attribute = newAttribute("fooBar");
        makePrimitive(attribute);
        makeRepeating(attribute);
        Mockito.when(attribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("addFooBarElement()"));
        assertTrue(code.contains("getFooBarFirstRep()"));
    }

    @Test
    public void testGenerateWithMultiTypeNonRepeatingAttribute() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        IClassAttribute attribute = newAttribute("fooBar");
        makeMultiType(attribute,
                newMappedType("string", STRING_TYPE),
                newMappedType("uri", URI_TYPE));
        Mockito.when(attribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("getFooBarString()"));
        assertTrue(code.contains("getFooBarUri()"));
        assertTrue(code.contains("hasFooBarString()"));
        assertTrue(code.contains("hasFooBarUri()"));
        assertTrue(code.contains("setFooBar("));
    }

    @Test
    public void testGenerateWithMultiTypeRepeatingAttribute() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        IClassAttribute attribute = newAttribute("fooBar");
        makeMultiType(attribute,
                newMappedType("string", STRING_TYPE),
                newMappedType("uri", URI_TYPE));
        makeRepeating(attribute);
        Mockito.when(attribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.MULTI_TYPE_REPEATING);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(attribute));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("addFooBarString()"));
        assertTrue(code.contains("addFooBarUri()"));
        assertTrue(code.contains("getFooBar()"));
        assertTrue(code.contains("hasFooBar()"));
    }

    @Test
    public void testGenerateExtensionMethodsForPrimitiveDerivedClass() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);

        IClassAttribute extension = newAttribute("fooBar");
        Mockito.when(extension.isExtension()).thenReturn(true);
        Mockito.when(extension.getExtensionUrl()).thenReturn(Optional.of("http://example.org/ext/fooBar"));

        IClassAttribute modifierExtension = newAttribute("bazQuux");
        Mockito.when(modifierExtension.isModifierExtension()).thenReturn(true);
        Mockito.when(modifierExtension.getExtensionUrl())
                .thenReturn(Optional.of("http://example.org/ext/bazQuux"));

        Mockito.when(topLevelClass.getAttributes())
                .thenReturn(ImmutableList.of(extension, modifierExtension));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("getExtension()"));
        assertTrue(code.contains("hasExtension()"));
        assertTrue(code.contains("http://example.org/ext/fooBar"));
        assertTrue(code.contains("getModifierExtension()"));
        assertTrue(code.contains("hasModifierExtension()"));
        assertTrue(code.contains("http://example.org/ext/bazQuux"));
    }

    // ------------------------------------------------------------------
    // generate() - fixed value rules
    // ------------------------------------------------------------------

    @Test
    public void testGenerateWithFixedValueRules() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");

        IFixedValueRule literalRule = Mockito.mock(IFixedValueRule.class);
        Mockito.when(literalRule.getPath()).thenReturn("Sample.status");
        Mockito.when(literalRule.getPropertyName()).thenReturn("status");
        Mockito.when(literalRule.getPrefix()).thenReturn(Optional.empty());
        Mockito.when(literalRule.getPropertyType()).thenReturn(CODE_TYPE);
        Mockito.when(literalRule.getValue()).thenReturn(Optional.of("active"));
        Mockito.when(literalRule.isLiteral()).thenReturn(true);
        Mockito.when(literalRule.getProperties()).thenReturn(ImmutableList.of());

        IFixedValueRule childRule = Mockito.mock(IFixedValueRule.class);
        Mockito.when(childRule.getPath()).thenReturn("Sample.extension.url");
        Mockito.when(childRule.getPropertyName()).thenReturn("url");
        Mockito.when(childRule.getPrefix()).thenReturn(Optional.of("extension"));
        Mockito.when(childRule.getPropertyType()).thenReturn(URI_TYPE);
        Mockito.when(childRule.getValue()).thenReturn(Optional.of("http://example.org"));
        Mockito.when(childRule.isLiteral()).thenReturn(false);
        Mockito.when(childRule.getProperties()).thenReturn(ImmutableList.of());

        IFixedValueRule parentRule = Mockito.mock(IFixedValueRule.class);
        Mockito.when(parentRule.getPath()).thenReturn("Sample.extension");
        Mockito.when(parentRule.getPropertyName()).thenReturn("extension");
        Mockito.when(parentRule.getPrefix()).thenReturn(Optional.empty());
        Mockito.when(parentRule.getPropertyType()).thenReturn(EXTENSION_TYPE);
        Mockito.when(parentRule.getValue()).thenReturn(Optional.empty());
        Mockito.when(parentRule.isLiteral()).thenReturn(false);
        Mockito.when(parentRule.getProperties()).thenReturn(ImmutableList.of(childRule));

        Mockito.when(topLevelClass.getFixedValueRules())
                .thenReturn(ImmutableList.of(literalRule, parentRule));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("public static Sample create()"));
        assertTrue(code.contains("new CodeType(active)"));
        assertTrue(code.contains("setProperty(\"status\", status)"));
        assertTrue(code.contains("new Extension(\"http://example.org\")"));
        assertTrue(code.contains("setProperty(\"url\", extension_url)"));
        assertTrue(code.contains("setProperty(\"extension\", extension)"));
    }

    // ------------------------------------------------------------------
    // generate() - nested classes
    // ------------------------------------------------------------------

    @Test
    public void testGenerateWithNestedClasses() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");

        INestedClass datatypeNested = newNestedClass("NestedDatatype", "Sample.nestedDatatype");
        Mockito.when(datatypeNested.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        INestedClass blockNested = newNestedClass("NestedBlock", "Sample.nestedBlock");
        Mockito.when(blockNested.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));
        Mockito.when(blockNested.isAbstractClass()).thenReturn(true);

        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(datatypeNested, blockNested));

        String code = generateAndRead(topLevelClass);

        assertTrue(code.contains("static class NestedDatatype"));
        assertTrue(code.contains("@DatatypeDef"));
        assertTrue(code.contains("static abstract class NestedBlock"));
        assertTrue(code.contains("@Block"));
    }

    @Test
    public void testGenerateWithNestedResourceClassFails() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        INestedClass nested = newNestedClass("NestedResource", "Sample.nested");
        Mockito.when(nested.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(nested));

        try {
            emitter.generate(topLevelClass);
            fail("expected a GeneratorException");
        } catch (GeneratorException expected) {
            assertTrue(expected.getMessage().contains("@ResourceDef"));
        }
    }

    // ------------------------------------------------------------------
    // writeClassToFile()
    // ------------------------------------------------------------------

    @Test
    public void testWriteClassToFileFailsForInvalidOutputPath() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass("Sample");
        Mockito.when(topLevelClass.getOutputPath())
                .thenReturn(temporaryFolder.getRoot().getAbsolutePath() + File.separator + "does" + File.separator
                        + "not" + File.separator + "exist");

        try {
            emitter.generate(topLevelClass);
            fail("expected a GeneratorException");
        } catch (GeneratorException expected) {
            assertTrue(expected.getMessage().contains("Unable to write generated implementation"));
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private Object invoke(String methodName, Class<?>[] parameterTypes, Object... arguments) throws Exception {
        Method method = CodeEmitter.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return method.invoke(emitter, arguments);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw e;
        }
    }

    private ITopLevelClass newTopLevelClass(String simpleName) {
        ITopLevelClass topLevelClass = Mockito.mock(ITopLevelClass.class);
        Mockito.when(topLevelClass.getClassName()).thenReturn(ClassName.get("de.fhlintstone.generated", simpleName));
        Mockito.when(topLevelClass.getSuperclassName()).thenReturn(BASE_TYPE);
        Mockito.when(topLevelClass.isAbstractClass()).thenReturn(false);
        Mockito.when(topLevelClass.getStructureDefinitionName()).thenReturn(simpleName);
        Mockito.when(topLevelClass.getStructureDefinitionURL())
                .thenReturn("http://example.org/StructureDefinition/" + simpleName);
        Mockito.when(topLevelClass.getDescription()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getOutputPath()).thenReturn(temporaryFolder.getRoot().getAbsolutePath());
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(false);
        return topLevelClass;
    }

    private INestedClass newNestedClass(String simpleName, String elementId) {
        INestedClass nestedClass = Mockito.mock(INestedClass.class);
        Mockito.when(nestedClass.getClassName()).thenReturn(ClassName.get("de.fhlintstone.generated", simpleName));
        Mockito.when(nestedClass.getSuperclassName()).thenReturn(BASE_TYPE);
        Mockito.when(nestedClass.isAbstractClass()).thenReturn(false);
        Mockito.when(nestedClass.getStructureDefinitionName()).thenReturn(simpleName);
        Mockito.when(nestedClass.getStructureDefinitionURL())
                .thenReturn("http://example.org/StructureDefinition/" + simpleName);
        Mockito.when(nestedClass.getElementId()).thenReturn(elementId);
        Mockito.when(nestedClass.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(nestedClass.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(nestedClass.getFixedValueRules()).thenReturn(ImmutableList.of());
        Mockito.when(nestedClass.isDerivedFromPrimitiveType()).thenReturn(false);
        return nestedClass;
    }

    private IClassAttribute newAttribute(String name) {
        IClassAttribute attribute = Mockito.mock(IClassAttribute.class);
        Mockito.when(attribute.getName()).thenReturn(name);
        Mockito.when(attribute.getFhirName()).thenReturn(name);
        Mockito.when(attribute.getElementId()).thenReturn("Sample." + name);
        Mockito.when(attribute.getDescription()).thenReturn(Optional.of("Description of " + name));
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.of("Definition of " + name));
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifierExtension()).thenReturn(false);
        Mockito.when(attribute.getAttributeType()).thenReturn(STRING_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(STRING_TYPE);
        Mockito.when(attribute.getCreationType())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(java.util.List.class), STRING_TYPE));
        Mockito.when(attribute.getPrimitiveType()).thenReturn(Optional.empty());
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(newMappedType("string", STRING_TYPE)));
        Mockito.when(attribute.getPropertyTypes()).thenReturn(ImmutableList.of("string"));
        Mockito.when(attribute.getBaseCastingMethod()).thenReturn(Optional.empty());
        Mockito.when(attribute.isMultiType()).thenReturn(false);
        Mockito.when(attribute.isRepeating()).thenReturn(false);
        Mockito.when(attribute.getAccessorGenerationMode())
                .thenReturn(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);
        Mockito.when(attribute.getMin()).thenReturn(0);
        Mockito.when(attribute.getMax()).thenReturn(1);
        Mockito.when(attribute.isDerivedFromPrimitiveType()).thenReturn(false);
        Mockito.when(attribute.getAnnotations()).thenReturn(ImmutableList.of());
        return attribute;
    }

    private IMappedType newMappedType(String typeCode, TypeName type) {
        IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getTypeCode()).thenReturn(Optional.ofNullable(typeCode));
        Mockito.when(mappedType.getType()).thenReturn(Optional.ofNullable(type));
        Mockito.when(mappedType.getProfile()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getProfileURI()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getTypeCodeURI()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getPreferredType()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getFrameworkType()).thenReturn(Optional.empty());
        return mappedType;
    }

    private void makePrimitive(IClassAttribute attribute) {
        Mockito.when(attribute.getPrimitiveType()).thenReturn(Optional.<TypeName>of(JAVA_STRING));
    }

    private void makeRepeating(IClassAttribute attribute) {
        ParameterizedTypeName listType =
                ParameterizedTypeName.get(ClassName.get(java.util.List.class), STRING_TYPE);
        Mockito.when(attribute.isRepeating()).thenReturn(true);
        Mockito.when(attribute.getActualType()).thenReturn(listType);
        Mockito.when(attribute.getCreationType()).thenReturn(listType);
        Mockito.when(attribute.getMax()).thenReturn(Integer.MAX_VALUE);
    }

    private void makeMultiType(IClassAttribute attribute, IMappedType... modelTypes) {
        Mockito.when(attribute.isMultiType()).thenReturn(true);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.copyOf(modelTypes));
        Mockito.when(attribute.getPropertyTypes()).thenReturn(ImmutableList.of("string", "uri"));
        Mockito.when(attribute.getAttributeType()).thenReturn(TYPE_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(TYPE_TYPE);
    }

    private String generateAndRead(ITopLevelClass topLevelClass) throws Exception {
        File outputDirectory = temporaryFolder.newFolder();
        Mockito.when(topLevelClass.getOutputPath()).thenReturn(outputDirectory.getAbsolutePath());

        emitter.generate(topLevelClass);

        Path generatedFile = findFile(outputDirectory, topLevelClass.getClassName().simpleName() + ".java");
        assertNotNull("the generated file was not found", generatedFile);
        return new String(Files.readAllBytes(generatedFile), StandardCharsets.UTF_8);
    }

    private Path findFile(File directory, String fileName) throws IOException {
        try (Stream<Path> paths = Files.walk(directory.toPath())) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equals(fileName))
                    .findFirst()
                    .orElse(null);
        }
    }
}

