package de.fhlintstone.generator.structuredefinition;
import org.hamcrest.Description;


import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.ParameterizedTypeName;
import org.junit.Test;

import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class StructureDefinitionGeneratorTest {

    /** -----------------------------------------------------------------------
     *  Simple stub implementations used throughout the test suite
     *  ---------------------------------------------------------------------*/

    /** Minimal {@link IFrameworkTypeLocator} implementation – only the methods
     *  exercised by the generator are given concrete behaviour. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Set<TypeName> primitiveFrameworkTypes;
        private final Map<TypeName, Optional<String>> castingMethods;

        StubFrameworkTypeLocator(Set<TypeName> primitiveFrameworkTypes,
                                 Map<TypeName, Optional<String>> castingMethods) {
            this.primitiveFrameworkTypes = primitiveFrameworkTypes;
            this.castingMethods = castingMethods;
        }

        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(
                de.fhlintstone.accessors.model.IElementDefinitionAccessor element) { return null; }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(
                de.fhlintstone.accessors.model.IElementDefinitionAccessor element,
                java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return null; }
        @Override public TypeName getPrimitiveType(de.fhlintstone.accessors.model.PrimitiveDatatype type) { return null; }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getBackboneElementType() { return null; }
        @Override public TypeName getExtensionType() { return null; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return null; }
        @Override public TypeName getCodingType() { return null; }
        @Override public TypeName getPropertyType() { return null; }

        @Override
        public boolean isDerivedFromPrimitiveType(TypeName type) {
            return primitiveFrameworkTypes.contains(type);
        }

        @Override
        public Optional<String> getBaseCastingMethod(TypeName targetType) {
            return castingMethods.getOrDefault(targetType, Optional.empty());
        }

        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { return null; }
        @Override public URI makeAbsoluteValueSetReference(String reference) { return null; }
        @Override
        public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) {
            // For the test we treat any framework type that is present in the
            // primitiveFrameworkTypes set as a primitive.
            return primitiveFrameworkTypes.contains(frameworkType) ? Optional.of(frameworkType) : Optional.empty();
        }
    }

    /** Very small {@link ITypeAttribute} stub – only the getters required by the
     *  generator are implemented. */
    private static class StubTypeAttribute implements ITypeAttribute {
        private final String javaName;
        private final String fhirName;
        private final String elementId;
        private final TypeName attributeType;
        private final int min;
        private final int max;
        private final boolean extension;
        private final boolean modifier;
        private final Optional<String> extensionUrl;
        private final Optional<String> definition;
        private final Optional<String> shortDefinition;
        private final Optional<String> bindingValueSet;
        private final List<IMappedType> modelTypes;

        StubTypeAttribute(String javaName,
                          String fhirName,
                          String elementId,
                          TypeName attributeType,
                          int min,
                          int max,
                          boolean extension,
                          boolean modifier,
                          Optional<String> extensionUrl,
                          Optional<String> definition,
                          Optional<String> shortDefinition,
                          Optional<String> bindingValueSet,
                          List<IMappedType> modelTypes) {
            this.javaName = javaName;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.attributeType = attributeType;
            this.min = min;
            this.max = max;
            this.extension = extension;
            this.modifier = modifier;
            this.extensionUrl = extensionUrl;
            this.definition = definition;
            this.shortDefinition = shortDefinition;
            this.bindingValueSet = bindingValueSet;
            this.modelTypes = modelTypes;
        }

        @Override public String getJavaName() { return javaName; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public de.fhlintstone.accessors.model.IElementDefinitionAccessor getElement() { return null; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> getModelTypes() {
            return com.google.common.collect.ImmutableList.copyOf(modelTypes);
        }
        @Override public boolean isExtension() { return extension; }
        @Override public boolean isModifier() { return modifier; }
        @Override public Optional<String> getExtensionUrl() { return extensionUrl; }
        @Override public Optional<String> getDefinition() { return definition; }
        @Override public Optional<String> getShortDefinition() { return shortDefinition; }
        @Override public Optional<String> getBindingValueSet() { return bindingValueSet; }
    }

    /** Minimal {@link IMappedType} implementation – only {@link #getTypeCode()}
     *  is required for the tests that exercise {@code getPropertyTypes}. */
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

    /** Simple {@link ITypeFixedValue} stub – used for testing the recursive
     *  {@code createFixedValueRule} method. */
    private static class StubFixedValue implements ITypeFixedValue {
        private final boolean complex;
        private final String elementId;
        private final String elementPath;
        private final String localName;
        private final TypeName type;
        private final Optional<de.fhlintstone.accessors.model.StringifiedValue> value;
        private final List<ITypeFixedValue> componentValues;

        StubFixedValue(boolean complex,
                       String elementId,
                       String elementPath,
                       String localName,
                       TypeName type,
                       Optional<de.fhlintstone.accessors.model.StringifiedValue> value,
                       List<ITypeFixedValue> componentValues) {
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
        @Override public Optional<de.fhlintstone.accessors.model.StringifiedValue> getValue() { return value; }
        @Override public com.google.common.collect.ImmutableList<ITypeFixedValue> getComponentValues() {
            return com.google.common.collect.ImmutableList.copyOf(componentValues);
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper to invoke private methods via reflection
     *  ---------------------------------------------------------------------*/
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        java.lang.reflect.Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /** -----------------------------------------------------------------------
     *  Test cases
     *  ---------------------------------------------------------------------*/

    @Test
    public void testGetAttributeDescriptionBothPresent() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elementId",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.of("Full definition"),
                Optional.of("Short definition"),
                Optional.empty(),
                Collections.emptyList());

        @SuppressWarnings("unchecked")
        Optional<String> result = (Optional<String>) invokePrivate(
                generator,
                "getAttributeDescription",
                new Class[]{ITypeAttribute.class},
                attr);

        assertTrue(result.isPresent());
        assertEquals("Short definition\n\nFull definition", result.get());
    }

    @Test
    public void testGetAttributeDescriptionNonePresent() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elementId",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Collections.emptyList());

        @SuppressWarnings("unchecked")
        Optional<String> result = (Optional<String>) invokePrivate(
                generator,
                "getAttributeDescription",
                new Class[]{ITypeAttribute.class},
                attr);

        assertTrue(result.isPresent());
        assertTrue(result.get().contains("FHIR element fhirName"));
    }

    @Test
    public void testGetAttributeAnnotationsAllKinds() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        List<IMappedType> modelTypes = List.of(new StubMappedType(Optional.of("type1")));

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elementId",
                TypeName.INT, 1, 2,
                true, true,
                Optional.of("http://example.org/ext"),
                Optional.of("def"),
                Optional.of("short"),
                Optional.of("http://example.org/valueset"),
                modelTypes);

        @SuppressWarnings("unchecked")
        Collection<IClassAttributeAnnotation> ann = (Collection<IClassAttributeAnnotation>) invokePrivate(
                generator,
                "getAttributeAnnotations",
                new Class[]{ITypeAttribute.class},
                attr);

        // Expected: Child, Extension, Description, Binding = 4
        assertEquals(4, ann.size());

        // Verify that each expected annotation type is present
        Set<Class<?>> types = new HashSet<>();
        for (IClassAttributeAnnotation a : ann) {
            types.add(a.getAnnotation().reflectionClass());
        }
        assertTrue(types.contains(ClassName.get(Child.class)));
        assertTrue(types.contains(ClassName.get(Extension.class)));
        assertTrue(types.contains(ClassName.get(Description.class)));
        assertTrue(types.contains(ClassName.get(Binding.class)));
    }

    @Test
    public void testGenerateAttributeAnnotationChildSimple() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        // single model type, min=0, max=1, not a modifier
        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "myFhir", "elementId",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                List.of(new StubMappedType(Optional.of("typeCode")))
        );

        IClassAttributeAnnotation annotation = (IClassAttributeAnnotation) invokePrivate(
                generator,
                "generateAttributeAnnotationChild",
                new Class[]{ITypeAttribute.class},
                attr);

        // Verify parameters
        assertEquals("myFhir", annotation.getParameters().get("name"));
        assertFalse(annotation.getParameters().containsKey("min"));
        assertFalse(annotation.getParameters().containsKey("max"));
        assertFalse(annotation.getParameters().containsKey("modifier"));
        // No "type" param because only one model type
        assertFalse(annotation.getParameters().containsKey("type"));
    }

    @Test
    public void testGenerateAttributeAnnotationChildComplex() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        // multiple model types, min=1, max=5, modifier=true
        List<IMappedType> modelTypes = List.of(
                new StubMappedType(Optional.of("typeA")),
                new StubMappedType(Optional.of("typeB"))
        );

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "myFhir", "elementId",
                TypeName.INT, 1, 5,
                false, true,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                modelTypes
        );

        IClassAttributeAnnotation annotation = (IClassAttributeAnnotation) invokePrivate(
                generator,
                "generateAttributeAnnotationChild",
                new Class[]{ITypeAttribute.class},
                attr);

        Map<String, Object> params = annotation.getParameters();

        assertEquals("myFhir", params.get("name"));
        assertEquals(1, params.get("min"));
        assertEquals(5, params.get("max"));
        assertEquals(Boolean.TRUE, params.get("modifier"));
        // "type" param should be an array of TypeName
        assertTrue(params.get("type") instanceof TypeName[]);
        TypeName[] types = (TypeName[]) params.get("type");
        assertEquals(2, types.length);
    }

    @Test
    public void testGenerateAttributeAnnotationExtension() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 1,
                true, true,
                Optional.of("http://example.org/ext"),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Collections.emptyList());

        IClassAttributeAnnotation annotation = (IClassAttributeAnnotation) invokePrivate(
                generator,
                "generateAttributeAnnotationExtension",
                new Class[]{ITypeAttribute.class},
                attr);

        Map<String, Object> params = annotation.getParameters();
        assertEquals("http://example.org/ext", params.get("url"));
        assertEquals(Boolean.TRUE, params.get("isModifier"));
    }

    @Test
    public void testGenerateAttributeAnnotationDescriptionBothPresent() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.of("Full definition"),
                Optional.of("Short def"),
                Optional.empty(),
                Collections.emptyList());

        IClassAttributeAnnotation annotation = (IClassAttributeAnnotation) invokePrivate(
                generator,
                "generateAttributeAnnotationDescription",
                new Class[]{ITypeAttribute.class},
                attr);

        Map<String, Object> params = annotation.getParameters();
        assertEquals("Full definition", params.get("value"));
        assertEquals("Short def", params.get("shortDefinition"));
    }

    @Test
    public void testGenerateAttributeAnnotationBinding() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.of("http://example.org/valueset"),
                Collections.emptyList());

        IClassAttributeAnnotation annotation = (IClassAttributeAnnotation) invokePrivate(
                generator,
                "generateAttributeAnnotationBinding",
                new Class[]{ITypeAttribute.class},
                attr);

        Map<String, Object> params = annotation.getParameters();
        assertEquals("http://example.org/valueset", params.get("valueSet"));
    }

    @Test
    public void testGetAttributePrimitiveTypeWhenList() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 5, // max>1 => list
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Collections.emptyList());

        @SuppressWarnings("unchecked")
        Optional<TypeName> result = (Optional<TypeName>) invokePrivate(
                generator,
                "getAttributePrimitiveType",
                new Class[]{ITypeAttribute.class},
                attr);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetAttributePrimitiveTypeWhenSingle() throws Exception {
        // Pretend that INT is a primitive type for the locator
        Set<TypeName> primitives = Set.of(TypeName.INT);
        Map<TypeName, Optional<String>> casting = Map.of();

        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(primitives, casting),
                null);

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Collections.emptyList());

        @SuppressWarnings("unchecked")
        Optional<TypeName> result = (Optional<TypeName>) invokePrivate(
                generator,
                "getAttributePrimitiveType",
                new Class[]{ITypeAttribute.class},
                attr);

        assertTrue(result.isPresent());
        assertEquals(TypeName.INT, result.get());
    }

    @Test
    public void testGetAttributeCollectionTypeListOfPrimitive() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        // max>1 => collection, attribute type is primitive int
        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 5,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Collections.emptyList());

        TypeName result = (TypeName) invokePrivate(
                generator,
                "getAttributeCollectionType",
                new Class[]{ITypeAttribute.class, ClassName.class},
                attr,
                ClassName.get(List.class));

        assertTrue(result instanceof ParameterizedTypeName);
        ParameterizedTypeName ptn = (ParameterizedTypeName) result;
        assertEquals(ClassName.get(List.class), ptn.rawType);
        // Primitive int must be boxed to Integer
        assertEquals(TypeName.INT.box(), ptn.typeArguments.get(0));
    }

    @Test
    public void testGetAttributeCollectionTypeListOfReference() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        // Non‑primitive type (use String as placeholder)
        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                ClassName.get(String.class), 0, 3,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Collections.emptyList());

        TypeName result = (TypeName) invokePrivate(
                generator,
                "getAttributeCollectionType",
                new Class[]{ITypeAttribute.class, ClassName.class},
                attr,
                ClassName.get(ArrayList.class));

        assertTrue(result instanceof ParameterizedTypeName);
        ParameterizedTypeName ptn = (ParameterizedTypeName) result;
        assertEquals(ClassName.get(ArrayList.class), ptn.rawType);
        assertEquals(ClassName.get(String.class), ptn.typeArguments.get(0));
    }

    @Test
    public void testGetAttributeAccessorGenerationModeVariousScenarios() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        // 1. Multi‑type, repeating
        StubTypeAttribute multiRepeating = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 5,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                List.of(new StubMappedType(Optional.of("typeA")), new StubMappedType(Optional.of("typeB")))
        );
        AccessorGenerationMode mode1 = (AccessorGenerationMode) invokePrivate(
                generator,
                "getAttributeAccessorGenerationMode",
                new Class[]{ITypeAttribute.class, Optional.class},
                multiRepeating,
                Optional.empty());
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING, mode1);

        // 2. Multi‑type, non‑repeating
        StubTypeAttribute multiNonRepeating = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                List.of(new StubMappedType(Optional.of("typeA")), new StubMappedType(Optional.of("typeB")))
        );
        AccessorGenerationMode mode2 = (AccessorGenerationMode) invokePrivate(
                generator,
                "getAttributeAccessorGenerationMode",
                new Class[]{ITypeAttribute.class, Optional.class},
                multiNonRepeating,
                Optional.empty());
        assertEquals(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING, mode2);

        // 3. Single primitive, repeating
        StubTypeAttribute singlePrimRepeating = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 5,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                List.of(new StubMappedType(Optional.of("typeA")))
        );
        AccessorGenerationMode mode3 = (AccessorGenerationMode) invokePrivate(
                generator,
                "getAttributeAccessorGenerationMode",
                new Class[]{ITypeAttribute.class, Optional.class},
                singlePrimRepeating,
                Optional.of(TypeName.INT));
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE, mode3);

        // 4. Single element, non‑repeating, primitive
        StubTypeAttribute singlePrimNonRepeating = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                List.of(new StubMappedType(Optional.of("typeA")))
        );
        AccessorGenerationMode mode4 = (AccessorGenerationMode) invokePrivate(
                generator,
                "getAttributeAccessorGenerationMode",
                new Class[]{ITypeAttribute.class, Optional.class},
                singlePrimNonRepeating,
                Optional.of(TypeName.INT));
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE, mode4);
    }

    @Test
    public void testGetPropertyTypes() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        List<IMappedType> modelTypes = List.of(
                new StubMappedType(Optional.of("typeA")),
                new StubMappedType(Optional.empty()),
                new StubMappedType(Optional.of("typeB"))
        );

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                modelTypes);

        @SuppressWarnings("unchecked")
        Iterable<String> result = (Iterable<String>) invokePrivate(
                generator,
                "getPropertyTypes",
                new Class[]{ITypeAttribute.class},
                attr);

        List<String> list = new ArrayList<>();
        result.forEach(list::add);
        assertEquals(List.of("typeA", "typeB"), list);
    }

    @Test
    public void testGetBaseCastingMethod() throws Exception {
        Map<TypeName, Optional<String>> castingMap = new HashMap<>();
        castingMap.put(TypeName.INT, Optional.of("castInt"));
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), castingMap),
                null);

        StubTypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhir", "eid",
                TypeName.INT, 0, 1,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Collections.emptyList());

        Optional<String> result = (Optional<String>) invokePrivate(
                generator,
                "getBaseCastingMethod",
                new Class[]{ITypeAttribute.class},
                attr);

        assertTrue(result.isPresent());
        assertEquals("castInt", result.get());
    }

    @Test
    public void testCreateFixedValueRuleSimple() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        de.fhlintstone.accessors.model.StringifiedValue sv =
                new de.fhlintstone.accessors.model.StringifiedValue("42", false);

        StubFixedValue simple = new StubFixedValue(
                false,
                "elementId",
                "Patient.birthDate",
                "birthDate",
                TypeName.INT,
                Optional.of(sv),
                Collections.emptyList());

        IFixedValueRule rule = (IFixedValueRule) invokePrivate(
                generator,
                "createFixedValueRule",
                new Class[]{ITypeFixedValue.class, Optional.class},
                simple,
                Optional.empty());

        assertEquals("Patient.birthDate", rule.getPath());
        assertEquals("birthDate", rule.getPropertyName());
        assertEquals(Optional.empty(), rule.getPrefix());
        assertEquals(TypeName.INT, rule.getPropertyType());
        assertEquals(Optional.of("42"), rule.getValue());
        assertFalse(rule.isLiteral());
        assertTrue(rule.getProperties().isEmpty());
    }

    @Test
    public void testCreateFixedValueRuleComplex() throws Exception {
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(
                new StubFrameworkTypeLocator(Collections.emptySet(), Collections.emptyMap()),
                null);

        // inner component fixed value
        StubFixedValue inner = new StubFixedValue(
                false,
                "innerId",
                "Patient.address.city",
                "city",
                ClassName.get(String.class),
                Optional.of(new de.fhlintstone.accessors.model.StringifiedValue("Berlin", true)),
                Collections.emptyList());

        // outer complex fixed value
        StubFixedValue outer = new StubFixedValue(
                true,
                "address",
                "Patient.address",
                "address",
                ClassName.get("org.hl7.fhir.r4.model", "Address"),
                Optional.empty(),
                List.of(inner));

        IFixedValueRule rule = (IFixedValueRule) invokePrivate(
                generator,
                "createFixedValueRule",
                new Class[]{ITypeFixedValue.class, Optional.class},
                outer,
                Optional.empty());

        // Outer rule checks
        assertEquals("Patient.address", rule.getPath());
        assertEquals("address", rule.getPropertyName());
        assertEquals(Optional.empty(), rule.getPrefix());
        assertEquals(ClassName.get("org.hl7.fhir.r4.model", "Address"), rule.getPropertyType());
        assertFalse(rule.getValue().isPresent());

        // One nested property (the inner component)
        assertEquals(1, rule.getProperties().size());
        IFixedValueRule innerRule = rule.getProperties().get(0);
        assertEquals("Patient.address.city", innerRule.getPath());
        assertEquals("city", innerRule.getPropertyName());
        assertEquals(Optional.of("address_city"), innerRule.getPrefix()); // prefix = outerPrefix + "_" + elementId
        assertEquals(ClassName.get(String.class), innerRule.getPropertyType());
        assertEquals(Optional.of("Berlin"), innerRule.getValue());
        assertTrue(innerRule.isLiteral());
    }
}
