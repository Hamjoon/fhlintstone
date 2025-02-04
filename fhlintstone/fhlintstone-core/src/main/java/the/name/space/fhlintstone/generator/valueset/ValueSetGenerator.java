package the.name.space.fhlintstone.generator.valueset;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Modifier;

import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.TypeSpec;
import com.palantir.javapoet.TypeSpec.Builder;

import ca.uhn.fhir.context.FhirVersionEnum;
import jakarta.annotation.Generated;
import the.name.space.fhlintstone.accessors.ICodeSystemAccessor;
import the.name.space.fhlintstone.accessors.IConceptSetComponentAccessor;
import the.name.space.fhlintstone.accessors.IValueSetAccessor;
import the.name.space.fhlintstone.accessors.ValueSetAccessorR4;
import the.name.space.fhlintstone.accessors.ValueSetAccessorR4B;
import the.name.space.fhlintstone.accessors.ValueSetAccessorR5;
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
		final var enumConstants = generateEnumConstants(accessor);
		addConstants(enumBuilder, enumConstants);
		generateMethodFromCode(enumBuilder, accessor, enumConstants, qualifiedName);
		generateMethodToCode(enumBuilder, enumConstants);
		generateMethodFromCoding(enumBuilder, accessor, enumConstants, qualifiedName);
		generateMethodToCoding(enumBuilder, accessor, enumConstants);
		generateMethodGetSystem(enumBuilder, enumConstants);
		generateMethodGetDisplay(enumBuilder, enumConstants);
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
				result = new ValueSetAccessorR4(valueSetResource.get());
				break;
			case R4B:
				result = new ValueSetAccessorR4B(valueSetResource.get());
				break;
			case R5:
				result = new ValueSetAccessorR5(valueSetResource.get());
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
						accessor.getName().orElseThrow(), accessor.getUrl().orElseThrow());
		final Optional<String> valueSetDescription = accessor.getDescription();
		if (valueSetDescription.isPresent()) {
			enumBuilder.addJavadoc(valueSetDescription.get());
		}
		return this.logger.exit(enumBuilder);
	}

	/**
	 * Determines the constants to generatr
	 * @param accessor
	 * @return
	 * @throws GeneratorException
	 */
	private ImmutableList<ValueSetEnumConstant> generateEnumConstants(IValueSetAccessor accessor) throws GeneratorException {
		this.logger.entry(accessor);
		final var valueSetUrl = accessor.getUrl().orElseThrow();
		final var result = new ArrayList<ValueSetEnumConstant>();
		// TODO consider using expansions if present (the current use cases don't...)
		final var compose = accessor.getCompose();
		// see https://www.hl7.org/fhir/valueset.html#compositions on how to interpret the values

		if (compose.isPresent()) {
			final var includes = compose.get().getInclude();
			if (!includes.isEmpty()) {
				generateEnumConstantsForIncludes(accessor, includes, result);
			}

			final var excludes = compose.get().getExclude();
			if (!excludes.isEmpty()) {
				// TODO support exclude statements for value sets
				this.logger.throwing(new GeneratorException(
						String.format("The ValueSet %s uses exclusions, which are currently not supported",
								valueSetUrl)));
			}
		}
		return this.logger.exit(ImmutableList.copyOf(result));
	}

	/**
	 * Processes the include statements and generates the corresponding constants.
	 * @param accessor
	 * @param includes
	 * @param constants
	 * @throws GeneratorException
	 */
	private void generateEnumConstantsForIncludes(IValueSetAccessor accessor, ImmutableList<IConceptSetComponentAccessor> includes, ArrayList<ValueSetEnumConstant> constants)
			throws GeneratorException {
		this.logger.entry();
		final var valueSetUrl = accessor.getUrl().orElseThrow();
		for (final var include: includes) {
			final var valueSets = include.getValueSet();
			if (!valueSets.isEmpty()) {
				// TODO support includes with value sets
				throw this.logger.throwing(new GeneratorException(
						String.format("The ValueSet %s includes values from other value sets, which is currently not supported",
								valueSetUrl)));
			}
			final var filters = include.getFilter();
			if (!filters.isEmpty()) {
				// TODO support includes with filters
				throw this.logger.throwing(new GeneratorException(
						String.format("The ValueSet %s uses filters, which are currently not supported",
								valueSetUrl)));
			}
			final var system = include.getSystem();
			if (system.isPresent()) {
				final var codeSystem = loadCodeSystem(accessor, system.get());
				final var valueSetConcepts = include.getConcept();
				if (!valueSetConcepts.isEmpty() ) {
					// concept: Only the enumerated codes are selected
					for (final var concept: valueSetConcepts) {
						constants.add(ValueSetEnumConstant.builder()
								.withConstantName(convertCodeToConstantName(concept.getCode().orElseThrow()))
								.withCode(concept.getCode().orElseThrow())
								.withDisplay(Optional.ofNullable(concept.getDisplay().orElse("(no description available)")))
								.withSystem(codeSystem.getUrl().orElseThrow())
								.build());
					}
				} else {
					// no concept or filter: All codes defined by the code system, independent of code status, are included
					final var codeSystemConcepts = codeSystem.getConcept();
					for (final var concept: codeSystemConcepts) {
						constants.add(ValueSetEnumConstant.builder()
								.withConstantName(convertCodeToConstantName(concept.getCode().orElseThrow()))
								.withCode(concept.getCode().orElseThrow())
								.withDisplay(Optional.ofNullable(concept.getDisplay().orElse("(no description available)")))
								.withSystem(codeSystem.getUrl().orElseThrow())
								.build());
					}
				}
			}
		}
		this.logger.exit();
	}

	/**
	 * Obtains a code system from the package registry.
	 * @param accessor
	 * @param systemURL
	 * @return
	 * @throws GeneratorException
	 */
	private ICodeSystemAccessor loadCodeSystem(IValueSetAccessor accessor, String systemURL) throws GeneratorException {
		this.logger.entry(systemURL);
		final var valueSetUrl = accessor.getUrl().orElseThrow();
		Optional<IBaseResource> system = Optional.empty();
		try {
			system = this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(systemURL));
			if (system.isEmpty()) {
				this.logger.throwing(new GeneratorException(
						String.format("The ValueSet %s references the CodeSystem %s which is not available",
								valueSetUrl, systemURL)));
			}
		} catch (final AmbiguousResourceURIException e) {
			throw this.logger.throwing(new GeneratorException(
					String.format("The ValueSet %s references the CodeSystem %s which is ambiguous",
							valueSetUrl, systemURL), e));
		} catch (final URISyntaxException e) {
			throw this.logger.throwing(new GeneratorException(
					String.format("The ValueSet %s uses the invalid CodeSystem reference %s",
							valueSetUrl, systemURL)));
		}
		return this.logger.exit(accessor.loadCodeSystem(system.orElseThrow()));
	}

	/**
	 * Determines the constant name for the value.
	 * @param code
	 * @return
	 */
	private String convertCodeToConstantName(String code) {
		this.logger.entry(code);
		var constantName = code
				.replaceAll("[-\\.]", "_")
				.toUpperCase();
		final char c = constantName.charAt(0);
		if (c >= '0' && c <= '9') {
			constantName = "_" + constantName;
		}
		return this.logger.exit(constantName);
	}

	/**
	 * Generates the enum constants.
	 * @param enumBuilder
	 * @param enumConstants
	 */
	private void addConstants(Builder enumBuilder, ImmutableList<ValueSetEnumConstant> enumConstants) {
		this.logger.entry();
		for (final var constant: enumConstants) {
			enumBuilder.addEnumConstant(constant.getConstantName());
			// TODO generate Javadoc comment (not supported by Javapoet yet)
		}
		this.logger.exit();
	}

	/**
	 * Generates the static method fromCode.
	 * @param enumBuilder
	 * @param accessor
	 * @param enumConstants
	 * @param qualifiedName
	 */
	private void generateMethodFromCode(Builder enumBuilder, IValueSetAccessor accessor, ImmutableList<ValueSetEnumConstant> enumConstants, ClassName qualifiedName) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("fromCode")
				.addModifiers(Modifier.PUBLIC, Modifier.STATIC)
				.returns(qualifiedName)
				.addParameter(String.class, "codeString")
				.addException(FHIRException.class)
				.beginControlFlow("if (codeString == null || \"\".equals(codeString))")
				.addStatement("return null")
				.endControlFlow();
		for (final var constant : enumConstants) {
			methodBuilder
			.beginControlFlow("if ($S.equals(codeString))", constant.getCode())
			.addStatement("return $L", constant.getConstantName())
			.endControlFlow();
		}
		methodBuilder.addStatement("throw new $T(String.format($S, codeString))", FHIRException.class,
				String.format("Unknown %s code %%s", accessor.getName().orElseThrow()));
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Generates the method toCode.
	 * @param enumBuilder
	 * @param enumConstants
	 */
	private void generateMethodToCode(Builder enumBuilder, ImmutableList<ValueSetEnumConstant> enumConstants) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("toCode")
				.addModifiers(Modifier.PUBLIC)
				.returns(String.class)
				.beginControlFlow("switch(this)");
		for (final var constant : enumConstants) {
			methodBuilder.addStatement("case $L: return $S", constant.getConstantName(), constant.getCode());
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
	 * @param enumConstants
	 * @param qualifiedName
	 */
	private void generateMethodFromCoding(Builder enumBuilder, IValueSetAccessor accessor, ImmutableList<ValueSetEnumConstant> enumConstants, ClassName qualifiedName) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("fromCoding")
				.addModifiers(Modifier.PUBLIC, Modifier.STATIC)
				.returns(qualifiedName)
				.addParameter(accessor.getCodingType(), "coding")
				.addException(FHIRException.class);
		for (final var constant : enumConstants) {
			methodBuilder
			.beginControlFlow("if (coding.is($S, $S))", constant.getSystem(), constant.getCode())
			.addStatement("return $L", constant.getConstantName())
			.endControlFlow();
		}
		methodBuilder.addStatement("throw new $T(String.format($S, coding))", FHIRException.class,
				String.format("Unknown %s coding %%s", accessor.getName().orElseThrow()));
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Generates the method toCoding.
	 * @param enumBuilder
	 * @param accessor
	 * @param enumConstants
	 */
	private void generateMethodToCoding(Builder enumBuilder, IValueSetAccessor accessor, ImmutableList<ValueSetEnumConstant> enumConstants) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("toCoding")
				.addModifiers(Modifier.PUBLIC)
				.returns(accessor.getCodingType())
				.beginControlFlow("switch(this)");
		for (final var constant : enumConstants) {
			methodBuilder.addStatement("case $L: return new $T($S, $S, $S)",
					constant.getConstantName(), accessor.getCodingType(),
					constant.getSystem(), constant.getCode(), constant.getDisplay().orElse("?"));
		}
		methodBuilder.addStatement("default:throw new $T(\"Unexpected enum value\")", FHIRException.class);
		methodBuilder.endControlFlow();
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Generates the method getSystem.
	 * @param enumBuilder
	 * @param enumConstants
	 */
	private void generateMethodGetSystem(Builder enumBuilder, ImmutableList<ValueSetEnumConstant> enumConstants) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("getSystem")
				.addModifiers(Modifier.PUBLIC)
				.returns(String.class)
				.beginControlFlow("switch(this)");
		for (final var constant : enumConstants) {
			methodBuilder.addStatement("case $L: return $S", constant.getConstantName(), constant.getSystem());
		}
		methodBuilder.addStatement("default: return \"?\"");
		methodBuilder.endControlFlow();
		enumBuilder.addMethod(methodBuilder.build());
		this.logger.exit();
	}

	/**
	 * Generates the method getDisplay.
	 * @param enumBuilder
	 * @param enumConstants
	 */
	private void generateMethodGetDisplay(Builder enumBuilder, ImmutableList<ValueSetEnumConstant> enumConstants) {
		this.logger.entry();
		final var methodBuilder = MethodSpec.methodBuilder("getDisplay")
				.addModifiers(Modifier.PUBLIC)
				.returns(String.class)
				.beginControlFlow("switch(this)");
		for (final var constant : enumConstants) {
			methodBuilder.addStatement("case $L: return $S", constant.getConstantName(), constant.getDisplay().orElse("?"));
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
