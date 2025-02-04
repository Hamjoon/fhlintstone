package the.name.space.fhlintstone.generator.valueset;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Modifier;

import org.hl7.fhir.exceptions.FHIRException;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Strings;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.TypeSpec;
import com.palantir.javapoet.TypeSpec.Builder;

import ca.uhn.fhir.context.FhirVersionEnum;
import jakarta.annotation.Generated;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.process.ProcessConfiguration;
import the.name.space.fhlintstone.process.ValueSetEnumConfiguration;

/**
 * Default implementation of {@link IValueSetGenerator}.
 */
@Named
public class ValueSetGenerator implements IValueSetGenerator {

	final XLogger logger = XLoggerFactory.getXLogger(ValueSetGenerator.class);

	private final IPackageRegistry packageRegistry;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param packageRegistry the {@link IPackageRegistry} to use
	 */
	@Inject
	public ValueSetGenerator(IPackageRegistry packageRegistry) {
		super();
		this.packageRegistry = packageRegistry;
	}

	@Override
	public void generate(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration vsConfiguration)
			throws GeneratorException {
		this.logger.entry(vsConfiguration);
		final var accessor = createValueSetAccessor(globalConfiguration.getFhirVersion(), vsConfiguration.getValueSet());
		final var qualifiedName = determineEnumName(globalConfiguration, vsConfiguration);
		this.logger.info("Generating enum {} for ValueSet {}", qualifiedName.canonicalName(), vsConfiguration.getValueSet());
		final var enumBuilder = initializeBuilder(accessor, qualifiedName);
		addConstants(enumBuilder, accessor);
		generateMethodFromCode(enumBuilder, accessor, qualifiedName);
		generateMethodToCode(enumBuilder, accessor);
		generateMethodFromCoding(enumBuilder, accessor, qualifiedName);
		generateMethodToCoding(enumBuilder, accessor);
		generateMethodGetSystem(enumBuilder, accessor);
		generateMethodGetDisplay(enumBuilder, accessor);
		writeEnumToFile(enumBuilder, qualifiedName, globalConfiguration.getOutputPath());
		this.logger.exit();
	}

