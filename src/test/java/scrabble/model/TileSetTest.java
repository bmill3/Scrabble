//package scrabble.model;
//
//import org.junit.jupiter.api.Test;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class TileSetTest {
//
//    @Test
//    void testFromFileParsesCorrectly() throws IOException {
//        // Arrange: create a temporary file with sample tileset data
//        String content = String.join("\n",
//                "* 0 2",
//                "e 1 12",
//                "q 10 1"
//        );
//        Path tempFile = Files.createTempFile("tileset", ".txt");
//        Files.writeString(tempFile, content);
//
//        // Act
//        TileSet tiles = TileSet.fromFile(tempFile.toString());
//
//        // Assert
//        assertEquals(0, tiles.pointOf('*'), "Blank should be 0 points");
//        assertEquals(2, tiles.countOf('*'), "Blank should have count 2");
//
//        assertEquals(1, tiles.pointOf('E'), "E should be 1 point");
//        assertEquals(12, tiles.countOf('E'), "E should have count 12");
//
//        assertEquals(10, tiles.pointOf('Q'), "Q should be 10 points");
//        assertEquals(1, tiles.countOf('Q'), "Q should have count 1");
//
//        // Total tiles should be 15
//        assertEquals(15, tiles.totalTiles());
//    }
//
//    @Test
//    void testFromFileWithBadLineThrows() throws IOException {
//        // Arrange: bad line missing a field
//        String badContent = "z 10"; // only 2 fields instead of 3
//        Path tempFile = Files.createTempFile("tileset_bad", ".txt");
//        Files.writeString(tempFile, badContent);
//
//        // Act + Assert
//        assertThrows(IOException.class, () -> TileSet.fromFile(tempFile.toString()));
//    }
//}
//
