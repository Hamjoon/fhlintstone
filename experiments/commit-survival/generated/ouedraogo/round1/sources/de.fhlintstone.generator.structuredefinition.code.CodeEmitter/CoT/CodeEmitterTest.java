package de.fhlintstone.generator.structuredefinition.code;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

/**
 * JUnit 4 test cases for {@link CodeEmitter}.
 */
public class CodeEmitterTest {

    private static final String PACKAGE_NAME = "de.fhlintstone.testgen";
    private static final String STRUCTURE_DEFINITION_URL =
            "http://hl7.org/fhir/StructureDefinition/test-resource";

    private static final ClassName TEST_RESOURCE_CLASS = ClassName.get(PACKAGE_NAME, "TestResource");
    private static final ClassName NESTED_ELEMENT_CLASS =
            ClassName.get(PACKAGE_NAME, "TestResource", "NestedElement");

    private static final ClassName BASE_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Base");
    private static final ClassName PROPERTY_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Property");
    private static final ClassName EXTENSION_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Extension");
    private static final ClassName CONFIGURATION_TYPE =
            ClassName.get("ca.uhn.fhir.context", "FhirContext");
    private static final ClassName STRING_TYPE = ClassName.get("org.hl7.fhir.r4.model", "StringType");
    private static final ClassName BOOLEAN_TYPE = ClassName.get("org.hl7.fhir.r4.model", "BooleanType");
    private static final ClassName CODEABLE_CONCEPT_TYPE =
            ClassName.get("org.hl7.fhir.r4.model", "CodeableConcept");
    private static final ClassName JAVA_STRING = ClassName.get(String.class);
    private static final ClassName ARRAY_LIST_TYPE = ClassName.get(ArrayList.class);

    private static final TypeName STRING_TYPE_LIST =
            ParameterizedTypeName.get(ClassName.get(List.class), STRING_TYPE);
    private static final TypeName CODEABLE_CONCEPT_LIST =
            ParameterizedTypeName.get(ClassName.get(List.class), CODEABLE_CONCEPT_TYPE);

    @Rule
    public TemporaryFolder outputFolder = new TemporaryFolder();

    private File sourceDirectory;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private CodeEmitter codeEmitter;

    @Before
    public void setUp() throws IOException {
        sourceDirectory = outputFolder.newFolder("generated-sources");
        Files.createDirectories(sourceDirectory.toPath().resolve(PACKAGE_NAME.replace('.', '/')));

        frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(frameworkTypeLocator.getBaseType()).thenReturn(BASE_TYPE);
        Mockito.when(frameworkTypeLocator.getPropertyType()).thenReturn(PROPERTY_TYPE);
        Mockito.when(frameworkTypeLocator.getGenericType()).thenReturn(BASE_TYPE);
        Mockito.when(frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);
        Mockito.when(frameworkTypeLocator.getConfigurationType()).thenReturn(CONFIGURATION_TYPE);

        codeEmitter = new CodeEmitter(Mockito.mock(IAccessorProvider.class), frameworkTypeLocator);
    }

    // ------------------------------------------------------------------
    // basic tests: constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorShouldCreateInstanceOfICodeEmitter() {
        CodeEmitter instance =
                new CodeEmitter(Mockito.mock(IAccessorProvider.class), frameworkTypeLocator);

