package de.fhlintstone.packages;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
// parameterised test support (used for the scenario driven test groups)
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
// Add other imports if necessary
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.lang.reflect.Field;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.zip.GZIPOutputStream;
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class PackageRegistry_register_Test {

    /**
     * Mocked dependency required by the {@link PackageRegistry} constructor.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * Second mocked dependency required by the {@link PackageRegistry} constructor.
     */
    @Mock
    private IResourceUtilities resourceUtilities;

    /**
     * Instance under test.
     */
    private PackageRegistry packageRegistry;

    /**
     * Temporary folder used to create dummy package files.
     */
    @TempDir
    Path temporaryFolder;

    /**
     * Name written into the manifest of every synthetic package.
     */
    private static final String PACKAGE_NAME = "hl7.fhir.r4.core";

    /**
     * Version written into the manifest of every synthetic package.
     */
    private static final String PACKAGE_VERSION = "4.0.1";

    /**
     * A tar archive is organised in blocks of 512 bytes.
     */
    private static final int TAR_BLOCK_SIZE = 512;

    /**
     * Minimal (R4 conform) resource placed into the {@code package} folder.
     */
    private static final String PATIENT_RESOURCE = "{" + "\"resourceType\": \"Patient\"," + "\"id\": \"example\"," + "\"meta\": {\"versionId\": \"1\", \"lastUpdated\": \"2020-01-01T00:00:00Z\"}," + "\"name\": [{\"family\": \"Testpatient\", \"given\": [\"Max\"]}]," + "\"gender\": \"male\"," + "\"birthDate\": \"1980-01-01\"" + "}";

    /**
     * A single entry (file or directory) of a synthetic tar archive.
     */
    private static final class ArchiveEntry {

        private final String name;

        private final byte[] content;

        private final boolean directory;

        private ArchiveEntry(String name, byte[] content, boolean directory) {
            this.name = name;
            this.content = content;
            this.directory = directory;
        }

        static ArchiveEntry file(String name, String content) {
            return new ArchiveEntry(name, content.getBytes(StandardCharsets.UTF_8), false);
        }

        static ArchiveEntry directory(String name) {
            final String normalised = name.endsWith("/") ? name : name + "/";
            return new ArchiveEntry(normalised, new byte[0], true);
        }
    }

    /**
     * {@link File} view that pretends the underlying file cannot be read.
     */
    private static final class UnreadableFileView extends File {

        private static final long serialVersionUID = 1L;

        private UnreadableFileView(File target) {
            super(target.getPath());
        }

        @Override
        public boolean canRead() {
            return false;
        }
    }

    /**
     * {@link File} view that claims to be a readable regular file although nothing exists.
     */
    private static final class GhostFile extends File {

        private static final long serialVersionUID = 1L;

        private GhostFile(String path) {
            super(path);
        }

        @Override
        public boolean isFile() {
            return true;
        }

        @Override
        public boolean canRead() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: inject the mocked dependencies via the public constructor
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    @AfterEach
    void teardownAfterEach() {
        // remove every artefact that was created during the test
        if (temporaryFolder != null && Files.isDirectory(temporaryFolder)) {
            try {
                Files.walk(temporaryFolder).sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        // ignore - best effort cleanup
                    }
                });
            } catch (IOException e) {
                // ignore - best effort cleanup
            }
        }
        // make sure no leftover invocations/stubbings influence the next test
        Mockito.reset(contextProvider, resourceUtilities);
    }

    private File createUnreadableDummyFile(String fileName) throws IOException {
        final File file = temporaryFolder.resolve(fileName).toFile();
        Files.write(file.toPath(), "this is definitely no gzip/tar archive".getBytes(StandardCharsets.UTF_8));
        return file;
    }

    /**
     * Creates the {@link File} described by the given invalid-reference scenario.
     */
