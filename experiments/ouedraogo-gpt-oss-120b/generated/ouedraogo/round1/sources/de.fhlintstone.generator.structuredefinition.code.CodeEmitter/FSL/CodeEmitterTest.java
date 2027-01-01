package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.accessors.implementations.IMappedType;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import com.palantir.javapoet.TypeSpec.Builder;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.utilities.StringUtilities;
import java.io.File;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CodeEmitterTest {

    /** Minimal stub for {@link IClassAttribute}. */
    private static class StubClassAttribute implements IClassAttribute {
        private final String name;
        private final String fhirName;
        private final String elementId;
        private final Optional<TypeName> primitiveType;
        private final TypeName attributeType;
        private final TypeName actualType;
        private final TypeName creationType;
        private final ImmutableCollection<IMappedType> modelTypes;
        private final ImmutableCollection<String> propertyTypes;
        private final boolean multiType;
        private final boolean repeating;
        private final AccessorGenerationMode accessorMode;
        private final Optional<String> description;
        private final Optional<String> extensionUrl;
        private final boolean isExtension;
        private final boolean isModifierExtension;
        private final Optional<String> baseCastingMethod;
        private final int min;
        private final int max;
        private final Optional<String> definition;
        private final ImmutableList<IClassAttributeAnnotation> annotations;

        StubClassAttribute(String name,
                           String fhirName,
                           String elementId,
                           Optional<TypeName> primitiveType,
                           TypeName attributeType,
                           TypeName actualType,
                           TypeName creationType,
                           ImmutableCollection<IMappedType> modelTypes,
                           ImmutableCollection<String> propertyTypes,
                           boolean multiType,
                           boolean repeating,
                           AccessorGenerationMode accessorMode,
                           Optional<String> description,
                           Optional<String> extensionUrl,
                           boolean isExtension,
                           boolean isModifierExtension,
                           Optional<String> baseCastingMethod,
                           int min,
                           int max,
                           Optional<String> definition,
                           ImmutableList<IClassAttributeAnnotation> annotations) {
            this.name = name;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.primitiveType = primitiveType;
            this.attributeType = attributeType;
            this.actualType = actualType;
            this.creationType = creationType;
            this.modelTypes = modelTypes;
            this.propertyTypes = propertyTypes;
            this.multiType = multiType;
            this.repeating = repeating;
            this.accessorMode = accessorMode;
            this.description = description;
            this.extensionUrl = extensionUrl;
            this.isExtension = isExtension;
            this.isModifierExtension = isModifierExtension;
            this.baseCastingMethod = baseCastingMethod;
            this.min = min;
            this.max = max;
            this.definition = definition;
            this.annotations = annotations;
        }

        @Override public String getName() { return name; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public Optional<String> getExtensionUrl() { return extensionUrl; }
        @Override public boolean isExtension() { return isExtension; }
        @Override public boolean isModifierExtension() { return isModifierExtension; }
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
        @Override public AccessorGenerationMode getAccessorGenerationMode() { return accessorMode; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public boolean isDerivedFromPrimitiveType() { return primitiveType.isPresent(); }
        @Override public Optional<String> getDefinition() { return definition; }
        @Override public ImmutableList<IClassAttributeAnnotation> getAnnotations() { return annotations; }
    }

    /** Minimal stub for {@link IMappedType}. */
    private static class StubMappedType implements IMappedType {
        private final Optional<String> typeCode;
        private final Optional<TypeName> type;

        StubMappedType(Optional<String> typeCode, Optional<TypeName> type) {
            this.typeCode = typeCode;
            this.type = type;
        }

        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return typeCode; }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return type; }
    }

    /** Minimal stub for {@link ITopLevelClass}. Only the methods needed for writeClassToFile are implemented. */
    private static class StubTopLevelClass implements ITopLevelClass {
        private final ClassName className;
        private final TypeName superClass;
        private final String outputPath;
        private final String structureDefinitionName;
        private final String structureDefinitionURL;

        StubTopLevelClass(ClassName className, TypeName superClass, String outputPath,
                          String structureDefinitionName, String structureDefinitionURL) {
            this.className = className;
            this.superClass = superClass;
            this.outputPath = outputPath;
            this.structureDefinitionName = structureDefinitionName;
            this.structureDefinitionURL = structureDefinitionURL;
        }

        @Override public ClassName getClassName() { return className; }
        @Override public TypeName getSuperclassName() { return superClass; }
        @Override public boolean isAbstractClass() { return false; }
        @Override public String getStructureDefinitionName() { return structureDefinitionName; }
        @Override public String getStructureDefinitionURL() { return structureDefinitionURL; }
        @Override public boolean isDerivedFromPrimitiveType() { return false; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return Optional.empty(); }
        @Override public ImmutableList<IClassAttribute> getAttributes() { return ImmutableList.of(); }
        @Override public ImmutableList<IFixedValueRule> getFixedValueRules() { return ImmutableList.of(); }
        @Override public String getOutputPath() { return outputPath; }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public ImmutableList<INestedClass> getNestedClasses() { return ImmutableList.of(); }
    }

    /** Helper to invoke a private method via reflection. */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testGetMethodNameWithoutSuffix() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);
        // Build a stub attribute with name "fooBar"
        StubClassAttribute attr = new StubClassAttribute(
                "fooBar", "fooBar", "fooBar", Optional.empty(),
                TypeName.OBJECT, TypeName.OBJECT, TypeName.OBJECT,
                ImmutableSet.of(), ImmutableSet.of(),
                false, false, AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                Optional.empty(), Optional.empty(), false, false,
                Optional.empty(), 0, 0, Optional.empty(),
                ImmutableList.of());

        String result = (String) invokePrivate(emitter, "getMethodName",
                new Class[]{String.class, IClassAttribute.class},
                "get", attr);
        assertEquals("getFooBar", result);
    }

    @Test
    public void testGetMethodNameWithSuffix() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);
        StubClassAttribute attr = new StubClassAttribute(
                "value", "value", "value", Optional.empty(),
                TypeName.OBJECT, TypeName.OBJECT, TypeName.OBJECT,
                ImmutableSet.of(), ImmutableSet.of(),
                false, false, AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                Optional.empty(), Optional.empty(), false, false,
                Optional.empty(), 0, 0, Optional.empty(),
                ImmutableList.of());

        String result = (String) invokePrivate(emitter, "getMethodName",
                new Class[]{String.class, IClassAttribute.class, String.class},
                "set", attr, "Element");
        assertEquals("setValueElement", result);
    }

    @Test
    public void testGetAdderForNewSingleTypeName_PrimitivePresent() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);
        // attribute with primitive type present
        StubClassAttribute attr = new StubClassAttribute(
                "myField", "myField", "myField",
                Optional.of(TypeName.INT), // primitive type present
                TypeName.INT.box(), TypeName.INT.box(), TypeName.ARRAY,
                ImmutableSet.of(), ImmutableSet.of(),
                false, false, AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE,
                Optional.empty(), Optional.empty(), false, false,
                Optional.empty(), 0, 0, Optional.empty(),
                ImmutableList.of());

        String methodName = (String) invokePrivate(emitter, "getAdderForNewSingleTypeName",
                new Class[]{IClassAttribute.class}, attr);
        assertEquals("addMyFieldElement", methodName);
    }

    @Test
    public void testGetAdderForNewSingleTypeName_ElementOnly() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);
        // attribute without primitive type
        StubClassAttribute attr = new StubClassAttribute(
                "myField", "myField", "myField",
                Optional.empty(),
                ClassName.get("org.hl7.fhir.r4.model", "StringType"),
                ClassName.get("org.hl7.fhir.r4.model", "StringType"),
                ClassName.get("java.util", "ArrayList"),
                ImmutableSet.of(), ImmutableSet.of(),
                false, false, AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT,
                Optional.empty(), Optional.empty(), false, false,
                Optional.empty(), 0, 0, Optional.empty(),
                ImmutableList.of());

        String methodName = (String) invokePrivate(emitter, "getAdderForNewSingleTypeName",
                new Class[]{IClassAttribute.class}, attr);
        assertEquals("addMyField", methodName);
    }

    @Test
    public void testGetAdderForNewMultiTypeName_Success() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);
        // model type with a type code
        StubMappedType modelType = new StubMappedType(Optional.of("String"), Optional.of(ClassName.get("org.hl7.fhir.r4.model", "StringType")));
        StubClassAttribute attr = new StubClassAttribute(
                "myMulti", "myMulti", "myMulti",
                Optional.empty(),
                ClassName.get("org.hl7.fhir.r4.model", "Type"),
                ClassName.get("org.hl7.fhir.r4.model", "Type"),
                ClassName.get("java.util", "ArrayList"),
                ImmutableSet.of(modelType), ImmutableSet.of(),
                true, true, AccessorGenerationMode.MULTI_TYPE_REPEATING,
                Optional.empty(), Optional.empty(), false, false,
                Optional.empty(), 0, 0, Optional.empty(),
                ImmutableList.of());

        String methodName = (String) invokePrivate(emitter, "getAdderForNewMultiTypeName",
                new Class[]{IClassAttribute.class, IMappedType.class},
                attr, modelType);
        assertEquals("addMyMultiString", methodName);
    }

    @Test(expected = GeneratorException.class)
    public void testGetAdderForNewMultiTypeName_MissingTypeCode() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);
        // model type without a type code
        StubMappedType modelType = new StubMappedType(Optional.empty(), Optional.of(ClassName.get("org.hl7.fhir.r4.model", "StringType")));
        StubClassAttribute attr = new StubClassAttribute(
                "myMulti", "myMulti", "myMulti",
                Optional.empty(),
                ClassName.get("org.hl7.fhir.r4.model", "Type"),
                ClassName.get("org.hl7.fhir.r4.model", "Type"),
                ClassName.get("java.util", "ArrayList"),
                ImmutableSet.of(modelType), ImmutableSet.of(),
                true, true, AccessorGenerationMode.MULTI_TYPE_REPEATING,
                Optional.empty(), Optional.empty(), false, false,
                Optional.empty(), 0, 0, Optional.empty(),
                ImmutableList.of());

        // Should throw GeneratorException
        invokePrivate(emitter, "getAdderForNewMultiTypeName",
                new Class[]{IClassAttribute.class, IMappedType.class},
                attr, modelType);
    }

    @Test
    public void testGetFormatString_SimpleValues() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);

        String fmtString1 = (String) invokePrivate(emitter, "getFormatString",
                new Class[]{Object.class}, "hello");
        assertEquals("$S", fmtString1);

        TypeName tn = TypeName.INT.box();
        String fmtString2 = (String) invokePrivate(emitter, "getFormatString",
                new Class[]{Object.class}, tn);
        assertEquals("$T.class", fmtString2);

        String fmtString3 = (String) invokePrivate(emitter, "getFormatString",
                new Class[]{Object.class}, 42);
        assertEquals("$L", fmtString3);
    }

    @Test
    public void testGetFormatString_ArrayValues() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);

        // array of strings
        Object[] strs = new Object[]{"a", "b", "c"};
        String fmtStringStrArray = (String) invokePrivate(emitter, "getFormatString",
                new Class[]{Object[].class}, strs);
        assertEquals("{ $S, $S, $S }", fmtStringStrArray);

        // array of TypeName
        Object[] types = new Object[]{TypeName.INT, TypeName.BOOLEAN};
        String fmtStringTypeArray = (String) invokePrivate(emitter, "getFormatString",
                new Class[]{Object[].class}, types);
        assertEquals("{ $T.class, $T.class }", fmtStringTypeArray);

        // array of integers (fallback to $L)
        Object[] ints = new Object[]{1, 2, 3};
        String fmtStringIntArray = (String) invokePrivate(emitter, "getFormatString",
                new Class[]{Object[].class}, ints);
        assertEquals("{ $L, $L, $L }", fmtStringIntArray);
    }

    @Test
    public void testGetGetterForSingleElementTypeName_PrimitivePresent() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);
        // primitive present => suffix "Element"
        StubClassAttribute attr = new StubClassAttribute(
                "value", "value", "value",
                Optional.of(TypeName.INT), // primitive type present
                TypeName.INT.box(), TypeName.INT.box(), TypeName.OBJECT,
                ImmutableSet.of(), ImmutableSet.of(),
                false, false, AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                Optional.empty(), Optional.empty(), false, false,
                Optional.empty(), 0, 0, Optional.empty(),
                ImmutableList.of());

        String methodName = (String) invokePrivate(emitter, "getGetterForSingleElementTypeName",
                new Class[]{IClassAttribute.class}, attr);
        assertEquals("getValueElement", methodName);
    }

    @Test
    public void testGetGetterForSingleElementTypeName_ElementOnly() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);
        // no primitive => generic getter name
        StubClassAttribute attr = new StubClassAttribute(
                "status", "status", "status",
                Optional.empty(),
                ClassName.get("org.hl7.fhir.r4.model", "CodeableConcept"),
                ClassName.get("org.hl7.fhir.r4.model", "CodeableConcept"),
                ClassName.get("java.util", "ArrayList"),
                ImmutableSet.of(), ImmutableSet.of(),
                false, false, AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                Optional.empty(), Optional.empty(), false, false,
                Optional.empty(), 0, 0, Optional.empty(),
                ImmutableList.of());

        // The generic getter name is derived via getGetterForGenericMultiTypeName which simply calls getMethodName("get", attr)
        String methodName = (String) invokePrivate(emitter, "getGetterForSingleElementTypeName",
                new Class[]{IClassAttribute.class}, attr);
        assertEquals("getStatus", methodName);
    }

    @Test
    public void testWriteClassToFileCreatesFile() throws Exception {
        // Prepare a temporary directory
        File tempDir = new File(System.getProperty("java.io.tmpdir"), "codeemitter-test-" + System.nanoTime());
        assertTrue(tempDir.mkdir());

        // Define class name and output path
        ClassName className = ClassName.get("com.example.generated", "MyGenerated");
        TypeName superClass = ClassName.get("org.hl7.fhir.r4.model", "DomainResource");
        String outputPath = tempDir.getAbsolutePath();

        StubTopLevelClass topLevel = new StubTopLevelClass(className, superClass, outputPath,
                "MyStructure", "http://example.org/fhir/StructureDefinition/MyStructure");

        // Build a simple TypeSpec.Builder (no fields/methods)
        Builder builder = TypeSpec.classBuilder(className)
                .superclass(superClass)
                .addModifiers(javax.lang.model.element.Modifier.PUBLIC);

        CodeEmitter emitter = new CodeEmitter(null, null);
        // invoke private writeClassToFile
        invokePrivate(emitter, "writeClassToFile",
                new Class[]{TypeSpec.Builder.class, ITopLevelClass.class},
                builder, topLevel);

        // Verify that a .java file was written
        File generatedFile = new File(outputPath, "MyGenerated.java");
        assertTrue("Generated file should exist", generatedFile.exists());

        // Clean up
        generatedFile.delete();
        tempDir.delete();
    }

    @Test
    public void testGetGetterForGenericMultiTypeName() throws Exception {
        CodeEmitter emitter = new CodeEmitter(null, null);
        StubClassAttribute attr = new StubClassAttribute(
                "code", "code", "code",
                Optional.empty(),
                TypeName.OBJECT, TypeName.OBJECT, TypeName.OBJECT,
                ImmutableSet.of(), ImmutableSet.of(),
                false, false, AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                Optional.empty(), Optional.empty(), false, false,
                Optional.empty(), 0, 0, Optional.empty(),
                ImmutableList.of());

        String methodName = (String) invokePrivate(emitter, "getGetterForGenericMultiTypeName",
                new Class[]{IClassAttribute.class}, attr);
        assertEquals("getCode", methodName);
    }
}
