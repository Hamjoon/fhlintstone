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
import javax.inject.Named;
import javax.lang.model.element.Modifier;
import org.fhlintstone.generator.GeneratorException;
import org.hl7.fhir.r4.model.Element;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link ICodeEmitter}.
 */
@Named
public class CodeEmitter implements ICodeEmitter {

    final XLogger logger = XLoggerFactory.getXLogger(CodeEmitter.class);

    @Override
    public void generate(IClassData classData) throws GeneratorException {
        final var qualifiedName = classData.getClassName();
        this.logger.info(
                "Generating code of class {} for StructureDefinition {}",
                qualifiedName.canonicalName(),
                classData.getStructureDefinitionName());
        final var classBuilder = initializeBuilder(classData);
        addAttributes(classBuilder, classData);
        generateMethodIsEmpty(classBuilder, classData);
        //		generateMethodFromCode(classBuilder, classData);
        //		generateMethodToCode(classBuilder, classData);
        //		generateMethodFromCoding(classBuilder, classData);
        //		generateMethodToCoding(classBuilder, classData);
        //		generateMethodGetSystem(classBuilder, classData);
        //		generateMethodGetDisplay(classBuilder, classData);
        writeEnumToFile(classBuilder, classData);
        this.logger.exit();
    }

    /**
     * Initializes the class builder.
     */
    private TypeSpec.Builder initializeBuilder(IClassData classData) {
        this.logger.entry(classData);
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
        return this.logger.exit(classBuilder);
    }

    /**
     * Generates the attributes added to the implementation class.
     */
    private void addAttributes(TypeSpec.Builder classBuilder, IClassData classData) {
        this.logger.entry();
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
        this.logger.exit();
    }

    /**
     * Determines the actual Java type to use when generating the attribute.
     */
    private TypeName determineActualAttributeType(final IClassAttribute attribute) {
        this.logger.entry(attribute);
        ;
        if (attribute.isMultiple()) {
            // generate a parameterized type (List<TheActualType>)
            final var attributeType = attribute.getAttributeType();
            if (attributeType.isPrimitive()) {
                // we have to box primitive types
                return this.logger.exit(ParameterizedTypeName.get(ClassName.get(List.class), attributeType.box()));
            } else {
                return this.logger.exit(ParameterizedTypeName.get(ClassName.get(List.class), attributeType));
            }
        } else {
            return this.logger.exit(attribute.getAttributeType());
        }
    }

    /**
     * Generates the override of {@link Element#isEmpty()} if required.
     */
    private void generateMethodIsEmpty(Builder classBuilder, IClassData classData) {
        this.logger.entry(classBuilder, classData);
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
        this.logger.exit();
    }

    /**
     * Determines the format string used to transfer a value as a generated parameter.
     * @param value
     * @return
     */
    private String getFormatString(final Object value) {
        this.logger.entry(value);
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
        return this.logger.exit(formatString);
    }

    /**
     * Determines the format string used to transfer an array of values as a generated parameter.
     * @param array
     * @return
     */
    private String getFormatString(final Object[] value) {
        this.logger.entry(value);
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
        return this.logger.exit(formatString);
    }

