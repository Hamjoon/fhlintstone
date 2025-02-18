package the.name.space.fhlintstone.accessors.utilities;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

import org.hl7.fhir.exceptions.DefinitionException;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4b.conformance.ProfileUtilities;
import org.hl7.fhir.r4b.context.SimpleWorkerContext;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.utilities.npm.NpmPackage;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.accessors.structuredefinition.StructureDefinitionAccessorR4B;

/**
 * Implementation of {@link IProfileUtilities} for FHIR Release R4B.
 */
public final class ProfileUtilitiesR4B implements IProfileUtilities {

	final XLogger logger = XLoggerFactory.getXLogger(ProfileUtilitiesR4B.class);

	private final SimpleWorkerContext workerContext;
	private final ProfileUtilities profileUtilities;

	/**
	 * Default constructor.
	 */
	public ProfileUtilitiesR4B() {
		super();
		try {
			this.workerContext = new SimpleWorkerContext();
			this.profileUtilities = new ProfileUtilities(this.workerContext, new ArrayList<>(), this.workerContext);
		} catch (FHIRException | IOException e) {
			throw this.logger.throwing(new RuntimeException("Unable to initialize SimpleWorkerContext", e));
		}
	}

	@Override
	public void loadPackage(NpmPackage pkg) {
		try {
			this.workerContext.loadFromPackage(pkg, null);
		} catch (FHIRException | IOException e) {
			throw this.logger.throwing(new RuntimeException("Unable to register package", e));
		}
	}

	@Override
	public void generateSnapshot(IStructureDefinitionAccessor base, IStructureDefinitionAccessor derived, String url,
			String webUrl, String profileName) throws DefinitionException, FHIRException {
		this.logger.entry();

		StructureDefinition baseStructure;
		if (base instanceof final StructureDefinitionAccessorR4B baseAccessor) {
			baseStructure = baseAccessor.getStructureDefinition();
		} else {
			throw this.logger.throwing(new IllegalArgumentException("Base accessor must be a FHIR R4 accessor."));
		}

		StructureDefinition derivedStructure;
		if (derived instanceof final StructureDefinitionAccessorR4B derivedAccessor) {
			derivedStructure = derivedAccessor.getStructureDefinition();
		} else {
			throw this.logger.throwing(new IllegalArgumentException("Derived accessor must be a FHIR R4 accessor."));
		}

		this.profileUtilities.setDebug(this.logger.isDebugEnabled());

		this.profileUtilities.generateSnapshot(baseStructure, derivedStructure, url, webUrl, profileName);

		this.logger.exit();
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.profileUtilities, this.workerContext);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final ProfileUtilitiesR4B other = (ProfileUtilitiesR4B) obj;
		return Objects.equals(this.profileUtilities, other.profileUtilities)
				&& Objects.equals(this.workerContext, other.workerContext);
	}

}
