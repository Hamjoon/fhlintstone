package the.name.space.fhlintstone.cli.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import ca.uhn.fhir.context.FhirVersionEnum;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import the.name.space.fhlintstone.cli.GenerateCodeCommand;
import the.name.space.fhlintstone.process.PackageSourceConfiguration;
import the.name.space.fhlintstone.process.ProcessConfiguration;

/**
 * The root element of the configuration file used by
 * {@link GenerateCodeCommand}.
 */
@XmlRootElement(name = "configuration")
public class GeneratorConfiguration {

	final XLogger logger = XLoggerFactory.getXLogger(GeneratorConfiguration.class);

	private FhirVersionEnum fhirVersion;
	private List<PackageSource> packageSources = new ArrayList<>();

	/**
	 * Returns the FHIR version to use.
	 *
	 * @return the FHIR version to use
	 */
	@XmlElement(name = "fhirVersion", required = true)
	public FhirVersionEnum getFhirVersion() {
		return this.fhirVersion;
	}

	/**
	 * Sets the FHIR version to use.
	 *
	 * @param fhirVersion the FHIR version to use
	 */
	public void setFhirVersion(FhirVersionEnum fhirVersion) {
		this.fhirVersion = fhirVersion;
	}

	/**
	 * Returns the list of package sources to use for generation.
	 *
	 * @return the list of package sources to use for generation
	 */
	@XmlElementWrapper(name = "packageSources")
	@XmlElement(name = "packageSource")
	public List<PackageSource> getPackageSources() {
		return this.packageSources;
	}

	/**
	 * Sets the list of package sources to use for generation.
	 *
	 * @param packageSources the list of package sources to use for generation.
	 */
	public void setPackageSources(List<PackageSource> packageSources) {
		this.packageSources = packageSources;
	}

	/**
	 * Converts the configuration to the {@link ProcessConfiguration} used by the
	 * core library.
	 *
	 * @return the {@link ProcessConfiguration} representation of this object
	 */
	public ProcessConfiguration toProcessorConfiguration() {
		this.logger.entry();
		final var packageSourcesConfiguration = new ArrayList<PackageSourceConfiguration>();
		for (final var packageSource: this.packageSources) {
			packageSourcesConfiguration.add(PackageSourceConfiguration.builder()
					.withSourceFile(new File(packageSource.getSourceFile()))
					.build());
		}
		final var result = ProcessConfiguration.builder()
				.withFhirVersion(this.fhirVersion)
				.withPackageSources(packageSourcesConfiguration)
				.build();
		return this.logger.exit(result);
	}

}
