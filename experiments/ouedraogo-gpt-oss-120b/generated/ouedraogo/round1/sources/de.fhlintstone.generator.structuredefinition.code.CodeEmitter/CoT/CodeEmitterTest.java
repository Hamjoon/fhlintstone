package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.UnresolvableURIException;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableCollection;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.ClassAnnotation;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

public class CodeEmitterTest {

    private CodeEmitter codeEmitter;
    private SimpleAccessorProvider accessorProvider;
    private SimpleFrameworkTypeLocator frameworkLocator;

    @Before
    public void setUp() {
        accessorProvider = new SimpleAccessorProvider();
        frameworkLocator = new SimpleFrameworkTypeLocator();
        codeEmitter = new CodeEmitter(accessorProvider, frameworkLocator);
    }

    /**
     * Basic test that {@link CodeEmitter#generate(ITopLevelClass)} creates a Java file
     * with the expected class name and package when the supplied {@link ITopLevelClass}
     * contains no attributes or nested classes.
     */
    @Test
    public void testGenerateCreatesFile() throws Exception {
        // arrange – a minimal top‑level class definition
        File tempDir = Files.createTempDirectory("codeemitter-test").toFile();
        tempDir.deleteOnExit();

        SimpleTopLevelClass topLevel = new SimpleTopLevelClass(
                ClassName.get("test.pkg", "GeneratedClass"),
                ClassName.get("org.hl7.fhir.r4.model", "Element"),
                false,
                "GeneratedClass",
                "http://example.org/StructureDefinition/GeneratedClass",
                Optional.empty(),               // no class annotation
                ImmutableList.of(),             // no attributes
                ImmutableList.of(),             // no fixed value rules
                ImmutableList.of(),             // no nested classes
                tempDir.getAbsolutePath() + File.separator + "GeneratedClass.java"
        );

        // act
        codeEmitter.generate(topLevel);

        // assert – file exists and contains the expected class declaration
        File generatedFile = new File(topLevel.getOutputPath());
        assertTrue("Generated file should exist", generatedFile.exists());

        String content = new String(Files.readAllBytes(generatedFile.toPath()));
        assertTrue("File should contain the package declaration", content.contains("package test.pkg;"));
        assertTrue("File should contain the class declaration", content.contains("public class GeneratedClass"));
    }

    /**
     * Verify that a nested class annotated with {@link ClassAnnotation#RESOURCE}
     * triggers a {@link GeneratorException} – this is the behaviour defined in
     * {@code initializeNestedBuilder}.
     */
    @Test(expected = GeneratorException.class)
    public void testGenerateWithNestedResourceAnnotationThrowsException() throws Exception {
        // arrange – top‑level class with a single nested class that has a RESOURCE annotation
        File tempDir = Files.createTempDirectory("codeemitter-test-nested").toFile();
        tempDir.deleteOnExit();

        SimpleNestedClass nested = new SimpleNestedClass(
                ClassName.get("test.pkg", "NestedClass"),
                ClassName.get("org.hl7.fhir.r4.model", "BackboneElement"),
                false,
                "nestedElement",
                Optional.of(ClassAnnotation.RESOURCE), // illegal for nested classes
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of()
        );

        SimpleTopLevelClass topLevel = new SimpleTopLevelClass(
                ClassName.get("test.pkg", "ParentClass"),
                ClassName.get("org.hl7.fhir.r4.model", "Element"),
                false,
                "ParentClass",
                "http://example.org/StructureDefinition/ParentClass",
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of(nested),
                tempDir.getAbsolutePath() + File.separator + "ParentClass.java"
        );

        // act – should throw GeneratorException
        codeEmitter.generate(topLevel);
    }

    /**
     * Multi‑type, repeating attribute where the model type does **not** provide a
     * type code must cause a {@link GeneratorException}. The attribute is set to
     * {@link AccessorGenerationMode#MULTI_TYPE_REPEATING} so that the emitter
     * attempts to generate adder methods via {@code addAddersForNewMultiType},
     * which internally calls {@code getAdderForNewMultiTypeName} and validates the
     * presence of a type code.
     */
    @Test(expected = GeneratorException.class)
    public void testGenerateWithMultiTypeRepeatingMissingTypeCodeThrowsException() throws Exception {
        // arrange – attribute with a model type lacking a type code
        SimpleMappedType modelTypeWithoutCode = new SimpleMappedType(
                Optional.empty(),    // type code absent -> triggers exception
                TypeName.get(String.class) // any concrete type is fine
        );

        SimpleClassAttribute multiRepeatingAttr = new SimpleClassAttribute(
                "myAttr",
                "myAttr",
                "myAttr",
                TypeName.get(String.class),      // attribute type
                TypeName.get(String.class),      // actual type
                TypeName.get(java.util.ArrayList.class), // creation type (list)
                Optional.empty(),                // no primitive type
                ImmutableCollection.of(modelTypeWithoutCode),
                ImmutableList.of("string"),      // property types (just for completeness)
                Optional.empty(),
                true,    // isMultiType
                true,    // isRepeating
                AccessorGenerationMode.MULTI_TYPE_REPEATING,
                0,
                1,
                false,
                Optional.empty(),
                ImmutableList.of()
        );

        File tempDir = Files.createTempDirectory("codeemitter-test-multi").toFile();
        tempDir.deleteOnExit();

        SimpleTopLevelClass topLevel = new SimpleTopLevelClass(
                ClassName.get("test.pkg", "MultiClass"),
                ClassName.get("org.hl7.fhir.r4.model", "Element"),
                false,
                "MultiClass",
                "http://example.org/StructureDefinition/MultiClass",
                Optional.empty(),
                ImmutableList.of(multiRepeatingAttr),
                ImmutableList.of(),
                ImmutableList.of(),
                tempDir.getAbsolutePath() + File.separator + "MultiClass.java"
        );

        // act – should throw GeneratorException because the type code is missing
        codeEmitter.generate(topLevel);
    }

