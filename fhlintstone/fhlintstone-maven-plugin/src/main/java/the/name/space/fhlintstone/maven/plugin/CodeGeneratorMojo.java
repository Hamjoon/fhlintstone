package the.name.space.fhlintstone.maven.plugin;

import javax.inject.Inject;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.FhirVersionEnum;
import the.name.space.fhlintstone.process.IProcessor;
import the.name.space.fhlintstone.process.ProcessConfiguration;

/**
 * Goal to generate the source code according to the configuration.
 */
@Mojo(name = "generate-code", defaultPhase = LifecyclePhase.GENERATE_SOURCES)
public class CodeGeneratorMojo extends AbstractMojo {

	final XLogger logger = XLoggerFactory.getXLogger(CodeGeneratorMojo.class);

	private final IProcessor processor;

	/**
	 * The FHIR base version to use. Among other things, this controls the {@link FhirContext} instantiation.
	 */
	@Parameter(name="fhirVersion", required = true)
	private FhirVersionEnum fhirVersion;

	/**
	 * Constructor for dependency injection.
	 * @param processor the {@link IProcessor} to use
	 */
	@Inject
	public CodeGeneratorMojo(IProcessor processor) {
		super();
		this.processor = processor;
	}

	@Override
	public void execute() throws MojoExecutionException {
		this.logger.entry();
		final var config = ProcessConfiguration.builder()
				.withFhirVersion(this.fhirVersion)
				.build();
		this.processor.execute(config);
		this.logger.exit();
	}
}
