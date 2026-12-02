package hu.rushhour.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.rushhour.logic.DefaultLevel;
import hu.rushhour.logic.Level;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StoreTest {

    private final LevelTextStore text = new LevelTextStore();
    private final XmlGameStateStore xml = new XmlGameStateStore();

    @TempDir
    Path tmp;

    @Test
    void textRoundTrip() throws Exception {
        List<String> lines = text.format(DefaultLevel.create());
        assertEquals(lines, text.format(text.parse(lines)));
    }

    @Test
    void textIgnoresCommentsAndBlankLines() throws Exception {
        Level level = text.parse(List.of("# c", "", "SIZE 3 4", "HUMAN A RIGHT", "COMPUTER B LEFT",
                "VEHICLE A H 2 a1", "VEHICLE B H 2 c3"));
        assertEquals(3, level.board().getRows());
        assertEquals(4, level.board().getCols());
        assertEquals('B', level.computer().vehicleId());
    }

    @Test
    void textRejectsBadInput() {
        List<List<String>> bad = List.of(
                List.of("VEHICLE A H 2 a1"),
                List.of("SIZE 3 3", "FOO"),
                List.of("SIZE 3 3", "VEHICLE A H 2 a1"),
                List.of("SIZE 3 3", "VEHICLE A X 2 a1"),
                List.of("SIZE 3"),
                List.of("SIZE x y"),
                List.of("SIZE 3 3", "VEHICLE A H 2 a1", "VEHICLE B H 2 b1"),
                List.of("SIZE 3 3", "HUMAN A TOP", "COMPUTER B LEFT", "VEHICLE A H 2 a1", "VEHICLE B H 2 a2"));
        for (List<String> lines : bad) {
            assertThrows(LevelFormatException.class, () -> text.parse(lines), lines.toString());
        }
    }

    @Test
    void textFileRoundTrip() throws Exception {
        Path file = tmp.resolve("board.txt");
        text.write(file, DefaultLevel.create());
        assertEquals(text.format(DefaultLevel.create()), text.format(text.read(file)));
        assertThrows(IOException.class, () -> text.read(tmp.resolve("missing.txt")));
    }

    @Test
    void xmlRoundTrip() throws Exception {
        Path file = tmp.resolve("game.xml");
        xml.save(file, DefaultLevel.create(), "Tom");
        SavedGame saved = xml.load(file);
        assertEquals("Tom", saved.playerName());
        assertEquals(text.format(DefaultLevel.create()), text.format(saved.level()));
    }

    @Test
    void xmlRejectsBadFiles() throws Exception {
        Path broken = tmp.resolve("broken.xml");
        Files.writeString(broken, "<nope");
        assertThrows(LevelFormatException.class, () -> xml.load(broken));
        Path incomplete = tmp.resolve("incomplete.xml");
        Files.writeString(incomplete, "<game player='x' rows='3' cols='3'/>");
        assertThrows(LevelFormatException.class, () -> xml.load(incomplete));
        assertThrows(IOException.class, () -> xml.load(tmp.resolve("missing.xml")));
    }
}