	/**
	 * Creates the wrapper that provides release-independent access to the ValueSet information.
	 * @param fhirVersion
	 * @param valueSetURI
	 * @return
	 * @throws GeneratorException
	 */
	private IValueSetAccessor createValueSetAccessor(FhirVersionEnum fhirVersion, URI valueSetURI)
			throws GeneratorException {
		this.logger.entry(fhirVersion, valueSetURI);
		try {
			final var valueSetResource = this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET,
					valueSetURI);
			if (valueSetResource.isEmpty()) {
				throw this.logger.throwing(new GeneratorException(
						String.format("Unable to locate resource for ValueSet URI %s", valueSetURI)));
			}
			if (!fhirVersion.equals(valueSetResource.get().getStructureFhirVersionEnum())) {
				throw this.logger.throwing(new GeneratorException(
						String.format("FHIR version mismatch for ValueSet URI %s", valueSetURI)));
			}
			IValueSetAccessor result = null;
			switch (fhirVersion) {
			case R4:
				result = new ValueSetAccessorR4(this.packageRegistry, valueSetResource.get());
				break;
			case R4B:
				result = new ValueSetAccessorR4b(this.packageRegistry, valueSetResource.get());
				break;
			case R5:
				result = new ValueSetAccessorR5(this.packageRegistry, valueSetResource.get());
				break;
			default:
				// TODO introduce new exception to make it easier to locate version switch statements
				throw this.logger.throwing(
						new GeneratorException(String.format("FHIR version %s is not yet supported", fhirVersion)));
			}
			return this.logger.exit(result);
		} catch (final AmbiguousResourceURIException e) {
			throw this.logger.throwing(
					new GeneratorException(String.format("The ValueSet URI %s is ambiguous", valueSetURI), e));
		}
	}

	/**
	 * Determines the fully-qualified target enum name.
	 * @param globalConfiguration
	 * @param vsConfiguration
	 * @return
	 * @throws GeneratorException
	 */
	private ClassName determineEnumName(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration vsConfiguration) throws GeneratorException {
		this.logger.entry(vsConfiguration);
		var namespace = "";
		final var localNamespace = vsConfiguration.getTargetNamespace();
		if (localNamespace.isPresent()) {
			namespace = localNamespace.get();
		} else {
			final var globalNamespace = globalConfiguration.getDefaultNamespace();
			if (globalNamespace.isPresent()) {
				namespace = globalNamespace.get();
			} else {
				throw this.logger.throwing(new GeneratorException(
						"The target namespace must be specified (either as global default or for each ValueSet individually."));
			}
		}
		final var name = vsConfiguration.getEnumName();
		if (Strings.isNullOrEmpty(name)) {
			throw this.logger.throwing(new GeneratorException("The target enum name must be specified."));
		} else {
			if (!SourceVersion.isName(name)) {
				throw this.logger.throwing(new GeneratorException(
						String.format("The target enum name %s is not a valid Java type name.", name)));
			}
		}
		return this.logger.exit(ClassName.get(namespace, name));
	}

	/**
	 * Initializes the enum builder.
	 * @param accessor
	 * @param className
	 * @return
	 */
	private TypeSpec.Builder initializeBuilder(IValueSetAccessor accessor, ClassName className) {
		this.logger.entry(className);
		final var enumBuilder = TypeSpec.enumBuilder(className)
				.addModifiers(Modifier.PUBLIC)
				.addAnnotation(AnnotationSpec.builder(Generated.class)
						.addMember("value", "$S", "fhlintstone")
						.addMember("date", "$S", ZonedDateTime.now().format(DateTimeFormatter.ISO_INSTANT))
						.build())
				.addJavadoc("Representation of the HL7 FHIR ValueSet $L.\n($L)\n",
						accessor.getValueSetName(), accessor.getValueSetUrl());
		final Optional<String> valueSetDescription = accessor.getValueSetDescription();
		if (valueSetDescription.isPresent()) {
			enumBuilder.addJavadoc(valueSetDescription.get());
		}
		return this.logger.exit(enumBuilder);
	}

	/**
	 * Generates the enum constants.
	 * @param enumBuilder
	 * @param accessor
	 */
	private void addConstants(Builder enumBuilder, IValueSetAccessor accessor) {
		this.logger.entry();
		for (final var constant: accessor.getEnumConstants()) {
			enumBuilder.addEnumConstant(constant.getConstantName());
			// TODO generate Javadoc comment (not supported by Javapoet yet)
		}
		this.logger.exit();
	}

	/**
	 * Generates the static method fromCode.
	 * @param enumBuilder
	 * @param accessor
	 * @param qualifiedName
	 */
	private void generateMethodFromCode(Builder enumBuilder, IValueSetAccessor accessor, ClassName qualifiedName) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("fromCode")
				.addModifiers(Modifier.PUBLIC, Modifier.STATIC)
				.returns(qualifiedName)
				.addParameter(String.class, "codeString")
				.addException(FHIRException.class)
				.beginControlFlow("if (codeString == null || \"\".equals(codeString))")
				.addStatement("return null")
				.endControlFlow();
		for (final var entry : accessor.getEnumConstants()) {
			methodBuilder
			.beginControlFlow("if ($S.equals(codeString))", entry.getCode())
			.addStatement("return $L", entry.getConstantName())
			.endControlFlow();
		}
		methodBuilder.addStatement("throw new $T(String.format($S, codeString))", FHIRException.class,
				String.format("Unknown %s code %%s", accessor.getValueSetName()));
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Generates the method toCode.
	 * @param enumBuilder
	 * @param accessor
	 */
	private void generateMethodToCode(Builder enumBuilder, IValueSetAccessor accessor) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("toCode")
				.addModifiers(Modifier.PUBLIC)
				.returns(String.class)
				.beginControlFlow("switch(this)");
		for (final var entry : accessor.getEnumConstants()) {
			methodBuilder.addStatement("case $L: return $S", entry.getConstantName(), entry.getCode());
		}
		methodBuilder.addStatement("default: return \"?\"");
		methodBuilder.endControlFlow();
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Generates the static method fromCoding.
	 * @param enumBuilder
	 * @param accessor
	 * @param qualifiedName
	 */
	private void generateMethodFromCoding(Builder enumBuilder, IValueSetAccessor accessor, ClassName qualifiedName) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("fromCoding")
				.addModifiers(Modifier.PUBLIC, Modifier.STATIC)
				.returns(qualifiedName)
				.addParameter(accessor.getCodingType(), "coding")
				.addException(FHIRException.class);
		for (final var entry : accessor.getEnumConstants()) {
			methodBuilder
			.beginControlFlow("if (coding.is($S, $S))", entry.getSystem(), entry.getCode())
			.addStatement("return $L", entry.getConstantName())
			.endControlFlow();
		}
		methodBuilder.addStatement("throw new $T(String.format($S, coding))", FHIRException.class,
				String.format("Unknown %s coding %%s", accessor.getValueSetName()));
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Generates the method toCoding.
	 * @param enumBuilder
	 * @param accessor
	 */
	private void generateMethodToCoding(Builder enumBuilder, IValueSetAccessor accessor) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("toCoding")
				.addModifiers(Modifier.PUBLIC)
				.returns(accessor.getCodingType())
				.beginControlFlow("switch(this)");
		for (final var entry : accessor.getEnumConstants()) {
			methodBuilder.addStatement("case $L: return new $T($S, $S, $S)",
					entry.getConstantName(), accessor.getCodingType(),
					entry.getSystem(), entry.getCode(), entry.getDisplay().orElse("?"));
		}
		methodBuilder.addStatement("default:throw new $T(\"Unexpected enum value\")", FHIRException.class);
		methodBuilder.endControlFlow();
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Generates the method getSystem.
	 * @param enumBuilder
	 * @param accessor
	 */
	private void generateMethodGetSystem(Builder enumBuilder, IValueSetAccessor accessor) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("getSystem")
				.addModifiers(Modifier.PUBLIC)
				.returns(String.class)
				.beginControlFlow("switch(this)");
		for (final var entry : accessor.getEnumConstants()) {
			methodBuilder.addStatement("case $L: return $S", entry.getConstantName(), entry.getSystem());
		}
		methodBuilder.addStatement("default: return \"?\"");
		methodBuilder.endControlFlow();
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Generates the method getDisplay.
	 * @param enumBuilder
	 * @param accessor
	 */
	private void generateMethodGetDisplay(Builder enumBuilder, IValueSetAccessor accessor) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("getDisplay")
				.addModifiers(Modifier.PUBLIC)
				.returns(String.class)
				.beginControlFlow("switch(this)");
		for (final var entry : accessor.getEnumConstants()) {
			methodBuilder.addStatement("case $L: return $S", entry.getConstantName(), entry.getDisplay().orElse("?"));
		}
		methodBuilder.addStatement("default: return \"?\"");
		methodBuilder.endControlFlow();
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Writes the generated code to the output file.
	 * @param enumBuilder
	 * @param className
	 * @param outputPath
	 * @throws GeneratorException
	 */
	private void writeEnumToFile(TypeSpec.Builder enumBuilder, ClassName className, String outputPath) throws GeneratorException {
		this.logger.entry();
		final var enumSpec = enumBuilder.build();
		final JavaFile javaFile = JavaFile.builder(className.packageName(), enumSpec)
				.indent("\t")
				.build();
		try {
			javaFile.writeTo(new File(outputPath));
		} catch (final IOException e) {
			throw this.logger.throwing(new GeneratorException(
					String.format("Unable to write generated implementation %s to output path %s",
							className.canonicalName(), outputPath), e));
		}
		this.logger.exit();
	}
}
