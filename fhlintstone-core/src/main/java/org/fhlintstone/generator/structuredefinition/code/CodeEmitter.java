/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package org.fhlintstone.generator.structuredefinition.code;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.DatatypeDef;
import ca.uhn.fhir.model.api.annotation.ResourceDef;
import ca.uhn.fhir.util.ElementUtil;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import com.palantir.javapoet.TypeSpec.Builder;
import jakarta.annotation.Generated;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Array;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Named;
import javax.lang.model.element.Modifier;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.XSlf4j;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.utilities.StringUtilities;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Element;

/**
 * Default implementation of {@link ICodeEmitter}.
 */
@Named
@XSlf4j
public class CodeEmitter implements ICodeEmitter {

    private enum AccessorGenerationMode {
        SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
        SINGLE_TYPE_NON_REPEATING_ELEMENT,
        SINGLE_TYPE_REPEATING_PRIMITIVE,
        SINGLE_TYPE_REPEATING_ELEMENT,
        MULTI_TYPE_NON_REPEATING,
        MULTI_TYPE_REPEATING
    }

    @Getter(AccessLevel.PRIVATE)
    private final IAccessorProvider accessorProvider;

    /**
     * Constructor for dependency injection.
     * @param accessorProvider the {@link IAccessorProvider} to use
     */
    @Inject
    public CodeEmitter(IAccessorProvider accessorProvider) {
        super();
        this.accessorProvider = accessorProvider;
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<TypeName> configurationTypeSupplier = Suppliers.memoize(
            () -> getAccessorProvider().provideFrameworkTypeLocator().getConfigurationType());

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<TypeName> genericTypeSupplier = Suppliers.memoize(
            () -> getAccessorProvider().provideFrameworkTypeLocator().getGenericType());

    @Override
    public void generate(IClassData classData) throws GeneratorException {
        final var qualifiedName = classData.getClassName();
        logger.info(
                "Generating code of class {} for StructureDefinition {}",
                qualifiedName.canonicalName(),
                classData.getStructureDefinitionName());
        final var classBuilder = initializeBuilder(classData);
        addAttributes(classBuilder, classData);
        addAccessors(classBuilder, classData);
        generateMethodIsEmpty(classBuilder, classData);
        generateMethodCopy(classBuilder, classData);
        writeEnumToFile(classBuilder, classData);
        logger.exit();
    }

    /**
     * Initializes the class builder.
     */
    private TypeSpec.Builder initializeBuilder(IClassData classData) {
        logger.entry(classData);
        final var classBuilder = TypeSpec.classBuilder(classData.getClassName())
                .superclass(classData.getSuperclassName())
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(AnnotationSpec.builder(Generated.class)
                        .addMember("value", "$S", "fhlintstone")
                        .addMember("date", "$S", ZonedDateTime.now().format(DateTimeFormatter.ISO_INSTANT))
                        .build())
                .addJavadoc(
                        "Representation of the HL7 FHIR StructureDefinition $L.\n($L)\n",
                        classData.getStructureDefinitionName(),
                        classData.getStructureDefinitionURL());
        final Optional<String> structureDefinitionDescription = classData.getDescription();
        if (structureDefinitionDescription.isPresent()) {
            classBuilder.addJavadoc(structureDefinitionDescription.get());
        }
        if (classData.isAbstractClasss()) {
            classBuilder.addModifiers(Modifier.ABSTRACT);
        }
        final var classAnnotation = classData.getClassAnnotation();
        if (classAnnotation.isPresent()) {
            switch (classAnnotation.get()) {
                case RESOURCE:
                    classBuilder.addAnnotation(AnnotationSpec.builder(ResourceDef.class)
                            .addMember("profile", "$S", classData.getStructureDefinitionURL())
                            .build());
                    break;
                case DATATYPE:
                    classBuilder.addAnnotation(AnnotationSpec.builder(DatatypeDef.class)
                            .addMember("name", "$S", classData.getStructureDefinitionName())
                            .build());
                    break;
                case BLOCK:
                    classBuilder.addAnnotation(
                            AnnotationSpec.builder(Block.class).build());
                    break;
                default:
                    // do nothing
                    break;
            }
        }
        return logger.exit(classBuilder);
    }

    /**
     * Generates the attributes added to the implementation class.
     */
    private void addAttributes(TypeSpec.Builder classBuilder, IClassData classData) {
        logger.entry();
        for (final var attribute : classData.getAttributes()) {
            final var attributeBuilder =
                    FieldSpec.builder(determineActualAttributeType(attribute), attribute.getName(), Modifier.PRIVATE);

            final var description = attribute.getDescription();
            if (description.isPresent()) {
                attributeBuilder.addJavadoc(description.get());
            }

            for (final var annotation : attribute.getAnnotations()) {
                final var annotationBuilder = AnnotationSpec.builder(annotation.getAnnotation());
                for (final var parameter : annotation.getParameters().entrySet()) {
                    final var value = parameter.getValue();
                    if (value.getClass().isArray()) {
                        final var values = (Object[]) value;
                        final String formatString = getFormatString(values);
                        annotationBuilder.addMember(parameter.getKey(), formatString, values);
                    } else {
                        final String formatString = getFormatString(value);
                        annotationBuilder.addMember(parameter.getKey(), formatString, value);
                    }
                }
                attributeBuilder.addAnnotation(annotationBuilder.build());
            }

            classBuilder.addField(attributeBuilder.build());
        }
        logger.exit();
    }

    /**
     * Determines the actual Java type to use when generating or exposing the attribute.
     */
    private TypeName determineActualAttributeType(final IClassAttribute attribute) {
        return determineAttributeCollectionType(attribute, ClassName.get(List.class));
    }

    /**
     * Determines the actual Java type to use when creating an instance of the attribute.
     */
    private TypeName determineAttributeCreationType(final IClassAttribute attribute) {
        return determineAttributeCollectionType(attribute, ClassName.get(ArrayList.class));
    }

    /**
     * Determines the a type for an attribute, wrapping it in a collection type if necessary to represent a repeatable element.
     */
    private TypeName determineAttributeCollectionType(final IClassAttribute attribute, ClassName collectionType) {
        logger.entry(attribute);
        if (attribute.isMultiple()) {
            // generate a parameterized type (List<TheActualType>)
            final var attributeType = attribute.getAttributeType();
            if (attributeType.isPrimitive()) {
                // we have to box primitive types
                return logger.exit(ParameterizedTypeName.get(collectionType, attributeType.box()));
            } else {
                return logger.exit(ParameterizedTypeName.get(collectionType, attributeType));
            }
        } else {
            return logger.exit(attribute.getAttributeType());
        }
    }

    /**
     * Generates the accessor methods to expose the attributes.
     * @throws GeneratorException
     */
    private void addAccessors(Builder classBuilder, IClassData classData) throws GeneratorException {
        logger.entry();
        for (final var attribute : classData.getAttributes()) {
            final var acessorGenerationMode = determineAccessorGenerationMode(attribute);
            logger.debug(
                    "Using accessor generation mode {} for attribute {}", acessorGenerationMode, attribute.getName());
            switch (acessorGenerationMode) {
                case SINGLE_TYPE_NON_REPEATING_PRIMITIVE:
                    // addFooBar... - only for repeating elements
                    // getFooBar...
                    addGetterForSinglePrimitiveType(classBuilder, attribute);
                    addGetterForSingleElementType(classBuilder, attribute);
                    // hasFooBar...
                    addCheckerForSingle(classBuilder, attribute, "");
                    addCheckerForSingle(classBuilder, attribute, "Element"); // duplicate for consistency
                    // setFooBar...
                    addSetterForElement(classBuilder, classData, attribute, "Element");
                    addSetterForSinglePrimitiveType(classBuilder, classData, attribute);
                    break;
                case SINGLE_TYPE_NON_REPEATING_ELEMENT:
                    // addFooBar... - only for repeating elements
                    // getFooBar...
                    addGetterForSingleElementType(classBuilder, attribute);
                    // hasFooBar...
                    addCheckerForSingle(classBuilder, attribute, "");
                    // setFooBar...
                    addSetterForElement(classBuilder, classData, attribute, "");
                    break;
                case SINGLE_TYPE_REPEATING_PRIMITIVE:
                    // addFooBar...
                    addAdderForNewSingleType(classBuilder, attribute);
                    addAdderForExistingSinglePrimitiveType(classBuilder, classData, attribute);
                    // getFooBar...
                    addGetterForRepeatingElement(classBuilder, attribute);
                    addGetterForRepeatingElementFirst(classBuilder, attribute);
                    // hasFooBar...
                    addCheckerForRepeating(classBuilder, attribute);
                    // setFooBar...
                    addSetterForElement(classBuilder, classData, attribute, "");
                    break;
                case SINGLE_TYPE_REPEATING_ELEMENT:
                    // addFooBar...
                    addAdderForNewSingleType(classBuilder, attribute);
                    addAdderForExistingSingleElementType(classBuilder, classData, attribute);
                    // getFooBar...
                    addGetterForRepeatingElement(classBuilder, attribute);
                    addGetterForRepeatingElementFirst(classBuilder, attribute);
                    // hasFooBar...
                    addCheckerForRepeating(classBuilder, attribute);
                    // setFooBar...
                    addSetterForElement(classBuilder, classData, attribute, "");
                    break;
                case MULTI_TYPE_NON_REPEATING:
                    // addFooBar... - only for repeating elements
                    // getFooBar...
                    addGettersForMultiType(classBuilder, attribute);
                    // hasFooBar...
                    addCheckerForSingle(classBuilder, attribute, "");
                    addCheckersForMultiTypes(classBuilder, attribute);
                    // setFooBar...
                    addSettersForGenericTypeWithCheck(classBuilder, classData, attribute);
                    addSettersForMultiTypes(classBuilder, classData, attribute);
                    break;
                case MULTI_TYPE_REPEATING:
                    // addFooBar...
                    addAddersForRepeatingMultiType(classBuilder, classData, attribute);
                    // getFooBar...
                    addGetterForRepeatingElement(classBuilder, attribute);
                    // hasFooBar...
                    addCheckerForRepeating(classBuilder, attribute);
                    // setFooBar...
                    addSetterForElement(classBuilder, classData, attribute, "");
                    break;
            }
        }
        logger.exit();
    }

    /**
     * Determines which mode to use when generating the accessors.
     */
    private AccessorGenerationMode determineAccessorGenerationMode(IClassAttribute attribute) {
        logger.entry(attribute);
        final var modelTypes = attribute.getModelTypes();
        if (modelTypes.size() > 1) {
            // the ElementDefinition specifies multiple types
            if (attribute.isMultiple()) {
                // ElementDefinition.max > 1, so the attribute is a List<Type>
                return logger.exit(AccessorGenerationMode.MULTI_TYPE_REPEATING);
            } else {
                // ElementDefinition.max = 1, so the attribute is a Type
                return logger.exit(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING);
            }
        } else {
            // the element specifies a single type
            final var primitiveType = attribute.getPrimitiveType();
            if (attribute.isMultiple()) {
                // ElementDefinition.max > 1, so the attribute is a List<SomeType>
                if (primitiveType.isPresent()) {
                    // the element has a primitive type, so SomeType is a StringType, IntegerType, ...
                    return logger.exit(AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE);
                } else {
                    // the element does not have a primitive type, so SomeType is an Address, Patient, ...
                    return logger.exit(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT);
                }
            } else {
                // ElementDefinition.max = 1, so the attribute is a SomeType
                if (primitiveType.isPresent()) {
                    // the element has a primitive type, so SomeType is a StringType, IntegerType, ...
                    return logger.exit(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);
                } else {
                    // the element does not have a primitive type, so SomeType is an Address, Patient, ...
                    return logger.exit(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);
                }
            }
        }
    }

    /**
     * Adds an adder method that creates a new element for a single-type element.
     */
    private void addAdderForNewSingleType(Builder classBuilder, IClassAttribute attribute) {
        logger.entry(attribute);
        // For attributes with a primitive type, the method is called addFooBarElement.
        // For element types, the method is called addFooBar.
        final var methodName = attribute.getPrimitiveType().isPresent()
                ? getMethodName("add", attribute, "Element")
                : getMethodName("add", attribute);
        classBuilder.addMethod(MethodSpec.methodBuilder(methodName)
                .addModifiers(Modifier.PUBLIC)
                .returns(attribute.getAttributeType())
                .addJavadoc(
                        """
                        Creates a new $1L entry and adds it to the list of existing entries.
                        This method will create a new list if necessary.
                        @return the newly created $1L entry
                        """,
                        attribute.getElementId())
                .addStatement("$1T t = new $1T()", attribute.getAttributeType())
                .beginControlFlow("if (this.$N == null)", attribute.getName())
                .addStatement("this.$N = new $T()", attribute.getName(), determineAttributeCreationType(attribute))
                .endControlFlow()
                .addStatement("this.$N.add(t)", attribute.getName())
                .addStatement("return t")
                .build());
        logger.exit();
    }

    /**
     * Adds an adder method that adds an existing element for a single-type element with a primitive type.
     */
    private void addAdderForExistingSinglePrimitiveType(
            Builder classBuilder, IClassData classData, IClassAttribute attribute) {
        logger.entry(attribute);
        // For attributes with a primitive type, the method is called addFooBarElement.
        // For element types, the method is called addFooBar.
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("add", attribute))
                .addModifiers(Modifier.PUBLIC)
                .returns(classData.getClassName())
                .addJavadoc(
                        """
                        Adds an existing $1L entry to the list of existing entries.
                        This method will create a new list if necessary.
                        @param value the existing value to add to the element $1L
                        @return the parent $2T object to allow for method chaining
                        """,
                        attribute.getElementId(),
                        classData.getClassName())
                .addParameter(attribute.getPrimitiveType().orElseThrow(), "value")
                .addStatement("$1T t = new $1T()", attribute.getAttributeType())
                .addStatement("t.setValue(value)")
                .beginControlFlow("if (this.$N == null)", attribute.getName())
                .addStatement("this.$N = new $T()", attribute.getName(), determineAttributeCreationType(attribute))
                .endControlFlow()
                .addStatement("this.$N.add(t)", attribute.getName())
                .addStatement("return this")
                .build());
        logger.exit();
    }

    /**
     * Adds an adder method that adds an existing element for a single-type element.
     */
    private void addAdderForExistingSingleElementType(
            Builder classBuilder, IClassData classData, IClassAttribute attribute) {
        logger.entry(attribute);
        // For attributes with a primitive type, the method is called addFooBarElement.
        // For element types, the method is called addFooBar.
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("add", attribute))
                .addModifiers(Modifier.PUBLIC)
                .returns(classData.getClassName())
                .addParameter(attribute.getAttributeType(), "value")
                .addJavadoc(
                        """
                        Adds an existing $1L entry to the list of existing entries.
                        This method will create a new list if necessary.
                        @param value the existing value to add to the element $1L
                        @return the parent $2T object to allow for method chaining
                        """,
                        attribute.getElementId(),
                        classData.getClassName())
                .beginControlFlow("if (value == null)")
                .addStatement("return this")
                .endControlFlow()
                .beginControlFlow("if (this.$N == null)", attribute.getName())
                .addStatement("this.$N = new $T()", attribute.getName(), determineAttributeCreationType(attribute))
                .endControlFlow()
                .addStatement("this.$N.add(value)", attribute.getName())
                .addStatement("return this")
                .build());
        logger.exit();
    }

    /**
     * Adds an adder method for each type of a multi-typed repeating element.
     * @throws GeneratorException
     */
    private void addAddersForRepeatingMultiType(Builder classBuilder, IClassData classData, IClassAttribute attribute)
            throws GeneratorException {
        logger.entry(attribute);
        for (final var modelType : attribute.getModelTypes()) {
            if (!(modelType instanceof final ClassName modelClass)) {
                throw new GeneratorException("Model type must refer to a class");
            }
            classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("add", attribute))
                    .addModifiers(Modifier.PUBLIC)
                    .returns(classData.getClassName())
                    .addParameter(modelType, "value")
                    .addJavadoc(
                            """
                            Adds an existing $1L entry of type $2L to the list of existing entries.
                            This method will create a new list if necessary.
                            @param value the existing $2L value to add to the element $1L
                            @return the parent $3T object to allow for method chaining
                            """,
                            attribute.getElementId(),
                            modelClass.simpleName(),
                            classData.getClassName())
                    .beginControlFlow("if (value == null)")
                    .addStatement("return this")
                    .endControlFlow()
                    .beginControlFlow("if (this.$N == null)", attribute.getName())
                    .addStatement("this.$N = new $T()", attribute.getName(), determineAttributeCreationType(attribute))
                    .endControlFlow()
                    .addStatement("this.$N.add(value)", attribute.getName())
                    .addStatement("return this")
                    .build());
        }
        logger.exit();
    }

    /**
     * Adds a getter for a single type non-repeating attribute that has a primitive value assigned.
     */
    private void addGetterForSinglePrimitiveType(Builder classBuilder, IClassAttribute attribute) {
        logger.entry(attribute);
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("get", attribute))
                .addModifiers(Modifier.PUBLIC)
                .returns(attribute.getPrimitiveType().orElseThrow())
                .addJavadoc(
                        """
                        Retrieves the value of the element $1L.
                        This method will return <code>null</code> if the element is empty.
                        @return the value of the element $1L
                        """,
                        attribute.getElementId())
                .addStatement(
                        "return this.$1N == null || this.$1N.isEmpty() ? null : this.$1N.getValue()",
                        attribute.getName())
                .build());
        logger.exit();
    }

    /**
     * Adds a getter for a single type non-repeating attribute that has a primitive value assigned.
     */
    private void addGetterForSingleElementType(Builder classBuilder, IClassAttribute attribute) {
        logger.entry(attribute);
        final var configurationClass = this.configurationTypeSupplier.get();
        // For attributes with a primitive type, the method is called getFooBarElement.
        // For element types, the method is called getFooBar.
        final var methodName = attribute.getPrimitiveType().isPresent()
                ? getMethodName("get", attribute, "Element")
                : getMethodName("get", attribute);
        classBuilder.addMethod(MethodSpec.methodBuilder(methodName)
                .addModifiers(Modifier.PUBLIC)
                .returns(attribute.getAttributeType())
                .addException(FHIRException.class)
                .addJavadoc(
                        """
                        Retrieves the value of the element $1L.
                        This method will automatically create an entry or raise an error according to the
                        settings provided by $2T.
                        @return the value of the element $1L
                        @throws $3T if the element $1L is not yet initialized and auto-creation is disabled.
                        """,
                        attribute.getElementId(),
                        configurationClass,
                        ClassName.get(FHIRException.class))
                .beginControlFlow("if (this.$N == null)", attribute.getName())
                .beginControlFlow("if ($T.errorOnAutoCreate())", configurationClass)
                .addStatement(
                        "throw new $T($S)",
                        ClassName.get(FHIRException.class),
                        String.format("Unable to auto-create element %s", attribute.getElementId()))
                .nextControlFlow("else if ($T.doAutoCreate())", configurationClass)
                .addStatement("this.$N = new $T()", attribute.getName(), attribute.getAttributeType())
                .endControlFlow()
                .endControlFlow()
                .addStatement("return this.$N", attribute.getName())
                .build());
        logger.exit();
    }

    /**
     * Adds a getter for a repeating-attribute (both single and multi-type variant).
     */
    private void addGetterForRepeatingElement(Builder classBuilder, IClassAttribute attribute) {
        logger.entry(attribute);
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("get", attribute))
                .addModifiers(Modifier.PUBLIC)
                .returns(determineActualAttributeType(attribute))
                .addJavadoc(
                        """
                        Retrieves the list of entries of the element $1L.
                        This method will create a new empty list if necessary.
                        @return the list of entries of the element $1L
                        """,
                        attribute.getElementId())
                .beginControlFlow("if (this.$N == null)", attribute.getName())
                .addStatement("this.$N = new $T()", attribute.getName(), determineAttributeCreationType(attribute))
                .endControlFlow()
                .addStatement("return this.$N", attribute.getName())
                .build());
        logger.exit();
    }

    /**
     * Adds a getter for the first instance of a repeating-attribute (single-type variant only!).
     */
    private void addGetterForRepeatingElementFirst(Builder classBuilder, IClassAttribute attribute) {
        logger.entry(attribute);
        final var listGetterName = getMethodName("get", attribute);
        // For attributes with a primitive type, the method is called addFooBarElement.
        // For element types, the method is called adFooBar.
        final var listAdderName = attribute.getPrimitiveType().isPresent()
                ? getMethodName("add", attribute, "Element")
                : getMethodName("add", attribute);
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("get", attribute, "FirstRep"))
                .addModifiers(Modifier.PUBLIC)
                .returns(attribute.getAttributeType())
                .addJavadoc(
                        """
                        Retrieves the first entry in the list of entries of the element $1L.
                        This method will create a new list if necessary and will also create
                        a new $1L element if the list is empty.
                        @return the first entry in the list of $1L entries
                        """,
                        attribute.getElementId())
                .beginControlFlow("if (this.$N().isEmpty())", listGetterName)
                .addStatement("$N()", listAdderName)
                .endControlFlow()
                .addStatement("return $N().get(0)", listGetterName)
                .build());
        logger.exit();
    }

    /**
     * Adds the generic getter and the type-specific getters for a non-repeating multi-type element.
     * @throws GeneratorException
     */
    private void addGettersForMultiType(Builder classBuilder, IClassAttribute attribute) throws GeneratorException {
        logger.entry(attribute);

        // generate a generic getter, returning only a Type, without auto-creation
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("get", attribute))
                .addModifiers(Modifier.PUBLIC)
                .returns(this.genericTypeSupplier.get())
                .addJavadoc("@return the value of the field $L", attribute.getElementId())
                .addStatement("return this.$N", attribute.getName())
                .build());

        // generate a type-specific getter for each type
        for (final var modelType : attribute.getModelTypes()) {
            if (!(modelType instanceof final ClassName modelClass)) {
                throw new GeneratorException("Model type must refer to a class");
            }
            classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("get", attribute, modelClass.simpleName()))
                    .addModifiers(Modifier.PUBLIC)
                    .returns(modelType)
                    .addException(FHIRException.class)
                    .addJavadoc(
                            """
                            Retrieves the value of the element $1L as type $2T.
                            This method will create a instance of $2T if necessary.
                            @return the value of the field $1L as a $2T
                            @throws $3T if the element $1L already contains an instance of a different type
                            """,
                            attribute.getElementId(),
                            modelType,
                            ClassName.get(FHIRException.class))
                    .beginControlFlow("if (this.$N == null)", attribute.getName())
                    .addStatement("this.$N = new $T()", attribute.getName(), modelType)
                    .endControlFlow()
                    .beginControlFlow("if (!(this.$N instanceof $T))", attribute.getName(), modelType)
                    .addStatement(
                            "throw new $T(String.format($S, this.$N.getClass().getName()))",
                            ClassName.get(FHIRException.class),
                            String.format(
                                    "Type mismatch: The type %s was expected, but %%s was encountered",
                                    modelClass.simpleName()),
                            attribute.getName())
                    .endControlFlow()
                    .addStatement("return ($T) this.$N", modelType, attribute.getName())
                    .build());
        }

        logger.exit();
    }

    /**
     * Adds an existence check for a single-occurence value (which may be a single or multi type element, we don't care at this point).
     */
    private void addCheckerForSingle(Builder classBuilder, IClassAttribute attribute, String suffix) {
        logger.entry(attribute);
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("has", attribute, suffix))
                .addModifiers(Modifier.PUBLIC)
                .returns(TypeName.BOOLEAN)
                .addJavadoc(
                        """
                        Determines whether the element $1L is present and contains a value.
                        @return <code>true<code> if the element $1L is present and contains a value
                        """,
                        attribute.getElementId())
                .addStatement("return this.$1N != null && !this.$1N.isEmpty()", attribute.getName())
                .build());
        logger.exit();
    }

    /**
     * Adds an existence check for a single-occurence value (which may be a single or multi type element, we don't care at this point).
     */
    private void addCheckerForRepeating(Builder classBuilder, IClassAttribute attribute) {
        logger.entry(attribute);
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("has", attribute))
                .addModifiers(Modifier.PUBLIC)
                .returns(TypeName.BOOLEAN)
                .addJavadoc(
                        """
                        Determines whether the element $1L is present and contains at least one value.
                        This method will return <code>false</code> if the list only contains empty items.
                        @return <code>true<code> if the element $1L is present and contains a value
                        """,
                        attribute.getElementId())
                .beginControlFlow("if (this.$N == null)", attribute.getName())
                .addStatement("return false")
                .endControlFlow()
                .beginControlFlow("for (var item : this.$N)", attribute.getName())
                .beginControlFlow("if (!item.isEmpty())")
                .addStatement("return true")
                .endControlFlow()
                .endControlFlow()
                .addStatement("return false")
                .build());
        logger.exit();
    }

    /**
     * Adds type checks for a single-occurrence multi-type field. This method does NOT check the actual attribute contents to keep consistent with the HAPI implementations.
     * @throws GeneratorException
     */
    private void addCheckersForMultiTypes(Builder classBuilder, IClassAttribute attribute) throws GeneratorException {
        logger.entry(attribute);
        for (final var modelType : attribute.getModelTypes()) {
            if (!(modelType instanceof final ClassName modelClass)) {
                throw new GeneratorException("Model type must refer to a class");
            }
            // see also https://github.com/hapifhir/org.hl7.fhir.core/issues/1953
            classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("has", attribute, modelClass.simpleName()))
                    .addModifiers(Modifier.PUBLIC)
                    .returns(TypeName.BOOLEAN)
                    .addJavadoc(
                            """
                            Determines whether the element $1L is present and of type $2T.
                            Note that this method will return <code>true</code> even if the actual
                            value is empty; this is in accordance with the behaviour of the HAPI
                            implementations.
                            @return <code>true<code> if the element $1L is present and of type $2T
                            """,
                            attribute.getElementId(),
                            modelType)
                    // null check omitted to keep SonarQube silent (or rather because it's superfluous)
                    .addStatement("return this.$1N instanceof $2T", attribute.getName(), modelType)
                    .build());
        }
        logger.exit();
    }

    /**
     * Adds a setter to replace the entire attribute.
     */
    private void addSetterForElement(
            Builder classBuilder, IClassData classData, IClassAttribute attribute, String suffix) {
        logger.entry(attribute);
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("set", attribute, suffix))
                .addModifiers(Modifier.PUBLIC)
                .returns(classData.getClassName())
                .addParameter(determineActualAttributeType(attribute), "value")
                .addJavadoc(
                        """
                        Changes the value of the element $1L.
                        @param value the new value of the element $1L
                        @return the parent $2T object to allow for method chaining
                        """,
                        attribute.getElementId(),
                        classData.getClassName())
                .addStatement("this.$N = value", attribute.getName())
                .addStatement("return this")
                .build());
        logger.exit();
    }

    /**
     * Adds a setter taking a primitive type, replacing the entire attribute.
     */
    private void addSetterForSinglePrimitiveType(
            Builder classBuilder, IClassData classData, IClassAttribute attribute) {
        logger.entry(attribute);
        classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("set", attribute))
                .addModifiers(Modifier.PUBLIC)
                .returns(classData.getClassName())
                .addParameter(attribute.getPrimitiveType().orElseThrow(), "value")
                .addJavadoc(
                        """
                        Changes the value of the element $1L.
                        This method will create a new $2T instance if required and transfer the value.
                        @param value the new value of the element $1L
                        @return the parent $3T object to allow for method chaining
                        """,
                        attribute.getElementId(),
                        attribute.getAttributeType(),
                        classData.getClassName())
                .beginControlFlow("if (this.$N == null)", attribute.getName())
                .addStatement("this.$N = new $T()", attribute.getName(), attribute.getAttributeType())
                .endControlFlow()
                .addStatement("this.$N.setValue(value)", attribute.getName())
                .addStatement("return this")
                .build());
        logger.exit();
    }

    /**
     * Adds a setter for each supported type of a multi-type element.
     */
    private void addSettersForMultiTypes(Builder classBuilder, IClassData classData, IClassAttribute attribute) {
        logger.entry(attribute);
        for (final var modelType : attribute.getModelTypes()) {
            classBuilder.addMethod(MethodSpec.methodBuilder(getMethodName("set", attribute))
                    .addModifiers(Modifier.PUBLIC)
                    .returns(classData.getClassName())
                    .addParameter(modelType, "value")
                    .addJavadoc(
                            """
                            Changes the value of the element $1L.
                            @param value the new value of the element $1L of type $2T
                            @return the parent $3T object to allow for method chaining
                            """,
                            attribute.getElementId(),
                            modelType,
                            classData.getClassName())
                    .addStatement("this.$N = value", attribute.getName())
                    .addStatement("return this")
                    .build());
        }
        logger.exit();
    }

    /**
     * Adds a generic setter for a multi-type element that checks the type of the parameter.
     */
    private void addSettersForGenericTypeWithCheck(
            Builder classBuilder, IClassData classData, IClassAttribute attribute) {
        logger.entry(attribute);
        final var method = MethodSpec.methodBuilder(getMethodName("set", attribute))
                .addModifiers(Modifier.PUBLIC)
                .returns(classData.getClassName())
                .addParameter(attribute.getAttributeType(), "value")
                .addException(FHIRException.class)
                .addJavadoc(
                        """
                        Changes the value of the element $1L. This method accepts a generic parameter,
                        but performs a check to only allow compatible types.
                        @param value the new value of the element $1L
                        @return the parent $2T object to allow for method chaining
                        @throws $3T if the value is of an unsupported type
                        """,
                        attribute.getElementId(),
                        classData.getClassName(),
                        ClassName.get(FHIRException.class));
        for (final var modelType : attribute.getModelTypes()) {
            method.beginControlFlow("if (value instanceof $T)", modelType)
                    .addStatement("this.$N = value", attribute.getName())
                    .addStatement("return this")
                    .endControlFlow();
        }
        classBuilder.addMethod(method.addStatement(
                        "throw new $1T(String.format($2S, value.getClass().getName()))",
                        ClassName.get(FHIRException.class),
                        String.format("Unsupported type %%s for element %s", attribute.getElementId()))
                .build());
        logger.exit();
    }

    /**
     * Generates the override of {@link Element#isEmpty()} if required.
     */
    private void generateMethodIsEmpty(Builder classBuilder, IClassData classData) {
        logger.entry(classBuilder, classData);
        final var attributes = classData.getAttributes();
        if (!attributes.isEmpty()) {
            // We need a format string for the varargs call to ElementUtil.isEmpty: As many $N (name references) as we
            // have custom attributes, separated by comma.
            final var attributeFormatEntries = new String[attributes.size()];
            Arrays.fill(attributeFormatEntries, "$N");

            final var statement = String.format(
                    "return super.isEmpty() && $T.isEmpty(%s)", String.join(", ", attributeFormatEntries));

            // The first parameter is the ElementUtil type reference ($T above), the remaining ones are the names of the
            // attributes.
            final var parameters = attributes.stream()
                    .map(a -> a.getName())
                    .collect(Collectors.toCollection(() -> new ArrayList<Object>()));
            parameters.add(0, ClassName.get(ElementUtil.class));

            classBuilder.addMethod(MethodSpec.methodBuilder("isEmpty")
                    .addModifiers(Modifier.PUBLIC)
                    .returns(TypeName.BOOLEAN)
                    .addAnnotation(Override.class)
                    .addStatement(statement, parameters.toArray())
                    .build());
        }
        logger.exit();
    }

    /**
     * Generates the overrides of {@link Element#copy()} and {@link Element#copyValues(Element)} if necessary.
     */
    private void generateMethodCopy(Builder classBuilder, IClassData classData) {
        logger.entry(classBuilder, classData);

        // only override copy() for non-abstract classes (contains instantiation)
        if (!classData.isAbstractClasss()) {
            classBuilder.addMethod(MethodSpec.methodBuilder("copy")
                    .addModifiers(Modifier.PUBLIC)
                    .returns(classData.getClassName())
                    .addJavadoc("@see $T#copy()", classData.getSuperclassName())
                    .addStatement("var dst = new $T()", classData.getClassName())
                    .addStatement("copyValues(dst)")
                    .addStatement("return dst")
                    .build());
        }

        // only override copyValues() if there are additional attributes to cover
        final var attributes = classData.getAttributes();
        if (!attributes.isEmpty()) {
            final var copyValuesMethod = MethodSpec.methodBuilder("copyValues")
                    .addModifiers(Modifier.PUBLIC)
                    .addParameter(classData.getClassName(), "dst")
                    .addJavadoc("@see $1T#copyValues($1T)", classData.getSuperclassName())
                    .addStatement("super.copyValues(dst)");
            for (final var attribute : attributes) {
                if (attribute.isMultiple()) {
                    copyValuesMethod
                            .beginControlFlow("if ($N != null)", attribute.getName())
                            .addStatement(
                                    "dst.$N = new $T()", attribute.getName(), determineAttributeCreationType(attribute))
                            .beginControlFlow("for (var entry : $N)", attribute.getName())
                            .addStatement("dst.$N.add(entry.copy())", attribute.getName())
                            .endControlFlow()
                            .endControlFlow();
                } else {
                    copyValuesMethod.addStatement("dst.$1N = $1N == null ? null : $1N.copy()", attribute.getName());
                }
            }
            classBuilder.addMethod(copyValuesMethod.build());
        }
        logger.exit();
    }

    /**
     * Determines the format string used to transfer a value as a generated parameter.
     * @param value
     * @return
     */
    private String getFormatString(final Object value) {
        logger.entry(value);
        final String formatString;
        switch (value) {
            case final String s:
                formatString = "$S";
                break;
            case final TypeName t:
                formatString = "$T.class";
                break;
            default:
                formatString = "$L";
        }
        return logger.exit(formatString);
    }

    /**
     * Determines the format string used to transfer an array of values as a generated parameter.
     * @param array
     * @return
     */
    private String getFormatString(final Object[] value) {
        logger.entry(value);
        final String formatString;
        final var arrayType = value.getClass().getComponentType();
        String elementFormat;
        if (String.class.isAssignableFrom(arrayType)) {
            elementFormat = "$S";
        } else if (TypeName.class.isAssignableFrom(arrayType)) {
            elementFormat = "$T.class";
        } else {
            elementFormat = "$L";
        }
        final var elementFormats = new String[Array.getLength(value)];
        Arrays.fill(elementFormats, elementFormat);
        formatString = String.format("{ %s }", String.join(", ", elementFormats));
        return logger.exit(formatString);
    }

    /**
     * Writes the generated code to the output file.
     *
     * @param classBuilder
     * @param className
     * @param outputPath
     * @throws GeneratorException
     */
    private void writeEnumToFile(TypeSpec.Builder enumBuilder, IClassData classData) throws GeneratorException {
        logger.entry();
        final var enumSpec = enumBuilder.build();
        final JavaFile javaFile = JavaFile.builder(classData.getClassName().packageName(), enumSpec)
                .indent("\t")
                .build();
        try {
            javaFile.writeTo(new File(classData.getOutputPath()));
        } catch (final IOException e) {
            throw logger.throwing(new GeneratorException(
                    String.format(
                            "Unable to write generated implementation %s to output path %s",
                            classData.getClassName().canonicalName(), classData.getOutputPath()),
                    e));
        }
        logger.exit();
    }

    private String getMethodName(String prefix, IClassAttribute attribute) {
        return StringUtilities.toFirstLower(prefix) + StringUtilities.toFirstUpper(attribute.getName());
    }

    private String getMethodName(String prefix, IClassAttribute attribute, String suffix) {
        return StringUtilities.toFirstLower(prefix)
                + StringUtilities.toFirstUpper(attribute.getName())
                + StringUtilities.toFirstUpper(suffix);
    }
}
