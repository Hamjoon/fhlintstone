package the.name.space.fhlintstone.cli.config;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import ca.uhn.fhir.context.FhirVersionEnum;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import the.name.space.fhlintstone.cli.GenerateCodeCommand;
import the.name.space.fhlintstone.process.ProcessConfiguration;

/**
 * The root element of the configuration file used by {@link GenerateCodeCommand}.
 */
@XmlRootElement(name = "configuration")
public class GeneratorConfiguration {

	final XLogger logger = XLoggerFactory.getXLogger(GeneratorConfiguration.class);

	private FhirVersionEnum fhirVersion;

	@XmlElement(name = "fhirVersion", required = true)
	public FhirVersionEnum getFhirVersion() {
		return this.fhirVersion;
	}

	public void setFhirVersion(FhirVersionEnum fhirVersion) {
		this.fhirVersion = fhirVersion;
	}

	public ProcessConfiguration toProcessorConfiguration() {
		this.logger.entry();
		final var result = ProcessConfiguration.builder()
				.withFhirVersion(this.fhirVersion)
				.build();
		return this.logger.exit(result);
	}

}
