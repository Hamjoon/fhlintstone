package the.name.space.fhlintstone.packages;

import java.io.File;
import java.net.URL;
import java.util.Map;

import com.google.common.collect.ImmutableMap;

import jakarta.annotation.Generated;

public class FhirPackage implements IFhirPackage {

	private final File sourceFile;
	private final String name;
	private final String version;
	private final URL canonicalURL;
	private final ImmutableMap<String, String> dependencies;

	@Generated("SparkTools")
	private FhirPackage(Builder builder) {
		this.sourceFile = builder.sourceFile;
		this.name = builder.name;
		this.version = builder.version;
		this.canonicalURL = builder.canonicalURL;
		this.dependencies = builder.dependencies;
	}

	@Override
	public File getSourceFile() {
		return this.sourceFile;
	}

	@Override
	public String getName() {
		return this.name;
	}

	@Override
	public String getVersion() {
		return this.version;
	}

	@Override
	public URL getCanonicalURL() {
		return this.canonicalURL;
	}

	@Override
	public ImmutableMap<String, String> getDependencies() {
		return this.dependencies;
	}

	@Generated("SparkTools")
	public static Builder builder() {
		return new Builder();
	}

	@Generated("SparkTools")
	public static final class Builder {
		private File sourceFile;
		private String name;
		private String version;
		private URL canonicalURL;
		private ImmutableMap<String, String> dependencies;

		private Builder() {
		}

		public Builder withSourceFile(File sourceFile) {
			this.sourceFile = sourceFile;
			return this;
		}

		public Builder withName(String name) {
			this.name = name;
			return this;
		}

		public Builder withVersion(String version) {
			this.version = version;
			return this;
		}

		public Builder withCanonicalURL(URL canonicalURL) {
			this.canonicalURL = canonicalURL;
			return this;
		}

		public Builder withDependencies(Map<String, String> dependencies) {
			this.dependencies = ImmutableMap.copyOf(dependencies);
			return this;
		}

		public IFhirPackage build() {
			return new FhirPackage(this);
		}
	}



}
