package the.name.space.fhlintstone.accessors.structuredefinition;

import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;

/**
 * Implementation of {@link IStructureDefinitionAccessor} for FHIR version R4B.
 * i.e. wrapping {@link StructureDefinition}.
 */
public class StructureDefinitionAccessorR4B implements IStructureDefinitionAccessor {

	final XLogger logger = XLoggerFactory.getXLogger(StructureDefinitionAccessorR4B.class);

	private StructureDefinition structureDefinition;

	/**
	 * Casting constructor.
	 *
	 * @param resource the resource (assumed to be a {@link StructureDefinition})
	 */
	public StructureDefinitionAccessorR4B(IBaseResource resource) {
		if (resource instanceof final StructureDefinition sd) {
			this.structureDefinition = sd;
		} else {
			throw new IllegalArgumentException(String
				.format("Expected type org.hl7.fhir.r4b.model.StructureDefinition, actual type %s",
						resource.getClass().getCanonicalName()));
		}
	}

	/**
	 * Returns the wrapped {@link StructureDefinition}. Do not use outside of the
	 * accessor packages.
	 *
	 * @return the wrapped {@link StructureDefinition}
	 */
	public StructureDefinition getStructureDefinition() {
		return this.structureDefinition;
	}

	@Override
	public Optional<String> getName() {
		if (this.structureDefinition.hasName()) {
			return Optional.of(this.structureDefinition.getName());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> getUrl() {
		if (this.structureDefinition.hasUrl()) {
			return Optional.of(this.structureDefinition.getUrl());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> getDescription() {
		if (this.structureDefinition.hasDescription()) {
			return Optional.of(this.structureDefinition.getDescription());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> getType() {
		if (this.structureDefinition.hasType()) {
			return Optional.of(this.structureDefinition.getType());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> getBaseDefinition() {
		if (this.structureDefinition.hasBaseDefinition()) {
			return Optional.of(this.structureDefinition.getBaseDefinition());
		} else {
			return Optional.empty();
		}
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<IStructureDefinitionSnapshotComponentAccessor> snapshotSupplier = Suppliers
		.memoize(() -> new StructureDefinitionSnapshotComponentAccessorR4B(this.structureDefinition.getSnapshot()));

	@Override
	public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() {
		if (this.structureDefinition.hasDescription()) {
			return Optional.of(this.snapshotSupplier.get());
		} else {
			return Optional.empty();
		}
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<IStructureDefinitionDifferentialComponentAccessor> differentialSupplier = Suppliers
		.memoize(() -> new StructureDefinitionDifferentialComponentAccessorR4B(
				this.structureDefinition.getDifferential()));

	@Override
	public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() {
		if (this.structureDefinition.hasDescription()) {
			return Optional.of(this.differentialSupplier.get());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public String toString() {
		return this.structureDefinition.toString();
	}
}
