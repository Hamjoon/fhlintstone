package the.name.space.fhlintstone.accessors.structuredefinition;

import java.util.Objects;
import java.util.stream.Collectors;

import org.hl7.fhir.r4b.model.StructureDefinition;

import com.google.common.collect.ImmutableList;

/**
 * Implementation of {@link IStructureDefinitionSnapshotComponentAccessor} for
 * FHIR Release 4B.
 */
public final class StructureDefinitionSnapshotComponentAccessorR4B
		implements IStructureDefinitionSnapshotComponentAccessor {

	private final StructureDefinition structureDefinition;

	StructureDefinitionSnapshotComponentAccessorR4B(StructureDefinition structureDefinition) {
		this.structureDefinition = structureDefinition;
	}

	@Override
	public ImmutableList<IElementDefinitionAccessor> getElement() {
		if (this.structureDefinition.getSnapshot().hasElement()) {
			return ImmutableList
				.copyOf(this.structureDefinition
					.getSnapshot()
					.getElement()
					.stream()
					.map(ElementDefinitionAccessorR4B::new)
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
		final StructureDefinitionSnapshotComponentAccessorR4B other = (StructureDefinitionSnapshotComponentAccessorR4B) obj;
		return Objects.equals(this.structureDefinition, other.structureDefinition);
	}
}
