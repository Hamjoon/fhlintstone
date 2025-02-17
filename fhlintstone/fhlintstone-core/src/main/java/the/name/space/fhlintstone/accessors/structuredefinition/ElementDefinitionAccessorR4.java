package the.name.space.fhlintstone.accessors.structuredefinition;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;

/**
 * Implementation of {@link IElementDefinitionAccessor} for FHIR Release R4.
 */
public class ElementDefinitionAccessorR4 implements IElementDefinitionAccessor {

	private final ElementDefinition elementDefinition;

	ElementDefinitionAccessorR4(ElementDefinition elementDefinition) {
		this.elementDefinition = elementDefinition;
	}

	@Override
	public Optional<String> getId() {
		if (this.elementDefinition.hasId()) {
			return Optional.of(this.elementDefinition.getId());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public Optional<Integer> getMin() {
		if (this.elementDefinition.hasMin()) {
			return Optional.of(this.elementDefinition.getMin());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> getMax() {
		if (this.elementDefinition.hasMax()) {
			return Optional.of(this.elementDefinition.getMax());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public String toString() {
		return this.elementDefinition.toString();
	}
}
