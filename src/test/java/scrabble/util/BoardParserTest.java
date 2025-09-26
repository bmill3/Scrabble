package scrabble.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class BoardParserTest {

    // --- Helpers ---

    /** Turn the pretty-printed expected board into List<String[]> rows by splitting on spaces. */
    private static List<String[]> expectedRows(String grid) {
        return grid.lines()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(line -> line.split("\\s+"))
                .collect(Collectors.toList());
    }

    /** Provide (name, givenBoardText, expectedRows) for the param test. */
    private static Stream<Arguments> expectedOutputBoards() {
        // small_board
        String givenSmallBoard = """
                7
                3. .. .. 2. .. .. 3.
                .. .3 .. .. .. .3 ..
                .. .. .2 .. .2 .. ..
                2. .. .. 2. .. .. 2.
                .. .. .2 .. .2 .. ..
                .. .3 .. .. .. .3 ..
                3. .. .. 2. .. .. 3.
                
                """;
        String expectedSmallBoard = """
                3. .. .. 2. .. .. 3.
                .. .3 .. .. .. .3 ..
                .. .. .2 .. .2 .. ..
                2. .. .. 2. .. .. 2.
                .. .. .2 .. .2 .. ..
                .. .3 .. .. .. .3 ..
                3. .. .. 2. .. .. 3.
                """;

        // scrabble_board
        String givenScrabbleBoard = """
                15
                3. .. .. .2 .. .. .. 3. .. .. .. .2 .. .. 3.
                .. 2. .. .. .. .3 .. .. .. .3 .. .. .. 2. ..
                .. .. 2. .. .. .. .2 .. .2 .. .. .. 2. .. ..
                .2 .. .. 2. .. .. .. .2 .. .. .. 2. .. .. .2
                .. .. .. .. 2. .. .. .. .. .. 2. .. .. .. ..
                .. .3 .. .. .. .3 .. .. .. .3 .. .. .. .3 ..
                .. .. .2 .. .. .. .2 .. .2 .. .. .. .2 .. ..
                3. .. .. .2 .. .. .. 2. .. .. .. .2 .. .. 3.
                .. .. .2 .. .. .. .2 .. .2 .. .. .. .2 .. ..
                .. .3 .. .. .. .3 .. .. .. .3 .. .. .. .3 ..
                .. .. .. .. 2. .. .. .. .. .. 2. .. .. .. ..
                .2 .. .. 2. .. .. .. .2 .. .. .. 2. .. .. .2
                .. .. 2. .. .. .. .2 .. .2 .. .. .. 2. .. ..
                .. 2. .. .. .. .3 .. .. .. .3 .. .. .. 2. ..
                3. .. .. .2 .. .. .. 3. .. .. .. .2 .. .. 3.
                
                """;
        String expectedScrabbleBoard = """
                3. .. .. .2 .. .. .. 3. .. .. .. .2 .. .. 3.
                .. 2. .. .. .. .3 .. .. .. .3 .. .. .. 2. ..
                .. .. 2. .. .. .. .2 .. .2 .. .. .. 2. .. ..
                .2 .. .. 2. .. .. .. .2 .. .. .. 2. .. .. .2
                .. .. .. .. 2. .. .. .. .. .. 2. .. .. .. ..
                .. .3 .. .. .. .3 .. .. .. .3 .. .. .. .3 ..
                .. .. .2 .. .. .. .2 .. .2 .. .. .. .2 .. ..
                3. .. .. .2 .. .. .. 2. .. .. .. .2 .. .. 3.
                .. .. .2 .. .. .. .2 .. .2 .. .. .. .2 .. ..
                .. .3 .. .. .. .3 .. .. .. .3 .. .. .. .3 ..
                .. .. .. .. 2. .. .. .. .. .. 2. .. .. .. ..
                .2 .. .. 2. .. .. .. .2 .. .. .. 2. .. .. .2
                .. .. 2. .. .. .. .2 .. .2 .. .. .. 2. .. ..
                .. 2. .. .. .. .3 .. .. .. .3 .. .. .. 2. ..
                3. .. .. .2 .. .. .. 3. .. .. .. .2 .. .. 3.
                """;

        // superscrabble_board
        String givenSuperscrabbleBoard = """
                21
                4. .. .. .2 .. .. .. 3. .. .. .2 .. .. 3. .. .. .. .2 .. .. 4.
                .. 2. .. .. .3 .. .. .. 2. .. .. .. 2. .. .. .. .3 .. .. 2. ..
                .. .. 2. .. .. .4 .. .. .. 2. .. 2. .. .. .. .4 .. .. 2. .. ..
                .2 .. .. 3. .. .. .2 .. .. .. 3. .. .. .. .2 .. .. 3. .. .. .2
                .. .3 .. .. 2. .. .. .. .3 .. .. .. .3 .. .. .. 2. .. .. .3 ..
                .. .. .4 .. .. 2. .. .. .. .2 .. .2 .. .. .. 2. .. .. .4 .. ..
                .. .. .. .2 .. .. 2. .. .. .. .2 .. .. .. 2. .. .. .2 .. .. ..
                3. .. .. .. .. .. .. 2. .. .. .. .. .. 2. .. .. .. .. .. .. 3.
                .. 2. .. .. .3 .. .. .. .3 .. .. .. .3 .. .. .. .3 .. .. 2. ..
                .. .. 2. .. .. .2 .. .. .. .2 .. .2 .. .. .. .2 .. .. 2. .. ..
                .2 .. .. 3. .. .. .2 .. .. .. 2. .. .. .. .2 .. .. 3. .. .. .2
                .. .. 2. .. .. .2 .. .. .. .2 .. .2 .. .. .. .2 .. .. 2. .. ..
                .. 2. .. .. .3 .. .. .. .3 .. .. .. .3 .. .. .. .3 .. .. 2. ..
                3. .. .. .. .. .. .. 2. .. .. .. .. .. 2. .. .. .. .. .. .. 3.
                .. .. .. .2 .. .. 2. .. .. .. .2 .. .. .. 2. .. .. .2 .. .. ..
                .. .. .4 .. .. 2. .. .. .. .2 .. .2 .. .. .. 2. .. .. .4 .. ..
                .. .3 .. .. 2. .. .. .. .3 .. .. .. .3 .. .. .. 2. .. .. .3 ..
                .2 .. .. 3. .. .. .2 .. .. .. 3. .. .. .. .2 .. .. 3. .. .. .2
                .. .. 2. .. .. .4 .. .. .. 2. .. 2. .. .. .. .4 .. .. 2. .. ..
                .. 2. .. .. .3 .. .. .. 2. .. .. .. 2. .. .. .. .3 .. .. 2. ..
                4. .. .. .2 .. .. .. 3. .. .. .2 .. .. 3. .. .. .. .2 .. .. 4.
                
                """;
        String expectedSuperscrabbleBoard = """
                4. .. .. .2 .. .. .. 3. .. .. .2 .. .. 3. .. .. .. .2 .. .. 4.
                .. 2. .. .. .3 .. .. .. 2. .. .. .. 2. .. .. .. .3 .. .. 2. ..
                .. .. 2. .. .. .4 .. .. .. 2. .. 2. .. .. .. .4 .. .. 2. .. ..
                .2 .. .. 3. .. .. .2 .. .. .. 3. .. .. .. .2 .. .. 3. .. .. .2
                .. .3 .. .. 2. .. .. .. .3 .. .. .. .3 .. .. .. 2. .. .. .3 ..
                .. .. .4 .. .. 2. .. .. .. .2 .. .2 .. .. .. 2. .. .. .4 .. ..
                .. .. .. .2 .. .. 2. .. .. .. .2 .. .. .. 2. .. .. .2 .. .. ..
                3. .. .. .. .. .. .. 2. .. .. .. .. .. 2. .. .. .. .. .. .. 3.
                .. 2. .. .. .3 .. .. .. .3 .. .. .. .3 .. .. .. .3 .. .. 2. ..
                .. .. 2. .. .. .2 .. .. .. .2 .. .2 .. .. .. .2 .. .. 2. .. ..
                .2 .. .. 3. .. .. .2 .. .. .. 2. .. .. .. .2 .. .. 3. .. .. .2
                .. .. 2. .. .. .2 .. .. .. .2 .. .2 .. .. .. .2 .. .. 2. .. ..
                .. 2. .. .. .3 .. .. .. .3 .. .. .. .3 .. .. .. .3 .. .. 2. ..
                3. .. .. .. .. .. .. 2. .. .. .. .. .. 2. .. .. .. .. .. .. 3.
                .. .. .. .2 .. .. 2. .. .. .. .2 .. .. .. 2. .. .. .2 .. .. ..
                .. .. .4 .. .. 2. .. .. .. .2 .. .2 .. .. .. 2. .. .. .4 .. ..
                .. .3 .. .. 2. .. .. .. .3 .. .. .. .3 .. .. .. 2. .. .. .3 ..
                .2 .. .. 3. .. .. .2 .. .. .. 3. .. .. .. .2 .. .. 3. .. .. .2
                .. .. 2. .. .. .4 .. .. .. 2. .. 2. .. .. .. .4 .. .. 2. .. ..
                .. 2. .. .. .3 .. .. .. 2. .. .. .. 2. .. .. .. .3 .. .. 2. ..
                4. .. .. .2 .. .. .. 3. .. .. .2 .. .. 3. .. .. .. .2 .. .. 4.
                """;

        return Stream.of(
                Arguments.of("small_board", givenSmallBoard, expectedRows(expectedSmallBoard)),
                Arguments.of("scrabble_board", givenScrabbleBoard, expectedRows(expectedScrabbleBoard)),
                Arguments.of("superscrabble_board", givenSuperscrabbleBoard, expectedRows(expectedSuperscrabbleBoard))
        );
    }

    // --- Happy Path ---

    @ParameterizedTest(name = "Parses {0}")
    @MethodSource("expectedOutputBoards")
    void parseBoard_ValidInput_ReturnsCorrectGrid(String name, String boardContent, List<String[]> expected) {
        //Arrange
        InputScanner mockInputScanner = mock(InputScanner.class);

        try (MockedStatic<InputScanner> mockedStatic = mockStatic(InputScanner.class)) {
            mockedStatic.when(InputScanner::getInstance).thenReturn(mockInputScanner);

            Scanner backing = new Scanner(boardContent);
            when(mockInputScanner.hasNextLine()).thenAnswer(m -> backing.hasNextLine());
            when(mockInputScanner.nextLine()).thenAnswer(m -> backing.nextLine());

            BoardParser parser = new BoardParser(); // uses InputScanner.getInstance()

            // Act
            parser.setInitialBoardConfig();
            parser.setAllRowsHavePairedStringElements();
            List<String[]> actual = parser.getAllRowsHavePairedStringElements();

            // Assert
            // correct number of rows
            // correct number of columns
            //
            assertEquals(expected);

        }
    }

    // --- Error Handling ---

    @Test
    @DisplayName("Throws IllegalArgumentException for invalid size line")
    void parseBoard_InvalidSize_ThrowsException() {
        String bad = """
                notAnInt
                3. .. ..
                .. .3 ..
                .. .. .2
                """;

        InputScanner mockInputScanner = mock(InputScanner.class);
        try (MockedStatic<InputScanner> mockedStatic = mockStatic(InputScanner.class)) {
            mockedStatic.when(InputScanner::getInstance).thenReturn(mockInputScanner);

            Scanner backing = new Scanner(bad);
            when(mockInputScanner.hasNextLine()).thenAnswer(__ -> backing.hasNextLine());
            when(mockInputScanner.nextLine()).thenAnswer(__ -> backing.nextLine());

            BoardParser parser = new BoardParser();
            assertThrows(IllegalArgumentException.class, parser::setInitialBoardConfig);
        }
    }

    @Test
    @DisplayName("Throws IllegalArgumentException for insufficient rows")
    void parseBoard_InsufficientRows_ThrowsException() {
        // Declares 4 rows but only provides 3.
        String insufficient = """
                4
                3. .. .. 2.
                .. .3 .. ..
                .. .. .2 ..
                """;

        InputScanner mockInputScanner = mock(InputScanner.class);
        try (MockedStatic<InputScanner> mockedStatic = mockStatic(InputScanner.class)) {
            mockedStatic.when(InputScanner::getInstance).thenReturn(mockInputScanner);

            Scanner backing = new Scanner(insufficient);
            when(mockInputScanner.hasNextLine()).thenAnswer(__ -> backing.hasNextLine());
            when(mockInputScanner.nextLine()).thenAnswer(__ -> backing.nextLine());

            BoardParser parser = new BoardParser();
            assertThrows(IllegalArgumentException.class, parser::setInitialBoardConfig);
        }
    }

    @Test
    @DisplayName("Throws IllegalArgumentException for incorrect number of tokens per row")
    void parseBoard_InvalidTokens_ThrowsException() {
        // N=3 but a row is missing one separator (so only 2 tokens parsed).
        String badRow = """
                3
                3. .. ..      // ok
                .. .3..       // <- missing space between ".3" and ".." => will parse ".3", "."
                2. .. ..      // ok
                """;

        InputScanner mockInputScanner = mock(InputScanner.class);
        try (MockedStatic<InputScanner> mockedStatic = mockStatic(InputScanner.class)) {
            mockedStatic.when(InputScanner::getInstance).thenReturn(mockInputScanner);

            Scanner backing = new Scanner(badRow);
            when(mockInputScanner.hasNextLine()).thenAnswer(__ -> backing.hasNextLine());
            when(mockInputScanner.nextLine()).thenAnswer(__ -> backing.nextLine());

            BoardParser parser = new BoardParser();
            parser.setInitialBoardConfig();
            assertThrows(IllegalArgumentException.class, parser::setAllRowsHavePairedStringElements);
        }
    }
}