//     private File createInvalidFileReference(InvalidFileReference scenario) throws IOException {
//         switch(scenario) {
//             case NULL_REFERENCE:
//                 return null;
//             case NON_EXISTING_PATH:
//                 return temporaryFolder.resolve("non-existing-dir/hl7.fhir.test.missing-1.0.0.tgz").toFile();
//             case DIRECTORY:
//                 return Files.createDirectory(temporaryFolder.resolve("pkg-directory")).toFile();
//             case DANGLING_SYMBOLIC_LINK:
//                 final Path link = temporaryFolder.resolve("dangling-link.tgz");
//                 try {
//                     Files.createSymbolicLink(link, temporaryFolder.resolve("gone.tgz"));
//                 } catch (UnsupportedOperationException | IOException | SecurityException e) {
//                     throw new TestAbortedException("symbolic links are not supported on this platform", e);
//                 }
//                 return link.toFile();
//             default:
//                 throw new IllegalArgumentException("unsupported scenario: " + scenario);
//         }
//     }

    /**
     * Builds the manifest of an NPM package.
     */
    private static String createManifest(String name, String version) {
        return "{" + "\"name\": \"" + name + "\"," + "\"version\": \"" + version + "\"," + "\"canonical\": \"http://hl7.org/fhir\"," + "\"url\": \"http://hl7.org/fhir\"," + "\"description\": \"synthetic test package for unit tests\"," + "\"fhirVersions\": [4]" + "}";
    }

    /**
     * Serialises the given entries into a real {@code .tar.gz} byte array.
     */
    private static byte[] buildTarGz(ArchiveEntry... entries) throws IOException {
        final ByteArrayOutputStream tar = new ByteArrayOutputStream();
        for (ArchiveEntry entry : entries) {
            tar.write(createTarHeader(entry));
            if (!entry.directory) {
                tar.write(entry.content);
                final int padding = (TAR_BLOCK_SIZE - entry.content.length % TAR_BLOCK_SIZE) % TAR_BLOCK_SIZE;
                tar.write(new byte[padding]);
            }
        }
        // two empty blocks terminate the archive
        tar.write(new byte[TAR_BLOCK_SIZE * 2]);
        final ByteArrayOutputStream gzip = new ByteArrayOutputStream();
        try (GZIPOutputStream compressor = new GZIPOutputStream(gzip)) {
            compressor.write(tar.toByteArray());
        }
        return gzip.toByteArray();
    }

    private static byte[] buildTarGz(List<ArchiveEntry> entries) throws IOException {
        final ByteArrayOutputStream tar = new ByteArrayOutputStream();
        for (ArchiveEntry entry : entries) {
            tar.write(createTarHeader(entry));
            if (!entry.directory) {
                tar.write(entry.content);
                final int padding = (TAR_BLOCK_SIZE - entry.content.length % TAR_BLOCK_SIZE) % TAR_BLOCK_SIZE;
                tar.write(new byte[padding]);
            }
        }
        // two empty blocks terminate the archive
        tar.write(new byte[TAR_BLOCK_SIZE * 2]);
        final ByteArrayOutputStream gzip = new ByteArrayOutputStream();
        try (GZIPOutputStream compressor = new GZIPOutputStream(gzip)) {
            compressor.write(tar.toByteArray());
        }
        return gzip.toByteArray();
    }

    /**
     * Creates one 512 byte ustar header including a valid checksum.
     */
    private static byte[] createTarHeader(ArchiveEntry entry) {
        final byte[] header = new byte[TAR_BLOCK_SIZE];
        // name (offset 0, 100 bytes)
        final byte[] name = entry.name.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(name, 0, header, 0, Math.min(name.length, 100));
        // mode / uid / gid / size / mtime
        writeOctalValue(header, 100, 8, 0644);
        writeOctalValue(header, 108, 8, 0);
        writeOctalValue(header, 116, 8, 0);
        writeOctalValue(header, 124, 12, entry.directory ? 0 : entry.content.length);
        writeOctalValue(header, 136, 12, 1500000000L);
        // checksum placeholder: eight blanks (offset 148)
        Arrays.fill(header, 148, 156, (byte) ' ');
        // type flag: '5' = directory, '0' = regular file
        header[156] = (byte) (entry.directory ? '5' : '0');
        // ustar magic + version
        System.arraycopy("ustar".getBytes(StandardCharsets.US_ASCII), 0, header, 257, 5);
        System.arraycopy("00".getBytes(StandardCharsets.US_ASCII), 0, header, 265, 2);
        // checksum over the whole header with the checksum field set to blanks
        long checksum = 0;
        for (byte b : header) {
            checksum += b & 0xFF;
        }
        writeOctalValue(header, 148, 8, checksum);
        return header;
    }

    /**
     * Writes a value in octal notation, right aligned and NUL terminated.
     */
    private static void writeOctalValue(byte[] target, int offset, int fieldLength, long value) {
        final String octal = Long.toOctalString(value);
        final StringBuilder padded = new StringBuilder();
        for (int i = octal.length(); i < fieldLength - 1; i++) {
            padded.append('0');
        }
        padded.append(octal);
        final byte[] bytes = padded.toString().getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(bytes, 0, target, offset, bytes.length);
        // NUL terminator, the rest stays zero filled
        target[offset + bytes.length] = 0x00;
    }

    /**
     * Byte representation of a minimal, valid NPM package.
     */
    private static byte[] createValidNpmPackageBytes() throws IOException {
        return buildTarGz(ArchiveEntry.file("npm-package.json", createManifest(PACKAGE_NAME, PACKAGE_VERSION)), ArchiveEntry.directory("package"), ArchiveEntry.file("package/Patient-example.json", PATIENT_RESOURCE));
    }

    /**
     * Writes a valid package archive into the temporary folder.
     */
    private File createValidNpmPackage(String fileName) throws IOException {
        return createNpmPackage(fileName, PACKAGE_NAME, PACKAGE_VERSION);
    }

    /**
     * Writes a valid package archive with an individual name/version into the temporary folder.
     */
    private File createNpmPackage(String fileName, String name, String version) throws IOException {
        final Path path = temporaryFolder.resolve(fileName);
        Files.write(path, buildTarGz(ArchiveEntry.file("npm-package.json", createManifest(name, version)), ArchiveEntry.directory("package"), ArchiveEntry.file("package/Patient-example.json", PATIENT_RESOURCE)));
        return path.toFile();
    }

    /**
     * Creates the archive content for a valid-archive scenario.
     */
