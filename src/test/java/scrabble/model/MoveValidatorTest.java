package scrabble.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static scrabble.model.MoveValidator.*;

public class MoveValidatorTest {

    // --- actual tests from example_score_output.txt ---
    @Test void validationResult_returnsFalse_whenFirstGridHasNoTilePlaced_noTileOnStar_secondGridHasNoTilePlaced_noTileOnStar() {
        // Arrange
        var dictionary = new Dictionary("animals.txt");
        var first = new LettersGrid(7);
        var second = new LettersGrid(7);

        // Act
        var res = validate(first, second, dictionary);

        // Assert
        assertFalse(res.isValid(), "\nMessage: 'play is not legal'\nReason: Second grid should have at least 2 new tiles placed.");
    }

    @Test void validationResult_returnsTrue_whenFirstGridHasNoTilePlaced_noTileOnStar_secondGridHasWordPlaced_oneTileOnStar() {
        // Arrange
        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
        dictionary.setWords();

        var first = new LettersGrid(7);
        var second = new LettersGrid(7);
        second.grid[3][3] = 'c';
        second.grid[3][4] = 'a';
        second.grid[3][5] = 't';

        // Act
        var res = validate(first, second, dictionary);

        // Assert
        assertTrue(res.isValid());
    }

    @Test void validationResult_returnsTrue_whenFirstGridHasWordPlaced_oneTileOnStar_secondGridHasWordPlaced_noTileOnStar_wordsMeetAtAdjacentTails_secondWordAddsValidWordToExistingFirstWord() {
        // Arrange
        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
        dictionary.setWords();
        var first = new LettersGrid(7);
        var second = new LettersGrid(7);
        first.grid[3][3] = 'c';
        first.grid[3][4] = 'a';
        first.grid[3][5] = 't';

        second.grid[3][3] = 'c';
        second.grid[3][4] = 'a';
        second.grid[3][5] = 't';
        second.grid[0][6] = 'd';
        second.grid[1][6] = 'o';
        second.grid[2][6] = 'g';
        second.grid[3][6] = 's';

        // Act
        var res = validate(first, second, dictionary);

        // Assert
        assertTrue(res.isValid());
    }

    @Test void validationResult_returnsFalse_whenFirstGridHasWordPlaced_oneTileOnStar_secondGridHasWordPlaced_noTile_onStar_wordsMeetAtAdjacentTails_secondWordIsInvalid_makingFirstWordInvalidAsWell() {
        // Arrange
        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
        dictionary.setWords();
        var first = new LettersGrid(7);
        var second = new LettersGrid(7);
        first.grid[3][3] = 'c';
        first.grid[3][4] = 'a';
        first.grid[3][5] = 't';

        second.grid[3][3] = 'c';
        second.grid[3][4] = 'a';
        second.grid[3][5] = 't';

        second.grid[0][6] = 'd';
        second.grid[1][6] = 'o';
        second.grid[2][6] = 'g';
        second.grid[3][6] = 'x';    // <- invalidating char = 'x'

        // Act
        var res = validate(first, second, dictionary);

        // Assert
        assertFalse(res.isValid(), "Message: play is ");
    }


    // --- other tests (from my brain) ---
    @Test void validationResult_returnsFalse_whenSecondGridHasOneTilePlaced_oneTileOnStar() {
        // Arrange
        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
        dictionary.setWords();
        var first = new LettersGrid(7);
        var second = new LettersGrid(7);
        second.grid[3][3] = 'c';

        // Act
        var res = validate(first, second, dictionary);

        // Assert
        assertFalse(res.isValid());
    }

    @Test void validationResult_returnsTrue_whenSecondGridHasTwoTilePlaced_oneTileOnStar() {
        // Arrange
        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
        dictionary.setWords();
        var first = new LettersGrid(7);
        var second = new LettersGrid(7);
        second.grid[3][3] = 'c';
        second.grid[3][4] = 'a';
        second.grid[3][5] = 't';
        // TODO: Fix source code for this case.

        // Act
        var res = validate(first, second,  dictionary);

        // Assert
        assertTrue(res.isValid());
    }