    //	/**
    //	 * Generates the static method fromCode.
    //	 */
    //	private void generateMethodFromCode(Builder enumBuilder, ClassData classData) {
    //		this.logger.entry();
    //		final var methodBuilder = MethodSpec
    //			.methodBuilder("fromCode")
    //			.addModifiers(Modifier.PUBLIC, Modifier.STATIC)
    //			.returns(classData.getClassName())
    //			.addParameter(String.class, "codeString")
    //			.addException(FHIRException.class)
    //			.beginControlFlow("if (codeString == null || \"\".equals(codeString))")
    //			.addStatement("return null")
    //			.endControlFlow();
    //		for (final var constant : classData.getEnumConstants()) {
    //			methodBuilder
    //				.beginControlFlow("if ($S.equals(codeString))", constant.getCode())
    //				.addStatement("return $L", constant.getConstantName())
    //				.endControlFlow();
    //		}
    //		methodBuilder
    //			.addStatement("throw new $T(String.format($S, codeString))", FHIRException.class,
    //					String.format("Unknown %s code %%s", classData.getValueSetName()));
    //		enumBuilder.addMethod(methodBuilder.build());
    //		this.logger.exit();
    //	}
    //
    //	/**
    //	 * Generates the method toCode.
    //	 *
    //	 * @param enumBuilder
    //	 * @param enumConstants
    //	 */
    //	private void generateMethodToCode(Builder enumBuilder, ClassData classData) {
    //		this.logger.entry();
    //		final var methodBuilder = MethodSpec
    //			.methodBuilder("toCode")
    //			.addModifiers(Modifier.PUBLIC)
    //			.returns(String.class)
    //			.beginControlFlow("switch(this)");
    //		for (final var constant : classData.getEnumConstants()) {
    //			methodBuilder.addStatement("case $L: return $S", constant.getConstantName(), constant.getCode());
    //		}
    //		methodBuilder.addStatement("default: return \"?\"");
    //		methodBuilder.endControlFlow();
    //		enumBuilder.addMethod(methodBuilder.build());
    //		this.logger.exit();
    //	}
    //
    //	/**
    //	 * Generates the static method fromCoding.
    //	 *
    //	 * @param enumBuilder
    //	 * @param accessor
    //	 * @param enumConstants
    //	 * @param qualifiedName
    //	 */
    //	private void generateMethodFromCoding(Builder enumBuilder, ClassData classData) {
    //		this.logger.entry();
    //		final var methodBuilder = MethodSpec
    //			.methodBuilder("fromCoding")
    //			.addModifiers(Modifier.PUBLIC, Modifier.STATIC)
    //			.returns(classData.getClassName())
    //			.addParameter(classData.getCodingType(), "coding")
    //			.addException(FHIRException.class);
    //		for (final var constant : classData.getEnumConstants()) {
    //			methodBuilder
    //				.beginControlFlow("if (coding.is($S, $S))", constant.getSystem(), constant.getCode())
    //				.addStatement("return $L", constant.getConstantName())
    //				.endControlFlow();
    //		}
    //		methodBuilder
    //			.addStatement("throw new $T(String.format($S, coding))", FHIRException.class,
    //					String.format("Unknown %s coding %%s", classData.getValueSetName()));
    //		enumBuilder.addMethod(methodBuilder.build());
    //		this.logger.exit();
    //	}
    //
    //	/**
    //	 * Generates the method toCoding.
    //	 *
    //	 * @param enumBuilder
    //	 * @param accessor
    //	 * @param enumConstants
    //	 */
    //	private void generateMethodToCoding(Builder enumBuilder, ClassData classData) {
    //		this.logger.entry();
    //		final var methodBuilder = MethodSpec
    //			.methodBuilder("toCoding")
    //			.addModifiers(Modifier.PUBLIC)
    //			.returns(classData.getCodingType())
    //			.beginControlFlow("switch(this)");
    //		for (final var constant : classData.getEnumConstants()) {
    //			methodBuilder
    //				.addStatement("case $L: return new $T($S, $S, $S)", constant.getConstantName(),
    //						classData.getCodingType(), constant.getSystem(), constant.getCode(),
    //						constant.getDisplay().orElse("?"));
    //		}
    //		methodBuilder.addStatement("default:throw new $T(\"Unexpected enum value\")", FHIRException.class);
    //		methodBuilder.endControlFlow();
    //		enumBuilder.addMethod(methodBuilder.build());
    //		this.logger.exit();
    //	}
    //
    //	/**
    //	 * Generates the method getSystem.
    //	 *
    //	 * @param enumBuilder
    //	 * @param enumConstants
    //	 */
    //	private void generateMethodGetSystem(Builder enumBuilder, ClassData classData) {
    //		this.logger.entry();
    //		final var methodBuilder = MethodSpec
    //			.methodBuilder("getSystem")
    //			.addModifiers(Modifier.PUBLIC)
    //			.returns(String.class)
    //			.beginControlFlow("switch(this)");
    //		for (final var constant : classData.getEnumConstants()) {
    //			methodBuilder.addStatement("case $L: return $S", constant.getConstantName(), constant.getSystem());
    //		}
    //		methodBuilder.addStatement("default: return \"?\"");
    //		methodBuilder.endControlFlow();
    //		enumBuilder.addMethod(methodBuilder.build());
    //		this.logger.exit();
    //	}
    //
    //	/**
    //	 * Generates the method getDisplay.
    //	 *
    //	 * @param enumBuilder
    //	 * @param enumConstants
    //	 */
    //	private void generateMethodGetDisplay(Builder enumBuilder, ClassData classData) {
    //		this.logger.entry();
    //		final var methodBuilder = MethodSpec
    //			.methodBuilder("getDisplay")
    //			.addModifiers(Modifier.PUBLIC)
    //			.returns(String.class)
    //			.beginControlFlow("switch(this)");
    //		for (final var constant : classData.getEnumConstants()) {
    //			methodBuilder
    //				.addStatement("case $L: return $S", constant.getConstantName(), constant.getDisplay().orElse("?"));
    //		}
    //		methodBuilder.addStatement("default: return \"?\"");
    //		methodBuilder.endControlFlow();
    //		enumBuilder.addMethod(methodBuilder.build());
    //		this.logger.exit();
    //	}

    /**
     * Writes the generated code to the output file.
     *
     * @param classBuilder
     * @param className
     * @param outputPath
     * @throws GeneratorException
     */
    private void writeEnumToFile(TypeSpec.Builder enumBuilder, IClassData classData) throws GeneratorException {
        this.logger.entry();
        final var enumSpec = enumBuilder.build();
        final JavaFile javaFile = JavaFile.builder(classData.getClassName().packageName(), enumSpec)
                .indent("\t")
                .build();
        try {
            javaFile.writeTo(new File(classData.getOutputPath()));
        } catch (final IOException e) {
            throw this.logger.throwing(new GeneratorException(
                    String.format(
                            "Unable to write generated implementation %s to output path %s",
                            classData.getClassName().canonicalName(), classData.getOutputPath()),
                    e));
        }
        this.logger.exit();
    }
}
