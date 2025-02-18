package the.name.space.fhlintstone.accessors.structuredefinition;

import java.util.Objects;
import java.util.stream.Collectors;

import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;

/**
 * Implementation of {@link IStructureDefinitionDifferentialComponentAccessor}
 * for FHIR Release R4.
 */
public final class StructureDefinitionDifferentialComponentAccessorR5
		implements IStructureDefinitionDifferentialComponentAccessor {

	private final StructureDefinitionDifferentialComponent component;

	StructureDefinitionDifferentialComponentAccessorR5(StructureDefinitionDifferentialComponent component) {
		this.component = component;
	}

	private StructureDefinitionDifferentialComponent getComponent() {
		return this.component;
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<ImmutableList<IElementDefinitionAccessor>> elementSupplier = Suppliers.memoize(() -> {
		if (this.getComponent().hasElement()) {
			return ImmutableList
				.copyOf(this
					.getComponent()
					.getElement()
					.stream()
					.map(ElementDefinitionAccessorR5::new)
					.collect(Collectors.toList()));
		} else {
			return ImmutableList.of();
		}
	});

	@Override
	public ImmutableList<IElementDefinitionAccessor> getElement() {
		return this.elementSupplier.get();
	}

	@Override
	public String toString() {
		return this.component.toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.component);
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
		return Objects.equals(this.component, other.component);
	}
}