    @Test void validationResult_returnsFalse_whenFirstGridHasWordPlaced_oneOnTileStar_secondGridHasOneTilePlaced_oneTileOnStar() {
        // Arrange
        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
        dictionary.setWords();
        var  first = new LettersGrid(7);
        var second = new LettersGrid(7);
        first.grid[3][3] = 'c';
        first.grid[3][4] = 'a';
        first.grid[3][5] = 't';

        second.grid[3][0] = 'r';
        second.grid[3][1] = 'a';
        second.grid[3][2] = 'c';
        second.grid[3][3] = 'c';    // illegal overlapping tile
        second.grid[3][4] = 'o';
        second.grid[3][5] = 'o';
        second.grid[3][6] = 'n';

        // Act
        var res = validate(first, second, dictionary);

        // Assert
        assertFalse(res.isValid());
    }

    @Test void secondBoardHasAtLeastTwoNewTilesPlaced_Test() {
        // Arrange
        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
        dictionary.setWords();
        var original = new LettersGrid(7);
        var result = new LettersGrid(7);
        result.grid[3][3] = 'c';
        result.grid[3][4] = 'a';
        result.grid[3][5] = 't';

        var original2 = new LettersGrid(7);
        var result2 = new LettersGrid(7);
        original2.grid[3][3] = 'c';
        original2.grid[3][4] = 'a';
        original2.grid[3][5] = 't';
        result2.grid[3][3] = 'c';
        result2.grid[3][4] = 'a';
        result2.grid[3][5] = 't';
        result2.grid[4][5] = 'a';
        result2.grid[5][5] = 'p';

        // Act
        var bool1 = secondBoardHasAtLeastTwoNewTilesPlaced(original, result);
        var bool2 = secondBoardHasAtLeastTwoNewTilesPlaced(original2, result2);

        // Assert
        assertTrue(bool1);
        assertTrue(bool2);
    }

    @Test void combineCoordsRendersProposedWord_horizontalFirstWord_verticalSecondWord_adjacentAtFirstWordsTail() {
        // Arrange
        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
        dictionary.setWords();
        var original = new LettersGrid(7);
        var result = new LettersGrid(7);
        // horizontal first word
        original.grid[3][3] = 'c';
        original.grid[3][4] = 'a';
        original.grid[3][5] = 't';

        // same horizontal first word + vertical second word (intersects at 's' (3, 6))
        result.grid[3][3] = 'c';
        result.grid[3][4] = 'a';
        result.grid[3][5] = 't';

        result.grid[0][6] = 'd';
        result.grid[1][6] = 'o';
        result.grid[2][6] = 'g';
        result.grid[3][6] = 'x';

        // Act
        var originalPlacedTiles = getTilesOnGrid(original);
        var resultPlacedTiles = getTilesOnGrid(result);
        var newPlacedTiles = getCoordsForNewTilesOnGrid(originalPlacedTiles, resultPlacedTiles);
        var newWord = combineCoordsRendersProposedWord(newPlacedTiles, result);
        var containsWord = dictionary.containsWord("newWord");

        // Assert
        assertEquals("dogx", newWord);
        assertFalse(containsWord);
    }

    @Test void combineCoordsRendersProposedWord_horizontalFirstWord_verticalSecondWord_secondWordContainsFirstWordsTail() {
        // Arrange
        var dictionary = new Dictionary("dictionaries_and_examples/animals.txt");
        dictionary.setWords();
        var original = new LettersGrid(7);
        var result = new LettersGrid(7);
        // horizontal first word
        original.grid[3][3] = 'c';
        original.grid[3][4] = 'a';
        original.grid[3][5] = 't';

        // same horizontal first word + vertical second word (intersects at 's' (3, 6))
        result.grid[3][3] = 'c';
        result.grid[3][4] = 'a';
        result.grid[3][5] = 't';

        result.grid[0][6] = 'c';
        result.grid[1][6] = 'h';
        result.grid[2][6] = 'e';
        result.grid[3][6] = 'e';
        result.grid[4][6] = 't';
        result.grid[5][6] = 'a';
        result.grid[6][6] = 'h';

        // Act
        var originalPlacedTiles = getTilesOnGrid(original);
        var resultPlacedTiles = getTilesOnGrid(result);
        var newPlacedTiles = getCoordsForNewTilesOnGrid(originalPlacedTiles, resultPlacedTiles);
        var newWord = combineCoordsRendersProposedWord(newPlacedTiles, result);

        // Assert
        assertEquals("cheetah", newWord);
    }
}