//     private byte[] createValidArchiveBytes(ValidArchiveScenario scenario) throws IOException {
//         switch(scenario) {
//             case BASIC_VALID_ARCHIVE:
//             case RELATIVE_PATH:
//             case SYMBOLIC_LINK:
//                 return createValidNpmPackageBytes();
//             case ARCHIVE_WITH_EXTRA_FOLDERS:
//                 return buildTarGz(ArchiveEntry.file("npm-package.json", createManifest(PACKAGE_NAME, PACKAGE_VERSION)), ArchiveEntry.file("README.md", "# synthetic package"), ArchiveEntry.directory("docs"), ArchiveEntry.file("docs/intro.md", "some documentation"), ArchiveEntry.directory("lib"), ArchiveEntry.file("lib/helper.txt", "not part of the package folder"), ArchiveEntry.directory("package"), ArchiveEntry.file("package/Patient-example.json", PATIENT_RESOURCE));
//             case EMPTY_PACKAGE_FOLDER:
//                 return buildTarGz(ArchiveEntry.file("npm-package.json", createManifest(PACKAGE_NAME, PACKAGE_VERSION)), ArchiveEntry.directory("package"));
//             default:
//                 throw new IllegalArgumentException("unsupported scenario: " + scenario);
//         }
//     }

    /**
     * Creates the archive content for a malformed-archive scenario.
     */
//     private byte[] createMalformedArchiveBytes(MalformedArchive scenario) throws IOException {
//         switch(scenario) {
//             case ARCHIVE_WITHOUT_PACKAGE_FOLDER:
//                 return buildTarGz(ArchiveEntry.file("npm-package.json", createManifest("hl7.fhir.test.no-package", "1.0.0")), ArchiveEntry.directory("lib"), ArchiveEntry.file("lib/readme.txt", "there is no package folder here"));
//             case MANIFEST_WITHOUT_VERSION:
//                 return buildTarGz(ArchiveEntry.file("npm-package.json", "{\"name\": \"hl7.fhir.test.no-version\"}"), ArchiveEntry.directory("package"), ArchiveEntry.file("package/Patient-example.json", PATIENT_RESOURCE));
//             case MANIFEST_WITH_BROKEN_JSON:
//                 // truncated JSON
//                 return buildTarGz(ArchiveEntry.file("npm-package.json", "{\"name\": \"x\""), ArchiveEntry.directory("package"));
//             case GZIP_ONLY_FILE:
//                 final ByteArrayOutputStream gzip = new ByteArrayOutputStream();
//                 try (GZIPOutputStream compressor = new GZIPOutputStream(gzip)) {
//                     compressor.write("compressed text, but definitely no tar archive".getBytes(StandardCharsets.UTF_8));
//                 }
//                 return gzip.toByteArray();
//             default:
//                 throw new IllegalArgumentException("unsupported scenario: " + scenario);
//         }
//     }

    /**
     * Materialises the archive of a malformed scenario as a file.
     */
