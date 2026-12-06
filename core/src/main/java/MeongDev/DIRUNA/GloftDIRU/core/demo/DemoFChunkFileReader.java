package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Bounded reader for source-audited .f resource containers.
 *
 * Layout: unsigned-byte chunk count; then count records of
 * {u32le data-relative offset, u32le payload length}; then chunk data.
 * Offsets are relative to the first byte after the directory.
 *
 * This reader does not interpret chunk contents or sprite IDs.
 */
public final class DemoFChunkFileReader {
    private static final int DIRECTORY_ENTRY_SIZE = 8;

    private final byte[] fileBytes;
    private final int dataOffset;
    private final int[] chunkOffsets;
    private final int[] chunkLengths;

    private DemoFChunkFileReader(byte[] bytes, int dataOffset,
            int[] chunkOffsets, int[] chunkLengths) {
        this.fileBytes = bytes.clone();
        this.dataOffset = dataOffset;
        this.chunkOffsets = chunkOffsets.clone();
        this.chunkLengths = chunkLengths.clone();
    }

    public static DemoFChunkFileReader parse(byte[] file) {
        if (file == null)
            throw error(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "resource file bytes are required");
        if (file.length < 1)
            throw error(DemoParseException.Code.TRUNCATED_HEADER, 0,
                    "missing .f chunk count");

        int count = file[0] & 0xFF;
        long directoryLength = (long) count * DIRECTORY_ENTRY_SIZE;
        if (directoryLength > file.length - 1L)
            throw error(DemoParseException.Code.TRUNCATED_HEADER, 1,
                    "chunk directory exceeds resource file");

        int dataOffset = 1 + (int) directoryLength;
        int dataLength = file.length - dataOffset;
        int[] offsets = new int[count];
        int[] lengths = new int[count];

        for (int i = 0; i < count; i++) {
            int entryOffset = 1 + i * DIRECTORY_ENTRY_SIZE;
            long relativeOffset = u32(file, entryOffset);
            long declaredLength = u32(file, entryOffset + 4);

            if (relativeOffset > dataLength
                    || declaredLength > dataLength - relativeOffset) {
                throw error(DemoParseException.Code.TRUNCATED_PAYLOAD,
                        entryOffset,
                        "chunk " + i + " range exceeds .f data section");
            }
            if (relativeOffset > Integer.MAX_VALUE || declaredLength > Integer.MAX_VALUE) {
                throw error(DemoParseException.Code.INVALID_LENGTH,
                        entryOffset, "chunk " + i + " exceeds supported address range");
            }
            offsets[i] = (int) relativeOffset;
            lengths[i] = (int) declaredLength;
        }
        return new DemoFChunkFileReader(file, dataOffset, offsets, lengths);
    }

    public int chunkCount() { return chunkOffsets.length; }
    public int dataOffset() { return dataOffset; }

    public int chunkOffset(int chunkIndex) {
        checkIndex(chunkIndex);
        return chunkOffsets[chunkIndex];
    }

    public int chunkLength(int chunkIndex) {
        checkIndex(chunkIndex);
        return chunkLengths[chunkIndex];
    }

    /** Returns a detached copy of the indexed chunk payload. */
    public byte[] copyChunk(int chunkIndex) {
        checkIndex(chunkIndex);
        int start = dataOffset + chunkOffsets[chunkIndex];
        int length = chunkLengths[chunkIndex];
        byte[] result = new byte[length];
        System.arraycopy(fileBytes, start, result, 0, length);
        return result;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= chunkOffsets.length)
            throw error(DemoParseException.Code.MISSING_ID, Math.max(0, index),
                    "chunk index outside .f directory: " + index);
    }

    private static long u32(byte[] bytes, int offset) {
        return ((long) bytes[offset] & 0xFF)
                | (((long) bytes[offset + 1] & 0xFF) << 8)
                | (((long) bytes[offset + 2] & 0xFF) << 16)
                | (((long) bytes[offset + 3] & 0xFF) << 24);
    }

    private static DemoParseException error(DemoParseException.Code code,
            int offset, String message) {
        return new DemoParseException(code, offset, message);
    }
}
