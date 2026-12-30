package melons.innocent.walkers.seed;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.zip.GZIPInputStream;

/**
 * The stored seed people are made from: the standard body, its sliders, its bones and how much each moves each
 * point, kept as files beside this class and read as rows of words. Nothing of it is kept here once read.
 */
public record Seed() {

    private static final String ROOT = "/human/";

    /** Whether the seed has a file called {@code name}, said from its root with forward strokes. */
    public boolean has(final String name) {
        return Seed.class.getResource(ROOT + name) != null;
    }

    /**
     * A picture of the seed's.
     *
     * @param width  how many points across
     * @param height how many down
     * @param points each point's colour, a row after another from the top, as alpha, red, green and blue in one number
     */
    public record Pixels(int width, int height, int[] points) {
    }

    /** The picture in the file {@code name}. */
    public Pixels picture(final String name) {
        try (InputStream raw = Seed.class.getResourceAsStream(ROOT + name)) {
            if (raw == null) {
                throw new IllegalArgumentException("the seed has no file called " + name);
            }
            final BufferedImage read = ImageIO.read(raw);
            return new Pixels(read.getWidth(), read.getHeight(),
                    read.getRGB(0, 0, read.getWidth(), read.getHeight(), null, 0, read.getWidth()));
        } catch (final IOException failed) {
            throw new UncheckedIOException("the seed's picture " + name + " could not be read", failed);
        }
    }

    /** Every row of the file {@code name} that says anything, as its words; a file ending in .gz is unpacked. */
    public List<String[]> rows(final String name) {
        final List<String[]> rows = new ArrayList<>();
        try (InputStream raw = Seed.class.getResourceAsStream(ROOT + name)) {
            if (raw == null) {
                throw new IllegalArgumentException("the seed has no file called " + name);
            }
            final InputStream plain = name.endsWith(".gz") ? new GZIPInputStream(raw) : raw;
            final BufferedReader reader = new BufferedReader(new InputStreamReader(plain, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                final StringTokenizer words = new StringTokenizer(line);
                if (words.hasMoreTokens() && line.charAt(0) != '#') {
                    final String[] row = new String[words.countTokens()];
                    for (int word = 0; word < row.length; word++) {
                        row[word] = words.nextToken();
                    }
                    rows.add(row);
                }
            }
        } catch (final IOException failed) {
            throw new UncheckedIOException("the seed's file " + name + " could not be read", failed);
        }
        return rows;
    }
}
