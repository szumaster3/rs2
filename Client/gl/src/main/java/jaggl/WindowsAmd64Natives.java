package jaggl;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public final class WindowsAmd64Natives {

	private static final String RESOURCE = "/jaggl/windows-amd64/jaggl.dll";//jaggl-windows-amd64-2009-09-30-08-46-57-openrs2#31553.dll
	private static boolean loaded;

	private WindowsAmd64Natives() {
	}

	public static boolean isSupported() {
		String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
		String arch = System.getProperty("os.arch").toLowerCase(Locale.ROOT);
		return os.startsWith("windows") && ("amd64".equals(arch) || "x86_64".equals(arch));
	}

	public static synchronized void load() throws IOException {
		if (loaded) {
			return;
		}
		Path library;
		try (InputStream input = WindowsAmd64Natives.class.getResourceAsStream(RESOURCE)) {
			if (input == null) {
				throw new FileNotFoundException(RESOURCE);
			}
			library = Files.createTempFile("jaggl-", ".dll");
			library.toFile().deleteOnExit();
			Files.copy(input, library, StandardCopyOption.REPLACE_EXISTING);
		}
		System.loadLibrary("jawt");
		System.load(library.toAbsolutePath().toString());
		loaded = true;
	}
}