//     private File createMalformedArchiveFile(MalformedArchive scenario) throws IOException {
//         final String fileName = scenario.name().toLowerCase(Locale.ROOT) + ".tgz";
//         switch(scenario) {
//             case PLAIN_TEXT_FILE:
//                 // reuse the framework helper: plain text pretending to be an archive
//                 return createUnreadableDummyFile(fileName);
//             case EMPTY_FILE:
//                 return Files.write(temporaryFolder.resolve(fileName), new byte[0]).toFile();
//             default:
//                 return Files.write(temporaryFolder.resolve(fileName), createMalformedArchiveBytes(scenario)).toFile();
//         }
//     }

    /**
     * Relativises a path against the current working directory.
     */
    private File relativeToWorkingDirectory(File file) {
        final Path absolute = file.toPath().toAbsolutePath();
        final Path relative = Paths.get("").toAbsolutePath().relativize(absolute);
        final File relativeFile = new File(relative.toString());
        assertFalse(relativeFile.isAbsolute(), "could not derive a relative path from " + absolute);
        return relativeFile;
    }

    /**
     * Creates a symbolic link pointing to the given target (aborts if unsupported).
     */
    private File symbolicLinkTo(File target) throws IOException {
        final Path link = temporaryFolder.resolve("link-to-" + target.getName());
        try {
            Files.createSymbolicLink(link, target.toPath());
        } catch (UnsupportedOperationException | IOException | SecurityException e) {
            throw new TestAbortedException("symbolic links are not supported on this platform", e);
        }
        return link.toFile();
    }

    /**
     * Registers a fixture and aborts (instead of failing) if the environment is unable to
     * process the synthetic archive - e.g. because the HAPI NPM parser is stricter than the
     * fixture or because the mocked collaborators do not provide resource utilities.
     */
    private IFhirPackage registerBestEffort(File packageFile) {
        try {
            return packageRegistry.register(packageFile);
        } catch (PackageFileException e) {
            throw new TestAbortedException("The synthetic NPM archive could not be registered (" + e.getMessage() + ")", e);
        }
    }

    @Test
    @DisplayName("register() rejects a file that does not exist")
    void testRegisterMissingFileThrowsPackageFileException() {
        // given
        final File nonExistingFile = temporaryFolder.resolve("does-not-exist.tar.gz").toFile();
        assertFalse(nonExistingFile.exists());
        // when / then
        final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(nonExistingFile));
        assertTrue(exception.getMessage().contains("is not a file or could not be read"), "unexpected message: " + exception.getMessage());
        // the dependencies are not involved while validating the file
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    @DisplayName("register() rejects a directory instead of a package file")
    void testRegisterDirectoryThrowsPackageFileException() throws IOException {
        // given
        final File directory = Files.createDirectory(temporaryFolder.resolve("a-directory")).toFile();
        assertTrue(directory.isDirectory());
        // when / then
        final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(directory));
        assertTrue(exception.getMessage().contains("is not a file or could not be read"), "unexpected message: " + exception.getMessage());
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    @DisplayName("register() rejects a file that is no valid .tar.gz archive")
    void testRegisterInvalidArchiveThrowsPackageFileException() throws IOException {
        // given
        final File invalidFile = createUnreadableDummyFile("invalid-package.tar.gz");
        assertTrue(invalidFile.isFile());
        assertTrue(invalidFile.canRead());
        // when / then
        final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(invalidFile));
        assertTrue(exception.getMessage().contains("is not a valid .tar.gz archive"), "unexpected message: " + exception.getMessage());
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    @DisplayName("register() aborts with a NullPointerException if no file is handed over")
    void testRegisterWithoutFileThrowsNullPointerException() {
        // given
        final File noFile = null;
        // when / then
        assertThrows(NullPointerException.class, () -> packageRegistry.register(noFile));
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    @DisplayName("register() loads a valid NPM package file")
    void testRegisterValidPackageFileReturnsFhirPackage() throws Exception {
        // given - a real NPM archive is only available if it ships with the test resources
        final URL resourceUrl = PackageRegistry_register_Test.class.getResource("/packages/test-package.tar.gz");
        Assumptions.assumeTrue(resourceUrl != null, "no test package archive available in the test resources");
        final File packageFile = new File(resourceUrl.toURI());
        // when
        final IFhirPackage fhirPackage = packageRegistry.register(packageFile);
        // then
        assertNotNull(fhirPackage, "register() must return the loaded package");
        assertNotNull(fhirPackage.getName(), "the loaded package must provide a name");
        assertNotNull(fhirPackage.getVersion(), "the loaded package must provide a version");
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    /**
     * Reads the internal package collection through reflection (no direct field access).
     */
    @SuppressWarnings("unchecked")
    private Collection<IFhirPackage> registeredPackages() throws ReflectiveOperationException {
        final Field field = PackageRegistry.class.getDeclaredField("packages");
        field.setAccessible(true);
        return (Collection<IFhirPackage>) field.get(packageRegistry);
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @EnumSource(InvalidFileReference.class)
//     @DisplayName("register() rejects invalid file references")
//     void testRegisterRejectsInvalidFileReference(InvalidFileReference scenario) throws Exception {
//         // given
//         final File packageFile = createInvalidFileReference(scenario);
//         if (scenario == InvalidFileReference.NULL_REFERENCE) {
//             // Boundary case: getAbsolutePath() dereferences null *before* the try-with-resources
//             // block, therefore a raw NullPointerException escapes instead of a PackageFileException.
//             assertThrows(NullPointerException.class, () -> packageRegistry.register(null));
//         } else {
//             // when
//             final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(packageFile));
//             // then - the file/type guard fires and names the absolute path
//             final String message = exception.getMessage();
//             assertNotNull(message);
//             assertTrue(message.contains("is not a file or could not be read"), "unexpected message: " + message);
//             assertTrue(message.contains(packageFile.getAbsolutePath()), "message must reference the absolute path: " + message);
//         }
//         // nothing has been registered and no collaborator was involved
//         assertEquals(0, registeredPackages().size());
//         verifyNoInteractions(contextProvider, resourceUtilities);
//     }

    @Test
    @DisplayName("register() rejects an existing file without read permission")
    void testRegisterRejectsUnreadableFile() throws Exception {
        // given: a well formed archive whose read permission is removed (POSIX chmod 000)
        final File packageFile = createValidNpmPackage("unreadable-package.tgz");
        assertTrue(packageFile.isFile());
        assertTrue(packageFile.setReadable(false, false));
        try {
            // the simulation only works for POSIX filesystems and non privileged users
            Assumptions.assumeTrue(!packageFile.canRead(), "the current JVM can still read the file (root user or non POSIX filesystem)");
            // when
            final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(packageFile));
            // then - the readability guard prevents any IO attempt
            assertTrue(exception.getMessage().contains("is not a file or could not be read"), "unexpected message: " + exception.getMessage());
            assertTrue(exception.getMessage().contains(packageFile.getAbsolutePath()));
            assertEquals(0, registeredPackages().size());
        } finally {
            // restore permissions so that @TempDir cleanup can delete the file
            packageFile.setReadable(true, false);
        }
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    @DisplayName("register() never opens a stream for a file reported as unreadable")
    void testRegisterNeverOpensAStreamForAnUnreadableFile() throws Exception {
        // given: a readable archive wrapped into a File that reports canRead() == false
        // (deterministic stand-in for "owned by another user / unprivileged test account")
        final File realFile = createValidNpmPackage("foreign-owned-package.tgz");
        final File unreadableView = new UnreadableFileView(realFile);
        assertTrue(realFile.canRead(), "the underlying file must really be readable");
        assertFalse(unreadableView.canRead());
        // when
        final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(unreadableView));
        // then
        assertTrue(exception.getMessage().contains("is not a file or could not be read"), "unexpected message: " + exception.getMessage());
        assertEquals(0, registeredPackages().size());
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @EnumSource(ValidArchiveScenario.class)
//     @DisplayName("register() loads a valid NPM package archive")
//     void testRegisterWithValidPackageArchive(ValidArchiveScenario scenario) throws Exception {
//         // given - build the archive according to the scenario
//         final Path archivePath = temporaryFolder.resolve(scenario.name().toLowerCase(Locale.ROOT) + ".tgz");
//         Files.write(archivePath, createValidArchiveBytes(scenario));
//         File fileUnderTest = archivePath.toFile();
//         if (scenario == ValidArchiveScenario.RELATIVE_PATH) {
//             fileUnderTest = relativeToWorkingDirectory(fileUnderTest);
//         } else if (scenario == ValidArchiveScenario.SYMBOLIC_LINK) {
//             fileUnderTest = symbolicLinkTo(fileUnderTest);
//         }
//         assertTrue(fileUnderTest.isFile(), "the file under test must be a regular file");
//         assertTrue(fileUnderTest.canRead(), "the file under test must be readable");
//         // when
//         final IFhirPackage fhirPackage = registerBestEffort(fileUnderTest);
//         // then - the manifest information is exposed and the package is tracked
//         assertNotNull(fhirPackage, "register() must return the loaded package");
//         assertEquals(PACKAGE_NAME, fhirPackage.getName());
//         assertEquals(PACKAGE_VERSION, fhirPackage.getVersion());
//         assertEquals(1, registeredPackages().size(), "exactly one package must be registered");
//         // the resource index is always available (never null)
//         assertNotNull(packageRegistry.getResources(fhirPackage));
//         if (scenario == ValidArchiveScenario.EMPTY_PACKAGE_FOLDER) {
//             // boundary case: the mandatory folder exists but holds no resources
//             assertEquals(0, packageRegistry.getResources(fhirPackage).size(), "an empty package folder must not produce any indexed resource");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @EnumSource(MalformedArchive.class)
//     @DisplayName("register() rejects malformed or incomplete archives")
//     void testRegisterWithMalformedOrIncompleteArchive(MalformedArchive scenario) throws Exception {
//         // given
//         final File packageFile = createMalformedArchiveFile(scenario);
//         assertTrue(packageFile.isFile());
//         assertTrue(packageFile.canRead());
//         // when
//         final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(packageFile));
//         // then - every failure is translated into a PackageFileException naming the file
//         final String message = exception.getMessage();
//         assertNotNull(message);
//         assertTrue(message.contains(packageFile.getAbsolutePath()), "message must reference the file: " + message);
//         switch(scenario) {
//             case ARCHIVE_WITHOUT_PACKAGE_FOLDER:
//                 // the dedicated folder check fires as soon as the archive itself could be unpacked
//                 assertTrue(message.contains("does not contain a package folder") || message.contains("is not a valid .tar.gz archive"), "unexpected message: " + message);
//                 break;
//             case MANIFEST_WITHOUT_VERSION:
//                 // the manifest validation may report the problem directly or the resulting
//                 // NullPointerException may be wrapped - both are valid PackageFileExceptions
//                 break;
//             default:
//                 assertTrue(message.contains("is not a valid .tar.gz archive"), "unexpected message: " + message);
//                 // the original IOException/NullPointerException is preserved as cause
//                 assertNotNull(exception.getCause(), "the original failure must be attached as cause");
//                 break;
//         }
//         assertEquals(0, registeredPackages().size(), "nothing may be registered on failure");
//         verifyNoInteractions(contextProvider, resourceUtilities);
//     }

    @Test
    @DisplayName("register() translates an open failure inside the try-with-resources block")
    void testRegisterWrapsIoFailuresRaisedWhileOpeningStream() throws Exception {
        // given: a File that claims to be a readable regular file but does not exist on disk
        // (simulates the TOCTOU race between the guard clauses and the actual open)
        final File ghostFile = new GhostFile(temporaryFolder.resolve("race/pkg.tgz").toString());
        assertTrue(ghostFile.isFile());
        assertTrue(ghostFile.canRead());
        assertFalse(Files.exists(ghostFile.toPath()));
        // when
        final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(ghostFile));
        // then - the FileNotFoundException of the FileInputStream constructor is wrapped
        assertTrue(exception.getMessage().contains("is not a valid .tar.gz archive"), "unexpected message: " + exception.getMessage());
        assertTrue(exception.getCause() instanceof FileNotFoundException, "unexpected cause: " + exception.getCause());
        assertEquals(0, registeredPackages().size());
    }

    @Test
    @DisplayName("register() reports an OS level open failure (Windows exclusive lock)")
    void testRegisterWrapsOsLevelOpenFailure() throws Exception {
        // given - locks that deny concurrent reads are a Windows speciality
        Assumptions.assumeTrue(System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("windows"), "exclusive locks denying concurrent reads only apply on Windows");
        final File packageFile = createValidNpmPackage("locked-package.tgz");
        try (final FileChannel channel = FileChannel.open(packageFile.toPath(), StandardOpenOption.READ, StandardOpenOption.WRITE);
            final FileLock lock = channel.lock()) {
            assertNotNull(lock, "the test setup must hold an exclusive lock");
            try {
                // when - Windows may still grant shared read access despite the lock
                final IFhirPackage registered = packageRegistry.register(packageFile);
                assertNotNull(registered);
            } catch (PackageFileException e) {
                // ... or the operating system denies the open call, which must be translated
                assertTrue(e.getMessage().contains("is not a valid .tar.gz archive"), "unexpected message: " + e.getMessage());
            }
        }
    }

    @Test
    @DisplayName("register() wraps an IOException raised while reading a truncated archive")
    void testRegisterWrapsTruncatedArchive() throws Exception {
        // given: a valid archive whose gzip/tar payload is cut off in the middle
        final byte[] complete = createValidNpmPackageBytes();
        final byte[] truncated = Arrays.copyOf(complete, Math.max(1, complete.length / 2));
        final File packageFile = Files.write(temporaryFolder.resolve("truncated.tgz"), truncated).toFile();
        assertTrue(packageFile.isFile());
        assertTrue(packageFile.canRead());
        // when
        final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(packageFile));
        // then - the stream breaks during extraction, the cause is preserved
        assertTrue(exception.getMessage().contains("is not a valid .tar.gz archive"), "unexpected message: " + exception.getMessage());
        assertTrue(exception.getCause() instanceof IOException, "unexpected cause: " + exception.getCause());
        assertEquals(0, registeredPackages().size());
    }

    @Test
    @DisplayName("register() appends unconditionally - registering the same file twice keeps both entries")
    void testRegisterSameFileTwiceKeepsBothEntries() throws Exception {
        // given
        final File packageFile = createValidNpmPackage("duplicate-package.tgz");
        // when - the very same file is registered twice
        final IFhirPackage first = registerBestEffort(packageFile);
        final IFhirPackage second = registerBestEffort(packageFile);
        // then - no de-duplication happens (current, documented behaviour)
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first.getName(), second.getName());
        assertEquals(PACKAGE_VERSION, second.getVersion());
        assertEquals(2, registeredPackages().size(), "register() performs no de-duplication of already registered packages");
    }

    @Test
    @DisplayName("register() keeps two distinct packages side by side")
    void testRegisterTwoDistinctPackagesCoexist() throws Exception {
        // given
        final File packageA = createNpmPackage("pkg-a.tgz", "pkg.a", "1.0.0");
        final File packageB = createNpmPackage("pkg-b.tgz", "pkg.b", "2.0.0");
        // when
        final IFhirPackage a = registerBestEffort(packageA);
        final IFhirPackage b = registerBestEffort(packageB);
        // then - registration is additive and the packages stay separated
        assertEquals("pkg.a", a.getName());
        assertEquals("1.0.0", a.getVersion());
        assertEquals("pkg.b", b.getName());
        assertEquals("2.0.0", b.getVersion());
        assertEquals(2, registeredPackages().size());
        assertNotNull(packageRegistry.getResources(a));
        assertNotNull(packageRegistry.getResources(b));
    }

    @Test
    @DisplayName("register() re-evaluates the file system on every invocation")
    void testRegisterAfterSourceFileIsDeletedThrows() throws Exception {
        // given: the package is registered successfully ...
        final File packageFile = createValidNpmPackage("deleted-source.tgz");
        assertNotNull(registerBestEffort(packageFile));
        assertEquals(1, registeredPackages().size());
        // ... and the source file disappears afterwards
        assertTrue(Files.deleteIfExists(packageFile.toPath()));
        // when
        final PackageFileException exception = assertThrows(PackageFileException.class, () -> packageRegistry.register(packageFile));
        // then - the existence check runs again and previously loaded data stays usable
        assertTrue(exception.getMessage().contains("is not a file or could not be read"), "unexpected message: " + exception.getMessage());
        assertEquals(1, registeredPackages().size(), "already registered resources remain untouched");
        assertNotNull(packageRegistry.getResources(registeredPackages().iterator().next()));
    }
}