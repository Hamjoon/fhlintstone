package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.fhir.ClassAnnotation;


import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassData;
import de.fhlintstone.generator.structuredefinition.code.IClassData;
import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class CodeEmitterTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations required for the tests.
     *  -------------------------------------------------------------------- */

    /** Stub for IAccessorProvider – not used by the parts we test. */
    private static class StubAccessorProvider implements IAccessorProvider {
        @Override public Object provideStructureDefinitionAccessor(Object r) { throw new UnsupportedOperationException(); }
        @Override public Object provideStructureDefinitionAccessor(URI uri) { throw new UnsupportedOperationException(); }
        @Override public Object provideValueSetAccessor(Object r) { throw new UnsupportedOperationException(); }
        @Override public Object provideValueSetAccessor(URI uri) { throw new UnsupportedOperationException(); }
        @Override public Object provideCodeSystemAccessor(Object r) { throw new UnsupportedOperationException(); }
        @Override public Object provideCodeSystemAccessor(URI uri) { throw new UnsupportedOperationException(); }
    }

    /** Stub for IFrameworkTypeLocator – returns generic Object based types. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private static final ClassName OBJECT = ClassName.get(Object.class);
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public Collection<IMappedType> determineModelTypes(Object element) { return Collections.emptyList(); }
        @Override public Collection<IMappedType> determineModelTypes(Object element,
                                                                      java.util.function.Function<URI, Optional<TypeName>> preferred) { return Collections.emptyList(); }
        @Override public TypeName getPrimitiveType(Object type) { return OBJECT; }
        @Override public TypeName getConfigurationType() { return OBJECT; }
        @Override public TypeName getBackboneElementType() { return OBJECT; }
        @Override public TypeName getExtensionType() { return OBJECT; }
        @Override public TypeName getBaseType() { return OBJECT; }
        @Override public TypeName getGenericType() { return OBJECT; }
        @Override public TypeName getCodingType() { return OBJECT; }
        @Override public TypeName getPropertyType() { return OBJECT; }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { return URI.create(reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) { return URI.create(reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Simple immutable implementation of IClassAttribute used in tests. */
    private static class SimpleClassAttribute implements IClassAttribute {
        private final String name;
        private final String fhirName;
        private final String elementId;
        private final TypeName attributeType;
        private final TypeName actualType;
        private final TypeName creationType;
        private final Optional<TypeName> primitiveType;
        private final AccessorGenerationMode mode;
        private final boolean repeating;
        private final boolean multiType;
        private final boolean extension;
        private final boolean modifierExtension;
        private final int min;
        private final int max;
        private final Optional<String> description;
        private final Optional<String> definition;
        private final Optional<String> extensionUrl;

        SimpleClassAttribute(String name,
                             String fhirName,
                             String elementId,
                             TypeName attributeType,
                             TypeName actualType,
                             TypeName creationType,
                             Optional<TypeName> primitiveType,
                             AccessorGenerationMode mode,
                             boolean repeating,
                             boolean multiType,
                             boolean extension,
                             boolean modifierExtension,
                             int min,
                             int max,
                             Optional<String> description,
                             Optional<String> definition,
                             Optional<String> extensionUrl) {
            this.name = name;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.attributeType = attributeType;
            this.actualType = actualType;
            this.creationType = creationType;
            this.primitiveType = primitiveType;
            this.mode = mode;
            this.repeating = repeating;
            this.multiType = multiType;
            this.extension = extension;
            this.modifierExtension = modifierExtension;
            this.min = min;
            this.max = max;
            this.description = description;
            this.definition = definition;
            this.extensionUrl = extensionUrl;
        }

        @Override public String getName() { return name; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public Optional<String> getExtensionUrl() { return extensionUrl; }
        @Override public boolean isExtension() { return extension; }
        @Override public boolean isModifierExtension() { return modifierExtension; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public TypeName getActualType() { return actualType; }
        @Override public TypeName getCreationType() { return creationType; }
        @Override public Optional<TypeName> getPrimitiveType() { return primitiveType; }
        @Override public Collection<IMappedType> getModelTypes() { return Collections.emptyList(); }
        @Override public Collection<String> getPropertyTypes() { return Collections.emptyList(); }
        @Override public Optional<String> getBaseCastingMethod() { return Optional.empty(); }
        @Override public boolean isMultiType() { return multiType; }
        @Override public boolean isRepeating() { return repeating; }
        @Override public AccessorGenerationMode getAccessorGenerationMode() { return mode; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public boolean isDerivedFromPrimitiveType() { return false; }
        @Override public Optional<String> getDefinition() { return definition; }
        @Override public Collection<IClassAttributeAnnotation> getAnnotations() { return Collections.emptyList(); }
    }

    /** Simple immutable implementation of IClassData (used for both top‑level and nested). */
    private static class SimpleClassData implements IClassData {
        private final ClassName className;
        private final TypeName superClass;
        private final boolean abstractClass;
        private final String sdName;
        private final String sdUrl;
        private final boolean derivedFromPrimitive;
        private final Optional<ClassAnnotation> classAnnotation;
        private final List<IClassAttribute> attributes;
        private final List<IFixedValueRule> fixedRules;

        SimpleClassData(ClassName className,
                        TypeName superClass,
                        boolean abstractClass,
                        String sdName,
                        String sdUrl,
                        boolean derivedFromPrimitive,
                        Optional<ClassAnnotation> classAnnotation,
                        List<IClassAttribute> attributes,
                        List<IFixedValueRule> fixedRules) {
            this.className = className;
            this.superClass = superClass;
            this.abstractClass = abstractClass;
            this.sdName = sdName;
            this.sdUrl = sdUrl;
            this.derivedFromPrimitive = derivedFromPrimitive;
            this.classAnnotation = classAnnotation;
            this.attributes = attributes;
            this.fixedRules = fixedRules;
        }

        @Override public ClassName getClassName() { return className; }
        @Override public TypeName getSuperclassName() { return superClass; }
        @Override public boolean isAbstractClass() { return abstractClass; }
        @Override public String getStructureDefinitionName() { return sdName; }
        @Override public String getStructureDefinitionURL() { return sdUrl; }
        @Override public boolean isDerivedFromPrimitiveType() { return derivedFromPrimitive; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        @Override public List<IClassAttribute> getAttributes() { return attributes; }
        @Override public List<IFixedValueRule> getFixedValueRules() { return fixedRules; }
    }

    /** Simple implementation of ITopLevelClass. */
    private static class SimpleTopLevelClass extends SimpleClassData implements ITopLevelClass {
        private final String outputPath;
        private final Optional<String> description;
        private final List<INestedClass> nestedClasses;

        SimpleTopLevelClass(String simpleName,
                            String outputPath,
                            Optional<String> description,
                            Optional<ClassAnnotation> classAnnotation,
                            List<IClassAttribute> attributes,
                            List<INestedClass> nestedClasses) {
            super(ClassName.get("generated", simpleName),
                  ClassName.get(Object.class), // superclass placeholder
                  false,
                  simpleName,
                  "http://example.org/"+simpleName,
                  false,
                  classAnnotation,
                  attributes,
                  Collections.emptyList());
            this.outputPath = outputPath;
            this.description = description;
            this.nestedClasses = nestedClasses;
        }

        SimpleTopLevelClass(String simpleName, String outputPath) {
            this(simpleName, outputPath, Optional.empty(), Optional.empty(),
                 Collections.emptyList(), Collections.emptyList());
        }

        @Override public String getOutputPath() { return outputPath; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public List<INestedClass> getNestedClasses() { return nestedClasses; }
    }

    /** Simple implementation of INestedClass. */
    private static class SimpleNestedClass extends SimpleClassData implements INestedClass {
        private final String elementId;

        SimpleNestedClass(String simpleName,
                          String elementId,
                          Optional<ClassAnnotation> classAnnotation,
                          List<IClassAttribute> attributes) {
            super(ClassName.get("generated", simpleName),
                  ClassName.get(Object.class),
                  false,
                  simpleName,
                  "http://example.org/"+simpleName,
                  false,
                  classAnnotation,
                  attributes,
                  Collections.emptyList());
            this.elementId = elementId;
        }

        @Override public String getElementId() { return elementId; }
    }

    /** Stub for IFixedValueRule – returns empty (no fixed values). */
    private static class StubFixedValueRule implements IFixedValueRule {
        @Override public String getPath() { return ""; }
        @Override public String getPropertyName() { return ""; }
        @Override public Optional<String> getPrefix() { return Optional.empty(); }
        @Override public TypeName getPropertyType() { return ClassName.get(Object.class); }
        @Override public Optional<String> getValue() { return Optional.empty(); }
        @Override public boolean isLiteral() { return false; }
        @Override public List<IFixedValueRule> getProperties() { return Collections.emptyList(); }
    }

    /** -----------------------------------------------------------------------
     *  Test cases.
     *  -------------------------------------------------------------------- */

    /** Helper to read a generated file as a string. */
    private static String readFile(File f) throws Exception {
        return new String(Files.readAllBytes(f.toPath()));
    }

    /** 1. Basic generation – file is created and contains the class declaration. */
    @Test
    public void testGenerateCreatesFile() throws Exception {
        File tmpDir = Files.createTempDirectory("codeemitter_test1").toFile();
        tmpDir.deleteOnExit();
        String outputFile = new File(tmpDir, "SimpleResource.java").getAbsolutePath();

        ITopLevelClass top = new SimpleTopLevelClass("SimpleResource", outputFile);
        CodeEmitter emitter = new CodeEmitter(new StubAccessorProvider(), new StubFrameworkTypeLocator());

        emitter.generate(top);

        File generated = new File(outputFile);
        assertTrue("Generated file should exist", generated.exists());

        String content = readFile(generated);
        assertThat(content, Matchers.containsString("public class SimpleResource"));
    }

    /** 2. Generation with a @ResourceDef annotation – the annotation must be present. */
    @Test
    public void testGenerateAddsResourceDefAnnotation() throws Exception {
        File tmpDir = Files.createTempDirectory("codeemitter_test2").toFile();
        String outputFile = new File(tmpDir, "AnnotatedResource.java").getAbsolutePath();

        ITopLevelClass top = new SimpleTopLevelClass(
                "AnnotatedResource",
                outputFile,
                Optional.empty(),
                Optional.of(ClassAnnotation.RESOURCE),
                Collections.emptyList(),
                Collections.emptyList());

        CodeEmitter emitter = new CodeEmitter(new StubAccessorProvider(), new StubFrameworkTypeLocator());
        emitter.generate(top);

        String content = readFile(new File(outputFile));
        assertThat(content, Matchers.containsString("@ResourceDef"));
        assertThat(content, Matchers.containsString("profile = \"http://example.org/AnnotatedResource\""));
    }

    /** 3. Generation when the top‑level class is abstract – the class should be declared abstract. */
    @Test
    public void testGenerateAbstractTopLevelClass() throws Exception {
        File tmpDir = Files.createTempDirectory("codeemitter_test3").toFile();
        String outputFile = new File(tmpDir, "AbstractBase.java").getAbsolutePath();

        // Build an abstract top‑level class (no attributes, no nested classes)
        SimpleClassData abstractData = new SimpleClassData(
                ClassName.get("generated", "AbstractBase"),
                ClassName.get(Object.class),
                true,                                 // abstract
                "AbstractBase",
                "http://example.org/AbstractBase",
                false,
                Optional.empty(),
                Collections.emptyList(),
                Collections.emptyList());

        ITopLevelClass top = new SimpleTopLevelClass("AbstractBase", outputFile) {
            @Override public boolean isAbstractClass() { return true; }
        };

        // Use the same stub locator/provider
        CodeEmitter emitter = new CodeEmitter(new StubAccessorProvider(), new StubFrameworkTypeLocator());
        emitter.generate(top);

        String content = readFile(new File(outputFile));
        assertThat(content, Matchers.containsString("abstract class AbstractBase"));
    }

    /** 4. Nested class with @ResourceDef annotation – should raise GeneratorException. */
    @Test(expected = GeneratorException.class)
    public void testNestedClassResourceDefThrowsException() throws Exception {
        File tmpDir = Files.createTempDirectory("codeemitter_test4").toFile();
        String outputFile = new File(tmpDir, "ParentWithBadNested.java").getAbsolutePath();

        // Nested class that requests a RESOURCE annotation (unsupported for nested)
        INestedClass badNested = new SimpleNestedClass(
                "BadNested",
                "BadNestedElement",
                Optional.of(ClassAnnotation.RESOURCE),
                Collections.emptyList());

        ITopLevelClass top = new SimpleTopLevelClass(
                "ParentWithBadNested",
                outputFile,
                Optional.empty(),
                Optional.empty(),
                Collections.emptyList(),
                Collections.singletonList(badNested));

        CodeEmitter emitter = new CodeEmitter(new StubAccessorProvider(), new StubFrameworkTypeLocator());
        // This call must propagate the GeneratorException thrown from initializeNestedBuilder
        emitter.generate(top);
    }

    /** 5. Generation with a primitive attribute – verifies that a getter for the primitive
     *     value is generated (method name pattern: get{AttrName}). */
    @Test
    public void testGenerateWithPrimitiveAttribute() throws Exception {
        File tmpDir = Files.createTempDirectory("codeemitter_test5").toFile();
        String outputFile = new File(tmpDir, "WithPrimitive.java").getAbsolutePath();

        // Define a simple attribute representing a non‑repeating primitive (e.g., a string)
        SimpleClassAttribute attr = new SimpleClassAttribute(
                "title",                     // Java field name
                "title",                     // FHIR name
                "title",                     // element id
                ClassName.get(String.class),// attribute type (the element class, e.g., StringType)
                ClassName.get(String.class),// actual type (same for simplicity)
                ClassName.get(ArrayList.class), // creation type (list, not used for non‑repeating)
                Optional.of(ClassName.get(String.class)), // primitive type
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                false,                       // not repeating
                false,                       // not multi‑type
                false, false,
                0, 1,
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        ITopLevelClass top = new SimpleTopLevelClass(
                "WithPrimitive",
                outputFile,
                Optional.empty(),
                Optional.empty(),
                Collections.singletonList(attr),
                Collections.emptyList());

        CodeEmitter emitter = new CodeEmitter(new StubAccessorProvider(), new StubFrameworkTypeLocator());
        emitter.generate(top);

        String content = readFile(new File(outputFile));
        // The generated getter for the primitive should be named getTitle (attribute name capitalised)
        assertThat(content, Matchers.containsString("public String getTitle"));
    }

    /** 6. Edge case – top level class without any attributes nor nested classes. */
    @Test
    public void testGenerateMinimalClass() throws Exception {
        File tmpDir = Files.createTempDirectory("codeemitter_test6").toFile();
        String outputFile = new File(tmpDir, "Minimal.java").getAbsolutePath();

        ITopLevelClass top = new SimpleTopLevelClass("Minimal", outputFile);
        CodeEmitter emitter = new CodeEmitter(new StubAccessorProvider(), new StubFrameworkTypeLocator());

        emitter.generate(top);

        File generated = new File(outputFile);
        assertTrue(generated.exists());
        String content = readFile(generated);
        // The class should contain only the class declaration and the fhirType method.
        assertThat(content, Matchers.containsString("class Minimal"));
        assertThat(content, Matchers.containsString("public String fhirType"));
    }
}
