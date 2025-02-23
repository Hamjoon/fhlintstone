package the.name.space.fhlintstone.accessors.structuredefinition;

import java.util.Objects;
import java.util.stream.Collectors;

import org.hl7.fhir.r5.model.StructureDefinition;

import com.google.common.collect.ImmutableList;

/**
 * Implementation of {@link IStructureDefinitionDifferentialComponentAccessor}
 * for FHIR Release R4.
 */
public final class StructureDefinitionDifferentialComponentAccessorR5
		implements IStructureDefinitionDifferentialComponentAccessor {

	private final StructureDefinition structureDefinition;

	StructureDefinitionDifferentialComponentAccessorR5(StructureDefinition structureDefinition) {
		this.structureDefinition = structureDefinition;
	}

	@Override
	public ImmutableList<IElementDefinitionAccessor> getElement() {
		if (this.structureDefinition.getDifferential().hasElement()) {
			return ImmutableList
				.copyOf(this.structureDefinition
					.getDifferential()
					.getElement()
					.stream()
					.map(ElementDefinitionAccessorR5::new)
					.collect(Collectors.toList()));
		} else {
			return ImmutableList.of();
		}
	}

	@Override
	public String toString() {
		return this.structureDefinition.getSnapshot().toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.structureDefinition);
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
		final StructureDefinitionDifferentialComponentAccessorR5 other = (StructureDefinitionDifferentialComponentAccessorR5) obj;
		return Objects.equals(this.structureDefinition, other.structureDefinition);
	}
}