    // -------------------------------------------------------------------------
    // Simple stub implementations for the required interfaces – these are
    // deliberately minimal and only provide the data needed for the tests.
    // -------------------------------------------------------------------------

    private static class SimpleAccessorProvider implements IAccessorProvider {
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(de.fhlintstone.accessors.model.IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(de.fhlintstone.accessors.model.IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(de.fhlintstone.accessors.model.IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { return null; }
    }

    private static class SimpleFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element) throws TypeLocatorException { return ImmutableCollection.of(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException { return ImmutableCollection.of(); }
        @Override public TypeName getPrimitiveType(de.fhlintstone.accessors.model.PrimitiveDatatype type) { return TypeName.get(String.class); }
        @Override public TypeName getConfigurationType() { return ClassName.get("ca.uhn.fhir.util", "Configuration"); }
        @Override public TypeName getBackboneElementType() { return ClassName.get("org.hl7.fhir.r4.model", "BackboneElement"); }
        @Override public TypeName getExtensionType() { return ClassName.get("org.hl7.fhir.r4.model", "Extension"); }
        @Override public TypeName getBaseType() { return ClassName.get("org.hl7.fhir.r4.model", "Base"); }
        @Override public TypeName getGenericType() { return TypeName.get(Object.class); }
        @Override public TypeName getCodingType() { return ClassName.get("org.hl7.fhir.r4.model", "Coding"); }
        @Override public TypeName getPropertyType() { return ClassName.get("org.hl7.fhir.r4.model", "Property"); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws java.net.URISyntaxException { return new URI(reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws java.net.URISyntaxException { return new URI(reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    private static class SimpleMappedType implements IMappedType {
        private final Optional<String> typeCode;
        private final TypeName type;

        SimpleMappedType(Optional<String> typeCode, TypeName type) {
            this.typeCode = typeCode;
            this.type = type;
        }

        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return typeCode; }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return Optional.of(type); }
    }

    private static class SimpleClassAttribute implements IClassAttribute {
        private final String name;
        private final String fhirName;
        private final String elementId;
        private final TypeName attributeType;
        private final TypeName actualType;
        private final TypeName creationType;
        private final Optional<TypeName> primitiveType;
        private final ImmutableCollection<IMappedType> modelTypes;
        private final ImmutableList<String> propertyTypes;
        private final Optional<String> baseCastingMethod;
        private final boolean multiType;
        private final boolean repeating;
        private final AccessorGenerationMode accessorGenerationMode;
        private final int min;
        private final int max;
        private final boolean derivedFromPrimitive;
        private final Optional<String> description;
        private final ImmutableList<IClassAttributeAnnotation> annotations;

        SimpleClassAttribute(String name,
                             String fhirName,
                             String elementId,
                             TypeName attributeType,
                             TypeName actualType,
                             TypeName creationType,
                             Optional<TypeName> primitiveType,
                             ImmutableCollection<IMappedType> modelTypes,
                             ImmutableList<String> propertyTypes,
                             Optional<String> baseCastingMethod,
                             boolean multiType,
                             boolean repeating,
                             AccessorGenerationMode accessorGenerationMode,
                             int min,
                             int max,
                             boolean derivedFromPrimitive,
                             Optional<String> description,
                             ImmutableList<IClassAttributeAnnotation> annotations) {
            this.name = name;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.attributeType = attributeType;
            this.actualType = actualType;
            this.creationType = creationType;
            this.primitiveType = primitiveType;
            this.modelTypes = modelTypes;
            this.propertyTypes = propertyTypes;
            this.baseCastingMethod = baseCastingMethod;
            this.multiType = multiType;
            this.repeating = repeating;
            this.accessorGenerationMode = accessorGenerationMode;
            this.min = min;
            this.max = max;
            this.derivedFromPrimitive = derivedFromPrimitive;
            this.description = description;
            this.annotations = annotations;
        }

        @Override public String getName() { return name; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
        @Override public boolean isExtension() { return false; }
        @Override public boolean isModifierExtension() { return false; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public TypeName getActualType() { return actualType; }
        @Override public TypeName getCreationType() { return creationType; }
        @Override public Optional<TypeName> getPrimitiveType() { return primitiveType; }
        @Override public ImmutableCollection<IMappedType> getModelTypes() { return modelTypes; }
        @Override public ImmutableCollection<String> getPropertyTypes() { return propertyTypes; }
        @Override public Optional<String> getBaseCastingMethod() { return baseCastingMethod; }
        @Override public boolean isMultiType() { return multiType; }
        @Override public boolean isRepeating() { return repeating; }
        @Override public AccessorGenerationMode getAccessorGenerationMode() { return accessorGenerationMode; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public boolean isDerivedFromPrimitiveType() { return derivedFromPrimitive; }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public ImmutableList<IClassAttributeAnnotation> getAnnotations() { return annotations; }
    }

    private static class SimpleTopLevelClass implements ITopLevelClass {
        private final ClassName className;
        private final TypeName superClassName;
        private final boolean abstractClass;
        private final String structureDefinitionName;
        private final String structureDefinitionURL;
        private final Optional<ClassAnnotation> classAnnotation;
        private final ImmutableList<IClassAttribute> attributes;
        private final ImmutableList<IFixedValueRule> fixedValueRules;
        private final ImmutableList<INestedClass> nestedClasses;
        private final String outputPath;

        SimpleTopLevelClass(ClassName className,
                            TypeName superClassName,
                            boolean abstractClass,
                            String structureDefinitionName,
                            String structureDefinitionURL,
                            Optional<ClassAnnotation> classAnnotation,
                            ImmutableList<IClassAttribute> attributes,
                            ImmutableList<IFixedValueRule> fixedValueRules,
                            ImmutableList<INestedClass> nestedClasses,
                            String outputPath) {
            this.className = className;
            this.superClassName = superClassName;
            this.abstractClass = abstractClass;
            this.structureDefinitionName = structureDefinitionName;
            this.structureDefinitionURL = structureDefinitionURL;
            this.classAnnotation = classAnnotation;
            this.attributes = attributes;
            this.fixedValueRules = fixedValueRules;
            this.nestedClasses = nestedClasses;
            this.outputPath = outputPath;
        }

        @Override public ClassName getClassName() { return className; }
        @Override public TypeName getSuperclassName() { return superClassName; }
        @Override public boolean isAbstractClass() { return abstractClass; }
        @Override public String getStructureDefinitionName() { return structureDefinitionName; }
        @Override public String getStructureDefinitionURL() { return structureDefinitionURL; }
        @Override public boolean isDerivedFromPrimitiveType() { return false; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        @Override public ImmutableList<IClassAttribute> getAttributes() { return attributes; }
        @Override public ImmutableList<IFixedValueRule> getFixedValueRules() { return fixedValueRules; }
        @Override public String getOutputPath() { return outputPath; }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public ImmutableList<INestedClass> getNestedClasses() { return nestedClasses; }
    }

    private static class SimpleNestedClass implements INestedClass {
        private final ClassName className;
        private final TypeName superClassName;
        private final boolean abstractClass;
        private final String elementId;
        private final Optional<ClassAnnotation> classAnnotation;
        private final ImmutableList<IClassAttribute> attributes;
        private final ImmutableList<IFixedValueRule> fixedValueRules;
        private final ImmutableList<INestedClass> nestedClasses; // not used for nested class itself

        SimpleNestedClass(ClassName className,
                          TypeName superClassName,
                          boolean abstractClass,
                          String elementId,
                          Optional<ClassAnnotation> classAnnotation,
                          ImmutableList<IClassAttribute> attributes,
                          ImmutableList<IFixedValueRule> fixedValueRules,
                          ImmutableList<INestedClass> nestedClasses) {
            this.className = className;
            this.superClassName = superClassName;
            this.abstractClass = abstractClass;
            this.elementId = elementId;
            this.classAnnotation = classAnnotation;
            this.attributes = attributes;
            this.fixedValueRules = fixedValueRules;
            this.nestedClasses = nestedClasses;
        }

        @Override public ClassName getClassName() { return className; }
        @Override public TypeName getSuperclassName() { return superClassName; }
        @Override public boolean isAbstractClass() { return abstractClass; }
        @Override public String getStructureDefinitionName() { return className.simpleName(); }
        @Override public String getStructureDefinitionURL() { return ""; }
        @Override public boolean isDerivedFromPrimitiveType() { return false; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        @Override public ImmutableList<IClassAttribute> getAttributes() { return attributes; }
        @Override public ImmutableList<IFixedValueRule> getFixedValueRules() { return fixedValueRules; }
        @Override public String getElementId() { return elementId; }
        @Override public ImmutableList<INestedClass> getNestedClasses() { return nestedClasses; }
    }
}
