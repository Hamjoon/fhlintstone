package de.fhlintstone.generator.structuredefinition.code;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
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
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.hamcrest.Matchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link CodeEmitter}.
 *
 * <p>{@code CodeEmitter} exposes exactly two public members – its constructor and
 * {@link CodeEmitter#generate(ITopLevelClass)}. Every behavioural test therefore drives the private
 * generation pipeline through {@code generate(...)} and asserts on the source file that is written to
 * disk. The small number of dependency-free private helpers are additionally exercised reflectively.
 */
public class CodeEmitterTest {

    private static final String GENERATED_PACKAGE = "de.fhlintstone.generated";

    private static final ClassName ELEMENT_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Element");
    private static final ClassName BASE_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Base");
    private static final ClassName STRING_TYPE = ClassName.get("org.hl7.fhir.r4.model", "StringType");
    private static final ClassName INTEGER_TYPE = ClassName.get("org.hl7.fhir.r4.model", "IntegerType");
    private static final ClassName CODEABLE_CONCEPT_TYPE =
            ClassName.get("org.hl7.fhir.r4.model", "CodeableConcept");
    private static final ClassName HUMAN_NAME_TYPE = ClassName.get("org.hl7.fhir.r4.model", "HumanName");
    private static final ClassName BACKBONE_TYPE = ClassName.get("org.hl7.fhir.r4.model", "BackboneElement");
    private static final ClassName EXTENSION_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Extension");
    private static final ClassName ENUMERATION_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Enumeration");
    private static final ClassName PROPERTY_TYPE = ClassName.get("org.hl7.fhir.r4.model", "Property");
    private static final ClassName FRAMEWORK_TYPE = ClassName.get("org.hl7.fhir.r4.model.type", "Type");
    private static final ClassName CONFIGURATION_TYPE = ClassName.get("org.hl7.fhir", "FhirContext");
    private static final ClassName LIST_TYPE = ClassName.get("java.util", "List");
    private static final ClassName ARRAY_LIST_TYPE = ClassName.get("java.util", "ArrayList");
    private static final ClassName JAVA_STRING = ClassName.get(String.class);

    private Path outputDirectory;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private CodeEmitter codeEmitter;

    // ------------------------------------------------------------------
    // fixtures
    // ------------------------------------------------------------------

    @Before
    public void setUp() throws IOException {
        this.outputDirectory = Files.createTempDirectory("code-emitter-test");
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(this.frameworkTypeLocator.getBaseType()).thenReturn(ELEMENT_TYPE);
        Mockito.when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_TYPE);
        Mockito.when(this.frameworkTypeLocator.getConfigurationType()).thenReturn(CONFIGURATION_TYPE);
        Mockito.when(this.frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);
        Mockito.when(this.frameworkTypeLocator.getGenericType()).thenReturn(FRAMEWORK_TYPE);
        Mockito.when(this.frameworkTypeLocator.getPropertyType()).thenReturn(PROPERTY_TYPE);
        this.codeEmitter = new CodeEmitter(this.accessorProvider, this.frameworkTypeLocator);
    }

    @After
    public void tearDown() throws IOException {
        if (this.outputDirectory != null && Files.exists(this.outputDirectory)) {
            try (final Stream<Path> paths = Files.walk(this.outputDirectory)) {
                for (final Path path : paths.sorted(Comparator.reverseOrder()).collect(Collectors.toList())) {
                    Files.deleteIfExists(path);
                }
            }
        }
    }

    private ITopLevelClass newTopLevelClass(final String structureDefinitionName) {
        final var topLevelClass = Mockito.mock(ITopLevelClass.class);
        Mockito.when(topLevelClass.getClassName())
                .thenReturn(ClassName.get(GENERATED_PACKAGE, structureDefinitionName));
        Mockito.when(topLevelClass.getSuperclassName()).thenReturn(ELEMENT_TYPE);
        Mockito.when(topLevelClass.getStructureDefinitionName()).thenReturn(structureDefinitionName);
        Mockito.when(topLevelClass.getStructureDefinitionURL())
                .thenReturn("http://hl7.org/fhir/StructureDefinition/" + structureDefinitionName);
        Mockito.when(topLevelClass.getDescription()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.getFixedValueRules()).thenReturn(ImmutableList.of());
        Mockito.when(topLevelClass.isAbstractClass()).thenReturn(false);
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(false);
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(topLevelClass.getOutputPath()).thenReturn(this.outputDirectory.toString());
        return topLevelClass;
    }

    private INestedClass newNestedClass(
            final String simpleName, final String elementId, final ClassAnnotation annotation, final boolean isAbstract) {
        final var nestedClass = Mockito.mock(INestedClass.class);
        Mockito.when(nestedClass.getClassName()).thenReturn(ClassName.get(GENERATED_PACKAGE, simpleName));
        Mockito.when(nestedClass.getSuperclassName()).thenReturn(ELEMENT_TYPE);
        Mockito.when(nestedClass.getElementId()).thenReturn(elementId);
        Mockito.when(nestedClass.getStructureDefinitionName()).thenReturn(simpleName);
        Mockito.when(nestedClass.getStructureDefinitionURL())
                .thenReturn("http://hl7.org/fhir/StructureDefinition/" + simpleName);
        Mockito.when(nestedClass.isAbstractClass()).thenReturn(isAbstract);
        Mockito.when(nestedClass.isDerivedFromPrimitiveType()).thenReturn(false);
        Mockito.when(nestedClass.getClassAnnotation()).thenReturn(Optional.of(annotation));
        Mockito.when(nestedClass.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(nestedClass.getFixedValueRules()).thenReturn(ImmutableList.of());
        return nestedClass;
    }

    private IClassAttribute newAttribute(
            final String name,
            final String fhirName,
            final AccessorGenerationMode mode,
            final TypeName attributeType,
            final Optional<TypeName> primitiveType,
            final IMappedType... modelTypes) {
        final boolean repeating = mode == AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE
                || mode == AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT
                || mode == AccessorGenerationMode.MULTI_TYPE_REPEATING;
        final boolean multiType = mode == AccessorGenerationMode.MULTI_TYPE_NON_REPEATING
                || mode == AccessorGenerationMode.MULTI_TYPE_REPEATING;
        final var attribute = Mockito.mock(IClassAttribute.class);
        final var actualType = repeating ? ParameterizedTypeName.get(LIST_TYPE, attributeType) : attributeType;

        Mockito.when(attribute.getName()).thenReturn(name);
        Mockito.when(attribute.getFhirName()).thenReturn(fhirName);
        Mockito.when(attribute.getElementId()).thenReturn("Patient." + fhirName);
        Mockito.when(attribute.getAttributeType()).thenReturn(attributeType);
        Mockito.when(attribute.getActualType()).thenReturn(actualType);
        Mockito.when(attribute.getCreationType()).thenReturn(ARRAY_LIST_TYPE);
        Mockito.when(attribute.getPrimitiveType()).thenReturn(primitiveType);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.<IMappedType>copyOf(modelTypes));
        Mockito.when(attribute.getPropertyTypes()).thenReturn(ImmutableList.<String>of("string"));
        Mockito.when(attribute.getBaseCastingMethod()).thenReturn(Optional.empty());
        Mockito.when(attribute.isMultiType()).thenReturn(multiType);
        Mockito.when(attribute.isRepeating()).thenReturn(repeating);
        Mockito.when(attribute.getAccessorGenerationMode()).thenReturn(mode);
        Mockito.when(attribute.getMin()).thenReturn(0);
        Mockito.when(attribute.getMax()).thenReturn(1);
        Mockito.when(attribute.isDerivedFromPrimitiveType()).thenReturn(primitiveType.isPresent());
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifierExtension()).thenReturn(false);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(attribute.getDescription()).thenReturn(Optional.empty());
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getAnnotations()).thenReturn(ImmutableList.<IClassAttributeAnnotation>of());
        return attribute;
    }

    private IMappedType mappedType(final String typeCode, final TypeName type) {
        final var modelType = Mockito.mock(IMappedType.class);
        Mockito.when(modelType.getTypeCode()).thenReturn(Optional.ofNullable(typeCode));
        Mockito.when(modelType.getType()).thenReturn(Optional.ofNullable(type));
        Mockito.when(modelType.getFrameworkType()).thenReturn(Optional.empty());
        Mockito.when(modelType.getPreferredType()).thenReturn(Optional.empty());
        return modelType;
    }

    private IFixedValueRule fixedValueRule(
            final String path,
            final String propertyName,
            final TypeName propertyType,
            final Optional<String> value,
            final boolean literal,
            final Optional<String> prefix,
            final ImmutableList<IFixedValueRule> children) {
        final var rule = Mockito.mock(IFixedValueRule.class);
        Mockito.when(rule.getPath()).thenReturn(path);
        Mockito.when(rule.getPropertyName()).thenReturn(propertyName);
        Mockito.when(rule.getPropertyType()).thenReturn(propertyType);
        Mockito.when(rule.getValue()).thenReturn(value);
        Mockito.when(rule.isLiteral()).thenReturn(literal);
        Mockito.when(rule.getPrefix()).thenReturn(prefix);
        Mockito.when(rule.getProperties()).thenReturn(children);
        return rule;
    }

    private String readGeneratedFile(final String fileName) throws IOException {
        final var generated =
                this.outputDirectory.resolve(GENERATED_PACKAGE.replace('.', '/')).resolve(fileName);
        assertTrue("Expected the generated file " + generated + " to exist", Files.exists(generated));
        return new String(Files.readAllBytes(generated), StandardCharsets.UTF_8);
    }

    // ------------------------------------------------------------------
    // public API: constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorStoresDependenciesAndUsesThemDuringGeneration() throws Exception {
        final var emitter = new CodeEmitter(this.accessorProvider, this.frameworkTypeLocator);
        assertNotNull(emitter);

        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "birthDate", "birthDate",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.of(JAVA_STRING), mappedType("date", STRING_TYPE))));

        emitter.generate(topLevelClass);

        // the injected framework type locator must really have been used ...
        Mockito.verify(this.frameworkTypeLocator, Mockito.atLeastOnce()).getBaseType();
        // ... while the accessor provider is merely carried around
        Mockito.verifyNoMoreInteractions(this.accessorProvider);
    }

    @Test
    public void accessorProviderIsNotPartOfThePublicApi() throws Exception {
        final var getter = CodeEmitter.class.getDeclaredMethod("getAccessorProvider");
        assertTrue("Lombok must keep the accessor provider getter private",
                java.lang.reflect.Modifier.isPrivate(getter.getModifiers()));
    }

    // ------------------------------------------------------------------
    // public API: generate() – typical use cases
    // ------------------------------------------------------------------

    @Test
    public void generateWritesSourceFileForMinimalStructureDefinition() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.containsString("package " + GENERATED_PACKAGE + ";"));
        assertThat(generated, Matchers.containsString("public class Patient extends Element"));
        assertThat(generated, Matchers.containsString("@Generated"));
        assertThat(generated, Matchers.containsString("Representation of the HL7 FHIR StructureDefinition Patient"));
        assertThat(generated, Matchers.containsString("public String fhirType()"));
        assertThat(generated, Matchers.containsString("return \"Patient\";"));
        assertThat(generated, Matchers.containsString("public Patient copy()"));
        Mockito.verify(topLevelClass).getOutputPath();
    }

    @Test
    public void generateMarksClassAbstractAndAddsDescriptionAndBlockAnnotation() throws Exception {
        final var topLevelClass = newTopLevelClass("Observation");
        Mockito.when(topLevelClass.isAbstractClass()).thenReturn(true);
        Mockito.when(topLevelClass.getDescription()).thenReturn(Optional.of("An abstract observation."));
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Observation.java");
        assertThat(generated, Matchers.containsString("public abstract class Observation extends Element"));
        assertThat(generated, Matchers.containsString("An abstract observation."));
        assertThat(generated, Matchers.containsString("@Block"));
        // abstract classes must not be instantiated by copy()
        assertThat(generated, Matchers.not(Matchers.containsString("public Observation copy()")));
    }

    @Test
    public void generateAddsResourceDefAnnotationForTopLevelResource() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.containsString("@ResourceDef"));
        assertThat(generated, Matchers.containsString(
                "profile = \"http://hl7.org/fhir/StructureDefinition/Patient\""));
    }

    @Test
    public void generateAddsDatatypeDefAnnotationForTopLevelDatatype() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.containsString("@DatatypeDef"));
        assertThat(generated, Matchers.containsString("name = \"Patient\""));
    }

    @Test
    public void generateAddsNestedClassesForDatatypeAndBlockElements() throws Exception {
        final var topLevelClass = newTopLevelClass("Observation");
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(
                newNestedClass("ObservationComponent", "Observation.component", ClassAnnotation.DATATYPE, false),
                newNestedClass("ObservationRule", "Observation.rule", ClassAnnotation.BLOCK, true)));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Observation.java");
        assertThat(generated, Matchers.containsString("static class ObservationComponent extends Element"));
        assertThat(generated, Matchers.containsString("name = \"ObservationComponent\""));
        assertThat(generated, Matchers.containsString("static class ObservationRule extends Element"));
        assertThat(generated, Matchers.containsString("Representation of the element Observation.component"));
    }

    @Test
    public void generateOverridesFrameworkMethodsWhenAttributesArePresent() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "name", "name",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT,
                HUMAN_NAME_TYPE, Optional.empty(), mappedType("HumanName", HUMAN_NAME_TYPE))));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.containsString("public Element addChild(String name)"));
        assertThat(generated, Matchers.containsString("return addName();"));
        assertThat(generated, Matchers.containsString("public void copyValues(Patient dst)"));
        assertThat(generated, Matchers.containsString("public boolean equalsDeep(Element other)"));
        assertThat(generated, Matchers.containsString("public boolean equalsShallow(Element other)"));
        assertThat(generated, Matchers.containsString("public boolean isEmpty()"));
        assertThat(generated, Matchers.containsString("public Property getNamedProperty(int hash"));
        assertThat(generated, Matchers.containsString("public Element[] getProperty(int hash"));
        assertThat(generated, Matchers.containsString("public String[] getTypesForProperty(int hash"));
        assertThat(generated, Matchers.containsString("protected void listChildren(List<Property> children)"));
        assertThat(generated, Matchers.containsString("public Element makeProperty(int hash"));
        assertThat(generated, Matchers.containsString("public void removeChild(String name, Element value)"));
        assertThat(generated, Matchers.containsString("public Element setProperty(int hash, String name, Element value)"));
        assertThat(generated, Matchers.containsString("public Element setProperty(String name, Element value)"));
    }

    @Test
    public void generateSkipsAttributeSpecificOverridesWithoutAttributes() throws Exception {
        this.codeEmitter.generate(newTopLevelClass("Patient"));

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.not(Matchers.containsString("addChild")));
        assertThat(generated, Matchers.not(Matchers.containsString("copyValues")));
        assertThat(generated, Matchers.not(Matchers.containsString("equalsDeep")));
        assertThat(generated, Matchers.not(Matchers.containsString("getNamedProperty")));
        assertThat(generated, Matchers.not(Matchers.containsString("create()")));
    }

    @Test
    public void generateCreatesAccessorsForSingleTypeNonRepeatingPrimitiveAttribute() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "birthDate", "birthDate",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.of(JAVA_STRING), mappedType("date", STRING_TYPE))));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.containsString("private StringType birthDate;"));
        assertThat(generated, Matchers.containsString("public String getBirthDate()"));
        assertThat(generated, Matchers.containsString("public StringType getBirthDateElement()"));
        assertThat(generated, Matchers.containsString("public boolean hasBirthDate()"));
        assertThat(generated, Matchers.containsString("public boolean hasBirthDivElement()"));
        assertThat(generated, Matchers.containsString("public Patient setBirthDivElement(StringType value)"));
        assertThat(generated, Matchers.containsString("public Patient setBirthDate(String value)"));
        assertThat(generated, Matchers.containsString("Cannot call addChild on singleton property"));
        assertThat(generated, Matchers.containsString("dst.birthDate = birthDate == null ? null : birthDate.copy();"));
    }

    @Test
    public void generateCreatesAccessorsForSingleTypeNonRepeatingElementAttribute() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "gender", "gender",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                CODEABLE_CONCEPT_TYPE, Optional.empty(), mappedType("CodeableConcept", CODEABLE_CONCEPT_TYPE))));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.containsString("private CodeableConcept gender;"));
        assertThat(generated, Matchers.containsString("public CodeableConcept getGender()"));
        assertThat(generated, Matchers.containsString("public boolean hasGender()"));
        assertThat(generated, Matchers.containsString("public Patient setGender(CodeableConcept value)"));
        assertThat(generated, Matchers.containsString("errorOnAutoCreate()"));
        assertThat(generated, Matchers.not(Matchers.containsString("hasGenderElement()")));
    }

    @Test
    public void generateCreatesAccessorsForSingleTypeRepeatingPrimitiveAttribute() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "phone", "phone",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.of(JAVA_STRING), mappedType("string", STRING_TYPE))));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.containsString("private List<StringType> phone;"));
        assertThat(generated, Matchers.containsString("public StringType addPhoneElement()"));
        assertThat(generated, Matchers.containsString("public Patient addPhone(String value)"));
        assertThat(generated, Matchers.containsString("public List<StringType> getPhone()"));
        assertThat(generated, Matchers.containsString("public StringType getPhoneFirstRep()"));
        assertThat(generated, Matchers.containsString("public boolean hasPhone()"));
        assertThat(generated, Matchers.containsString("public Patient setPhone(List<StringType> value)"));
    }

    @Test
    public void generateCreatesAccessorsForSingleTypeRepeatingElementAttribute() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "name", "name",
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT,
                HUMAN_NAME_TYPE, Optional.empty(), mappedType("HumanName", HUMAN_NAME_TYPE))));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.containsString("private List<HumanName> name;"));
        assertThat(generated, Matchers.containsString("public HumanName addName()"));
        assertThat(generated, Matchers.containsString("public Patient addName(HumanName value)"));
        assertThat(generated, Matchers.containsString("public List<HumanName> getName()"));
        assertThat(generated, Matchers.containsString("public HumanName getNameFirstRep()"));
        assertThat(generated, Matchers.containsString("public boolean hasName()"));
        assertThat(generated, Matchers.containsString("public Patient setName(List<HumanName> value)"));
    }

    @Test
    public void generateCreatesAccessorsForMultiTypeNonRepeatingAttribute() throws Exception {
        final var topLevelClass = newTopLevelClass("Observation");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "value", "value",
                AccessorGenerationMode.MULTI_TYPE_NON_REPEATING,
                BASE_TYPE, Optional.empty(),
                mappedType("string", STRING_TYPE), mappedType("integer", INTEGER_TYPE))));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Observation.java");
        assertThat(generated, Matchers.containsString("public Type getValue()"));
        assertThat(generated, Matchers.containsString("public StringType getValueString()"));
        assertThat(generated, Matchers.containsString("public IntegerType getValueInteger()"));
        assertThat(generated, Matchers.containsString("public boolean hasValue()"));
        assertThat(generated, Matchers.containsString("public boolean hasValueStringType()"));
        assertThat(generated, Matchers.containsString("public boolean hasValueIntegerType()"));
        assertThat(generated, Matchers.containsString("public Patient setValue(Base value) throws FHIRException"));
        assertThat(generated, Matchers.containsString("public Patient setValue(StringType value)"));
        assertThat(generated, Matchers.containsString("Type mismatch: The type StringType was expected"));
        assertThat(generated, Matchers.containsString("Unsupported type %s for element Observation.value"));
    }

    @Test
    public void generateCreatesAccessorsForMultiTypeRepeatingAttribute() throws Exception {
        final var topLevelClass = newTopLevelClass("Observation");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "component", "component",
                AccessorGenerationMode.MULTI_TYPE_REPEATING,
                BACKBONE_TYPE, Optional.empty(), mappedType("string", BACKBONE_TYPE))));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Observation.java");
        assertThat(generated, Matchers.containsString("private List<BackboneElement> component;"));
        assertThat(generated, Matchers.containsString("public BackboneElement addComponentString()"));
        assertThat(generated, Matchers.containsString("public Patient addComponent(BackboneElement value)"));
        assertThat(generated, Matchers.containsString("public List<BackboneElement> getComponent()"));
        assertThat(generated, Matchers.containsString("public boolean hasComponent()"));
        assertThat(generated, Matchers.containsString("public Patient setComponent(List<BackboneElement> value)"));
        assertThat(generated, Matchers.containsString("if (name.equals(\"componentString\"))"));
    }

    @Test
    public void generateCreatesFactoryMethodForFixedValueRules() throws Exception {
        final var child = fixedValueRule("Observation.extension.url", "url", STRING_TYPE,
                Optional.of("http://example.org"), true, Optional.empty(), ImmutableList.<IFixedValueRule>of());
        final var nested = fixedValueRule("Observation.extension", "extension", EXTENSION_TYPE,
                Optional.empty(), false, Optional.empty(), ImmutableList.of(child));
        final var literal = fixedValueRule("Observation.status", "status", ENUMERATION_TYPE,
                Optional.of("ObservationObservationStatus.FINAL"), true, Optional.of("status"),
                ImmutableList.<IFixedValueRule>of());
        final var text = fixedValueRule("Observation.id", "id", STRING_TYPE,
                Optional.of("12345"), false, Optional.empty(), ImmutableList.<IFixedValueRule>of());

        final var topLevelClass = newTopLevelClass("Observation");
        Mockito.when(topLevelClass.getFixedValueRules())
                .thenReturn(ImmutableList.of(literal, text, nested));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Observation.java");
        assertThat(generated, Matchers.containsString("public static Observation create()"));
        assertThat(generated, Matchers.containsString("final var _result = new Observation();"));
        assertThat(generated, Matchers.containsString(
                "final var status_status = new Enumeration(ObservationObservationStatus.FINAL);"));
        assertThat(generated, Matchers.containsString("final var id = new StringType(\"12345\");"));
        assertThat(generated, Matchers.containsString("final var extension = new Extension();"));
        assertThat(generated, Matchers.containsString("extension.setProperty(\"url\", url);"));
        assertThat(generated, Matchers.containsString("_result.setProperty(\"extension\", extension);"));
        assertThat(generated, Matchers.containsString("return _result;"));
    }

    @Test
    public void generateCreatesExtensionSupportForPrimitiveDerivedTypes() throws Exception {
        final var extension = newAttribute("value", "value",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.of(JAVA_STRING), mappedType("string", STRING_TYPE));
        Mockito.when(extension.isExtension()).thenReturn(true);
        Mockito.when(extension.getExtensionUrl())
                .thenReturn(Optional.of("http://example.org/fhir/StructureDefinition/ext-value"));

        final var modifierExtension = newAttribute("modifierValue", "modifierValue",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.of(JAVA_STRING), mappedType("string", STRING_TYPE));
        Mockito.when(modifierExtension.isModifierExtension()).thenReturn(true);
        Mockito.when(modifierExtension.getExtensionUrl())
                .thenReturn(Optional.of("http://example.org/fhir/StructureDefinition/modifier-value"));

        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(extension, modifierExtension));

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.containsString("public List<Extension> getExtension()"));
        assertThat(generated, Matchers.containsString("public boolean hasExtension()"));
        assertThat(generated, Matchers.containsString("public List<Extension> getModifierExtension()"));
        assertThat(generated, Matchers.containsString("public boolean hasModifierExtension()"));
        assertThat(generated, Matchers.containsString("http://example.org/fhir/StructureDefinition/ext-value"));
        assertThat(generated, Matchers.containsString("hasExtension |= this.hasModifierValue();"));
    }

    @Test
    public void generateSkipsExtensionSupportWithoutExtensionAttributes() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);

        this.codeEmitter.generate(topLevelClass);

        final var generated = readGeneratedFile("Patient.java");
        assertThat(generated, Matchers.not(Matchers.containsString("getExtension")));
        assertThat(generated, Matchers.not(Matchers.containsString("hasModifierExtension")));
    }

    // ------------------------------------------------------------------
    // edge cases and error scenarios
    // ------------------------------------------------------------------

    @Test
    public void generateFailsForNestedClassAnnotatedAsResource() throws Exception {
        final var topLevelClass = newTopLevelClass("Observation");
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of(
                newNestedClass("ObservationComponent", "Observation.component", ClassAnnotation.RESOURCE, false)));

        try {
            this.codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for a nested @ResourceDef class");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString(
                    "Adding @ResourceDef annotations to nested classes is not supported at the moment."));
        }
    }

    @Test
    public void generateFailsWhenPrimitiveTypeIsMissingForPrimitiveAttribute() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "birthDate", "birthDate",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.empty(), mappedType("date", STRING_TYPE))));

        try {
            this.codeEmitter.generate(topLevelClass);
            fail("Expected the generation to fail because the primitive type is missing");
        } catch (final NoSuchElementException e) {
            // Optional.orElseThrow() without arguments – documents current behaviour
        }
    }

    @Test
    public void generateFailsWhenModelTypeIsNotMappedToJavaType() throws Exception {
        final var topLevelClass = newTopLevelClass("Observation");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "value", "value",
                AccessorGenerationMode.MULTI_TYPE_NON_REPEATING,
                BASE_TYPE, Optional.empty(), mappedType("string", null))));

        try {
            this.codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for an unmapped model type");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("must have been mapped to a Java type"));
        }
    }

    @Test
    public void generateFailsWhenModelTypeDoesNotReferToAClass() throws Exception {
        final var topLevelClass = newTopLevelClass("Observation");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "value", "value",
                AccessorGenerationMode.MULTI_TYPE_NON_REPEATING,
                BASE_TYPE, Optional.empty(),
                mappedType("string", ParameterizedTypeName.get(LIST_TYPE, STRING_TYPE))));

        try {
            this.codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for a non-class model type");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("Model type must refer to a class"));
        }
    }

    @Test
    public void generateFailsWhenMultiTypeModelTypeHasNoTypeCode() throws Exception {
        final var topLevelClass = newTopLevelClass("Observation");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "component", "component",
                AccessorGenerationMode.MULTI_TYPE_REPEATING,
                BACKBONE_TYPE, Optional.empty(), mappedType(null, BACKBONE_TYPE))));

        try {
            this.codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for a model type without type code");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("without a type code"));
            assertThat(e.getMessage(), Matchers.containsString("component"));
        }
    }

    @Test
    public void generateFailsWhenSingleTypeModelTypeHasNoTypeCode() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "gender", "gender",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                CODEABLE_CONCEPT_TYPE, Optional.empty(), mappedType(null, CODEABLE_CONCEPT_TYPE))));

        try {
            this.codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for a model type without type code");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("without a type code"));
        }
    }

    @Test
    public void generateFailsWhenExtensionUrlIsMissing() throws Exception {
        final var extension = newAttribute("value", "value",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.of(JAVA_STRING), mappedType("string", STRING_TYPE));
        Mockito.when(extension.isExtension()).thenReturn(true);

        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(extension));

        try {
            this.codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for an extension without URL");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString(
                    "is marked as an extension but does not provide an extension URL"));
        }
    }

    @Test
    public void generateFailsWhenModifierExtensionUrlIsMissing() throws Exception {
        final var modifierExtension = newAttribute("modifierValue", "modifierValue",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.of(JAVA_STRING), mappedType("string", STRING_TYPE));
        Mockito.when(modifierExtension.isModifierExtension()).thenReturn(true);

        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.isDerivedFromPrimitiveType()).thenReturn(true);
        Mockito.when(topLevelClass.getAttributes()).thenReturn(ImmutableList.of(modifierExtension));

        try {
            this.codeEmitter.generate(topLevelClass);
            fail("Expected a GeneratorException for a modifier extension without URL");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString(
                    "is marked as an extension but does not provide an extension URL"));
        }
    }

    @Test
    public void generateWrapsIOExceptionIntoGeneratorException() throws Exception {
        final var blocker = Files.createFile(this.outputDirectory.resolve("blocker"));
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getOutputPath()).thenReturn(blocker.resolve("nested").toString());

        try {
            this.codeEmitter.generate(topLevelClass);
            fail("Expected the generation to fail because the output path cannot be created");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to write generated implementation"));
            assertThat(e.getMessage(), Matchers.containsString("de.fhlintstone.generated.Patient"));
            assertTrue("The original IOException must be kept as cause", e.getCause() instanceof IOException);
        }
    }

    @Test(expected = NullPointerException.class)
    public void generateFailsForNullTopLevelClass() throws Exception {
        this.codeEmitter.generate(null);
    }

    @Test(expected = NullPointerException.class)
    public void generateFailsForNullOutputPath() throws Exception {
        final var topLevelClass = newTopLevelClass("Patient");
        Mockito.when(topLevelClass.getOutputPath()).thenReturn(null);
        this.codeEmitter.generate(topLevelClass);
    }

    // ------------------------------------------------------------------
    // dependency-free private helpers (reached reflectively)
    // ------------------------------------------------------------------

    private String invokeFormatString(final Object value) throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod("getFormatString", Object.class);
        method.setAccessible(true);
        return (String) method.invoke(this.codeEmitter, new Object[] { value });
    }

    private String invokeFormatString(final Object[] value) throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod("getFormatString", Object[].class);
        method.setAccessible(true);
        return (String) method.invoke(this.codeEmitter, new Object[] { value });
    }

    private String invokeMethodName(final String prefix, final IClassAttribute attribute) throws Exception {
        final Method method =
                CodeEmitter.class.getDeclaredMethod("getMethodName", String.class, IClassAttribute.class);
        method.setAccessible(true);
        return (String) method.invoke(this.codeEmitter, prefix, attribute);
    }

    private String invokeMethodName(final String prefix, final IClassAttribute attribute, final String suffix)
            throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod(
                "getMethodName", String.class, IClassAttribute.class, String.class);
        method.setAccessible(true);
        return (String) method.invoke(this.codeEmitter, prefix, attribute, suffix);
    }

    private String invokeAdderForNewSingleTypeName(final IClassAttribute attribute) throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod("getAdderForNewSingleTypeName", IClassAttribute.class);
        method.setAccessible(true);
        return (String) method.invoke(this.codeEmitter, attribute);
    }

    private String invokeGetterForSingleElementTypeName(final IClassAttribute attribute) throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod("getGetterForSingleElementTypeName", IClassAttribute.class);
        method.setAccessible(true);
        return (String) method.invoke(this.codeEmitter, attribute);
    }

    private String invokeAdderForNewMultiTypeName(final IClassAttribute attribute, final IMappedType modelType)
            throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod(
                "getAdderForNewMultiTypeName", IClassAttribute.class, IMappedType.class);
        method.setAccessible(true);
        return (String) method.invoke(this.codeEmitter, attribute, modelType);
    }

    private String invokeMappedModelType(final IMappedType modelType) throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod("getMappedModelType", IMappedType.class);
        method.setAccessible(true);
        return ((TypeName) method.invoke(this.codeEmitter, modelType)).toString();
    }

    @Test
    public void formatStringSelectsPlaceholderDependingOnValueType() throws Exception {
        assertEquals("$S", invokeFormatString("some text"));
        assertEquals("$T.class", invokeFormatString(STRING_TYPE));
        assertEquals("$L", invokeFormatString(42));
    }

    @Test
    public void formatStringSelectsPlaceholderDependingOnArrayElementType() throws Exception {
        assertEquals("{ $S, $S }", invokeFormatString(new String[] { "a", "b" }));
        assertEquals("{ $T.class }", invokeFormatString(new TypeName[] { STRING_TYPE }));
        assertEquals("{ $L }", invokeFormatString(new Integer[] { 7 }));
        assertEquals("{  }", invokeFormatString(new String[0]));
    }

    @Test
    public void methodNameHelpersFollowJavaNamingConventions() throws Exception {
        final var attribute = newAttribute("birthDate", "birthDate",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.of(JAVA_STRING), mappedType("date", STRING_TYPE));

        assertEquals("getBirthDate", invokeMethodName("get", attribute));
        assertEquals("setBirthDate", invokeMethodName("set", attribute));
        assertEquals("addBirthDate", invokeMethodName("add", attribute));
        assertEquals("getBirthDateElement", invokeMethodName("get", attribute, "Element"));
        assertEquals("hasBirthDivElement", invokeMethodName("has", attribute, "Element"));
    }

    @Test
    public void adderAndGetterNamesDependOnPrimitiveTypeOfAttribute() throws Exception {
        final var primitiveAttribute = newAttribute("birthDate", "birthDate",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                STRING_TYPE, Optional.of(JAVA_STRING), mappedType("date", STRING_TYPE));
        final var elementAttribute = newAttribute("name", "name",
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                HUMAN_NAME_TYPE, Optional.empty(), mappedType("HumanName", HUMAN_NAME_TYPE));

        assertEquals("addBirthDateElement", invokeAdderForNewSingleTypeName(primitiveAttribute));
        assertEquals("addName", invokeAdderForNewSingleTypeName(elementAttribute));
        assertEquals("getBirthDateElement", invokeGetterForSingleElementTypeName(primitiveAttribute));
        assertEquals("getName", invokeGetterForSingleElementTypeName(elementAttribute));
    }

    @Test
    public void multiTypeAdderNameIsDerivedFromTypeCode() throws Exception {
        final var attribute = newAttribute("component", "component",
                AccessorGenerationMode.MULTI_TYPE_REPEATING,
                BACKBONE_TYPE, Optional.empty(), mappedType("string", BACKBONE_TYPE));

        assertEquals("addComponentString", invokeAdderForNewMultiTypeName(attribute, mappedType("string", BACKBONE_TYPE)));
    }

    @Test
    public void multiTypeAdderNameFailsWithoutTypeCode() throws Exception {
        final var attribute = newAttribute("component", "component",
                AccessorGenerationMode.MULTI_TYPE_REPEATING,
                BACKBONE_TYPE, Optional.empty(), mappedType("string", BACKBONE_TYPE));

        try {
            invokeAdderForNewMultiTypeName(attribute, mappedType(null, BACKBONE_TYPE));
            fail("Expected a GeneratorException for a model type without type code");
        } catch (final InvocationTargetException e) {
            assertTrue(e.getCause() instanceof GeneratorException);
            assertThat(e.getCause().getMessage(), Matchers.containsString("without a type code"));
        }
    }

    @Test
    public void mappedModelTypeIsResolvedOrReportedAsError() throws Exception {
        assertEquals(STRING_TYPE.toString(), invokeMappedModelType(mappedType("string", STRING_TYPE)));

        try {
            invokeMappedModelType(mappedType("string", null));
            fail("Expected a GeneratorException for an unmapped model type");
        } catch (final InvocationTargetException e) {
            assertTrue(e.getCause() instanceof GeneratorException);
            assertThat(e.getCause().getMessage(), Matchers.containsString("must have been mapped to a Java type"));
        }
    }
}
