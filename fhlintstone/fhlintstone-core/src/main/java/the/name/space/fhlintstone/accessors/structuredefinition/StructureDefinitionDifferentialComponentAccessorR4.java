package the.name.space.fhlintstone.accessors.structuredefinition;

import java.util.stream.Collectors;

import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;

/**
 * Implementation of {@link IStructureDefinitionDifferentialComponentAccessor}
 * for FHIR Release R4.
 */
public class StructureDefinitionDifferentialComponentAccessorR4
		implements IStructureDefinitionDifferentialComponentAccessor {

	private StructureDefinitionDifferentialComponent component = null;

	StructureDefinitionDifferentialComponentAccessorR4(StructureDefinitionDifferentialComponent component) {
		this.component = component;
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<ImmutableList<IElementDefinitionAccessor>> elementSupplier = Suppliers.memoize(() -> {
		if (this.component.hasElement()) {
			return ImmutableList
				.copyOf(this.component
					.getElement()
					.stream()
					.map(ElementDefinitionAccessorR4::new)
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
}
