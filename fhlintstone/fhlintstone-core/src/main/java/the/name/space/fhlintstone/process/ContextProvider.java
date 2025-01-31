package the.name.space.fhlintstone.process;

import java.util.Optional;

import javax.inject.Named;
import javax.inject.Singleton;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.FhirVersionEnum;

/**
 * Default implementation of {@link IContextProvider}.
 */
@Named
@Singleton
public class ContextProvider implements IContextProvider {

	final XLogger logger = XLoggerFactory.getXLogger(ContextProvider.class);

	private Optional<FhirVersionEnum> fhirVersion = Optional.empty();
	private Optional<FhirContext> fhirContext = Optional.empty();

	@Override
	public Optional<FhirVersionEnum> getFhirVersion() {
		return this.fhirVersion;
	}

	@Override
	public void setFhirVersion(FhirVersionEnum fhirVersion) throws IllegalStateException {
		this.logger.entry(fhirVersion);
		if (this.fhirContext.isPresent()) {
			if (!this.fhirVersion.orElseThrow().equals(fhirVersion)) {
				throw this.logger.throwing(new IllegalStateException(
						"Changing the FHIR version after context instantiation is not allowed."));
			}
		} else {
			this.fhirVersion = Optional.of(fhirVersion);
		}
		this.logger.exit();
	}

	@Override
	public FhirContext get() {
		this.logger.entry();
		if (this.fhirContext.isEmpty()) {
			if (this.fhirVersion.isEmpty()) {
				throw this.logger.throwing(new IllegalStateException(
						"Unable to instantiate the context without a FHIR version set."));
			}
			this.fhirContext = Optional.of(this.fhirVersion.get().newContext());
		}
		return this.logger.exit(this.fhirContext.get());
	}

}
