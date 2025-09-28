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

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.CoreMatchers.*;

/**
 * Unit tests for {@link BoardParser}.
 * <p>
 * These tests verify that isValid boards are parsed into the correct token grids
 * and that invalid inputs throw the expected exceptions.
 */
class BoardParserTest {

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /** Convert a pretty-printed expected board into row arrays by splitting on spaces. */
    private static List<String[]> expectedRows(String grid) {
        return grid.lines()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(line -> line.split("\\s+"))
                .collect(Collectors.toList());
    }

    /** Create a mocked {@link InputScanner} that reads from the given string. */
    private static InputScanner mockInputFrom(String content, MockedStatic<InputScanner> mockedStatic) {
        InputScanner mockIn = mock(InputScanner.class);
        mockedStatic.when(InputScanner::getInstance).thenReturn(mockIn);

        Scanner backing = new Scanner(content);
        when(mockIn.hasNextLine()).thenAnswer(__ -> backing.hasNextLine());
        when(mockIn.nextLine()).thenAnswer(__ -> backing.nextLine());

        return mockIn;
    }

    /** Provides (name, inputBoardText, expectedGrid) for parameterized tests. */
    private static Stream<Arguments> expectedOutputBoards() {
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

    // ---------------------------------------------------------------------
    // Happy Path Tests
    // ---------------------------------------------------------------------

    @ParameterizedTest(name = "Parses {0}")
    @MethodSource("expectedOutputBoards")
    void parseBoard_ValidInput_ReturnsCorrectGrid(String name, String boardContent, List<String[]> expected) {
        try (MockedStatic<InputScanner> mockedStatic = mockStatic(InputScanner.class)) {
            mockInputFrom(boardContent, mockedStatic);

            BoardParser parser = new BoardParser();
            parser.setInitialBoardConfig();
            parser.setAllRowsHavePairedStringElements();

            List<String[]> actual = parser.getAllRowsHavePairedStringElements();
            for (int i = 0; i < expected.size(); i++) {
                assertArrayEquals(actual.get(i), expected.get(i));
            }
        }
    }

    // ---------------------------------------------------------------------
    // Error Handling Tests
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("Throws IllegalArgumentException for invalid size line")
    void parseBoard_InvalidSize_ThrowsException() {
        String bad = """
                notAnInt
                3. .. ..
                .. .3 ..
                .. .. .2
                """;

        try (MockedStatic<InputScanner> mockedStatic = mockStatic(InputScanner.class)) {
            mockInputFrom(bad, mockedStatic);
            BoardParser parser = new BoardParser();
            assertThrows(IllegalArgumentException.class, parser::setInitialBoardConfig);
        }
    }

    @Test
    @DisplayName("Throws IllegalArgumentException for insufficient rows")
    void parseBoard_InsufficientRows_ThrowsException() {
        String insufficient = """
                4
                3. .. .. 2.
                .. .3 .. ..
                .. .. .2 ..
                """;

        try (MockedStatic<InputScanner> mockedStatic = mockStatic(InputScanner.class)) {
            mockInputFrom(insufficient, mockedStatic);
            BoardParser parser = new BoardParser();
            assertThrows(IllegalArgumentException.class, parser::setInitialBoardConfig);
        }
    }

    @Test
    @DisplayName("Throws IllegalArgumentException for incorrect number of tokens per row")
    void parseBoard_InvalidTokens_ThrowsException() {
        String badRow = """
                3
                3. .. ..      // ok
                .. .3..       // missing space causes wrong token count
                2. .. ..      // ok
                """;

        try (MockedStatic<InputScanner> mockedStatic = mockStatic(InputScanner.class)) {
            mockInputFrom(badRow, mockedStatic);
            BoardParser parser = new BoardParser();
            parser.setInitialBoardConfig();
            assertThrows(IllegalArgumentException.class, parser::setAllRowsHavePairedStringElements);
        }
    }
}
