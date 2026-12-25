package com.cryptolab.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LevelsGroupingTest {

    @Autowired
    private LevelsService levelsService;

    @Test
    void groupsSupportAndResistanceCandidates() {
        List<Level> supports = levelsService.groupLevels(List.of(89600.0, 89500.0));
        List<Level> resistances = levelsService.groupLevels(List.of(90600.0, 90500.0));

        assertEquals(List.of(new Level(89550.0, 2)), supports);
        assertEquals(List.of(new Level(90550.0, 2)), resistances);
    }

    @Test
    void joinsCandidateAtTheInclusiveThreshold() {
        List<Level> levels = levelsService.groupLevels(List.of(90180.0, 90000.0));

        assertEquals(List.of(new Level(90090.0, 2)), levels);
    }

    @Test
    void returnsNullWhenThereAreNoCandidates() {
        assertEquals(null, levelsService.groupLevels(List.of()));
    }
}
