package the.name.space.fhlintstone.accessors.utilities;

import java.io.IOException;
import java.util.ArrayList;

import org.hl7.fhir.exceptions.DefinitionException;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4b.conformance.ProfileUtilities;
import org.hl7.fhir.r4b.context.SimpleWorkerContext;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.accessors.structuredefinition.StructureDefinitionAccessorR4B;

/**
 * Implementation of {@link IProfileUtilities} for FHIR Release R4B.
 */
public class ProfileUtilitiesR4B implements IProfileUtilities {

	final XLogger logger = XLoggerFactory.getXLogger(ProfileUtilitiesR4B.class);

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<SimpleWorkerContext> contextSupplier = Suppliers.memoize(() -> {
		try {
			return new SimpleWorkerContext();
		} catch (FHIRException | IOException e) {
			throw new RuntimeException(e);
		}
	});

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<ProfileUtilities> profileUtilitiesSupplier = Suppliers.memoize(() -> {
		final var context = this.contextSupplier.get();
		return new ProfileUtilities(context, new ArrayList<>(), context);
	});

	@Override
	public void generateSnapshot(IStructureDefinitionAccessor base, IStructureDefinitionAccessor derived, String url,
			String webUrl, String profileName) throws DefinitionException, FHIRException {
		this.logger.entry();

		StructureDefinition baseStructure;
		if (base instanceof final StructureDefinitionAccessorR4B baseAccessor) {
			baseStructure = baseAccessor.getStructureDefinition();
		} else {
			throw this.logger.throwing(new IllegalArgumentException("Base accessor must be a FHIR R4B accessor."));
		}

		StructureDefinition derivedStructure;
		if (derived instanceof final StructureDefinitionAccessorR4B derivedAccessor) {
			derivedStructure = derivedAccessor.getStructureDefinition();
		} else {
			throw this.logger.throwing(new IllegalArgumentException("Derived accessor must be a FHIR R4B accessor."));
		}

		final var profileUtilities = this.profileUtilitiesSupplier.get();

		profileUtilities.generateSnapshot(baseStructure, derivedStructure, url, webUrl, profileName);

		this.logger.exit();
	}

}
