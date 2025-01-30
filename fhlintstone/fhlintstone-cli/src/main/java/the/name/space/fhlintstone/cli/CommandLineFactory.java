package the.name.space.fhlintstone.cli;

import org.eclipse.sisu.space.SpaceModule;
import org.eclipse.sisu.space.URLClassSpace;

import com.google.inject.ConfigurationException;
import com.google.inject.Guice;
import com.google.inject.Injector;

import picocli.CommandLine;
import picocli.CommandLine.IFactory;

public class CommandLineFactory implements IFactory {

	private final Injector injector;

	public CommandLineFactory() {
		final var classloader = CommandLineProcessor.class.getClassLoader();
		final var module = new SpaceModule(new URLClassSpace(classloader), SpaceModule.LOCAL_INDEX, true);
		this.injector = Guice.createInjector(module);
	}

	@Override
	public <K> K create(Class<K> aClass) throws Exception {
		try {
			return this.injector.getInstance(aClass);
		} catch (final ConfigurationException ex) {
			return CommandLine.defaultFactory().create(aClass);
		}
	}

}
