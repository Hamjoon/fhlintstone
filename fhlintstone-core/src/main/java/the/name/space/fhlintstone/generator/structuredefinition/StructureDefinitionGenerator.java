package the.name.space.fhlintstone.generator.structuredefinition;

import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.palantir.javapoet.ClassName;

import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;
import the.name.space.fhlintstone.process.config.StructureClassInstantiation;

/**
 * Default implementation of {@link IStructureDefinitionGenerator}.
 */
@Named
public class StructureDefinitionGenerator implements IStructureDefinitionGenerator {

	final XLogger logger = XLoggerFactory.getXLogger(StructureDefinitionGenerator.class);

	private final ICodeEmitter codeEmitter;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param codeEmitter the {@link ICodeEmitter} to use
	 */
	@Inject
	public StructureDefinitionGenerator(ICodeEmitter codeEmitter) {
		super();
		this.codeEmitter = codeEmitter;
	}

	@Override
	public void generate(ProcessConfiguration configuration, ITypeInformation typeInformation)
			throws GeneratorException {
		this.logger.entry(typeInformation);

		if (typeInformation.getTypeName() instanceof final ClassName className) {

			this.logger
				.info("Generating class {} for StructureDefinition {}", typeInformation.getTypeName(),
						typeInformation.getResourceURI());

//			final var resource = typeInformation.getResource();
			final var accessor = typeInformation.getAccessor();
			final var classConfig = typeInformation.getConfiguration().orElseThrow();
			final var isAbstract = classConfig.getInstantiation() == StructureClassInstantiation.ABSTRACT;
			final var superClassName = typeInformation.getParentType().orElseThrow().getTypeName();

			final var classData = ClassData
				.builder()
				.withOutputPath(configuration.getOutputPath())
				.withClassName(className)
				.withSuperclassName(superClassName)
				.withAbstractClasss(isAbstract)
				.withStructureDefinitionURL(typeInformation.getResourceURI().toString())
				.withStructureDefinitionName(accessor.getName().orElseThrow())
				.withDescription(accessor.getDescription())
				.withClassAnnotation(typeInformation.getClassAnnotation())
				.build();

			this.codeEmitter.generate(classData);
		} else {
			throw new GeneratorException(String
				.format("Target type name %s for StructureDefinition %s is not a ClassName",
						typeInformation.getTypeName(), typeInformation.getResourceURI()));
		}

		this.logger.exit();
	}

}
