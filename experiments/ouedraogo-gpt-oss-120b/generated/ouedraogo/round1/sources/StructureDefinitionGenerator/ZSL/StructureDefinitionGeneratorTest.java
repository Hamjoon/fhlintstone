package de.fhlintstone.generator.structuredefinition;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;


import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.generator.structuredefinition.code.FixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureClassInstantiation;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Before;
import org.junit.Test;

import java.net.URI;
import java.util.*;
import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionGeneratorTest {

    private StructureDefinitionGenerator generator;
    private StubFrameworkLocator stubLocator;
    private StubCodeEmitter stubEmitter;
    private StubProcessConfiguration stubConfig;

    @Before
    public void setUp() {
        stubLocator = new StubFrameworkLocator();
        stubEmitter = new StubCodeEmitter();
        stubConfig = new StubProcessConfiguration();
        generator = new StructureDefinitionGenerator(stubLocator, stubEmitter);
    }

    /* -----------------------------------------------------------------------
     * Helper stub implementations
     * ----------------------------------------------------------------------- */

    /** Very small stub for IFrameworkTypeLocator used in all tests. */
    private static class StubFrameworkLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return ImmutableList.of(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element,
                java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return ImmutableList.of(); }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return TypeName.get(String.class); }
        @Override public TypeName getConfigurationType() { return TypeName.get(Object.class); }
        @Override public TypeName getBackboneElementType() { return TypeName.get(Object.class); }
        @Override public TypeName getExtensionType() { return TypeName.get(Object.class); }
        @Override public TypeName getBaseType() { return TypeName.get(Object.class); }
        @Override public TypeName getGenericType() { return TypeName.get(Object.class); }
        @Override public TypeName getCodingType() { return TypeName.get(Object.class); }
        @Override public TypeName getPropertyType() { return TypeName.get(Object.class); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.of("castTo"+targetType.toString()); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { return URI.create(reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) { return URI.create(reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub for ICodeEmitter that simply records the generated class. */
    private static class StubCodeEmitter implements ICodeEmitter {
        ITopLevelClass generated;

        @Override
        public void generate(ITopLevelClass topLevelClass) throws GeneratorException {
            this.generated = topLevelClass;
        }
    }

    /** Stub ProcessConfiguration providing a dummy output path. */
    private static class StubProcessConfiguration extends ProcessConfiguration {
        // The real ProcessConfiguration likely has a constructor; we rely on the default one.
        // We add a public method matching the usage in StructureDefinitionGenerator.
        public java.nio.file.Path getOutputPath() {
            return java.nio.file.Paths.get("dummy-output");
        }

        @Override
        public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI) {
            return Optional.empty();
        }
    }

    /** Simple implementation of ITypeInformation used for testing. */
    private static class StubTypeInformation implements ITypeInformation {
        private final TypeName typeName;
        private final Optional<StructureDefinitionClassConfiguration> topLevelConfig;
        private final Optional<NestedClassConfiguration> nestedConfig;
        private final Optional<TypeName> parentTypeName;
        private final ImmutableList<ITypeAttribute> attributes;
        private final ImmutableList<ITypeFixedValue> fixedValues;
        private final ImmutableList<ITypeInformation> nestedTypes;
        private final URI resourceURI;
        private final String definitionName;
        private final Optional<String> description;

        StubTypeInformation(TypeName typeName,
                            Optional<StructureDefinitionClassConfiguration> topLevelConfig,
                            Optional<NestedClassConfiguration> nestedConfig,
                            Optional<TypeName> parentTypeName,
                            ImmutableList<ITypeAttribute> attributes,
                            ImmutableList<ITypeFixedValue> fixedValues,
                            ImmutableList<ITypeInformation> nestedTypes,
                            URI resourceURI,
                            String definitionName,
                            Optional<String> description) {
            this.typeName = typeName;
            this.topLevelConfig = topLevelConfig;
            this.nestedConfig = nestedConfig;
            this.parentTypeName = parentTypeName;
            this.attributes = attributes;
            this.fixedValues = fixedValues;
            this.nestedTypes = nestedTypes;
            this.resourceURI = resourceURI;
            this.definitionName = definitionName;
            this.description = description;
        }

        @Override public URI getResourceURI() { return resourceURI; }
        @Override public de.fhlintstone.model.IBaseResource getResource() { return null; }
        @Override public Optional<String> getElementId() { return Optional.empty(); }
        @Override public boolean isGenerated() { return true; }
        @Override public String getDefinitionName() { return definitionName; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public TypeName getTypeName() { return typeName; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return Optional.empty(); }
        @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return topLevelConfig; }
        @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return nestedConfig; }
        @Override public Optional<TypeName> getParentTypeName() { return parentTypeName; }
        @Override public ImmutableList<ITypeAttribute> getAttributes() { return attributes; }
        @Override public ImmutableList<ITypeFixedValue> getFixedValues() { return fixedValues; }
        @Override public ImmutableList<ITypeInformation> getNestedTypes() { return nestedTypes; }
    }

    /** Simple implementation of ITypeAttribute for testing various scenarios. */
    private static class StubTypeAttribute implements ITypeAttribute {
        private final String javaName;
        private final String fhirName;
        private final String elementId;
        private final int min;
        private final int max;
        private final TypeName attributeType;
        private final ImmutableCollection<IMappedType> modelTypes;
        private final boolean extension;
        private final boolean modifier;
        private final Optional<String> extensionUrl;
        private final Optional<String> definition;
        private final Optional<String> shortDefinition;
        private final Optional<String> bindingValueSet;

        StubTypeAttribute(String javaName, String fhirName, String elementId,
                         int min, int max, TypeName attributeType,
                         ImmutableCollection<IMappedType> modelTypes,
                         boolean extension, boolean modifier,
                         Optional<String> extensionUrl,
                         Optional<String> definition,
                         Optional<String> shortDefinition,
                         Optional<String> bindingValueSet) {
            this.javaName = javaName;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.min = min;
            this.max = max;
            this.attributeType = attributeType;
            this.modelTypes = modelTypes;
            this.extension = extension;
            this.modifier = modifier;
            this.extensionUrl = extensionUrl;
            this.definition = definition;
            this.shortDefinition = shortDefinition;
            this.bindingValueSet = bindingValueSet;
        }

        @Override public String getJavaName() { return javaName; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public IElementDefinitionAccessor getElement() { return null; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public ImmutableCollection<IMappedType> getModelTypes() { return modelTypes; }
        @Override public boolean isExtension() { return extension; }
        @Override public boolean isModifier() { return modifier; }
        @Override public Optional<String> getExtensionUrl() { return extensionUrl; }
        @Override public Optional<String> getDefinition() { return definition; }
        @Override public Optional<String> getShortDefinition() { return shortDefinition; }
        @Override public Optional<String> getBindingValueSet() { return bindingValueSet; }
    }

    /** Minimal IMappedType implementation. */
    private static class StubMappedType implements IMappedType {
        private final Optional<String> typeCode;

        StubMappedType(Optional<String> typeCode) {
            this.typeCode = typeCode;
        }

        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return typeCode; }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return Optional.empty(); }
    }

    /** Simple ITypeFixedValue implementation for simple and complex cases. */
    private static class StubFixedValue implements ITypeFixedValue {
        private final boolean complex;
        private final String elementId;
        private final String elementPath;
        private final String localName;
        private final TypeName type;
        private final Optional<StringifiedValue> value;
        private final ImmutableList<ITypeFixedValue> componentValues;

        StubFixedValue(boolean complex,
                       String elementId,
                       String elementPath,
                       String localName,
                       TypeName type,
                       Optional<StringifiedValue> value,
                       ImmutableList<ITypeFixedValue> componentValues) {
            this.complex = complex;
            this.elementId = elementId;
            this.elementPath = elementPath;
            this.localName = localName;
            this.type = type;
            this.value = value;
            this.componentValues = componentValues;
        }

        @Override public boolean isComplex() { return complex; }
        @Override public String getElementId() { return elementId; }
        @Override public String getElementPath() { return elementPath; }
        @Override public String getLocalName() { return localName; }
        @Override public TypeName getType() { return type; }
        @Override public Optional<StringifiedValue> getValue() { return value; }
        @Override public ImmutableList<ITypeFixedValue> getComponentValues() { return componentValues; }
    }

    /** Helper to create a StringifiedValue. */
    private static StringifiedValue makeStringifiedValue(String value, boolean literal) {
        return new StringifiedValue(value, literal);
    }

    /* -----------------------------------------------------------------------
     * Tests for private helper methods (accessed via reflection)
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetAttributeDescription_AllPresent() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.of("Full definition."),
                Optional.of("Short definition."),
                Optional.empty());

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributeDescription", ITypeAttribute.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Optional<String> result = (Optional<String>) m.invoke(generator, attr);

        String expected = "Short definition.\n\nFull definition.";
        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    public void testGetAttributeDescription_NonePresent() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributeDescription", ITypeAttribute.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Optional<String> result = (Optional<String>) m.invoke(generator, attr);

        assertTrue(result.isPresent());
        assertTrue(result.get().contains("FHIR element fhirName"));
    }

    @Test
    public void testGetAttributeAnnotations_Combinations() throws Exception {
        // attribute with extension, definition, and binding
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                1, 1, TypeName.get(String.class),
                ImmutableList.of(),
                true, true,
                Optional.of("http://example.org/ext"),
                Optional.of("Definition text."),
                Optional.of("Short text."),
                Optional.of("http://example.org/valueset")
        );

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributeAnnotations", ITypeAttribute.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<IClassAttributeAnnotation> annotations = (Collection<IClassAttributeAnnotation>) m.invoke(generator, attr);

        // Should contain @Child, @Extension, @Description, @Binding
        assertEquals(4, annotations.size());

        // Verify presence of each annotation type by class name
        Set<String> names = new HashSet<>();
        for (IClassAttributeAnnotation ann : annotations) {
            names.add(ann.getAnnotation().simpleName());
        }
        assertTrue(names.contains("Child"));
        assertTrue(names.contains("Extension"));
        assertTrue(names.contains("Description"));
        assertTrue(names.contains("Binding"));
    }

    @Test
    public void testGenerateAttributeAnnotationChild_MinMaxAndModifier() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "myFhir", "elemId",
                2, 3, TypeName.get(String.class),
                ImmutableList.of(new StubMappedType(Optional.of("typeA")), new StubMappedType(Optional.of("typeB"))),
                false, true,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("generateAttributeAnnotationChild", ITypeAttribute.class);
        m.setAccessible(true);
        IClassAttributeAnnotation ann = (IClassAttributeAnnotation) m.invoke(generator, attr);

        // Verify annotation class
        assertEquals("Child", ann.getAnnotation().simpleName());

        // Verify parameters
        Map<String, Object> params = ann.getParameters();
        assertEquals("myFhir", params.get("name"));
        assertEquals(2, params.get("min"));
        assertEquals(3, params.get("max"));
        assertEquals(Boolean.TRUE, params.get("modifier"));
        // 'type' parameter should be an array with two entries (typeA, typeB)
        Object typeParam = params.get("type");
        assertTrue(typeParam instanceof TypeName[]);
        TypeName[] types = (TypeName[]) typeParam;
        assertEquals(2, types.length);
    }

    @Test
    public void testGenerateAttributeAnnotationExtension() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                true, true,
                Optional.of("http://example.org/ext"),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("generateAttributeAnnotationExtension", ITypeAttribute.class);
        m.setAccessible(true);
        IClassAttributeAnnotation ann = (IClassAttributeAnnotation) m.invoke(generator, attr);

        assertEquals("Extension", ann.getAnnotation().simpleName());
        Map<String, Object> params = ann.getParameters();
        assertEquals("http://example.org/ext", params.get("url"));
        assertEquals(Boolean.TRUE, params.get("isModifier"));
    }

    @Test
    public void testGenerateAttributeAnnotationDescription() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.of("Full definition."),
                Optional.of("Short definition."),
                Optional.empty()
        );

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("generateAttributeAnnotationDescription", ITypeAttribute.class);
        m.setAccessible(true);
        IClassAttributeAnnotation ann = (IClassAttributeAnnotation) m.invoke(generator, attr);

        assertEquals("Description", ann.getAnnotation().simpleName());
        Map<String, Object> params = ann.getParameters();
        assertEquals("Full definition.", params.get("value"));
        assertEquals("Short definition.", params.get("shortDefinition"));
    }

    @Test
    public void testGenerateAttributeAnnotationBinding() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.of("http://example.org/valueset")
        );

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("generateAttributeAnnotationBinding", ITypeAttribute.class);
        m.setAccessible(true);
        IClassAttributeAnnotation ann = (IClassAttributeAnnotation) m.invoke(generator, attr);

        assertEquals("Binding", ann.getAnnotation().simpleName());
        Map<String, Object> params = ann.getParameters();
        assertEquals("http://example.org/valueset", params.get("valueSet"));
    }

    @Test
    public void testGetAttributePrimitiveType_ListReturnsEmpty() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 5, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributePrimitiveType", ITypeAttribute.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Optional<TypeName> result = (Optional<TypeName>) m.invoke(generator, attr);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetAttributeCollectionType_RepeatingPrimitive() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 3, TypeName.get(int.class), // primitive int
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributeCollectionType", ITypeAttribute.class, ClassName.class);
        m.setAccessible(true);
        TypeName result = (TypeName) m.invoke(generator, attr, ClassName.get(java.util.List.class));
        assertTrue(result instanceof com.palantir.javapoet.ParameterizedTypeName);
        com.palantir.javapoet.ParameterizedTypeName param = (com.palantir.javapoet.ParameterizedTypeName) result;
        // primitive int should be boxed to Integer
        assertEquals(ClassName.get(Integer.class), param.typeArguments.get(0));
    }

    @Test
    public void testGetAttributeAccessorGenerationMode_VariousScenarios() throws Exception {
        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributeAccessorGenerationMode", ITypeAttribute.class, Optional.class);
        m.setAccessible(true);

        // 1. Single type, non‑repeating, primitive
        ITypeAttribute a1 = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        AccessorGenerationMode mode1 = (AccessorGenerationMode) m.invoke(generator, a1, Optional.of(TypeName.get(String.class)));
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE, mode1);

        // 2. Single type, repeating, non‑primitive
        ITypeAttribute a2 = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 5, TypeName.get(Object.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        AccessorGenerationMode mode2 = (AccessorGenerationMode) m.invoke(generator, a2, Optional.empty());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT, mode2);

        // 3. Multi‑type, non‑repeating
        ITypeAttribute a3 = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 1, TypeName.get(Object.class),
                ImmutableList.of(new StubMappedType(Optional.of("typeA")), new StubMappedType(Optional.of("typeB"))),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        AccessorGenerationMode mode3 = (AccessorGenerationMode) m.invoke(generator, a3, Optional.empty());
        assertEquals(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING, mode3);

        // 4. Multi‑type, repeating
        ITypeAttribute a4 = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 2, TypeName.get(Object.class),
                ImmutableList.of(new StubMappedType(Optional.of("typeA")), new StubMappedType(Optional.of("typeB"))),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        AccessorGenerationMode mode4 = (AccessorGenerationMode) m.invoke(generator, a4, Optional.empty());
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING, mode4);
    }

    @Test
    public void testGetPropertyTypes() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 1, TypeName.get(Object.class),
                ImmutableList.of(
                        new StubMappedType(Optional.of("typeA")),
                        new StubMappedType(Optional.empty()),
                        new StubMappedType(Optional.of("typeB"))
                ),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getPropertyTypes", ITypeAttribute.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Iterable<String> result = (Iterable<String>) m.invoke(generator, attr);
        List<String> list = new ArrayList<>();
        result.forEach(list::add);
        assertEquals(Arrays.asList("typeA", "typeB"), list);
    }

    @Test
    public void testGetBaseCastingMethod_DelegatesToLocator() throws Exception {
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "elemId",
                0, 1, ClassName.get("pkg", "MyType"),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getBaseCastingMethod", ITypeAttribute.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Optional<String> result = (Optional<String>) m.invoke(generator, attr);
        assertTrue(result.isPresent());
        assertTrue(result.get().contains("MyType"));
    }

    @Test
    public void testCreateFixedValues_SimpleAndComplex() throws Exception {
        // simple fixed value
        ITypeFixedValue simple = new StubFixedValue(
                false,
                "simpleId",
                "Patient.simple",
                "simple",
                TypeName.get(String.class),
                Optional.of(makeStringifiedValue("ABC", true)),
                ImmutableList.of()
        );

        // complex fixed value with a component
        ITypeFixedValue component = new StubFixedValue(
                false,
                "compId",
                "Patient.complex.component",
                "component",
                TypeName.get(String.class),
                Optional.of(makeStringifiedValue("XYZ", false)),
                ImmutableList.of()
        );
        ITypeFixedValue complex = new StubFixedValue(
                true,
                "complexId",
                "Patient.complex",
                "complex",
                TypeName.get(Object.class),
                Optional.empty(),
                ImmutableList.of(component)
        );

        ITypeInformation typeInfo = new StubTypeInformation(
                ClassName.get("pkg", "Patient"),
                Optional.empty(),
                Optional.empty(),
                Optional.of(ClassName.get("base", "Base")),
                ImmutableList.of(),
                ImmutableList.of(simple, complex),
                ImmutableList.of(),
                URI.create("urn:example"),
                "Patient",
                Optional.empty()
        );

        TopLevelClass topLevel = TopLevelClass.builder()
                .withOutputPath(java.nio.file.Paths.get("out"))
                .withClassName(ClassName.get("pkg", "Patient"))
                .withSuperclassName(ClassName.get("base", "Base"))
                .withAbstractClass(false)
                .withDerivedFromPrimitiveType(false)
                .withStructureDefinitionURL("urn:example")
                .withStructureDefinitionName("Patient")
                .withDescription(Optional.empty())
                .withClassAnnotation(Optional.empty())
                .build();

        java.lang.reflect.Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("createFixedValues", ClassData.class, ITypeInformation.class);
        m.setAccessible(true);
        m.invoke(generator, topLevel, typeInfo);

        // Expect three rules: simple, complex (as parent), component (as child)
        assertEquals(3, topLevel.getFixedValueRules().size());

        // Verify simple rule
        IFixedValueRule simpleRule = topLevel.getFixedValueRules().stream()
                .filter(r -> r.getPropertyName().equals("simple"))
                .findFirst()
                .orElseThrow();
        assertEquals("Patient.simple", simpleRule.getPath());
        assertTrue(simpleRule.isLiteral());
        assertEquals("ABC", simpleRule.getValue().orElse(null));

        // Verify complex rule has a property (component)
        IFixedValueRule complexRule = topLevel.getFixedValueRules().stream()
                .filter(r -> r.getPropertyName().equals("complex"))
                .findFirst()
                .orElseThrow();
        assertEquals(1, complexRule.getProperties().size());
        IFixedValueRule compRule = complexRule.getProperties().get(0);
        assertEquals("component", compRule.getPropertyName());
        assertEquals("Patient.complex.component", compRule.getPath());
        assertFalse(compRule.isLiteral());
        assertEquals("XYZ", compRule.getValue().orElse(null));
    }

    /* -----------------------------------------------------------------------
     * Tests for public generate() method (happy path & error path)
     * ----------------------------------------------------------------------- */

    @Test
    public void testGenerate_HappyPath_CreatesTopLevelClassAndCallsEmitter() throws Exception {
        // Prepare a simple attribute (non‑repeating, primitive)
        ITypeAttribute attr = new StubTypeAttribute(
                "name", "name", "name",
                0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.of("The name of the patient."),
                Optional.of("Patient name."),
                Optional.empty()
        );

        ITypeInformation typeInfo = new StubTypeInformation(
                ClassName.get("pkg", "Patient"),
                Optional.of(new StructureDefinitionClassConfiguration() {
                    @Override public StructureClassInstantiation getInstantiation() { return StructureClassInstantiation.DEFAULT; }
                }),
                Optional.empty(),
                Optional.of(ClassName.get("base", "DomainResource")),
                ImmutableList.of(attr),
                ImmutableList.of(),
                ImmutableList.of(),
                URI.create("http://example.org/StructureDefinition/Patient"),
                "Patient",
                Optional.of("Patient resource")
        );

        generator.generate(stubConfig, typeInfo);

        // Verify that the emitter received a TopLevelClass with the attribute
        assertNotNull(stubEmitter.generated);
        assertTrue(stubEmitter.generated instanceof TopLevelClass);
        TopLevelClass generated = (TopLevelClass) stubEmitter.generated;
        assertEquals(1, generated.getAttributes().size());
        IClassAttribute generatedAttr = generated.getAttributes().get(0);
        assertEquals("name", generatedAttr.getName());
        assertEquals("Patient", generated.getStructureDefinitionName());
    }

    @Test(expected = GeneratorException.class)
    public void testGenerate_NonClassName_ThrowsException() throws Exception {
        ITypeInformation badInfo = new StubTypeInformation(
                TypeName.get(String.class), // not a ClassName
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of(),
                URI.create("urn:bad"),
                "Bad",
                Optional.empty()
        );

        generator.generate(stubConfig, badInfo);
    }
}
