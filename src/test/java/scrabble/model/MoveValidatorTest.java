//package scrabble.model;
//
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static scrabble.model.MoveValidator.*;
//
//class MoveValidatorTest {
//
//    // --- actual tests from example_score_output.txt ---
//    @Test void validationResult_returnsFalse_whenFirstGridHasNoTilePlaced_noTileOnStar_secondGridHasNoTilePlaced_noTileOnStar() {
//        // Arrange
//        var dictionary = new Dictionary("animals.txt");
//        var first = new TileGrid(, 7, );
//        var second = new TileGrid(, 7, );
//
//        // Act
//        var res = validate(first, second, dictionary);
//
//        // Assert
//        assertFalse(res.isValid(), "\nMessage: 'play is not legal'\nReason: Second grid should have at least 2 new tiles placed.");
//    }
//
//    @Test void validationResult_returnsTrue_whenFirstGridHasNoTilePlaced_noTileOnStar_secondGridHasWordPlaced_oneTileOnStar() {
//        // Arrange
//        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
//        dictionary.setWords();
//
//        var first = new TileGrid(, 7, );
//        var second = new TileGrid(, 7, );
//        second.grid[3][3] = 'c';
//        second.grid[3][4] = 'a';
//        second.grid[3][5] = 't';
//
//        // Act
//        var res = validate(first, second, dictionary);
//
//        // Assert
//        assertTrue(res.isValid());
//    }
//
//    @Test void validationResult_returnsTrue_whenFirstGridHasWordPlaced_oneTileOnStar_secondGridHasWordPlaced_noTileOnStar_wordsMeetAtAdjacentTails_secondWordAddsValidWordToExistingFirstWord() {
//        // Arrange
//        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
//        dictionary.setWords();
//        var first = new TileGrid(, 7, );
//        var second = new TileGrid(, 7, );
//        first.grid[3][3] = 'c';
//        first.grid[3][4] = 'a';
//        first.grid[3][5] = 't';
//
//        second.grid[3][3] = 'c';
//        second.grid[3][4] = 'a';
//        second.grid[3][5] = 't';
//        second.grid[0][6] = 'd';
//        second.grid[1][6] = 'o';
//        second.grid[2][6] = 'g';
//        second.grid[3][6] = 's';
//
//        // Act
//        var res = validate(first, second, dictionary);
//
//        // Assert
//        assertTrue(res.isValid());
//    }
//
//    @Test void validationResult_returnsFalse_whenFirstGridHasWordPlaced_oneTileOnStar_secondGridHasWordPlaced_noTile_onStar_wordsMeetAtAdjacentTails_secondWordIsInvalid_makingFirstWordInvalidAsWell() {
//        // Arrange
//        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
//        dictionary.setWords();
//        var first = new TileGrid(, 7, );
//        var second = new TileGrid(, 7, );
//        first.grid[3][3] = 'c';
//        first.grid[3][4] = 'a';
//        first.grid[3][5] = 't';
//
//        second.grid[3][3] = 'c';
//        second.grid[3][4] = 'a';
//        second.grid[3][5] = 't';
//
//        second.grid[0][6] = 'd';
//        second.grid[1][6] = 'o';
//        second.grid[2][6] = 'g';
//        second.grid[3][6] = 'x';    // <- invalidating char = 'x'
//
//        // Act
//        var res = validate(first, second, dictionary);
//
//        // Assert
//        assertFalse(res.isValid(), "Message: play is ");
//    }
//
//    // --- other tests (from my brain) ---
//    @Test void validationResult_returnsFalse_whenSecondGridHasOneTilePlaced_oneTileOnStar() {
//        // Arrange
//        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
//        dictionary.setWords();
//        var first = new TileGrid(, 7, );
//        var second = new TileGrid(, 7, );
//        second.grid[3][3] = 'c';
//
//        // Act
//        var res = validate(first, second, dictionary);
//
//        // Assert
//        assertFalse(res.isValid());
//    }
//
//    @Test void validationResult_returnsTrue_whenSecondGridHasTwoTilePlaced_oneTileOnStar() {
//        // Arrange
//        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
//        dictionary.setWords();
//        var first = new TileGrid(, 7, );
//        var second = new TileGrid(, 7, );
//        second.grid[3][3] = 'c';
//        second.grid[3][4] = 'a';
//        second.grid[3][5] = 't';
//
//        // Act
//        var res = validate(first, second,  dictionary);
//
//        // Assert
//        assertTrue(res.isValid());
//    }
//}