        assertNotNull(instance);
        assertThat(instance, instanceOf(ICodeEmitter.class));
    }

    @Test
    public void constructorShouldTolerateNullCollaborators() {
        assertNotNull(new CodeEmitter(null, null));
    }

    // ------------------------------------------------------------------
    // basic tests: generate()
    // ------------------------------------------------------------------

    @Test
    public void generateShouldWriteClassWithoutAttributes() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();

        codeEmitter.generate(topLevelClass);

        String source = generatedSource();
        assertTrue(source, source.contains("public class TestResource extends Base"));
        assertTrue(source, source.contains("@Generated"));
        assertTrue(source, source.contains("fhirType"));
        assertTrue(source, source.contains("return \"TestResource\";"));
        // copy() is generated for every non-abstract class ...
        assertTrue(source, source.contains("copy()"));
        // ... but nothing else is generated for a class without attributes
        assertFalse(source, source.contains("addChild"));
        assertFalse(source, source.contains("isEmpty"));
        assertFalse(source, source.contains("copyValues"));

        Mockito.verify(topLevelClass).getNestedClasses();
        Mockito.verify(topLevelClass).getOutputPath();
    }

    @Test
    public void generateShouldAddDescriptionToClassJavadoc() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getDescription())
                .thenReturn(Optional.of("This is a test resource description."));

        codeEmitter.generate(topLevelClass);

        assertTrue(generatedSource().contains("This is a test resource description."));
    }

    @Test
    public void generateShouldReferenceStructureDefinitionInJavadoc() throws Exception {
        codeEmitter.generate(newTopLevelClass());

        String source = generatedSource();
        assertTrue(source, source.contains("Representation of the HL7 FHIR StructureDefinition TestResource"));
        assertTrue(source, source.contains(STRUCTURE_DEFINITION_URL));
    }

    @Test
    public void generateShouldSupportResourceClassAnnotation() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        codeEmitter.generate(topLevelClass);

        String source = generatedSource();
        assertTrue(source, source.contains("@ResourceDef"));
        assertTrue(source, source.contains(STRUCTURE_DEFINITION_URL));
    }

    @Test
    public void generateShouldSupportDatatypeClassAnnotation() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        codeEmitter.generate(topLevelClass);

        assertTrue(generatedSource().contains("@DatatypeDef(name = \"TestResource\")"));
    }

    @Test
    public void generateShouldSupportBlockClassAnnotation() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));

        codeEmitter.generate(topLevelClass);

        assertTrue(generatedSource().contains("@Block"));
    }

    @Test
    public void generateShouldSupportAbstractTopLevelClass() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.isAbstractClass()).thenReturn(true);

        codeEmitter.generate(topLevelClass);

        String source = generatedSource();
        assertTrue(source, source.contains("abstract"));
        assertTrue(source, source.contains("class TestResource extends Base"));
        // no copy() factory for abstract classes
        assertFalse(source, source.contains("copy()"));
    }

    @Test
    public void generateShouldEmitNestedClasses() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getNestedClasses())
                .thenReturn(ImmutableList.of(newNestedClass(ClassAnnotation.DATATYPE, false)));

        codeEmitter.generate(topLevelClass);

        String source = generatedSource();
        assertTrue(source, source.contains("NestedElement extends Base"));
        assertTrue(source, source.contains("@DatatypeDef(name = \"TestResource-NestedElement\")"));
        assertTrue(source, source.contains("static"));
        assertTrue(source, source.contains("NestedElement"));
    }

    @Test
    public void generateShouldEmitAbstractNestedClassWithBlockAnnotation() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getNestedClasses())
                .thenReturn(ImmutableList.of(newNestedClass(ClassAnnotation.BLOCK, true)));

        codeEmitter.generate(topLevelClass);

        String source = generatedSource();
        assertTrue(source, source.contains("NestedElement extends Base"));
        assertTrue(source, source.contains("@Block"));
        assertTrue(source, source.contains("abstract"));
        assertTrue(source, source.contains("static"));
    }

    @Test
    public void generateShouldCreateFactoryMethodForFixedValueRules() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of(
                newFixedValueRule("TestResource.status", "status", JAVA_STRING,
                        Optional.of("active"), true, Optional.empty(), ImmutableList.of())));

        codeEmitter.generate(topLevelClass);

        String source = generatedSource();
        assertTrue(source, source.contains("public static TestResource create()"));
        assertTrue(source, source.contains("_result.setProperty(\"status\", status)"));
        assertTrue(source, source.contains("Creates a new TestResource"));
    }

    @Test
    public void generateShouldCreateFactoryMethodForNestedFixedValueRules() throws Exception {
        IFixedValueRule childRule = newFixedValueRule("TestResource.status.code", "code", JAVA_STRING,
                Optional.of("active"), true, Optional.empty(), ImmutableList.of());
        IFixedValueRule parentRule = newFixedValueRule("TestResource.status", "status", BOOLEAN_TYPE,
                Optional.empty(), false, Optional.empty(), ImmutableList.of(childRule));

        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of(parentRule));

        codeEmitter.generate(topLevelClass);

        String source = generatedSource();
        assertTrue(source, source.contains("status.setProperty(\"code\", code)"));
        assertTrue(source, source.contains("_result.setProperty(\"status\", status)"));
    }

    @Test
    public void generateShouldUsePrefixForFixedValueRuleVariables() throws Exception {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of(
                newFixedValueRule("TestResource.status", "status", JAVA_STRING,
                        Optional.of("active"), true, Optional.of("prefixVar"), ImmutableList.of())));

        codeEmitter.generate(topLevelClass);

        assertTrue(generatedSource().contains("prefixVar_status"));
    }

    @Test
    public void generateShouldSupportSingleTypeNonRepeatingPrimitiveAttribute() throws Exception {
        IClassAttribute attribute = newAttribute("value", "value",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);
        Mockito.when(attribute.getPrimitiveType()).thenReturn(Optional.of(JAVA_STRING));
        Mockito.when(attribute.getAttributeType()).thenReturn(STRING_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(STRING_TYPE_LIST);
        Mockito.when(attribute.getCreationType()).thenReturn(ARRAY_LIST_TYPE);

        ITopLevelClass topLevelClass = newTopLevelClassWithAttributes(attribute);
        codeEmitter.generate(topLevelClass);

        String source = generatedSource();
        assertTrue(source, source.contains("private StringType value;"));
        assertTrue(source, source.contains("public String getValue()"));
        assertTrue(source, source.contains("getValueElement()"));
        assertTrue(source, source.contains("public boolean hasValue()"));
        assertTrue(source, source.contains("hasValueElement()"));
        assertTrue(source, source.contains("setValueElement("));
        assertTrue(source, source.contains("setValue(String value)"));
        assertTrue(source, source.contains("return addValueElement()")); // addChild() branch
    }

    @Test
    public void generateShouldSupportSingleTypeRepeatingPrimitiveAttribute() throws Exception {
        IClassAttribute attribute = newAttribute("value", "value",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE);
        Mockito.when(attribute.getPrimitiveType()).thenReturn(Optional.of(JAVA_STRING));
        Mockito.when(attribute.getAttributeType()).thenReturn(STRING_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(STRING_TYPE_LIST);
        Mockito.when(attribute.getCreationType()).thenReturn(ARRAY_LIST_TYPE);
        Mockito.when(attribute.isRepeating()).thenReturn(true);

        codeEmitter.generate(newTopLevelClassWithAttributes(attribute));

        String source = generatedSource();
        assertTrue(source, source.contains("public StringType addValueElement()"));
        assertTrue(source, source.contains("addValue(String value)"));
        assertTrue(source, source.contains("public List<StringType> getValue()"));
        assertTrue(source, source.contains("getValueFirstRep()"));
        assertTrue(source, source.contains("public boolean hasValue()"));
        assertTrue(source, source.contains("setValue(List<StringType> value)"));
        assertTrue(source, source.contains("dst.value = new ArrayList()"));
    }

    @Test
    public void generateShouldSupportSingleTypeRepeatingElementAttribute() throws Exception {
        IClassAttribute attribute = newAttribute("status", "status",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT);
        Mockito.when(attribute.getAttributeType()).thenReturn(STRING_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(STRING_TYPE_LIST);
        Mockito.when(attribute.getCreationType()).thenReturn(ARRAY_LIST_TYPE);
        Mockito.when(attribute.isRepeating()).thenReturn(true);
        Mockito.when(attribute.getBaseCastingMethod()).thenReturn(Optional.of("castToStatus"));

        codeEmitter.generate(newTopLevelClassWithAttributes(attribute));

        String source = generatedSource();
        assertTrue(source, source.contains("addStatus()"));
        assertTrue(source, source.contains("addStatus(StringType value)"));
        assertTrue(source, source.contains("getStatusFirstRep()"));
        // casting method is used by removeChild()/setProperty()
        assertTrue(source, source.contains("castToStatus(value)"));
    }

    @Test
    public void generateShouldSupportMultiTypeRepeatingAttribute() throws Exception {
        IClassAttribute attribute = newAttribute("category", "category",
                AccessorGenerationMode.MULTI_TYPE_REPEATING);
        Mockito.when(attribute.getAttributeType()).thenReturn(CODEABLE_CONCEPT_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(CODEABLE_CONCEPT_LIST);
        Mockito.when(attribute.getCreationType()).thenReturn(ARRAY_LIST_TYPE);
        Mockito.when(attribute.getModelTypes())
                .thenReturn(ImmutableList.of(newMappedType("code", CODEABLE_CONCEPT_TYPE)));
        Mockito.when(attribute.getPropertyTypes()).thenReturn(ImmutableList.of("CodeableConcept"));
        Mockito.when(attribute.isMultiType()).thenReturn(true);
        Mockito.when(attribute.isRepeating()).thenReturn(true);

        codeEmitter.generate(newTopLevelClassWithAttributes(attribute));

        String source = generatedSource();
        assertTrue(source, source.contains("addCategoryCode()"));
        assertTrue(source, source.contains("addCategory(CodeableConcept value)"));
        assertTrue(source, source.contains("public List<CodeableConcept> getCategory()"));
        assertTrue(source, source.contains("public boolean hasCategory()"));
        assertTrue(source, source.contains("setCategory(List<CodeableConcept> value)"));
        assertTrue(source, source.contains("listChildren"));
        assertTrue(source, source.contains("removeChild"));
        assertTrue(source, source.contains("getTypesForProperty"));
    }

    @Test
    public void generateShouldSupportExtensionAttributesForPrimitiveTypes() throws Exception {
        Mockito.when(frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);

        IClassAttribute extensionAttribute = newAttribute("flag", "flag",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);
        Mockito.when(extensionAttribute.getPrimitiveType()).thenReturn(Optional.of(JAVA_STRING));
        Mockito.when(extensionAttribute.getAttributeType()).thenReturn(STRING_TYPE);
        Mockito.when(extensionAttribute.getActualType()).thenReturn(STRING_TYPE_LIST);
        Mockito.when(extensionAttribute.getCreationType()).thenReturn(ARRAY_LIST_TYPE);
        Mockito.when(extensionAttribute.isExtension()).thenReturn(true);
        Mockito.when(extensionAttribute.getExtensionUrl())
                .thenReturn(Optional.of("http://example.org/ss/flag"));
        Mockito.when(extensionAttribute.isDerivedFromPrimitiveType()).thenReturn(true);

        IClassAttribute modifierExtensionAttribute = newAttribute("modifierFlag", "modifierFlag",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);
        Mockito.when(modifierExtensionAttribute.getAttributeType()).thenReturn(BOOLEAN_TYPE);
        Mockito.when(modifierExtensionAttribute.getActualType()).thenReturn(BOOLEAN_TYPE);
        Mockito.when(modifierExtensionAttribute.getCreationType()).thenReturn(BOOLEAN_TYPE);
        Mockito.when(modifierExtensionAttribute.isModifierExtension()).thenReturn(true);
        Mockito.when(modifierExtensionAttribute.getExtensionUrl())
                .thenReturn(Optional.of("http://example.org/ss/modifierFlag"));

        ITopLevelClass topLevelClass = newTopLevelClassWithAttributes(
                extensionAttribute, modifierExtensionAttribute);
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);

        codeEmitter.generate(topLevelClass);

        String source = generatedSource();
        assertTrue(source, source.contains("public List<Extension> getExtension()"));
        assertTrue(source, source.contains("http://example.org/ss/flag"));
        assertTrue(source, source.contains("hasExtension |= this.hasFlag()"));
        assertTrue(source, source.contains("public List<Extension> getModifierExtension()"));
        assertTrue(source, source.contains("hasExtension |= this.hasModifierFlag()"));
    }

    // ------------------------------------------------------------------
    // edge cases and exception handling
    // ------------------------------------------------------------------

    @Test
    public void generateShouldFailOnNullArgument() {
        assertThrows(NullPointerException.class, () -> codeEmitter.generate(null));
    }

    @Test
    public void generateShouldRejectResourceAnnotationOnNestedClass() {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getNestedClasses())
                .thenReturn(ImmutableList.of(newNestedClass(ClassAnnotation.RESOURCE, false)));

        GeneratorException exception =
                assertThrows(GeneratorException.class, () -> codeEmitter.generate(topLevelClass));
        assertTrue(exception.getMessage(),
                exception.getMessage().contains("nested classes is not supported"));
    }

    @Test
    public void generateShouldFailOnUnmappedModelType() {
        IClassAttribute attribute = newAttribute("value", "value",
                AccessorGenerationMode.MULTI_TYPE_NON_REPEATING);
        Mockito.when(attribute.isMultiType()).thenReturn(true);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(newMappedType("string", null)));

        ITopLevelClass topLevelClass = newTopLevelClassWithAttributes(attribute);

        GeneratorException exception =
                assertThrows(GeneratorException.class, () -> codeEmitter.generate(topLevelClass));
        assertTrue(exception.getMessage(), exception.getMessage().contains("mapped to a Java type"));
    }

    @Test
    public void generateShouldFailOnNonClassModelType() {
        IClassAttribute attribute = newAttribute("value", "value",
                AccessorGenerationMode.MULTI_TYPE_NON_REPEATING);
        Mockito.when(attribute.isMultiType()).thenReturn(true);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(
                newMappedType("string", STRING_TYPE_LIST)));

        ITopLevelClass topLevelClass = newTopLevelClassWithAttributes(attribute);

        GeneratorException exception =
                assertThrows(GeneratorException.class, () -> codeEmitter.generate(topLevelClass));
        assertTrue(exception.getMessage(), exception.getMessage().contains("must refer to a class"));
    }

    @Test
    public void generateShouldFailOnModelTypeWithoutTypeCode() {
        IClassAttribute attribute = newAttribute("category", "category",
                AccessorGenerationMode.MULTI_TYPE_REPEATING);
        Mockito.when(attribute.getAttributeType()).thenReturn(CODEABLE_CONCEPT_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(CODEABLE_CONCEPT_LIST);
        Mockito.when(attribute.getCreationType()).thenReturn(ARRAY_LIST_TYPE);
        Mockito.when(attribute.getModelTypes())
                .thenReturn(ImmutableList.of(newMappedType(null, CODEABLE_CONCEPT_TYPE)));
        Mockito.when(attribute.isMultiType()).thenReturn(true);
        Mockito.when(attribute.isRepeating()).thenReturn(true);

        ITopLevelClass topLevelClass = newTopLevelClassWithAttributes(attribute);

        GeneratorException exception =
                assertThrows(GeneratorException.class, () -> codeEmitter.generate(topLevelClass));
        assertTrue(exception.getMessage(), exception.getMessage().contains("without a type code"));
    }

    @Test
    public void generateShouldFailOnExtensionAttributeWithoutUrl() {
        IClassAttribute attribute = newAttribute("flag", "flag",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);
        Mockito.when(attribute.getPrimitiveType()).thenReturn(Optional.of(JAVA_STRING));
        Mockito.when(attribute.getAttributeType()).thenReturn(STRING_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(STRING_TYPE_LIST);
        Mockito.when(attribute.getCreationType()).thenReturn(ARRAY_LIST_TYPE);
        Mockito.when(attribute.isExtension()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());

        ITopLevelClass topLevelClass = newTopLevelClassWithAttributes(attribute);
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);

        GeneratorException exception =
                assertThrows(GeneratorException.class, () -> codeEmitter.generate(topLevelClass));
        assertTrue(exception.getMessage(), exception.getMessage().contains("extension URL"));
    }

    @Test
    public void generateShouldFailOnModifierExtensionAttributeWithoutUrl() {
        IClassAttribute attribute = newAttribute("modifierFlag", "modifierFlag",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);
        Mockito.when(attribute.getAttributeType()).thenReturn(BOOLEAN_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(BOOLEAN_TYPE);
        Mockito.when(attribute.getCreationType()).thenReturn(BOOLEAN_TYPE);
        Mockito.when(attribute.isModifierExtension()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());

        ITopLevelClass topLevelClass = newTopLevelClassWithAttributes(attribute);
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);

        GeneratorException exception =
                assertThrows(GeneratorException.class, () -> codeEmitter.generate(topLevelClass));
        assertTrue(exception.getMessage(), exception.getMessage().contains("extension URL"));
    }

    @Test
    public void generateShouldWrapIoFailureIntoGeneratorException() throws Exception {
        File notADirectory = outputFolder.newFile("not-a-directory.txt");
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getOutputPath()).thenReturn(notADirectory.getAbsolutePath());

        GeneratorException exception =
                assertThrows(GeneratorException.class, () -> codeEmitter.generate(topLevelClass));
        assertTrue(exception.getMessage(),
                exception.getMessage().contains("Unable to write generated implementation"));
        assertNotNull(exception.getCause());
    }

    // ------------------------------------------------------------------
    // fixtures / helpers
    // ------------------------------------------------------------------

    private ITopLevelClass newTopLevelClass() {
        ITopLevelClass topLevelClass = Mockito.mock(ITopLevelClass.class);
        Mockito.when(topLevelClass.getClassName()).thenReturn(TEST_RESOURCE_CLASS);
        Mockito.when(topLevelClass.getSuperclassName()).thenReturn(BASE_TYPE);
        Mockito.when(topLevelClass.isAbstractClass()).thenReturn(false);
        Mockito.when(topLevelClass.getStructureDefinitionName()).thenReturn("TestResource");
        Mockito.when(topLevelClass.getStructureDefinitionURL()).thenReturn(STRUCTURE_DEFINITION_URL);
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(false);
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getDescription()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getOutputPath()).thenReturn(sourceDirectory.getAbsolutePath());
        return topLevelClass;
    }

    private ITopLevelClass newTopLevelClassWithAttributes(IClassAttribute... attributes) {
        ITopLevelClass topLevelClass = newTopLevelClass();
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.copyOf(attributes));
        return topLevelClass;
    }

    private INestedClass newNestedClass(ClassAnnotation classAnnotation, boolean abstractClass) {
        INestedClass nestedClass = Mockito.mock(INestedClass.class);
        Mockito.when(nestedClass.getClassName()).thenReturn(NESTED_ELEMENT_CLASS);
        Mockito.when(nestedClass.getSuperclassName()).thenReturn(BASE_TYPE);
        Mockito.when(nestedClass.isAbstractClass()).thenReturn(abstractClass);
        Mockito.when(nestedClass.getStructureDefinitionName()).thenReturn("TestResource-NestedElement");
        Mockito.when(nestedClass.getStructureDefinitionURL())
                .thenReturn("http://hl7.org/fhir/StructureDefinition/test-resource-nested");
        Mockito.when(nestedClass.isDerivedFromPrimitiveType()).thenReturn(false);
        Mockito.when(nestedClass.getClassAnnotation()).thenReturn(Optional.ofNullable(classAnnotation));
        Mockito.when(nestedClass.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(nestedClass.getFixedValueRules()).thenReturn(ImmutableList.of());
        Mockito.when(nestedClass.getElementId()).thenReturn("TestResource.nestedElement");
        return nestedClass;
    }

    private IClassAttribute newAttribute(String name, String fhirName, AccessorGenerationMode mode) {
        IClassAttribute attribute = Mockito.mock(IClassAttribute.class);
        Mockito.when(attribute.getName()).thenReturn(name);
        Mockito.when(attribute.getFhirName()).thenReturn(fhirName);
        Mockito.when(attribute.getElementId()).thenReturn("TestResource." + fhirName);
        Mockito.when(attribute.getDescription()).thenReturn(Optional.empty());
        Mockito.when(attribute.getPrimitiveType()).thenReturn(Optional.empty());
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(newMappedType("string", STRING_TYPE)));
        Mockito.when(attribute.getPropertyTypes()).thenReturn(ImmutableList.of("string"));
        Mockito.when(attribute.getBaseCastingMethod()).thenReturn(Optional.empty());
        Mockito.when(attribute.isMultiType()).thenReturn(false);
        Mockito.when(attribute.isRepeating()).thenReturn(false);
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifierExtension()).thenReturn(false);
        Mockito.when(attribute.getAccessorGenerationMode()).thenReturn(mode);
        Mockito.when(attribute.getMin()).thenReturn(0);
        Mockito.when(attribute.getMax()).thenReturn(1);
        Mockito.when(attribute.isDerivedFromPrimitiveType()).thenReturn(false);
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getAnnotations()).thenReturn(ImmutableList.of());
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(attribute.getAttributeType()).thenReturn(STRING_TYPE);
        Mockito.when(attribute.getActualType()).thenReturn(STRING_TYPE_LIST);
        Mockito.when(attribute.getCreationType()).thenReturn(STRING_TYPE);
        return attribute;
    }

    private IMappedType newMappedType(String typeCode, TypeName type) {
        IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getTypeCode()).thenReturn(Optional.ofNullable(typeCode));
        Mockito.when(mappedType.getType()).thenReturn(Optional.ofNullable(type));
        return mappedType;
    }

    private IFixedValueRule newFixedValueRule(
            String path,
            String propertyName,
            TypeName propertyType,
            Optional<String> value,
            boolean literal,
            Optional<String> prefix,
            ImmutableList<IFixedValueRule> properties) {
        IFixedValueRule rule = Mockito.mock(IFixedValueRule.class);
        Mockito.when(rule.getPath()).thenReturn(path);
        Mockito.when(rule.getPropertyName()).thenReturn(propertyName);
        Mockito.when(rule.getPropertyType()).thenReturn(propertyType);
        Mockito.when(rule.getValue()).thenReturn(value);
        Mockito.when(rule.isLiteral()).thenReturn(literal);
        Mockito.when(rule.getPrefix()).thenReturn(prefix);
        Mockito.when(rule.getProperties()).thenReturn(properties);
        return rule;
    }

    private String generatedSource() throws IOException {
        List<Path> javaFiles;
        try (Stream<Path> paths = Files.walk(sourceDirectory.toPath())) {
            javaFiles = paths
                    .filter(path -> path.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }
        assertEquals("exactly one Java source file was expected", 1, javaFiles.size());
        return Files.readString(javaFiles.get(0));
    }
}
