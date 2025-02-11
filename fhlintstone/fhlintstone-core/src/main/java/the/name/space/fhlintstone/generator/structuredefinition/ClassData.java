package the.name.space.fhlintstone.generator.structuredefinition;

import java.util.Optional;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.DatatypeDef;
import ca.uhn.fhir.model.api.annotation.ResourceDef;
import jakarta.annotation.Generated;

/**
 * The information transferred from the {@link IStructureDefinitionGenerator} to
 * the {@link ICodeEmitter}.
 */
public class ClassData {

	/**
	 * Which of the HAPI annotations to place on the generated class.
	 */
	public enum ClassAnnotation {
		/**
		 * Annotate the class with a {@link ResourceDef} annotation. The
		 * <code>name</code> property is not set (according to the annotation
		 * documentation). The <code>id</code> property is currently not set. The
		 * <code>profile</code> property is set to the StructureDefinition URI.
		 */
		RESOURCE,

		/**
		 * Annotate the class with a {@link DatatypeDef} annotation. The
		 * <code>name</code> property is set to the StructureDefinition name.
		 *
		 * TODO determine whether and how to set isSpecialization and profileOf
		 */
		DATATYPE,

		/**
		 * Annotate the class with a {@link Block} annotation. No properties will be set
		 * on the annotation.
		 */
		BLOCK;
	}

	private final String outputPath;
	private final ClassName className;
	private final TypeName superclassName;
	private final boolean abstractClasss;
	private final String structureDefinitionName;
	private final String structureDefinitionURL;
	private final Optional<String> description;
	private final Optional<ClassAnnotation> classAnnotation;

	@Generated("SparkTools")
	private ClassData(Builder builder) {
		this.outputPath = builder.outputPath;
		this.className = builder.className;
		this.superclassName = builder.superclassName;
		this.abstractClasss = builder.abstractClasss;
		this.structureDefinitionName = builder.structureDefinitionName;
		this.structureDefinitionURL = builder.structureDefinitionURL;
		this.description = builder.description;
		this.classAnnotation = builder.classAnnotation;
	}

	/**
	 * @return the outputPath
	 */
	public String getOutputPath() {
		return this.outputPath;
	}

	/**
	 * @return the className
	 */
	public ClassName getClassName() {
		return this.className;
	}

	/**
	 * @return the superclassName
	 */
	public TypeName getSuperclassName() {
		return this.superclassName;
	}

	/**
	 *
	 * @return the abstract flag
	 */
	public boolean isAbstractClasss() {
		return this.abstractClasss;
	}

	/**
	 * @return the structureDefinitionName
	 */
	public String getStructureDefinitionName() {
		return this.structureDefinitionName;
	}

	/**
	 * @return the structureDefinitionURL
	 */
	public String getStructureDefinitionURL() {
		return this.structureDefinitionURL;
	}

	/**
	 * @return the description
	 */
	public Optional<String> getDescription() {
		return this.description;
	}

	/**
	 *
	 * @return the class annotation mode
	 */
	public Optional<ClassAnnotation> getClassAnnotation() {
		return this.classAnnotation;
	}

	/**
	 * Creates builder to build {@link ClassData}.
	 *
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Builder to build {@link ClassData}.
	 */
	@Generated("SparkTools")
	public static final class Builder {
		private String outputPath;
		private ClassName className;
		private TypeName superclassName;
		private boolean abstractClasss;
		private String structureDefinitionName;
		private String structureDefinitionURL;
		private Optional<String> description = Optional.empty();
		private Optional<ClassAnnotation> classAnnotation = Optional.empty();

		private Builder() {
		}

		/**
		 * Builder method for outputPath parameter.
		 *
		 * @param outputPath field to set
		 * @return builder
		 */
		public Builder withOutputPath(String outputPath) {
			this.outputPath = outputPath;
			return this;
		}

		/**
		 * Builder method for className parameter.
		 *
		 * @param className field to set
		 * @return builder
		 */
		public Builder withClassName(ClassName className) {
			this.className = className;
			return this;
		}

		/**
		 * Builder method for superclassName parameter.
		 *
		 * @param superclassName field to set
		 * @return builder
		 */
		public Builder withSuperclassName(TypeName superclassName) {
			this.superclassName = superclassName;
			return this;
		}

		/**
		 * Builder method for abstractClasss parameter.
		 *
		 * @param abstractClasss field to set
		 * @return builder
		 */
		public Builder withAbstractClasss(boolean abstractClasss) {
			this.abstractClasss = abstractClasss;
			return this;
		}

		/**
		 * Builder method for structureDefinitionName parameter.
		 *
		 * @param structureDefinitionName field to set
		 * @return builder
		 */
		public Builder withStructureDefinitionName(String structureDefinitionName) {
			this.structureDefinitionName = structureDefinitionName;
			return this;
		}

		/**
		 * Builder method for structureDefinitionURL parameter.
		 *
		 * @param structureDefinitionURL field to set
		 * @return builder
		 */
		public Builder withStructureDefinitionURL(String structureDefinitionURL) {
			this.structureDefinitionURL = structureDefinitionURL;
			return this;
		}

		/**
		 * Builder method for description parameter.
		 *
		 * @param description field to set
		 * @return builder
		 */
		public Builder withDescription(Optional<String> description) {
			this.description = description;
			return this;
		}

		/**
		 * Builder method for classAnnotation parameter.
		 *
		 * @param classAnnotation field to set
		 * @return builder
		 */
		public Builder withClassAnnotation(Optional<ClassAnnotation> classAnnotation) {
			this.classAnnotation = classAnnotation;
			return this;
		}

		/**
		 * Builder method of the builder.
		 *
		 * @return built class
		 */
		public ClassData build() {
			return new ClassData(this);
		}
	}

	// TODO add builder

}
