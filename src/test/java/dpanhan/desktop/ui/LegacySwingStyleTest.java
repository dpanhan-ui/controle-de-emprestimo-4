package dpanhan.desktop.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Dimension;
import org.junit.jupiter.api.Test;

class LegacySwingStyleTest {
    @Test
    void preferredWindowSizeFitsAvailableSpaceWithoutFallingBelowUsableMinimum() {
        assertEquals(
                new Dimension(850, 700),
                LegacySwingStyle.fitWithin(
                        new Dimension(850, 820),
                        new Dimension(600, 540),
                        new Dimension(1000, 700)));
        assertEquals(
                new Dimension(500, 400),
                LegacySwingStyle.fitWithin(
                        new Dimension(850, 820),
                        new Dimension(600, 540),
                        new Dimension(500, 400)));
    }
}
