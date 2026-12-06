package MeongDev.DIRUNA.GloftDIRU.core.stage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Source-backed renderer projection for the currently audited foreground
 * branches. Unknown and texture-backed paths remain unrendered, never guessed.
 *
 * World indexes follow the source world-file order: Angkor=0, Bavaria=1,
 * Siberia=2. Stage indexes are zero-based source stage indexes.
 */
public final class StageForegroundRenderResolver {
    public static final int LEGACY_TILE_SIZE = 24;

    public enum DrawKind { FRAME, ANIMATION_FRAME }

    public static final class CellDraw {
        private final int cellX, cellY, pixelX, pixelY;
        private final int foregroundCode, spriteSlot, frameIndex, animationIndex;
        private final DrawKind kind;

        private CellDraw(int cellX, int cellY, int foregroundCode, int spriteSlot,
                int pixelX, int pixelY, DrawKind kind,
                int animationIndex, int frameIndex) {
            this.cellX = cellX;
            this.cellY = cellY;
            this.foregroundCode = foregroundCode;
            this.spriteSlot = spriteSlot;
            this.pixelX = pixelX;
            this.pixelY = pixelY;
            this.kind = kind;
            this.animationIndex = animationIndex;
            this.frameIndex = frameIndex;
        }

        public int cellX() { return cellX; }
        public int cellY() { return cellY; }
        public int pixelX() { return pixelX; }
        public int pixelY() { return pixelY; }
        public int foregroundCode() { return foregroundCode; }
        public int spriteSlot() { return spriteSlot; }
        public DrawKind kind() { return kind; }
        /** Returns -1 for direct frame draws. */
        public int animationIndex() { return animationIndex; }
        public int frameIndex() { return frameIndex; }
    }

    public static final class Result {
        private final List<CellDraw> draws;
        private final int unsupportedForegroundCells;
        private final int suppressedDoorCells;
        private final int emptyCells;

        private Result(List<CellDraw> draws, int unsupported,
                int suppressedDoors, int emptyCells) {
            this.draws = Collections.unmodifiableList(
                    new ArrayList<CellDraw>(draws));
            this.unsupportedForegroundCells = unsupported;
            this.suppressedDoorCells = suppressedDoors;
            this.emptyCells = emptyCells;
        }

        public List<CellDraw> draws() { return draws; }
        public int drawCount() { return draws.size(); }
        public int unsupportedForegroundCells() { return unsupportedForegroundCells; }
        public int suppressedDoorCells() { return suppressedDoorCells; }
        public int emptyCells() { return emptyCells; }
    }

    private StageForegroundRenderResolver() { }

    public static Result resolve(LegacyStagePreprocessingResult preprocessing,
            int worldIndex, int stageIndex) {
        if (preprocessing == null || worldIndex < 0 || worldIndex > 2 || stageIndex < 0) {
            throw new IllegalArgumentException(
                    "preprocessed stage and valid world/stage indexes are required");
        }

        StageGrid stage = preprocessing.transformedStage();
        List<CellDraw> draws = new ArrayList<CellDraw>();
        int unsupported = 0;
        int suppressedDoors = 0;
        int empty = 0;

        // The original renderer traverses rows, then columns.
        for (int y = 0; y < stage.height(); y++) {
            for (int x = 0; x < stage.width(); x++) {
                int packed = stage.foregroundAt(x, y);
                int code = packed & 0xFF;
                if (code == 0) {
                    empty++;
                    continue;
                }

                switch (code) {
                    case 7: {
                        // The source checks the foreground cell immediately above.
                        // A top-row door is suppressed rather than performing an
                        // invalid y-1 read in the native renderer.
                        if (y == 0) {
                            suppressedDoors++;
                            break;
                        }
                        int above = stage.foregroundAt(x, y - 1) & 0xFF;
                        if (above == 8 || above == 9) {
                            suppressedDoors++;
                            break;
                        }
                        int frame = ((packed >> 8 & 0xF0) >> 4) - 1;
                        if (frame < 0) frame = 0;
                        draws.add(draw(x, y, code, 56,
                                DrawKind.FRAME, -1, frame));
                        break;
                    }
                    case 14:
                    case 33: {
                        int frame = packed >> 8;
                        if (frame == 255) frame = 0;
                        int slot = code == 14 ? 8 : 22;
                        draws.add(draw(x, y, code, slot,
                                DrawKind.ANIMATION_FRAME, 0, frame));
                        break;
                    }
                    case 34:
                    case 37:
                        draws.add(draw(x, y, code, 27,
                                DrawKind.ANIMATION_FRAME, 2, 0));
                        break;
                    case 5:
                    case 28:
                        draws.add(draw(x, y, code, 11,
                                DrawKind.FRAME, -1,
                                transitionFrame(worldIndex, stageIndex)));
                        break;
                    default:
                        // This includes the separate texture-backed code 8/9 path.
                        // Its texture-to-sprite fallback mapping is not yet closed.
                        unsupported++;
                        break;
                }
            }
        }
        return new Result(draws, unsupported, suppressedDoors, empty);
    }

    private static CellDraw draw(int x, int y, int code, int slot,
            DrawKind kind, int animation, int frame) {
        int px = Math.multiplyExact(x, LEGACY_TILE_SIZE);
        int py = Math.multiplyExact(y, LEGACY_TILE_SIZE);
        return new CellDraw(x, y, code, slot, px, py, kind, animation, frame);
    }

    private static int transitionFrame(int worldIndex, int stageIndex) {
        if (worldIndex == 0 && (stageIndex == 4 || stageIndex == 7)) return 1;
        if (worldIndex == 1 && stageIndex == 8) return 1;
        if (worldIndex == 2 && (stageIndex == 1 || stageIndex == 2
                || stageIndex == 6 || stageIndex == 7)) return 1;
        return 0;
    }
}
